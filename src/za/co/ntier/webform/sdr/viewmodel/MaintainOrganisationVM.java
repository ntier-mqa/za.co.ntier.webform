package za.co.ntier.webform.sdr.viewmodel;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.apache.commons.lang3.StringUtils;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.model.X_AD_User;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.ValueNamePair;
import org.zkoss.bind.annotation.ExecutionArgParam;
import org.zkoss.bind.annotation.Init;

import com.google.common.base.Objects;

import za.co.ntier.api.model.I_AD_User;
import za.co.ntier.api.model.I_C_BPartner;
import za.co.ntier.api.model.I_ZZOrgTrainingCommittee;
import za.co.ntier.api.model.I_ZZOrganisationLinkage;
import za.co.ntier.api.model.I_ZZPersonAddress;
import za.co.ntier.api.model.MBPartner_New;
import za.co.ntier.api.model.MUser_New;
import za.co.ntier.api.model.X_ZZOrgTrainingCommittee;
import za.co.ntier.api.model.X_ZZOrganisationLinkage;
import za.co.ntier.api.model.X_ZZPersonAddress;
import za.co.ntier.api.model.X_ZZSdfOrganisation;
import za.co.ntier.webform.form.MasterUtil;
import za.co.ntier.webform.form.MenuContextInfo;
import za.co.ntier.webform.form.WebForm;
import za.co.ntier.webform.sdr.component.bean.CellModel;
import za.co.ntier.webform.sdr.component.bean.CellModel.InputCheckResult;
import za.co.ntier.webform.sdr.component.bean.ColumnModel;
import za.co.ntier.webform.sdr.component.bean.ISaveForm;
import za.co.ntier.webform.sdr.component.bean.RowModel;
import za.co.ntier.webform.sdr.component.bean.TableModel;
import za.co.ntier.webform.sdr.component.bean.TableModel.CommandSetting;
import za.co.ntier.webform.sdr.component.bean.TableModel.DaoManage;
import za.co.ntier.webform.sdr.component.bean.TableModel.RowDbEventArgs;
import za.co.ntier.webform.sdr.component.bean.TableModel.ViewType;
import za.co.ntier.webform.sdr.component.bean.cell.IDCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.ListCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.UploadCellModel;
import za.co.ntier.webform.sdr.component.bean.column.ListColumnModel;
import za.co.ntier.webform.sdr.component.tab.bean.NavTab;
import za.co.ntier.webform.sdr.component.tab.bean.NavTabPanel;
import za.co.ntier.webform.sdr.component.util.BuildFormUtil;
import za.co.ntier.webform.sdr.component.util.OrgAddressLocationSync;

public class MaintainOrganisationVM extends BaseAppVM {
	private TableModel names;
	private TableModel physicalAddress;
	private TableModel postalAddress;
	private TableModel contactTableModel;
	
	MBPartner_New orgPO;
	
	private NavTab mainTab;
	
	@Init(superclass = true)
	public void init(@ExecutionArgParam(WebForm.menuContextInfoKey) MenuContextInfo menuContextInfo){
		
		initMaintab();
		
		readOnly = isViewOnlyLink(menuContextInfo.getRecordID());
		if (readOnly) {
			applyReadOnly();
		}
		
		MBPartner_New sOrgPO = initOrg(menuContextInfo);
		
		/*if (sOrgPO != null)
			names.getRow().get(sdlNoCol).setValue(sOrgPO.getValue());
			*/
		loadDataFollowOrg(sOrgPO);
	}
	
	private MBPartner_New initOrg(MenuContextInfo menuContextInfo) {
		int sdfOrganisationID = menuContextInfo.getRecordID();
		
		if (sdfOrganisationID > 0) {
			Query orgPOQuery = MTable.get(Env.getCtx(), I_C_BPartner.Table_Name)
					.createQuery(String.format("%s.%s = ?", X_ZZSdfOrganisation.Table_Name, X_ZZSdfOrganisation.COLUMNNAME_ZZSdfOrganisation_ID), null);
					
			orgPOQuery.addJoinClause(String.format("INNER JOIN %s ON (%s.%s = %s.%s)",
					X_ZZSdfOrganisation.Table_Name,
					X_ZZSdfOrganisation.Table_Name,
					X_ZZSdfOrganisation.COLUMNNAME_C_BPartner_ID,
					I_C_BPartner.Table_Name,
					X_ZZSdfOrganisation.COLUMNNAME_C_BPartner_ID));
			orgPOQuery.setParameters(sdfOrganisationID);
			
			return orgPOQuery.first();
			
		}
	
		return null;
	}

	TableModel tmGeneralDetail;
	
