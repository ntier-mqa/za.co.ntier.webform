package za.co.ntier.webform.sdr.component.util;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.compiere.model.I_C_BPartner_Location;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MLocation;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.util.DB;
import org.compiere.util.Env;

import za.co.ntier.api.model.I_ZZPersonAddress;

/**
 * Keeps an organisation's address on the Maintain Organisation form in step with the business
 * partner's locations (MQA-470).
 * <p>
 * The BP location is the master: the "Business Address" location fills the Physical block and the
 * "Postal Address" location fills the Postal block. When the user saves a block whose values differ
 * from that location, the location is deactivated and a new C_Location + C_BPartner_Location is
 * created. Unchanged values only update the ZZPersonAddress row.
 * <p>
 * Mapping (form → C_Location): Address1 → Address1, Complex/Section/Farm → Address2,
 * Area → C_City_ID + City text, Postal → Postal, Province → C_Region_ID,
 * Municipality → ZZ_Municipalities_ID (MQA-438), Country = old or ZA.
 * Older locations keep the town in Address2/City with no C_City_ID; on load the area is matched
 * by name so such an address reads back unchanged.
 */
public final class OrgAddressLocationSync {

	public static final String BP_LOCATION_NAME_PHYSICAL = "Business Address";
	public static final String BP_LOCATION_NAME_POSTAL = "Postal Address";
	private static final String COLUMNNAME_ZZ_Municipalities_ID = "ZZ_Municipalities_ID";

	private OrgAddressLocationSync() {
	}

	/** Form address values in the shape of the Maintain Organisation address block. */
	record AddressValues(String complex, String address1, int cityId, String postal, int regionId,
			int municipalityId) {

		static AddressValues fromPersonAddress(PO address) {
			return new AddressValues(
					address.get_ValueAsString(I_ZZPersonAddress.COLUMNNAME_ZZComplexSectionFarm),
					address.get_ValueAsString(I_ZZPersonAddress.COLUMNNAME_Address1),
					address.get_ValueAsInt(I_ZZPersonAddress.COLUMNNAME_C_City_ID),
					address.get_ValueAsString(I_ZZPersonAddress.COLUMNNAME_Postal),
					address.get_ValueAsInt(I_ZZPersonAddress.COLUMNNAME_C_Region_ID),
					address.get_ValueAsInt(COLUMNNAME_ZZ_Municipalities_ID));
		}

		/** Same address, ignoring case and extra spaces. */
		boolean sameAs(AddressValues other) {
			return other != null
					&& Objects.equals(norm(complex), norm(other.complex))
					&& Objects.equals(norm(address1), norm(other.address1))
					&& cityId == other.cityId
					&& Objects.equals(norm(postal), norm(other.postal))
					&& regionId == other.regionId
					&& municipalityId == other.municipalityId;
		}

		private static String norm(String s) {
			if (s == null)
				return "";
			return s.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
		}
	}

	/** BP location name for a ZZPersonAddress type ("Physical"/"Postal"), or null if not synced. */
	public static String getBpLocationName(String addressType) {
		if ("Physical".equals(addressType))
			return BP_LOCATION_NAME_PHYSICAL;
		if ("Postal".equals(addressType))
			return BP_LOCATION_NAME_POSTAL;
		return null;
	}

