package za.co.ntier.webform.form;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.model.GenericPO;
import org.adempiere.webui.desktop.DefaultDesktop;
import org.adempiere.webui.session.SessionManager;
import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.lang3.StringUtils;
import org.compiere.model.I_AD_Column;
import org.compiere.model.I_C_BP_Group;
import org.compiere.model.I_C_BPartner;
import org.compiere.model.I_C_Bank;
import org.compiere.model.I_C_Country;
import org.compiere.model.I_C_Region;
import org.compiere.model.MCity;
import org.compiere.model.MClient;
import org.compiere.model.MColumn;
import org.compiere.model.MCountry;
import org.compiere.model.MForm;
import org.compiere.model.MMailText;
import org.compiere.model.MMenu;
import org.compiere.model.MRefList;
import org.compiere.model.MReference;
import org.compiere.model.MRegion;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.model.X_C_BP_Group;
import org.compiere.model.X_C_BPartner;
import org.compiere.model.X_C_Bank;
import org.compiere.util.CCache;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.NamePair;
import org.compiere.util.ValueNamePair;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.Executions;

import za.co.ntier.api.model.I_ZZAnnexure;
import za.co.ntier.api.model.I_ZZSdf;
import za.co.ntier.api.model.I_ZZSubAnnex;
import za.co.ntier.api.model.I_ZZ_Application_Form;
import za.co.ntier.api.model.I_ZZ_Nationality;
import za.co.ntier.api.model.X_ZZAnnexure;
import za.co.ntier.api.model.X_ZZSdf;
import za.co.ntier.api.model.X_ZZSdfOrganisation;
import za.co.ntier.api.model.X_ZZSubAnnex;
import za.co.ntier.api.model.X_ZZ_AlternateIDType;
import za.co.ntier.api.model.X_ZZ_Application_Form;
import za.co.ntier.api.model.X_ZZ_LI_CitizenResidentialStatus;
import za.co.ntier.api.model.X_ZZ_LI_Disability;
import za.co.ntier.api.model.X_ZZ_LI_HighestEducation;
import za.co.ntier.api.model.X_ZZ_LI_HomeLanguage;
import za.co.ntier.api.model.X_ZZ_LI_SocioEconomicStatus;
import za.co.ntier.api.model.X_ZZ_Nationality;
import za.co.ntier.api.model.X_ZZ_No_Yes_Ref;
import za.co.ntier.api.model.X_ZZ_SETA_Master;
import za.co.ntier.webform.form.viewmodel.DiscretionaryGrantsApplicationProgramVM;
import za.co.ntier.webform.form.viewmodel.component.ComponentVMWrapper;
import za.co.ntier.webform.sdr.component.bean.Dialog;
import za.co.ntier.webform.sdr.component.bean.TableModel;
import za.co.ntier.webform.sdr.component.bean.cell.ListCellModel;
import za.co.ntier.webform.sdr.component.tab.bean.NavTab;

public class MasterUtil {
	private static final CLogger log = CLogger.getCLogger(MasterUtil.class);
	public static DateTimeFormatter dtf = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
	public static final int limitItem = 600;
	
	public static final String SDRLinkedOrganisationsUU = "114344c0-6344-4d49-8dc9-3ba80e98e0b1";
	public static final String SDRRegistryOrgLinkUU = "1b8f1243-dbbf-458a-89f6-cd89a95a9d4c";
	public static final String SDRMaintainOrganisationUU = "d1c16a4b-9a05-41fc-a2f8-050f1f383431";
	
	public static String prefixSclass (String prefix, TableModel tbModel) {
		
		StringBuilder sclass = new StringBuilder();
		sclass.append(prefix).append("-").append(tbModel.getViewModel().name().toLowerCase());
		
		if (tbModel.getSclass() != null) {
			sclass.append(" ").append(tbModel.getSclass().replaceAll("(\\S+)", prefix + "-$1"));
		}
		
		return sclass.toString();
	}
	
	private static CCache<String, List<X_C_BPartner>> s_CetTvetCollege = new CCache<>(
			I_C_BPartner.Table_Name + "_CetTvetCollege", 3);

	private static CCache<Integer, List<MCity>> s_Cities = new CCache<>(MCity.Table_Name + "_DisciplineHDSA", 1);
	private static CCache<Integer, List<MRegion>> s_Regions = new CCache<>(MRegion.Table_Name + "_DisciplineHDSA", 1);
	private static final List<MCity> tmpAllCity = new ArrayList<>();
	
	public static X_ZZSdf querySdf(int userId) {
		Query savedDataQuery = MTable.get(Env.getCtx(), I_ZZSdf.Table_Name)
				.createQuery(String.format("%s = ?", I_ZZSdf.COLUMNNAME_AD_User_ID), null);
		savedDataQuery.setParameters(userId);
		savedDataQuery.setOnlyActiveRecords(true);
		return savedDataQuery.firstOnly();
	}
	
	public static X_C_BP_Group getBPGroup(String bpGroupUU) {
		if (bpGroupUU.indexOf(",") > 0) {
			bpGroupUU = bpGroupUU.split(",")[0];// get first item
		}
		Query queryBpGroup = new Query(Env.getCtx(), I_C_BP_Group.Table_Name,
				String.format("%s.%s = ?", I_C_BP_Group.Table_Name, I_C_BP_Group.COLUMNNAME_C_BP_Group_UU), null);
		queryBpGroup.setParameters(bpGroupUU);//"Z-CET"
		return queryBpGroup.firstOnly();
	}
	
