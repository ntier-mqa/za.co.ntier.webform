package za.co.ntier.webform.sdr.component.util;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

import org.apache.commons.lang3.StringUtils;
import org.compiere.model.I_C_Location;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.util.Env;
import org.compiere.util.ValueNamePair;

import za.co.ntier.api.model.I_ZZPersonAddress;
import za.co.ntier.api.model.I_ZZ_FormContact;
import za.co.ntier.api.model.X_ZZPersonAddress;
import za.co.ntier.api.model.X_ZZ_Application_Form;
import za.co.ntier.api.model.X_ZZ_FormContact;
import za.co.ntier.webform.form.MasterUtil;
import za.co.ntier.webform.form.bean.AddressType;
import za.co.ntier.webform.form.bean.ProgramType;
import za.co.ntier.webform.sdr.component.bean.CellModel;
import za.co.ntier.webform.sdr.component.bean.ColumnModel;
import za.co.ntier.webform.sdr.component.bean.RowModel;
import za.co.ntier.webform.sdr.component.bean.TableModel;
import za.co.ntier.webform.sdr.component.bean.TableModel.RowDbEventArgs;
import za.co.ntier.webform.sdr.component.bean.cell.AreaCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.MunicipalityCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.PostalCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.ProvinceCellModel;

public class BuildFormUtil {
	/** Digits-only validator for text fields that must remain String (e.g. preserving leading zeros). */
	public static final BiConsumer<CellModel, List<String>> DIGITS_ONLY_VALIDATOR = (cellModel, msgs) -> {
		Object value = cellModel.getDirtyValue();
		if (value != null && !StringUtils.isBlank(value.toString()) && !value.toString().trim().matches("\\d+")) {
			msgs.add("Only numeric values are allowed.");
		}
	};

