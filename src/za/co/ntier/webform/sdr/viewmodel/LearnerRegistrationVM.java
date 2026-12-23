package za.co.ntier.webform.sdr.viewmodel;

import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.logging.Level;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.panel.RegistrationWindow;
import org.compiere.model.I_C_BPartner_Location;
import org.compiere.model.I_C_Location;
import org.compiere.model.MAttachment;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MColumn;
import org.compiere.model.MLocation;
import org.compiere.model.MMenu;
import org.compiere.model.MOrg;
import org.compiere.model.MRefList;
import org.compiere.model.MReference;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.compiere.model.MYear;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Util;
import org.compiere.util.ValueNamePair;
import org.zkoss.bind.BindUtils;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.ExecutionArgParam;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.Filedownload;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import za.co.ntier.api.model.I_ZZLearnerDGProgramme;
import za.co.ntier.api.model.I_ZZPerson;
import za.co.ntier.api.model.I_ZZQualification;
import za.co.ntier.api.model.I_ZZSkillsProgramme;
import za.co.ntier.api.model.I_ZZ_Institution;
import za.co.ntier.api.model.I_ZZ_Institution_Qualifications;
import za.co.ntier.api.model.I_ZZ_Program_Master_Data;
import za.co.ntier.api.model.I_ZZ_SETA_Master;
import za.co.ntier.api.model.X_ZZLearner;
import za.co.ntier.api.model.X_ZZLearnerDGProgramme;
import za.co.ntier.api.model.X_ZZLearnerLearnership;
import za.co.ntier.api.model.X_ZZLearnerQCTOArtisans;
import za.co.ntier.api.model.X_ZZLearnerQCTOLearnership;
import za.co.ntier.api.model.X_ZZLearnerQCTOSkillsProgramme;
import za.co.ntier.api.model.X_ZZLearnerSkillsProgramme;
import za.co.ntier.api.model.X_ZZLkpSchoolEmis;
import za.co.ntier.api.model.X_ZZLkpStatssaAreaCode;
import za.co.ntier.api.model.X_ZZPerson;
import za.co.ntier.api.model.X_ZZQualification;
import za.co.ntier.api.model.X_ZZRegistrationDocs;
import za.co.ntier.api.model.X_ZZSkillsProgramme;
import za.co.ntier.api.model.X_ZZ_AlternateIDType;
import za.co.ntier.api.model.X_ZZ_EmploymentHistory;
import za.co.ntier.api.model.X_ZZ_ExperientialLearning;
import za.co.ntier.api.model.X_ZZ_Institution;
import za.co.ntier.api.model.X_ZZ_Institution_Qualifications;
import za.co.ntier.api.model.X_ZZ_LI_CitizenResidentialStatus;
import za.co.ntier.api.model.X_ZZ_LI_HighestEducation;
import za.co.ntier.api.model.X_ZZ_LI_HomeLanguage;
import za.co.ntier.api.model.X_ZZ_LI_SocioEconomicStatus;
import za.co.ntier.api.model.X_ZZ_Nationality;
import za.co.ntier.api.model.X_ZZ_ParentDetails;
import za.co.ntier.api.model.X_ZZ_PostSchoolEducation_Details;
import za.co.ntier.api.model.X_ZZ_Program_Master_Data;
import za.co.ntier.report.EDPContractReport;
import za.co.ntier.report.LearnerProgrammesAgreementReport;
import za.co.ntier.report.MDPContractReport;
import za.co.ntier.report.TrainingForWorkplaceCoachesContractReport;
import za.co.ntier.report.WorkplaceCoachContractReport;
import za.co.ntier.webform.form.AttachmentUtil;
import za.co.ntier.webform.form.MasterUtil;
import za.co.ntier.webform.form.MenuContextInfo;
import za.co.ntier.webform.form.WebForm;
import za.co.ntier.webform.form.bean.component.FormInfo;
import za.co.ntier.webform.sdr.component.bean.CellModel;
import za.co.ntier.webform.sdr.component.bean.ColumnModel;
import za.co.ntier.webform.sdr.component.bean.ISaveForm;
import za.co.ntier.webform.sdr.component.bean.RowModel;
import za.co.ntier.webform.sdr.component.bean.TableModel;
import za.co.ntier.webform.sdr.component.bean.TableModel.DaoManage;
import za.co.ntier.webform.sdr.component.bean.TableModel.TitleInfo;
import za.co.ntier.webform.sdr.component.bean.TableModel.ViewType;
import za.co.ntier.webform.sdr.component.bean.cell.DateCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.IDCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.IDTypeCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.ListCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.PresetTitleCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.UploadCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.ValueAdaptCellModel;
import za.co.ntier.webform.sdr.component.bean.column.ListColumnModel;
import za.co.ntier.webform.sdr.component.bean.column.PresetTitleColumnModel;
import za.co.ntier.webform.sdr.component.bean.column.UploadColumnModel;
import za.co.ntier.webform.sdr.component.bean.column.ValueAdaptColumnModel;
import za.co.ntier.webform.sdr.component.tab.bean.NavTab;
import za.co.ntier.webform.sdr.component.tab.bean.NavTabPanel;
import za.co.ntier.webform.sdr.component.util.BuildFormUtil;
import za.co.ntier.webform.sdr.component.util.BuildFormUtil.SettingAddress;
import za.co.ntier.webform.sdr.component.util.BuildFormUtil.SettingTableMode;
import za.co.ntier.webform.sdr.viewmodel.LearnerQualficationRegVM.InterventionConfig;

public class LearnerRegistrationVM extends BaseAppVM {

	private static final String STATUS_CANCELLED = "CA";
	private static final String OPEN_REGISTRATION_MESSAGE =
			"This learner already has an open registration. A new registration cannot be started.";
	private static final String DRAFT_ONLY_MESSAGE = "Only draft learner registrations can be edited.";
	private static final String LEARNER_ORGANISATION_INFO_WINDOW = "Learner Organisation Info";

	private TableModel tmNames;
	private TableModel tmGeneralDetail;
	private TableModel tmContactDetail;
	private TableModel tmPhysicalAddress;
	private TableModel tmPostalAddress;
	private TableModel tmParentDetails;
	private TableModel tmEducationDetail;
	private TableModel tmPostSchoolEducation;
	private TableModel tmExperientialLearning;
	private TableModel tmContactableReference;
	private TableModel tmEmploymentHistory;
	private TableModel tmDocumentUpload;
	private PresetTitleColumnModel<X_ZZRegistrationDocs> documentNameCol;
	private UploadColumnModel documentUploadCol;
	private NavTab mainTab;
	X_ZZLearner learner;

	DaoManage daoManage = new DaoManage();

	private ValueAdaptColumnModel parentPersonCol;
	private ColumnModel parentFirstNameCol;
	private ColumnModel parentMiddleNameCol;
	private ColumnModel parentSurnameCol;
	private ColumnModel parentTitleCol;

	private ValueAdaptColumnModel qualificationWithInstCol;
	private ColumnModel linkedOfoDescCol;

	private ColumnModel empUploadCol;
	private ColumnModel progCol;

	// Identity validation state
	private String idNumber;
	private X_ZZ_AlternateIDType selectedIdType;
	private List<X_ZZ_AlternateIDType> alternateIdTypes;
	private String validationMessage = "";
	private boolean showCreateNew = false;
	private boolean identityValidated = false;

	private int loginId;
	private int adminBpId;

	// DG Programme Selection
	private X_ZZ_Program_Master_Data selectedDGProgramme;
	private String selectedDGProgrammeTitle = "";
	private boolean enterQualificationRequired = false;

	// Intervention / Qualification Selection
	public static final String INTERVENTION_QCTO_SKILLS = "QCTO Skills Programme";
	public static final String INTERVENTION_QCTO_LEARNERSHIPS = "QCTO Learnerships";
	public static final String INTERVENTION_QCTO_ARTISANS = "QCTO Artisans";
	public static final String INTERVENTION_SKILLS = "Skills Programme";
	public static final String INTERVENTION_LEARNERSHIPS = "Learnerships";
	public static final String INTERVENTION_ARTISANS = "Artisans";

	private List<String> interventionTypeList = List.of(
			INTERVENTION_QCTO_SKILLS,
			INTERVENTION_QCTO_LEARNERSHIPS,
			INTERVENTION_QCTO_ARTISANS,
			INTERVENTION_SKILLS,
			INTERVENTION_LEARNERSHIPS,
			INTERVENTION_ARTISANS);
	private String selectedInterventionType = INTERVENTION_QCTO_SKILLS;
	private PO selectedQualification;
	private String selectedQualificationTitle = "";

	// Registration tab ZZ_Institution_Qualifications
	private X_ZZ_Institution_Qualifications regQualification;
	private String regQualificationTitle = "";

	// Registration & Document Upload TabModels & Panels
	private TableModel tmRegistration;
	private NavTabPanel registrationTabPanel;
	private NavTabPanel uploadDetailTabPanel;
	private X_ZZLearnerDGProgramme draftRegistration;
	private final DaoManage registrationDao = new DaoManage();
	public static final String OPEN_MODEL_AMEND = "amend";

	private boolean showResumeDraft;
	private boolean amendMode = false;
	private PO targetChildPo;

	public String getSelectedDGProgrammeTitle() {
		return selectedDGProgrammeTitle;
	}

	public boolean isEnterQualificationRequired() {
		return enterQualificationRequired;
	}

	public X_ZZ_Program_Master_Data getSelectedDGProgramme() {
		return selectedDGProgramme;
	}

	public List<String> getInterventionTypeList() {
		return interventionTypeList;
	}

	public String getSelectedInterventionType() {
		return selectedInterventionType;
	}

	public void setSelectedInterventionType(String selectedInterventionType) {
		this.selectedInterventionType = selectedInterventionType;
	}

	public String getSelectedQualificationTitle() {
		return selectedQualificationTitle;
	}

	public PO getSelectedQualification() {
		return selectedQualification;
	}

	public X_ZZ_Institution_Qualifications getRegQualification() {
		return regQualification;
	}

	public String getRegQualificationTitle() {
		return regQualificationTitle;
	}

	public TableModel getTmRegistration() {
		return tmRegistration;
	}

	@Command
	@NotifyChange({ "selectedDGProgrammeTitle", "enterQualificationRequired", "selectedQualificationTitle" })
	public void openDGProgrammeLookup() {
		InfoPanelPara para = InfoPanelPara.getInstance(
				X_ZZ_Program_Master_Data.Table_Name,
				X_ZZ_Program_Master_Data.COLUMNNAME_ZZ_Program_Master_Data_ID)
				.setTitle("Intervention")
				.setHideAllAny(true);
		StringBuilder sql = new StringBuilder(X_ZZ_Program_Master_Data.Table_Name + "." + X_ZZ_Program_Master_Data.COLUMNNAME_IsActive + " = 'Y'");
		sql.append(" AND ").append(X_ZZ_Program_Master_Data.Table_Name).append(".").append(X_ZZ_Program_Master_Data.COLUMNNAME_ZZ_IsLearnerRegistration).append(" = 'Y'");
		para.setWhereClause(sql.toString());

		showInfoPanel(para, (obj, infoPanel) -> {
			Object[] values = (Object[]) obj;
			if (values == null || values.length == 0 || values[0] == null)
				return;
			int progId = values[0] instanceof Number ? ((Number) values[0]).intValue() : Integer.parseInt(values[0].toString());
			if (progId <= 0)
				return;

			loadDGProgramme(progId);
		});
	}

	private void loadDGProgramme(int progId) {
		selectedDGProgramme = new X_ZZ_Program_Master_Data(Env.getCtx(), progId, null);
		String title = selectedDGProgramme.getTitle();
		if (title == null || title.isBlank()) {
			title = selectedDGProgramme.getName();
		}
		selectedDGProgrammeTitle = title;

		if (tmRegistration != null && tmRegistration.getRow() != null && progCol != null) {
			CellModel progCell = tmRegistration.getRow().get(progCol);
			if (progCell != null) {
				progCell.setValue(selectedDGProgrammeTitle);
				BindUtils.postNotifyChange(null, null, progCell, "value");
			}
		}

		// Check setting on selected programme definition: 'Enter Qualification' (Y/N)
		boolean enterQual = false;
		try {
				enterQual = selectedDGProgramme.isEnterQualification();
		} catch (Exception ignored) {
		}
		if (!enterQual) {
			Object enterQualVal = selectedDGProgramme.get_Value(X_ZZ_Program_Master_Data.COLUMNNAME_IsEnterQualification);
			if (enterQualVal == null) {
				enterQualVal = selectedDGProgramme.get_Value("ZZ_EnterQualification");
			}
			if (enterQualVal != null) {
				if (enterQualVal instanceof Boolean) {
					enterQual = (Boolean) enterQualVal;
				} else {
					enterQual = "Y".equalsIgnoreCase(enterQualVal.toString()) || "true".equalsIgnoreCase(enterQualVal.toString());
				}
			}
		}
		enterQualificationRequired = enterQual;

		selectedQualification = null;
		selectedQualificationTitle = "";
		regQualification = null;
		regQualificationTitle = "";

		BindUtils.postNotifyChange(null, null, this, "selectedDGProgrammeTitle");
		BindUtils.postNotifyChange(null, null, this, "enterQualificationRequired");
		BindUtils.postNotifyChange(null, null, this, "selectedQualificationTitle");

		if (registrationTabPanel != null) {
			initRegistrationTab();
			BindUtils.postNotifyChange(null, null, this, "tmRegistration");
			BindUtils.postNotifyChange(null, null, this, "btNextLabel");
			BindUtils.postNotifyChange(null, null, this, "btNextIcon");
		}

		initUploadDocument();
		BindUtils.postNotifyChange(null, null, this, "tmDocumentUpload");
	}

	public static final String MDP_PROGRAM_MASTER_DATA_UU = "d01cfbff-fd46-4626-823e-3c77ec401ec4";
	public static final String WORKPLACE_COACH_PROGRAM_MASTER_DATA_UU = "1523fb8e-fc86-49b1-91de-0548b236d870";
	public static final String EDP_PROGRAM_MASTER_DATA_UU = "9b11130d-5c4e-40e5-a7b4-d48ae146d17b";
	public static final String TRAINING_WORKPLACE_COACH_PROGRAM_MASTER_DATA_UU = "73228d96-0ec0-4d54-8012-18d890401bb0";
	public static final String MINE_COMMUNITY_GRANT_PROGRAM_MASTER_DATA_UU = "7e8aa88d-a1ee-4377-a7e7-6887d4be1c73";
	public static final String UNEMPLOYED_YOUTH_PROGRAM_MASTER_DATA_UU = "4345b1b7-d898-446a-a8d8-1620c4d43d35";
	public static final String SMALL_SCALE_MINING_PROGRAM_MASTER_DATA_UU = "8df46604-b9d7-427e-b8e4-07d8f5157e8e";
	public static final String SRU_TVET_SUPPORT_ORG_UU = "8e694c0f-8b51-4469-9faa-ffaa4a1dc8fc";

	public boolean isWorkplaceCoachProgramme() {
		return isWorkplaceCoachProgramme(selectedDGProgramme);
	}

	public boolean isWorkplaceCoachProgramme(X_ZZ_Program_Master_Data prog) {
		if (isTrainingForWorkplaceCoachesProgramme(prog != null ? prog : selectedDGProgramme)) {
			return false;
		}
		if (prog != null) {
			if (WORKPLACE_COACH_PROGRAM_MASTER_DATA_UU.equalsIgnoreCase(prog.getZZ_Program_Master_Data_UU())) {
				return true;
			}
			String title = prog.getTitle();
			if (title != null && (title.toLowerCase().contains("coach") || title.toLowerCase().contains("workplace coach"))) {
				return true;
			}
			String name = prog.getName();
			if (name != null && (name.toLowerCase().contains("coach") || name.toLowerCase().contains("workplace coach"))) {
				return true;
			}
		}
		if (selectedDGProgrammeTitle != null && (selectedDGProgrammeTitle.toLowerCase().contains("coach") || selectedDGProgrammeTitle.toLowerCase().contains("workplace coach"))) {
			return true;
		}
		return false;
	}

	public boolean isMDPProgramme() {
		return isMDPProgramme(selectedDGProgramme);
	}

	public boolean isMDPProgramme(X_ZZ_Program_Master_Data prog) {
		if (prog != null) {
			if (MDP_PROGRAM_MASTER_DATA_UU.equalsIgnoreCase(prog.getZZ_Program_Master_Data_UU())) {
				return true;
			}
			String title = prog.getTitle();
			if (title != null && (title.equalsIgnoreCase("MDP") || (title.toLowerCase().contains("management") && title.toLowerCase().contains("development")))) {
				return true;
			}
			String name = prog.getName();
			if (name != null && (name.equalsIgnoreCase("MDP") || (name.toLowerCase().contains("management") && name.toLowerCase().contains("development")))) {
				return true;
			}
		}
		if (selectedDGProgrammeTitle != null && (selectedDGProgrammeTitle.equalsIgnoreCase("MDP") || (selectedDGProgrammeTitle.toLowerCase().contains("management") && selectedDGProgrammeTitle.toLowerCase().contains("development")))) {
			return true;
		}
		return false;
	}

	public boolean isEDPProgramme() {
		return isEDPProgramme(selectedDGProgramme);
	}

	public boolean isEDPProgramme(X_ZZ_Program_Master_Data prog) {
		return prog != null && EDP_PROGRAM_MASTER_DATA_UU.equalsIgnoreCase(prog.getZZ_Program_Master_Data_UU());
	}

	public boolean isTrainingForWorkplaceCoachesProgramme() {
		return isTrainingForWorkplaceCoachesProgramme(selectedDGProgramme);
	}

	public boolean isTrainingForWorkplaceCoachesProgramme(X_ZZ_Program_Master_Data prog) {
		return prog != null && TRAINING_WORKPLACE_COACH_PROGRAM_MASTER_DATA_UU.equalsIgnoreCase(prog.getZZ_Program_Master_Data_UU());
	}

	public boolean isLearnerProgrammesAgreement() {
		return isLearnerProgrammesAgreement(selectedDGProgramme);
	}

	public boolean isLearnerProgrammesAgreement(X_ZZ_Program_Master_Data prog) {
		if (prog == null) {
			return false;
		}
		String uu = prog.getZZ_Program_Master_Data_UU();
		return MINE_COMMUNITY_GRANT_PROGRAM_MASTER_DATA_UU.equalsIgnoreCase(uu)
				|| UNEMPLOYED_YOUTH_PROGRAM_MASTER_DATA_UU.equalsIgnoreCase(uu)
				|| SMALL_SCALE_MINING_PROGRAM_MASTER_DATA_UU.equalsIgnoreCase(uu);
	}

	@Command
	@NotifyChange({ "selectedQualificationTitle" })
	public void onSelectInterventionType() {
		selectedQualification = null;
		selectedQualificationTitle = "";
	}

	@Command
	@NotifyChange({ "selectedQualificationTitle" })
	public void openQualificationLookup() {
		InterventionConfig config = getInterventionConfig(selectedInterventionType);
		if (config == null) {
			config = LearnerQualficationRegVM.INTERVENTION_CONFIGS.get(0);
		}

		InfoPanelPara para = InfoPanelPara.getInstance(config.programmeTable, config.programmeKeyColumn);

		String whereClause = buildQualificationWhereClause(config);
		if (whereClause != null && !whereClause.isBlank()) {
			para.setWhereClause(whereClause);
		}

		final InterventionConfig finalConfig = config;
		showInfoPanel(para, (obj, infoPanel) -> {
			Object[] values = (Object[]) obj;
			if (values == null || values.length == 0 || values[0] == null)
				return;
			int progId = values[0] instanceof Number ? ((Number) values[0]).intValue() : Integer.parseInt(values[0].toString());
			if (progId <= 0)
				return;

			selectedQualification = finalConfig.programmeLoader.apply(progId);
			if (selectedQualification != null) {
				Object code = selectedQualification.get_Value(finalConfig.programmeCodeColumn);
				Object title = selectedQualification.get_Value(finalConfig.programmeTitleColumn);
				selectedQualificationTitle = (code != null ? code.toString() : "") + " - " + (title != null ? title.toString() : "");
			}
			BindUtils.postNotifyChange(null, null, this, "selectedQualificationTitle");
		});
	}

	@Override
	public Object getMainApp() {
		return null;
	}

	@Override
	public List<DaoManage> getDaoManages() {
		return List.of(daoManage);
	}

	@Override
	public List<ISaveForm> getSaveComponents() {
		return List.of(mainTab, tmNames);
	}

	@Override
	protected void showResult(boolean isSubmit) {
		if (isNew) {
			MasterUtil.showInfoDialog("ZZLearnerCreatedSuccess", MasterUtil.fCloseActiveWindow);
		} else {
			MasterUtil.showInfoDialog("ZZLearnerSavedSuccess", MasterUtil.fCloseActiveWindow);
		}
	}

	private X_ZZPerson person;
	boolean isNew = true;

	public String getIdNumber() {
		return idNumber;
	}

	public void setIdNumber(String idNumber) {
		this.idNumber = idNumber;
	}

	public X_ZZ_AlternateIDType getSelectedIdType() {
		return selectedIdType;
	}

	public void setSelectedIdType(X_ZZ_AlternateIDType selectedIdType) {
		this.selectedIdType = selectedIdType;
	}

	public List<X_ZZ_AlternateIDType> getAlternateIdTypes() {
		return alternateIdTypes;
	}

	public String getValidationMessage() {
		return validationMessage;
	}

	public boolean isShowCreateNew() {
		return showCreateNew;
	}

	public boolean isShowResumeDraft() {
		return showResumeDraft;
	}

	public boolean isIdentityValidated() {
		return identityValidated;
	}

	@Init(superclass = true)
	public void init(@ExecutionArgParam(WebForm.menuContextInfoKey) MenuContextInfo menuContextInfo) {

		loginId = Env.getAD_User_ID(Env.getCtx());
		if (loginId > 0) {
			MUser sdpAdmin = new MUser(Env.getCtx(), loginId, null);
			adminBpId = sdpAdmin.getC_BPartner_ID();
		}

		if (menuContextInfo != null && menuContextInfo.getProgramMasterData() != null) {
			loadDGProgramme(menuContextInfo.getProgramMasterData().getZZ_Program_Master_Data_ID());
		}

		alternateIdTypes = MasterUtil.getAlternateIDType();
		selectedIdType = alternateIdTypes.stream().filter(t -> IDCellModel.idTypeRSA_ID.equals(t.getName())).findFirst()
				.orElse(null);

		daoManage.setPoSupplier(X_ZZPerson.Table_Name, daoManage -> {
			person = new X_ZZPerson(Env.getCtx(), 0, null);
			String name = (String) tmNames.getRow().get(firstNameCol).getValue();
			person.setZZFirstName(name);
			return person;
		});

		daoManage.setPoSupplier(X_ZZLearner.Table_Name, daoManage -> {
			learner = new X_ZZLearner(Env.getCtx(), 0, null);
			return learner;
		});

		setFormInfo(new FormInfo(menuContextInfo));
		String openFormModel = menuContextInfo != null && menuContextInfo.getWinNo() >= 0
				? Env.getContext(Env.getCtx(), menuContextInfo.getWinNo(), "+" + MenuContextInfo.OpenFormModelKey)
				: null;
		amendMode = OPEN_MODEL_AMEND.equalsIgnoreCase(openFormModel);
		setMainTab(new NavTab() {
			@Override
			protected boolean validateActiveTab(boolean emptyAsValid) {
				if (emptyAsValid) {
					return true;
				}
				boolean isHeaderValid = true;
				if (tmNames != null) {
					isHeaderValid = tmNames.validate(null);
				}
				boolean isTabValid = super.validateActiveTab(emptyAsValid);
				return isHeaderValid && isTabValid;
			}

			@Override
			public void doNextTab() {
				super.doNextTab();
				BindUtils.postNotifyChange(null, null, LearnerRegistrationVM.this, "registrationTabActive");
			}

			@Override
			public void doPrevTab() {
				super.doPrevTab();
				BindUtils.postNotifyChange(null, null, LearnerRegistrationVM.this, "registrationTabActive");
			}
		});
		initForm();

		if (menuContextInfo != null && menuContextInfo.getRecordID() > 0) {
			loadForEdit();
		}
	}

	@Command
	@NotifyChange({ "validationMessage", "showCreateNew", "showResumeDraft", "identityValidated" })
	public void onValidateIdentity() {
		validateIdentity(false);
	}

	@Command
	@NotifyChange({ "validationMessage", "showCreateNew", "showResumeDraft", "identityValidated" })
	public void onResumeDraft() {
		validateIdentity(true);
	}

	private void validateIdentity(boolean resumeDraft) {
		if (identityValidated) {
			return;
		}
		showCreateNew = false;
		showResumeDraft = false;
		if (idNumber == null || idNumber.isBlank()) {
			validationMessage = "Please enter an ID Number.";
			return;
		}
		idNumber = idNumber.trim();
		if (selectedIdType == null) {
			validationMessage = "Please select an ID Type.";
			return;
		}
		if (selectedDGProgramme == null) {
			validationMessage = "Please choose an Intervention.";
			return;
		}
		if (selectedDGProgramme.isZZ_SA_ID_Only()
				&& !IDCellModel.idTypeRSA_ID.equals(selectedIdType.getName())) {
			validationMessage = "Only South African ID type allowed for this intervention";
			return;
		}

		if (IDCellModel.idTypeRSA_ID.equals(selectedIdType.getName())) {
			try {
				RegistrationWindow.validateIdNo(null, idNumber);
			} catch (WrongValueException e) {
				validationMessage = e.getMessage();
				return;
			}
		}

		idNoCol.setDefaultValue(idNumber);
		alternateIDTypeCol.setDefaultValue(selectedIdType.getName(), MasterUtil.nameAlternateIdTypeCompare);

		// Lookup ZZPerson by ID No
		loadSaved(idNumber, selectedIdType.getZZ_AlternateIDType_ID());

		int learnerId = learner == null ? 0 : learner.getZZLearner_ID();
		if (resumeDraft || hasOpenRegistration(learnerId, null)) {
			X_ZZLearnerDGProgramme draft = learnerId > 0
					? findDraftRegistration(learnerId, selectedDGProgramme.getZZ_Program_Master_Data_ID())
					: null;
			if (!resumeDraft || draft == null) {
				showResumeDraft = draft != null;
				validationMessage = resumeDraft ? DRAFT_ONLY_MESSAGE : OPEN_REGISTRATION_MESSAGE;
				return;
			}
			loadDraftRegistration(draft);
			validationMessage = "";
		} else if (person == null) {
			validationMessage = "A person with " + selectedIdType.getName() + " " + idNumber
					+ " does not exist in the system.";
			showCreateNew = true;
			return;
		} else {
			validationMessage = learner != null
					? "Learner found. Fill in the details for the new registration."
					: "Person found. A new learner record will be created upon save.";
		}

		identityValidated = true;
		alternateIDTypeCol.setReadonly(true);
		setupPhase2Tabs();
	}

	@Command
	@NotifyChange({ "identityValidated", "showCreateNew", "showResumeDraft", "validationMessage" })
	public void onCreateNew() {
		if (!showCreateNew || identityValidated) {
			return;
		}
		validateIdentity(false);
		if (!showCreateNew) {
			return;
		}
		identityValidated = true;
		showCreateNew = false;
		validationMessage = "Creating new learner record. Please fill in all required fields.";
		resetForNewLearner();

		isNew = true;
		setupPhase2Tabs();
		populateDisabilityFromPerson();
	}

	/**
	 * Clears all person/learner models and form tables so a brand new learner
	 * starts empty.
	 */
	private void resetForNewLearner() {
		person = null;
		learner = null;
		draftRegistration = null;
		targetChildPo = null;
		daoManage.resetDao(X_ZZPerson.Table_Name);
		daoManage.resetDao(X_ZZLearner.Table_Name);
		registrationDao.resetDao(X_ZZLearnerDGProgramme.Table_Name);

		if (firstNameCol != null) {
			firstNameCol.setDefaultValue(null);
		}
		idNoCol.setDefaultValue(idNumber);
		if (selectedIdType != null) {
			alternateIDTypeCol.setDefaultValue(selectedIdType.getName(), MasterUtil.nameAlternateIdTypeCompare);
		}
		alternateIDTypeCol.setReadonly(true);
		//idNoCol.setReadonly(true);
		resetGeneralDetailIdentityDefaults();

		reloadTableAndNotify(tmNames);
		reloadTableAndNotify(tmGeneralDetail);
		reloadTableAndNotify(tmContactDetail);
		reloadTableAndNotify(tmEducationDetail);

		if (tmGeneralDetail != null && tmGeneralDetail.getRow() != null) {
			RowModel generalRow = tmGeneralDetail.getRow();
			CellModel idCell = generalRow.get(idNoCol);
			if (idCell != null) {
				idCell.setValue(idNumber);
				BindUtils.postNotifyChange(null, null, idCell, "value");
			}

			@SuppressWarnings("unchecked")
			ListCellModel<X_ZZ_AlternateIDType> altIdCell = (ListCellModel<X_ZZ_AlternateIDType>) generalRow
					.get(alternateIDTypeCol);
			if (altIdCell != null && selectedIdType != null) {
				altIdCell.setValue(selectedIdType.getZZ_AlternateIDType_ID());
				BindUtils.postNotifyChange(null, null, altIdCell, "selectedItem");
				BindUtils.postNotifyChange(null, null, altIdCell, "value");
			}

			boolean isRsaId = selectedIdType != null && IDCellModel.idTypeRSA_ID.equals(selectedIdType.getName());
			if (isRsaId && idNumber != null && idNumber.trim().matches("\\d{13}")) {
				autoPopulateDobAndGender(idNumber, generalRow);
			}
			BindUtils.postNotifyChange(null, null, generalRow, "*");
		}

		clearRowTable(tmPhysicalAddress);
		clearRowTable(tmPostalAddress);
		clearRowTable(tmParentDetails);
		if (tmParentDetails != null && tmParentDetails.getRow() != null) {
			updateParentFieldsReadonly(false);
		}
		clearRowTable(tmPostSchoolEducation);
		clearRowTable(tmExperientialLearning);
		clearRowTable(tmContactableReference);
		clearRowTable(tmEmploymentHistory);
	}

	private void resetGeneralDetailIdentityDefaults() {
		if (dateOfBirthCol != null) {
			dateOfBirthCol.setReadonly(false);
		}
		if (genderCol != null) {
			genderCol.setReadonly(false);
		}
		if (tmGeneralDetail != null && tmGeneralDetail.getRow() != null && alternateIDTypeCol != null) {
			CellModel altCell = tmGeneralDetail.getRow().get(alternateIDTypeCol);
			if (altCell instanceof ListCellModel<?>) {
				((ListCellModel<?>) altCell).resetDefaultValue();
			}
		}
	}

	private void reloadTableAndNotify(TableModel tableModel) {
		if (tableModel != null) {
			tableModel.reloadDao();
			if (tableModel.getRow() != null) {
				BindUtils.postNotifyChange(null, null, tableModel.getRow(), "*");
			}
		}
	}

	private void clearRowTable(TableModel tableModel) {
		if (tableModel != null && tableModel.getRow() != null) {
			tableModel.getRow().setDataOneRow(null);
			tableModel.reloadDao();
			BindUtils.postNotifyChange(null, null, tableModel.getRow(), "*");
		}
	}

	private void loadForEdit() {
		alternateIDTypeCol.setReadonly(true);
		//idNoCol.setReadonly(true);
		learner = (X_ZZLearner) MTable.get(Env.getCtx(), X_ZZLearner.Table_Name)
				.getPO(getMenuContextInfo().getRecordID(), null);
		if (learner == null) {
			MasterUtil.showInfoDialog("ZZLearnerNotFoundLearner", MasterUtil.fCloseActiveWindow);
			return;
		}

		X_ZZLearnerDGProgramme draft = null;
		if (!amendMode) {
			int programmeId = selectedDGProgramme == null ? 0 : selectedDGProgramme.getZZ_Program_Master_Data_ID();
			draft = findDraftRegistration(learner.getZZLearner_ID(), programmeId);
			if (draft == null) {
				MasterUtil.showInfoDialog(DRAFT_ONLY_MESSAGE, MasterUtil.fCloseActiveWindow);
				return;
			}
		}

		person = (X_ZZPerson) MTable.get(Env.getCtx(), X_ZZPerson.Table_Name).getPO(learner.getZZPerson_ID(), null);
		if (person == null) {
			MasterUtil.showInfoDialog("ZZLearnerNotFoundUser", MasterUtil.fCloseActiveWindow);
			return;
		}

		daoManage.setDao(learner);
		daoManage.setDao(person);

		identityValidated = true;
		if (person != null) {
			if (person.getZZ_ID_Passport_No() != null && !person.getZZ_ID_Passport_No().isBlank()) {
				idNumber = person.getZZ_ID_Passport_No();
			} else {
				idNumber = person.getZZOtherIDNo();
			}
		}
		validationMessage = "";
		showCreateNew = false;

		isNew = false;
		if (draft != null) {
			loadDraftRegistration(draft);
		}
		loadData();
		setupPhase2Tabs();
		if (amendMode) {
			populateDisabilityFromPerson();
		}
	}

	private void loadSaved(String idValue, int idTypeId) {
		Query userQuery;
		if (IDCellModel.idTypeRSA_ID.equals(selectedIdType.getName())) {
			userQuery = MTable.get(Env.getCtx(), X_ZZPerson.Table_Name)
					.createQuery(String.format("%s = ? AND %s.%s = ?", X_ZZPerson.COLUMNNAME_ZZ_ID_Passport_No,
							X_ZZ_AlternateIDType.Table_Name, X_ZZ_AlternateIDType.COLUMNNAME_ZZ_AlternateIDType_ID),
							null);
		} else {
			userQuery = MTable.get(Env.getCtx(), X_ZZPerson.Table_Name)
					.createQuery(String.format("%s = ? AND %s.%s = ?", X_ZZPerson.COLUMNNAME_ZZOtherIDNo,
							X_ZZ_AlternateIDType.Table_Name, X_ZZ_AlternateIDType.COLUMNNAME_ZZ_AlternateIDType_ID),
							null);
		}

		userQuery.addTableDirectJoin(X_ZZ_AlternateIDType.Table_Name);

		userQuery.setParameters(idValue, idTypeId);
		userQuery.setOnlyActiveRecords(true);
		person = userQuery.firstOnly();

		X_ZZLearner learnerSaved = null;

		if (person != null) {
			daoManage.setDao(person);
			learnerSaved = findLearnerForPerson(person.getZZPerson_ID(), null);

			if (firstNameCol != null) {
				firstNameCol.setDefaultValue(person.getZZFirstName());
			}
		} else {
			daoManage.resetDao(X_ZZPerson.Table_Name);
			if (firstNameCol != null) {
				firstNameCol.setDefaultValue(null);
			}
		}

		if (learnerSaved != null) {
			daoManage.setDao(learnerSaved);
		} else {
			daoManage.resetDao(X_ZZLearner.Table_Name);
		}

		draftRegistration = null;
		targetChildPo = null;
		registrationDao.resetDao(X_ZZLearnerDGProgramme.Table_Name);

		isNew = learnerSaved == null;
		learner = learnerSaved;

		loadData();
	}