	public static List<X_C_BPartner> getBpartnersByGroup(String bpGroupUU) {
		List<X_C_BPartner> bpartners = s_CetTvetCollege.get(bpGroupUU);
		if (bpartners == null) {
			Query queryCetColleges = new Query(Env.getCtx(), I_C_BPartner.Table_Name,
					String.format("%s.%s = ANY(string_to_array(?, ','))", I_C_BP_Group.Table_Name, I_C_BP_Group.COLUMNNAME_C_BP_Group_UU), null);
			queryCetColleges.addTableDirectJoin(I_C_BP_Group.Table_Name);
			queryCetColleges.setParameters(bpGroupUU);//"Z-CET"
			queryCetColleges.setOrderBy(I_C_BPartner.COLUMNNAME_Name + " ASC");
			bpartners = queryCetColleges.list();
			s_CetTvetCollege.put(bpGroupUU, bpartners);
		}
		return bpartners;
	}
	
	public static List<MCity> getCities() {
		if (s_Cities.isEmpty()) {

			Query citisQuery = new Query(Env.getCtx(), MCity.Table_Name, null, null);
			citisQuery.addTableDirectJoin(MRegion.Table_Name);
			citisQuery.addJoinClause(String.format("INNER JOIN %s ON (%s.%s = %s.%s AND %s.%s = ?)",
					I_C_Country.Table_Name, MCountry.Table_Name, I_C_Country.COLUMNNAME_C_Country_ID,
					MRegion.Table_Name, I_C_Region.COLUMNNAME_C_Country_ID, I_C_Country.Table_Name,
					I_C_Country.COLUMNNAME_C_Country_ID));
			citisQuery.setParameters(305);// South Africa
			// citisQuery.setRecordstoSkip(20);

			List<MCity> cityInfos = citisQuery.list();
			s_Cities.put(Integer.MIN_VALUE, cityInfos);

			tmpAllCity.clear();
			s_Cities.get(Integer.MIN_VALUE).stream().limit(MasterUtil.limitItem).forEach(city -> {
				tmpAllCity.add(city);
			});

		}
		return s_Cities.get(Integer.MIN_VALUE);
		// return s_Cities.get(Integer.MIN_VALUE);
	}

	public static List<MCity> getCitiesByPostal(String postalCode) {
		List<MCity> areaFilters = new ArrayList<>();
		if (StringUtils.isNotEmpty(postalCode)) {
			MasterUtil.getCities().stream()
					.filter(city -> city.getPostal() != null && postalCode.equalsIgnoreCase(city.getPostal()))
					.limit(MasterUtil.limitItem).forEach(city -> {
						areaFilters.add(city);
					});
		}

		if (areaFilters.isEmpty()) {
			return getInitCities();
		} else {
			return areaFilters;
		}

	}
	
	public static List<MCity> getInitCities(){
		return new ArrayList<>();
		/*
		 * if (tmpAllCity.isEmpty()) { getCities(); } return tmpAllCity;
		 */
	}

	public static char getOffsetChar(char c, int offset) {

		return (char) (c + offset);

	}

	public static List<MRegion> getRegions() {
		if (s_Regions.isEmpty()) {
			Query regionsQuery = new Query(Env.getCtx(), I_C_Region.Table_Name,
					I_C_Region.Table_Name + "." + I_C_Country.COLUMNNAME_C_Country_ID + " = ?", null);
			regionsQuery.addTableDirectJoin(I_C_Country.Table_Name);
			regionsQuery.setParameters(305);// South Africa

			List<MRegion> regionInfos = regionsQuery.list();
			s_Regions.put(Integer.MIN_VALUE, regionInfos);
		}

		return s_Regions.get(Integer.MIN_VALUE);
	}

	/** Active metros and local municipalities per province (key = C_Region_ID); reset when ZZ_Municipalities changes. */
	private static CCache<Integer, List<KeyNamePair>> s_MunicipalitiesByRegion = new CCache<>("ZZ_Municipalities", 10);

	/**
	 * Municipalities a user can pick for an address in the given province: the metropolitan (A)
	 * and local (B) municipalities from ZZ_Municipalities, ordered by name. Local municipalities
	 * show their district, e.g. "Stellenbosch (Cape Winelands)". District municipalities (C) are
	 * not offered: they are reached through a local municipality's ZZ_Parent_Municipality_ID.
	 *
	 * @param regionId C_Region_ID of the province; 0 or less gives an empty list
	 * @return KeyNamePair of ZZ_Municipalities_ID and display name
	 */
	public static List<KeyNamePair> getMunicipalities(int regionId) {
		if (regionId <= 0) {
			return new ArrayList<>();
		}
		List<KeyNamePair> municipalities = s_MunicipalitiesByRegion.get(regionId);
		if (municipalities == null) {
			String sql = "SELECT m.ZZ_Municipalities_ID,"
					+ " CASE WHEN d.Name IS NULL THEN m.Name ELSE m.Name || ' (' || d.Name || ')' END"
					+ " FROM ZZ_Municipalities m"
					+ " LEFT JOIN ZZ_Municipalities d ON d.ZZ_Municipalities_ID = m.ZZ_Parent_Municipality_ID"
					+ " WHERE m.IsActive = 'Y' AND m.C_Region_ID = ? AND m.ZZ_Municipality_Category IN ('A', 'B')"
					+ " ORDER BY m.Name";
			municipalities = Collections.unmodifiableList(Arrays.asList(DB.getKeyNamePairsEx(sql, false, regionId)));
			s_MunicipalitiesByRegion.put(regionId, municipalities);
		}
		return municipalities;
	}