	public static TableModel buildFormContact(ProgramType programType, AddressType addressType, 
			X_ZZ_Application_Form applicationForm,
			Function<RowModel, PO> poSupplier, Function<RowDbEventArgs, Boolean> beforeSave,
			TableModel copyFrom) {
		List<ColumnModel> cols = new ArrayList<>();

		ColumnModel dupplicateCol = null;
		if (copyFrom != null) {
			dupplicateCol = CellModel.getColModelForGenericCell("Copy Address", null, CellModel.BUTTON_CELL);
			dupplicateCol.setShowTitle(false);
			
			dupplicateCol.setEventHandle((inputEvent, cellModel) -> {
				
					RowModel postalRow = cellModel.getRowModel();
					RowModel physicalRow = copyFrom.getRow();
					
					for (ColumnModel postalColModel : cellModel.getTableModel().getColumnInfos()) {
						for (ColumnModel physicalColModel : copyFrom.getColumnInfos()) {
							if (postalColModel.getDaoPropertyName() != null && StringUtils.equals(physicalColModel.getDaoPropertyName(), postalColModel.getDaoPropertyName())) {
								postalRow.get(postalColModel).setValue(physicalRow.get(physicalColModel).getValue());
								break;
							}
						}
					}
			});
			
			cols.add(dupplicateCol);
		}
		
		if(showSiteName(programType, addressType)) {
			ColumnModel siteNameCol = CellModel.getColModelForText("Site Name", I_ZZ_FormContact.COLUMNNAME_ZZ_SideName).required();
			cols.add(siteNameCol);
		}

		if(showLineAddress(programType, addressType)) {
			ColumnModel addressCol = CellModel.getColModelForText("Street Name and Number", I_ZZ_FormContact.COLUMNNAME_Address).required();
			cols.add(addressCol);
		}

		if (showPostalAddress(addressType)) {
			ColumnModel addressCol = CellModel.getColModelForText("Post Address", I_ZZ_FormContact.COLUMNNAME_Address).required();
			cols.add(addressCol);
		}

		if (showGeographicAddress(addressType)) {
			ColumnModel postalCodeCol = PostalCellModel.getPostalColumnModel(
					//MasterUtil.getNameOfColTranslated(I_ZZ_FormContact.Table_Name, I_ZZ_FormContact.COLUMNNAME_Postal)
					null
					, I_ZZ_FormContact.COLUMNNAME_Postal
					).required();
			cols.add(postalCodeCol);

			ColumnModel areaCol = AreaCellModel.getAreaColumnModel(
					//MasterUtil.getNameOfColTranslated(I_ZZ_FormContact.Table_Name, I_ZZ_FormContact.COLUMNNAME_C_City_ID)
					null
					, I_ZZ_FormContact.COLUMNNAME_C_City_ID).required();
			cols.add(areaCol);

			ColumnModel provinceCol = ProvinceCellModel.getProvinceColumnModel(
					//MasterUtil.getNameOfColTranslated(I_ZZ_FormContact.Table_Name, I_ZZ_FormContact.COLUMNNAME_C_Region_ID)
					null
					, I_ZZ_FormContact.COLUMNNAME_C_Region_ID).required();
			cols.add(provinceCol);

			// After the province: its list depends on the selected province (MQA-438)
			ColumnModel municipalityCol = MunicipalityCellModel.getMunicipalityColumnModel(
					null
					, MunicipalityCellModel.COLUMNNAME_ZZ_Municipalities_ID).required();
			cols.add(municipalityCol);
		}

		if (showContact(addressType)) {
			ColumnModel nameSurnameCol = CellModel.getColModelForText("Name and Surname", I_ZZ_FormContact.COLUMNNAME_ContactName).required();
			cols.add(nameSurnameCol);

			ColumnModel designCol = CellModel.getColModelForText(
					MasterUtil.getNameOfColTranslated(I_ZZ_FormContact.Table_Name, I_ZZ_FormContact.COLUMNNAME_ZZ_Designation)
					, I_ZZ_FormContact.COLUMNNAME_ZZ_Designation
					).required();
			cols.add(designCol);
			
			ColumnModel telNumberCol = CellModel.getColModelForPhone("Tel Number", I_ZZ_FormContact.COLUMNNAME_Phone).required();
			cols.add(telNumberCol);

			ColumnModel alternativeNumberCol = CellModel.getColModelForPhone("Alternative Number", I_ZZ_FormContact.COLUMNNAME_Phone2).required();
			cols.add(alternativeNumberCol);

			ColumnModel emailCol = CellModel.getColModelForEmail("E-mail", I_ZZ_FormContact.COLUMNNAME_EMail).required();
			cols.add(emailCol);
		}

		TableModel addressFormBean = TableModel.getTableBean(TableModel.class, cols, false, I_ZZ_FormContact.Table_Name);
		addressFormBean.setSubSectionHeader(getAddressTitle(programType, addressType));
		addressFormBean.setDataType(addressType.toString());
		if (copyFrom != null) {
			addressFormBean.setSclass("formContact formContactCopy");
		}else{
			addressFormBean.setSclass("formContact");
		}
		
		
		if (beforeSave != null)
			addressFormBean.setBeforeSave(beforeSave);
		if (poSupplier != null)
			addressFormBean.setPoSupplier(poSupplier);

		final ColumnModel dupplicateColF = dupplicateCol;
		if (copyFrom != null) {
			addressFormBean.setDecoratorCell(rowModel -> {
				CellModel btDupplicate = rowModel.get(dupplicateColF);
				btDupplicate.setIconSclass("z-icon-fw z-icon-clone z-icon-solid");
			});
		}
		
		List<PO> savedDaos = null;
		if(applicationForm != null) {
			String where = String.format("%s = ? AND %s = ?",
					I_ZZ_FormContact.COLUMNNAME_ZZ_Application_Form_ID
					, I_ZZ_FormContact.COLUMNNAME_ZZ_ContactType);

			Query querySavedDaos = MTable.get(Env.getCtx(), X_ZZ_FormContact.Table_Name).createQuery(where, null);
			PO savedDao = querySavedDaos.setParameters(
					applicationForm.getZZ_Application_Form_ID()
					, addressFormBean.getDataType()).first();
			
			if (savedDao != null)
				savedDaos = List.of(savedDao);
		}

		addressFormBean.init(savedDaos);
		return addressFormBean;
	}