	private X_ZZLearner findLearnerForPerson(int personId, String trxName) {
		return new Query(Env.getCtx(), X_ZZLearner.Table_Name, X_ZZLearner.COLUMNNAME_ZZPerson_ID + " = ?", trxName)
				.setParameters(personId)
				.setOnlyActiveRecords(true)
				.firstOnly();
	}

	private void loadData() {
		resetGeneralDetailIdentityDefaults();
		reloadTableAndNotify(tmNames);

		if (mainTab != null && mainTab.getTabPanelModel() != null) {
			mainTab.getTabPanelModel().forEach(tabModel -> {
				tabModel.getCompModel().forEach(tableModel -> {
					reloadTableAndNotify((TableModel) tableModel);
				});
			});

			mainTab.getTabPanelModel().forEach(tabModel -> {
				tabModel.getCompModel().forEach(tableModel -> {
					((TableModel) tableModel).loadSavedData();
				});
			});
		}
		populateDisabilityFromPerson();
	}

	private void initForm() {
		tmNames = initTbName();
		initGeneralDetail();
		initContactDetail();
		// Health Functions Values tab removed as per client request
		// initHealthFunction();
		initAddresss();
		initParentDetails();
		initEducationDetail();
		initPostSchoolEducation();
		initExperientialLearning();
		// Employment History tab removed as per client request
		// initEmploymentHistory();
		if (!amendMode) {
			initRegistrationTab();
		}
		initUploadDocument();
		populateDisabilityFromPerson();
	}

	ColumnModel idNoCol;
	ListColumnModel<X_ZZ_AlternateIDType> alternateIDTypeCol;
	ColumnModel								dateOfBirthCol;
	ColumnModel								genderCol;
	ListColumnModel<ValueNamePair>			disabilityCol;

	private void autoPopulateDobAndGender(String idNumber, RowModel rowModel)
	{
		BuildFormUtil.autoPopulateDobAndGender(idNumber, rowModel, dateOfBirthCol, genderCol, true);
	}