	public static String saveUploadFile(Media media) throws IOException {

		// System temp base folder
		String tmpDir = System.getProperty("java.io.tmpdir"); // usually /tmp

		// Create unique subfolder, e.g. myapp_20250822_123456789
		File uploadDir = Files.createTempDirectory(Paths.get(tmpDir), "MQA_").toFile();

		// Keep original filename
		String originalName = media.getName();
		File savedFile = new File(uploadDir, originalName);

		try (InputStream in = media.getStreamData(); OutputStream out = new FileOutputStream(savedFile)) {
			byte[] buffer = new byte[8192];
			int len;
			while ((len = in.read(buffer)) != -1) {
				out.write(buffer, 0, len);
			}
		}

		return savedFile.getAbsolutePath();
	}

	public static List<X_ZZSubAnnex> loadSubAnnex(X_ZZ_Application_Form parent) {
		List<X_ZZSubAnnex> subAnnexs = null;
		if (parent != null) {
			Query directSubAnnexQuery = MTable.get(Env.getCtx(), X_ZZSubAnnex.Table_Name)
					.createQuery(String.format("%s = ?", I_ZZSubAnnex.COLUMNNAME_ZZ_Application_Form_ID), null);
			directSubAnnexQuery.setParameters(parent.getZZ_Application_Form_ID());
			subAnnexs = directSubAnnexQuery.list();
		}

		return subAnnexs;
	}

	public static List<X_ZZAnnexure> loadAnnexure(X_ZZ_Application_Form applicationForm, String annexureType) {
		if (applicationForm == null)
			return null;

		Query annexureQuery = MTable.get(Env.getCtx(), X_ZZAnnexure.Table_Name).createQuery(String.format("%s = ? AND %s = ?",
				I_ZZAnnexure.COLUMNNAME_ZZ_Application_Form_ID, I_ZZAnnexure.COLUMNNAME_DataType), null);
		annexureQuery.setParameters(applicationForm.getZZ_Application_Form_ID(), annexureType);
		annexureQuery.setOrderBy(I_ZZAnnexure.COLUMNNAME_ZZAnnexure_ID);
		return annexureQuery.list();
	}

	public static <P extends PO> List<P> loadSaved(X_ZZSdf applicationForm, int tableID) {
		if (applicationForm == null)
			return null;

		Query savedDataQuery = MTable.get(tableID).createQuery(String.format("%s = ?",
				I_ZZSdf.COLUMNNAME_ZZSdf_ID), null);
		savedDataQuery.setParameters(applicationForm.getZZSdf_ID());
		savedDataQuery.setOrderBy(I_ZZ_Application_Form.COLUMNNAME_Created);
		return savedDataQuery.list();
	}
	
	public static String getNameOfColTranslated(String table, String colName) {
		return MColumn.get(Env.getCtx(), table, colName).get_Translation(I_AD_Column.COLUMNNAME_Name);
	}
	
	public static String getDescOfColTranslated(String table, String colName) {
		return MColumn.get(Env.getCtx(), table, colName).get_Translation(I_AD_Column.COLUMNNAME_Description);
	}
	
	public static final Entry<String, Integer> LkpGenderListIdentify = new AbstractMap.SimpleEntry<>("d28327d7-01ca-485a-89a2-baa868c8f446", null);
	public static final Entry<String, Integer> LkpFunctionListIdentify = new AbstractMap.SimpleEntry<>("e4b70818-faaa-4af1-ae55-81563efc4633", null);
	public static final Entry<String, Integer> LkpTitleListIdentify = new AbstractMap.SimpleEntry<>("1870ee55-4f9a-430e-ad6a-b5dc587216c7", null);
	public static final Entry<String, Integer> LkpAppointmentListIdentify = new AbstractMap.SimpleEntry<>("6e1d8f96-0c9f-4ed5-940a-cb73aecb5d46", null);
	public static final Entry<String, Integer> LkpEquityListIdentify = new AbstractMap.SimpleEntry<>("a2a8d729-1acb-40d7-bf8d-116e8ac4e7b4", null);
	public static final Entry<String, Integer> LkpAlternateIDIdentify = new AbstractMap.SimpleEntry<>("04b31964-4f89-4d78-bc3c-64333fc14de3", null);
	public static final Entry<String, Integer> LkpAccountTypeIdentify = new AbstractMap.SimpleEntry<>("d2808f16-73a8-4ed5-b5e8-27efd62186a3", null);
	