	/**
	 * Fill the address PO (in memory, not saved) from the BP's active location of this type.
	 *
	 * @return true when a BP location was found and applied
	 */
	public static boolean applyBpLocation(int bpartnerId, String addressType, PO address) {
		String locationName = getBpLocationName(addressType);
		if (bpartnerId <= 0 || locationName == null || address == null)
			return false;

		List<MBPartnerLocation> bpLocations = findActiveBpLocations(bpartnerId, locationName, null);
		if (bpLocations.isEmpty())
			return false;

		MLocation location = MLocation.getCopy(Env.getCtx(), bpLocations.get(0).getC_Location_ID(), null);
		if (location == null || location.get_ID() <= 0)
			return false;

		AddressValues values = mapLocation(location);
		address.set_ValueOfColumn(I_ZZPersonAddress.COLUMNNAME_ZZComplexSectionFarm, values.complex());
		address.set_ValueOfColumn(I_ZZPersonAddress.COLUMNNAME_Address1, values.address1());
		address.set_ValueOfColumn(I_ZZPersonAddress.COLUMNNAME_C_City_ID, values.cityId() > 0 ? values.cityId() : null);
		address.set_ValueOfColumn(I_ZZPersonAddress.COLUMNNAME_Postal, values.postal());
		address.set_ValueOfColumn(I_ZZPersonAddress.COLUMNNAME_C_Region_ID, values.regionId() > 0 ? values.regionId() : null);
		setMunicipality(address, values.municipalityId());
		return true;
	}

	/**
	 * Called after the ZZPersonAddress row is saved. If its values differ from the BP's active
	 * location of that type (or there is none), deactivate the old location(s) and create a new one.
	 */
	public static void syncToBpLocation(PO address, String trxName) {
		if (address == null)
			return;
		int bpartnerId = address.get_ValueAsInt(I_ZZPersonAddress.COLUMNNAME_C_BPartner_ID);
		String locationName = getBpLocationName(address.get_ValueAsString(I_ZZPersonAddress.COLUMNNAME_ZZAddressType));
		if (bpartnerId <= 0 || locationName == null)
			return;

		AddressValues formValues = AddressValues.fromPersonAddress(address);
		if (StringUtils.isBlank(formValues.address1()))
			return; // nothing meaningful captured

		List<MBPartnerLocation> current = findActiveBpLocations(bpartnerId, locationName, trxName);
		MBPartnerLocation latest = current.isEmpty() ? null : current.get(0);
		MLocation oldLocation = null;
		if (latest != null && latest.getC_Location_ID() > 0) {
			oldLocation = new MLocation(Env.getCtx(), latest.getC_Location_ID(), trxName);
			if (formValues.sameAs(mapLocation(oldLocation)))
				return; // unchanged: only ZZPersonAddress is updated
		}

		// 1. new C_Location
		MLocation newLocation = new MLocation(Env.getCtx(), 0, trxName);
		int countryId = oldLocation != null && oldLocation.getC_Country_ID() > 0
				? oldLocation.getC_Country_ID()
				: DB.getSQLValueEx(trxName, "SELECT C_Country_ID FROM C_Country WHERE CountryCode='ZA'");
		newLocation.setC_Country_ID(countryId);
		newLocation.setAddress1(formValues.address1());
		newLocation.setAddress2(StringUtils.trimToNull(formValues.complex()));
		if (formValues.cityId() > 0) {
			newLocation.setC_City_ID(formValues.cityId());
			newLocation.setCity(DB.getSQLValueStringEx(trxName,
					"SELECT Name FROM C_City WHERE C_City_ID=?", formValues.cityId()));
		}
		newLocation.setPostal(StringUtils.trimToNull(formValues.postal()));
		if (formValues.regionId() > 0)
			newLocation.setC_Region_ID(formValues.regionId());
		setMunicipality(newLocation, formValues.municipalityId());
		if (latest != null)
			newLocation.setAD_Org_ID(latest.getAD_Org_ID());
		newLocation.saveEx(trxName);

		// 2. deactivate the current location(s) of this type
		for (MBPartnerLocation old : current) {
			old.setIsActive(false);
			old.saveEx(trxName);
		}

		// 3. new C_BPartner_Location, keeping the old one's name, phones and usage flags
		MBPartnerLocation newBpLocation = new MBPartnerLocation(Env.getCtx(), 0, trxName);
		newBpLocation.setC_BPartner_ID(bpartnerId);
		newBpLocation.setC_Location_ID(newLocation.getC_Location_ID());
		newBpLocation.setName(locationName);
		if (latest != null) {
			newBpLocation.setAD_Org_ID(latest.getAD_Org_ID());
			newBpLocation.setPhone(latest.getPhone());
			newBpLocation.setPhone2(latest.getPhone2());
			newBpLocation.setFax(latest.getFax());
			newBpLocation.setISDN(latest.getISDN());
			newBpLocation.setIsShipTo(latest.isShipTo());
			newBpLocation.setIsBillTo(latest.isBillTo());
			newBpLocation.setIsPayFrom(latest.isPayFrom());
			newBpLocation.setIsRemitTo(latest.isRemitTo());
			if (latest.getC_SalesRegion_ID() > 0)
				newBpLocation.setC_SalesRegion_ID(latest.getC_SalesRegion_ID());
		} else {
			newBpLocation.setIsShipTo(true);
			newBpLocation.setIsBillTo(true);
			newBpLocation.setIsPayFrom(true);
			newBpLocation.setIsRemitTo(true);
		}
		newBpLocation.saveEx(trxName);
	}