	private static boolean showSiteName(ProgramType programType, AddressType addressType) {
		return (programType != null && programType.isShowAddressSiteField())  || addressType == AddressType.VACATION;
	}

	private static boolean showLineAddress(ProgramType programType, AddressType addressType) {
		return addressType == AddressType.MAIN || addressType == AddressType.MAIN_ALTER
				|| addressType == AddressType.PHYSICAL || addressType == AddressType.VACATION;
	}

	private static boolean showPostalAddress(AddressType addressType) {
		return addressType == AddressType.POSTAL;
	}

	private static boolean showGeographicAddress(AddressType addressType) {
		return addressType == AddressType.MAIN || addressType == AddressType.MAIN_ALTER
				|| addressType == AddressType.PHYSICAL || addressType == AddressType.POSTAL
				|| addressType == AddressType.VACATION;
	}

	private static boolean showContact(AddressType addressType) {
		return addressType == AddressType.MAIN || addressType == AddressType.MAIN_ALTER
				|| addressType == AddressType.ORG || addressType == AddressType.ORG_ALTER
				|| addressType == AddressType.VACATION;
	}

	private static String getAddressTitle(ProgramType programType, AddressType addressType) {
		return addressType.getAddressTitle(programType, addressType == AddressType.MAIN_ALTER);
	}

	public static PO getSavedAddress(int parentId, String addressType, boolean isSdfAddress){
		Query savedDataQuery = MTable.get(Env.getCtx(), X_ZZPersonAddress.Table_Name)
				.createQuery(String.format("%s = ? AND %s = ?"
						, isSdfAddress ? X_ZZPersonAddress.COLUMNNAME_AD_User_ID : X_ZZPersonAddress.COLUMNNAME_C_BPartner_ID
						, I_ZZPersonAddress.COLUMNNAME_ZZAddressType), null);
		
		savedDataQuery.setParameters(parentId, addressType);

		savedDataQuery.setOrderBy(X_ZZPersonAddress.COLUMNNAME_Created + " DESC");
		
		return savedDataQuery.first();
		
	}
	
	public static X_ZZPersonAddress getNewAddress(String addressType) {
		X_ZZPersonAddress po = new X_ZZPersonAddress(Env.getCtx(), 0, null);
		po.setZZAddressType(addressType);
		
		return po;
	}
	
	public record SettingAddress (boolean isShowAddress, boolean isShowPostal, boolean isShowArea, boolean isShowProvince, TableModel copyto, String addressType) {
		public static SettingAddress getSimple(String addressType) {
			SettingAddress simpleSettingAddress = new SettingAddress(true, true, true, true, null, addressType);
			return simpleSettingAddress;
		}
		
		public static SettingAddress getSimple(String addressType, TableModel copyTo) {
			SettingAddress simpleSettingAddress = new SettingAddress(true, true, true, true, copyTo, addressType);
			return simpleSettingAddress;
		}
	}
	