	private void initGeneralDetail() {
		List<ColumnModel> cols = new ArrayList<>();

		alternateIDTypeCol = IDTypeCellModel.getIDTypeCol();
		alternateIDTypeCol.setTableName(X_ZZPerson.Table_Name);
		alternateIDTypeCol.setEventHandle((event, cellMode) -> {
			@SuppressWarnings("unchecked")
			ListCellModel<X_ZZ_AlternateIDType> alternateIDCellMode = (ListCellModel<X_ZZ_AlternateIDType>) cellMode;
			alternateIDCellMode.resetDefaultValue();
			alternateIDCellMode.getColModel().setDefaultValue(alternateIDCellMode.getSelectedItem().getName(),
					MasterUtil.nameAlternateIdTypeCompare);
			IDCellModel idCellMode = (IDCellModel) cellMode.getRowModel().get(idNoCol);
			idCellMode.validate();
		});
		cols.add(alternateIDTypeCol);

		idNoCol = IDCellModel.getIDColumnModel().required().setTableName(X_ZZPerson.Table_Name).setReadonly(true);
		idNoCol.setEventHandle((event, cellMode) -> {
			Object idValue = cellMode.getDirtyValue();
			if (idValue != null) {
				cellMode.getColModel().setDefaultValue(idValue);
				String idString = idValue.toString().trim();
				if (idString.matches("\\d{13}")) {
					autoPopulateDobAndGender(idString, cellMode.getRowModel());
				}
			}
		});
		cols.add(idNoCol);

		dateOfBirthCol = DateCellModel.getDateColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_Birthday),
				X_ZZPerson.COLUMNNAME_Birthday).required().setTableName(X_ZZPerson.Table_Name);
		cols.add(dateOfBirthCol);

		genderCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_ZZGender),
				X_ZZPerson.COLUMNNAME_ZZGender, MasterUtil.getLkpGenders(), title -> {
					return title.getName();
				}, title -> {
					return title.getValue();
				}).setzClass(ValueNamePair.class).required();
		cols.add(genderCol);

		ColumnModel equityCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_ZZEquity),
				X_ZZPerson.COLUMNNAME_ZZEquity, MasterUtil.getLkpEquity(), title -> {
					return title.toString();
				}, title -> {
					return title.getValue();
				}).setzClass(ValueNamePair.class).required();
		cols.add(equityCol);

		ColumnModel homeLanguageCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_ZZ_LI_HomeLanguage_ID),
				X_ZZPerson.COLUMNNAME_ZZ_LI_HomeLanguage_ID, MasterUtil.getHomeLanguage(), title -> {
					return title.getName();
				}, title -> {
					return title.getZZ_LI_HomeLanguage_ID();
				}).setzClass(X_ZZ_LI_HomeLanguage.class).setUseForID(true).required();
		cols.add(homeLanguageCol);

		ColumnModel nationalityCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_ZZ_Nationality_ID),
				X_ZZPerson.COLUMNNAME_ZZ_Nationality_ID, MasterUtil.getNationality(), title -> {
					return title.getName();
				}, title -> {
					return title.getZZ_Nationality_ID();
				}).setzClass(X_ZZ_Nationality.class).setUseForID(true).required();
		cols.add(nationalityCol);

		ColumnModel citizenResidentialStatusCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name,
						X_ZZPerson.COLUMNNAME_ZZ_LI_CitizenResidentialStatus_ID),
				X_ZZPerson.COLUMNNAME_ZZ_LI_CitizenResidentialStatus_ID, MasterUtil.getCitizenResidentialStatus(),
				title -> {
					return title.getName();
				}, title -> {
					return title.getZZ_LI_CitizenResidentialStatus_ID();
				}).setzClass(X_ZZ_LI_CitizenResidentialStatus.class).setUseForID(true).required();
		cols.add(citizenResidentialStatusCol);

		ColumnModel socioEconomicStatusCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name,
						X_ZZPerson.COLUMNNAME_ZZ_LI_SocioEconomicStatus_ID),
				X_ZZPerson.COLUMNNAME_ZZ_LI_SocioEconomicStatus_ID, MasterUtil.getSocioEconomicStatus(), title -> {
					return title.getName();
				}, title -> {
					return title.getZZ_LI_SocioEconomicStatus_ID();
				}).setzClass(X_ZZ_LI_SocioEconomicStatus.class).setUseForID(true).required();
		cols.add(socioEconomicStatusCol);

		List<ValueNamePair> yesNoDisability = List.of(
				new ValueNamePair("Y", "Yes"),
				new ValueNamePair("N", "No"));
		disabilityCol = ListCellModel.getListColumnModel(
				"Disability",
				null,
				yesNoDisability,
				ValueNamePair::getName,
				ValueNamePair::getValue);
		disabilityCol.setzClass(ValueNamePair.class).required();
		disabilityCol.setDefaultValue(new ValueNamePair("N", "No"), (cell, item) -> "N".equals(item.getValue()));
		disabilityCol.setEventHandle((event, cellModel) -> {
			if (person != null && cellModel != null) {
				Object val = cellModel.getValue();
				boolean isYes = false;
				if (val instanceof ValueNamePair) {
					isYes = "Y".equalsIgnoreCase(((ValueNamePair) val).getValue());
				} else if (val != null) {
					isYes = "Y".equalsIgnoreCase(val.toString()) || "Yes".equalsIgnoreCase(val.toString());
				}
				if (person.get_ColumnIndex("ZZ_IsDisability") >= 0) {
					person.set_ValueOfColumn("ZZ_IsDisability", isYes ? "Y" : "N");
				}
			}
			updateDisabilityLetterMandatoryState();
		});
		cols.add(disabilityCol);

		tmGeneralDetail = TableModel.getTableBean(TableModel.class, cols, false, X_ZZPerson.Table_Name);
		tmGeneralDetail.setSclass("srd-general srd-general-learner");

		tmGeneralDetail.setDaoManage(daoManage);

		tmGeneralDetail.init();

		NavTabPanel tabPanelGeneralDetail = new NavTabPanel(mainTab);
		tabPanelGeneralDetail.setTabTitle("General Details");
		tabPanelGeneralDetail.getCompModel().add(tmGeneralDetail);
	}

	ColumnModel firstNameCol;

	private TableModel initTbName() {
		List<ColumnModel> cols = new ArrayList<>();

		ColumnModel greettingCol = ListCellModel.getLkpTitleColumnModel();
		greettingCol.setTableName(X_ZZPerson.Table_Name);
		cols.add(greettingCol);

		firstNameCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_ZZFirstName),
				X_ZZPerson.COLUMNNAME_ZZFirstName).required();

		cols.add(firstNameCol);

		ColumnModel midNameCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_ZZMiddleName),
				X_ZZPerson.COLUMNNAME_ZZMiddleName);
		cols.add(midNameCol);

		ColumnModel surnameCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_Surname),
				X_ZZPerson.COLUMNNAME_Surname).required();
		cols.add(surnameCol);

		TableModel tmNames = TableModel.getTableBean(TableModel.class, cols, false, X_ZZPerson.Table_Name);
		tmNames.setSclass("srd-name srd-name-assessor");
		tmNames.setDaoManage(daoManage);
		tmNames.init();

		return tmNames;
	}

	private void initContactDetail() {
		List<ColumnModel> cols = new ArrayList<>();

		ColumnModel cellPhoneNumberCol = CellModel.getColModelForPhone(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_Phone),
				X_ZZPerson.COLUMNNAME_Phone).required();
		cols.add(cellPhoneNumberCol);

		ColumnModel telephoneNumberCol = CellModel.getColModelForPhone(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_Phone2),
				X_ZZPerson.COLUMNNAME_Phone2);
		cols.add(telephoneNumberCol);

		ColumnModel emailCol = CellModel.getColModelForEmail(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_EMail),
				X_ZZPerson.COLUMNNAME_EMail).required();
		cols.add(emailCol);

		tmContactDetail = TableModel.getTableBean(TableModel.class, cols, false, X_ZZPerson.Table_Name);
		tmContactDetail.setSclass("srd-contact srd-contact-learner");
		tmContactDetail.setDaoManage(daoManage);
		tmContactDetail.init();

		NavTabPanel contactDetailTab = new NavTabPanel(mainTab);
		contactDetailTab.setTabTitle("Contact Details");
		contactDetailTab.getCompModel().add(tmContactDetail);

	}

	private void initAddresss() {
		tmPostalAddress = BuildFormUtil.getAddressDetailComp(SettingTableMode.getSimple("Postal"),
				SettingAddress.getSimple("Postal"));

		tmPhysicalAddress = BuildFormUtil.getAddressDetailComp(SettingTableMode.getSimple("Physical"),
				SettingAddress.getSimple("Physical", tmPostalAddress));

		NavTabPanel addressDetailTab = new NavTabPanel(mainTab);
		addressDetailTab.setSclass("sdr-address sdr-address-learner");
		addressDetailTab.setTabTitle("Address Details");
		addressDetailTab.getCompModel().add(tmPhysicalAddress);
		addressDetailTab.getCompModel().add(tmPostalAddress);

		tmPhysicalAddress.setAfterAppSave((tableModel, trxName) -> {
			TableModel tmAddress = (TableModel) tableModel;
			MLocation location = tmAddress.getRow().getDataOneRow(MLocation.class, MLocation.Table_Name);
			if (location != null) {
				person.setZZPhysicalLocation_ID(location.getC_Location_ID());
				person.saveEx(trxName);
			}
			return true;
		});

		tmPostalAddress.setAfterAppSave((tableModel, trxName) -> {
			TableModel tmAddress = (TableModel) tableModel;
			MLocation location = tmAddress.getRow().getDataOneRow(MLocation.class, MLocation.Table_Name);
			if (location != null) {
				person.setZZPostalLocation_ID(location.getC_Location_ID());
				person.saveEx(trxName);
			}
			return true;
		});

		tmPhysicalAddress.setLoadSavedDataHandle(tm -> {
			if (person != null && person.getZZPhysicalLocation_ID() > 0) {
				MLocation physicalLocation = MLocation.getCopy(Env.getCtx(),
						person.getZZPhysicalLocation_ID(), null);
				tm.getRow().setDataOneRow(physicalLocation);
			} else {
				tm.getRow().setDataOneRow(null);
			}
			tm.reloadDao();
		});

		tmPostalAddress.setLoadSavedDataHandle(tm -> {
			if (person != null && person.getZZPostalLocation_ID() > 0) {
				MLocation postalLocation = MLocation.getCopy(Env.getCtx(),
						person.getZZPostalLocation_ID(), null);
				tm.getRow().setDataOneRow(postalLocation);
			} else {
				tm.getRow().setDataOneRow(null);
			}
			tm.reloadDao();
		});
	}



	public TableModel getTmNames() {
		return tmNames;
	}

	public NavTab getMainTab() {
		return mainTab;
	}

	public void setMainTab(NavTab mainTab) {
		this.mainTab = mainTab;
	}

	public boolean isRegistrationTabActive() {
		if (registrationTabPanel != null && mainTab != null && mainTab.getTabPanelModel() != null) {
			java.util.Set<NavTabPanel> selection = mainTab.getTabPanelModel().getSelection();
			if (selection != null && !selection.isEmpty()) {
				NavTabPanel active = selection.iterator().next();
				if (active != null) {
					return active == registrationTabPanel || "Registration".equalsIgnoreCase(active.getTabTitle())
							|| (active.getTabTitle() != null && active.getTabTitle().endsWith("DETAILS"));
				}
			}
			return false;
		}
		return false;
	}

	@Override
	public String getBtNextLabel(NavTab navTab) {
		if (isRegistrationTabActive()) {
			return "Download Agreement & Next";
		}
		return "Next";
	}

	@Override
	public String getBtNextIcon(NavTab navTab) {
		if (isRegistrationTabActive()) {
			return "z-icon-file-pdf";
		}
		return "z-icon-arrow-right";
	}

	private int getActiveTabIndex(NavTab navTab) {
		if (navTab == null || navTab.getTabPanelModel() == null || navTab.getTabPanelModel().isEmpty()) {
			return 0;
		}
		java.util.Set<NavTabPanel> selection = navTab.getTabPanelModel().getSelection();
		if (selection != null && !selection.isEmpty()) {
			NavTabPanel active = selection.iterator().next();
			int idx = navTab.getTabPanelModel().indexOf(active);
			if (idx >= 0) return idx;
		}
		return 0;
	}

	private int getRegistrationTabIndex() {
		if (amendMode) {
			return -1;
		}
		if (registrationTabPanel != null && mainTab != null && mainTab.getTabPanelModel() != null) {
			int idx = mainTab.getTabPanelModel().indexOf(registrationTabPanel);
			if (idx >= 0) return idx;
		}
		if (mainTab != null && mainTab.getTabPanelModel() != null) {
			for (int i = 0; i < mainTab.getTabPanelModel().size(); i++) {
				NavTabPanel p = mainTab.getTabPanelModel().get(i);
				if (p != null && ("Registration".equalsIgnoreCase(p.getTabTitle())
						|| (p.getTabTitle() != null && p.getTabTitle().endsWith("DETAILS")))) {
					return i;
				}
			}
		}
		return 7;
	}

	@Override
	public boolean onNextTab(NavTab navTab) {
		if (navTab == null) {
			return false;
		}

		int activeIndex = getActiveTabIndex(navTab);
		List<NavTabPanel> tabPanels = navTab.getTabPanelModel();

		// 1. Validate header tmNames (Title, First Name, Surname, etc.)
		if (tmNames != null && !tmNames.validate(null)) {
			return true;
		}

		// 2. Validate ONLY details of tabs from 0 up to activeIndex (till this tab)
		// Do NOT check for other tabs' mandatory fields (> activeIndex)
		boolean allValidTillCurrent = true;
		if (tabPanels != null) {
			for (int i = 0; i <= activeIndex && i < tabPanels.size(); i++) {
				NavTabPanel panel = tabPanels.get(i);
				if (panel != null) {
					if (!panel.validate(null)) {
						allValidTillCurrent = false;
					}
				}
			}
		}

		if (!allValidTillCurrent) {
			return true; // Stop: mandatory fields on tabs up to this tab are missing
		}

		// 3. Save details of tabs up to activeIndex
		if (!saveTillTabOnNext(activeIndex)) {
			return true;
		}

		// 4. Special handling if on Registration tab: download the agreement.
		int regIndex = getRegistrationTabIndex();
		if (activeIndex == regIndex || isRegistrationTabActive()) {
			boolean downloaded = downloadLearnerAgreement();
			if (!downloaded) {
				return true;
			}
		}

		// 5. Advance to the next tab
		navTab.doNextTab();
		BindUtils.postNotifyChange(null, null, this, "registrationTabActive");
		return true;
	}

	private boolean saveTillTabOnNext(int activeIndex) {
		try {
			trxWrapperFunc(trxName -> {
				doSaveTillTab(activeIndex, trxName);
			}, getClass().getName() + "_onNextSave", this);

			if (draftRegistration != null && draftRegistration.get_ID() > 0) {
				draftRegistration = new X_ZZLearnerDGProgramme(Env.getCtx(), draftRegistration.get_ID(), null);
			}
			if (learner != null && learner.get_ID() > 0) {
				learner = new X_ZZLearner(Env.getCtx(), learner.get_ID(), null);
			}
			if (person != null && person.get_ID() > 0) {
				person = new X_ZZPerson(Env.getCtx(), person.get_ID(), null);
			}
			return true;
		} catch (Exception e) {
			log.log(Level.WARNING, "Failed to save record on Next: " + e.getMessage(), e);
			showException(e);
			return false;
		}
	}

	private void doSaveTillTab(int activeIndex, String trxName) {
		if (!identityValidated) {
			throw new AdempiereException("Validate the learner before saving the registration.");
		}
		X_ZZLearnerDGProgramme draft = amendMode ? null : checkRegistrationBeforeSave(trxName);
		if (learner == null) {
			learner = (X_ZZLearner) daoManage.getDaoForSave(X_ZZLearner.Table_Name);
		}
		if (person == null) {
			person = (X_ZZPerson) daoManage.getDaoForSave(X_ZZPerson.Table_Name);
		}

		if (draft != null) {
			registrationDao.setDao(draft);
		}

		// 1. Sync and save tmNames (header)
		if (tmNames != null) {
			tmNames.syncUIToDao(trxName);
			tmNames.saveToDb(trxName);
		}

		// 2. Sync and save only tab panels from 0 up to activeIndex
		if (mainTab != null && mainTab.getTabPanelModel() != null) {
			List<NavTabPanel> tabPanels = mainTab.getTabPanelModel();
			for (int i = 0; i <= activeIndex && i < tabPanels.size(); i++) {
				NavTabPanel panel = tabPanels.get(i);
				if (panel != null) {
					panel.syncUIToDao(trxName);
					panel.saveToDb(trxName);
					processAfterAppSave(panel, trxName);
				}
			}
		}

		// 3. Save DAOs in daoManage
		daoManage.setTrxName(trxName);
		daoManage.saveDao(trxName);

		// 4. Update disability flag and save person
		boolean disabilitySelected = isDisabilitySelected();
		if (person != null) {
			if (person.get_ColumnIndex("ZZ_IsDisability") >= 0) {
				person.set_ValueOfColumn("ZZ_IsDisability", disabilitySelected ? "Y" : "N");
			}
			validatePersonUniqueId(person, trxName);
			person.saveEx(trxName);
		}

		// 5. Save learner
		if (learner != null && person != null && person.get_ID() > 0) {
			learner.setZZPerson_ID(person.getZZPerson_ID());
			int currentUserId = Env.getAD_User_ID(Env.getCtx());
			if (currentUserId > 0) {
				learner.setZZ_SDPAdmin_ID(currentUserId);
			}
			learner.saveEx(trxName);
		}

		// 6. Save child tables up to activeIndex
		if (learner != null && learner.getZZLearner_ID() > 0) {
			saveChildTablesTillTab(trxName, learner.getZZLearner_ID(), activeIndex);
		}

		// 7. Save registration record ONLY if activeIndex reaches the Registration tab
		int regIndex = getRegistrationTabIndex();
		if (!amendMode && regIndex >= 0 && activeIndex >= regIndex && learner != null && learner.getZZLearner_ID() > 0) {
			saveRegistrationRecord(trxName, learner.getZZLearner_ID(), draft);
		}
	}

	private void processAfterAppSave(ISaveForm form, String trxName) {
		if (form == null) return;
		if (form.getAfterAppSave() != null) {
			form.getAfterAppSave().apply(form, trxName);
		}
		List<ISaveForm> children = form.getChildren();
		if (children != null) {
			for (ISaveForm child : children) {
				processAfterAppSave(child, trxName);
			}
		}
	}

	private void validatePersonUniqueId(X_ZZPerson person, String trxName) {
		if (person == null) return;
		int alternateIdTypeId = person.getZZ_AlternateIDType_ID();
		if (alternateIdTypeId > 0) {
			X_ZZ_AlternateIDType altType = new X_ZZ_AlternateIDType(Env.getCtx(), alternateIdTypeId, null);
			if (IDCellModel.idTypeRSA_ID.equals(altType.getName())) {
				String idPassportNo = person.getZZ_ID_Passport_No();
				if (idPassportNo != null && !idPassportNo.isBlank()) {
					String sql = "SELECT COUNT(1) FROM ZZPerson WHERE ZZ_ID_Passport_No = ? AND ZZ_AlternateIDType_ID = ? AND ZZPerson_ID != ? AND IsActive='Y'";
					int count = DB.getSQLValue(trxName, sql, idPassportNo, alternateIdTypeId, person.get_ID());
					if (count > 0) {
						throw new AdempiereException(
								"A person with this ID Type and ID Number already exists in the system.");
					}
				}
			} else {
				String otherIdNo = person.getZZOtherIDNo();
				if (otherIdNo != null && !otherIdNo.isBlank()) {
					String sql = "SELECT COUNT(1) FROM ZZPerson WHERE ZZOtherIDNo = ? AND ZZ_AlternateIDType_ID = ? AND ZZPerson_ID != ? AND IsActive='Y'";
					int count = DB.getSQLValue(trxName, sql, otherIdNo, alternateIdTypeId, person.get_ID());
					if (count > 0) {
						throw new AdempiereException(
								"A person with this ID Type and ID Number already exists in the system.");
					}
				}
			}
		}
	}

	@Override
	public void doSave(String trxName) {
		if (!isSubmitting()) {
			int activeIndex = getActiveTabIndex(mainTab);
			doSaveTillTab(activeIndex, trxName);
			return;
		}

		if (!identityValidated) {
			throw new AdempiereException("Validate the learner before saving the registration.");
		}
		X_ZZLearnerDGProgramme draft = amendMode ? null : checkRegistrationBeforeSave(trxName);
		if (learner == null) {
			learner = (X_ZZLearner) daoManage.getDaoForSave(X_ZZLearner.Table_Name);
		}
		if (person == null) {
			person = (X_ZZPerson) daoManage.getDaoForSave(X_ZZPerson.Table_Name);
		}

		if (draft != null) {
			registrationDao.setDao(draft);
		}
		try {
			super.doSave(trxName);
		} finally {
			if (draftRegistration != null) {
				registrationDao.setDao(draftRegistration);
			}
		}

		boolean disabilitySelected = isDisabilitySelected();
		if (person != null) {
			if (person.get_ColumnIndex("ZZ_IsDisability") >= 0) {
				person.set_ValueOfColumn("ZZ_IsDisability", disabilitySelected ? "Y" : "N");
			}
			validatePersonUniqueId(person, trxName);
			person.saveEx(trxName);
		}

		learner.setZZPerson_ID(person.getZZPerson_ID());
		int currentUserId = Env.getAD_User_ID(Env.getCtx());
		if (currentUserId > 0) {
			learner.setZZ_SDPAdmin_ID(currentUserId);
		}
		learner.saveEx(trxName);

		saveChildTables(trxName, learner.getZZLearner_ID());
		if (!amendMode) {
			saveRegistrationRecord(trxName, learner.getZZLearner_ID(), draft);
		}
	}

	private X_ZZLearnerDGProgramme checkRegistrationBeforeSave(String trxName) {
		int learnerId = learner == null ? 0 : learner.getZZLearner_ID();
		if (learnerId <= 0) {
			if (person != null && person.get_ID() > 0) {
				// An existing person may be registered for the first time in two sessions.
				boolean personExists = new Query(Env.getCtx(), X_ZZPerson.Table_Name,
						X_ZZPerson.COLUMNNAME_ZZPerson_ID + " = ?", trxName)
						.setParameters(person.get_ID())
						.setForUpdate(true)
						.match();
				if (!personExists || findLearnerForPerson(person.get_ID(), trxName) != null) {
					throw new AdempiereException("The learner's details have changed. Open the form and validate again.");
				}
			}
			return null;
		}

		// Serialize registrations for the same learner, even if there is no
		// registration row to lock yet.
		boolean learnerExists = new Query(Env.getCtx(), X_ZZLearner.Table_Name,
				X_ZZLearner.COLUMNNAME_ZZLearner_ID + " = ?", trxName)
				.setParameters(learnerId)
				.setForUpdate(true)
				.match();
		if (!learnerExists) {
			throw new AdempiereException("The learner is no longer available. Open the form again.");
		}
		if (draftRegistration == null) {
			if (hasOpenRegistration(learnerId, trxName)) {
				throw new AdempiereException(OPEN_REGISTRATION_MESSAGE);
			}
			return null;
		}

		X_ZZLearnerDGProgramme draft = registrationQuery(
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID + " = ?", trxName)
				.setParameters(learnerId, draftRegistration.get_ID())
				.setOnlyActiveRecords(true)
				.setForUpdate(true)
				.first();
		if (draft == null || !X_ZZLearnerDGProgramme.ZZ_DOCSTATUS_Draft.equals(draft.getZZ_DocStatus())) {
			throw new AdempiereException(DRAFT_ONLY_MESSAGE);
		}
		if (!Objects.equals(draft.getUpdated(), draftRegistration.getUpdated())) {
			throw new AdempiereException("This draft has changed since it was opened. Open the form again.");
		}
		return draft;
	}

	private void saveChildTables(String trxName, int learnerId) {
		saveChildTablesTillTab(trxName, learnerId, Integer.MAX_VALUE);
	}

	private void saveChildTablesTillTab(String trxName, int learnerId, int maxTabIndex) {
		// 1. Parent/Guardian Details (Tab 3)
		if (maxTabIndex >= 3 && tmParentDetails != null && tmParentDetails.getRow() != null) {
			X_ZZ_ParentDetails pd = tmParentDetails.getRow().getDataOneRow(X_ZZ_ParentDetails.class, X_ZZ_ParentDetails.Table_Name);
			boolean hasPd = pd != null && (pd.getZZParentPerson_ID() > 0
					|| (pd.getZZFirstName() != null && !pd.getZZFirstName().isBlank())
					|| (pd.getZZMiddleName() != null && !pd.getZZMiddleName().isBlank())
					|| (pd.getSurname() != null && !pd.getSurname().isBlank())
					|| (pd.getTitle() != null && !pd.getTitle().isBlank()));
			if (hasPd) {
				pd.setZZLearner_ID(learnerId);
				pd.saveEx(trxName);
			}
		}

		// 2. Post School Educational Details (Tab 5)
		if (maxTabIndex >= 5 && tmPostSchoolEducation != null && tmPostSchoolEducation.getRow() != null) {
			X_ZZ_PostSchoolEducation_Details ps = tmPostSchoolEducation.getRow()
					.getDataOneRow(X_ZZ_PostSchoolEducation_Details.class, X_ZZ_PostSchoolEducation_Details.Table_Name);
			int qualInstId = 0;
			if (qualificationWithInstCol != null && tmPostSchoolEducation.getRow().get(qualificationWithInstCol) != null) {
				qualInstId = extractId(tmPostSchoolEducation.getRow().get(qualificationWithInstCol).getValue());
			}
			if (ps != null && ps.get_ColumnIndex(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID) >= 0) {
				ps.set_ValueOfColumn(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID,
						qualInstId > 0 ? Integer.valueOf(qualInstId) : null);
			}
			boolean hasPs = ps != null && ((ps.getQualification() != null && !ps.getQualification().isBlank())
					|| qualInstId > 0
					|| (ps.getName() != null && !ps.getName().isBlank())
					|| ps.getZZ_DateAchieved() != null
					|| ps.getOFO_Occupation_ID() > 0
					|| (ps.getDescription() != null && !ps.getDescription().isBlank()));
			if (hasPs) {
				ps.setZZLearner_ID(learnerId);
				if (ps.getName() == null || ps.getName().isBlank()) {
					String nm = ps.getQualification() != null && !ps.getQualification().isBlank()
							? ps.getQualification() : "Post School Education";
					if (nm.length() > 60) {
						nm = nm.substring(0, 60);
					}
					ps.setName(nm);
				} else if (ps.getName().length() > 60) {
					ps.setName(ps.getName().substring(0, 60));
				}
				ps.saveEx(trxName);
			}
		}

		// 3. Experiential Learning (Tab 6)
		if (maxTabIndex >= 6 && tmExperientialLearning != null && tmExperientialLearning.getRow() != null) {
			X_ZZ_ExperientialLearning exp = tmExperientialLearning.getRow()
					.getDataOneRow(X_ZZ_ExperientialLearning.class, X_ZZ_ExperientialLearning.Table_Name);
			if (tmContactableReference != null && tmContactableReference.getRow() != null) {
				X_ZZ_ExperientialLearning ref = tmContactableReference.getRow()
						.getDataOneRow(X_ZZ_ExperientialLearning.class, X_ZZ_ExperientialLearning.Table_Name);
				if (ref != null && exp != null) {
					if (ref.getTitle() != null && !ref.getTitle().isBlank())
						exp.setTitle(ref.getTitle());
					if (ref.getName() != null && !ref.getName().isBlank())
						exp.setName(ref.getName());
				}
			}
			boolean hasExp = exp != null && ((exp.getZZ_ExperianceWork() != null && !exp.getZZ_ExperianceWork().isBlank())
					|| exp.getDateFrom() != null
					|| exp.getDateTo() != null
					|| (exp.getZZ_NameWork() != null && !exp.getZZ_NameWork().isBlank())
					|| (exp.getTitle() != null && !exp.getTitle().isBlank())
					|| (exp.getName() != null && !exp.getName().isBlank()));
			if (hasExp) {
				exp.setZZLearner_ID(learnerId);
				if (exp.getName() == null || exp.getName().isBlank()) {
					String nm = exp.getZZ_NameWork() != null && !exp.getZZ_NameWork().isBlank()
							? exp.getZZ_NameWork() : "Experiential Learning";
					if (nm.length() > 60) {
						nm = nm.substring(0, 60);
					}
					exp.setName(nm);
				} else if (exp.getName().length() > 60) {
					exp.setName(exp.getName().substring(0, 60));
				}
				exp.saveEx(trxName);
			}
		}

		// 4. Employment History
		if (tmEmploymentHistory != null && tmEmploymentHistory.getRow() != null) {
			X_ZZ_EmploymentHistory eh = tmEmploymentHistory.getRow()
					.getDataOneRow(X_ZZ_EmploymentHistory.class, X_ZZ_EmploymentHistory.Table_Name);
			CellModel uploadCell = tmEmploymentHistory.getRow().get(empUploadCol);
			boolean hasUpload = uploadCell instanceof UploadCellModel
					&& (((UploadCellModel) uploadCell).hasBytes() || ((UploadCellModel) uploadCell).getFileName() != null);
			boolean hasEh = eh != null && ((eh.getPosition() != null && !eh.getPosition().isBlank())
					|| (eh.getCompanyCode() != null && !eh.getCompanyCode().isBlank())
					|| eh.getDuration() > 0
					|| (eh.getZZ_Location() != null && !eh.getZZ_Location().isBlank())
					|| (eh.getDescription() != null && !eh.getDescription().isBlank())
					|| hasUpload);
			if (hasEh) {
				eh.setZZLearner_ID(learnerId);
				eh.saveEx(trxName);
				if (uploadCell instanceof UploadCellModel) {
					((UploadCellModel) uploadCell).attachFile(eh, trxName);
				}
			}
		}
	}

	private void initParentDetails() {
		List<ColumnModel> cols = new ArrayList<>();

		parentTitleCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZ_ParentDetails.Table_Name,
						X_ZZ_ParentDetails.COLUMNNAME_Title),
				X_ZZ_ParentDetails.COLUMNNAME_Title,
				MasterUtil.getLkpTitleLists(),
				title -> title.getName(),
				title -> title.getValue()
		).setzClass(ValueNamePair.class);

		parentPersonCol = ValueAdaptCellModel.getValueAdaptColumnModel(
				"ID/Passport No.",
				X_ZZ_ParentDetails.COLUMNNAME_ZZParentPerson_ID,
				CellModel.SEARCH_CELL);
		parentPersonCol.setBtText("");

		parentPersonCol.setEventHandle((event, cellModel) -> {
			showInfoPanel(
					InfoPanelPara.getInstance(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_ZZPerson_ID),
					(obj, infoPanel) -> {
						Object[] objs = (Object[]) obj;
						if (objs == null || objs.length == 0 || objs[0] == null) {
							return;
						}
						int personId = objs[0] instanceof Number ? ((Number) objs[0]).intValue()
								: Integer.parseInt(objs[0].toString());
						X_ZZPerson selected = new X_ZZPerson(Env.getCtx(), personId, null);
						cellModel.setValue(selected);
						RowModel rm = cellModel.getRowModel();
						if (rm.get(parentFirstNameCol) != null) {
							rm.get(parentFirstNameCol).setValue(selected.getZZFirstName());
							BindUtils.postNotifyChange(null, null, rm.get(parentFirstNameCol), "value");
						}
						if (rm.get(parentMiddleNameCol) != null) {
							rm.get(parentMiddleNameCol).setValue(selected.getZZMiddleName());
							BindUtils.postNotifyChange(null, null, rm.get(parentMiddleNameCol), "value");
						}
						if (rm.get(parentSurnameCol) != null) {
							rm.get(parentSurnameCol).setValue(selected.getSurname());
							BindUtils.postNotifyChange(null, null, rm.get(parentSurnameCol), "value");
						}
						if (rm.get(parentTitleCol) != null) {
							String title = selected.getZZLkpTitle();
							if (title != null && !title.isBlank()) {
								ValueNamePair titlePair = MasterUtil.getLkpTitleLists().stream()
										.filter(p -> p.getValue().equalsIgnoreCase(title)
												|| p.getName().equalsIgnoreCase(title))
										.findFirst().orElse(null);
								if (titlePair != null) {
									rm.get(parentTitleCol).setValue(titlePair);
									BindUtils.postNotifyChange(null, null, rm.get(parentTitleCol), "value");
									BindUtils.postNotifyChange(null, null, rm.get(parentTitleCol), "selectedItem");
								}
							}
						}
						updateParentFieldsReadonly(true);
					});
		});

		parentPersonCol.setDisplayAdaptHandle(value -> {
			if (value == null)
				return null;
			X_ZZPerson p = (X_ZZPerson) value;
			if (p.getZZ_ID_Passport_No() != null && !p.getZZ_ID_Passport_No().isBlank()) {
				return p.getZZ_ID_Passport_No();
			}
			if (p.getZZOtherIDNo() != null && !p.getZZOtherIDNo().isBlank()) {
				return p.getZZOtherIDNo();
			}
			String fn = p.getZZFirstName() != null ? p.getZZFirstName() : "";
			String sn = p.getSurname() != null ? p.getSurname() : "";
			return (fn + " " + sn).trim();
		});

		parentPersonCol.setValueAdaptHandle(value -> {
			if (value == null)
				return null;
			X_ZZPerson p = (X_ZZPerson) value;
			return p.getZZPerson_ID();
		});

		parentPersonCol.setValueFromDaoAdaptHandle(obj -> {
			if (obj == null)
				return null;
			Integer id = Integer.class.cast(obj);
			if (id == 0)
				return null;
			return new X_ZZPerson(Env.getCtx(), id, null);
		});

		// 1. ID/Passport No. first
		cols.add(parentPersonCol);

		// 2. Title second
		cols.add(parentTitleCol);

		parentFirstNameCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(X_ZZ_ParentDetails.Table_Name,
						X_ZZ_ParentDetails.COLUMNNAME_ZZFirstName),
				X_ZZ_ParentDetails.COLUMNNAME_ZZFirstName);
		cols.add(parentFirstNameCol);

		parentMiddleNameCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(X_ZZ_ParentDetails.Table_Name,
						X_ZZ_ParentDetails.COLUMNNAME_ZZMiddleName),
				X_ZZ_ParentDetails.COLUMNNAME_ZZMiddleName);
		cols.add(parentMiddleNameCol);

		parentSurnameCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(X_ZZ_ParentDetails.Table_Name,
						X_ZZ_ParentDetails.COLUMNNAME_Surname),
				X_ZZ_ParentDetails.COLUMNNAME_Surname);
		cols.add(parentSurnameCol);

		tmParentDetails = TableModel.getTableBean(TableModel.class, cols, false, X_ZZ_ParentDetails.Table_Name);
		tmParentDetails.setSclass("srd-parent-details");
		tmParentDetails.setRowSaveFilter(row -> false);
		tmParentDetails.init();

		tmParentDetails.setLoadSavedDataHandle(tm -> {
			if (learner != null && learner.getZZLearner_ID() > 0) {
				X_ZZ_ParentDetails pd = new Query(Env.getCtx(), X_ZZ_ParentDetails.Table_Name, "ZZLearner_ID=?", null)
						.setParameters(learner.getZZLearner_ID())
						.setOnlyActiveRecords(true)
						.firstOnly();
				tm.getRow().setDataOneRow(pd);
				boolean hasPerson = pd != null && pd.getZZParentPerson_ID() > 0;
				updateParentFieldsReadonly(hasPerson);
			} else {
				tm.getRow().setDataOneRow(null);
				updateParentFieldsReadonly(false);
			}
			tm.reloadDao();
		});

		NavTabPanel tabPanelParentDetails = new NavTabPanel(mainTab);
		tabPanelParentDetails.setTabTitle("Parent/Guardian Details");
		tabPanelParentDetails.getCompModel().add(tmParentDetails);
	}

	private void updateParentFieldsReadonly(boolean isReadonly) {
		if (parentTitleCol != null) {
			parentTitleCol.setReadonly(isReadonly);
		}
		if (parentFirstNameCol != null) {
			parentFirstNameCol.setReadonly(isReadonly);
		}
		if (parentMiddleNameCol != null) {
			parentMiddleNameCol.setReadonly(isReadonly);
		}
		if (parentSurnameCol != null) {
			parentSurnameCol.setReadonly(isReadonly);
		}
	}

	private void initEducationDetail() {
		List<ColumnModel> cols = new ArrayList<>();

		ValueAdaptColumnModel lastSchoolEmisCol = ValueAdaptCellModel.getValueAdaptColumnModel(
				Msg.getElement(Env.getCtx(), "ZZLastSchoolEmis"), X_ZZPerson.COLUMNNAME_ZZLkpSchoolEmis_ID,
				CellModel.SEARCH_CELL);
		lastSchoolEmisCol.setBtText("");
		lastSchoolEmisCol.required();

		lastSchoolEmisCol.setEventHandle((event, cellModel) -> {
			showInfoPanel(
				InfoPanelPara.getInstance(X_ZZLkpSchoolEmis.Table_Name, X_ZZLkpSchoolEmis.COLUMNNAME_ZZLkpSchoolEmis_ID),
				(obj, infoPanel) -> {
					Object[] objs = (Object[]) obj;
					if (objs == null || objs.length == 0 || objs[0] == null) {
						return;
					}
					int id = objs[0] instanceof Number ? ((Number) objs[0]).intValue() : Integer.parseInt(objs[0].toString());
					X_ZZLkpSchoolEmis selected = new X_ZZLkpSchoolEmis(Env.getCtx(), id, null);
					cellModel.setValue(selected);
				});
		});

		lastSchoolEmisCol.setDisplayAdaptHandle(value -> {
			if (value == null)
				return null;

			X_ZZLkpSchoolEmis schoolEmis = (X_ZZLkpSchoolEmis) value;
			return schoolEmis.getName();
		});

		lastSchoolEmisCol.setValueAdaptHandle(value -> {
			if (value == null)
				return null;

			X_ZZLkpSchoolEmis schoolEmis = (X_ZZLkpSchoolEmis) value;
			return schoolEmis.getZZLkpSchoolEmis_ID();
		});

		lastSchoolEmisCol.setValueFromDaoAdaptHandle(obj -> {
			if (obj == null)
				return null;

			Integer id = Integer.class.cast(obj);
			if (id == 0)
				return null;

			return new X_ZZLkpSchoolEmis(Env.getCtx(), id, null);
		});

		cols.add(lastSchoolEmisCol);

		ColumnModel lastSchoolYearCol = CellModel.getColModelForPositiveNumber(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_ZZLastSchoolYear),
				X_ZZPerson.COLUMNNAME_ZZLastSchoolYear).required();
		cols.add(lastSchoolYearCol);

		ValueAdaptColumnModel areaCodeCol = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_ZZLkpStatssaAreaCode_ID),
				X_ZZPerson.COLUMNNAME_ZZLkpStatssaAreaCode_ID, CellModel.SEARCH_CELL);
		areaCodeCol.setBtText("");
		areaCodeCol.required();

		areaCodeCol.setEventHandle((event, cellModel) -> {
			showInfoPanel(
				InfoPanelPara.getInstance(X_ZZLkpStatssaAreaCode.Table_Name, X_ZZLkpStatssaAreaCode.COLUMNNAME_ZZLkpStatssaAreaCode_ID),
				(obj, infoPanel) -> {
					Object[] objs = (Object[]) obj;
					if (objs == null || objs.length == 0 || objs[0] == null) {
						return;
					}
					int id = objs[0] instanceof Number ? ((Number) objs[0]).intValue() : Integer.parseInt(objs[0].toString());
					X_ZZLkpStatssaAreaCode selected = new X_ZZLkpStatssaAreaCode(Env.getCtx(), id, null);
					cellModel.setValue(selected);
				});
		});

		areaCodeCol.setDisplayAdaptHandle(value -> {
			if (value == null)
				return null;
			X_ZZLkpStatssaAreaCode schoolEmis = (X_ZZLkpStatssaAreaCode) value;
			return schoolEmis.getName();
		});

		areaCodeCol.setValueAdaptHandle(value -> {
			if (value == null)
				return null;

			X_ZZLkpStatssaAreaCode statssaAreaCode = (X_ZZLkpStatssaAreaCode) value;
			return statssaAreaCode.getZZLkpStatssaAreaCode_ID();
		});

		areaCodeCol.setValueFromDaoAdaptHandle(obj -> {
			if (obj == null)
				return null;

			Integer id = Integer.class.cast(obj);
			if (id == 0)
				return null;

			return new X_ZZLkpStatssaAreaCode(Env.getCtx(), id, null);
		});

		cols.add(areaCodeCol);

		ColumnModel popiActStatusCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name, X_ZZPerson.COLUMNNAME_ZZPopiActStatus),
				X_ZZPerson.COLUMNNAME_ZZPopiActStatus, MasterUtil.getPopiActStatus(), title -> {
					return title.getName();
				}, title -> {
					return title.getValue();
				}).setzClass(ValueNamePair.class).required();
		cols.add(popiActStatusCol);

		ColumnModel popiActStatusDateCol = DateCellModel
				.getDateColumnModel(MasterUtil.getNameOfColTranslated(X_ZZPerson.Table_Name,
						X_ZZPerson.COLUMNNAME_ZZPopiActStatusDate), X_ZZPerson.COLUMNNAME_ZZPopiActStatusDate)
				.required();
		cols.add(popiActStatusDateCol);

		tmEducationDetail = TableModel.getTableBean(TableModel.class, cols, false, X_ZZPerson.Table_Name);
		tmEducationDetail.setSclass("srd-education-detail srd-education-detail-learner");
		tmEducationDetail.setDaoManage(daoManage);
		tmEducationDetail.init();

		NavTabPanel tabPanelEducationDetail = new NavTabPanel(mainTab);
		tabPanelEducationDetail.setTabTitle("Education Details");
		tabPanelEducationDetail.getCompModel().add(tmEducationDetail);
	}

	private void initPostSchoolEducation() {
		List<ColumnModel> cols = new ArrayList<>();

		ValueAdaptColumnModel qualificationCol = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZ_PostSchoolEducation_Details.Table_Name,
						X_ZZ_PostSchoolEducation_Details.COLUMNNAME_Qualification),
				X_ZZ_PostSchoolEducation_Details.COLUMNNAME_Qualification,
				CellModel.SEARCH_CELL);
		qualificationCol.setBtText("");

		qualificationCol.setEventHandle((event, cellModel) -> {
			InfoPanelPara para = InfoPanelPara.getInstance(
					X_ZZ_LI_HighestEducation.Table_Name,
					X_ZZ_LI_HighestEducation.COLUMNNAME_ZZ_LI_HighestEducation_ID);
			para.setWhereClause(X_ZZ_LI_HighestEducation.Table_Name + ".IsActive = 'Y'");
			showInfoPanel(para, (obj, infoPanel) -> {
				Object[] objs = (Object[]) obj;
				if (objs == null || objs.length == 0 || objs[0] == null) {
					return;
				}
				X_ZZ_LI_HighestEducation selected = null;
				if (objs[0] instanceof Number) {
					selected = new X_ZZ_LI_HighestEducation(Env.getCtx(), ((Number) objs[0]).intValue(), null);
				} else if (objs[0] instanceof String) {
					String val = (String) objs[0];
					if (val.matches("\\d+")) {
						selected = new X_ZZ_LI_HighestEducation(Env.getCtx(), Integer.parseInt(val), null);
					} else {
						selected = new Query(Env.getCtx(), X_ZZ_LI_HighestEducation.Table_Name,
								X_ZZ_LI_HighestEducation.COLUMNNAME_ZZ_LI_HighestEducation_UU + "=?", null)
								.setParameters(val)
								.first();
					}
				}
				if (selected != null) {
					String qualName = selected.getName();
					if (qualName == null || qualName.isBlank()) {
						qualName = selected.getValue();
					}
					cellModel.setValue(qualName);
					BindUtils.postNotifyChange(null, null, cellModel, "value");
					BindUtils.postNotifyChange(null, null, cellModel, "displayValue");
					if (person != null && selected.getZZ_LI_HighestEducation_ID() > 0) {
						person.setZZ_LI_HighestEducation_ID(selected.getZZ_LI_HighestEducation_ID());
					}
				}
			});
		});

		qualificationCol.setDisplayAdaptHandle(value -> value != null ? value.toString() : null);
		qualificationCol.setValueAdaptHandle(value -> value != null ? value.toString() : null);
		qualificationCol.setValueFromDaoAdaptHandle(obj -> obj != null ? obj.toString() : null);
		cols.add(qualificationCol);

		qualificationWithInstCol = ValueAdaptCellModel.getValueAdaptColumnModel(
				"Qualification with Institution",
				I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID,
				CellModel.SEARCH_CELL);
		qualificationWithInstCol.setBtText("");
		qualificationWithInstCol.setTableName(X_ZZ_PostSchoolEducation_Details.Table_Name);
		qualificationWithInstCol.setDisplayAdaptHandle(value -> {
			if (value instanceof X_ZZ_Institution_Qualifications) {
				return formatQualificationDisplay((X_ZZ_Institution_Qualifications) value);
			}
			if (value instanceof PO) {
				return formatQualificationDisplay((PO) value);
			}
			int id = extractId(value);
			if (id > 0) {
				X_ZZ_Institution_Qualifications q = new X_ZZ_Institution_Qualifications(Env.getCtx(), id, null);
				if (q.get_ID() > 0) {
					return formatQualificationDisplay(q);
				}
			}
			return value != null ? value.toString() : null;
		});
		qualificationWithInstCol.setValueAdaptHandle(value -> {
			int id = extractId(value);
			return id > 0 ? Integer.valueOf(id) : null;
		});
		qualificationWithInstCol.setValueFromDaoAdaptHandle(obj -> {
			int id = extractId(obj);
			if (id <= 0) {
				return null;
			}
			X_ZZ_Institution_Qualifications q = new X_ZZ_Institution_Qualifications(Env.getCtx(), id, null);
			return q.get_ID() > 0 ? q : null;
		});
		qualificationWithInstCol.setEventHandle((event, cellModel) -> {
			if (cellModel.getRowModel() != null && !cellModel.getRowModel().isEditable()) {
				return;
			}
			InfoPanelPara para = InfoPanelPara.getInstance(
					I_ZZ_Institution_Qualifications.Table_Name,
					I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID);
			para.setWhereClause(I_ZZ_Institution_Qualifications.Table_Name + "."
					+ I_ZZ_Institution_Qualifications.COLUMNNAME_IsActive + " = 'Y'");
			showInfoPanel(para, (obj, infoPanel) -> {
				Object[] values = (Object[]) obj;
				if (values == null || values.length == 0 || values[0] == null) {
					return;
				}
				int qualId = extractId(values[0]);
				if (qualId <= 0) {
					return;
				}
				X_ZZ_Institution_Qualifications qual = new X_ZZ_Institution_Qualifications(Env.getCtx(), qualId, null);
				if (qual.get_ID() <= 0) {
					return;
				}
				cellModel.setValue(qual);
				cellModel.resetValidate();
				BindUtils.postNotifyChange(null, null, cellModel, "value");
				BindUtils.postNotifyChange(null, null, cellModel, "displayValue");
			});
		});
		cols.add(qualificationWithInstCol);

		ColumnModel dateAchievedCol = DateCellModel.getDateColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZ_PostSchoolEducation_Details.Table_Name,
						X_ZZ_PostSchoolEducation_Details.COLUMNNAME_ZZ_DateAchieved),
				X_ZZ_PostSchoolEducation_Details.COLUMNNAME_ZZ_DateAchieved);
		cols.add(dateAchievedCol);

		ValueAdaptColumnModel linkedOfoCodeCol = ValueAdaptCellModel.getValueAdaptColumnModel(
				"Linked OFO Code",				X_ZZ_PostSchoolEducation_Details.COLUMNNAME_OFO_Occupation_ID,
				CellModel.SEARCH_CELL);
		linkedOfoCodeCol.setBtText("");

		linkedOfoCodeCol.setEventHandle((event, cellModel) -> {
			showInfoPanel(
					InfoPanelPara.getInstance("ZZ_Occupations_Ref", "ZZ_Occupations_Ref_ID"),
					(obj, infoPanel) -> {
						Object[] objs = (Object[]) obj;
						if (objs == null || objs.length == 0 || objs[0] == null) {
							return;
						}
						int occId = objs[0] instanceof Number ? ((Number) objs[0]).intValue()
								: Integer.parseInt(objs[0].toString());
						PO occ = MTable.get(Env.getCtx(), "ZZ_Occupations_Ref").getPO(occId, null);
						if (occ != null) {
							cellModel.setValue(occ);
							RowModel rm = cellModel.getRowModel();
							if (rm.get(linkedOfoDescCol) != null) {
								rm.get(linkedOfoDescCol).setValue(occ.get_ValueAsString("Name"));
							}
						}
					});
		});

		linkedOfoCodeCol.setDisplayAdaptHandle(value -> {
			if (value == null)
				return null;
			PO occ = (PO) value;
			return occ.get_ValueAsString("Value");
		});

		linkedOfoCodeCol.setValueAdaptHandle(value -> {
			if (value == null)
				return null;
			PO occ = (PO) value;
			return occ.get_ID();
		});

		linkedOfoCodeCol.setValueFromDaoAdaptHandle(obj -> {
			if (obj == null)
				return null;
			Integer id = Integer.class.cast(obj);
			if (id == 0)
				return null;
			return MTable.get(Env.getCtx(), "ZZ_Occupations_Ref").getPO(id, null);
		});
		cols.add(linkedOfoCodeCol);

		linkedOfoDescCol = CellModel.getColModelForText(
				"Linked OFO Description",
				X_ZZ_PostSchoolEducation_Details.COLUMNNAME_Description).setReadonly(true);
		cols.add(linkedOfoDescCol);

		tmPostSchoolEducation = TableModel.getTableBean(TableModel.class, cols, false,
				X_ZZ_PostSchoolEducation_Details.Table_Name);
		tmPostSchoolEducation.setSclass("two-col srd-post-school-education");
		tmPostSchoolEducation.setRowSaveFilter(row -> false);
		tmPostSchoolEducation.init();

		tmPostSchoolEducation.setLoadSavedDataHandle(tm -> {
			if (learner != null && learner.getZZLearner_ID() > 0) {
				X_ZZ_PostSchoolEducation_Details ps = new Query(Env.getCtx(),
						X_ZZ_PostSchoolEducation_Details.Table_Name, "ZZLearner_ID=?", null)
						.setParameters(learner.getZZLearner_ID())
						.setOnlyActiveRecords(true)
						.firstOnly();
				if (ps != null && (ps.getName() == null || ps.getName().isBlank()) && ps.getQualification() != null && !ps.getQualification().isBlank()) {
					ps.setName(ps.getQualification());
				}
				tm.getRow().setDataOneRow(ps);
			} else {
				tm.getRow().setDataOneRow(null);
			}
			tm.reloadDao();
			if (learner != null && learner.getZZLearner_ID() > 0 && qualificationWithInstCol != null
					&& tm.getRow() != null && tm.getRow().get(qualificationWithInstCol) != null) {
				X_ZZ_PostSchoolEducation_Details psLoaded = tm.getRow()
						.getDataOneRow(X_ZZ_PostSchoolEducation_Details.class, X_ZZ_PostSchoolEducation_Details.Table_Name);
				if (psLoaded != null
						&& psLoaded.get_ColumnIndex(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID) >= 0) {
					int qualInstId = psLoaded.get_ValueAsInt(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID);
					if (qualInstId > 0) {
						X_ZZ_Institution_Qualifications q = new X_ZZ_Institution_Qualifications(Env.getCtx(), qualInstId, null);
						if (q.get_ID() > 0) {
							CellModel cell = tm.getRow().get(qualificationWithInstCol);
							cell.setValue(q);
							BindUtils.postNotifyChange(null, null, cell, "value");
							BindUtils.postNotifyChange(null, null, cell, "displayValue");
						}
					}
				}
			}
		});

		NavTabPanel tabPanelPostSchoolEducation = new NavTabPanel(mainTab);
		tabPanelPostSchoolEducation.setTabTitle("Post School Educational Details");
		tabPanelPostSchoolEducation.getCompModel().add(tmPostSchoolEducation);
	}

	private void initExperientialLearning() {
		// Section 1: Experiential Learning
		List<ColumnModel> expCols = new ArrayList<>();

		ColumnModel experienceWorkCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(X_ZZ_ExperientialLearning.Table_Name,
						X_ZZ_ExperientialLearning.COLUMNNAME_ZZ_ExperianceWork),
				X_ZZ_ExperientialLearning.COLUMNNAME_ZZ_ExperianceWork);
		expCols.add(experienceWorkCol);

		ColumnModel natureOfWorkCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(X_ZZ_ExperientialLearning.Table_Name,
						X_ZZ_ExperientialLearning.COLUMNNAME_ZZ_NameWork),
				X_ZZ_ExperientialLearning.COLUMNNAME_ZZ_NameWork);
		expCols.add(natureOfWorkCol);

		ColumnModel expDateFromCol = DateCellModel.getDateColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZ_ExperientialLearning.Table_Name,
						X_ZZ_ExperientialLearning.COLUMNNAME_DateFrom),
				X_ZZ_ExperientialLearning.COLUMNNAME_DateFrom);
		expCols.add(expDateFromCol);

		ColumnModel expDateToCol = DateCellModel.getDateColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZ_ExperientialLearning.Table_Name,
						X_ZZ_ExperientialLearning.COLUMNNAME_DateTo),
				X_ZZ_ExperientialLearning.COLUMNNAME_DateTo);
		expCols.add(expDateToCol);

		tmExperientialLearning = TableModel.getTableBean(TableModel.class, expCols, false,
				X_ZZ_ExperientialLearning.Table_Name);
		tmExperientialLearning.setSubSectionHeader("Experiential Learning");
		tmExperientialLearning.setSclass("two-col srd-experiential-learning");
		tmExperientialLearning.setRowSaveFilter(row -> false);
		tmExperientialLearning.init();

		// Section 2: Contactable Reference:
		List<ColumnModel> refCols = new ArrayList<>();

		ColumnModel refTitleCol = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZ_ExperientialLearning.Table_Name,
						X_ZZ_ExperientialLearning.COLUMNNAME_Title),
				X_ZZ_ExperientialLearning.COLUMNNAME_Title,
				MasterUtil.getLkpTitleLists(),
				title -> title.getName(),
				title -> title.getValue()
		).setzClass(ValueNamePair.class);
		refCols.add(refTitleCol);

		ColumnModel refNameCol = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(X_ZZ_ExperientialLearning.Table_Name,
						X_ZZ_ExperientialLearning.COLUMNNAME_Name),
				X_ZZ_ExperientialLearning.COLUMNNAME_Name);
		refCols.add(refNameCol);

		tmContactableReference = TableModel.getTableBean(TableModel.class, refCols, false,
				X_ZZ_ExperientialLearning.Table_Name);
		tmContactableReference.setSubSectionHeader("Contactable Reference:");
		tmContactableReference.setSclass("two-col srd-contactable-reference");
		tmContactableReference.setRowSaveFilter(row -> false);
		tmContactableReference.init();

		tmExperientialLearning.setLoadSavedDataHandle(tm -> {
			if (learner != null && learner.getZZLearner_ID() > 0) {
				X_ZZ_ExperientialLearning exp = new Query(Env.getCtx(),
						X_ZZ_ExperientialLearning.Table_Name, "ZZLearner_ID=?", null)
						.setParameters(learner.getZZLearner_ID())
						.setOnlyActiveRecords(true)
						.firstOnly();
				tm.getRow().setDataOneRow(exp);
			} else {
				tm.getRow().setDataOneRow(null);
			}
			tm.reloadDao();
		});

		tmContactableReference.setLoadSavedDataHandle(tm -> {
			if (learner != null && learner.getZZLearner_ID() > 0) {
				X_ZZ_ExperientialLearning exp = new Query(Env.getCtx(),
						X_ZZ_ExperientialLearning.Table_Name, "ZZLearner_ID=?", null)
						.setParameters(learner.getZZLearner_ID())
						.setOnlyActiveRecords(true)
						.firstOnly();
				tm.getRow().setDataOneRow(exp);
			} else {
				tm.getRow().setDataOneRow(null);
			}
			tm.reloadDao();
		});

		NavTabPanel tabPanelExperientialLearning = new NavTabPanel(mainTab);
		tabPanelExperientialLearning.setTabTitle("Experiential Learning");
		tabPanelExperientialLearning.getCompModel().add(tmExperientialLearning);
		tabPanelExperientialLearning.getCompModel().add(tmContactableReference);
	}

	private void setupPhase2Tabs() {
		if (!amendMode) {
			initRegistrationTab();
		}
		initUploadDocument();
		BindUtils.postNotifyChange(null, null, this, "tmRegistration");
		BindUtils.postNotifyChange(null, null, this, "tmDocumentUpload");
		if (mainTab != null) {
			BindUtils.postNotifyChange(null, null, mainTab, "tabPanelModel");
		}
	}

	private Query registrationQuery(String conditions, String trxName) {
		return new Query(Env.getCtx(), X_ZZLearnerDGProgramme.Table_Name,
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZLearner_ID + " = ? AND " + conditions, trxName);
	}

	private boolean hasOpenRegistration(int learnerId, String trxName) {
		String status = X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_DocStatus;
		return learnerId > 0 && registrationQuery(
				"(" + status + " IS NULL OR " + status + " NOT IN (?, ?, ?))", trxName)
				.setParameters(learnerId, X_ZZLearnerDGProgramme.ZZ_DOCSTATUS_Completed,
						STATUS_CANCELLED, "TE")
				.match();
	}

	private X_ZZLearnerDGProgramme findDraftRegistration(int learnerId, int programmeId) {
		String where = X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_DocStatus + " = ?";
		List<Object> params = new ArrayList<>(List.of(learnerId, X_ZZLearnerDGProgramme.ZZ_DOCSTATUS_Draft));
		if (programmeId > 0) {
			where += " AND (" + X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Program_Master_Data_ID + " = ? OR "
					+ X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_DGProgram_ID + " = ?)";
			params.add(programmeId);
			params.add(programmeId);
		}
		List<X_ZZLearnerDGProgramme> drafts = registrationQuery(where, null)
				.setParameters(params)
				.setOnlyActiveRecords(true)
				.setPage(2, 0)
				.list();
		return drafts.size() == 1 ? drafts.get(0) : null;
	}

	private void loadDraftRegistration(X_ZZLearnerDGProgramme dg) {
		draftRegistration = dg;
		registrationDao.setDao(dg);
		int pmdId = dg.getZZ_Program_Master_Data_ID();
		if (pmdId <= 0) {
			pmdId = dg.getZZ_DGProgram_ID();
		}
		if (pmdId > 0 && (selectedDGProgramme == null || selectedDGProgramme.get_ID() != pmdId)) {
			loadDGProgramme(pmdId);
		}
		int learnerId = dg.getZZLearner_ID();

		InterventionConfig savedConfig = getInterventionConfig(dg.getZZProgramType());
		String savedProgrammeId = dg.getzzlearnerprogram_id();
		if (selectedQualification == null && savedProgrammeId != null && !savedProgrammeId.isBlank()) {
			try {
				int qualificationId = Integer.parseInt(savedProgrammeId.trim());
				if (qualificationId > 0) {
					// 1. Fallback to savedConfig
					if (savedConfig != null) {
						selectedInterventionType = savedConfig.displayName;
						selectedQualification = savedConfig.programmeLoader.apply(qualificationId);
						if (selectedQualification != null) {
							Object code = selectedQualification.get_Value(savedConfig.programmeCodeColumn);
							Object title = selectedQualification.get_Value(savedConfig.programmeTitleColumn);
							selectedQualificationTitle = Objects.toString(code, "") + " - " + Objects.toString(title, "");
						}
					}
					// 2. Fallback to all INTERVENTION_CONFIGS
					if (selectedQualification == null) {
						for (InterventionConfig cfg : LearnerQualficationRegVM.INTERVENTION_CONFIGS) {
							try {
								PO p = cfg.programmeLoader.apply(qualificationId);
								if (p != null && p.get_ID() > 0) {
									selectedQualification = p;
									selectedInterventionType = cfg.displayName;
									Object code = p.get_Value(cfg.programmeCodeColumn);
									Object title = p.get_Value(cfg.programmeTitleColumn);
									selectedQualificationTitle = Objects.toString(code, "") + " - " + Objects.toString(title, "");
									break;
								}
							} catch (Exception ignored) {
							}
						}
					}
				}
			} catch (NumberFormatException ignored) {
				// Some older registrations have a nonnumeric programme ID.
			}
		}

		// Load regQualification if ZZ_Institution_Qualifications_ID is present
		if (regQualification == null && dg != null) {
			int qualId = dg.get_ColumnIndex(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID) >= 0
					? dg.get_ValueAsInt(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID) : 0;
			if (qualId > 0) {
				try {
					X_ZZ_Institution_Qualifications q = new X_ZZ_Institution_Qualifications(Env.getCtx(), qualId, null);
					if (q.get_ID() > 0) {
						regQualification = q;
						regQualificationTitle = formatQualificationDisplay(q);
					}
				} catch (Exception ignored) {
				}
			}
		}

		targetChildPo = null;
		for (InterventionConfig cfg : LearnerQualficationRegVM.INTERVENTION_CONFIGS) {
			if (selectedQualification != null && cfg != getInterventionConfig(selectedInterventionType)) {
				continue;
			}
			String programmeColumn = X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Program_Master_Data_ID;
			if (pmdId <= 0 || MTable.get(Env.getCtx(), cfg.learnerTable).getColumn(programmeColumn) == null) {
				continue;
			}
			PO reg = new Query(Env.getCtx(), cfg.learnerTable,
					X_ZZLearnerDGProgramme.COLUMNNAME_ZZLearner_ID + " = ? AND " + programmeColumn + " = ?", null)
					.setParameters(learnerId, pmdId)
					.setOnlyActiveRecords(true)
					.setOrderBy(cfg.learnerKeyColumn + " DESC")
					.first();
			if (reg != null) {
				targetChildPo = reg;
				if (selectedQualification == null && cfg.learnerProgrammeColumn != null) {
					int progId = reg.get_ValueAsInt(cfg.learnerProgrammeColumn);
					if (progId > 0) {
						selectedInterventionType = cfg.displayName;
						selectedQualification = cfg.programmeLoader.apply(progId);
						if (selectedQualification != null) {
							Object code = selectedQualification.get_Value(cfg.programmeCodeColumn);
							Object title = selectedQualification.get_Value(cfg.programmeTitleColumn);
							selectedQualificationTitle = (code != null ? code.toString() : "") + " - " + (title != null ? title.toString() : "");
						}
					}
				}
				break;
			}
		}
	}

	private InterventionConfig getInterventionConfig(String type) {
		if (INTERVENTION_ARTISANS.equalsIgnoreCase(type)) {
			return LearnerQualficationRegVM.getInterventionConfig("QCTO Artisans");
		}
		return LearnerQualficationRegVM.getInterventionConfig(type);
	}

	private String formatQualificationDisplay(PO qual) {
		if (qual == null) return "";
		if (qual instanceof X_ZZ_Institution_Qualifications) {
			X_ZZ_Institution_Qualifications iq = (X_ZZ_Institution_Qualifications) qual;
			String code = iq.getSaqa_Code();
			String name = iq.getName();
			if (code != null && !code.isBlank() && name != null && !name.isBlank()) {
				return code + " - " + name;
			}
			return code != null && !code.isBlank() ? code : (name != null ? name : "");
		}
		if (qual instanceof X_ZZQualification) {
			X_ZZQualification zq = (X_ZZQualification) qual;
			String ct = zq.getZZ_QualificationCodeAndTitle();
			if (ct != null && !ct.isBlank()) return ct;
			String code = zq.getZZSaqaQualificationCode();
			if (code == null || code.isBlank()) code = zq.getValue();
			String title = zq.getZZSaqaQualificationTitle();
			if (title == null || title.isBlank()) title = zq.getName();
			if (code != null && !code.isBlank() && title != null && !title.isBlank()) {
				return code + " - " + title;
			}
			return code != null && !code.isBlank() ? code : (title != null ? title : "");
		}
		if (qual.get_ColumnIndex(I_ZZ_Institution_Qualifications.COLUMNNAME_Saqa_Code) >= 0) {
			String code = qual.get_ValueAsString(I_ZZ_Institution_Qualifications.COLUMNNAME_Saqa_Code);
			String title = qual.get_ColumnIndex(I_ZZ_Institution_Qualifications.COLUMNNAME_Name) >= 0
					? qual.get_ValueAsString(I_ZZ_Institution_Qualifications.COLUMNNAME_Name) : "";
			if (code != null && !code.isBlank() && title != null && !title.isBlank()) {
				return code + " - " + title;
			}
			if (code != null && !code.isBlank()) return code;
		}
		if (qual.get_ColumnIndex(X_ZZQualification.COLUMNNAME_ZZ_QualificationCodeAndTitle) >= 0) {
			String ct = qual.get_ValueAsString(X_ZZQualification.COLUMNNAME_ZZ_QualificationCodeAndTitle);
			if (ct != null && !ct.isBlank()) return ct;
		}
		if (qual.get_ColumnIndex(X_ZZQualification.COLUMNNAME_ZZSaqaQualificationCode) >= 0) {
			String code = qual.get_ValueAsString(X_ZZQualification.COLUMNNAME_ZZSaqaQualificationCode);
			String title = qual.get_ColumnIndex(X_ZZQualification.COLUMNNAME_ZZSaqaQualificationTitle) >= 0
					? qual.get_ValueAsString(X_ZZQualification.COLUMNNAME_ZZSaqaQualificationTitle)
					: qual.get_ValueAsString("Name");
			if (code != null && !code.isBlank() && title != null && !title.isBlank()) {
				return code + " - " + title;
			}
			if (code != null && !code.isBlank()) return code;
		}
		if (qual.get_ColumnIndex("Name") >= 0) {
			String name = qual.get_ValueAsString("Name");
			if (qual.get_ColumnIndex("Value") >= 0) {
				String val = qual.get_ValueAsString("Value");
				if (val != null && !val.isBlank()) return val + " - " + name;
			}
			return name;
		}
		return qual.toString();
	}

	private String buildQualificationWhereClause(InterventionConfig config) {
		StringBuilder sql = new StringBuilder(config.programmeTable + ".IsActive = 'Y'");

		if (config.displayName.equals("QCTO Artisans") || INTERVENTION_ARTISANS.equalsIgnoreCase(selectedInterventionType)) {
			sql.append(" AND (" + config.programmeTable + ".ZZArtisanLearnership = 'Y' OR "
					+ config.programmeTable + ".ZZQctoQualification_ID IN (SELECT q.ZZQctoQualification_ID FROM ZZQctoQualification q WHERE q.ZZArtisanQualification = 'Y'))");
		}

		// Filter 1: SDP Accreditation only (ZZ_Status = 'AC' AND EndDate >= CURRENT_DATE)
		if (adminBpId > 0) {
			if (X_ZZLearnerQCTOArtisans.Table_Name.equals(config.learnerTable)) {
				sql.append(" AND ")
						.append(config.programmeTable)
						.append(".ZZQctoQualification_ID IN (SELECT t.ZZQctoQualification_ID FROM C_BP_Trades t WHERE t.C_BPartner_ID = ")
						.append(adminBpId)
						.append(" AND t.IsActive = 'Y' AND t.ZZ_Status = 'AC' AND (t.EndDate IS NULL OR t.EndDate >= CURRENT_DATE))");
			} else if (X_ZZLearnerQCTOLearnership.Table_Name.equals(config.learnerTable)) {
				sql.append(" AND ")
						.append(config.programmeTable)
						.append(".ZZQctoQualification_ID IN (SELECT bp.ZZQctoQualification_ID FROM C_BP_OC bp WHERE bp.C_BPartner_ID = ")
						.append(adminBpId)
						.append(" AND bp.IsActive = 'Y' AND bp.ZZ_Status = 'AC' AND (bp.EndDate IS NULL OR bp.EndDate >= CURRENT_DATE))");
			} else if (X_ZZLearnerLearnership.Table_Name.equals(config.learnerTable)) {
				sql.append(" AND ")
						.append(config.programmeTable)
						.append(".ZZQualification_ID IN (SELECT bp.ZZQualification_ID FROM C_BP_OC bp WHERE bp.C_BPartner_ID = ")
						.append(adminBpId)
						.append(" AND bp.IsActive = 'Y' AND bp.ZZ_Status = 'AC' AND (bp.EndDate IS NULL OR bp.EndDate >= CURRENT_DATE))");
			} else if (X_ZZLearnerQCTOSkillsProgramme.Table_Name.equals(config.learnerTable)) {
				sql.append(" AND ")
						.append(config.programmeTable)
						.append(".ZZQctoSkillsProgramme_ID IN (SELECT sp.ZZQctoSkillsProgramme_ID FROM C_BP_SkillsProgramme sp WHERE sp.C_BPartner_ID = ")
						.append(adminBpId)
						.append(" AND sp.IsActive = 'Y' AND sp.ZZ_Status = 'AC' AND (sp.EndDate IS NULL OR sp.EndDate >= CURRENT_DATE))");
			} else if (X_ZZLearnerSkillsProgramme.Table_Name.equals(config.learnerTable)) {
				sql.append(" AND ")
						.append(config.programmeTable)
						.append(".ZZSkillsProgramme_ID IN (SELECT sp.ZZSkillsProgramme_ID FROM C_BP_SkillsProgramme sp WHERE sp.C_BPartner_ID = ")
						.append(adminBpId)
						.append(" AND sp.IsActive = 'Y' AND sp.ZZ_Status = 'AC' AND (sp.EndDate IS NULL OR sp.EndDate >= CURRENT_DATE))");
			}
		}

		// Filter 2: Non-expired enrolment date (zzlastenrolmentdate >= CURRENT_DATE or isexpired != 'Y')
		MTable mTable = MTable.get(Env.getCtx(), config.programmeTable);
		boolean hasLastEnrolment = mTable != null ? mTable.getColumn("ZZLastEnrolmentDate") != null : true;
		boolean hasQctoQual = mTable != null ? mTable.getColumn("ZZQctoQualification_ID") != null : "ZZQctoLearnership".equals(config.programmeTable);
		boolean hasLegacyQual = mTable != null ? mTable.getColumn("ZZQualification_ID") != null : ("ZZLearnership".equals(config.programmeTable) || "ZZSkillsProgramme".equals(config.programmeTable));

		if (hasLastEnrolment) {
			sql.append(" AND (" + config.programmeTable + ".ZZLastEnrolmentDate IS NULL OR "
					+ config.programmeTable + ".ZZLastEnrolmentDate >= CURRENT_DATE)");
		}
		if (hasQctoQual) {
			sql.append(" AND (" + config.programmeTable + ".ZZQctoQualification_ID IS NULL OR "
					+ config.programmeTable + ".ZZQctoQualification_ID IN (SELECT q.ZZQctoQualification_ID FROM ZZQctoQualification q WHERE (q.ZZLastEnrolmentDate IS NULL OR q.ZZLastEnrolmentDate >= CURRENT_DATE) AND (q.RegistrationEndDate IS NULL OR q.RegistrationEndDate >= CURRENT_DATE)))");
		} else if (hasLegacyQual) {
			sql.append(" AND (" + config.programmeTable + ".ZZQualification_ID IS NULL OR "
					+ config.programmeTable + ".ZZQualification_ID IN (SELECT q.ZZQualification_ID FROM ZZQualification q WHERE (q.ZZLastEnrolmentDate IS NULL OR q.ZZLastEnrolmentDate >= CURRENT_DATE) AND (q.RegistrationEndDate IS NULL OR q.RegistrationEndDate >= CURRENT_DATE)))");
		}

		return sql.toString();
	}

	private void initRegistrationTab() {
		String tableName = X_ZZLearnerDGProgramme.Table_Name;
		boolean isAgentProg = isHasAgentProgram(selectedDGProgramme);
		boolean isLPOps = isLPOpsProgram(selectedDGProgramme);
		List<ColumnModel> cols;
		if (isAgentProg) {
			cols = buildAgentProgrammeColumns();
		} else if (isLPOps) {
			cols = buildDGProgrammeColumns();
		} else {
			cols = buildSimpleRegistrationColumns();
		}

		tmRegistration = TableModel.getTableBean(TableModel.class, cols, false, tableName);
		if (!isLPOps) {
			tmRegistration.setSclass("two-col");
		}
		tmRegistration.setDaoManage(registrationDao);
		tmRegistration.setRowSaveFilter(row -> false);
		tmRegistration.init();

		populateRegistrationDefaults();

		String tabTitle = "Intervention";

		if (registrationTabPanel == null) {
			registrationTabPanel = new NavTabPanel(mainTab);
			registrationTabPanel.setTabTitle(tabTitle);
			registrationTabPanel.getCompModel().add(tmRegistration);
		} else {
			registrationTabPanel.setTabTitle(tabTitle);
			registrationTabPanel.getCompModel().clear();
			registrationTabPanel.getCompModel().add(tmRegistration);
		}
	}

	private List<ColumnModel> buildAgentProgrammeColumns() {
		List<ColumnModel> cols = new ArrayList<>();
		String learnerTable = X_ZZLearnerDGProgramme.Table_Name;

		if (enterQualificationRequired) {
			appendEnterQualificationColumns(cols, false);
		}

		// Row 1 - Left: Financial Year (Required) - Dropdown loaded directly from
		// C_Year
		List<KeyNamePair> yearPairs = new ArrayList<>();
		String yearSql = "SELECT " + MYear.COLUMNNAME_C_Year_ID + ", "
				+ MYear.COLUMNNAME_FiscalYear + ", "
				+ MYear.COLUMNNAME_Description
				+ " FROM " + MYear.Table_Name
				+ " WHERE " + MYear.COLUMNNAME_IsActive + " = 'Y'"
				+ " AND (AD_Client_ID = 0 OR AD_Client_ID = ?)"
				+ " ORDER BY " + MYear.COLUMNNAME_FiscalYear + " DESC";
		try (PreparedStatement pstmt = DB.prepareStatement(yearSql, null)) {
			pstmt.setInt(1, Env.getAD_Client_ID(Env.getCtx()));
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					int yearId = rs.getInt(1);
					String fiscalYear = rs.getString(2);
					String desc = rs.getString(3);
					String label = (desc != null && !desc.isBlank()) ? desc : fiscalYear;
					if (yearId > 0 && label != null && !label.isBlank()) {
						yearPairs.add(new KeyNamePair(yearId, label));
					}
				}
			}
		} catch (Exception e) {
			log.log(Level.WARNING, "Failed to load Financial Years from C_Year", e);
		}
		if (yearPairs.isEmpty()) {
			String fallbackSql = "SELECT " + MYear.COLUMNNAME_C_Year_ID + ", "
					+ MYear.COLUMNNAME_FiscalYear + ", "
					+ MYear.COLUMNNAME_Description
					+ " FROM " + MYear.Table_Name
					+ " WHERE " + MYear.COLUMNNAME_IsActive + " = 'Y'"
					+ " ORDER BY " + MYear.COLUMNNAME_FiscalYear + " DESC";
			try (PreparedStatement pstmt = DB.prepareStatement(fallbackSql, null);
					ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					int yearId = rs.getInt(1);
					String fiscalYear = rs.getString(2);
					String desc = rs.getString(3);
					String label = (desc != null && !desc.isBlank()) ? desc : fiscalYear;
					if (yearId > 0 && label != null && !label.isBlank()) {
						yearPairs.add(new KeyNamePair(yearId, label));
					}
				}
			} catch (Exception e) {
				log.log(Level.WARNING, "Fallback load of Financial Years from C_Year failed", e);
			}
		}
		ListColumnModel<KeyNamePair> colFinancialYear = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZFinancialYear_ID),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZFinancialYear_ID,
				yearPairs,
				KeyNamePair::getName,
				KeyNamePair::getKey);
		colFinancialYear.setzClass(KeyNamePair.class).setUseForID(true).required();
		colFinancialYear.setTableName(learnerTable);

		// Row 1 - Right: Programme Type (Required) - Dropdown: 'Non MQA Skills Programme', 'MQA Skills Programme'
		List<ValueNamePair> progTypeList = getAgentProgrammeTypeList();
		ListColumnModel<ValueNamePair> colProgrammeType = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramType),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramType,
				progTypeList, ValueNamePair::getName, ValueNamePair::getValue);
		colProgrammeType.setzClass(ValueNamePair.class).required();
		colProgrammeType.setTableName("");

		// Row 2 - Left: Quality Assuring SETA (Required) - Dropdown from ZZ_SETA_Master
		// saved in ZZ_SETA_Master_ID
		List<KeyNamePair> setaList = getSetaMasterList();
		String setaTitle = "SETA";
		ListColumnModel<KeyNamePair> colSeta = ListCellModel.getListColumnModel(
				setaTitle,
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SETA_Master_ID,
				setaList, KeyNamePair::getName, KeyNamePair::getKey);
		colSeta.setzClass(KeyNamePair.class).setUseForID(true).required();
		colSeta.setTableName(learnerTable);

		// Row 2 - Right: Agent (Search cell: C_BPartner where ZZ_Agent = 'Y') - Mandatory if Non MQA, Optional if MQA
		String agentTitle = getColLabel(MBPartner.Table_Name, "ZZ_Agent", "Agent");
		ValueAdaptColumnModel colAgent = ValueAdaptCellModel.getValueAdaptColumnModel(
				agentTitle,
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Agent_ID, CellModel.SEARCH_CELL);
		colAgent.setTableName(learnerTable);
		colAgent.setBtText("");

		// Row 3 - Left: SDP (only visible & mandatory when Program Type is MQA Skills
		// Programme)
		ValueAdaptColumnModel colLeadSdp = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID, CellModel.SEARCH_CELL);
		colLeadSdp.setTableName(learnerTable);
		colLeadSdp.setBtText("");

		// Row 3 - Left (alt): Service Provider (visible when Program Type is Non MQA Skills Programme)
		// Includes inline 'Agent is the Service Provider' button
		ColumnModel colServiceProvider = CellModel.getColModelForText(
				getColLabel(learnerTable, I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_ServiceProvider, "Service Provider"),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_ServiceProvider);
		colServiceProvider.setTableName(learnerTable);
		colServiceProvider.setBtText("Agent is SP");

		colServiceProvider.setEventHandle((event, cellModel) -> {
			if (cellModel == null || cellModel.getRowModel() == null) {
				return;
			}
			RowModel row = cellModel.getRowModel();
			CellModel agentCell = row.get(colAgent);
			int agentId = agentCell != null ? extractId(agentCell.getValue()) : 0;
			if (agentId <= 0) {
				MasterUtil.showInfoDialog("Please select an Agent first.", null);
				return;
			}
			MBPartner agentBp = new MBPartner(Env.getCtx(), agentId, null);
			if (agentBp.get_ID() <= 0 || agentBp.getName() == null) {
				return;
			}
			String bpVal = agentBp.getValue();
			String display = (bpVal != null && !bpVal.isBlank())
					? agentBp.getName() + " - " + bpVal
					: agentBp.getName();
			cellModel.setValue(display);
			colServiceProvider.setReadonly(false);
			cellModel.resetValidate();
			BindUtils.postNotifyChange(null, null, colServiceProvider, "readonly");
			BindUtils.postNotifyChange(null, null, cellModel, "value");
			BindUtils.postNotifyChange(null, null, cellModel, "validState");
			BindUtils.postNotifyChange(null, null, cellModel, "message");
		});

		// Row 3 - Right: Employer (Optional)
		ValueAdaptColumnModel colLeadEmployer = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID, CellModel.SEARCH_CELL);
		colLeadEmployer.setTableName(learnerTable);
		colLeadEmployer.setBtText("");

		// Service Provider detail fields (visible only when Service Provider shows, all
		// optional)
		ColumnModel colSpRegNo = CellModel.getColModelForText(
				getColLabel(learnerTable, I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_RegNo, "Company Registration No."),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_RegNo);
		colSpRegNo.setTableName(learnerTable);

		ColumnModel colSpContactPerson = CellModel.getColModelForText(
				getColLabel(learnerTable, I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_ContactPerson, "Contact Person"),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_ContactPerson);
		colSpContactPerson.setTableName(learnerTable);

		ColumnModel colSpContactNo = CellModel.getColModelForPhone(
				getColLabel(learnerTable, I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_ContactNo, "Contact No."),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_ContactNo);
		colSpContactNo.setTableName(learnerTable);

		ColumnModel colSpEmail = CellModel.getColModelForEmail(
				getColLabel(learnerTable, I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_Email, "Email"),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_Email);
		colSpEmail.setTableName(learnerTable);

		// Skills Programme (Required)
		String skillsTitle = getColLabel(X_ZZSkillsProgramme.Table_Name,
				I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgramme_ID, "Skills Programme");
		ValueAdaptColumnModel colSkillsProgramme = ValueAdaptCellModel.getValueAdaptColumnModel(
				skillsTitle,
				I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgramme_ID, CellModel.SEARCH_CELL);
		colSkillsProgramme.setTableName("").required();
		colSkillsProgramme.setBtText("");

		// Next to Skills Programme: Programme Description
		ColumnModel colProgrammeDescription = CellModel.getColModelForText(
				getColLabel(learnerTable, I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_ProgrammeDescription, "Programme Description"),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_ProgrammeDescription);
		colProgrammeDescription.setTableName(learnerTable);

		// Row 8 - Left: Commencement Date (Required)
		ColumnModel startDateCol = editableDate(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate).required();
		startDateCol.setTitle(getColLabel(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate, "Commencement Date"));

		// Row 8 - Right: Envisaged Completion Date
		ColumnModel endDateCol = editableDate(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate);
		String endDateTitle = getColLabel(learnerTable, "ZZ_Envisaged_Completion_Date", null);
		if (endDateTitle == null || endDateTitle.isBlank()) {
			endDateTitle = getColLabel(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate, "Envisaged Completion Date");
		}
		endDateCol.setTitle(endDateTitle);
		configureFixedDurationDates(startDateCol, endDateCol);

		// Dynamic validation handler:
		// Non MQA Skills Programme -> Agent mandatory, Lead Provider optional
		// MQA Skills Programme -> Lead Provider mandatory, Agent optional
		colProgrammeType.setEventHandle((event, cellModel) -> {
			applyProgrammeTypeValidation(cellModel, colAgent, colLeadSdp);
		});

		// Wire search handlers
		configureAgentSearch(colAgent);
		configureSkillsProgrammeSearch(colSkillsProgramme);

		String sdpWhere = MBPartner.Table_Name + "." + MBPartner.COLUMNNAME_IsActive + " = 'Y' AND "
				+ MBPartner.Table_Name + ".ZZ_Is_SDP = 'Y'";
		String empWhere = MBPartner.Table_Name + "." + MBPartner.COLUMNNAME_IsActive + " = 'Y'";
		configureBPartnerSearch(colLeadSdp, sdpWhere, null);
		configureBPartnerSearch(colLeadEmployer, empWhere, null);

		// Add columns in alternating 2-column order:
		// Row 1: Financial Year | Programme Type
		cols.add(colFinancialYear);
		cols.add(colProgrammeType);
		// Row 2: SETA | Agent
		cols.add(colSeta);
		cols.add(colAgent);
		// Row 3: SDP (MQA) / Service Provider with inline 'Agent is the Service Provider' button (Non MQA)
		cols.add(colLeadSdp);
		cols.add(colServiceProvider);
		// Service Provider detail fields (visible only when Service Provider shows):
		// Company Reg No | Contact Person | Contact No | Email
		cols.add(colSpRegNo);
		cols.add(colSpContactPerson);
		cols.add(colSpContactNo);
		cols.add(colSpEmail);
		// Employer placed after Email so SP detail fields are clearly grouped under Service Provider
		cols.add(colLeadEmployer);
		// Row 6: Skills Programme | Programme Description
		cols.add(colSkillsProgramme);
		cols.add(colProgrammeDescription);
		// Row 8: Commencement Date | Envisaged Completion Date
		cols.add(startDateCol);
		cols.add(endDateCol);

		return cols;
	}

	private void applyProgrammeTypeValidation(CellModel cellModel, ValueAdaptColumnModel colAgent, ValueAdaptColumnModel colLeadSdp) {
		if (cellModel == null) return;
		Object val = cellModel.getValue();
		String typeVal = "";
		String typeName = "";
		if (cellModel instanceof ListCellModel) {
			Object sel = ((ListCellModel<?>) cellModel).getSelectedItem();
			if (sel instanceof ValueNamePair) {
				typeVal = ((ValueNamePair) sel).getValue() != null ? ((ValueNamePair) sel).getValue() : "";
				typeName = ((ValueNamePair) sel).getName() != null ? ((ValueNamePair) sel).getName() : "";
			}
		}
		if (typeVal.isBlank() && val instanceof ValueNamePair) {
			typeVal = ((ValueNamePair) val).getValue() != null ? ((ValueNamePair) val).getValue() : "";
			typeName = ((ValueNamePair) val).getName() != null ? ((ValueNamePair) val).getName() : "";
		} else if (typeVal.isBlank() && val != null) {
			typeVal = val.toString();
		}
		String combined = (typeVal + " " + typeName).trim().toLowerCase();
		boolean isNonMqa = "NMS".equalsIgnoreCase(typeVal) || "NON_MQA".equalsIgnoreCase(typeVal)
				|| combined.contains("non mqa") || combined.contains("non-mqa");
		boolean isMqa = !isNonMqa && ("MS".equalsIgnoreCase(typeVal) || "MQA".equalsIgnoreCase(typeVal)
				|| combined.contains("mqa"));

		if (isNonMqa) {
			colAgent.setMandatory(true);
			colLeadSdp.setMandatory(false);
		} else if (isMqa) {
			colLeadSdp.setMandatory(true);
			colAgent.setMandatory(false);
		} else {
			colLeadSdp.setMandatory(false);
		}
		BindUtils.postNotifyChange(null, null, colAgent, "mandatory");
		BindUtils.postNotifyChange(null, null, colLeadSdp, "mandatory");
		if (cellModel.getRowModel() != null) {
			RowModel row = cellModel.getRowModel();
			CellModel agentCell = row.get(colAgent);
			if (agentCell != null) {
				agentCell.resetValidate();
				BindUtils.postNotifyChange(null, null, agentCell, "validState");
				BindUtils.postNotifyChange(null, null, agentCell, "message");
			}
			CellModel leadSdpCell = row.get(colLeadSdp);
			if (leadSdpCell != null) {
				leadSdpCell.setVisible(isMqa);
				if (!isMqa) {
					leadSdpCell.setValue(null);
					BindUtils.postNotifyChange(null, null, leadSdpCell, "value");
					BindUtils.postNotifyChange(null, null, leadSdpCell, "displayValue");
				}
				leadSdpCell.resetValidate();
				BindUtils.postNotifyChange(null, null, leadSdpCell, "visible");
				BindUtils.postNotifyChange(null, null, leadSdpCell, "validState");
				BindUtils.postNotifyChange(null, null, leadSdpCell, "message");
			}
			for (Map.Entry<ColumnModel, CellModel> entry : row.entrySet()) {
				ColumnModel col = entry.getKey();
				String prop = col.getDaoPropertyName();
				if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_ServiceProvider.equals(prop)
						|| I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_RegNo.equals(prop)
						|| I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_ContactPerson.equals(prop)
						|| I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_ContactNo.equals(prop)
						|| I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_Email.equals(prop)) {
					if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_ServiceProvider.equals(prop)) {
						col.setMandatory(isNonMqa);
						BindUtils.postNotifyChange(null, null, col, "mandatory");
					}
					CellModel spCell = entry.getValue();
					if (spCell != null) {
						spCell.setVisible(isNonMqa);
						if (!isNonMqa) {
							spCell.setValue(null);
							BindUtils.postNotifyChange(null, null, spCell, "value");
						}
						spCell.resetValidate();
						BindUtils.postNotifyChange(null, null, spCell, "visible");
						BindUtils.postNotifyChange(null, null, spCell, "validState");
						BindUtils.postNotifyChange(null, null, spCell, "message");
					}
				}
			}
		}
		BindUtils.postNotifyChange(null, null, colAgent, "mandatory");
		BindUtils.postNotifyChange(null, null, colLeadSdp, "mandatory");
	}

	private void configureAgentSearch(ValueAdaptColumnModel colAgent) {
		String agentWhere = MBPartner.Table_Name + "." + MBPartner.COLUMNNAME_IsActive + " = 'Y' AND "
				+ MBPartner.Table_Name + ".ZZ_Agent = 'Y'";
		colAgent.setDisplayAdaptHandle(value -> {
			if (value == null) return null;
			if (value instanceof MBPartner) {
				MBPartner bp = (MBPartner) value;
				String val = bp.getValue();
				return (val != null && !val.isBlank()) ? bp.getName() + " - " + val : bp.getName();
			}
			if (value instanceof PO) {
				PO po = (PO) value;
				String name = po.get_ValueAsString(MBPartner.COLUMNNAME_Name);
				String val = po.get_ValueAsString(MBPartner.COLUMNNAME_Value);
				return (val != null && !val.isBlank()) ? name + " - " + val : name;
			}
			if (value instanceof Number || (value instanceof String && ((String) value).trim().matches("\\d+"))) {
				int id = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(((String) value).trim());
				if (id > 0) {
					MBPartner bp = new MBPartner(Env.getCtx(), id, null);
					if (bp.get_ID() > 0) {
						String val = bp.getValue();
						return (val != null && !val.isBlank()) ? bp.getName() + " - " + val : bp.getName();
					}
				}
			}
			return value.toString();
		});
		colAgent.setValueAdaptHandle(value -> {
			if (value == null) return null;
			if (value instanceof PO) return ((PO) value).get_ID();
			if (value instanceof Number) return ((Number) value).intValue();
			if (value instanceof String) {
				try {
					return Integer.parseInt(((String) value).trim());
				} catch (Exception ignored) {
					return null;
				}
			}
			return value;
		});
		colAgent.setValueFromDaoAdaptHandle(value -> {
			if (value == null) return null;
			int id = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(value.toString());
			return id > 0 ? new MBPartner(Env.getCtx(), id, null) : null;
		});
		colAgent.setEventHandle((event, cellModel) -> {
			if (cellModel.getRowModel() != null && !cellModel.getRowModel().isEditable()) return;
			InfoPanelPara para = InfoPanelPara.getInstance(MBPartner.Table_Name, MBPartner.COLUMNNAME_C_BPartner_ID)
					.setAdInfoWindowByName(LEARNER_ORGANISATION_INFO_WINDOW)
					.setTitle("Agent Info")
					.setHideAllAny(true);
			para.setWhereClause(agentWhere);
			showInfoPanel(para, (obj, infoPanel) -> {
				Object[] values = (Object[]) obj;
				if (values == null || values.length == 0 || values[0] == null) return;
				int bpId = values[0] instanceof Number ? ((Number) values[0]).intValue() : Integer.parseInt(values[0].toString());
				if (bpId <= 0) return;
				MBPartner bp = new MBPartner(Env.getCtx(), bpId, null);
				cellModel.setValue(bp);
				cellModel.resetValidate();
				BindUtils.postNotifyChange(null, null, cellModel, "value");
				BindUtils.postNotifyChange(null, null, cellModel, "displayValue");
			});
		});
	}

	private void configureSkillsProgrammeSearch(ValueAdaptColumnModel colSp) {
		String spTable = I_ZZSkillsProgramme.Table_Name;
		String spWhere = spTable + "." + I_ZZSkillsProgramme.COLUMNNAME_IsActive + " = 'Y'"
				+ " AND (" + spTable + "." + I_ZZSkillsProgramme.COLUMNNAME_ZZLastEnrolmentDate + " IS NULL OR "
				+ spTable + "." + I_ZZSkillsProgramme.COLUMNNAME_ZZLastEnrolmentDate + " >= CURRENT_DATE)"
				+ " AND (" + spTable + "." + I_ZZSkillsProgramme.COLUMNNAME_Registrationenddate + " IS NULL OR "
				+ spTable + "." + I_ZZSkillsProgramme.COLUMNNAME_Registrationenddate + " >= CURRENT_DATE)"
				+ " AND (" + spTable + "." + I_ZZSkillsProgramme.COLUMNNAME_ZZQualification_ID + " IS NULL OR "
				+ spTable + "." + I_ZZSkillsProgramme.COLUMNNAME_ZZQualification_ID
				+ " IN (SELECT q.ZZQualification_ID FROM ZZQualification q WHERE "
				+ "(q.ZZLastEnrolmentDate IS NULL OR q.ZZLastEnrolmentDate >= CURRENT_DATE) "
				+ "AND (q.RegistrationEndDate IS NULL OR q.RegistrationEndDate >= CURRENT_DATE)))";
		colSp.setDisplayAdaptHandle(value -> {
			if (value == null) return null;
			if (value instanceof X_ZZSkillsProgramme) {
				X_ZZSkillsProgramme sp = (X_ZZSkillsProgramme) value;
				String title = sp.getZZ_SkillsProgCodeAndTitle();
				if (title != null && !title.isBlank()) return title;
				return sp.getZZSkillsProgrammeCode() + " - " + sp.getZZSkillsProgrammeTitle();
			}
			if (value instanceof PO) {
				PO po = (PO) value;
				String title = po.get_ValueAsString("ZZ_SkillsProgCodeAndTitle");
				if (title != null && !title.isBlank()) return title;
				return po.get_ValueAsString("ZZSkillsProgrammeCode") + " - " + po.get_ValueAsString("ZZSkillsProgrammeTitle");
			}
			if (value instanceof Number || (value instanceof String && ((String) value).trim().matches("\\d+"))) {
				int id = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(((String) value).trim());
				if (id > 0) {
					X_ZZSkillsProgramme sp = new X_ZZSkillsProgramme(Env.getCtx(), id, null);
					if (sp.get_ID() > 0) {
						String title = sp.getZZ_SkillsProgCodeAndTitle();
						if (title != null && !title.isBlank()) return title;
						return sp.getZZSkillsProgrammeCode() + " - " + sp.getZZSkillsProgrammeTitle();
					}
				}
			}
			return value.toString();
		});
		colSp.setValueAdaptHandle(value -> {
			if (value == null) return null;
			if (value instanceof PO) return ((PO) value).get_ID();
			if (value instanceof Number) return ((Number) value).intValue();
			if (value instanceof String) {
				try {
					return Integer.parseInt(((String) value).trim());
				} catch (Exception ignored) {
					return null;
				}
			}
			return value;
		});
		colSp.setValueFromDaoAdaptHandle(value -> {
			if (value == null) return null;
			int id = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(value.toString());
			return id > 0 ? new X_ZZSkillsProgramme(Env.getCtx(), id, null) : null;
		});
		colSp.setEventHandle((event, cellModel) -> {
			if (cellModel.getRowModel() != null && !cellModel.getRowModel().isEditable()) return;
			InfoPanelPara para = InfoPanelPara.getInstance(I_ZZSkillsProgramme.Table_Name, I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgramme_ID)
					.setAdInfoWindowByUU("e4226a67-36b7-4f23-90f4-9e4ca2bcae26");
			if (para.getAdInfoWindowId() <= 0) {
				para.setAdInfoWindowByName("Skill Program Info");
			}
			para.setHideAllAny(true);
			para.setWhereClause(spWhere);
			showInfoPanel(para, (obj, infoPanel) -> {
				Object[] values = (Object[]) obj;
				if (values == null || values.length == 0 || values[0] == null) return;
				int spId = values[0] instanceof Number ? ((Number) values[0]).intValue() : Integer.parseInt(values[0].toString());
				if (spId <= 0) return;
				X_ZZSkillsProgramme sp = new X_ZZSkillsProgramme(Env.getCtx(), spId, null);
				cellModel.setValue(sp);
				cellModel.resetValidate();
				BindUtils.postNotifyChange(null, null, cellModel, "value");
				BindUtils.postNotifyChange(null, null, cellModel, "displayValue");
			});
		});
	}

	private List<ColumnModel> buildDGProgrammeColumns() {
		List<ColumnModel> cols = new ArrayList<>();
		String learnerTable = X_ZZLearnerDGProgramme.Table_Name;

		if (enterQualificationRequired) {
			appendEnterQualificationColumns(cols, true);
		}

		List<ValueNamePair> yesNoOptions = List.of(
				new ValueNamePair("N", "No"),
				new ValueNamePair("Y", "Yes"));

		// 1. Program Master Data (Read-only)
		progCol = CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Program_Master_Data_ID))
				.setTableName(learnerTable).setReadonly(true);

		// 2. Financial Year (Required)
		ValueAdaptColumnModel colFinancialYear = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZFinancialYear_ID),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZFinancialYear_ID, CellModel.SEARCH_CELL);
		colFinancialYear.setTableName(learnerTable).required();
		colFinancialYear.setBtText("");

		// 3. Funding Type (Required)
		MColumn fundingCol = MTable.get(Env.getCtx(), X_ZZLearnerDGProgramme.Table_Name)
				.getColumn(X_ZZLearnerDGProgramme.COLUMNNAME_ZZFundingType);
		int fundingRefId = fundingCol != null ? fundingCol.getAD_Reference_Value_ID() : 1000367;
		ValueNamePair[] fundingPairs = MRefList.getList(Env.getCtx(), fundingRefId, false);
		List<ValueNamePair> fundingTypeList = fundingPairs != null && fundingPairs.length > 0
				? Arrays.asList(fundingPairs)
				: List.of(
						new ValueNamePair(X_ZZLearnerDGProgramme.ZZFUNDINGTYPE_IndustryFunded, "Industry Funded"),
						new ValueNamePair(X_ZZLearnerDGProgramme.ZZFUNDINGTYPE_SETAFunded, "SETA Funded"));
		ListColumnModel<ValueNamePair> colFundingType = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZFundingType),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZFundingType, fundingTypeList, ValueNamePair::getName, ValueNamePair::getValue);
		colFundingType.setzClass(ValueNamePair.class).required();
		colFundingType.setTableName(learnerTable);

		// 4. Agreement Reference Number
		ColumnModel colRefNo = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZAgreementReferenceNumber),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZAgreementReferenceNumber);

		// 5. Contract Number
		ColumnModel colContractNo = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZContractNumber),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZContractNumber);

		// 6. Student Number
		ColumnModel colStudentNumber = text(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZStudentNumber);

		// 7. Start Date (Required)
		ColumnModel startDateCol = editableDate(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate).required();
		startDateCol.setTitle("Start Date");

		// 8. End Date (Required)
		ColumnModel endDateCol = editableDate(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate).required();
		endDateCol.setTitle("End Date");
		configureFixedDurationDates(startDateCol, endDateCol);

		// --- Lead Skills Development Provider (SDP) ---
		ValueAdaptColumnModel colLeadSdp = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID, CellModel.SEARCH_CELL);
		colLeadSdp.setTableName(learnerTable).required();
		colLeadSdp.setBtText("");

		ValueAdaptColumnModel colLeadSdpContact = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZLeadSDProviderContact_ID),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZLeadSDProviderContact_ID, CellModel.SEARCH_CELL);
		colLeadSdpContact.setTableName(learnerTable).required();
		colLeadSdpContact.setBtText("");

		ListColumnModel<ValueNamePair> colLeadSdpLevy = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZLeadSDProviderLevy),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZLeadSDProviderLevy, yesNoOptions, ValueNamePair::getName, ValueNamePair::getValue);
		colLeadSdpLevy.setzClass(ValueNamePair.class).required();
		colLeadSdpLevy.setTableName(learnerTable);

		// --- Lead Workplace Approval (Employer) ---
		ValueAdaptColumnModel colLeadEmployer = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID, CellModel.SEARCH_CELL);
		colLeadEmployer.setTableName(learnerTable).required();
		colLeadEmployer.setBtText("");

		ValueAdaptColumnModel colLeadEmployerContact = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZWAContact_ID),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZWAContact_ID, CellModel.SEARCH_CELL);
		colLeadEmployerContact.setTableName(learnerTable).required();
		colLeadEmployerContact.setBtText("");

		ListColumnModel<ValueNamePair> colLeadEmployerLevy = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZWALevy),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZWALevy, yesNoOptions, ValueNamePair::getName, ValueNamePair::getValue);
		colLeadEmployerLevy.setzClass(ValueNamePair.class).required();
		colLeadEmployerLevy.setTableName(learnerTable);

		// --- Secondary Skills Development Provider (Optional) ---
		ValueAdaptColumnModel colSecondarySdp = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondarySDProvider_ID),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondarySDProvider_ID, CellModel.SEARCH_CELL);
		colSecondarySdp.setTableName(learnerTable);
		colSecondarySdp.setBtText("");

		ValueAdaptColumnModel colSecondarySdpContact = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondarySDProviderContact_ID),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondarySDProviderContact_ID, CellModel.SEARCH_CELL);
		colSecondarySdpContact.setTableName(learnerTable);
		colSecondarySdpContact.setBtText("");

		ListColumnModel<ValueNamePair> colSecondarySdpLevy = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondarySDProviderLevy),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondarySDProviderLevy, yesNoOptions, ValueNamePair::getName, ValueNamePair::getValue);
		colSecondarySdpLevy.setzClass(ValueNamePair.class);
		colSecondarySdpLevy.setTableName(learnerTable);

		// --- Secondary Workplace Approval (Optional) ---
		ValueAdaptColumnModel colSecondaryEmployer = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondaryWA_ID),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondaryWA_ID, CellModel.SEARCH_CELL);
		colSecondaryEmployer.setTableName(learnerTable);
		colSecondaryEmployer.setBtText("");

		ValueAdaptColumnModel colSecondaryEmployerContact = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondaryWAContact_ID),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondaryWAContact_ID, CellModel.SEARCH_CELL);
		colSecondaryEmployerContact.setTableName(learnerTable);
		colSecondaryEmployerContact.setBtText("");

		ListColumnModel<ValueNamePair> colSecondaryEmployerLevy = ListCellModel.getListColumnModel(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondaryWALevy),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondaryWALevy, yesNoOptions, ValueNamePair::getName, ValueNamePair::getValue);
		colSecondaryEmployerLevy.setzClass(ValueNamePair.class);
		colSecondaryEmployerLevy.setTableName(learnerTable);

		// Grouped 3-column rows
		// Row 1: Programme & Funding
		cols.add(progCol);
		cols.add(colFinancialYear);
		cols.add(colFundingType);

		// Row 2: Agreement References & Student
		cols.add(colRefNo);
		cols.add(colContractNo);
		cols.add(colStudentNumber);

		// Row 3: Lead Skills Development Provider (SDP)
		cols.add(colLeadSdp);
		cols.add(colLeadSdpContact);
		cols.add(colLeadSdpLevy);

		// Row 4: Lead Workplace Approval (Employer)
		cols.add(colLeadEmployer);
		cols.add(colLeadEmployerContact);
		cols.add(colLeadEmployerLevy);

		// Row 5: Secondary Skills Development Provider (Optional)
		cols.add(colSecondarySdp);
		cols.add(colSecondarySdpContact);
		cols.add(colSecondarySdpLevy);

		// Row 6: Secondary Workplace Approval (Optional)
		cols.add(colSecondaryEmployer);
		cols.add(colSecondaryEmployerContact);
		cols.add(colSecondaryEmployerLevy);

		// Row 7: Agreement Dates
		cols.add(startDateCol);
		cols.add(endDateCol);

		// Row 8: Agreement Questions (1.14 & 1.15)
		cols.add(createYesNoRadioColumn(learnerTable,
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZEmployedBeforeAgreement,
				" Were you employed by your employer before concluding this Agreement ?"));
		cols.add(createYesNoRadioColumn(learnerTable,
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZPastWorkplaceAgreement,
				" Were you party to a workplace-based learning programme agreement at any time in the past before concluding this agreement?"));

		// Row 9: Contract of Employment Questions (4.1 & 4.2)
		appendContractOfEmploymentColumns(cols, learnerTable);

		// Wire search handlers
		String sdpWhere = MBPartner.Table_Name + "." + MBPartner.COLUMNNAME_IsActive + " = 'Y' AND "
				+ MBPartner.Table_Name + ".ZZ_Is_SDP = 'Y'";
		String empWhere = MBPartner.Table_Name + "." + MBPartner.COLUMNNAME_IsActive + " = 'Y'";
		configureBPartnerSearch(colLeadSdp, sdpWhere, colLeadSdpContact);
		configureBPartnerSearch(colSecondarySdp, sdpWhere, colSecondarySdpContact);
		configureBPartnerSearch(colLeadEmployer, empWhere, colLeadEmployerContact);
		configureBPartnerSearch(colSecondaryEmployer, empWhere, colSecondaryEmployerContact);

		configureUserContactSearch(colLeadSdpContact, colLeadSdp);
		configureUserContactSearch(colSecondarySdpContact, colSecondarySdp);
		configureUserContactSearch(colLeadEmployerContact, colLeadEmployer);
		configureUserContactSearch(colSecondaryEmployerContact, colSecondaryEmployer);

		configureYearSearch(colFinancialYear);

		return cols;
	}

	private List<ColumnModel> buildSimpleRegistrationColumns() {
		List<ColumnModel> cols = new ArrayList<>();
		String learnerTable = X_ZZLearnerDGProgramme.Table_Name;

		if (enterQualificationRequired) {
			appendEnterQualificationColumns(cols, false);
		}

		boolean showQual = isIncludeQual(selectedDGProgramme);
		boolean showFundYear = isIncludeFundYear(selectedDGProgramme);

		// 1. Qualification search (only if ZZ_IsIncludeQual is 'Y')
		if (showQual) {
			String qualTitle = getColLabel(X_ZZQualification.Table_Name, X_ZZQualification.COLUMNNAME_ZZQualification_ID, "Qualification");
			if (qualTitle == null || qualTitle.isBlank() || qualTitle.toLowerCase().contains("institution")) {
				qualTitle = "Qualification";
			}
			ValueAdaptColumnModel colQual = ValueAdaptCellModel.getValueAdaptColumnModel(
					qualTitle,
					I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID, CellModel.SEARCH_CELL);
			colQual.setTableName("").required();
			colQual.setBtText("");
			configureSimpleQualificationSearch(colQual);
			cols.add(colQual);
		}

		// 2. Funding Year list (only if ZZ_IsIncludeFundYear is 'Y')
		if (showFundYear) {
			MColumn fundingYearCol = MTable.get(Env.getCtx(), X_ZZLearnerDGProgramme.Table_Name)
					.getColumn(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Funding_Year);
			int fundingYearRefId = fundingYearCol != null ? fundingYearCol.getAD_Reference_Value_ID() : 0;
			ValueNamePair[] fundingYearPairs = fundingYearRefId > 0
					? MRefList.getList(Env.getCtx(), fundingYearRefId, false) : null;
			List<ValueNamePair> fundingYearList = fundingYearPairs != null ? Arrays.asList(fundingYearPairs) : List.of();

			String fundingYearTitle = MasterUtil.getNameOfColTranslated(learnerTable, I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Funding_Year);
			if (fundingYearTitle == null || fundingYearTitle.isBlank()) {
				fundingYearTitle = "Funding Year";
			}
			ListColumnModel<ValueNamePair> colFundingYear = ListCellModel.getListColumnModel(
					fundingYearTitle,
					I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Funding_Year,
					fundingYearList,
					ValueNamePair::getName,
					ValueNamePair::getValue);
			colFundingYear.setzClass(ValueNamePair.class).required();
			colFundingYear.setTableName(learnerTable);
			cols.add(colFundingYear);
		}

		// If only one of Qualification or Funding Year is shown, add an empty
		// placeholder to keep the 2-col row balanced
		if (showQual ^ showFundYear) {
			ColumnModel colSpacer = CellModel.getColModelForLabel("", null);
			cols.add(colSpacer);
		}

		// 3. Commencement Date (Required)
		ColumnModel startDateCol = editableDate(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate).required();
		startDateCol.setTitle(MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate));
		cols.add(startDateCol);

		// 4. Completion Date (Required)
		ColumnModel endDateCol = editableDate(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate).required();
		endDateCol.setTitle(MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate));
		configureFixedDurationDates(startDateCol, endDateCol);
		cols.add(endDateCol);

		// 5. Institution (when Institution program) + Employer + Levy Number
		boolean isInst = isInstitutionProgram(selectedDGProgramme);
		if (isInst) {
			String instTitle = MasterUtil.getNameOfColTranslated(learnerTable,
					I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Institution_ID);
			if (instTitle == null || instTitle.isBlank()) {
				instTitle = "Institution";
			}
			ValueAdaptColumnModel colInstitution = ValueAdaptCellModel.getValueAdaptColumnModel(
					instTitle,
					I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Institution_ID, CellModel.SEARCH_CELL);
			colInstitution.setTableName(learnerTable).required();
			colInstitution.setBtText("");
			configureSimpleInstitutionSearch(colInstitution);
			cols.add(colInstitution);
		}

		String empTitle = MasterUtil.getNameOfColTranslated(learnerTable,
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID);
		if (empTitle == null || empTitle.isBlank()) {
			empTitle = "Employer";
		}
		ValueAdaptColumnModel colEmployer = ValueAdaptCellModel.getValueAdaptColumnModel(
				empTitle,
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID, CellModel.SEARCH_CELL);
		colEmployer.setTableName(learnerTable).required();
		colEmployer.setBtText("");
		cols.add(colEmployer);

		ColumnModel colEmployerLevyNo = CellModel.getColModelForText("Levy Number", "ZZ_EmployerLevyNo");
		colEmployerLevyNo.setTableName("");
		cols.add(colEmployerLevyNo);

		// 6. Employer Contact Person (Required)
		ColumnModel colEmpContactPerson = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactPerson),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactPerson);
		colEmpContactPerson.setTableName(learnerTable).required();
		cols.add(colEmpContactPerson);

		// 7. Employer Contact Number (Required)
		ColumnModel colEmpContactNumber = CellModel.getColModelForPhone(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactNo),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactNo);
		colEmpContactNumber.setTableName(learnerTable).required();
		cols.add(colEmpContactNumber);

		// 8. Employer Contact Email (Required)
		ColumnModel colEmpContactEmail = CellModel.getColModelForEmail(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactEmail),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactEmail);
		colEmpContactEmail.setTableName(learnerTable).required();
		cols.add(colEmpContactEmail);

		// 9. Alternate Contact Person (Optional)
		ColumnModel colAltContactPerson = CellModel.getColModelForText(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactPerson),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactPerson);
		colAltContactPerson.setTableName(learnerTable);
		cols.add(colAltContactPerson);

		// 10. Alternate Contact Number (Optional)
		ColumnModel colAltContactNumber = CellModel.getColModelForPhone(
				MasterUtil.getNameOfColTranslated(learnerTable, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactNumber),
				X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactNumber);
		colAltContactNumber.setTableName(learnerTable);
		cols.add(colAltContactNumber);

		// Wire search handler for Employer
		configureSimpleEmployerSearch(colEmployer, colEmployerLevyNo, colEmpContactPerson, colEmpContactNumber,
				colEmpContactEmail);

		appendContractOfEmploymentColumns(cols, learnerTable);

		return cols;
	}

	private void configureSimpleQualificationSearch(ValueAdaptColumnModel colQual) {
		colQual.setDisplayAdaptHandle(value -> {
			if (value instanceof X_ZZ_Institution_Qualifications) {
				return formatQualificationDisplay((X_ZZ_Institution_Qualifications) value);
			}
			if (value instanceof PO) {
				return formatQualificationDisplay((PO) value);
			}
			if (regQualificationTitle != null && !regQualificationTitle.isBlank()) {
				return regQualificationTitle;
			}
			if (regQualification != null) {
				return formatQualificationDisplay(regQualification);
			}
			if (value instanceof Number || (value instanceof String && ((String) value).trim().matches("\\d+"))) {
				try {
					int id = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(((String) value).trim());
					if (id > 0) {
						X_ZZ_Institution_Qualifications q = new X_ZZ_Institution_Qualifications(Env.getCtx(), id, null);
						if (q.get_ID() > 0) {
							return formatQualificationDisplay(q);
						}
					}
				} catch (Exception ignored) {
				}
			}
			return value != null ? value.toString() : null;
		});
		colQual.setValueAdaptHandle(value -> {
			if (value == null) return null;
			if (value instanceof PO) {
				int id = ((PO) value).get_ID();
				return id > 0 ? Integer.valueOf(id) : null;
			}
			if (value instanceof Number) {
				int id = ((Number) value).intValue();
				return id > 0 ? Integer.valueOf(id) : null;
			}
			String str = value.toString().trim();
			if (str.isEmpty()) return null;
			try {
				int id = Integer.parseInt(str);
				return id > 0 ? Integer.valueOf(id) : null;
			} catch (Exception ignored) {
				return null;
			}
		});
		colQual.setValueFromDaoAdaptHandle(value -> {
			if (value == null) return null;
			if (regQualification != null) return regQualification;
			int id = 0;
			if (value instanceof Number) {
				id = ((Number) value).intValue();
			} else {
				try {
					id = Integer.parseInt(value.toString().trim());
				} catch (Exception ignored) {
				}
			}
			if (id > 0) {
				try {
					X_ZZ_Institution_Qualifications q = new X_ZZ_Institution_Qualifications(Env.getCtx(), id, null);
					if (q.get_ID() > 0) {
						regQualification = q;
						regQualificationTitle = formatQualificationDisplay(q);
						return q;
					}
				} catch (Exception ignored) {
				}
			}
			return value;
		});
		colQual.setEventHandle((event, cellModel) -> {
			if (cellModel.getRowModel() != null && !cellModel.getRowModel().isEditable()) {
				return;
			}
			InfoPanelPara para = InfoPanelPara.getInstance(
					I_ZZ_Institution_Qualifications.Table_Name,
					I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID);
			para.setWhereClause(I_ZZ_Institution_Qualifications.Table_Name + "." + I_ZZ_Institution_Qualifications.COLUMNNAME_IsActive + " = 'Y'");

			showInfoPanel(para, (obj, infoPanel) -> {
				Object[] values = (Object[]) obj;
				if (values == null || values.length == 0 || values[0] == null)
					return;
				int qualId = values[0] instanceof Number ? ((Number) values[0]).intValue() : Integer.parseInt(values[0].toString());
				if (qualId <= 0)
					return;

				X_ZZ_Institution_Qualifications qual = new X_ZZ_Institution_Qualifications(Env.getCtx(), qualId, null);
				regQualification = qual;
				regQualificationTitle = formatQualificationDisplay(qual);
				cellModel.setValue(qual);
				cellModel.resetValidate();
				BindUtils.postNotifyChange(null, null, cellModel, "value");
				BindUtils.postNotifyChange(null, null, cellModel, "displayValue");
			});
		});
	}

	private void configureSimpleEmployerSearch(ValueAdaptColumnModel colEmployer,
			ColumnModel colLevyNo,
			ColumnModel colContactPerson, ColumnModel colContactNumber, ColumnModel colContactEmail) {
		String empWhere = MBPartner.Table_Name + "." + MBPartner.COLUMNNAME_IsActive + " = 'Y'";
		colEmployer.setDisplayAdaptHandle(value -> {
			if (value == null)
				return null;
			if (value instanceof MBPartner)
				return ((MBPartner) value).getName();
			if (value instanceof PO)
				return ((PO) value).get_ValueAsString(MBPartner.COLUMNNAME_Name);
			return value.toString();
		});
		colEmployer.setValueAdaptHandle(value -> {
			if (value == null)
				return null;
			if (value instanceof PO)
				return ((PO) value).get_ID();
			if (value instanceof Number)
				return ((Number) value).intValue();
			if (value instanceof String) {
				try {
					return Integer.parseInt(((String) value).trim());
				} catch (Exception ignored) {
					return null;
				}
			}
			return value;
		});
		colEmployer.setValueFromDaoAdaptHandle(value -> {
			if (value == null)
				return null;
			int id = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(value.toString());
			return id > 0 ? new MBPartner(Env.getCtx(), id, null) : null;
		});
		colEmployer.setEventHandle((event, cellModel) -> {
			if (cellModel.getRowModel() != null && !cellModel.getRowModel().isEditable()) {
				return;
			}
			InfoPanelPara para = InfoPanelPara.getInstance(MBPartner.Table_Name, MBPartner.COLUMNNAME_C_BPartner_ID)
					.setAdInfoWindowByName(LEARNER_ORGANISATION_INFO_WINDOW)
					.setTitle("Agent Info")
					.setHideAllAny(true);
			para.setWhereClause(empWhere);
			showInfoPanel(para, (obj, infoPanel) -> {
				Object[] values = (Object[]) obj;
				if (values == null || values.length == 0 || values[0] == null)
					return;
				int bpId = values[0] instanceof Number ? ((Number) values[0]).intValue() : Integer.parseInt(values[0].toString());
				MBPartner bp = new MBPartner(Env.getCtx(), bpId, null);
				cellModel.setValue(bp);
				cellModel.resetValidate();

				if (cellModel.getRowModel() != null) {
					if (colLevyNo != null) {
						CellModel levyCell = cellModel.getRowModel().get(colLevyNo);
						if (levyCell != null) {
							String sdl = bp.getValue();
							levyCell.setValue(sdl != null ? sdl : "");
							levyCell.resetValidate();
							BindUtils.postNotifyChange(null, null, levyCell, "value");
						}
					}
					String userWhere = MUser.Table_Name + "." + MUser.COLUMNNAME_C_BPartner_ID + " = ? AND "
							+ MUser.Table_Name + "." + MUser.COLUMNNAME_IsActive + " = 'Y'";
					PO adUser = MTable.get(Env.getCtx(), MUser.Table_Name)
							.createQuery(userWhere, null)
							.setParameters(bpId)
							.first();
					if (adUser != null) {
						String contactName = adUser.get_ValueAsString(MUser.COLUMNNAME_Name);
						String contactPhone = adUser.get_ValueAsString(MUser.COLUMNNAME_Phone);
						if (contactPhone == null || contactPhone.isBlank()) {
							contactPhone = adUser.get_ValueAsString("Phone2");
						}
						String contactEmail = adUser.get_ValueAsString(MUser.COLUMNNAME_EMail);

						if (colContactPerson != null) {
							CellModel c = cellModel.getRowModel().get(colContactPerson);
							if (c != null && contactName != null) {
								c.setValue(contactName);
								c.resetValidate();
								BindUtils.postNotifyChange(null, null, c, "value");
							}
						}
						if (colContactNumber != null) {
							CellModel c = cellModel.getRowModel().get(colContactNumber);
							if (c != null && contactPhone != null) {
								c.setValue(contactPhone);
								c.resetValidate();
								BindUtils.postNotifyChange(null, null, c, "value");
							}
						}
						if (colContactEmail != null) {
							CellModel c = cellModel.getRowModel().get(colContactEmail);
							if (c != null && contactEmail != null) {
								c.setValue(contactEmail);
								c.resetValidate();
								BindUtils.postNotifyChange(null, null, c, "value");
							}
						}
					}
				}
				BindUtils.postNotifyChange(null, null, cellModel, "value");
				BindUtils.postNotifyChange(null, null, cellModel, "displayValue");
			});
		});
	}

	private void configureSimpleInstitutionSearch(ValueAdaptColumnModel colInst) {
		String instWhere = I_ZZ_Institution.Table_Name + "." + I_ZZ_Institution.COLUMNNAME_IsActive + " = 'Y'";
		colInst.setDisplayAdaptHandle(value -> {
			if (value == null)
				return null;
			if (value instanceof I_ZZ_Institution)
				return ((I_ZZ_Institution) value).getName();
			if (value instanceof PO)
				return ((PO) value).get_ValueAsString(I_ZZ_Institution.COLUMNNAME_Name);
			if (value instanceof Number || (value instanceof String && ((String) value).trim().matches("\\d+"))) {
				try {
					int id = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(((String) value).trim());
					if (id > 0) {
						X_ZZ_Institution inst = new X_ZZ_Institution(Env.getCtx(), id, null);
						if (inst.get_ID() > 0) {
							return inst.getName();
						}
					}
				} catch (Exception ignored) {
				}
			}
			return value.toString();
		});
		colInst.setValueAdaptHandle(value -> {
			if (value == null)
				return null;
			if (value instanceof PO)
				return ((PO) value).get_ID();
			if (value instanceof Number)
				return ((Number) value).intValue();
			if (value instanceof String) {
				try {
					return Integer.parseInt(((String) value).trim());
				} catch (Exception ignored) {
					return null;
				}
			}
			return value;
		});
		colInst.setValueFromDaoAdaptHandle(value -> {
			if (value == null)
				return null;
			int id = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(value.toString());
			return id > 0 ? new X_ZZ_Institution(Env.getCtx(), id, null) : null;
		});
		colInst.setEventHandle((event, cellModel) -> {
			if (cellModel.getRowModel() != null && !cellModel.getRowModel().isEditable()) {
				return;
			}
			InfoPanelPara para = InfoPanelPara.getInstance(I_ZZ_Institution.Table_Name, I_ZZ_Institution.COLUMNNAME_ZZ_Institution_ID);
			para.setWhereClause(instWhere);
			showInfoPanel(para, (obj, infoPanel) -> {
				Object[] values = (Object[]) obj;
				if (values == null || values.length == 0 || values[0] == null)
					return;
				int instId = values[0] instanceof Number ? ((Number) values[0]).intValue() : Integer.parseInt(values[0].toString());
				if (instId <= 0)
					return;
				X_ZZ_Institution inst = new X_ZZ_Institution(Env.getCtx(), instId, null);
				cellModel.setValue(inst);
				cellModel.resetValidate();
				BindUtils.postNotifyChange(null, null, cellModel, "value");
				BindUtils.postNotifyChange(null, null, cellModel, "displayValue");
			});
		});
	}

	private void appendEnterQualificationColumns(List<ColumnModel> cols, boolean includeThirdSpacer) {
		List<String> intTypes = getInterventionTypeList();
		ListColumnModel<String> colIntType = ListCellModel.getListColumnModel(
				"Intervention Type",
				"ZZ_Phase1_InterventionType",
				intTypes,
				s -> s,
				s -> s);
		colIntType.setzClass(String.class).required();
		colIntType.setTableName("");

		ValueAdaptColumnModel colPhase1Qual = ValueAdaptCellModel.getValueAdaptColumnModel(
				"Qualification / Programme",
				"ZZ_Phase1_Qualification",
				CellModel.SEARCH_CELL);
		colPhase1Qual.setTableName("").required();
		colPhase1Qual.setBtText("");
		colPhase1Qual.setDisplayAdaptHandle(value -> {
			if (value == null) return null;
			if (value instanceof PO) {
				InterventionConfig cfg = getInterventionConfig(selectedInterventionType);
				if (cfg != null) {
					Object code = ((PO) value).get_Value(cfg.programmeCodeColumn);
					Object title = ((PO) value).get_Value(cfg.programmeTitleColumn);
					return (code != null ? code.toString() : "") + " - " + (title != null ? title.toString() : "");
				}
				return formatQualificationDisplay((PO) value);
			}
			return value.toString();
		});
		colPhase1Qual.setValueAdaptHandle(value -> {
			if (value instanceof PO) return ((PO) value).get_ID();
			return value;
		});
		colPhase1Qual.setValueFromDaoAdaptHandle(value -> selectedQualification);
		colPhase1Qual.setEventHandle((event, cellModel) -> {
			if (cellModel.getRowModel() != null && !cellModel.getRowModel().isEditable()) return;
			InterventionConfig config = getInterventionConfig(selectedInterventionType);
			if (config == null) {
				config = LearnerQualficationRegVM.INTERVENTION_CONFIGS.get(0);
			}
			InfoPanelPara para = InfoPanelPara.getInstance(config.programmeTable, config.programmeKeyColumn);
			String whereClause = buildQualificationWhereClause(config);
			if (whereClause != null && !whereClause.isBlank()) {
				para.setWhereClause(whereClause);
			}
			final InterventionConfig finalConfig = config;
			showInfoPanel(para, (obj, infoPanel) -> {
				Object[] values = (Object[]) obj;
				if (values == null || values.length == 0 || values[0] == null) return;
				int progId = values[0] instanceof Number ? ((Number) values[0]).intValue() : Integer.parseInt(values[0].toString());
				if (progId <= 0) return;

				selectedQualification = finalConfig.programmeLoader.apply(progId);
				if (selectedQualification != null) {
					Object code = selectedQualification.get_Value(finalConfig.programmeCodeColumn);
					Object title = selectedQualification.get_Value(finalConfig.programmeTitleColumn);
					selectedQualificationTitle = (code != null ? code.toString() : "") + " - " + (title != null ? title.toString() : "");
				}
				cellModel.setValue(selectedQualification);
				cellModel.resetValidate();
				BindUtils.postNotifyChange(null, null, cellModel, "value");
				BindUtils.postNotifyChange(null, null, cellModel, "displayValue");
				BindUtils.postNotifyChange(null, null, this, "selectedQualificationTitle");
			});
		});

		colIntType.setEventHandle((event, cellModel) -> {
			Object val = cellModel != null ? cellModel.getValue() : null;
			if (val != null && !val.toString().isBlank()) {
				selectedInterventionType = val.toString();
			}
			selectedQualification = null;
			selectedQualificationTitle = "";
			if (cellModel != null && cellModel.getRowModel() != null) {
				CellModel qualCell = cellModel.getRowModel().get(colPhase1Qual);
				if (qualCell != null) {
					qualCell.setValue(null);
					qualCell.resetValidate();
					BindUtils.postNotifyChange(null, null, qualCell, "value");
					BindUtils.postNotifyChange(null, null, qualCell, "displayValue");
				}
			}
			BindUtils.postNotifyChange(null, null, this, "selectedInterventionType");
			BindUtils.postNotifyChange(null, null, this, "selectedQualificationTitle");
		});

		cols.add(colIntType);
		cols.add(colPhase1Qual);
		if (includeThirdSpacer) {
			cols.add(CellModel.getColModelForLabel("", null));
		}
	}

	private PO resolveProgramOrg(X_ZZ_Program_Master_Data prog) {
		if (prog == null) return null;
		int orgId = prog.getAD_Org_ID();
		if (orgId <= 0) return null;
		try {
			MOrg org = MOrg.get(Env.getCtx(), orgId);
			if (org != null) {
				return org;
			}
			return MTable.get(Env.getCtx(), MOrg.Table_Name)
					.createQuery(MOrg.COLUMNNAME_AD_Org_ID + " = ?", null)
					.setParameters(orgId)
					.first();
		} catch (Exception ignored) {
		}
		return null;
	}