	public static final Entry<String, Integer> LkpOrganisationRegistrationNumberType = new AbstractMap.SimpleEntry<>("d406001b-56dd-4ce9-a92b-1f70bb2a7cf3", null);
	public static final Entry<String, Integer> LkpOrganisationType = new AbstractMap.SimpleEntry<>("2d43c7e3-b8ac-4269-8501-5585db71d754", null);
	public static final Entry<String, Integer> LkpLevyNumberType = new AbstractMap.SimpleEntry<>("778e320f-85ec-4577-9c60-c7db46a9e3d7", null);
	public static final Entry<String, Integer> LkpSicCode = new AbstractMap.SimpleEntry<>("cddc9d77-2c4f-4650-a8a5-58c87f72dbb4", null);
	public static final Entry<String, Integer> LkpSubSector = new AbstractMap.SimpleEntry<>("bc9bef41-360e-4fbc-b4f1-93ec2892cef9", null);
	public static final Entry<String, Integer> LkpChamberCode = new AbstractMap.SimpleEntry<>("15a4a826-3bcb-402b-9ff4-602beeec8c3f", null);
	public static final Entry<String, Integer> LkpNQFLevel = new AbstractMap.SimpleEntry<>("2b47e027-cb5a-45d6-8fc6-2c9bc9c6c3ad", null);
	
	public static final Entry<String, Integer> LkpPopiActStatus = new AbstractMap.SimpleEntry<>("afc9f22a-a893-4b7e-8bb7-daf6c9a851c5", null);
	
	
	public static final Entry<String, Integer> LkpDesignation = new AbstractMap.SimpleEntry<>("49d9d43a-3d51-40e7-afea-31c821e38330", null);
	public static final Entry<String, Integer> LkpInterventionList = new AbstractMap.SimpleEntry<>("0d9ec22a-2d55-4f20-97b8-5e6ba9406e1d", null);
	
	
	public static final Entry<String, Integer> HealthFunctions = new AbstractMap.SimpleEntry<>("d6c8f557-1787-43a4-b34d-47a826efc716", null);
	
	
	public static final Entry<String, Integer> ZZDocStatus = new AbstractMap.SimpleEntry<>("98479fb5-df5d-440d-86aa-92d77a320857", null);
	
	public static final Entry<String, Integer> ExecutiveStatus = new AbstractMap.SimpleEntry<>("de34e9e2-ce0d-4877-b912-d1e7a5615a02", null);
	 
	public static final Entry<String, Integer> SDFOrgLinkOptions = new AbstractMap.SimpleEntry<>("31d55f13-e493-435f-b07d-d362477356b0", null);
	
	public static final Entry<String, Integer> YesNoIdentify = new AbstractMap.SimpleEntry<>("de0c3f82-e8fa-4118-939a-9876ec70f1a8", null);
	
	public static final Entry<String, Integer> SdfRoleType = new AbstractMap.SimpleEntry<>("b484436e-4fef-4c93-99f7-1c392e33969e", null);
	public static final Entry<String, Integer> LkpSETA = new AbstractMap.SimpleEntry<>("8a5748ec-7ca3-4bac-bb20-06ac69422877", null);
	public static final Entry<String, Integer> LkpSetaAlt = new AbstractMap.SimpleEntry<>("f22f4f59-17d7-442b-841d-496a74c2aae7", null);
	
	
	
	private static CCache<Entry<String, Integer>, List<ValueNamePair>> lkpCache = new CCache<>("lkpCache", 10);	
	
	public static List<ValueNamePair> getPopiActStatus () {
		return getRefList(LkpPopiActStatus);
	}
	
	public static List<ValueNamePair> getSdfRoleType () {
		return getRefList(SdfRoleType);
	}
	
	public static List<ValueNamePair> getSDFOrgLinkOptions () {
		return getRefList(SDFOrgLinkOptions);
	}
	
	public static List<ValueNamePair> getHealthFunctions () {
		return getRefList(HealthFunctions);
	}
	
	public static List<ValueNamePair> getZZDocStatus () {
		return getRefList(ZZDocStatus);
	}
	
	public static List<ValueNamePair> getExecutiveStatus () {
		return getRefList(ExecutiveStatus);
	}
	
	public static List<ValueNamePair> getNQFLevel () {
		return getRefList(LkpNQFLevel);
	}
	
	public static List<ValueNamePair> getChamberCode () {
		return getRefList(LkpChamberCode);
	}
	
	public static List<ValueNamePair> getSubSector () {
		return getRefList(LkpSubSector);
	}
	
	public static List<ValueNamePair> getSicCode () {
		return getRefList(LkpSicCode);
	}
	
	public static List<ValueNamePair> getLevyNumberType () {
		return getRefList(LkpLevyNumberType);
	}
	
	public static List<ValueNamePair> getDesignation () {
		return getRefList(LkpDesignation);
	}
	
	public static List<ValueNamePair> getOrganisationType () {
		return getRefList(LkpOrganisationType);
	}
	
	public static List<ValueNamePair> getOrganisationRegistrationNumberType () {
		return getRefList(LkpOrganisationRegistrationNumberType);
	}
	
	public static List<ValueNamePair> getYesNoList () {
		return getRefList(YesNoIdentify);
	}
	
	public static List<ValueNamePair> getLkpAccountType () {
		return getRefList(LkpAccountTypeIdentify);
	}
	
	public static List<ValueNamePair> getLkpAppointment () {
		return getRefList(LkpAppointmentListIdentify);
	}
	
	public static List<ValueNamePair> getLkpGenders () {
		return getRefList(LkpGenderListIdentify);
	}
	
	public static List<ValueNamePair> getLkpFunctionLists () {
		return getRefList(LkpFunctionListIdentify);
	}
	
	public static List<ValueNamePair> getLkpInterventionList () {
		return getRefList(LkpInterventionList);
	}
	
	
	
	public static List<ValueNamePair> getLkpTitleLists () {
		return getRefList(LkpTitleListIdentify);
	}
	