	public record SettingTableMode (String header, String subHeader) {
		public static SettingTableMode getSimple(String title) {
			return new SettingTableMode(null, title);
		}
	}
	
	
	public static TableModel getAddressDetailComp(SettingTableMode settingTableModel, SettingAddress settingAddress) {
		List<ColumnModel> colsAddress = new ArrayList<>();
		
		ColumnModel complexSectionFarmCol = CellModel.getColModelForText(
				MasterUtil.getDescOfColTranslated(I_ZZPersonAddress.Table_Name, I_ZZPersonAddress.COLUMNNAME_ZZComplexSectionFarm)
				, I_C_Location.COLUMNNAME_Address2
				);
		colsAddress.add(complexSectionFarmCol);
		
		if (settingAddress.isShowAddress()) {
			ColumnModel physicalAddress1Col = CellModel.getColModelForText(
					MasterUtil.getNameOfColTranslated(I_ZZPersonAddress.Table_Name, I_ZZPersonAddress.COLUMNNAME_Address1)
					, I_C_Location.COLUMNNAME_Address1
					).required();
			colsAddress.add(physicalAddress1Col);
		}
		
		if (settingAddress.isShowPostal) {
			ColumnModel physicalCodeCol = PostalCellModel.getPostalColumnModel(
					null
					, I_C_Location.COLUMNNAME_Postal
					).required();
			colsAddress.add(physicalCodeCol);
		}
		
		if (settingAddress.isShowArea()) {
			ColumnModel physicalAreaCol = AreaCellModel.getAreaColumnModel(
					null
					, I_C_Location.COLUMNNAME_C_City_ID).required();
			colsAddress.add(physicalAreaCol);
		}
		
		if (settingAddress.isShowProvince()) {
			ColumnModel physicalProvinceCol = ProvinceCellModel.getProvinceColumnModel(
					null
					, I_C_Location.COLUMNNAME_C_Region_ID).required();
			colsAddress.add(physicalProvinceCol);

			// After the province: its list depends on the selected province (MQA-438)
			ColumnModel municipalityCol = MunicipalityCellModel.getMunicipalityColumnModel(
					null
					, MunicipalityCellModel.COLUMNNAME_ZZ_Municipalities_ID).required();
			colsAddress.add(municipalityCol);
		}
		
		ColumnModel dupplicateCol = null;
		if (settingAddress.copyto() != null) {
			dupplicateCol = CellModel.getColModelForGenericCell("Use Physical Address For Postal Address?", null, CellModel.BUTTON_CELL);
			dupplicateCol.setShowTitle(false);
			
			dupplicateCol.setEventHandle((inputEvent, cellModel) -> {
					TableModel tmPostalAddress = settingAddress.copyto();
					RowModel physicalRow = cellModel.getRowModel();
					RowModel postalRow = tmPostalAddress.getRow();
					for (ColumnModel physicalColModel : cellModel.getTableModel().getColumnInfos()) {
						for (ColumnModel postalColModel : tmPostalAddress.getColumnInfos()) {
							if (physicalColModel.getDaoPropertyName() != null && 
									StringUtils.equals(postalColModel.getDaoPropertyName(), physicalColModel.getDaoPropertyName())) {
								postalRow.get(postalColModel).setValue(physicalRow.get(physicalColModel).getValue());
								break;
							}
						}
					}
			});
			
			colsAddress.add(dupplicateCol);
		}
		
		TableModel addressDetailBean = TableModel.getTableBean(TableModel.class, colsAddress, false, I_C_Location.Table_Name);
		addressDetailBean.setSclass(settingAddress.addressType() + " srd-address");
	
		addressDetailBean.setSubSectionHeader(settingTableModel.subHeader());
		
		final ColumnModel dupplicateColF = dupplicateCol;
		if (settingAddress.copyto() != null) {
			addressDetailBean.setDecoratorCell(rowModel -> {
				CellModel btDupplicate = rowModel.get(dupplicateColF);
				btDupplicate.setIconSclass("z-icon-fw z-icon-clone z-icon-solid");
			});
		}
		
		addressDetailBean.init();
	
		return addressDetailBean;
		
	}
	