	private void initMaintab(){
		names = initNames();
		
		mainTab = new NavTab();
		
		NavTabPanel generalDetailTab = new NavTabPanel(mainTab);
		generalDetailTab.setTabTitle("GENERAL DETAILS");
		// new component
		tmGeneralDetail = initGeneralDetailComp();
		generalDetailTab.getCompModel().add(tmGeneralDetail);
		
		NavTabPanel contactDetailTab = new NavTabPanel(mainTab);
		contactDetailTab.setTabTitle("OTHER CONTACT DETAILS");
		// new component
		contactTableModel = initContactDetailComp();
		contactTableModel.setViewModel(TableModel.ViewType.VIEW_CARD);
		contactDetailTab.getCompModel().add(contactTableModel);
		
		// address tab
		NavTabPanel addressDetailTab = new NavTabPanel(mainTab);
		addressDetailTab.setSclass("address");
		addressDetailTab.setTabTitle("ADDRESS DETAILS");
		
		postalAddress = BuildFormUtil.getAddressDetailComp("Postal ", "Postal", "Postal", null);
		postalAddress.setPoSupplier(rowModel -> {
			X_ZZPersonAddress address = BuildFormUtil.getNewAddress(rowModel.getTableModel().getDataType());
			address.setC_BPartner_ID(orgPO.getC_BPartner_ID());
			return address;
		});
		
		physicalAddress = BuildFormUtil.getAddressDetailComp("Physical ", "Physical", "Physical", postalAddress);
		physicalAddress.setPoSupplier(rowModel -> {
			X_ZZPersonAddress address = BuildFormUtil.getNewAddress(rowModel.getTableModel().getDataType());
			address.setC_BPartner_ID(orgPO.getC_BPartner_ID());
			return address;
		});
		
		
		// after the ZZPersonAddress row is saved, replace the BP location if the address changed
		Function<RowDbEventArgs, Boolean> syncBpLocation = args -> {
			if (args.isPOEven() && args.po() != null
					&& I_ZZPersonAddress.Table_Name.equals(args.po().get_TableName())) {
				OrgAddressLocationSync.syncToBpLocation(args.po(), args.trxName());
			}
			return true;
		};
		physicalAddress.setAfterSave(syncBpLocation);
		postalAddress.setAfterSave(syncBpLocation);

		addressDetailTab.getCompModel().add(physicalAddress);
		//addressDetailTab.getCompModel().add(BuildFormUtil.getAddressControlComp(physicalAddress, postalAddress));
		addressDetailTab.getCompModel().add(postalAddress);
		
		initChildOrg();
		
		initTrainingCommittee();
	}

	private void loadDataFollowOrg(MBPartner_New orgPO) {
		if (orgPO == null)
			return;
		
		this.orgPO = orgPO;
		
		if (orgDaoManage == null) {
			orgDaoManage = new DaoManage();
		}
		
		orgDaoManage.setDao(orgPO);
		
		// show/hidden child tab follow org type
		visiableChildOrg(orgPO.getZZOrganisationType());
		
		// load org contact 
		Query contactQuery = MTable.get(Env.getCtx(), org.compiere.model.I_AD_User.Table_Name)
				.createQuery(
						String.format("%s = ?", I_AD_User.COLUMNNAME_C_BPartner_ID), null);
		contactQuery.setParameters(orgPO.getC_BPartner_ID());
		List<PO> contacts = contactQuery.list();
		populateLegacyContactTitles(contacts);
		
		contactTableModel.reset(contacts);
		
		// init name
		names.reloadDao();
		
		// reload general detail
		tmGeneralDetail.reloadDao();
		
		// reload address - the BP location ("Business Address"/"Postal Address") is the master
		loadAddressFromBpLocation(physicalAddress);
		loadAddressFromBpLocation(postalAddress);
		
		// load TrainingCommittee
		Query trainingCommitteeQuery = MTable.get(Env.getCtx(), I_ZZOrgTrainingCommittee.Table_Name)
				.createQuery(
						String.format("%s = ?", I_ZZOrgTrainingCommittee.COLUMNNAME_C_BPartner_ID), null);
		trainingCommitteeQuery.setParameters(orgPO.getC_BPartner_ID());
		List<PO> trainingCommittees = trainingCommitteeQuery.list();
		
		tmTrainingCommittee.reset(trainingCommittees);
		
	}
	
	/**
	 * Show the BP's location of this type in the address block (falling back to the saved
	 * ZZPersonAddress when the BP has none). The values are only placed on the PO in memory;
	 * they are saved, and the BP location replaced if changed, when the form is saved.
	 */
	private void loadAddressFromBpLocation(TableModel addressModel) {
		String addressType = addressModel.getDataType();
		PO address = BuildFormUtil.getSavedAddress(orgPO.getC_BPartner_ID(), addressType, false);
		boolean isNew = address == null;
		if (isNew) {
			X_ZZPersonAddress newAddress = BuildFormUtil.getNewAddress(addressType);
			newAddress.setC_BPartner_ID(orgPO.getC_BPartner_ID());
			address = newAddress;
		}
		boolean fromBp = OrgAddressLocationSync.applyBpLocation(orgPO.getC_BPartner_ID(), addressType, address);
		addressModel.getRow().setDataOneRow(isNew && !fromBp ? null : address);
		addressModel.reloadDao();
	}

	private void populateLegacyContactTitles(List<PO> contacts) {
		if (contacts == null || contacts.isEmpty()) {
			return;
		}
		List<ValueNamePair> titleOptions = MasterUtil.getLkpTitleLists();
		for (PO contactPo : contacts) {
			if (contactPo instanceof MUser_New user
					&& StringUtils.isBlank(user.getZZLkpTitle())
					&& StringUtils.isNotBlank(user.getTitle())) {
				String legacyTitle = user.getTitle().trim().replaceAll("\\.+$", "");
				titleOptions.stream()
						.filter(v -> v.getValue().equalsIgnoreCase(legacyTitle)
								|| v.getName().equalsIgnoreCase(legacyTitle))
						.findFirst()
						.ifPresent(v -> user.setZZLkpTitle(v.getValue()));
			}
		}
	}

	private TableModel initContactDetailComp() {
		List<ColumnModel> cols = new ArrayList<>();
		
		ColumnModel titleCol = ListCellModel.getLkpTitleColumnModel();
		cols.add(titleCol);
		
		ColumnModel firstNameCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(I_AD_User.Table_Name, I_AD_User.COLUMNNAME_ZZFirstName)
				, I_AD_User.COLUMNNAME_ZZFirstName
				).required()
				;
		cols.add(firstNameCol);
		