//	private boolean isSruTvetSupportProgram(X_ZZ_Program_Master_Data prog) {
//		PO org = resolveProgramOrg(prog);
//		return org != null && SRU_TVET_SUPPORT_ORG_UU.equalsIgnoreCase(org.get_ValueAsString(MOrg.COLUMNNAME_AD_Org_UU));
//	}

	private boolean isLPOpsProgram(X_ZZ_Program_Master_Data prog) {
		PO org = resolveProgramOrg(prog);
		if (org instanceof MOrg) {
			MOrg mOrg = (MOrg) org;
			return isLPOpsString(mOrg.getName()) || isLPOpsString(mOrg.getValue());
		}
		if (org != null) {
			String name = org.get_ValueAsString(MOrg.COLUMNNAME_Name);
			String val = org.get_ValueAsString(MOrg.COLUMNNAME_Value);
			return isLPOpsString(name) || isLPOpsString(val);
		}
		return false;
	}

	private boolean isLPOpsString(String s)
	{
		if (s == null)
			return false;
		String str = s.trim();
		return str.equalsIgnoreCase("LP:Operations")	|| str.equalsIgnoreCase("LP Operations") || str.equalsIgnoreCase("LP-Operations")
				|| (str.toLowerCase().contains("lp") && str.toLowerCase().contains("ops"));
	}

	private boolean isInstitutionProgram(X_ZZ_Program_Master_Data prog)
	{
		if (prog == null)
			return false;
		if (isMDPProgramme(prog) || isWorkplaceCoachProgramme(prog) || isEDPProgramme(prog) || isTrainingForWorkplaceCoachesProgramme(prog))
			return false;
		if (prog.get_ColumnIndex(X_ZZ_Program_Master_Data.COLUMNNAME_ZZ_IsInstitution) >= 0)
			return prog.isZZ_IsInstitution();
		if (prog.get_ColumnIndex("ZZ_IsInstitution") >= 0)
			return prog.get_ValueAsBoolean("ZZ_IsInstitution");
		return false;
	}

	private boolean isIncludeFundYear(X_ZZ_Program_Master_Data prog)
	{
		if (prog == null)
			return false;
		if (prog.get_ColumnIndex(X_ZZ_Program_Master_Data.COLUMNNAME_ZZ_IsIncludeFundYear) >= 0)
			return prog.isZZ_IsIncludeFundYear();
		return false;
	}

	private boolean isIncludeQual(X_ZZ_Program_Master_Data prog)
	{
		if (prog == null)
			return false;
		if (prog.get_ColumnIndex(X_ZZ_Program_Master_Data.COLUMNNAME_ZZ_IsIncludeQual) >= 0)
			return prog.isZZ_IsIncludeQual();
		return false;
	}

	private boolean isContractSpecificToPeriod(X_ZZ_Program_Master_Data prog) {
		return prog != null && prog.get_ColumnIndex(I_ZZ_Program_Master_Data.COLUMNNAME_ZZ_IsContractSpecificToPeriod) >= 0
				&& prog.isZZ_IsContractSpecificToPeriod();
	}

	private boolean isHasContractCopy(X_ZZ_Program_Master_Data prog) {
		return prog != null && prog.get_ColumnIndex(I_ZZ_Program_Master_Data.COLUMNNAME_ZZ_HasContractCopy) >= 0
				&& prog.isZZ_HasContractCopy();
	}

	private static final List<ValueNamePair> YES_NO_RADIO_OPTIONS = List.of(
			new ValueNamePair("Y", "Yes"),
			new ValueNamePair("N", "No"));

	private ListColumnModel<ValueNamePair> createYesNoRadioColumn(String tableName, String colName, String defaultTitle) {
		String title = MasterUtil.getNameOfColTranslated(tableName, colName);
		if (title == null || title.isBlank()) {
			title = defaultTitle;
		}
		ListColumnModel<ValueNamePair> col = ListCellModel.getListColumnModel(
				title,
				colName,
				YES_NO_RADIO_OPTIONS,
				ValueNamePair::getName,
				opt -> opt == null ? null : Boolean.valueOf("Y".equalsIgnoreCase(opt.getValue()) || "Yes".equalsIgnoreCase(opt.getValue())),
				CellModel.RADIO_CELL);
		col.setzClass(ValueNamePair.class);
		col.setTableName(tableName);
		return col;
	}

	private void appendContractOfEmploymentColumns(List<ColumnModel> cols, String tableName) {
		if (isContractSpecificToPeriod(selectedDGProgramme)) {
			cols.add(createYesNoRadioColumn(tableName,
					I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_IsContractSpecificToPeriod,
					" Is the learner's contract of employment specific to the period of the agreement?"));
		}
		if (isHasContractCopy(selectedDGProgramme)) {
			cols.add(createYesNoRadioColumn(tableName,
					I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_HasContractCopy,
					" Does the learner have a copy of the contract of employment?"));
		}
	}

	private void populateBooleanRadioDefault(CellModel cell, PO po, PO fallbackPo, String colName) {
		String val = null;
		if (po != null && po.get_ColumnIndex(colName) >= 0) {
			val = po.get_ValueAsString(colName);
		}
		if ((val == null || val.isBlank()) && fallbackPo != null && fallbackPo.get_ColumnIndex(colName) >= 0) {
			val = fallbackPo.get_ValueAsString(colName);
		}
		if (val != null && !val.isBlank()) {
			String fVal = val.trim();
			ValueNamePair pair = ("Y".equalsIgnoreCase(fVal) || "Yes".equalsIgnoreCase(fVal) || "true".equalsIgnoreCase(fVal))
					? new ValueNamePair("Y", "Yes")
					: (("N".equalsIgnoreCase(fVal) || "No".equalsIgnoreCase(fVal) || "false".equalsIgnoreCase(fVal)) ? new ValueNamePair("N", "No") : null);
			if (pair != null) {
				cell.setValue(pair);
			}
		}
	}

	private boolean extractBoolean(Object val) {
		if (val == null) return false;
		if (val instanceof Boolean) return ((Boolean) val).booleanValue();
		String s = extractString(val);
		return "Y".equalsIgnoreCase(s) || "Yes".equalsIgnoreCase(s) || "true".equalsIgnoreCase(s);
	}

	private boolean isHasAgentProgram(X_ZZ_Program_Master_Data prog) {
		if (prog == null) return false;
		if (prog.get_ColumnIndex(X_ZZ_Program_Master_Data.COLUMNNAME_ZZ_HasAgent) >= 0) {
			return prog.get_ValueAsBoolean(X_ZZ_Program_Master_Data.COLUMNNAME_ZZ_HasAgent);
		}
		return false;
	}

	private BigDecimal getFixedDurationMonths(X_ZZ_Program_Master_Data prog)
	{
		if (prog == null)
			return null;
		BigDecimal duration = prog.getZZ_FixedDuration();
		return (duration != null && duration.compareTo(BigDecimal.ZERO) > 0) ? duration : null;
	}

	private Timestamp computeCompletionDate(LocalDate startDate, BigDecimal fixedDurationMonths) {
		if (startDate == null || fixedDurationMonths == null || fixedDurationMonths.compareTo(BigDecimal.ZERO) <= 0) {
			return null;
		}
		int wholeMonths = fixedDurationMonths.intValue();
		LocalDate end = startDate.plusMonths(wholeMonths);
		double fraction = fixedDurationMonths.doubleValue() - wholeMonths;
		if (fraction > 0.0001) {
			end = end.plusDays(Math.round(fraction * 30.0));
		}
		return Timestamp.valueOf(end.atStartOfDay());
	}

	private void configureFixedDurationDates(ColumnModel startDateCol, ColumnModel endDateCol) {
		BigDecimal fixedDuration = getFixedDurationMonths(selectedDGProgramme);
		if (fixedDuration == null) {
			return;
		}
		endDateCol.setReadonly(true);
		startDateCol.setEventHandle((event, cellModel) -> {
			if (cellModel == null || cellModel.getRowModel() == null) return;
			LocalDate startLocal = null;
			if (cellModel instanceof DateCellModel) {
				startLocal = ((DateCellModel) cellModel).getLocalDate();
			}
			if (startLocal == null && cellModel.getValue() instanceof Timestamp) {
				startLocal = ((Timestamp) cellModel.getValue()).toLocalDateTime().toLocalDate();
			}
			CellModel endCell = cellModel.getRowModel().get(endDateCol);
			if (endCell != null) {
				Timestamp endTs = computeCompletionDate(startLocal, fixedDuration);
				endCell.setValue(endTs);
				endCell.resetValidate();
			}
		});
	}

	private static String getColLabel(String table, String colName, String fallback) {
		try {
			MColumn col = MColumn.get(Env.getCtx(), table, colName);
			if (col != null) {
				String trl = col.get_Translation(MColumn.COLUMNNAME_Name);
				if (trl != null && !trl.isBlank()) return trl;
				String name = col.getName();
				if (name != null && !name.isBlank()) return name;
			}
		} catch (Exception ignored) {
		}
		return fallback;
	}

	private int resolveSavedSkillsProgrammeId(X_ZZLearnerDGProgramme dg, PO child) {
		if (dg != null && dg.get_ColumnIndex(I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgramme_ID) >= 0) {
			int id = dg.get_ValueAsInt(I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgramme_ID);
			if (id > 0) return id;
		}
		if (child != null && child.get_ColumnIndex(I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgramme_ID) >= 0) {
			int id = child.get_ValueAsInt(I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgramme_ID);
			if (id > 0) return id;
		}
		if (dg != null && dg.getZZLearnerSkillsProgramme_ID() > 0) {
			X_ZZLearnerSkillsProgramme lsp = new X_ZZLearnerSkillsProgramme(Env.getCtx(), dg.getZZLearnerSkillsProgramme_ID(), null);
			if (lsp.get_ID() > 0 && lsp.getZZSkillsProgramme_ID() > 0) {
				return lsp.getZZSkillsProgramme_ID();
			}
		}
		if (dg == null) {
			return 0;
		}
		String rawProgId = dg.getzzlearnerprogram_id();
		if (rawProgId != null && rawProgId.trim().matches("\\d+")) {
			int id = Integer.parseInt(rawProgId.trim());
			if (id > 0 && new X_ZZSkillsProgramme(Env.getCtx(), id, null).get_ID() > 0) {
				return id;
			}
		}
		String progCode = dg.getZZProgramCode();
		if ((progCode == null || progCode.isBlank())
				&& dg.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Skill_Intervation_Code) >= 0) {
			progCode = dg.getZZ_Skill_Intervation_Code();
		}
		if (progCode != null && !progCode.isBlank()) {
			PO sp = new Query(Env.getCtx(), I_ZZSkillsProgramme.Table_Name,
					I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgrammeCode + " = ?", null)
					.setParameters(progCode.trim())
					.setOnlyActiveRecords(true)
					.first();
			if (sp != null) {
				return sp.get_ID();
			}
		}
		return 0;
	}

	public static final String REF_UU_LKSETA = "8a5748ec-7ca3-4bac-bb20-06ac69422877";
	public static final String REF_UU_LKSETA_ALT = "f22f4f59-17d7-442b-841d-496a74c2aae7";

	private List<KeyNamePair> getSetaMasterList() {
		List<KeyNamePair> setaList = new ArrayList<>();
		try {
			// Read via PO so cross-bundle ModelFactory subclasses (e.g. za.ntier.models.X_ZZ_SETA_Master) do not throw ClassCastException
			List<?> masters = MasterUtil.getSetaMaster();
			if (masters != null) {
				for (Object obj : masters) {
					if (!(obj instanceof PO s)) {
						continue;
					}
					int id = s.get_ValueAsInt(I_ZZ_SETA_Master.COLUMNNAME_ZZ_SETA_Master_ID);
					String name = s.get_ValueAsString(I_ZZ_SETA_Master.COLUMNNAME_Name);
					if (id > 0 && name != null && !name.isBlank()) {
						setaList.add(new KeyNamePair(id, name));
					}
				}
			}
		} catch (Exception e) {
			log.log(Level.WARNING, "Failed to load SETA list from MasterUtil.getSetaMaster()", e);
		}

		if (setaList.isEmpty()) {
			String sql = "SELECT " + I_ZZ_SETA_Master.COLUMNNAME_ZZ_SETA_Master_ID + ", " + I_ZZ_SETA_Master.COLUMNNAME_Name
					+ " FROM " + I_ZZ_SETA_Master.Table_Name
					+ " WHERE " + I_ZZ_SETA_Master.COLUMNNAME_IsActive + " = 'Y'"
					+ " ORDER BY " + I_ZZ_SETA_Master.COLUMNNAME_Name;
			try (PreparedStatement pstmt = DB.prepareStatement(sql, null);
					ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					int id = rs.getInt(1);
					String name = rs.getString(2);
					if (id > 0 && name != null && !name.isBlank()) {
						setaList.add(new KeyNamePair(id, name));
					}
				}
			} catch (Exception e) {
				log.log(Level.WARNING, "Failed to load SETA list from SETA Master", e);
			}
		}

		setaList.sort((a, b) -> {
			String na = a.getName() != null ? a.getName() : "";
			String nb = b.getName() != null ? b.getName() : "";
			return na.compareToIgnoreCase(nb);
		});
		return setaList;
	}

	private List<ValueNamePair> getAgentProgrammeTypeList() {
		List<ValueNamePair> defaultList = List.of(
				new ValueNamePair("Non MQA Skills Programme", "Non MQA Skills Programme"),
				new ValueNamePair("MQA Skills Programme", "MQA Skills Programme"));

		try {
			MReference ref = new Query(Env.getCtx(), MReference.Table_Name, "Name IN ('ZZ_Agent_Programme_Type', 'ZZAgentProgrammeType', 'Agent Programme Type')", null)
					.setOnlyActiveRecords(true)
					.firstOnly();
			if (ref != null && ref.getAD_Reference_ID() > 0) {
				ValueNamePair[] pairs = MRefList.getList(Env.getCtx(), ref.getAD_Reference_ID(), false);
				if (pairs != null && pairs.length > 0) {
					return Arrays.asList(pairs);
				}
			}
		} catch (Exception ignored) {
		}

		return defaultList;
	}

	private void populateRegistrationDefaults() {
		if (tmRegistration == null || tmRegistration.getRow() == null) return;
		RowModel row = tmRegistration.getRow();


		for (Map.Entry<ColumnModel, CellModel> entry : row.entrySet()) {
			ColumnModel col = entry.getKey();
			CellModel cell = entry.getValue();
			String prop = col.getDaoPropertyName();

			if ("ZZ_Phase1_InterventionType".equals(prop)) {
				if (selectedInterventionType == null || selectedInterventionType.isBlank()) {
					List<String> types = getInterventionTypeList();
					if (!types.isEmpty()) {
						selectedInterventionType = types.get(0);
					}
				}
				cell.setValue(selectedInterventionType);
			} else if ("ZZ_Phase1_Qualification".equals(prop)) {
				if (selectedQualification != null) {
					cell.setValue(selectedQualification);
				}
			} else if ((col == progCol || X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Program_Master_Data_ID.equals(prop))
					&& (selectedDGProgramme != null || (selectedDGProgrammeTitle != null && !selectedDGProgrammeTitle.isBlank()))) {
				cell.setValue(selectedDGProgrammeTitle);
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID.equals(prop) && adminBpId > 0 && cell.getValue() == null) {
				MBPartner sdpBp = new MBPartner(Env.getCtx(), adminBpId, null);
				cell.setValue(sdpBp);
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZLeadSDProviderContact_ID.equals(prop) && loginId > 0 && cell.getValue() == null) {
				MUser sdpUser = new MUser(Env.getCtx(), loginId, null);
				cell.setValue(sdpUser);
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_zzlearnerprogram_id.equals(prop) && selectedQualification != null && cell.getValue() == null) {
				cell.setValue(selectedQualification);
			} else if ((I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID.equals(prop)
					|| I_ZZQualification.COLUMNNAME_ZZQualification_ID.equals(prop))
					&& regQualification != null && cell.getValue() == null) {
				cell.setValue(regQualification);
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SETA_Master_ID.equals(prop) && cell.getValue() == null) {
				if (cell instanceof ListCellModel) {
					ListCellModel<?> lc = (ListCellModel<?>) cell;
					List<?> list = lc.getDataProvider();
					if (list != null) {
						for (Object item : list) {
							if (item instanceof KeyNamePair) {
								KeyNamePair pair = (KeyNamePair) item;
								if ("MQA".equalsIgnoreCase(pair.getName())) {
									cell.setValue(pair.getKey());
									break;
								}
							}
						}
					}
				}
			}
		}

		X_ZZLearnerDGProgramme dg = draftRegistration;
		PO child = targetChildPo;

		if (dg != null || child != null) {

		for (Map.Entry<ColumnModel, CellModel> entry : row.entrySet()) {
				ColumnModel col = entry.getKey();
				CellModel cell = entry.getValue();
				String prop = col.getDaoPropertyName();
				if (prop == null) continue;

				if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZAgreementReferenceNumber.equals(prop)) {
					String val = dg != null ? dg.getZZAgreementReferenceNumber() : null;
					if ((val == null || val.isBlank()) && child != null && child.get_ColumnIndex("ZZAgreementReferenceNumber") >= 0) {
						val = child.get_ValueAsString("ZZAgreementReferenceNumber");
					}
					if (val != null) cell.setValue(val);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID.equals(prop)) {
					int sdpId = dg != null ? dg.getZZ_SDP_ID() : 0;
					if (sdpId <= 0 && child != null && child.get_ColumnIndex("ZZ_SDP_ID") >= 0) {
						sdpId = child.get_ValueAsInt("ZZ_SDP_ID");
					}
					if (sdpId <= 0 && child != null && child.get_ColumnIndex("ZZSDProvider_ID") >= 0) {
						sdpId = child.get_ValueAsInt("ZZSDProvider_ID");
					}
					if (sdpId > 0) cell.setValue(new MBPartner(Env.getCtx(), sdpId, null));
				} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Institution_ID.equals(prop)) {
					int instId = dg != null && dg.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Institution_ID) >= 0
							? dg.getZZ_Institution_ID() : 0;
					if (instId <= 0 && child != null && child.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Institution_ID) >= 0) {
						instId = child.get_ValueAsInt(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Institution_ID);
					}
					if (instId > 0) {
						X_ZZ_Institution inst = new X_ZZ_Institution(Env.getCtx(), instId, null);
						if (inst.get_ID() > 0) {
							cell.setValue(inst);
						}
					}
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID.equals(prop)) {
					int empId = dg != null ? dg.getZZ_Employer_ID() : 0;
					if (empId <= 0 && child != null && child.get_ColumnIndex("ZZ_Employer_ID") >= 0) {
						empId = child.get_ValueAsInt("ZZ_Employer_ID");
					}
					if (empId <= 0 && child != null && child.get_ColumnIndex("ZZWA_ID") >= 0) {
						empId = child.get_ValueAsInt("ZZWA_ID");
					}
					if (empId <= 0 && child != null && child.get_ColumnIndex("Employer_ID") >= 0) {
						empId = child.get_ValueAsInt("Employer_ID");
					}
					if (empId > 0) cell.setValue(new MBPartner(Env.getCtx(), empId, null));
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZLeadSDProviderLevy.equals(prop)) {
					String val = dg != null ? dg.getZZLeadSDProviderLevy() : null;
					if (val != null) cell.setValue(val);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZWALevy.equals(prop)) {
					String val = dg != null ? dg.getZZWALevy() : null;
					if (val != null) cell.setValue(val);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZLeadSDProviderContact_ID.equals(prop)) {
					int id = dg != null ? dg.getZZLeadSDProviderContact_ID() : 0;
					if (id > 0) cell.setValue(new MUser(Env.getCtx(), id, null));
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZWAContact_ID.equals(prop)) {
					int id = dg != null ? dg.getZZWAContact_ID() : 0;
					if (id > 0) cell.setValue(new MUser(Env.getCtx(), id, null));
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondarySDProvider_ID.equals(prop)) {
					int id = dg != null ? dg.getZZSecondarySDProvider_ID() : 0;
					if (id > 0) cell.setValue(new MBPartner(Env.getCtx(), id, null));
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondaryWA_ID.equals(prop)) {
					int id = dg != null ? dg.getZZSecondaryWA_ID() : 0;
					if (id > 0) cell.setValue(new MBPartner(Env.getCtx(), id, null));
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondarySDProviderLevy.equals(prop)) {
					String val = dg != null ? dg.getZZSecondarySDProviderLevy() : null;
					if (val != null) cell.setValue(val);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondaryWALevy.equals(prop)) {
					String val = dg != null ? dg.getZZSecondaryWALevy() : null;
					if (val != null) cell.setValue(val);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondarySDProviderContact_ID.equals(prop)) {
					int id = dg != null ? dg.getZZSecondarySDProviderContact_ID() : 0;
					if (id > 0) cell.setValue(new MUser(Env.getCtx(), id, null));
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondaryWAContact_ID.equals(prop)) {
					int id = dg != null ? dg.getZZSecondaryWAContact_ID() : 0;
					if (id > 0) cell.setValue(new MUser(Env.getCtx(), id, null));
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZStudentNumber.equals(prop)) {
					String val = dg != null ? dg.getZZStudentNumber() : null;
					if ((val == null || val.isBlank()) && child != null && child.get_ColumnIndex("ZZStudentNumber") >= 0) {
						val = child.get_ValueAsString("ZZStudentNumber");
					}
					if (val != null) cell.setValue(val);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZFundingType.equals(prop)) {
					String ft = dg != null ? dg.getZZFundingType() : null;
					if ((ft == null || ft.isBlank()) && child != null && child.get_ColumnIndex("ZZFundingType") >= 0) {
						ft = child.get_ValueAsString("ZZFundingType");
					}
					if (ft != null && !ft.isBlank()) cell.setValue(ft);
				} else if (I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID.equals(prop)) {
					if (regQualification != null) {
						cell.setValue(regQualification);
					} else {
						int qId = dg != null && dg.get_ColumnIndex(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID) >= 0
								? dg.get_ValueAsInt(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID) : 0;
						if (qId > 0) {
							try {
								X_ZZ_Institution_Qualifications q = new X_ZZ_Institution_Qualifications(Env.getCtx(), qId, null);
								if (q.get_ID() > 0) {
									regQualification = q;
									regQualificationTitle = formatQualificationDisplay(q);
									cell.setValue(q);
								}
							} catch (Exception ignored) {
							}
						}
					}
				} else if ("zzlearnerprogram_id".equals(prop)) {
					if (selectedQualification != null) {
						cell.setValue(selectedQualification);
					} else {
						String qId = dg != null ? dg.getzzlearnerprogram_id() : null;
						if (qId != null && !qId.isBlank()) {
							try {
								int id = Integer.parseInt(qId.trim());
								if (id > 0) {
									for (InterventionConfig cfg : LearnerQualficationRegVM.INTERVENTION_CONFIGS) {
										PO p = cfg.programmeLoader.apply(id);
										if (p != null && p.get_ID() > 0) {
											selectedQualification = p;
											selectedInterventionType = cfg.displayName;
											Object code = p.get_Value(cfg.programmeCodeColumn);
											Object title = p.get_Value(cfg.programmeTitleColumn);
											selectedQualificationTitle = Objects.toString(code, "") + " - " + Objects.toString(title, "");
											cell.setValue(p);
											break;
										}
									}
								}
							} catch (Exception ignored) {
							}
						}
					}
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZContractNumber.equals(prop)) {
					String val = dg != null ? dg.getZZContractNumber() : null;
					if ((val == null || val.isBlank()) && child != null && child.get_ColumnIndex("ZZContractNumber") >= 0) {
						val = child.get_ValueAsString("ZZContractNumber");
					}
					if (val != null) cell.setValue(val);
				} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Funding_Year.equals(prop)) {
					String fy = dg != null ? dg.getZZ_Funding_Year() : null;
					if ((fy == null || fy.isBlank()) && child != null && child.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Funding_Year) >= 0) {
						fy = child.get_ValueAsString(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Funding_Year);
					}
					if (fy != null && !fy.isBlank()) cell.setValue(fy);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZFinancialYear_ID.equals(prop)) {
					int fyId = dg != null ? dg.getZZFinancialYear_ID() : 0;
					if (fyId <= 0 && child != null && child.get_ColumnIndex("ZZFinancialYear_ID") >= 0) {
						fyId = child.get_ValueAsInt("ZZFinancialYear_ID");
					}
					if (fyId <= 0 && selectedDGProgramme != null) {
						fyId = selectedDGProgramme.getC_Year_ID();
					}
					if (fyId > 0) {
						if (col instanceof ListColumnModel) {
							cell.setValue(fyId);
						} else {
							cell.setValue(new MYear(Env.getCtx(), fyId, null));
						}
					}
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramType.equals(prop)
						|| "ZZ_Agent_Programme_Type".equals(prop)) {
					String pt = null;
					if (dg != null && dg.get_ColumnIndex("ZZ_Agent_Programme_Type") >= 0) {
						pt = dg.get_ValueAsString("ZZ_Agent_Programme_Type");
					}
					if ((pt == null || pt.isBlank()) && dg != null) {
						pt = dg.getZZProgramType();
					}
					if (col instanceof ListColumnModel) {
						ListColumnModel<?> lc = (ListColumnModel<?>) col;
						Object matched = null;
						if (pt != null && !pt.isBlank() && lc.getDataProvider() != null) {
							for (Object item : lc.getDataProvider()) {
								if (item instanceof ValueNamePair) {
									ValueNamePair pair = (ValueNamePair) item;
									if (pt.equalsIgnoreCase(pair.getValue()) || pt.equalsIgnoreCase(pair.getName())) {
										matched = item;
										break;
									}
								}
							}
						}
						if (matched instanceof ValueNamePair) {
							cell.setValue(((ValueNamePair) matched).getValue());
						} else if (isHasAgentProgram(selectedDGProgramme) && cell.getValue() == null
								&& lc.getDataProvider() != null && !lc.getDataProvider().isEmpty()) {
							Object first = lc.getDataProvider().get(0);
							if (first instanceof ValueNamePair) {
								cell.setValue(((ValueNamePair) first).getValue());
							} else {
								cell.setValue(first);
							}
						}
					} else if (pt != null && !pt.isBlank()) {
						cell.setValue(pt);
					}
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate.equals(prop)) {
					Object dt = dg != null ? dg.getZZCommencementDate() : null;
					if (dt == null && child != null && child.get_ColumnIndex("ZZCommencementDate") >= 0) {
						dt = child.get_Value("ZZCommencementDate");
					}
					if (dt != null) cell.setValue(dt);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate.equals(prop)) {
					Object dt = dg != null ? dg.getZZCompletionDate() : null;
					if (dt == null && child != null && child.get_ColumnIndex("ZZCompletionDate") >= 0) {
						dt = child.get_Value("ZZCompletionDate");
					}
					if (dt == null && child != null && child.get_ColumnIndex("ZZEstimateCompletionDate") >= 0) {
						dt = child.get_Value("ZZEstimateCompletionDate");
					}
					if (dt != null) cell.setValue(dt);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZWALevy.equals(prop)) {
					String val = dg != null ? dg.getZZWALevy() : null;
					if ((val == null || val.isBlank()) && isHasAgentProgram(selectedDGProgramme)) {
						val = "Y";
					}
					if (val != null && !val.isBlank()) {
						String fVal = val.trim();
						if ("Y".equalsIgnoreCase(fVal) || "Yes".equalsIgnoreCase(fVal)) {
							cell.setValue("Y");
						} else if ("N".equalsIgnoreCase(fVal) || "No".equalsIgnoreCase(fVal)) {
							cell.setValue("N");
						}
					}
				} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_ContactNo.equals(prop)) {
					if (dg == null || dg.getZZ_SP_ContactNo() == null
							|| dg.getZZ_SP_ContactNo().compareTo(BigDecimal.ZERO) == 0) {
						cell.setValue(null);
					} else {
						cell.setValue(dg.getZZ_SP_ContactNo().toPlainString());
					}
				} else if ("ZZ_EmployerLevyNo".equals(prop)) {
					if (dg != null && dg.getZZ_Employer_ID() > 0
							&& (cell.getValue() == null || cell.getValue().toString().isBlank())) {
						MBPartner emp = new MBPartner(Env.getCtx(), dg.getZZ_Employer_ID(), null);
						if (emp.get_ID() > 0 && emp.getValue() != null) {
							cell.setValue(emp.getValue());
						}
					}
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZEmployedBeforeAgreement.equals(prop)
						|| "ZZLearnerEmployed".equals(prop)) {
					String val = null;
					if (dg != null && dg.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZEmployedBeforeAgreement) >= 0) {
						val = dg.get_ValueAsString(X_ZZLearnerDGProgramme.COLUMNNAME_ZZEmployedBeforeAgreement);
					}
					if ((val == null || val.isBlank()) && dg != null && dg.get_ColumnIndex("ZZLearnerEmployed") >= 0) {
						val = dg.get_ValueAsString("ZZLearnerEmployed");
					}
					if ((val == null || val.isBlank()) && child != null && child.get_ColumnIndex("ZZLearnerEmployed") >= 0) {
						val = child.get_ValueAsString("ZZLearnerEmployed");
					}
					if ((val == null || val.isBlank()) && child != null && child.get_ColumnIndex("Learner_Employed") >= 0) {
						val = child.get_ValueAsString("Learner_Employed");
					}
					if (val != null && !val.isBlank()) {
						String fVal = val.trim();
						if ("Y".equalsIgnoreCase(fVal) || "Yes".equalsIgnoreCase(fVal)) {
							cell.setValue("Y");
						} else if ("N".equalsIgnoreCase(fVal) || "No".equalsIgnoreCase(fVal)) {
							cell.setValue("N");
						}
					}
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZPastWorkplaceAgreement.equals(prop)
						|| "ZZPreviousEmployed".equals(prop)) {
					String val = null;
					if (dg != null && dg.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZPastWorkplaceAgreement) >= 0) {
						val = dg.get_ValueAsString(X_ZZLearnerDGProgramme.COLUMNNAME_ZZPastWorkplaceAgreement);
					}
					if ((val == null || val.isBlank()) && dg != null && dg.get_ColumnIndex("ZZPreviousEmployed") >= 0) {
						val = dg.get_ValueAsString("ZZPreviousEmployed");
					}
					if ((val == null || val.isBlank()) && child != null && child.get_ColumnIndex("ZZPreviousEmployed") >= 0) {
						val = child.get_ValueAsString("ZZPreviousEmployed");
					}
					if ((val == null || val.isBlank()) && child != null && child.get_ColumnIndex("Previous_Employed") >= 0) {
						val = child.get_ValueAsString("Previous_Employed");
					}
					if (val != null && !val.isBlank()) {
						String fVal = val.trim();
						if ("Y".equalsIgnoreCase(fVal) || "Yes".equalsIgnoreCase(fVal)) {
							cell.setValue("Y");
						} else if ("N".equalsIgnoreCase(fVal) || "No".equalsIgnoreCase(fVal)) {
							cell.setValue("N");
						}
					}
				} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_IsContractSpecificToPeriod.equals(prop)
						|| I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_HasContractCopy.equals(prop)) {
					populateBooleanRadioDefault(cell, dg, child, prop);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactPerson.equals(prop)) {
					String val = dg != null ? dg.getZZ_EmployerContactPerson() : null;
					if ((val == null || val.isBlank()) && child != null && child.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactPerson) >= 0) {
						val = child.get_ValueAsString(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactPerson);
					}
					if (val != null) cell.setValue(val);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactNo.equals(prop)) {
					String val = dg != null ? dg.getZZ_EmployerContactNo() : null;
					if ((val == null || val.isBlank()) && child != null && child.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactNo) >= 0) {
						val = child.get_ValueAsString(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactNo);
					}
					if (val != null) cell.setValue(val);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactEmail.equals(prop)) {
					String val = dg != null ? dg.getZZ_EmployerContactEmail() : null;
					if ((val == null || val.isBlank()) && child != null && child.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactEmail) >= 0) {
						val = child.get_ValueAsString(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactEmail);
					}
					if (val != null) cell.setValue(val);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactPerson.equals(prop)) {
					String val = dg != null ? dg.getZZ_AltContactPerson() : null;
					if ((val == null || val.isBlank()) && child != null && child.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactPerson) >= 0) {
						val = child.get_ValueAsString(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactPerson);
					}
					if (val != null) cell.setValue(val);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactNumber.equals(prop)) {
					String val = dg != null ? dg.getZZ_AltContactNumber() : null;
					if ((val == null || val.isBlank()) && child != null && child.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactNumber) >= 0) {
						val = child.get_ValueAsString(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactNumber);
					}
					if (val != null) cell.setValue(val);
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Agent_ID.equals(prop)) {
					int id = dg != null ? dg.getZZ_Agent_ID() : 0;
					if (id > 0) cell.setValue(new MBPartner(Env.getCtx(), id, null));
				} else if (I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgramme_ID.equals(prop)) {
					int id = resolveSavedSkillsProgrammeId(dg, child);
					if (id > 0) cell.setValue(new X_ZZSkillsProgramme(Env.getCtx(), id, null));
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SETA_Master_ID.equals(prop)) {
					int setaId = dg != null ? dg.getZZ_SETA_Master_ID() : 0;
					if (setaId > 0) {
						cell.setValue(setaId);
					} else if (isHasAgentProgram(selectedDGProgramme) && col instanceof ListColumnModel) {
						ListColumnModel<?> lc = (ListColumnModel<?>) col;
						if (lc.getDataProvider() != null) {
							for (Object item : lc.getDataProvider()) {
								if (item instanceof KeyNamePair && "MQA".equalsIgnoreCase(((KeyNamePair) item).getName())) {
									cell.setValue(((KeyNamePair) item).getKey());
									break;
								}
							}
						}
					}
				}
			}
		}

		if (isHasAgentProgram(selectedDGProgramme) && row != null) {
			CellModel progTypeCell = null;
			ValueAdaptColumnModel agentCol = null;
			ValueAdaptColumnModel leadSdpCol = null;
		for (Map.Entry<ColumnModel, CellModel> entry : row.entrySet()) {
				String prop = entry.getKey().getDaoPropertyName();
				if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramType.equals(prop) || "ZZ_Agent_Programme_Type".equals(prop)) {
					progTypeCell = entry.getValue();
				} else if ("ZZ_Agent_ID".equals(prop) && entry.getKey() instanceof ValueAdaptColumnModel) {
					agentCol = (ValueAdaptColumnModel) entry.getKey();
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID.equals(prop) && entry.getKey() instanceof ValueAdaptColumnModel) {
					leadSdpCol = (ValueAdaptColumnModel) entry.getKey();
				}
			}
			if (progTypeCell != null && agentCol != null && leadSdpCol != null) {
				applyProgrammeTypeValidation(progTypeCell, agentCol, leadSdpCol);
			}
		}

		BigDecimal fixedDuration = getFixedDurationMonths(selectedDGProgramme);
		if (fixedDuration != null && row != null) {
			CellModel startCell = null;
			CellModel endCell = null;
			ColumnModel endCol = null;
			for (Map.Entry<ColumnModel, CellModel> entry : row.entrySet()) {
				String prop = entry.getKey().getDaoPropertyName();
				if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate.equals(prop)) {
					startCell = entry.getValue();
				} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate.equals(prop)) {
					endCol = entry.getKey();
					endCell = entry.getValue();
				}
			}
			if (endCol != null) {
				endCol.setReadonly(true);
				BindUtils.postNotifyChange(null, null, endCol, "readonly");
			}
			if (startCell != null && endCell != null) {
				Timestamp startTs = extractTimestamp(startCell, startCell.getValue());
				if (startTs != null) {
					endCell.setValue(computeCompletionDate(startTs.toLocalDateTime().toLocalDate(), fixedDuration));
				}
			}
		}

		// If simple registration form has an employer selected but contact
		// person/phone/email are empty, prefill from primary AD_User
		if (row != null && !isLPOpsProgram(selectedDGProgramme)) {
			int empBpId = 0;
		for (Map.Entry<ColumnModel, CellModel> entry : row.entrySet()) {
				if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID.equals(entry.getKey().getDaoPropertyName())) {
					Object val = entry.getValue() != null ? entry.getValue().getValue() : null;
					empBpId = extractId(val);
					break;
				}
			}
			if (empBpId > 0) {
				String userWhere = MUser.Table_Name + "." + MUser.COLUMNNAME_C_BPartner_ID + " = ? AND "
						+ MUser.Table_Name + "." + MUser.COLUMNNAME_IsActive + " = 'Y'";
				PO adUser = MTable.get(Env.getCtx(), MUser.Table_Name)
						.createQuery(userWhere, null)
						.setParameters(empBpId)
						.first();
				if (adUser != null) {
		for (Map.Entry<ColumnModel, CellModel> entry : row.entrySet()) {
						String prop = entry.getKey().getDaoPropertyName();
						CellModel c = entry.getValue();
						if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactPerson.equals(prop)
								&& (c.getValue() == null || c.getValue().toString().isBlank())) {
							String name = adUser.get_ValueAsString(MUser.COLUMNNAME_Name);
							if (name != null) c.setValue(name);
						} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactNo.equals(prop)
								&& (c.getValue() == null || c.getValue().toString().isBlank())) {
							String phone = adUser.get_ValueAsString(MUser.COLUMNNAME_Phone);
							if (phone == null || phone.isBlank()) phone = adUser.get_ValueAsString("Phone2");
							if (phone != null) c.setValue(phone);
						} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactEmail.equals(prop)
								&& (c.getValue() == null || c.getValue().toString().isBlank())) {
							String email = adUser.get_ValueAsString(MUser.COLUMNNAME_EMail);
							if (email != null) c.setValue(email);
						}
					}
				}
			}
		}

		for (CellModel cell : row.values()) {
			BindUtils.postNotifyChange(null, null, cell, "value");
			if (cell instanceof ValueAdaptCellModel) {
				BindUtils.postNotifyChange(null, null, cell, "displayValue");
			}
			if (cell instanceof ListCellModel) {
				BindUtils.postNotifyChange(null, null, cell, "model");
				BindUtils.postNotifyChange(null, null, cell, "selectedItem");
			}
			if (cell instanceof DateCellModel) {
				BindUtils.postNotifyChange(null, null, cell, "localDate");
			}
		}
		BindUtils.postNotifyChange(null, null, row, "*");
	}

	private void configureBPartnerSearch(ValueAdaptColumnModel colBp, String whereClause, ValueAdaptColumnModel autoContactCol) {
		colBp.setDisplayAdaptHandle(value -> {
			if (value == null)
				return null;
			if (value instanceof MBPartner) {
				MBPartner bp = (MBPartner) value;
				String val = bp.getValue();
				return (val != null && !val.isBlank()) ? bp.getName() + " - " + val : bp.getName();
			}
			if (value instanceof PO) {
				PO po = (PO) value;
				String name = po.get_ValueAsString(MBPartner.COLUMNNAME_Name);
				String val = po.get_ValueAsString(MBPartner.COLUMNNAME_Value);
				return (val != null && !val.isBlank()) ? name + " - " + val : name;
			}
			if (value instanceof Number || (value instanceof String && ((String) value).trim().matches("\\d+"))) {
				int id = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(((String) value).trim());
				if (id > 0) {
					try {
						MBPartner bp = new MBPartner(Env.getCtx(), id, null);
						if (bp.get_ID() > 0) {
							String val = bp.getValue();
							return (val != null && !val.isBlank()) ? bp.getName() + " - " + val : bp.getName();
						}
					} catch (Exception ignored) {
					}
				}
			}
			return value.toString();
		});
		colBp.setValueAdaptHandle(value -> {
			if (value == null)
				return null;
			if (value instanceof PO)
				return ((PO) value).get_ID();
			if (value instanceof Number)
				return ((Number) value).intValue();
			if (value instanceof String) {
				try {
					return Integer.parseInt(((String) value).trim());
				} catch (Exception ignored) {
					return null;
				}
			}
			return value;
		});
		colBp.setValueFromDaoAdaptHandle(value -> {
			if (value == null)
				return null;
			int id = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(value.toString());
			return id > 0 ? new MBPartner(Env.getCtx(), id, null) : null;
		});
		colBp.setEventHandle((event, cellModel) -> {
			if (cellModel.getRowModel() != null && !cellModel.getRowModel().isEditable()) {
				return;
			}
			InfoPanelPara para = InfoPanelPara.getInstance(MBPartner.Table_Name, MBPartner.COLUMNNAME_C_BPartner_ID)
					.setAdInfoWindowByName(LEARNER_ORGANISATION_INFO_WINDOW)
					.setTitle("Agent Info")
					.setHideAllAny(true);
			para.setWhereClause(whereClause);
			showInfoPanel(para, (obj, infoPanel) -> {
				Object[] values = (Object[]) obj;
				if (values == null || values.length == 0 || values[0] == null)
					return;
				int bpId = values[0] instanceof Number ? ((Number) values[0]).intValue() : Integer.parseInt(values[0].toString());
				MBPartner bp = new MBPartner(Env.getCtx(), bpId, null);
				cellModel.setValue(bp);
				cellModel.resetValidate();

				if (autoContactCol != null && cellModel.getRowModel() != null) {
					if (bpId == adminBpId && loginId > 0) {
						MUser sdpUser = new MUser(Env.getCtx(), loginId, null);
						CellModel contactCell = cellModel.getRowModel().get(autoContactCol);
						if (contactCell != null) {
							contactCell.setValue(sdpUser);
							contactCell.resetValidate();
							BindUtils.postNotifyChange(null, null, contactCell, "value");
							BindUtils.postNotifyChange(null, null, contactCell, "displayValue");
						}
					} else {
						String userWhere = MUser.Table_Name + "." + MUser.COLUMNNAME_C_BPartner_ID + " = ? AND "
								+ MUser.Table_Name + "." + MUser.COLUMNNAME_IsActive + " = 'Y'";
						PO adUser = MTable.get(Env.getCtx(), MUser.Table_Name)
								.createQuery(userWhere, null)
								.setParameters(bpId)
								.first();
						if (adUser != null) {
							CellModel contactCell = cellModel.getRowModel().get(autoContactCol);
							if (contactCell != null) {
								contactCell.setValue(adUser);
								contactCell.resetValidate();
								BindUtils.postNotifyChange(null, null, contactCell, "value");
								BindUtils.postNotifyChange(null, null, contactCell, "displayValue");
							}
						}
					}
				}
			});
		});
	}

	private void configureUserContactSearch(ValueAdaptColumnModel colContact, ValueAdaptColumnModel parentBpCol) {
		colContact.setDisplayAdaptHandle(value -> {
			if (value == null)
				return null;
			if (value instanceof MUser)
				return ((MUser) value).getName();
			if (value instanceof PO)
				return ((PO) value).get_ValueAsString(MUser.COLUMNNAME_Name);
			return value.toString();
		});
		colContact.setValueAdaptHandle(value -> {
			if (value == null)
				return null;
			if (value instanceof PO)
				return ((PO) value).get_ID();
			if (value instanceof Number)
				return ((Number) value).intValue();
			if (value instanceof String) {
				try {
					return Integer.parseInt(((String) value).trim());
				} catch (Exception ignored) {
					return null;
				}
			}
			return value;
		});
		colContact.setValueFromDaoAdaptHandle(value -> {
			if (value == null)
				return null;
			int id = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(value.toString());
			return id > 0 ? new MUser(Env.getCtx(), id, null) : null;
		});
		colContact.setEventHandle((event, cellModel) -> {
			if (cellModel.getRowModel() != null && !cellModel.getRowModel().isEditable()) {
				return;
			}
			InfoPanelPara para = InfoPanelPara.getInstance(MUser.Table_Name, MUser.COLUMNNAME_AD_User_ID);
			int bpId = 0;
			if (parentBpCol != null && cellModel.getRowModel() != null) {
				CellModel bpCell = cellModel.getRowModel().get(parentBpCol);
				if (bpCell != null) {
					bpId = extractId(bpCell.getValue());
					if (bpId <= 0 && bpCell instanceof ValueAdaptCellModel) {
						bpId = extractId(((ValueAdaptCellModel) bpCell).getSelectedValue());
					}
				}
			}
			String baseWhere = MUser.Table_Name + "." + MUser.COLUMNNAME_IsActive + " = 'Y'";
			if (bpId > 0) {
				para.setWhereClause(baseWhere + " AND " + MUser.Table_Name + "." + MUser.COLUMNNAME_C_BPartner_ID + " = " + bpId);
			} else {
				para.setWhereClause(baseWhere);
			}
			showInfoPanel(para, (obj, infoPanel) -> {
				Object[] values = (Object[]) obj;
				if (values == null || values.length == 0 || values[0] == null)
					return;
				int userId = values[0] instanceof Number ? ((Number) values[0]).intValue() : Integer.parseInt(values[0].toString());
				MUser u = new MUser(Env.getCtx(), userId, null);
				cellModel.setValue(u);
				cellModel.resetValidate();
			});
		});
	}

	private void configureYearSearch(ValueAdaptColumnModel colFinancialYear) {
		colFinancialYear.setDisplayAdaptHandle(value -> {
			if (value == null)
				return null;
			if (value instanceof MYear) {
				String desc = ((MYear) value).getDescription();
				return (desc != null && !desc.isBlank()) ? desc : ((MYear) value).getFiscalYear();
			}
			if (value instanceof PO) {
				String desc = ((PO) value).get_ValueAsString(MYear.COLUMNNAME_Description);
				return (desc != null && !desc.isBlank()) ? desc : ((PO) value).get_ValueAsString(MYear.COLUMNNAME_FiscalYear);
			}
			if (value instanceof Number) {
				int id = ((Number) value).intValue();
				if (id > 0) {
					MYear y = new MYear(Env.getCtx(), id, null);
					String desc = y.getDescription();
					return (desc != null && !desc.isBlank()) ? desc : y.getFiscalYear();
				}
			}
			if (value instanceof String) {
				String s = (String) value;
				if (s.matches("\\d+")) {
					try {
						int id = Integer.parseInt(s);
						if (id > 1000) {
							MYear y = new MYear(Env.getCtx(), id, null);
							if (y.get_ID() > 0) {
								String desc = y.getDescription();
								return (desc != null && !desc.isBlank()) ? desc : y.getFiscalYear();
							}
						}
					} catch (Exception ignored) {
					}
				}
				return s;
			}
			return value.toString();
		});
		colFinancialYear.setValueAdaptHandle(value -> {
			if (value == null)
				return null;
			if (value instanceof PO)
				return ((PO) value).get_ID();
			if (value instanceof Number)
				return ((Number) value).intValue();
			if (value instanceof String) {
				try {
					return Integer.parseInt(((String) value).trim());
				} catch (Exception ignored) {
					return null;
				}
			}
			return value;
		});
		colFinancialYear.setValueFromDaoAdaptHandle(value -> {
			if (value == null)
				return null;
			int id = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(value.toString());
			return id > 0 ? new MYear(Env.getCtx(), id, null) : null;
		});
		colFinancialYear.setEventHandle((event, cellModel) -> {
			if (cellModel.getRowModel() != null && !cellModel.getRowModel().isEditable()) {
				return;
			}
			InfoPanelPara para = InfoPanelPara.getInstance(MYear.Table_Name, MYear.COLUMNNAME_C_Year_ID);
			para.setWhereClause(MYear.Table_Name + "." + MYear.COLUMNNAME_IsActive + " = 'Y'");
			showInfoPanel(para, (obj, infoPanel) -> {
				Object[] values = (Object[]) obj;
				if (values == null || values.length == 0 || values[0] == null)
					return;
				int yearId = values[0] instanceof Number ? ((Number) values[0]).intValue() : Integer.parseInt(values[0].toString());
				MYear y = new MYear(Env.getCtx(), yearId, null);
				cellModel.setValue(y);
				cellModel.resetValidate();
			});
		});
	}

	private int extractId(Object val) {
		if (val == null)
			return 0;
		if (val instanceof PO)
			return ((PO) val).get_ID();
		if (val instanceof KeyNamePair)
			return ((KeyNamePair) val).getKey();
		if (val instanceof ValueNamePair) {
			try {
				return Integer.parseInt(((ValueNamePair) val).getValue());
			} catch (Exception ignored) {
			}
		}
		if (val instanceof Number)
			return ((Number) val).intValue();
		try {
			return Integer.parseInt(val.toString());
		} catch (Exception e) {
			return 0;
		}
	}

	private String extractString(Object val) {
		if (val == null)
			return null;
		if (val instanceof ValueNamePair)
			return ((ValueNamePair) val).getValue();
		String s = val.toString();
		if ("Yes".equalsIgnoreCase(s))
			return "Y";
		if ("No".equalsIgnoreCase(s))
			return "N";
		return s;
	}

	private Timestamp extractTimestamp(CellModel cell, Object val) {
		if (cell instanceof DateCellModel) {
			Timestamp ts = ((DateCellModel) cell).getTimestamp();
			if (ts != null)
				return ts;
		}
		if (val instanceof Timestamp)
			return (Timestamp) val;
		if (val instanceof java.util.Date)
			return new Timestamp(((java.util.Date) val).getTime());
		return null;
	}

	private ColumnModel text(String tableName, String columnName) {
		return CellModel.getColModelForText(MasterUtil.getNameOfColTranslated(tableName, columnName), columnName).setTableName(tableName);
	}

	private ColumnModel editableDate(String tableName, String columnName) {
		return DateCellModel.getDateColumnModel(MasterUtil.getNameOfColTranslated(tableName, columnName), columnName).setTableName(tableName);
	}


	private void initUploadDocument() {
		int pmdId = selectedDGProgramme != null ? selectedDGProgramme.getZZ_Program_Master_Data_ID() : 0;
		List<X_ZZRegistrationDocs> docUploads = loadRegistrationDocumentDefinitions(pmdId, true);

		boolean hasDisabilityLetter = false;
		for (X_ZZRegistrationDocs doc : docUploads) {
			if (doc.getName() != null && doc.getName().trim().equalsIgnoreCase("Doctor - Disability Letter")) {
				hasDisabilityLetter = true;
				break;
			}
		}
		if (!hasDisabilityLetter) {
			X_ZZRegistrationDocs disDoc = new X_ZZRegistrationDocs(Env.getCtx(), 0, null);
			disDoc.setName("Doctor - Disability Letter");
			disDoc.setIsMandatory(isDisabilitySelected());
			docUploads.add(disDoc);
		}

		boolean isDisabilityYes = isDisabilitySelected();
		for (X_ZZRegistrationDocs doc : docUploads) {
			if (doc.getName() != null && doc.getName().trim().equalsIgnoreCase("Doctor - Disability Letter")) {
				doc.setIsMandatory(isDisabilityYes);
			}
		}
		initDocumentUploadTable(docUploads);

		if (uploadDetailTabPanel == null) {
			uploadDetailTabPanel = new NavTabPanel(mainTab);
			uploadDetailTabPanel.setTabTitle("Document Uploads");
			uploadDetailTabPanel.getCompModel().add(tmDocumentUpload);
		} else {
			uploadDetailTabPanel.getCompModel().clear();
			uploadDetailTabPanel.getCompModel().add(tmDocumentUpload);
		}

		if (draftRegistration != null && draftRegistration.get_ID() > 0) {
			int viewTableId = MTable.getTable_ID("ZZ_LearnerInfo_V");
			if (viewTableId <= 0) {
				viewTableId = MTable.getTable_ID("ZZ_LearnerInfo_T_V");
			}
			int viewRecordId = (viewTableId > 0) ? getLearnerInfoViewRecordId(draftRegistration, null) : 0;
			String recordUU = draftRegistration.get_UUID();

			for (RowModel row : tmDocumentUpload.getRows()) {
				X_ZZRegistrationDocs doc = getUploadDocument(row);
				String fileName = null;
				// First try to get attachment from ZZ_LearnerInfo_V
				if (viewTableId > 0 && viewRecordId > 0) {
					fileName = getFileNameFromAttachmentEntries(
							viewTableId, viewRecordId, recordUU, doc.getName(), null);
				}
				// If not found in ZZ_LearnerInfo_V, try ZZLearnerDGProgramme
				if (fileName == null || fileName.isBlank()) {
					fileName = getFileNameFromAttachmentEntries(
							draftRegistration.get_Table_ID(), draftRegistration.get_ID(), recordUU, doc.getName(), null);
				}
				if (fileName == null || fileName.isBlank()) {
					fileName = AttachmentUtil.getFileNameFromAttachmentEntries(draftRegistration, doc.getName(), null);
				}
				if (fileName != null && !fileName.isBlank()) {
					((UploadCellModel) row.get(documentUploadCol)).setFileName(fileName);
				}
			}
		}
	}

	private void initDocumentUploadTable(List<X_ZZRegistrationDocs> documents) {
		documentNameCol = PresetTitleCellModel.getPresetTitleColumnModel(
				MasterUtil.getNameOfColTranslated(X_ZZRegistrationDocs.Table_Name, X_ZZRegistrationDocs.COLUMNNAME_Name),
				doc -> doc != null ? doc.getName() + (doc.isMandatory() ? " *" : "") : "");
		documentUploadCol = UploadCellModel.getUploadColumnModel(
				MasterUtil.getNameOfColTranslated(MMenu.Table_Name, MMenu.COLUMNNAME_Action),
				null, null, "Upload Document");
		documentUploadCol.setRefDocUploadDefCol(documentNameCol);

		tmDocumentUpload = TableModel.getTableBean(TableModel.class,
				List.of(documentNameCol, documentUploadCol), false, X_ZZRegistrationDocs.Table_Name);
		tmDocumentUpload.setViewModel(ViewType.VIEW_GRID);
		tmDocumentUpload.setSclass("srd-dg-documents");
		tmDocumentUpload.setCreateNewRowWhenEmpty(false);
		List<Map<ColumnModel, Object>> rowTitles = new ArrayList<>();
		for (X_ZZRegistrationDocs doc : documents) {
			rowTitles.add(Map.of(documentNameCol, doc));
		}
		tmDocumentUpload.init(null, TitleInfo.createTitleInfo(rowTitles));
	}

	private X_ZZRegistrationDocs getUploadDocument(RowModel row) {
		return (X_ZZRegistrationDocs) row.get(documentNameCol).getValue();
	}

	private boolean isPersonDisability(X_ZZPerson p) {
		if (p == null) return false;
		if (p.get_ColumnIndex("ZZ_IsDisability") >= 0) {
			Object val = p.get_Value("ZZ_IsDisability");
			if (val instanceof Boolean) {
				return (Boolean) val;
			} else if (val != null) {
				String s = val.toString().trim();
				if ("Y".equalsIgnoreCase(s) || "true".equalsIgnoreCase(s)) {
					return true;
				} else if ("N".equalsIgnoreCase(s) || "false".equalsIgnoreCase(s)) {
					return false;
				}
			}
		}
		if (p.getZZPerson_ID() > 0) {
			String flag = DB.getSQLValueString(p.get_TrxName(),
					"SELECT ZZ_IsDisability FROM ZZPerson WHERE ZZPerson_ID = ?", p.getZZPerson_ID());
			if (flag != null) {
				return "Y".equalsIgnoreCase(flag.trim()) || "true".equalsIgnoreCase(flag.trim());
			}
		}
		return false;
	}

	private boolean isDisabilitySelected() {
		if (disabilityCol != null && tmGeneralDetail != null && tmGeneralDetail.getRow() != null) {
			CellModel cell = tmGeneralDetail.getRow().get(disabilityCol);
			if (cell != null && cell.getValue() != null) {
				Object val = cell.getValue();
				if (val instanceof ValueNamePair) {
					return "Y".equalsIgnoreCase(((ValueNamePair) val).getValue());
				} else if (val instanceof String) {
					return "Y".equalsIgnoreCase((String) val) || "Yes".equalsIgnoreCase((String) val);
				} else if (val instanceof Boolean) {
					return Boolean.TRUE.equals(val);
				}
			}
		}
		return isPersonDisability(person);
	}

	private void updateDisabilityLetterMandatoryState() {
		if (tmDocumentUpload == null)
			return;

		boolean isDisabilityYes = isDisabilitySelected();
		for (RowModel row : tmDocumentUpload.getRows()) {
			X_ZZRegistrationDocs doc = getUploadDocument(row);
			if (doc.getName() != null && doc.getName().trim().equalsIgnoreCase("Doctor - Disability Letter")) {
				doc.setIsMandatory(isDisabilityYes);
			}
		}
		BindUtils.postNotifyChange(null, null, tmDocumentUpload, "rows");
	}

	private void populateDisabilityFromPerson() {
		if (disabilityCol == null || tmGeneralDetail == null || tmGeneralDetail.getRow() == null) {
			return;
		}
		CellModel cell = tmGeneralDetail.getRow().get(disabilityCol);
		if (cell instanceof ListCellModel) {
			@SuppressWarnings("unchecked")
			ListCellModel<ValueNamePair> listCell = (ListCellModel<ValueNamePair>) cell;
			boolean hasDisability = isPersonDisability(person);
			String targetVal = hasDisability ? "Y" : "N";
			listCell.setValue(targetVal);
			if (listCell.getDataProvider() != null) {
				for (ValueNamePair item : listCell.getDataProvider()) {
					if (targetVal.equalsIgnoreCase(item.getValue())) {
						listCell.getModel().clearSelection();
						listCell.getModel().addToSelection(item);
						break;
					}
				}
			}
			BindUtils.postNotifyChange(null, null, listCell, "selectedItem");
			BindUtils.postNotifyChange(null, null, listCell, "value");
		} else if (cell != null) {
			boolean hasDisability = isPersonDisability(person);
			ValueNamePair pair = hasDisability ? new ValueNamePair("Y", "Yes") : new ValueNamePair("N", "No");
			cell.setValue(pair);
			BindUtils.postNotifyChange(null, null, cell, "value");
		}
		updateDisabilityLetterMandatoryState();
	}

	private List<X_ZZRegistrationDocs> loadRegistrationDocumentDefinitions(int programmeMasterId, boolean includeSharedDocuments) {
		if (programmeMasterId <= 0 && !includeSharedDocuments)
			return new ArrayList<>();

		String programmeFilter;
		if (programmeMasterId > 0 && includeSharedDocuments) {
			programmeFilter = "(" + X_ZZRegistrationDocs.COLUMNNAME_ZZ_Program_Master_Data_ID + " = ? OR "
					+ X_ZZRegistrationDocs.COLUMNNAME_ZZ_Program_Master_Data_ID + " IS NULL)";
		} else if (programmeMasterId > 0) {
			programmeFilter = X_ZZRegistrationDocs.COLUMNNAME_ZZ_Program_Master_Data_ID + " = ?";
		} else {
			programmeFilter = X_ZZRegistrationDocs.COLUMNNAME_ZZ_Program_Master_Data_ID + " IS NULL";
		}

		String sql = "SELECT * FROM " + X_ZZRegistrationDocs.Table_Name
				+ " WHERE " + programmeFilter + " AND " + X_ZZRegistrationDocs.COLUMNNAME_IsActive + " = 'Y' "
				+ "ORDER BY " + X_ZZRegistrationDocs.COLUMNNAME_Name + ", "
				+ X_ZZRegistrationDocs.COLUMNNAME_ZZRegistrationDocs_ID;

		Map<String, X_ZZRegistrationDocs> uniqueDocuments = new LinkedHashMap<>();
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			if (programmeMasterId > 0) {
				pstmt.setInt(1, programmeMasterId);
			}
			rs = pstmt.executeQuery();
			while (rs.next()) {
				X_ZZRegistrationDocs candidate = new X_ZZRegistrationDocs(Env.getCtx(), rs, null);
				String name = candidate.getName();
				String documentKey = name == null || name.isBlank()
						? "#" + candidate.getZZRegistrationDocs_ID()
						: name.trim().toLowerCase(Locale.ROOT);
				X_ZZRegistrationDocs current = uniqueDocuments.get(documentKey);
				if (current == null || (candidate.isMandatory() && !current.isMandatory())) {
					uniqueDocuments.put(documentKey, candidate);
				}
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, "Failed to load registration documents for programme master data " + programmeMasterId, e);
		} finally {
			DB.close(rs, pstmt);
		}
		return new ArrayList<>(uniqueDocuments.values());
	}
	private void safeSetPOValue(PO po, String columnName, Object value) {
		if (po == null || columnName == null || value == null) {
			return;
		}
		int colIndex = po.get_ColumnIndex(columnName);
		if (colIndex < 0) {
			return;
		}
		if (!po.is_new()) {
			MTable table = MTable.get(Env.getCtx(), po.get_TableName());
			MColumn column = table != null ? table.getColumn(columnName) : null;
			if (column != null && !column.isUpdateable()) {
				return;
			}
			Object currentVal = po.get_Value(colIndex);
			if (currentVal instanceof Number && value instanceof Number) {
				if (((Number) currentVal).longValue() == ((Number) value).longValue()) {
					return;
				}
			} else if (String.valueOf(currentVal).trim().equalsIgnoreCase(String.valueOf(value).trim())) {
				return;
			}
		}
		po.set_ValueOfColumn(columnName, value);
	}

	private String resolveProgramType(String interventionType) {
		if (interventionType == null || interventionType.isBlank()) {
			return null;
		}
		String s = interventionType.trim();
		if ("Learnerships".equalsIgnoreCase(s) || "Learnership".equalsIgnoreCase(s)) {
			return X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_Learnership;
		} else if ("QCTO Learnerships".equalsIgnoreCase(s) || "QCTO Learnership".equalsIgnoreCase(s)) {
			return X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOLearnership;
		} else if ("QCTO Artisans".equalsIgnoreCase(s) || "Artisans".equalsIgnoreCase(s)) {
			return X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOArtisans;
		} else if ("QCTO Skills Programme".equalsIgnoreCase(s) || "QCTO Skills Programmes".equalsIgnoreCase(s)) {
			return X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOSkillsProgramme;
		} else if ("Skills Programme".equalsIgnoreCase(s) || "Skills Programmes".equalsIgnoreCase(s)) {
			return X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_SkillsProgramme;
		}
		return null;
	}

	private boolean isValidProgramType(String type) {
		if (type == null || type.isBlank()) {
			return false;
		}
		return X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_Learnership.equals(type)
				|| X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOArtisans.equals(type)
				|| X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOLearnership.equals(type)
				|| X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOSkillsProgramme.equals(type)
				|| X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_SkillsProgramme.equals(type);
	}

	private void saveRegistrationRecord(String trxName, int learnerId, X_ZZLearnerDGProgramme draft) {
		if (tmRegistration == null || tmRegistration.getRow() == null) {
			throw new AdempiereException("The registration details are unavailable.");
		}

		int pmdId = selectedDGProgramme != null ? selectedDGProgramme.getZZ_Program_Master_Data_ID() : 0;
		X_ZZLearnerDGProgramme dg = draft != null ? draft : new X_ZZLearnerDGProgramme(Env.getCtx(), 0, trxName);

		if (dg.is_new()) {
			dg.setZZLearner_ID(learnerId);
			if (pmdId > 0) {
				dg.setZZ_Program_Master_Data_ID(pmdId);
				dg.setZZ_DGProgram_ID(pmdId);
			}
		} else {
			if (dg.getZZLearner_ID() != learnerId) {
				safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_ZZLearner_ID, learnerId);
			}
			if (pmdId > 0) {
				if (dg.getZZ_Program_Master_Data_ID() != pmdId) {
					safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Program_Master_Data_ID, pmdId);
				}
				if (dg.getZZ_DGProgram_ID() != pmdId) {
					safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_DGProgram_ID, pmdId);
				}
			}
		}

		RowModel row = tmRegistration.getRow();
		int regQualId = 0;
		boolean institutionQualificationInRow = false;
		for (Map.Entry<ColumnModel, CellModel> entry : row.entrySet()) {
			if (I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID.equals(entry.getKey().getDaoPropertyName())) {
				institutionQualificationInRow = true;
				regQualId = extractId(entry.getValue() != null ? entry.getValue().getValue() : null);
				break;
			}
		}
		if (!institutionQualificationInRow && regQualification != null) {
			regQualId = regQualification.get_ID();
		}
		if (!institutionQualificationInRow && regQualId <= 0
				&& dg.get_ColumnIndex(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID) >= 0) {
			regQualId = dg.get_ValueAsInt(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID);
		}
		boolean hasInstitutionQualification = regQualId > 0;

		int agentSkillsProgId = 0;

		for (Map.Entry<ColumnModel, CellModel> entry : row.entrySet()) {
			ColumnModel col = entry.getKey();
			CellModel cell = entry.getValue();
			String prop = col.getDaoPropertyName();
			if (prop == null) continue;
			Object val = cell != null ? cell.getValue() : null;

			if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZAgreementReferenceNumber.equals(prop)) {
				dg.setZZAgreementReferenceNumber(extractString(val));
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate.equals(prop)) {
				Timestamp ts = extractTimestamp(cell, val);
				if (ts != null) dg.setZZCommencementDate(ts);
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate.equals(prop)) {
				Timestamp ts = extractTimestamp(cell, val);
				if (ts != null) dg.setZZCompletionDate(ts);
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZContractNumber.equals(prop)) {
				dg.setZZContractNumber(extractString(val));
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZStudentNumber.equals(prop)) {
				dg.setZZStudentNumber(extractString(val));
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID.equals(prop)) {
				int id = extractId(val);
				dg.setZZ_SDP_ID(id > 0 ? id : 0);
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZLeadSDProviderLevy.equals(prop)) {
				dg.setZZLeadSDProviderLevy(extractString(val));
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZLeadSDProviderContact_ID.equals(prop)) {
				int id = extractId(val);
				if (id > 0) dg.setZZLeadSDProviderContact_ID(id);
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondarySDProvider_ID.equals(prop)) {
				dg.setZZSecondarySDProvider_ID(extractId(val));
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondarySDProviderLevy.equals(prop)) {
				dg.setZZSecondarySDProviderLevy(extractString(val));
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondarySDProviderContact_ID.equals(prop)) {
				dg.setZZSecondarySDProviderContact_ID(extractId(val));
			} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Institution_ID.equals(prop)) {
				int id = extractId(val);
				dg.setZZ_Institution_ID(id);
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID.equals(prop)) {
				int id = extractId(val);
				dg.setZZ_Employer_ID(id > 0 ? id : 0);
			} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_ProgrammeDescription.equals(prop)) {
				dg.setZZ_ProgrammeDescription(extractString(val));
			} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_ServiceProvider.equals(prop)) {
				dg.setZZ_ServiceProvider(extractString(val));
			} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_RegNo.equals(prop)) {
				dg.setZZ_SP_RegNo(extractString(val));
			} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_ContactPerson.equals(prop)) {
				dg.setZZ_SP_ContactPerson(extractString(val));
			} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_ContactNo.equals(prop)) {
				String s = extractString(val);
				if (s != null && !s.isBlank()) {
					String digits = s.replaceAll("[^0-9.-]", "");
					dg.setZZ_SP_ContactNo(digits.isBlank() ? null : new BigDecimal(digits));
				} else {
					dg.setZZ_SP_ContactNo(null);
				}
			} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SP_Email.equals(prop)) {
				dg.setZZ_SP_Email(extractString(val));
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZWALevy.equals(prop)) {
				dg.setZZWALevy(extractString(val));
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZWAContact_ID.equals(prop)) {
				int id = extractId(val);
				if (id > 0) dg.setZZWAContact_ID(id);
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondaryWA_ID.equals(prop)) {
				dg.setZZSecondaryWA_ID(extractId(val));
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondaryWALevy.equals(prop)) {
				dg.setZZSecondaryWALevy(extractString(val));
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZSecondaryWAContact_ID.equals(prop)) {
				dg.setZZSecondaryWAContact_ID(extractId(val));
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZFundingType.equals(prop)) {
				String ft = extractString(val);
				if (ft != null && !ft.isBlank()) dg.setZZFundingType(ft);
			} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Funding_Year.equals(prop)) {
				String fy = extractString(val);
				if (fy != null && !fy.isBlank()) {
					if (dg.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Funding_Year) >= 0) {
						dg.setZZ_Funding_Year(fy);
					}
				} else if (dg.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Funding_Year) >= 0) {
					dg.setZZ_Funding_Year(null);
				}
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZFinancialYear_ID.equals(prop)) {
				int id = extractId(val);
				if (id > 0) dg.setZZFinancialYear_ID(id);
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZEmployedBeforeAgreement.equals(prop)
					|| "ZZLearnerEmployed".equals(prop)) {
				String emp = extractString(val);
				boolean empBool = "Y".equalsIgnoreCase(emp) || "Yes".equalsIgnoreCase(emp) || Boolean.TRUE.equals(val);
				if (dg.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZEmployedBeforeAgreement) >= 0) {
					dg.setZZEmployedBeforeAgreement(empBool);
				}
				if (dg.get_ColumnIndex("ZZLearnerEmployed") >= 0) {
					safeSetPOValue(dg, "ZZLearnerEmployed", empBool ? "Y" : "N");
				}
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZPastWorkplaceAgreement.equals(prop)
					|| "ZZPreviousEmployed".equals(prop)) {
				String past = extractString(val);
				boolean pastBool = "Y".equalsIgnoreCase(past) || "Yes".equalsIgnoreCase(past) || Boolean.TRUE.equals(val);
				if (dg.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZPastWorkplaceAgreement) >= 0) {
					dg.setZZPastWorkplaceAgreement(pastBool);
				}
				if (dg.get_ColumnIndex("ZZPreviousEmployed") >= 0) {
					safeSetPOValue(dg, "ZZPreviousEmployed", pastBool ? "Y" : "N");
				}
			} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_IsContractSpecificToPeriod.equals(prop)) {
				if (dg.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_IsContractSpecificToPeriod) >= 0) {
					dg.setZZ_IsContractSpecificToPeriod(extractBoolean(val));
				}
			} else if (I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_HasContractCopy.equals(prop)) {
				if (dg.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_HasContractCopy) >= 0) {
					dg.setZZ_HasContractCopy(extractBoolean(val));
				}
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactPerson.equals(prop)) {
				String person = extractString(val);
				if (dg.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactPerson) >= 0) {
					safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactPerson, person);
				}
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactNo.equals(prop)) {
				String number = extractString(val);
				if (dg.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactNo) >= 0) {
					safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactNo, number);
				}
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactEmail.equals(prop)) {
				String email = extractString(val);
				if (dg.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactEmail) >= 0) {
					safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactEmail, email);
				}
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactPerson.equals(prop)) {
				String altPerson = extractString(val);
				if (dg.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactPerson) >= 0) {
					safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactPerson, altPerson);
				}
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactNumber.equals(prop)) {
				String altNum = extractString(val);
				if (dg.get_ColumnIndex(X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactNumber) >= 0) {
					safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_AltContactNumber, altNum);
				}
			} else if (I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID.equals(prop)) {
				int id = extractId(val);
				if (id > 0 && dg.get_ColumnIndex(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID) >= 0) {
					safeSetPOValue(dg, I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID, id);
				}
			} else if (I_ZZQualification.COLUMNNAME_ZZQualification_ID.equals(prop)) {
				int id = extractId(val);
				if (id > 0 && dg.get_ColumnIndex(I_ZZQualification.COLUMNNAME_ZZQualification_ID) >= 0) {
					safeSetPOValue(dg, I_ZZQualification.COLUMNNAME_ZZQualification_ID, id);
				}
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_zzlearnerprogram_id.equals(prop)) {
				int id = extractId(val);
				if (id > 0) {
					dg.setzzlearnerprogram_id(String.valueOf(id));
				}
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Agent_ID.equals(prop)) {
				int id = extractId(val);
				dg.setZZ_Agent_ID(id > 0 ? id : 0);
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SETA_Master_ID.equals(prop)) {
				int id = extractId(val);
				dg.setZZ_SETA_Master_ID(id > 0 ? id : 0);
			} else if (I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgramme_ID.equals(prop)) {
				int id = extractId(val);
				if (id > 0) {
					agentSkillsProgId = id;
					if (dg.get_ColumnIndex(I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgramme_ID) >= 0) {
						safeSetPOValue(dg, I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgramme_ID, id);
					}
					// zzlearnerprogram_id is IsUpdateable='N' in AD_Column, so call setter (set_ValueNoCheck) like ZZProgramCode/Title
					dg.setzzlearnerprogram_id(String.valueOf(id));
					X_ZZSkillsProgramme sp = new X_ZZSkillsProgramme(Env.getCtx(), id, null);
					if (sp.get_ID() > 0) {
						if (sp.getZZSkillsProgrammeCode() != null && !sp.getZZSkillsProgrammeCode().isBlank()) {
							dg.setZZProgramCode(sp.getZZSkillsProgrammeCode());
							if (dg.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Skill_Intervation_Code) >= 0) {
								dg.setZZ_Skill_Intervation_Code(sp.getZZSkillsProgrammeCode());
							}
						}
						if (sp.getZZSkillsProgrammeTitle() != null && !sp.getZZSkillsProgrammeTitle().isBlank()) {
							dg.setZZProgramTitle(sp.getZZSkillsProgrammeTitle());
							if (dg.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Skill_Program_Title) >= 0) {
								dg.setZZ_Skill_Program_Title(sp.getZZSkillsProgrammeTitle());
							}
						}
					}
				}
			} else if (X_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramType.equals(prop)
					|| "ZZ_Agent_Programme_Type".equals(prop)) {
				String pt = extractString(val);
				if (pt != null && !pt.isBlank()) {
					if (dg.get_ColumnIndex("ZZ_Agent_Programme_Type") >= 0) {
						safeSetPOValue(dg, "ZZ_Agent_Programme_Type", pt);
					}
					if (isValidProgramType(pt)) {
						dg.setZZProgramType(pt);
					} else {
						boolean inRef = false;
						try {
							MColumn c = MTable.get(Env.getCtx(), X_ZZLearnerDGProgramme.Table_Name)
									.getColumn(X_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramType);
							if (c != null && c.getAD_Reference_Value_ID() > 0) {
								ValueNamePair[] list = MRefList.getList(Env.getCtx(), c.getAD_Reference_Value_ID(), false);
								if (list != null) {
									for (ValueNamePair pair : list) {
										if (pt.equalsIgnoreCase(pair.getValue()) || pt.equalsIgnoreCase(pair.getName())) {
											inRef = true;
											dg.setZZProgramType(pair.getValue());
											break;
										}
									}
								}
							}
						} catch (Exception ignored) {
						}
						if (!inRef) {
							dg.setZZProgramType(X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_SkillsProgramme);
						}
					}
				}
			}
		}

		if (isInstitutionProgram(selectedDGProgramme)) {
			dg.setZZ_Employer_ID(0);
		} else {
			dg.setZZ_Institution_ID(0);
		}

		if (!isContractSpecificToPeriod(selectedDGProgramme)
				&& dg.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_IsContractSpecificToPeriod) >= 0) {
			dg.setZZ_IsContractSpecificToPeriod(false);
		}
		if (!isHasContractCopy(selectedDGProgramme)
				&& dg.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_HasContractCopy) >= 0) {
			dg.setZZ_HasContractCopy(false);
		}

		// When Initial Intervention Qualification is set in Phase 1, set Program ID, Program code, Program Title
		if (selectedQualification != null && agentSkillsProgId <= 0) {
			if (!hasInstitutionQualification) {
				String progType = resolveProgramType(selectedInterventionType);
				if (progType != null && !progType.isBlank()) {
					dg.setZZProgramType(progType);
				}
			}

			// 2. Program ID
			int qualProgId = selectedQualification.get_ID();
			if (qualProgId > 0) {
				safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_zzlearnerprogram_id, String.valueOf(qualProgId));
			}

			// 3. Program Code
			InterventionConfig config = getInterventionConfig(selectedInterventionType);
			String progCode = null;
			if (config != null && config.programmeCodeColumn != null) {
				Object c = selectedQualification.get_Value(config.programmeCodeColumn);
				if (c != null) {
					progCode = c.toString().trim();
				}
			}
			if (progCode == null || progCode.isBlank()) {
				if (selectedQualification.get_ColumnIndex("Value") >= 0) {
					progCode = selectedQualification.get_ValueAsString("Value");
				}
			}
			if (progCode != null && !progCode.isBlank()) {
				safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramCode, progCode);
			}

			// 4. Program Title
			String progTitle = null;
			if (config != null && config.programmeTitleColumn != null) {
				Object t = selectedQualification.get_Value(config.programmeTitleColumn);
				if (t != null) {
					progTitle = t.toString().trim();
				}
			}
			if (progTitle == null || progTitle.isBlank()) {
				if (selectedQualification.get_ColumnIndex("Name") >= 0) {
					progTitle = selectedQualification.get_ValueAsString("Name");
				} else if (selectedQualification.get_ColumnIndex("Description") >= 0) {
					progTitle = selectedQualification.get_ValueAsString("Description");
				} else if (selectedQualificationTitle != null && !selectedQualificationTitle.isBlank()) {
					progTitle = selectedQualificationTitle;
				}
			}
			if (progTitle != null && !progTitle.isBlank()) {
				safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramTitle, progTitle);
			}
		}

		if (hasInstitutionQualification) {
			if (dg.get_ColumnIndex(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID) >= 0) {
				safeSetPOValue(dg, I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID, regQualId);
			}

			// If no initial qualification was set in Phase 1, also populate Program Code, Title and Program ID from ZZ_Institution_Qualifications
			if (selectedQualification == null) {
				X_ZZ_Institution_Qualifications q = regQualification;
				if (q == null) {
					try {
						q = new X_ZZ_Institution_Qualifications(Env.getCtx(), regQualId, null);
					} catch (Exception ignored) {
					}
				}
				if (q != null && q.get_ID() > 0) {
					String saqaCode = q.getSaqa_Code();
					if (saqaCode != null && !saqaCode.isBlank() && (dg.getZZProgramCode() == null || dg.getZZProgramCode().isBlank())) {
						safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramCode, saqaCode);
					}

					String saqaTitle = q.getName();
					if (saqaTitle != null && !saqaTitle.isBlank() && (dg.getZZProgramTitle() == null || dg.getZZProgramTitle().isBlank())) {
						safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramTitle, saqaTitle);
					}

					if (dg.getzzlearnerprogram_id() == null || dg.getzzlearnerprogram_id().isBlank()) {
						safeSetPOValue(dg, X_ZZLearnerDGProgramme.COLUMNNAME_zzlearnerprogram_id, String.valueOf(regQualId));
					}
				}
			}
		}
		if (selectedDGProgramme != null) {
			// If DG Program is only present, DG Program ID is saved in ZZ_DGProgram_ID column (and ZZ_Program_Master_Data_ID)
			if (pmdId > 0) {
				if (dg.is_new()) {
					dg.setZZ_DGProgram_ID(pmdId);
					dg.setZZ_Program_Master_Data_ID(pmdId);
				} else {
					if (dg.getZZ_DGProgram_ID() != pmdId) {
						safeSetPOValue(dg, "ZZ_DGProgram_ID", pmdId);
					}
					if (dg.getZZ_Program_Master_Data_ID() != pmdId) {
						safeSetPOValue(dg, "ZZ_Program_Master_Data_ID", pmdId);
					}
				}
			}
			if (selectedDGProgrammeTitle != null && !selectedDGProgrammeTitle.isBlank()) {
				if (dg.getZZProgramTitle() == null || dg.getZZProgramTitle().isBlank()) {
					safeSetPOValue(dg, "ZZProgramTitle", selectedDGProgrammeTitle);
				}
			}
		}

		if (hasInstitutionQualification) {
			if (dg.getZZProgramType() != null) {
				dg.setZZProgramType(null);
			}
		} else {
			String currentProgType = dg.getZZProgramType();
			if (currentProgType == null || currentProgType.isBlank()) {
				String validProgType = resolveProgramType(selectedInterventionType);
				if (validProgType == null || validProgType.isBlank()) {
					validProgType = X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOSkillsProgramme;
				}
				dg.setZZProgramType(validProgType);
			}
		}
		if (dg.get_ColumnIndex("ZZQCTO") >= 0) {
			String pt = dg.getZZProgramType();
			dg.setZZQCTO(pt != null && pt.startsWith("QCTO"));
		}

		BigDecimal fixedDuration = getFixedDurationMonths(selectedDGProgramme);
		if (fixedDuration != null && dg.getZZCommencementDate() != null) {
			dg.setZZCompletionDate(computeCompletionDate(
					dg.getZZCommencementDate().toLocalDateTime().toLocalDate(), fixedDuration));
		}

		dg.setZZ_DocStatus(isSubmitting()
				? X_ZZLearnerDGProgramme.ZZ_DOCSTATUS_Created
				: X_ZZLearnerDGProgramme.ZZ_DOCSTATUS_Draft);
		X_ZZ_Program_Master_Data dgProgram = selectedDGProgramme;
		if (dgProgram == null && dg.getZZ_Program_Master_Data_ID() > 0) {
			dgProgram = new X_ZZ_Program_Master_Data(Env.getCtx(), dg.getZZ_Program_Master_Data_ID(), trxName);
		}
		// MQA-420: Re-change in requirement to start the workflow from Created status instead of
		// Register status when submitting the registration for MQA and SETA programs. Hence
		// commented the below code.
		// if (isSubmitting() && isSruTvetSupportProgram(dgProgram)) {
		// dg.setZZ_DocAction(X_ZZ_Program_Master_Data.ZZ_DOCACTION_Register);
		// }
		if (dg.get_ColumnIndex("ZZ_IsDisability") >= 0) {
			safeSetPOValue(dg, "ZZ_IsDisability", isDisabilitySelected());
		}
		dg.saveEx(trxName);
		draftRegistration = dg;

		if (targetChildPo != null && targetChildPo.get_ID() > 0) {
			try {
				if (dg.getZZCommencementDate() != null && targetChildPo.get_ColumnIndex("ZZCommencementDate") >= 0) {
					targetChildPo.set_ValueOfColumn("ZZCommencementDate", dg.getZZCommencementDate());
				}
				if (dg.getZZCompletionDate() != null) {
					if (targetChildPo.get_ColumnIndex("ZZCompletionDate") >= 0) {
						targetChildPo.set_ValueOfColumn("ZZCompletionDate", dg.getZZCompletionDate());
					}
					if (targetChildPo.get_ColumnIndex("ZZEstimateCompletionDate") >= 0) {
						targetChildPo.set_ValueOfColumn("ZZEstimateCompletionDate", dg.getZZCompletionDate());
					}
				}
				if (targetChildPo.get_ColumnIndex("ZZSkillsProgramme_ID") >= 0) {
					int spId = agentSkillsProgId > 0 ? agentSkillsProgId : dg.get_ValueAsInt("ZZSkillsProgramme_ID");
					if (spId > 0) {
						targetChildPo.set_ValueOfColumn("ZZSkillsProgramme_ID", spId);
					}
				}
				targetChildPo.saveEx(trxName);
			} catch (Exception ignored) {
			}
		}

		saveRegistrationDocuments(dg, trxName);
	}

	private int getLearnerInfoViewRecordId(PO target, String trxName) {
		if (target == null) {
			return 0;
		}
		String uuid = target.get_UUID();
		int targetId = target.get_ID();
		if (Util.isEmpty(uuid) && targetId <= 0) {
			return 0;
		}

		// Try ZZ_LearnerInfo_V first
		if (!Util.isEmpty(uuid)) {
			int id = DB.getSQLValue(trxName,
					"SELECT zz_learnerinfo_v_id FROM zz_learnerinfo_v WHERE zz_learnerinfo_v_uu = ? ORDER BY zz_learnerinfo_v_id DESC",
					uuid);
			if (id > 0) {
				return id;
			}
		}
		if (targetId > 0) {
			int id = DB.getSQLValue(trxName,
					"SELECT zz_learnerinfo_v_id FROM zz_learnerinfo_v WHERE zzlearnerdgprogramme_id = ? ORDER BY zz_learnerinfo_v_id DESC",
					targetId);
			if (id > 0) {
				return id;
			}
		}

		// Fallback to zz_learnerinfo_t_v if table was created with new name
		if (!Util.isEmpty(uuid)) {
			int id = DB.getSQLValue(trxName,
					"SELECT zz_learnerinfo_t_v_id FROM zz_learnerinfo_t_v WHERE zz_learnerinfo_t_v_uu = ? ORDER BY zz_learnerinfo_t_v_id DESC",
					uuid);
			if (id > 0) {
				return id;
			}
		}
		if (targetId > 0) {
			int id = DB.getSQLValue(trxName,
					"SELECT zz_learnerinfo_t_v_id FROM zz_learnerinfo_t_v WHERE zzlearnerdgprogramme_id = ? ORDER BY zz_learnerinfo_t_v_id DESC",
					targetId);
			if (id > 0) {
				return id;
			}
		}

		return 0;
	}

	private void saveRegistrationDocuments(PO target, String trxName) {
		if (tmDocumentUpload == null || target == null || target.get_ID() <= 0)
			return;

		int viewTableId = MTable.getTable_ID("ZZ_LearnerInfo_V");
		if (viewTableId <= 0) {
			viewTableId = MTable.getTable_ID("ZZ_LearnerInfo_T_V");
		}
		int viewRecordId = (viewTableId > 0) ? getLearnerInfoViewRecordId(target, trxName) : 0;
		String recordUU = target.get_UUID();

		for (RowModel row : tmDocumentUpload.getRows()) {
			UploadCellModel cell = (UploadCellModel) row.get(documentUploadCol);
			String docTitle = getUploadDocument(row).getName();
			byte[] bytes = cell.getBytes();
			String fileName = cell.getFileName();
			if (bytes != null && bytes.length > 0 && fileName != null && !fileName.isBlank()) {
				boolean uploadedInView = false;
				// First try to upload in ZZ_LearnerInfo_V
				if (viewTableId > 0 && viewRecordId > 0) {
					try {
						addOrReplaceAttachmentEntry(
								viewTableId, viewRecordId, recordUU, fileName, bytes, docTitle, trxName);
						uploadedInView = true;
						log.info("Document '" + docTitle + "' uploaded to ZZ_LearnerInfo_V (ID=" + viewRecordId + ", UU=" + recordUU + ")");
					} catch (Exception e) {
						log.log(Level.WARNING, "Failed to upload to ZZ_LearnerInfo_V, falling back to " + target.get_TableName(), e);
					}
				}
				// If not able to upload in ZZ_LearnerInfo_V, upload in ZZLearnerDGProgramme
				if (!uploadedInView) {
					addOrReplaceAttachmentEntry(
							target.get_Table_ID(), target.get_ID(), recordUU, fileName, bytes, docTitle, trxName);
					log.info("Document '" + docTitle + "' uploaded to " + target.get_TableName() + " (ID=" + target.get_ID() + ", UU=" + recordUU + ")");
				}
				cell.setBytes(null);
			} else if (fileName == null || fileName.isBlank()) {
				// If removed, clean up both ZZ_LearnerInfo_V and target table
				if (viewTableId > 0 && viewRecordId > 0) {
					try {
						removeAttachmentEntry(viewTableId, viewRecordId, recordUU, docTitle, trxName);
					} catch (Exception ignored) {}
				}
				removeAttachmentEntry(target.get_Table_ID(), target.get_ID(), recordUU, docTitle, trxName);
			}
		}
	}

	private record AttachmentEntryNames(String normalizedPrefix, String newEntryName) {}

	private AttachmentEntryNames normalizedAttachmentEntryNames(String btText, String fileName) {
		String rawPrefix = btText == null ? "" : btText.trim().replace("/", "");
		String normalizedPrefix = rawPrefix.isEmpty() ? "" : (rawPrefix + ":");
		String newEntryName = normalizedPrefix.isEmpty() ? fileName : (rawPrefix + ": " + fileName);
		return new AttachmentEntryNames(normalizedPrefix, newEntryName);
	}

	private int findAttachmentEntryIndexByPrefix(MAttachment att, String prefix) {
		if (att == null) return -1;
		String want = prefix == null ? "" : prefix.trim();
		if (!want.isEmpty() && !want.endsWith(":")) want = want + ":";

		for (int i = 0, n = att.getEntryCount(); i < n; i++) {
			String name = att.getEntryName(i) == null ? "" : att.getEntryName(i);
			String normalized = name.replaceFirst("^([^:]+):\\s*", "$1:");
			normalized = normalized.replace("/", "");
			if (normalized.startsWith(want)) {
				return i;
			}
		}
		return -1;
	}

	private void addOrReplaceAttachmentEntry(
			int tableId, int recordId, String recordUU, String fileName, byte[] bytes, String btText, String trxName) {
		if (tableId <= 0 || (recordId <= 0 && Util.isEmpty(recordUU)))
			throw new IllegalArgumentException("Invalid table or record identifier");
		if (bytes == null || bytes.length == 0)
			throw new IllegalArgumentException("Empty attachment data");

		AttachmentEntryNames entryNames = normalizedAttachmentEntryNames(btText, fileName);

		MAttachment att = MAttachment.get(Env.getCtx(), tableId, recordId, recordUU, trxName);
		if (att == null) {
			att = new MAttachment(Env.getCtx(), tableId, recordId, recordUU, trxName);
		}
		if (!Util.isEmpty(recordUU) && Util.isEmpty(att.getRecord_UU())) {
			att.setRecord_UU(recordUU);
		}

		int idx = findAttachmentEntryIndexByPrefix(att, entryNames.normalizedPrefix);
		if (idx >= 0) {
			String currentName = att.getEntryName(idx) == null ? "" : att.getEntryName(idx);
			if (currentName.equals(entryNames.newEntryName)) {
				att.updateEntry(idx, bytes);
			} else {
				att.deleteEntry(idx);
				att.addEntry(entryNames.newEntryName, bytes);
			}
		} else {
			att.addEntry(entryNames.newEntryName, bytes);
		}
		att.saveEx(trxName);
	}

	private void removeAttachmentEntry(
			int tableId, int recordId, String recordUU, String btText, String trxName) {
		if (tableId <= 0 || (recordId <= 0 && Util.isEmpty(recordUU)))
			return;

		AttachmentEntryNames entryNames = normalizedAttachmentEntryNames(btText, null);
		MAttachment att = MAttachment.get(Env.getCtx(), tableId, recordId, recordUU, trxName);
		if (att != null) {
			int idx = findAttachmentEntryIndexByPrefix(att, entryNames.normalizedPrefix);
			if (idx >= 0) {
				att.deleteEntry(idx);
				att.saveEx(trxName);
			}
		}
	}

	private String getFileNameFromAttachmentEntries(
			int tableId, int recordId, String recordUU, String btText, String trxName) {
		if (tableId <= 0 || (recordId <= 0 && Util.isEmpty(recordUU))) return null;

		MAttachment att = MAttachment.get(Env.getCtx(), tableId, recordId, recordUU, trxName);
		if (att == null || att.getEntryCount() == 0) return null;

		final String rawPrefix = btText == null ? "" : btText.trim().replace("/", "");
		final String want = rawPrefix.isEmpty() ? "" : (rawPrefix + ":");

		int idx = findAttachmentEntryIndexByPrefix(att, want);
		if (idx < 0 && !Util.isEmpty(btText)) {
			return null;
		} else if (idx < 0) {
			idx = 0;
		}

		String entryName = att.getEntryName(idx) == null ? "" : att.getEntryName(idx);
		String base = entryName.replaceFirst("^([^:]+):\\s*", "");
		return Util.isEmpty(base) ? entryName : base;
	}

	private static JasperReport learnerAgreementReport;

	static synchronized JasperReport getLearnerAgreementReport() throws Exception {
		if (learnerAgreementReport == null) {
			try (InputStream source = LearnerRegistrationVM.class.getResourceAsStream("/za/co/ntier/report/jrxmls/LearnerAgreement.jrxml")) {
				if (source == null) throw new IllegalStateException("Learner Agreement template is missing.");
				learnerAgreementReport = JasperCompileManager.compileReport(source);
			}
		}
		return learnerAgreementReport;
	}

	@Command
	public boolean downloadLearnerAgreement() {
		try {
			if (isTrainingForWorkplaceCoachesProgramme()) {
				Map<String, Object> data = getWorkplaceCoachContractData();
				return savePdfDownload(TrainingForWorkplaceCoachesContractReport.render(data),
						TrainingForWorkplaceCoachesContractReport.getContractFileName(data),
						"Could not generate Training for Workplace Coaches Contract.");
			}

			if (isWorkplaceCoachProgramme()) {
				Map<String, Object> data = getWorkplaceCoachContractData();
				return savePdfDownload(WorkplaceCoachContractReport.render(data),
						WorkplaceCoachContractReport.getContractFileName(data),
						"Could not generate Workplace Coach Contract.");
			}

			if (isMDPProgramme()) {
				Map<String, Object> data = getMDPContractData();
				return savePdfDownload(MDPContractReport.render(data),
						MDPContractReport.getContractFileName(data),
						"Could not generate MDP Contract.");
			}

			if (isEDPProgramme()) {
				Map<String, Object> data = getMDPContractData();
				return savePdfDownload(EDPContractReport.render(data),
						EDPContractReport.getContractFileName(data),
						"Could not generate EDP Contract.");
			}

			if (isLearnerProgrammesAgreement()) {
				if (draftRegistration == null || draftRegistration.get_ID() <= 0) {
					throw new AdempiereException("Please complete the registration details before generating the agreement.");
				}
				Map<String, Object> data = LearnerProgrammesAgreementReport.buildData(draftRegistration, null);
				return savePdfDownload(LearnerProgrammesAgreementReport.render(data),
						LearnerProgrammesAgreementReport.getAgreementFileName(data),
						"Could not generate Learner Programmes Agreement.");
			}

			Map<String, String> agreementData = getLearnerAgreementData();
			Map<String, Object> jasperParams = new HashMap<>();
			jasperParams.put(LearnerAgreementData.PARAMETER, agreementData);
			ClassLoader reportClassLoader = new ClassLoader(LearnerRegistrationVM.class.getClassLoader()) {
				@Override
				public InputStream getResourceAsStream(String name) {
					InputStream is = super.getResourceAsStream(name);
					if (is == null && name != null && name.startsWith("/")) {
						is = super.getResourceAsStream(name.substring(1));
					}
					return is;
				}
			};
			jasperParams.put(JRParameter.REPORT_CLASS_LOADER, reportClassLoader);

			JasperReport jasperReport = getLearnerAgreementReport();

			if (jasperReport != null) {
				JasperPrint print = JasperFillManager.fillReport(jasperReport, jasperParams, new JREmptyDataSource(1));
				byte[] pdfBytes = JasperExportManager.exportReportToPdf(print);
				if (pdfBytes != null && pdfBytes.length > 0) {
					Filedownload.save(pdfBytes, "application/pdf", LearnerAgreementData.getAgreementFileName(agreementData));
					return true;
				}
			}

			MasterUtil.showInfoDialog("Could not generate Learner Agreement.", null);
			return false;
		} catch (Exception e) {
			log.log(Level.WARNING, "Could not download Learner Agreement: " + e.getMessage(), e);
			MasterUtil.showInfoDialog("Could not generate Learner Agreement: " + e.getMessage(), null);
			return false;
		}
	}

	private Map<String, String> getLearnerAgreementData() {
		if (tmRegistration == null || tmRegistration.getRow() == null) {
			throw new AdempiereException("Please complete the registration details before generating the agreement.");
		}
		boolean isLPOps = isLPOpsProgram(selectedDGProgramme);
		InterventionConfig config = isLPOps && enterQualificationRequired ? getInterventionConfig(selectedInterventionType) : null;
		PO qualForAgreement = isLPOps ? selectedQualification : regQualification;
		if (!isLPOps && qualForAgreement == null && tmRegistration != null) {
			Object qualObj = agreementValues(tmRegistration).get(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID);
			if (qualObj instanceof PO) {
				qualForAgreement = (PO) qualObj;
			} else if (qualObj != null) {
				int qualId = 0;
				if (qualObj instanceof Number) {
					qualId = ((Number) qualObj).intValue();
				} else {
					try {
						qualId = Integer.parseInt(qualObj.toString().trim());
					} catch (Exception ignored) {
					}
				}
				if (qualId > 0) {
					try {
						qualForAgreement = new X_ZZ_Institution_Qualifications(Env.getCtx(), qualId, null);
					} catch (Exception ignored) {
					}
				}
			}
		}
		if (!isLPOps && qualForAgreement == null && draftRegistration != null && draftRegistration.get_ID() > 0) {
			int qualId = draftRegistration.get_ColumnIndex(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID) >= 0
					? draftRegistration.get_ValueAsInt(I_ZZ_Institution_Qualifications.COLUMNNAME_ZZ_Institution_Qualifications_ID) : 0;
			if (qualId > 0) {
				try {
					qualForAgreement = new X_ZZ_Institution_Qualifications(Env.getCtx(), qualId, null);
				} catch (Exception ignored) {
				}
			}
		}
		if (!isLPOps && qualForAgreement == null && tmRegistration != null) {
			Object spObj = agreementValues(tmRegistration).get("ZZSkillsProgramme_ID");
			if (spObj instanceof PO) {
				qualForAgreement = (PO) spObj;
			} else if (spObj != null) {
				int spId = extractId(spObj);
				if (spId > 0) {
					try {
						qualForAgreement = new X_ZZSkillsProgramme(Env.getCtx(), spId, null);
					} catch (Exception ignored) {
					}
				}
			}
		}
		if (!isLPOps && qualForAgreement == null && draftRegistration != null && draftRegistration.get_ID() > 0) {
			int spId = resolveSavedSkillsProgrammeId(draftRegistration, targetChildPo);
			if (spId > 0) {
				try {
					qualForAgreement = new X_ZZSkillsProgramme(Env.getCtx(), spId, null);
				} catch (Exception ignored) {
				}
			}
		}
		String progCodeCol = config != null ? config.programmeCodeColumn
				: (qualForAgreement instanceof I_ZZ_Institution_Qualifications
						? I_ZZ_Institution_Qualifications.COLUMNNAME_Saqa_Code
						: (qualForAgreement instanceof X_ZZQualification
								? X_ZZQualification.COLUMNNAME_ZZSaqaQualificationCode
								: (qualForAgreement instanceof X_ZZSkillsProgramme
										? I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgrammeCode : null)));
		String progDispName = config != null ? config.displayName
				: (selectedDGProgramme != null && selectedDGProgramme.getTitle() != null && !selectedDGProgramme.getTitle().isBlank()
						? selectedDGProgramme.getTitle()
						: (qualForAgreement instanceof I_ZZ_Institution_Qualifications
								? (((I_ZZ_Institution_Qualifications) qualForAgreement).getName() != null
										? ((I_ZZ_Institution_Qualifications) qualForAgreement).getName() : "")
								: (qualForAgreement instanceof X_ZZQualification
										? (((X_ZZQualification) qualForAgreement).getName() != null
												? ((X_ZZQualification) qualForAgreement).getName()
												: ((X_ZZQualification) qualForAgreement).getZZSaqaQualificationTitle())
										: (qualForAgreement instanceof X_ZZSkillsProgramme
												? (((X_ZZSkillsProgramme) qualForAgreement).getZZSkillsProgrammeTitle() != null
														? ((X_ZZSkillsProgramme) qualForAgreement).getZZSkillsProgrammeTitle() : "")
												: ""))));
		Map<String, Object> learnerValues = agreementLearnerValues(person,
				tmNames, tmGeneralDetail, tmContactDetail, tmEducationDetail);
		List<String> warnings = new ArrayList<>();
		Map<String, Object> regValues = agreementValues(tmRegistration);
		Map<String, String> data = LearnerAgreementData.buildFromForm(learnerValues,
				agreementValues(tmPhysicalAddress), agreementValues(tmPostalAddress),
				agreementValues(tmParentDetails), agreementValues(tmPostSchoolEducation),
				regValues, qualForAgreement,
				progCodeCol,
				progDispName, isDisabilitySelected(), warnings);
		if (selectedDGProgramme != null) {
			LearnerAgreementData.putProgrammeDefinition(data, enterQualificationRequired,
					selectedInterventionType,
					firstNonEmpty(selectedDGProgramme.getTitle(), selectedDGProgramme.getName()));
		}
		if ((data.get(LearnerAgreementData.EMPLOYER_VALUE) == null
				|| data.get(LearnerAgreementData.EMPLOYER_VALUE).isBlank())
				&& regValues.get("ZZ_EmployerLevyNo") != null) {
			String levyNo = regValues.get("ZZ_EmployerLevyNo").toString().trim();
			if (!levyNo.isBlank()) {
				data.put(LearnerAgreementData.EMPLOYER_VALUE, levyNo);
			}
		}
		LearnerAgreementData.putEmployerFinancialObligation(data, selectedDGProgramme);
		if (!warnings.isEmpty()) {
			MasterUtil.showInfoDialog("Agreement data needs review:\n• " + String.join("\n• ", warnings), null);
		}
		return data;
	}

	static Map<String, Object> agreementLearnerValues(X_ZZPerson person, TableModel... tables) {
		Map<String, Object> values = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		for (TableModel table : tables) {
			values.putAll(agreementValues(table));
		}
		// Highest education has no input in this form. Preserve the stored value only when absent from the UI.
		if (!values.containsKey(X_ZZPerson.COLUMNNAME_ZZ_LI_HighestEducation_ID)
				&& person != null && person.getZZ_LI_HighestEducation_ID() > 0) {
			X_ZZ_LI_HighestEducation highest = (X_ZZ_LI_HighestEducation) person.getZZ_LI_HighestEducation();
			values.put(X_ZZPerson.COLUMNNAME_ZZ_LI_HighestEducation_ID, highest == null ? "" : highest.getName());
		}
		return values;
	}

	/**
	 * Capture selected objects as well as text so report lookups use the current UI
	 * labels.
	 */
	static Map<String, Object> agreementValues(TableModel table) {
		// ColumnModel uses Java bean names (birthday/address1); report keys use database names.
		Map<String, Object> values = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		RowModel row = table == null ? null : table.getRow();
		if (row == null) {
			return values;
		}
		for (ColumnModel column : row.keySet()) {
			CellModel cell = row.get(column);
			if (cell == null || column.getDaoPropertyName() == null) {
				continue;
			}
			Object value;
			if (cell instanceof DateCellModel) {
				value = ((DateCellModel) cell).getTimestamp();
			} else if (cell instanceof ListCellModel) {
				value = ((ListCellModel<?>) cell).getSelectedItem();
			} else if (cell instanceof ValueAdaptCellModel) {
				value = ((ValueAdaptCellModel) cell).getSelectedValue();
			} else {
				value = cell.getValue();
			}
			values.put(column.getDaoPropertyName(), value);
		}
		return values;
	}

	public TableModel getTmParentDetails() {
		return tmParentDetails;
	}

	public TableModel getTmEducationDetail() {
		return tmEducationDetail;
	}

	public TableModel getTmPostSchoolEducation() {
		return tmPostSchoolEducation;
	}

	public TableModel getTmExperientialLearning() {
		return tmExperientialLearning;
	}

	public TableModel getTmContactableReference() {
		return tmContactableReference;
	}

	public TableModel getTmEmploymentHistory() {
		return tmEmploymentHistory;
	}

	public TableModel getTmDocumentUpload() {
		return tmDocumentUpload;
	}

	private List<String> getMissingMandatoryDocuments() {
		List<String> missing = new ArrayList<>();
		if (tmDocumentUpload == null)
			return missing;

		boolean isDisabilityYes = isDisabilitySelected();
		for (RowModel row : tmDocumentUpload.getRows()) {
			X_ZZRegistrationDocs doc = getUploadDocument(row);
			boolean isDocMandatory = doc.isMandatory();
			if (doc.getName() != null && doc.getName().trim().equalsIgnoreCase("Doctor - Disability Letter")) {
				isDocMandatory = isDisabilityYes;
			}
			UploadCellModel cell = (UploadCellModel) row.get(documentUploadCol);
			if (isDocMandatory && !cell.hasBytes() && (cell.getFileName() == null || cell.getFileName().isBlank())) {
				missing.add(doc.getName() != null ? doc.getName() : "Document");
			}
		}
		return missing;
	}

	@Command
	@Override
	public void submitApp() {
		List<String> missingDocs = getMissingMandatoryDocuments();
		if (!missingDocs.isEmpty()) {
			MasterUtil.showInfoDialog("Please upload the following mandatory documents:\n• " + String.join("\n• ", missingDocs), null);
			return;
		}
		super.submitApp();
	}

	@Override
	public boolean isSupportSubmit() {
		return true;
	}

	private boolean savePdfDownload(byte[] pdfBytes, String fileName, String errorMessage) {
		if (pdfBytes != null && pdfBytes.length > 0) {
			Filedownload.save(pdfBytes, "application/pdf", fileName);
			return true;
		}
		MasterUtil.showInfoDialog(errorMessage, null);
		return false;
	}

	private Map<String, Object> getMDPContractData() {
		if (tmRegistration == null || tmRegistration.getRow() == null) {
			throw new AdempiereException("Please complete the registration details before generating the agreement.");
		}

		Map<String, Object> data = new LinkedHashMap<>();
		Map<String, Object> learnerValues = agreementLearnerValues(person,
				tmNames, tmGeneralDetail, tmContactDetail, tmEducationDetail);
		Map<String, Object> physicalValues = agreementValues(tmPhysicalAddress);
		Map<String, Object> regValues = agreementValues(tmRegistration);

		// Learner Name
		String fullName = String.join(" ",
				safeString(learnerValues.get(I_ZZPerson.COLUMNNAME_ZZFirstName)),
				safeString(learnerValues.get(I_ZZPerson.COLUMNNAME_ZZMiddleName)),
				safeString(learnerValues.get(I_ZZPerson.COLUMNNAME_Surname))).replaceAll(" +", " ").trim();
		data.put("EmployeeName", fullName);
		data.put("LearnerName", fullName);
		data.put("LearnerAttention", fullName);

		// Learner ID
		String id = idNumber != null && !idNumber.isBlank() ? idNumber.trim()
				: (person != null && person.getZZ_ID_Passport_No() != null ? person.getZZ_ID_Passport_No().trim() : "");
		data.put("IDNumber", id);
		data.put("LearnerId", id);

		// Learner Address
		String learnerAddress = formatAddressFromMap(physicalValues);
		if (learnerAddress.isBlank() && person != null && person.getZZPhysicalLocation_ID() > 0) {
			learnerAddress = formatLocationAddress(person.getZZPhysicalLocation_ID());
		}
		data.put("LearnerPhysicalAddress", learnerAddress);

		// Learner Email & Phone
		String lEmail = safeString(learnerValues.get(I_ZZPerson.COLUMNNAME_EMail));
		if (lEmail.isBlank() && person != null && person.getEMail() != null) {
			lEmail = person.getEMail();
		}
		data.put("LearnerEmail", lEmail);

		String lPhone = safeString(learnerValues.get(I_ZZPerson.COLUMNNAME_Phone));
		if (lPhone.isBlank() && person != null && person.getPhone() != null) {
			lPhone = person.getPhone();
		}
		data.put("LearnerContact", lPhone);

		// Employer / Institution Details
		int empId = getIntFromMap(regValues, I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID);
		if (empId <= 0 && draftRegistration != null
				&& draftRegistration.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID) >= 0) {
			empId = draftRegistration.get_ValueAsInt(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID);
		}

		int instId = getIntFromMap(regValues, I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Institution_ID);
		if (instId <= 0 && draftRegistration != null
				&& draftRegistration.get_ColumnIndex(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Institution_ID) >= 0) {
			instId = draftRegistration.get_ValueAsInt(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Institution_ID);
		}

		boolean isInst = !isMDPProgramme() && !isWorkplaceCoachProgramme() && !isEDPProgramme()
				&& !isTrainingForWorkplaceCoachesProgramme() && isInstitutionProgram(selectedDGProgramme);
		if (isInst || (empId <= 0 && instId > 0)) {
			String instName = "";
			Object instObj = regValues.get(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Institution_ID);
			if (instObj instanceof I_ZZ_Institution) {
				instName = safeString(((I_ZZ_Institution) instObj).getName());
			} else if (instObj instanceof PO) {
				instName = safeString(((PO) instObj).get_ValueAsString(I_ZZ_Institution.COLUMNNAME_Name));
			} else if (instId > 0) {
				try {
					X_ZZ_Institution inst = new X_ZZ_Institution(Env.getCtx(), instId, null);
					if (inst.get_ID() > 0) {
						instName = safeString(inst.getName());
					}
				} catch (Exception ignored) {
				}
			}

			data.put("CompanyName", instName);
			data.put("EmployerName", instName);
			data.put("SDLNumber", "");
			data.put("EmployerSdl", "");
			data.put("EmployerPhysicalAddress", "");
			data.put("EmployerAttention", "");
			data.put("EmployerEmail", "");
			data.put("EmployerContact", "");
		} else if (empId > 0) {
			MBPartner employer = new MBPartner(Env.getCtx(), empId, null);
			String empName = safeString(employer.getName());
			data.put("CompanyName", empName);
			data.put("EmployerName", empName);

			String sdl = firstNonEmpty(employer.getTaxID(), employer.getValue());
			data.put("SDLNumber", sdl);
			data.put("EmployerSdl", sdl);

			data.put("EmployerPhysicalAddress", formatPartnerLocationAddress(employer));

			String contactPerson = safeString(regValues.get(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactPerson));
			String contactEmail = safeString(regValues.get(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactEmail));
			String contactPhone = safeString(regValues.get(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_EmployerContactNo));

			if (contactEmail.isBlank() || contactPhone.isBlank()) {
				MUser[] contacts = employer.getContacts(false);
				if (contacts != null && contacts.length > 0) {
					MUser best = contacts[0];
					for (MUser u : contacts) {
						if (u.isActive() && u.getEMail() != null && !u.getEMail().isBlank()) {
							best = u;
							break;
						}
					}
					if (contactPerson.isBlank()) contactPerson = best.getName();
					if (contactEmail.isBlank()) contactEmail = safeString(best.getEMail());
					if (contactPhone.isBlank()) contactPhone = firstNonEmpty(best.getPhone(), best.getPhone2());
				}
			}
			data.put("EmployerAttention", contactPerson.isBlank() ? empName : contactPerson);
			data.put("EmployerEmail", contactEmail);
			data.put("EmployerContact", contactPhone);
		} else {
			data.put("CompanyName", "");
			data.put("EmployerName", "");
			data.put("SDLNumber", "");
			data.put("EmployerSdl", "");
			data.put("EmployerPhysicalAddress", "");
			data.put("EmployerAttention", "");
			data.put("EmployerEmail", "");
			data.put("EmployerContact", "");
		}

		// Dates
		Object startObj = regValues.get(I_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate);
		String startDate = formatAgreementDate(startObj);
		data.put("CommencementDate", startDate);
		data.put("AgreementStartDate", startDate);

		Object endObj = regValues.get(I_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate);
		String endDate = formatAgreementDate(endObj);
		data.put("CompletionDate", endDate);
		data.put("ExpectedEndDate", endDate);

		// Financial Year (MDP/EDP always use program definition; others use registration Financial Year, then program definition)
		String finYear = "";
		if (!isMDPProgramme() && !isEDPProgramme()) {
			int fyId = getIntFromMap(regValues, I_ZZLearnerDGProgramme.COLUMNNAME_ZZFinancialYear_ID);
			if (fyId > 0) {
				MYear y = new MYear(Env.getCtx(), fyId, null);
				finYear = safeString(firstNonEmpty(y.getDescription(), y.getFiscalYear()));
			}
		}
		if (finYear.isBlank() && selectedDGProgramme != null && selectedDGProgramme.getC_Year_ID() > 0) {
			MYear y = new MYear(Env.getCtx(), selectedDGProgramme.getC_Year_ID(), null);
			finYear = safeString(firstNonEmpty(y.getDescription(), y.getFiscalYear()));
		}
		if (finYear.isBlank()) {
			finYear = "2026/2027";
		}
		data.put("FinancialYear", finYear);

		return data;
	}

	private Map<String, Object> getWorkplaceCoachContractData() {
		Map<String, Object> data = getMDPContractData();
		String name = safeString(firstNonEmpty(
				safeString(data.get("EmployeeName")),
				safeString(data.get("LearnerName"))));
		data.put("CoachName", name);
		data.put("CoachAttention", name);
		data.put("CoachPhysicalAddress", formatSingleLineAddress(data.get("LearnerPhysicalAddress")));
		data.put("CoachEmail", safeString(data.get("LearnerEmail")));
		data.put("CoachContact", safeString(data.get("LearnerContact")));

		data.put("EmployerPhysicalAddress", formatSingleLineAddress(data.get("EmployerPhysicalAddress")));
		return data;
	}

	private static String formatSingleLineAddress(Object obj) {
		if (obj == null) return "";
		String str = obj.toString().trim();
		return Stream.of(str.split("[\r\n]+"))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.collect(Collectors.joining(", "));
	}

	private static String formatAddressFromMap(Map<String, Object> values) {
		if (values == null || values.isEmpty()) return "";
		return Stream.of(I_C_Location.COLUMNNAME_Address1, I_C_Location.COLUMNNAME_Address2,
				I_C_Location.COLUMNNAME_Address3, I_C_Location.COLUMNNAME_Address4,
				I_C_Location.COLUMNNAME_C_City_ID, I_C_Location.COLUMNNAME_Postal, I_C_Location.COLUMNNAME_C_Region_ID)
				.map(column -> safeString(values.get(column))).filter(value -> !value.isBlank()).collect(Collectors.joining("\n"));
	}

	private static String formatLocationAddress(int locationId) {
		if (locationId <= 0) return "";
		MLocation loc = MLocation.getCopy(Env.getCtx(), locationId, null);
		if (loc == null) return "";
		return Stream.of(loc.getAddress1(), loc.getAddress2(), loc.getAddress3(), loc.getAddress4(),
				loc.getCity(), loc.getPostal(), loc.getRegionName(true))
				.filter(s -> s != null && !s.isBlank())
				.collect(Collectors.joining("\n"));
	}

	private static String formatPartnerLocationAddress(MBPartner partner) {
		if (partner == null) return "";
		MBPartnerLocation bpl = new Query(partner.getCtx(), I_C_BPartner_Location.Table_Name,
				I_C_BPartner_Location.COLUMNNAME_C_BPartner_ID + " = ?", null)
				.setParameters(partner.get_ID())
				.setClient_ID()
				.setOnlyActiveRecords(true)
				.first();
		if (bpl != null && bpl.getC_Location_ID() > 0) {
			return formatLocationAddress(bpl.getC_Location_ID());
		}
		return "";
	}

	private static String formatAgreementDate(Object obj) {
		if (obj == null) return "";
		if (obj instanceof Timestamp) {
			return ((Timestamp) obj).toLocalDateTime().toLocalDate().format(DateTimeFormatter.ofPattern("dd MMMM uuuu", Locale.ENGLISH));
		}
		if (obj instanceof java.util.Date) {
			return new SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH).format((java.util.Date) obj);
		}
		return obj.toString().trim();
	}

	private static int getIntFromMap(Map<String, Object> map, String key) {
		if (map == null) return 0;
		Object val = map.get(key);
		if (val == null) return 0;
		if (val instanceof PO) return ((PO) val).get_ID();
		if (val instanceof Number) return ((Number) val).intValue();
		if (val instanceof ValueNamePair) {
			String s = ((ValueNamePair) val).getValue();
			try { return Integer.parseInt(s); } catch (Exception ignored) {}
		}
		try { return Integer.parseInt(val.toString().trim()); } catch (Exception ignored) {}
		return 0;
	}

	private static String safeString(Object obj) {
		if (obj == null) return "";
		if (obj instanceof ValueNamePair) {
			return safeString(((ValueNamePair) obj).getName());
		}
		return obj.toString().trim();
	}

	private static String firstNonEmpty(String... values) {
		for (String v : values) {
			if (v != null && !v.trim().isEmpty()) {
				return v.trim();
			}
		}
		return "";
	}
}