	/** Active BP locations with this name, newest first. */
	static List<MBPartnerLocation> findActiveBpLocations(int bpartnerId, String locationName, String trxName) {
		return new Query(Env.getCtx(), I_C_BPartner_Location.Table_Name,
				"C_BPartner_ID=? AND IsActive='Y' AND UPPER(TRIM(Name))=UPPER(?)", trxName)
				.setParameters(bpartnerId, locationName)
				.setOrderBy("Updated DESC, C_BPartner_Location_ID DESC")
				.list();
	}

	/**
	 * Read a C_Location into form shape. When C_City_ID is empty, the area is matched by name from
	 * City, Address2 or Address3 (preferring the same postal code); the matched text is then not
	 * repeated as Complex/Section/Farm.
	 */
	static AddressValues mapLocation(MLocation location) {
		String postal = location.getPostal();
		int cityId = location.getC_City_ID();
		String matchedText = null;
		if (cityId <= 0) {
			for (String candidate : new String[] { location.getCity(), location.getAddress2(), location.getAddress3() }) {
				int found = findCityByName(candidate, postal);
				if (found > 0) {
					cityId = found;
					matchedText = candidate;
					break;
				}
			}
		}

		String complex = location.getAddress2();
		if (matchedText != null && complex != null
				&& complex.trim().equalsIgnoreCase(matchedText.trim()))
			complex = null;

		int regionId = location.getC_Region_ID();
		if (regionId <= 0 && cityId > 0)
			regionId = Math.max(0, DB.getSQLValue(null,
					"SELECT COALESCE(C_Region_ID,0) FROM C_City WHERE C_City_ID=?", cityId));

		return new AddressValues(StringUtils.trimToNull(complex), location.getAddress1(), cityId, postal, regionId,
				location.get_ValueAsInt(COLUMNNAME_ZZ_Municipalities_ID));
	}

	/** Set ZZ_Municipalities_ID when the table has the column (added by CreateZZMunicipalities). */
	private static void setMunicipality(PO po, int municipalityId) {
		if (po.get_ColumnIndex(COLUMNNAME_ZZ_Municipalities_ID) >= 0)
			po.set_ValueOfColumn(COLUMNNAME_ZZ_Municipalities_ID, municipalityId > 0 ? municipalityId : null);
	}

	private static int findCityByName(String name, String postal) {
		if (StringUtils.isBlank(name))
			return 0;
		int id = DB.getSQLValue(null,
				"SELECT C_City_ID FROM C_City WHERE IsActive='Y' AND AD_Client_ID IN (0,?) "
				+ "AND UPPER(TRIM(Name))=UPPER(TRIM(?)) "
				+ "ORDER BY CASE WHEN TRIM(COALESCE(Postal,''))=TRIM(COALESCE(?,'')) THEN 0 ELSE 1 END, C_City_ID "
				+ "FETCH FIRST 1 ROWS ONLY",
				Env.getAD_Client_ID(Env.getCtx()), name, postal);
		return Math.max(0, id);
	}
}