		ColumnModel lastNameCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(I_AD_User.Table_Name, I_AD_User.COLUMNNAME_ZZSurname)
				, I_AD_User.COLUMNNAME_ZZSurname
				).required()
				;
		cols.add(lastNameCol);
		
		
		ColumnModel designationCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(I_AD_User.Table_Name, I_AD_User.COLUMNNAME_ZZ_Designation)
				, I_AD_User.COLUMNNAME_ZZ_Designation
				).required()
				;
		cols.add(designationCol);
		
		ColumnModel cellPhoneNumberCol = CellModel.getColModelForPhone(
				MasterUtil.getNameOfColTranslated(I_AD_User.Table_Name, I_AD_User.COLUMNNAME_Phone)
				, I_AD_User.COLUMNNAME_Phone
				).required()
				;
		cols.add(cellPhoneNumberCol);
		
		ColumnModel telephoneNumberCol = CellModel.getColModelForPhone(
				MasterUtil.getNameOfColTranslated(I_AD_User.Table_Name, I_AD_User.COLUMNNAME_Phone2)
				, I_AD_User.COLUMNNAME_Phone2
				);
		cols.add(telephoneNumberCol);

		/*ColumnModel orgFaxCol = CellModel.getColModelForPhone(
				MasterUtil.getNameOfColTranslated(I_AD_User.Table_Name, I_AD_User.COLUMNNAME_Fax)
				, I_AD_User.COLUMNNAME_Fax
				);
		cols.add(orgFaxCol);*/
		
		ColumnModel emailCol = CellModel.getColModelForEmail(
				MasterUtil.getNameOfColTranslated(I_AD_User.Table_Name, I_AD_User.COLUMNNAME_EMail)
				, I_AD_User.COLUMNNAME_EMail
				).required();
		cols.add(emailCol);
		
		/*ColumnModel provinceCol = ProvinceCellModel.getProvinceColumnModel(
				MasterUtil.getNameOfColTranslated(I_ZZ_FormContact.Table_Name, I_ZZ_FormContact.COLUMNNAME_C_Region_ID)
				, I_C_Location.COLUMNNAME_C_Region_ID)
				.required()
				.setTableName(I_C_Location.Table_Name);
		cols.add(provinceCol);
		
		
		X_C_Location location;
		orgPO.getLocations(true);
		X_C_BPartner_Location bpLocation = orgPO.getPrimaryC_BPartner_Location();
		if (bpLocation != null) {
			if (bpLocation.getC_Location_ID() > 0) {
				location = (X_C_Location)bpLocation.getC_Location();
				orgDaoManage.setDao(location);
			}
		}
		
		orgDaoManage.setPoSupplier(I_C_Location.Table_Name, daoManage -> {
			X_C_BPartner_Location bpLocationx = orgPO.getPrimaryC_BPartner_Location();
			if (bpLocationx == null) {
				bpLocationx = new X_C_BPartner_Location(Env.getCtx(), 0, daoManage.getTrxName());
				bpLocationx.setC_BPartner_ID(orgPO.getC_BPartner_ID());
			}
			
			X_C_Location locationx = new X_C_Location(Env.getCtx(), 0, daoManage.getTrxName());
			locationx.saveEx();
			bpLocationx.setC_Location_ID(locationx.getC_Location_ID());
			bpLocationx.saveEx();
			
			return locationx;
		});*/
		TableModel orgContactDetailBean = TableModel.getTableBean(TableModel.class, cols, false, I_AD_User.Table_Name);
		orgContactDetailBean.setSclass("srd-org-contact");
		
		orgContactDetailBean.setPoSupplier(rowModel -> {
			MUser_New nContact = new MUser_New(Env.getCtx(), 0, null);
			nContact.setAD_Org_ID(0);
			checkOrg();
			nContact.setC_BPartner_ID(orgPO.getC_BPartner_ID());
			nContact.setNotificationType(X_AD_User.NOTIFICATIONTYPE_EMailPlusNotice);
			return nContact; 
		});
		
		orgContactDetailBean.setBeforeSave((rowDbEventArgs) -> {
			if (rowDbEventArgs.isPOEven() && rowDbEventArgs.po().get_TableName().equals(I_AD_User.Table_Name)) {
				MUser_New user = (MUser_New)rowDbEventArgs.po();
				if (user.getName() == null) {
					user.setName(user.getZZFirstName());
				}
				if (StringUtils.isNotBlank(user.getZZLkpTitle())) {
					user.setTitle(user.getZZLkpTitle());
				}
			}
			
			return true;
		});
		
		orgContactDetailBean.init(null);
		
		return orgContactDetailBean;
	}

	/** True when the organisation is opened from a link that may only view it (MQA-464). */
	private boolean readOnly = false;

	public boolean isReadOnly() {
		return readOnly;
	}

	/**
	 * Only the organisation's Primary SDF may change its details. The form is opened from the SDF's
	 * own ZZSdfOrganisation link (Record_ID); any role other than Primary - i.e. a Secondary SDF -
	 * gets the details view-only.
	 */
	private boolean isViewOnlyLink(int sdfOrganisationID) {
		if (sdfOrganisationID <= 0) {
			return false;
		}
		String role = DB.getSQLValueStringEx(null,
				"SELECT " + X_ZZSdfOrganisation.COLUMNNAME_ZZSdfRoleType
				+ " FROM " + X_ZZSdfOrganisation.Table_Name
				+ " WHERE " + X_ZZSdfOrganisation.COLUMNNAME_ZZSdfOrganisation_ID + " = ?",
				sdfOrganisationID);
		return !X_ZZSdfOrganisation.ZZSDFROLETYPE_PrimarySDF.equals(role);
	}

	/** Makes the header and every tab's tables view-only (see TableModel.setReadonly). */
	private void applyReadOnly() {
		names.setReadonly(true);
		for (NavTabPanel panel : mainTab.getTabPanelModel()) {
			for (Object comp : panel.getCompModel()) {
				if (comp instanceof TableModel tm) {
					tm.setReadonly(true);
				}
			}
		}
	}

	private void checkOrg () {
		if (orgPO == null)
			throw new AdempiereException(Msg.getMsg(Env.getCtx(), "ZZMaintainOrgMissingOrg"));
	}
	
	private TableModel initGeneralDetailComp() {
		List<ColumnModel> cols = new ArrayList<>();
		
		ColumnModel orgRegistrationNumTypeCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(I_C_BPartner.Table_Name, I_C_BPartner.COLUMNNAME_ZZOrgRegistrationNumberType)
				, I_C_BPartner.COLUMNNAME_ZZOrgRegistrationNumberType
				, MasterUtil.getOrganisationRegistrationNumberType()
				, title -> {return title.getName();}
				, title -> {return title.getValue();}
			).setzClass(ValueNamePair.class).required();
		cols.add(orgRegistrationNumTypeCol);

		ColumnModel sdlNumTypeCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(I_C_BPartner.Table_Name, I_C_BPartner.COLUMNNAME_ZZLevyNumberType)
				, I_C_BPartner.COLUMNNAME_ZZLevyNumberType
				, MasterUtil.getLevyNumberType()
				, title -> {return title.getName();}
				, title -> {return title.getValue();}
			).setzClass(ValueNamePair.class).required();
		cols.add(sdlNumTypeCol);
		
		ColumnModel registrationNumCol = CellModel.getColModelForText(
				Msg.getElement(Env.getCtx(), "ZZOrgReferenceNo")
				, I_C_BPartner.COLUMNNAME_ReferenceNo
			).setReadonly(true);
		cols.add(registrationNumCol);
		
		ColumnModel sarsNumCol = CellModel.getColModelForText(
				Msg.getElement(Env.getCtx(), "ZZPayeNumber")
				, I_C_BPartner.COLUMNNAME_ZZSarsNumber
			).setDigitsOnly(true).required();
		sarsNumCol.setValidateHandle(BuildFormUtil.DIGITS_ONLY_VALIDATOR);
		cols.add(sarsNumCol);
		
		ColumnModel numOfEmpCol = CellModel.getColModelForPositiveNumber(
				MasterUtil.getNameOfColTranslated(I_C_BPartner.Table_Name, I_C_BPartner.COLUMNNAME_ZZ_Number_Of_Employees)
				, I_C_BPartner.COLUMNNAME_ZZ_Number_Of_Employees
			).required();
		cols.add(numOfEmpCol);
		
		ColumnModel numOfEmpProfileCol = CellModel.getColModelForPositiveNumber(
				MasterUtil.getDescOfColTranslated(I_C_BPartner.Table_Name, I_C_BPartner.COLUMNNAME_ZZNumberOfEmployeesProfile)
				, I_C_BPartner.COLUMNNAME_ZZNumberOfEmployeesProfile
			);
		cols.add(numOfEmpProfileCol);
				
		ColumnModel terminatedEmpCol = CellModel.getColModelForPositiveNumber(
				MasterUtil.getNameOfColTranslated(I_C_BPartner.Table_Name, I_C_BPartner.COLUMNNAME_ZZTerminatedEmployees)
				, I_C_BPartner.COLUMNNAME_ZZTerminatedEmployees
			).required();
		cols.add(terminatedEmpCol);
		
		ColumnModel sicCodeCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(I_C_BPartner.Table_Name, I_C_BPartner.COLUMNNAME_ZZSicCode)
				, I_C_BPartner.COLUMNNAME_ZZSicCode
				, MasterUtil.getSicCode()
				, title -> {return title.getValue() + " - " + title.getName();}
				, title -> {return title.getValue();}
			).setzClass(ValueNamePair.class).required();
		cols.add(sicCodeCol);
		
		ColumnModel subSectorCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(I_C_BPartner.Table_Name, I_C_BPartner.COLUMNNAME_ZZSubSector)
				, I_C_BPartner.COLUMNNAME_ZZSubSector
				, MasterUtil.getSubSector()
				, title -> {return title.getName();}
				, title -> {return title.getValue();}
			).setzClass(ValueNamePair.class).required();
		cols.add(subSectorCol);
		
		

		
		ListColumnModel<ValueNamePair> unionisedCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(I_C_BPartner.Table_Name, I_C_BPartner.COLUMNNAME_ZZUnionised), 
				I_C_BPartner.COLUMNNAME_ZZUnionised,
				MasterUtil.getYesNoList(),
				ref -> {return ref.getName();},
				ref -> {return ref.getValue();},
				CellModel.RADIO_CELL
				).setzClass(ValueNamePair.class);
		unionisedCol.required();
		
		cols.add(unionisedCol);
		
		
		ColumnModel orgTypeCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(I_C_BPartner.Table_Name, I_C_BPartner.COLUMNNAME_ZZOrganisationType)
				, I_C_BPartner.COLUMNNAME_ZZOrganisationType
				, MasterUtil.getOrganisationType()
				, title -> {return title.getName();}
				, title -> {return title.getValue();}
			).setzClass(ValueNamePair.class).required();
		cols.add(orgTypeCol);
		
		orgTypeCol.setEventHandle((event, cellModel) -> {

			visiableChildOrg((String)cellModel.getValue());
			
		});
		
		ColumnModel chamberCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(I_C_BPartner.Table_Name, I_C_BPartner.COLUMNNAME_ZZChamberCode)
				, I_C_BPartner.COLUMNNAME_ZZChamberCode
				, MasterUtil.getChamberCode()
				, title -> {return title.getName();}
				, title -> {return title.getValue();}
			).setzClass(ValueNamePair.class).required();
		cols.add(chamberCol);
		
		TableModel orgGeneralDetailBean = TableModel.getTableBean(TableModel.class, cols, false, I_C_BPartner.Table_Name);
		orgGeneralDetailBean.setSclass("srd-org-general");
		
		orgGeneralDetailBean.setDaoManage(orgDaoManage);
		
		orgGeneralDetailBean.init();
		
		return orgGeneralDetailBean;
	}

	private void visiableChildOrg(String orgType) {
		if ("Parent".equals(orgType) &&
				!mainTab.getTabPanelModel().contains(childTabPanel)){
			mainTab.getTabPanelModel().add(childTabPanel);
		}else if (!"Parent".equals(orgType) &&
				mainTab.getTabPanelModel().contains(childTabPanel))
				mainTab.getTabPanelModel().remove(childTabPanel);
		
		if (orgPO != null && "Parent".equals(orgType)){
			Query childOrgQuery = MTable.get(Env.getCtx(), I_ZZOrganisationLinkage.Table_Name)
					.createQuery(String.format("%s = ?", I_ZZOrganisationLinkage.COLUMNNAME_BPartner_Parent_ID), null); 
			childOrgQuery.setParameters(orgPO.getC_BPartner_ID());
			List<PO> saveds = childOrgQuery.list();
			
			((TableModel)childTabPanel.getCompModel().get(0)).reset(saveds);
		}
		
		
	}

	void initChildOrg() {
		childTabPanel = new NavTabPanel(mainTab);
		childTabPanel.setTabTitle("CHILD ORGANISATION");
		
		List<ColumnModel> cols = new ArrayList<ColumnModel>();
		
		/*
		 * ColumnModel startDateCol = CellModel.getColModelForPositiveNumber(
		 * MasterUtil.getNameOfColTranslated(I_ZZOrganisationLinkage.Table_Name,
		 * I_ZZOrganisationLinkage.COLUMNNAME_ZZLinkStartYear) ,
		 * I_ZZOrganisationLinkage.COLUMNNAME_ZZLinkStartYear ).required()
		 * .setTableName(I_ZZOrganisationLinkage.Table_Name);
		 * 
		 * cols.add(startDateCol);
		 * 
		 * ColumnModel endDateCol = CellModel.getColModelForPositiveNumber(
		 * MasterUtil.getNameOfColTranslated(I_ZZOrganisationLinkage.Table_Name,
		 * I_ZZOrganisationLinkage.COLUMNNAME_ZZLinkEndYear) ,
		 * I_ZZOrganisationLinkage.COLUMNNAME_ZZLinkEndYear )
		 * .setTableName(I_ZZOrganisationLinkage.Table_Name);
		 * 
		 * cols.add(endDateCol);
		 * 
		 * startDateCol.setValidateHandle((cellModel, validateMsgs) -> { //Integer
		 * startYear = (Integer)cellModel.getDirtyValue();
		 * 
		 * //Integer erndYear =
		 * (Integer)cellModel.getRowModel().get(endDateCol).getDirtyValue(); });
		 * 
		 * endDateCol.setValidateHandle((cellModel, validateMsgs) -> { //Integer endYear
		 * = (Integer)cellModel.getDirtyValue();
		 * 
		 * //Integer startYear =
		 * (Integer)cellModel.getRowModel().get(startDateCol).getDirtyValue(); });
		 */
		
		ColumnModel childSdlNoCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(I_ZZOrganisationLinkage.Table_Name, I_ZZOrganisationLinkage.COLUMNNAME_ZZ_SDL_No)
				, I_ZZOrganisationLinkage.COLUMNNAME_ZZ_SDL_No
			).setMandatory(true);
		
		cols.add(childSdlNoCol);
		
		ColumnModel legaNameCol = CellModel.getColModelForLabel(
				Msg.getElement(Env.getCtx(), "ZZLegalName")
			);
		
		cols.add(legaNameCol);
		
		ColumnModel tradeNameCol = CellModel.getColModelForLabel(
				Msg.getElement(Env.getCtx(), "ZZTradeName")
			);
		
		cols.add(tradeNameCol);
		
		
		// Parent Uploads decides whether this parent uploads and submits the WSP/ATR on this
		// child's behalf (Yes) or the child does its own (No). Mandatory with no default, so the
		// SDF has to make the call per child rather than inheriting one by omission.
		//
		// The header is hardcoded rather than resolved from an AD element: it is specific to this
		// grid and asks the question from the CHILD's point of view, while AD_Column.Name
		// ("Parent Uploads") still correctly describes the stored value for the back office.
		// The two are opposites - hence the valueConvert inversion below.
		ListColumnModel<ValueNamePair> parentUploadCol = ListCellModel.getListColumnModel(
				"Separate WSP-ATR?",
				I_ZZOrganisationLinkage.COLUMNNAME_ZZ_Parent_Uploads,
				MasterUtil.getYesNoList(),
				ref -> {return ref.getName();},
				// The column is displayed as "Separate WSP-ATR?" but stored as ZZ_Parent_Uploads,
				// which means the opposite: a child doing its OWN separate WSP-ATR is precisely a
				// child the parent does NOT upload for. So the value is inverted here, at the
				// persistence boundary, leaving the stored semantics (and every SQL predicate
				// that reads them) untouched.
				//
				// ListCellModel uses valueConvert in both directions - getSelectedID() on save and
				// setValue() to match the stored value back to a radio on load - so this single
				// lambda inverts reading and writing symmetrically.
				ref -> {
					return X_ZZOrganisationLinkage.ZZ_PARENT_UPLOADS_Yes.equals(ref.getValue())
							? X_ZZOrganisationLinkage.ZZ_PARENT_UPLOADS_No
							: X_ZZOrganisationLinkage.ZZ_PARENT_UPLOADS_Yes;
				},
				CellModel.RADIO_CELL
				).setzClass(ValueNamePair.class);
		parentUploadCol.required();

		cols.add(parentUploadCol);
		
		// Button caption only (the 1st argument is the column header, deliberately blank).
		// "Upload" is dropped from it now that the Upload column above owns that word.
		ColumnModel linkRequestCol = UploadCellModel.getUploadColumnModel("", null, null,
				"Link Request");
			
		cols.add(linkRequestCol);
		
		childSdlNoCol.addCellPropertyChangeListener(evt -> {
			CellModel sdlNoCell = (CellModel)evt.getSource();
			RowModel row = sdlNoCell.getRowModel();
			CellModel legaNameCell = row.get(legaNameCol);
			CellModel tradeNameCell = row.get(tradeNameCol);
			
			
			if (sdlNoCell.getValue() == null) {
				legaNameCell.setValue(null);
				tradeNameCell.setValue(null);
				
			}else {
				MBPartner_New childOrg = MBPartner_New.get(Env.getCtx(), (String)sdlNoCell.getValue());
				legaNameCell.setValue(childOrg.getName());
				tradeNameCell.setValue(childOrg.getName2());
				
			}
		});
		
		childSdlNoCol.setValidateHandle((cellModel, messages) -> {
			RowModel row = cellModel.getRowModel();
			CellModel legaNameCell = row.get(legaNameCol);
			CellModel tradeNameCell = row.get(tradeNameCol);
			
			
			String dirtyValue = (String)cellModel.getDirtyValue();
			MBPartner_New childOrg = null;
			if (StringUtils.isNoneEmpty(dirtyValue)) {
				childOrg = MBPartner_New.get(Env.getCtx(), dirtyValue);
				if (childOrg == null) {
					messages.add(Msg.getMsg(Env.getCtx(), "ZZMaintainOrgChildOrgNotFound"));
				}
			}
			
			if (childOrg == null) {
				legaNameCell.setValue(null);
				tradeNameCell.setValue(null);
				
			}else {
				if (orgPO == null) {
					messages.add(Msg.getMsg(Env.getCtx(), "ZZMaintainOrgMissingOrg"));
					return;
				}
				Query childOrgQuery = MTable.get(Env.getCtx(), I_ZZOrganisationLinkage.Table_Name)
						.createQuery(String.format("%s = ? AND %s <> ?", 
								I_ZZOrganisationLinkage.COLUMNNAME_C_BPartner_ID, 
								I_ZZOrganisationLinkage.COLUMNNAME_BPartner_Parent_ID
								), null);
				
				childOrgQuery.setParameters(childOrg.getC_BPartner_ID(), orgPO.getC_BPartner_ID());
				
				if (childOrgQuery.first() != null) {
					messages.add(Msg.getMsg(Env.getCtx(), "ZZMaintainOrgChildLinked"));
				}else {
					for (RowModel otherRow : cellModel.getTableModel().getValidateRows()) {
						if (otherRow != row) {
							Object otherSdlNoValue = otherRow.get(cellModel.getColModel()).getDirtyValue();
							if (StringUtils.isNotBlank(dirtyValue) && Objects.equal(otherSdlNoValue, dirtyValue)) {
								messages.add(Msg.getMsg(Env.getCtx(), "ZZMaintainOrgDuplicateSdlNoOtherRow"));
							}
						}
					}
				}
			}
			
			if (messages.size() == 0 && childOrg != null){
				if (orgPO != null && orgPO.getC_BPartner_ID() == childOrg.getC_BPartner_ID()) {
					messages.add(Msg.getMsg(Env.getCtx(), "ZZMaintainOrgSelfReference"));
					//cellModel.setValue(null);
				}else if ("Parent".equals(childOrg.getZZOrganisationType())) {
					messages.add(Msg.getMsg(Env.getCtx(), "ZZMaintainOrgAcceptChildOrgOnly"));
					//cellModel.setValue(null);
				}
			}
			
		});
		
		TableModel tmChildOrgModel = TableModel.getTableBean(TableModel.class, cols, false, I_ZZOrganisationLinkage.Table_Name);
		tmChildOrgModel.setPoSupplier(rowModel -> {
			X_ZZOrganisationLinkage childOrgLink = new X_ZZOrganisationLinkage(Env.getCtx(), 0, null);
			
			return childOrgLink;
		});
		
		tmChildOrgModel.setBeforeSave((rowDbEventArgs) -> {
			if (!rowDbEventArgs.isPOEven())
				return true;
			
			X_ZZOrganisationLinkage childOrgLink = (X_ZZOrganisationLinkage)rowDbEventArgs.po();
			childOrgLink.setBPartner_Parent_ID(orgPO.getC_BPartner_ID());
			
			String sdlNo = (String)rowDbEventArgs.row().get(childSdlNoCol).getValue();
			MBPartner_New childOrg = MBPartner_New.get(Env.getCtx(), sdlNo);
			childOrgLink.setC_BPartner_ID(childOrg.getC_BPartner_ID());
			return true;
		});
		
		tmChildOrgModel.setSclass("linkOrgChild");
		tmChildOrgModel.setViewModel(ViewType.VIEW_GRID);
		tmChildOrgModel.setCommandSetting(CommandSetting.getFullButton());
		
		tmChildOrgModel.init();
		
		childTabPanel.getCompModel().add(tmChildOrgModel);
	}
	
	TableModel tmTrainingCommittee;
	private void initTrainingCommittee() {
		NavTabPanel trainingCommitteeTabPanel = new NavTabPanel(mainTab);
		trainingCommitteeTabPanel.setTabTitle("TRAINING COMMITTEE");
		
		List<ColumnModel> cols = new ArrayList<ColumnModel>();
		
		ColumnModel greettingCol = ListCellModel.getLkpTitleColumnModel();
		greettingCol.setMandatory(false).setTableName(I_ZZOrgTrainingCommittee.Table_Name);
		cols.add(greettingCol);
		
		ColumnModel firstNameCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(I_ZZOrgTrainingCommittee.Table_Name, I_ZZOrgTrainingCommittee.COLUMNNAME_ZZFirstName)
				, I_ZZOrgTrainingCommittee.COLUMNNAME_ZZFirstName
				);
		cols.add(firstNameCol);
		
		ColumnModel surnameCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(I_ZZOrgTrainingCommittee.Table_Name, I_ZZOrgTrainingCommittee.COLUMNNAME_ZZSurname)
				, I_ZZOrgTrainingCommittee.COLUMNNAME_ZZSurname
				);
		cols.add(surnameCol);
		
		ColumnModel idNoCol = IDCellModel.getIDColumnModel();
		cols.add(idNoCol);
		
		ColumnModel designationCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(I_ZZOrgTrainingCommittee.Table_Name, I_ZZOrgTrainingCommittee.COLUMNNAME_ZZ_Designation)
				, I_ZZOrgTrainingCommittee.COLUMNNAME_ZZ_Designation
				, MasterUtil.getDesignation()
				, title -> {return title.getName();}
				, title -> {return title.getValue();}
			).setzClass(ValueNamePair.class);
		cols.add(designationCol);

		ColumnModel cellPhoneNumberCol = CellModel.getColModelForPhone(
				MasterUtil.getNameOfColTranslated(I_ZZOrgTrainingCommittee.Table_Name, I_ZZOrgTrainingCommittee.COLUMNNAME_Phone)
				, I_ZZOrgTrainingCommittee.COLUMNNAME_Phone
				);
		cols.add(cellPhoneNumberCol);

		ColumnModel telephoneNumberCol = CellModel.getColModelForPhone(
				MasterUtil.getNameOfColTranslated(I_ZZOrgTrainingCommittee.Table_Name, I_ZZOrgTrainingCommittee.COLUMNNAME_Phone2)
				, I_ZZOrgTrainingCommittee.COLUMNNAME_Phone2
				);
		cols.add(telephoneNumberCol);
		
		ColumnModel emailCol = CellModel.getColModelForEmail(
				MasterUtil.getNameOfColTranslated(I_ZZOrgTrainingCommittee.Table_Name, I_ZZOrgTrainingCommittee.COLUMNNAME_EMail)
				, I_ZZOrgTrainingCommittee.COLUMNNAME_EMail
				);
		cols.add(emailCol);
		
		ColumnModel nameOfUnionCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(I_ZZOrgTrainingCommittee.Table_Name, I_ZZOrgTrainingCommittee.COLUMNNAME_ZZNameOfUnion)
				, I_ZZOrgTrainingCommittee.COLUMNNAME_ZZNameOfUnion
				);
		cols.add(nameOfUnionCol);
		
		ColumnModel positionInUnionCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(I_ZZOrgTrainingCommittee.Table_Name, I_ZZOrgTrainingCommittee.COLUMNNAME_ZZPositionInUnion)
				, I_ZZOrgTrainingCommittee.COLUMNNAME_ZZPositionInUnion
				);
		cols.add(positionInUnionCol);
		
		tmTrainingCommittee = TableModel.getTableBean(TableModel.class, cols, false, I_ZZOrgTrainingCommittee.Table_Name);
		tmTrainingCommittee.setPoSupplier(rowModel -> {
			X_ZZOrgTrainingCommittee orgTrainingCommittee = new X_ZZOrgTrainingCommittee(Env.getCtx(), 0, null);
			
			return orgTrainingCommittee;
		});
		
		tmTrainingCommittee.setBeforeSave((rowDbEventArgs) -> {
			if (!rowDbEventArgs.isPOEven())
				return true;
			
			X_ZZOrgTrainingCommittee orgTrainingCommittee = (X_ZZOrgTrainingCommittee)rowDbEventArgs.po();
			orgTrainingCommittee.setC_BPartner_ID(orgPO.getC_BPartner_ID());
			return true;
		});
		
		tmTrainingCommittee.setSclass("orgTrainingCommittee");
		tmTrainingCommittee.setViewModel(ViewType.VIEW_CARD);
		
		tmTrainingCommittee.init();
		
		trainingCommitteeTabPanel.getCompModel().add(tmTrainingCommittee);
	}
	
	NavTabPanel childTabPanel;
	
	DaoManage orgDaoManage = new DaoManage();
	
	ColumnModel sdlNoCol;
	
	private TableModel initNames() {
		List<ColumnModel> cols = new ArrayList<>();

		sdlNoCol = CellModel.getColModelForText(
				Msg.getElement(Env.getCtx(), "ZZ_SDL_No")
				, I_C_BPartner.COLUMNNAME_Value
				).setReadonly(true);
		cols.add(sdlNoCol);
		
		/*
		 * sdlNoCol.setEventHandle((event, cellModel) -> { if
		 * (StringUtils.isBlank((String)cellModel.getValue())) { return; } Query
		 * searchOrgQuery = MTable.get(Env.getCtx(), I_C_BPartner.Table_Name)
		 * .createQuery(String.format("%s = ? AND %s = 'Y'",
		 * I_C_BPartner.COLUMNNAME_Value, I_C_BPartner.COLUMNNAME_ZZ_Is_MQA_Sector),
		 * null); searchOrgQuery.setParameters(cellModel.getValue());
		 * 
		 * MBPartner_New sOrgPo = searchOrgQuery.first();
		 * 
		 * if (sOrgPo == null) { MasterUtil.showInfoDialog("ZZOrgMaintainNotFoundOrg",
		 * MasterUtil.fCloseActiveWindow); }else { orgPO = sOrgPo;
		 * loadDataFollowOrg(orgPO); } });
		 */
		
		ColumnModel legalNameCol = CellModel.getColModelForText(
				Msg.getElement(Env.getCtx(), "ZZLegalName")
				, I_C_BPartner.COLUMNNAME_Name
				).setReadonly(true);
		cols.add(legalNameCol);
		
		ColumnModel tradeNameCol = CellModel.getColModelForText(
				Msg.getElement(Env.getCtx(), "ZZTradeName")
				, I_C_BPartner.COLUMNNAME_Name2
				).setReadonly(true);
				;
		cols.add(tradeNameCol);

		
		TableModel namesBean = TableModel.getTableBean(TableModel.class, cols, false, I_C_BPartner.Table_Name);
		namesBean.setDaoManage(orgDaoManage);
		namesBean.init();
		
		return namesBean;
	}
	/**
	 * @return the names
	 */
	public TableModel getNames() {
		return names;
	}

	/**
	 * @param names the names to set
	 */
	public void setNames(TableModel names) {
		this.names = names;
	}
	/**
	 * @return the mainTab
	 */
	public NavTab getMainTab() {
		return mainTab;
	}

	/**
	 * @param mainTab the mainTab to set
	 */
	public void setMainTab(NavTab mainTab) {
		this.mainTab = mainTab;
	}
	
	@Override
	public List<DaoManage> getDaoManages() {
		return List.of(orgDaoManage);
	}
	
	@Override
	public List<ISaveForm> getSaveComponents() {
		return List.of(mainTab, names);
	}
	
	@Override
	protected void showResult(boolean isSubmit) {
		MasterUtil.showInfoDialog("ZZOrgSavedSuccess", MasterUtil.fCloseActiveWindow);
	}



	@Override
	public Object getMainApp() {
		return orgPO;
	}
	
	@Override
	public String deleteLabel() {
		return readOnly ? "Close" : "Cancel";
	}

	/** No Save & Exit for a view-only SDF; TabButtonVM also refuses saveApp when this is false. */
	@Override
	public boolean isSupportSave() {
		return !readOnly;
	}
	
	@Override
	public boolean onNextTab(NavTab navTab) {
		if (navTab == null) {
			return false;
		}

		// View-only: just move between tabs - nothing is validated or saved.
		if (readOnly) {
			navTab.doNextTab();
			return true;
		}

		int activeIndex = navTab.getActiveTabIndex();
		if (!validateTabsUpTo(activeIndex) || !saveTillTab(activeIndex)) {
			return true;
		}

		navTab.doNextTab();
		return true;
	}

	@Override
	public boolean onPrevTab(NavTab navTab) {
		if (navTab == null) {
			return false;
		}

		if (readOnly) {
			navTab.doPrevTab();
			return true;
		}

		int activeIndex = navTab.getActiveTabIndex();
		List<NavTabPanel> tabPanels = mainTab != null ? mainTab.getTabPanelModel() : null;
		if (tabPanels != null && activeIndex >= 0 && activeIndex < tabPanels.size()) {
			NavTabPanel currentPanel = tabPanels.get(activeIndex);
			if (currentPanel != null && hasTabChanges(currentPanel)) {
				boolean isHeaderValid = names == null || names.validate(null);
				if (isHeaderValid && currentPanel.validate(null)) {
					saveTillTab(activeIndex);
				}
			}
		}

		navTab.doPrevTab();
		return true;
	}

	private boolean hasTabChanges(NavTabPanel panel) {
		InputCheckResult check = panel.parseInputState();
		if (check != null && !check.getNotChange()) {
			return true;
		}
		// VIEW_CARD edits live in virtualRow until synced, so check it explicitly on Back.
		for (Object comp : panel.getCompModel()) {
			if (comp instanceof TableModel tm && tm.isUsed() && tm.isCardView() && tm.getVirtualRow() != null) {
				InputCheckResult virtualCheck = tm.getVirtualRow().parseInputState();
				if (virtualCheck != null && !virtualCheck.getNotChange()) {
					return true;
				}
			}
		}
		return false;
	}

	private boolean validateTabsUpTo(int activeIndex) {
		if (names != null && !names.validate(null)) {
			return false;
		}
		if (mainTab != null && mainTab.getTabPanelModel() != null) {
			List<NavTabPanel> tabPanels = mainTab.getTabPanelModel();
			for (int i = 0; i <= activeIndex && i < tabPanels.size(); i++) {
				NavTabPanel panel = tabPanels.get(i);
				if (panel != null && !panel.validate(null)) {
					return false;
				}
			}
		}
		return true;
	}

	private boolean saveTillTab(int activeIndex) {
		try {
			trxWrapperFunc(trxName -> doSaveTillTab(activeIndex, trxName),
					getClass().getName() + "_onTabSave", this);
			return true;
		} catch (Exception e) {
			log.log(Level.WARNING, "Failed to save record on tab transition: " + e.getMessage(), e);
			showException(e);
			return false;
		}
	}

	private void doSaveTillTab(int activeIndex, String trxName) {
		checkOrg();

		if (names != null) {
			names.syncUIToDao(trxName);
		}

		List<NavTabPanel> tabPanels = mainTab != null ? mainTab.getTabPanelModel() : null;
		if (tabPanels != null) {
			for (int i = 0; i <= activeIndex && i < tabPanels.size(); i++) {
				NavTabPanel panel = tabPanels.get(i);
				if (panel != null) {
					panel.syncUIToDao(trxName);
				}
			}
		}

		orgDaoManage.setTrxName(trxName);
		orgDaoManage.saveDao(trxName);

		if (names != null) {
			names.saveToDb(trxName);
		}

		if (tabPanels != null) {
			for (int i = 0; i <= activeIndex && i < tabPanels.size(); i++) {
				NavTabPanel panel = tabPanels.get(i);
				if (panel != null) {
					panel.saveToDb(trxName);
					panel.saveAttachment(trxName);
				}
			}
		}

		updateMaintainStatus(trxName);
	}

	private void updateMaintainStatus(String trxName) {
		String maintainOrgStatus = MBPartner_New.ZZMAINTAINSTATUS_Yes;
		for (NavTabPanel tabPanel : mainTab.getTabPanelModel()) {
			if (tmTrainingCommittee == tabPanel.getCompModel().get(0)) {
				continue;// don't check tmTrainingCommittee is option
			}
			InputCheckResult inputCheckResult = tabPanel.parseInputState();
			if (!inputCheckResult.getFillMandatory()) {
				maintainOrgStatus = MBPartner_New.ZZMAINTAINSTATUS_No;
				break;
			}
		}
		orgPO.setZZMaintainStatus(maintainOrgStatus);
		orgPO.saveEx(trxName);
	}

	@Override
	public void doSave(String trxName) {
		// Every save path (saveApp, submitApp) ends here, so this is the server-side stop.
		if (readOnly) {
			throw new AdempiereException("Only the Primary SDF can change the Organisation Details.");
		}
		checkOrg();
		super.doSave(trxName);
		updateMaintainStatus(trxName);
	}
}