	public static List<ValueNamePair> getLkpEquity() {
		return getRefList(LkpEquityListIdentify);
	}
	
	public static List<ValueNamePair> getLkpAltID() {
		return getRefList(LkpAlternateIDIdentify);
	}

	public static List<ValueNamePair> getLkpSETA() {
		List<ValueNamePair> list = getRefList(LkpSETA);
		if (list == null || list.isEmpty()) {
			list = getRefList(LkpSetaAlt);
		}
		return list != null ? list : Collections.emptyList();
	}

	private static int getIdFromUU(Entry<String, Integer> identify) {
		if (identify.getValue() == null) {
			MReference ref = MReference.get(Env.getCtx(), identify.getKey());
			if (ref == null) {
				ref = new Query(Env.getCtx(), MReference.Table_Name, "AD_Reference_UU = ?", null)
						.setParameters(identify.getKey())
						.setOnlyActiveRecords(true)
						.firstOnly();
			}
			identify.setValue(ref != null ? ref.getAD_Reference_ID() : 0);
		}
		
		return identify.getValue();
	}
	
	
	public static List<ValueNamePair> getRefList (Entry<String, Integer> identify) {
		List<ValueNamePair> lkpList = lkpCache.get(identify);
		if (lkpList == null) {
			int id = MasterUtil.getIdFromUU(identify);
			if (id > 0) {
				ValueNamePair[] pairs = MRefList.getList(Env.getCtx(), id, false);
				lkpList = pairs != null ? Arrays.asList(pairs) : Collections.emptyList();
			} else {
				lkpList = Collections.emptyList();
			}
			lkpCache.put(identify, lkpList);
		}
		
		return lkpList;
	}
	
	private static CCache<Integer, List<X_C_Bank>> bankCache = new CCache<>("master-X_C_Bank", 1);
	
	public static List<X_C_Bank> getBanks(){
		if (bankCache.isEmpty()) {
			List<X_C_Bank> list = getMasterList(I_C_Bank.Table_Name);
			bankCache.put(Integer.MAX_VALUE, list);
			return list;
		}
		return bankCache.get(Integer.MAX_VALUE);
	}
	
	private static CCache<Integer, List<X_ZZ_LI_HighestEducation>> highestEducationCache = new CCache<>("master-X_ZZ_LI_HighestEducation", 1);
	
	public static List<X_ZZ_LI_HighestEducation> getHighestEducations(){
		if (highestEducationCache.isEmpty()) {
			List<X_ZZ_LI_HighestEducation> list = getMasterList(X_ZZ_LI_HighestEducation.Table_Name);
			highestEducationCache.put(Integer.MAX_VALUE, list);
			return list;
		}
		return highestEducationCache.get(Integer.MAX_VALUE);
	}
	
	private static CCache<Integer, List<X_ZZ_AlternateIDType>> alternateIDTypeCache = new CCache<>("master-X_ZZ_AlternateIDType", 1);
	
	public static List<X_ZZ_AlternateIDType> getAlternateIDType() {
		if (alternateIDTypeCache.isEmpty()) {
			List<X_ZZ_AlternateIDType> list = getMasterList(X_ZZ_AlternateIDType.Table_Name);
			list = list.stream().filter(t -> {
				return "1000011".equals(t.getValue()) || "1000009".equals(t.getValue()) || "1000000".equals(t.getValue());
			}).toList();
			alternateIDTypeCache.put(Integer.MAX_VALUE, list);
			return list;
		}
		return alternateIDTypeCache.get(Integer.MAX_VALUE);
	}
	
	private static CCache<Integer, List<X_ZZ_SETA_Master>> setaMasterCache = new CCache<>("master-X_ZZ_SETA_Master", 1);
	public static List<X_ZZ_SETA_Master> getSetaMaster() {
		if (setaMasterCache.isEmpty()) {
			List<X_ZZ_SETA_Master> list = getMasterList(X_ZZ_SETA_Master.Table_Name);
			setaMasterCache.put(Integer.MAX_VALUE, list);
			return list;
		}
		return setaMasterCache.get(Integer.MAX_VALUE);
	}
	
	private static CCache<Integer, List<X_ZZ_LI_HomeLanguage>> homeLanguageCache = new CCache<>("master-X_ZZ_LI_HomeLanguage", 1);
	
	public static List<X_ZZ_LI_HomeLanguage> getHomeLanguage(){
		if (homeLanguageCache.isEmpty()) {
			List<X_ZZ_LI_HomeLanguage> list = getMasterList(X_ZZ_LI_HomeLanguage.Table_Name);
			homeLanguageCache.put(Integer.MAX_VALUE, list);
			return list;
		}
		return homeLanguageCache.get(Integer.MAX_VALUE);
	}
	
	private static CCache<Integer, List<X_ZZ_LI_Disability>> disabilityCache = new CCache<>("master-X_ZZ_LI_Disability", 1);
	private static CCache<Integer, List<X_ZZ_No_Yes_Ref>> zzNoYesCache = new CCache<>("master-X_ZZ_No_Yes_Ref", 1);
	
	public static List<X_ZZ_LI_Disability> getDisability(){
		if (disabilityCache.isEmpty()) {
			List<X_ZZ_LI_Disability> list = getMasterList(X_ZZ_LI_Disability.Table_Name);
			disabilityCache.put(Integer.MAX_VALUE, list);
			return list;
		}
		return disabilityCache.get(Integer.MAX_VALUE);
	}
	