	public static TableModel getAddressDetailComp(String prefixName, String addressType, String subHeader, TableModel copyto) {
		prefixName = "";
		List<ColumnModel> colsAddress = new ArrayList<>();
		
		ColumnModel complexSectionFarmCol = CellModel.getColModelForText(
				prefixName + MasterUtil.getDescOfColTranslated(I_ZZPersonAddress.Table_Name, I_ZZPersonAddress.COLUMNNAME_ZZComplexSectionFarm)
				, I_ZZPersonAddress.COLUMNNAME_ZZComplexSectionFarm
				);
		colsAddress.add(complexSectionFarmCol);
		
		ColumnModel physicalAddress1Col = CellModel.getColModelForText(
				prefixName + MasterUtil.getNameOfColTranslated(I_ZZPersonAddress.Table_Name, I_ZZPersonAddress.COLUMNNAME_Address1)
				, I_ZZPersonAddress.COLUMNNAME_Address1
				).required();
		colsAddress.add(physicalAddress1Col);
	
		ColumnModel physicalCodeCol = PostalCellModel.getPostalColumnModel(
				null
				, I_ZZPersonAddress.COLUMNNAME_Postal
				).required();
		colsAddress.add(physicalCodeCol);
	
		ColumnModel physicalAreaCol = AreaCellModel.getAreaColumnModel(
				null
				, I_ZZPersonAddress.COLUMNNAME_C_City_ID).required();
		colsAddress.add(physicalAreaCol);
		
		ColumnModel physicalProvinceCol = ProvinceCellModel.getProvinceColumnModel(
				null
				, I_ZZPersonAddress.COLUMNNAME_C_Region_ID).required();
		colsAddress.add(physicalProvinceCol);

		// After the province: its list depends on the selected province (MQA-438)
		ColumnModel municipalityCol = MunicipalityCellModel.getMunicipalityColumnModel(
				null
				, MunicipalityCellModel.COLUMNNAME_ZZ_Municipalities_ID).required();
		colsAddress.add(municipalityCol);
	
		ColumnModel dupplicateCol = null;
		if (copyto != null) {
			dupplicateCol = CellModel.getColModelForGenericCell("Use Physical Address For Postal Address?", null, CellModel.BUTTON_CELL);
			dupplicateCol.setShowTitle(false);
			
			dupplicateCol.setEventHandle((inputEvent, cellModel) -> {
				
					RowModel physicalRow = cellModel.getRowModel();
					RowModel postalRow = copyto.getRow();
					for (ColumnModel physicalColModel : cellModel.getTableModel().getColumnInfos()) {
						for (ColumnModel postalColModel : copyto.getColumnInfos()) {
							if (physicalColModel.getDaoPropertyName() != null && StringUtils.equals(postalColModel.getDaoPropertyName(), physicalColModel.getDaoPropertyName())) {
								postalRow.get(postalColModel).setValue(physicalRow.get(physicalColModel).getValue());
								break;
							}
						}
					}
			});
			
			colsAddress.add(dupplicateCol);
		}
		
		TableModel addressDetailBean = TableModel.getTableBean(TableModel.class, colsAddress, false, I_ZZPersonAddress.Table_Name);
		addressDetailBean.setSclass(addressType + " srd-address");
	
		addressDetailBean.setSubSectionHeader(subHeader);
		addressDetailBean.setDataType(addressType);
		final ColumnModel dupplicateColF = dupplicateCol;
		if (copyto != null) {
			addressDetailBean.setDecoratorCell(rowModel -> {
				CellModel btDupplicate = rowModel.get(dupplicateColF);
				btDupplicate.setIconSclass("z-icon-fw z-icon-clone z-icon-solid");
			});
		}
		
		
		addressDetailBean.init();
	
		return addressDetailBean;
	}

	/**
	 * Populate date of birth and gender from a 13-digit RSA ID number.
	 * Shared by the SDF, Learner and Assessor forms.
	 * @param lockFields when true, a populated column is made read-only
	 */
	public static void autoPopulateDobAndGender(String idNumber, RowModel rowModel,
			ColumnModel dobCol, ColumnModel genderCol, boolean lockFields) {
		if (idNumber == null || rowModel == null)
			return;
		String idString = idNumber.trim();

		Timestamp dob = MasterUtil.getDobFromId(idString);
		if (dob != null && dobCol != null) {
			CellModel dobCell = rowModel.get(dobCol);
			if (dobCell != null) {
				dobCell.setValue(dob);
				if (lockFields)
					dobCol.setReadonly(true);
			}
		}

		String genderCode = MasterUtil.getGenderFromId(idString);
		if (genderCode != null && genderCol != null) {
			ValueNamePair genderVal = MasterUtil.getLkpGenders().stream()
					.filter(v -> v.getValue().equals(genderCode))
					.findFirst().orElse(null);
			CellModel genderCell = rowModel.get(genderCol);
			if (genderCell != null && genderVal != null) {
				genderCell.setValue(genderVal);
				if (lockFields)
					genderCol.setReadonly(true);
			}
		}
	}
}