	public static List<X_ZZ_No_Yes_Ref> getZZNoYes(){
		if (disabilityCache.isEmpty()) {
			List<X_ZZ_No_Yes_Ref> list = getMasterList(X_ZZ_No_Yes_Ref.Table_Name);
			zzNoYesCache.put(Integer.MAX_VALUE, list);
			return list;
		}
		return zzNoYesCache.get(Integer.MAX_VALUE);
	}
	
	private static CCache<Integer, List<X_ZZ_LI_CitizenResidentialStatus>> citizenResidentialStatusCache = new CCache<>("master-X_ZZ_LI_CitizenResidentialStatus", 1);
	
	public static List<X_ZZ_LI_CitizenResidentialStatus> getCitizenResidentialStatus(){
		if (citizenResidentialStatusCache.isEmpty()) {
			List<X_ZZ_LI_CitizenResidentialStatus> list = getMasterList(X_ZZ_LI_CitizenResidentialStatus.Table_Name);
			citizenResidentialStatusCache.put(Integer.MAX_VALUE, list);
			return list;
		}
		return citizenResidentialStatusCache.get(Integer.MAX_VALUE);
	}
	
	private static CCache<Integer, List<X_ZZ_LI_SocioEconomicStatus>> socioEconomicStatusCache = new CCache<>("master-X_ZZ_LI_SocioEconomicStatus", 1);
	
	public static List<X_ZZ_LI_SocioEconomicStatus> getSocioEconomicStatus(){
		if (socioEconomicStatusCache.isEmpty()) {
			List<X_ZZ_LI_SocioEconomicStatus> list = getMasterList(X_ZZ_LI_SocioEconomicStatus.Table_Name);
			socioEconomicStatusCache.put(Integer.MAX_VALUE, list);
			return list;
		}
		return socioEconomicStatusCache.get(Integer.MAX_VALUE);
	}
	
	private static CCache<Integer, List<X_ZZ_Nationality>> nationalityCache = new CCache<>("master-ZZ_Nationality", 1);
	
	public static List<X_ZZ_Nationality> getNationality(){
		if (nationalityCache.isEmpty()) {
			List<X_ZZ_Nationality> list = getMasterList(I_ZZ_Nationality.Table_Name);
			nationalityCache.put(Integer.MAX_VALUE, list);
			return list;
		}
		return nationalityCache.get(Integer.MAX_VALUE);
	}
	/*
	 * private static CCache<Integer, List<X_bank>> nationalityCache = new
	 * CCache<>("master-ZZ_Nationality", 1);
	 * 
	 * public static List<X_ZZ_Nationality> getNationality(){ if
	 * (nationalityCache.isEmpty()) { List<X_ZZ_Nationality> list =
	 * getMasterList(I_ZZ_Nationality.Table_ID);
	 * nationalityCache.put(Integer.MAX_VALUE, list); return list; } return
	 * nationalityCache.get(Integer.MAX_VALUE); }
	 */
	
	private static <T extends PO> List<T> getMasterList(String tableName){
		Query annexureQuery = MTable.get(Env.getCtx(), tableName).createQuery(null, null)
				.setOnlyActiveRecords(true)
				.setClient_ID();
		return annexureQuery.list();		
	}

	public static void setObjectProperty(Object obj, String propertyName, Object value) {
		try {
			java.beans.PropertyDescriptor pd = PropertyUtils.getPropertyDescriptor(obj, propertyName);
			if (pd != null && pd.getWriteMethod() != null) {
				Class<?> targetType = pd.getPropertyType();
				Object coercedValue = coercePropertyValue(value, targetType);
				PropertyUtils.setSimpleProperty(obj, propertyName, coercedValue);
			} else if (obj instanceof PO && ((PO) obj).get_ColumnIndex(propertyName) >= 0) {
				((PO) obj).set_ValueOfColumn(propertyName, value);
			} else {
				PropertyUtils.setSimpleProperty(obj, propertyName, value);
			}
		} catch (Exception e) {
			e.printStackTrace();
			throw new AdempiereException(e.getMessage(), e);
		}
	}

	private static Object coercePropertyValue(Object value, Class<?> targetType) {
		if (value == null || targetType == null || targetType.isInstance(value)) {
			return value;
		}
		if (targetType == int.class || targetType == Integer.class) {
			if (value instanceof Number) {
				return ((Number) value).intValue();
			}
			if (value instanceof PO) {
				return ((PO) value).get_ID();
			}
			if (value instanceof ValueNamePair) {
				String v = ((ValueNamePair) value).getValue();
				return (v == null || v.isBlank()) ? 0 : Integer.parseInt(v.trim());
			}
			if (value instanceof String) {
				String s = ((String) value).trim();
				return s.isEmpty() ? 0 : Integer.parseInt(s);
			}
		} else if (targetType == String.class) {
			if (value instanceof ValueNamePair) {
				return ((ValueNamePair) value).getValue();
			}
			return value.toString();
		} else if (targetType == boolean.class || targetType == Boolean.class) {
			if (value instanceof String) {
				String s = ((String) value).trim();
				return "Y".equalsIgnoreCase(s) || "true".equalsIgnoreCase(s);
			}
		}
		return value;
	}
	
	public static Object getObjectPropertyValue(Object dao, String propertyName) {
		try {
			return PropertyUtils.getSimpleProperty(dao, propertyName);
		} catch (Exception e) {
			e.printStackTrace();
			throw new AdempiereException(e.getMessage(), e);
		}
	}
	
	public static boolean isNavTab(Object obj) {
		return obj instanceof NavTab;
	}
	
	public static boolean isFormViewTableModel(Object obj) {
		if (obj instanceof TableModel) {
			TableModel tableModel = (TableModel)obj;
			return tableModel.isFormView();
		}
		
		return false;
	}
	
	public static boolean isGridViewTableModel(Object obj) {
		if (obj instanceof TableModel) {
			TableModel tableModel = (TableModel)obj;
			return tableModel.isGridView();
		}
		
		return false;
	}
	
	public static boolean isCardViewTableModel(Object obj) {
		if (obj instanceof TableModel) {
			TableModel tableModel = (TableModel)obj;
			return tableModel.isCardView();
		}
		
		return false;
	}
	
	public static boolean isListOrgLink(Object obj) {
		return obj instanceof List<?>;

	}

	public static void openFormByMenu(String menuUU, String recordUU) {
		openFormByMenu(menuUU, WebForm.recordUUMenuContextKeyNonPlus, recordUU);
	}
	
	public static void openFormByMenu(String menuUU, Integer recordID) {
		if (recordID != null)
			openFormByMenu(menuUU, WebForm.recordIDMenuContextKeyNonPlus, recordID.toString());
	}
	
	public static void openFormByMenu(String menuUU) {
		openFormByMenu(menuUU, null, null);
	}
	
	public static void openFormByMenu(String menuUU, String name, String value) {
		MMenu menu = new MMenu(Env.getCtx(), menuUU, null);
		
		
		String contextVariables = menu.getPredefinedContextVariables();
		if (contextVariables == null && (name != null && value != null)) {
			contextVariables = "";
		}
		
		if (contextVariables.length() > 0) {
			contextVariables += "\n";
		}
		contextVariables += buildContextVariables(new ValueNamePair(value, name));
		
		openForm(menu.getAD_Form_ID(), contextVariables, menu.isSOTrx());
	}
	
	private static String buildContextVariables(NamePair...contextVariables) {
		StringBuilder context = new StringBuilder();
		for (NamePair contextVariable:contextVariables) {
			if (context.length() > 0) {
				context.append("\n"); 
			}
			context.append(contextVariable.getName()).append("=").append(contextVariable.getID());
		}
		
		return context.toString();
	}
	
	private static void openForm (int formId, String contextVariables, boolean isSOTrx) {
		DefaultDesktop desktop = (DefaultDesktop) SessionManager.getAppDesktop();
		desktop.setPredefinedContextVariables(contextVariables);
		desktop.setMenuIsSOTrx(isSOTrx);
        desktop.openForm(formId);
	}
	
	//
	public static void openFormByUU (String formUU, NamePair...contextVariables) {
		MForm form = new MForm(Env.getCtx(), formUU, null);
		
		openForm(form.getAD_Form_ID(), buildContextVariables(contextVariables), false);
	}

	public static void showInfoDialog(String msgTile, List<String> msgContent, Consumer<Object> onOkDialog) {
		MasterUtil.showInfoDialog("dialog", msgTile, msgContent, onOkDialog);
	}
	
	public static void showConfirmDialog(String msgKey, Consumer<Object> onOkDialog) {
		showConfirmDialog(msgKey, Msg.getMsg(Env.getCtx(), msgKey, false), 
				List.of(Msg.getMsg(Env.getCtx(), msgKey, true)), onOkDialog);
	}
	
	public static void showConfirmDialog(String sClass, String msgTile, List<String> msgContent, Consumer<Object> onOkDialog, 
			Consumer<Object> onCancelDialog) {
		showDialog(sClass, msgTile, msgContent, onOkDialog, onCancelDialog);
	}
	
	public static void showConfirmDialog(String sClass, String msgTile, List<String> msgContent, Consumer<Object> onOkDialog) {
		showDialog(sClass, msgTile, msgContent, onOkDialog, defaultCancelDialog);
	}
	
	private static Consumer<Object> defaultCancelDialog = obj -> {};
	
	protected static void showDialog(String sClass, String msgTile, List<String> msgContent, Consumer<Object> onOkDialog, 
			Consumer<Object> onCancelDialog) {
		Dialog dialog = new Dialog(msgTile, msgContent);
		dialog.setVisible(true);
		dialog.setSclass(sClass);
		dialog.setOkHandle(onOkDialog);
		dialog.setCancelHandle(onCancelDialog);
		if (onCancelDialog != null) {
			dialog.setShowCancel(true);
		}
		
		Map<String, Object> args = new HashMap<>();
		args.put(ComponentVMWrapper.ComponentKey, dialog);
		String zulPathRelative = WebForm.getBundleResourcePath("sdr/component/zul/dialog.zul");	
		Executions.createComponents(zulPathRelative, null, args);
	}
	
	public static void showInfoDialog(String sClass, String msgTile, List<String> msgContent, Consumer<Object> onOkDialog) {
		showDialog(sClass, msgTile, msgContent, onOkDialog, null);
	}
	
	public static void showInfoDialog(String msgKey, Consumer<Object> onOkDialog) {
		MasterUtil.showInfoDialog(msgKey, Msg.getMsg(Env.getCtx(), msgKey, false), 
				List.of(Msg.getMsg(Env.getCtx(), msgKey, true)), onOkDialog);
	}
	
	public static Consumer<Object> fCloseActiveWindow =  t -> {
		MasterUtil.closeActiveWindow();
	};
	
	public static void closeActiveWindow() {
		DefaultDesktop desktop = (DefaultDesktop) SessionManager.getAppDesktop();
		desktop.closeActiveWindow();
	}
	
	public static int getTableId(String tableName) {
		return MTable.get(Env.getCtx(), tableName).get_Table_ID();
		
	}
	
	public static PO getEmailPoInfoForDG (X_ZZ_Application_Form applicationForm, MenuContextInfo menuContextInfo) {
		GenericPO genericPO = new GenericPO(MUser.Table_Name, Env.getCtx(), 0) {
			@SuppressWarnings("unused")
			public String getAppFormDocno(){
				return applicationForm.getDocumentNo();
			}

			@SuppressWarnings("unused")
			public String getAppFormSubmitedDate() {
				return applicationForm.getUpdated().toLocalDateTime().truncatedTo(ChronoUnit.SECONDS).format(dtf);
			}

			@SuppressWarnings("unused")
			public String getAppFormTitle(){
				return menuContextInfo.getProgramMasterData().getTitle();
			}
		};
		return genericPO;
	}
	
	public static void sentEmailSdf(String mailTextUU, PO emailPoInfo, MUser user) {
		MMailText submitedEmail = new MMailText(Env.getCtx(), mailTextUU, null);
		MClient client = MClient.get(Env.getCtx());
		MUser from = MUser.get(Env.getCtx(), DiscretionaryGrantsApplicationProgramVM.FROM_EMAIL_USER_ID);
		// submitedEmail.setPO(emailPoInfo);

		if (emailPoInfo instanceof X_ZZSdfOrganisation)
		{
			X_ZZSdfOrganisation sdfOrgPo = (X_ZZSdfOrganisation) emailPoInfo;
			X_C_BPartner orgPo = new X_C_BPartner(Env.getCtx(), sdfOrgPo.getC_BPartner_ID(), null);

			String orgName = orgPo.getName();
			String sdlNo = orgPo.getValue();
			String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
			String documentNo = sdfOrgPo.getDocumentNo();

			String mailText = submitedEmail.getMailText();
			if (mailText != null)
			{
				mailText = mailText.replace("@OrgName@", orgName == null ? "" : orgName);
				mailText = mailText.replace("@SDLNo@", sdlNo == null ? "" : sdlNo);
				mailText = mailText.replace("@Date@", date);
				submitedEmail.setMailText(mailText);
			}

			String mailHeader = submitedEmail.getMailHeader();
			if (mailHeader != null)
			{
				mailHeader = mailHeader.replace("@DocumentNo@", documentNo == null ? "" : documentNo);
				submitedEmail.setMailHeader(mailHeader);
			}
		}
		else
		{
			// Fallback for any other usages of this method
			submitedEmail.setPO(emailPoInfo);
		}

		MUser receiver = null;
		if (user == null) {
			receiver = user;
		}else {
			int loginId = Env.getAD_User_ID(Env.getCtx());
			receiver = MUser.get(loginId);
		}
		
		submitedEmail.setUser(receiver);
		if (!client.sendEMail(from, receiver, submitedEmail.getMailHeader(), submitedEmail.getMailText(), null, submitedEmail.isHtml())) {
			log.fine("Problem Sending Email.  Please contact Support");
		}
	}
	
	public static BiFunction<ListCellModel<X_ZZ_AlternateIDType>, X_ZZ_AlternateIDType, Boolean> nameAlternateIdTypeCompare = (cellMode, item) -> {
		String compareValue = cellMode.getColModel().getSelectedItemDisplayConvert().apply(item);
		return cellMode.getColModel().getDefaultValue().equals(compareValue);
	};
	
	/*
	 * ids init by add objs
	 */
	public static String createPlaceHoldForInClause(List<Object> ids, Object [] objs) {
		ids.addAll(Arrays.asList(objs));
		return createPlaceHoldForInClause(ids);
	}
	
	public static String createPlaceHoldForInClause(List<Object> ids) {
		if (ids.size() == 0)
			ids.add(0);
		
		String placeholders = ids.stream()
			    .map(i -> "?")
			    .collect(Collectors.joining(","));
		
		return placeholders;
	}
	
	public static Timestamp getDobFromId(String idNumber)
	{
		if (idNumber == null || !idNumber.trim().matches("\\d{13}"))
			return null;

		try
		{
			String idString = idNumber.trim();
			int yy = Integer.parseInt(idString.substring(0, 2));
			int mm = Integer.parseInt(idString.substring(2, 4));
			int dd = Integer.parseInt(idString.substring(4, 6));

			LocalDate today = LocalDate.now();
			int currentYY = today.getYear() % 100;
			int year = (yy <= currentYY ? 2000 + yy : 1900 + yy);

			return Timestamp.valueOf(LocalDateTime.of(year, mm, dd, 0, 0));
		}
		catch (Exception ex)
		{
			return null;
		}
	}

	public static String getGenderFromId(String idNumber)
	{
		if (idNumber == null || !idNumber.trim().matches("\\d{13}"))
			return null;

		try
		{
			int g = Character.getNumericValue(idNumber.trim().charAt(6)); // 7th digit
			return (g < 5) ? "F" : "M";
		}
		catch (Exception ex)
		{
			return null;
		}
	}
}
