package za.co.ntier.webform.sdr.viewmodel;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.stream.Collectors;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.window.Dialog;
import org.apache.commons.lang3.tuple.Triple;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.ValueNamePair;
import org.zkoss.bind.BindUtils;
import org.zkoss.bind.annotation.ExecutionArgParam;
import org.zkoss.bind.annotation.Init;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.SelectEvent;
import org.zkoss.zul.Listbox;
import org.zkoss.zul.Listitem;
import org.zkoss.zul.Window;

import za.co.ntier.api.model.I_ZZAssessorPerson_v;
import za.co.ntier.api.model.I_ZZCompletedAssessments_v;
import za.co.ntier.api.model.I_ZZLearner;
import za.co.ntier.api.model.I_ZZLearnerDGProgramme;
import za.co.ntier.api.model.I_ZZLearnerLearnershipAssessments;
import za.co.ntier.api.model.I_ZZLearnerQCTOArtisansAssessments;
import za.co.ntier.api.model.I_ZZLearnerQCTOSkillsProgrammeAssessments;
import za.co.ntier.api.model.I_ZZLearnerQctoLearnershipAssessments;
import za.co.ntier.api.model.I_ZZLearnerSkillsProgrammeAssessments;
import za.co.ntier.api.model.I_ZZLearner_v;
import za.co.ntier.api.model.I_ZZLearnershipUnitStandard;
import za.co.ntier.api.model.I_ZZLinkAssessorQualification_v;
import za.co.ntier.api.model.I_ZZQctoModule;
import za.co.ntier.api.model.I_ZZQctoSkillsProgrammeModule;
import za.co.ntier.api.model.I_ZZSkillsProgrammeUnitStandard;
import za.co.ntier.api.model.I_ZZUnitStandard;
import za.co.ntier.api.model.I_zzlinkassessorskillsprogramme_v;
import za.co.ntier.api.model.X_ZZAssessorPerson_v;
import za.co.ntier.api.model.X_ZZCompletedAssessments_v;
import za.co.ntier.api.model.X_ZZLearnerDGProgramme;
import za.co.ntier.api.model.X_ZZLearnerLearnershipAssessments;
import za.co.ntier.api.model.X_ZZLearnerQCTOArtisansAssessments;
import za.co.ntier.api.model.X_ZZLearnerQCTOSkillsProgrammeAssessments;
import za.co.ntier.api.model.X_ZZLearnerQctoLearnershipAssessments;
import za.co.ntier.api.model.X_ZZLearnerSkillsProgrammeAssessments;
import za.co.ntier.api.model.X_ZZLearner_v;
import za.co.ntier.api.model.X_ZZLearnership;
import za.co.ntier.api.model.X_ZZLearnershipUnitStandard;
import za.co.ntier.api.model.X_ZZQctoLearnership;
import za.co.ntier.api.model.X_ZZQctoLearnershipModule;
import za.co.ntier.api.model.X_ZZQctoModule;
import za.co.ntier.api.model.X_ZZQctoSkillsProgramme;
import za.co.ntier.api.model.X_ZZSkillsProgramme;
import za.co.ntier.api.model.X_ZZSkillsProgrammeUnitStandard;
import za.co.ntier.api.model.X_ZZUnitStandard;
import za.co.ntier.webform.form.MasterUtil;
import za.co.ntier.webform.form.MenuContextInfo;
import za.co.ntier.webform.form.WebForm;
import za.co.ntier.webform.sdr.component.bean.CellModel;
import za.co.ntier.webform.sdr.component.bean.ColumnModel;
import za.co.ntier.webform.sdr.component.bean.ISaveForm;
import za.co.ntier.webform.sdr.component.bean.RowModel;
import za.co.ntier.webform.sdr.component.bean.RowModel.RowData;
import za.co.ntier.webform.sdr.component.bean.TableModel;
import za.co.ntier.webform.sdr.component.bean.TableModel.ViewType;
import za.co.ntier.webform.sdr.component.bean.cell.CheckboxCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.DateCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.ListCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.ValueAdaptCellModel;
import za.co.ntier.webform.sdr.component.bean.column.CheckboxColumnModel;
import za.co.ntier.webform.sdr.component.bean.column.ListColumnModel;
import za.co.ntier.webform.sdr.component.bean.column.ValueAdaptColumnModel;

public class LearnerAssessmentVM extends StepAppVM{
	private TableModel tmLearnerSelection;
	private TableModel tmLearnerSelectionInfo;
	ValueNamePair selectedIntervention;
	private int adminBpId;
	
	public TableModel getTmLearnerSelectionInfo() {
		return tmLearnerSelectionInfo;
	}

	public void setTmLearnerSelectionInfo(TableModel tmLearnerSelectionInfo) {
		this.tmLearnerSelectionInfo = tmLearnerSelectionInfo;
	}

	public TableModel getTmLearnerSelection() {
		return tmLearnerSelection;
	}

	public void setTmLearnerSelection(TableModel tmLearnerSelection) {
		this.tmLearnerSelection = tmLearnerSelection;
	}

	@Init(superclass = true)
	public void init(@ExecutionArgParam(WebForm.menuContextInfoKey) MenuContextInfo menuContextInfo){
		int loginId = Env.getAD_User_ID(Env.getCtx());
		if (loginId > 0) {
			MUser sdpAdmin = new MUser(Env.getCtx(), loginId, null);
			adminBpId = sdpAdmin.getC_BPartner_ID();
		}
		
		initStep("selectAssessment");
		initLearnerSelection();
		initLearnerSelectionInfo();
		
		if (menuContextInfo != null && menuContextInfo.getRecordID() > 0) {
			int learnerId = menuContextInfo.getRecordID();
			learnerSelected = new X_ZZLearner_v(Env.getCtx(), learnerId, null);
			tmLearnerSelectionInfo.reset(learnerSelected);
			
			// Set the value in the search cell so it visually appears
			if (tmLearnerSelection != null && tmLearnerSelection.getRow() != null) {
				for (ColumnModel col : tmLearnerSelection.getRow().keySet()) {
					if (col instanceof ValueAdaptColumnModel && Boolean.FALSE.equals(col.getShowTitle())) {
						CellModel cell = tmLearnerSelection.getRow().get(col);
						cell.setValue(learnerSelected);
					}
				}
			}
		}
	}
	X_ZZLearner_v learnerSelected;
	
	boolean isInterventionQCTOArtisans() {
		return selectedIntervention != null && "QCTO Artisans".equals(selectedIntervention.getValue());
	}
	
	boolean isInterventionQCTOLearnerships() {
		return selectedIntervention != null && "QCTO Learnerships".equals(selectedIntervention.getValue());
	}
	
	boolean isInterventionQCTOSkills() {
		return selectedIntervention != null && "QCTO Skills Programmes".equals(selectedIntervention.getValue());
	}
	
	
	boolean isInterventionSkillsProgrammes() {
		return selectedIntervention != null && "Skills Programmes".equals(selectedIntervention.getValue());
	}
	boolean isInterventionLearnerships()
	{
		return selectedIntervention != null && "Learnerships".equals(selectedIntervention.getValue());
	}

	private static final List<String> SUPPORTED_INTERVENTIONS = List.of(
			"Learnerships",
			"Skills Programmes",
			"QCTO Learnerships",
			"QCTO Skills Programmes",
			"QCTO Artisans");

	private static final List<String> SUPPORTED_PROGRAM_TYPES = List.of(
			X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_Learnership,
			X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_SkillsProgramme,
			X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOLearnership,
			X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOSkillsProgramme,
			X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOArtisans);

	private String buildSdpLearnerFilter() {
		if (adminBpId <= 0) return "1=0";

		String supportedTypes = SUPPORTED_PROGRAM_TYPES.stream()
				.map(t -> "'" + t + "'")
				.collect(Collectors.joining(", "));

		return String.format(
			I_ZZLearner_v.COLUMNNAME_ZZLearner_ID + " IN (" +
			"SELECT " + I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearner_ID +
			" FROM " + I_ZZLearnerDGProgramme.Table_Name +
			" WHERE " + I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID + " = %d" +
			" AND " + I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_DocStatus + " = '%s'" +
			" AND " + I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramType + " IN (%s)" +
			" AND (" + I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Agent_Programme_Type + " IS NULL OR "
			+ I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Agent_Programme_Type + " <> '%s'))",
			adminBpId, X_ZZLearnerDGProgramme.ZZ_DOCSTATUS_Registered, supportedTypes,
			X_ZZLearnerDGProgramme.ZZ_AGENT_PROGRAMME_TYPE_NonMQASkillsProgramme);
	}

	private String getProgramTypeForIntervention() {
		if (isInterventionQCTOArtisans())
			return X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOArtisans;
		if (isInterventionQCTOLearnerships())
			return X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOLearnership;
		if (isInterventionQCTOSkills())
			return X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_QCTOSkillsProgramme;
		if (isInterventionSkillsProgrammes())
			return X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_SkillsProgramme;
		if (isInterventionLearnerships())
			return X_ZZLearnerDGProgramme.ZZPROGRAMTYPE_Learnership;
		return null;
	}

	private int parseProgramId(String rawId) {
		if (rawId == null || rawId.isBlank()) {
			return 0;
		}
		try {
			return Integer.parseInt(rawId.trim());
		} catch (NumberFormatException e) {
			log.log(Level.WARNING, "Invalid zzlearnerprogram_id: " + rawId, e);
			return 0;
		}
	}

	private int getCurrentDGProgrammeId() {
		return learnerDGProgramme != null ? learnerDGProgramme.getZZLearnerDGProgramme_ID() : 0;
	}

	X_ZZLearnerDGProgramme learnerDGProgramme;
	TableModel tmLearnerDGProgramme;

	X_ZZQctoLearnership qctoArtisans;
	X_ZZQctoLearnership qctoLearnership;
	X_ZZLearnership learnership;
	X_ZZQctoSkillsProgramme qctoSkills;
	
	public void initLearnerSelection(){
		List<ColumnModel> cols = new ArrayList<>();
		
		ValueAdaptColumnModel chooseLearnerCol = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(I_ZZLearner.Table_Name, I_ZZLearner.COLUMNNAME_ZZLearner_ID), 
				null, 
				CellModel.SEARCH_CELL);
		
		chooseLearnerCol.setShowTitle(false);
		cols.add(chooseLearnerCol);
		
		chooseLearnerCol.setEventHandle((event, cellModel) -> {
			InfoPanelPara infoPara = InfoPanelPara.getInstance(I_ZZLearner_v.Table_Name, I_ZZLearner_v.COLUMNNAME_ZZLearner_ID);
			String sdpFilter = buildSdpLearnerFilter();
			if (sdpFilter != null && !sdpFilter.isBlank()) {
				infoPara.setWhereClause(sdpFilter);
			}
			
			showInfoPanel(infoPara, (obj, infoPanel) -> {
				Object [] objs = (Object [])obj;
				int learnerIdSelected = (int)objs[0];
				learnerSelected = new X_ZZLearner_v(Env.getCtx(), learnerIdSelected, null);
				
				tmLearnerSelectionInfo.reset(learnerSelected);
			});
		});
		
		
		List<ValueNamePair> supportedInterventions = MasterUtil.getLkpInterventionList().stream()
				.filter(vnp -> SUPPORTED_INTERVENTIONS.contains(vnp.getValue()))
				.collect(Collectors.toList());

		ListColumnModel<ValueNamePair> interventionListCol = ListCellModel.getListColumnModel(
				Msg.getElement(Env.getCtx(), "ZZInterventionList")
				, null
				, supportedInterventions
				, title -> {return title.getName();}
				, title -> {return title.getValue();}
			);
		interventionListCol.setzClass(ValueNamePair.class).required();
		cols.add(interventionListCol);
		
		ColumnModel actionCol = CellModel.getColModelForGenericCell("", null, CellModel.BUTTON_CELL);
		actionCol.setShowTitle(false);
		cols.add(actionCol);
		
		interventionListCol.setEventHandle((event, cellModel) -> {
			@SuppressWarnings("unchecked")
			SelectEvent<Listitem, ValueNamePair> selectEvent = (SelectEvent<Listitem, ValueNamePair>)event;
			selectedIntervention = selectEvent.getSelectedObjects().iterator().next();
			
			CellModel actionCell = cellModel.getRowModel().get(actionCol);
			actionCol.setTitle(selectedIntervention.getName());
			actionCell.setVisible(true);
			
		});
		
		actionCol.setEventHandle((event, cellModel) -> {
			showInfoPanelForIntervention();
		});
		
		tmLearnerSelection = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearner_v.Table_Name);
		tmLearnerSelection.setViewModel(ViewType.VIEW_FORM);
		tmLearnerSelection.setSclass("srd-LearnerAssessment-selectLearner");
		tmLearnerSelection.init();
		
		tmLearnerSelection.getRow().get(actionCol).setVisible(false);
	}
	
	
	void initLearnerSelectionInfo() {
		List<ColumnModel> cols = new ArrayList<>();
		
		ColumnModel col = CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZLearner_v.Table_Name, I_ZZLearner_v.COLUMNNAME_ZZFirstName)
				, I_ZZLearner_v.COLUMNNAME_ZZFirstName
				);
		cols.add(col);
		
		col = CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZLearner_v.Table_Name, I_ZZLearner_v.COLUMNNAME_Surname)
				, I_ZZLearner_v.COLUMNNAME_Surname
				);
		cols.add(col);
		
		ValueAdaptColumnModel idCol = ValueAdaptCellModel.getValueAdaptColumnModel(
				MasterUtil.getNameOfColTranslated(I_ZZLearner_v.Table_Name, I_ZZLearner_v.COLUMNNAME_ZZ_ID_Passport_No)
				, I_ZZLearner_v.COLUMNNAME_ZZ_ID_Passport_No
				, CellModel.LABEL_CELL
				);
				idCol.setValueFromDaoAdaptHandle(obj -> {
					String idPassport = (String) obj;
					if (idPassport == null || idPassport.isBlank())
					{
						if (learnerSelected != null)
						{
							return learnerSelected.getZZOtherIDNo();
						}
					}
					return idPassport;
				});
		cols.add(idCol);
		
		tmLearnerSelectionInfo = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearner_v.Table_Name);
		tmLearnerSelectionInfo.setViewModel(ViewType.VIEW_GRID);
		tmLearnerSelectionInfo.setSclass("srd-LearnerAssessment-selectLearnerInfo");
		tmLearnerSelectionInfo.init();
	}
	void showInfoPanelForIntervention() {
		if (learnerSelected == null) {
			Dialog.warn(0, "Warning", "Please select a learner first.");
			return;
		}
		String programType = getProgramTypeForIntervention();
		if (programType == null) {
			Dialog.warn(0, "Warning", "Unsupported intervention selected.");
			return;
		}

		StringBuilder whereClause = new StringBuilder()
				.append(I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearner_ID).append(" = ? AND ")
				.append(I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramType).append(" = ? AND ")
				.append(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_DocStatus).append(" = ? AND (")
				.append(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Agent_Programme_Type).append(" IS NULL OR ")
				.append(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Agent_Programme_Type).append(" <> ?)");
		List<Object> params = new ArrayList<>();
		params.add(learnerSelected.getZZLearner_ID());
		params.add(programType);
		params.add(X_ZZLearnerDGProgramme.ZZ_DOCSTATUS_Registered);
		params.add(X_ZZLearnerDGProgramme.ZZ_AGENT_PROGRAMME_TYPE_NonMQASkillsProgramme);

		if (adminBpId > 0) {
			whereClause.append(" AND ").append(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID).append(" = ?");
			params.add(adminBpId);
		}

		List<PO> records = new Query(Env.getCtx(), I_ZZLearnerDGProgramme.Table_Name, whereClause.toString(), null)
				.setParameters(params)
				.setOnlyActiveRecords(true)
				.list();
		if (records == null || records.isEmpty()) {
			Dialog.warn(0, "Warning", "No enrolled record found for this learner and intervention.");
			return;
		}

		if (records.size() == 1) {
			showAssessmentSteo(records.get(0).get_ID());
			return;
		}

		showProgramSelectionPopup(records);
	}

	private void showProgramSelectionPopup(List<PO> records) {
		Window win = new Window();
		win.setTitle("Select Program");
		win.setWidth("550px");
		win.setClosable(true);
		win.setBorder("normal");
		win.setPosition("center");

		Listbox listbox = new Listbox();
		listbox.setEmptyMessage("No programs available");
		for (PO record : records) {
			String label = getProgramLabel(record);
			Listitem item = new Listitem(label, record.get_ID());
			listbox.appendChild(item);
		}
		listbox.addEventListener(Events.ON_SELECT, evt -> {
			Listitem selected = listbox.getSelectedItem();
			if (selected != null) {
				int selectedId = (Integer) selected.getValue();
				win.detach();
				showAssessmentSteo(selectedId);
			}
		});
		win.appendChild(listbox);
		AEnv.showWindow((org.adempiere.webui.component.Window)win);
	}

	private String getProgramLabel(PO record) {
		if (record == null)
			return "";
		try {
			String code = record.get_ValueAsString(I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramCode);
			String title = record.get_ValueAsString(I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramTitle);
			if ((code != null && !code.isBlank()) || (title != null && !title.isBlank())) {
				return (code != null ? code : "") + (code != null && !code.isBlank() && title != null && !title.isBlank() ? " - " : "") + (title != null ? title : "");
			}

			int progId = parseProgramId(record.get_ValueAsString(I_ZZLearnerDGProgramme.COLUMNNAME_zzlearnerprogram_id));
			if (progId > 0) {
				if (isInterventionQCTOArtisans() || isInterventionQCTOLearnerships()) {
					X_ZZQctoLearnership prog = new X_ZZQctoLearnership(Env.getCtx(), progId, null);
					return prog.getZZLearnershipCode() + " - " + prog.getZZLearnershipTitle();
				} else if (isInterventionQCTOSkills()) {
					X_ZZQctoSkillsProgramme prog = new X_ZZQctoSkillsProgramme(Env.getCtx(), progId, null);
					return prog.getZZSkillsProgrammeCode() + " - " + prog.getZZSkillsProgrammeTitle();
				} else if (isInterventionSkillsProgrammes()) {
					X_ZZSkillsProgramme prog = new X_ZZSkillsProgramme(Env.getCtx(), progId, null);
					return prog.getZZSkillsProgrammeCode() + " - " + prog.getZZSkillsProgrammeTitle();
				} else if (isInterventionLearnerships()) {
					X_ZZLearnership prog = new X_ZZLearnership(Env.getCtx(), progId, null);
					return prog.getZZLearnershipCode() + " - " + prog.getZZLearnershipTitle();
				}
			}
		} catch (Exception e) {
			log.log(Level.WARNING, "Error resolving program label", e);
		}
		return record.toString();
	}

	private void initLearnerDGProgramme() {
		List<ColumnModel> cols = new ArrayList<>();

		cols.add(CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerDGProgramme.Table_Name, I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramCode),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramCode)
				.setTableName(I_ZZLearnerDGProgramme.Table_Name));

		cols.add(CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerDGProgramme.Table_Name, I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramTitle),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramTitle)
				.setTableName(I_ZZLearnerDGProgramme.Table_Name));

		cols.add(getStudentColumnModel());
		cols.add(getStudentIdColumnModel());

		cols.add(DateCellModel.getDateColumnModel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerDGProgramme.Table_Name, I_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate)
				.setTableName(I_ZZLearnerDGProgramme.Table_Name).setReadonly(true));

		cols.add(DateCellModel.getDateColumnModel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerDGProgramme.Table_Name, I_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate)
				.setTableName(I_ZZLearnerDGProgramme.Table_Name).setReadonly(true));

		tmLearnerDGProgramme = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerDGProgramme.Table_Name);
		tmLearnerDGProgramme.setViewModel(ViewType.VIEW_GRID);
		tmLearnerDGProgramme.setSclass("srd-LearnerAssessment-learnerLearnership");
	}
	
	void showAssessmentSteo(int id) {
		learnerDGProgramme = new X_ZZLearnerDGProgramme(Env.getCtx(), id, null);
		int masterProgramId = parseProgramId(learnerDGProgramme.getzzlearnerprogram_id());
		int dgProgrammeId = learnerDGProgramme.getZZLearnerDGProgramme_ID();

		if (tmLearnerDGProgramme == null) {
			initLearnerDGProgramme();
		}
		tmLearnerDGProgramme.resetMultiPo(List.of(List.of(learnerDGProgramme)));

		if (isInterventionQCTOArtisans()) {
			qctoArtisans = masterProgramId > 0 ? new X_ZZQctoLearnership(Env.getCtx(), masterProgramId, null) : null;
		} else if (isInterventionQCTOLearnerships()) {
			qctoLearnership = masterProgramId > 0 ? new X_ZZQctoLearnership(Env.getCtx(), masterProgramId, null) : null;
		} else if (isInterventionQCTOSkills()) {
			qctoSkills = masterProgramId > 0 ? new X_ZZQctoSkillsProgramme(Env.getCtx(), masterProgramId, null) : null;
		} else if (isInterventionSkillsProgrammes()) {
			skillsProgramme = masterProgramId > 0 ? new X_ZZSkillsProgramme(Env.getCtx(), masterProgramId, null) : null;
		} else if (isInterventionLearnerships()) {
			learnership = masterProgramId > 0 ? new X_ZZLearnership(Env.getCtx(), masterProgramId, null) : null;
		}
		
		initAssessmentParam();
		
		if (isInterventionQCTOLearnerships()) {
			if (tmQctoLearnershipAssessments == null) {
				initQctoLearnershipAssessments();
			}
			
			int [] moduleIds = DB.getIDsEx(null
					, String.format("SELECT %s FROM %s WHERE %s = ?"
						, X_ZZQctoModule.COLUMNNAME_ZZQctoModule_ID
						, X_ZZQctoLearnershipModule.Table_Name
						, X_ZZQctoLearnershipModule.COLUMNNAME_ZZQctoLearnership_ID
						)
					, qctoLearnership != null ? qctoLearnership.getZZQctoLearnership_ID() : 0);

			if (moduleIds.length == 0) {
				tmQctoLearnershipAssessments.resetMultiPo(new ArrayList<>());
				return;
			}
			
			List<Object> ids = Arrays.stream(moduleIds).boxed().collect(Collectors.toList());
			String placeholders = MasterUtil.createPlaceHoldForInClause(ids);
			
			Query moduleAssessmentsQuery = MTable.get(Env.getCtx(), X_ZZQctoModule.Table_Name).createQuery(
					String.format("%s IN (%s)"
							, X_ZZQctoModule.COLUMNNAME_ZZQctoModule_ID
							, placeholders)
					, null);
			moduleAssessmentsQuery.setParameters(ids);
			List<PO> modules = moduleAssessmentsQuery.list();
			
			Query learnerAssessmentsQuery = MTable.get(Env.getCtx(), I_ZZLearnerQctoLearnershipAssessments.Table_Name).createQuery(
					String.format("%s IN (%s) AND %s = ?"
							, X_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZQctoModule_ID
							, placeholders
							, I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID
							), null);
			
			List<Object> learnerAssessmentsParas = new ArrayList<Object>(ids);
			learnerAssessmentsParas.add(dgProgrammeId);
			learnerAssessmentsQuery.setParameters(learnerAssessmentsParas);
			List<PO> learnerAssessments = learnerAssessmentsQuery.list();
			
			List<List<PO>> loadSavedDatas = RowData.mergedList(modules, learnerAssessments, (po1, po2) -> {
				X_ZZQctoModule module = (X_ZZQctoModule)po1;
				X_ZZLearnerQctoLearnershipAssessments learnerAssessment = (X_ZZLearnerQctoLearnershipAssessments)po2;
				return learnerAssessment.getZZQctoModule_ID() != 0 && learnerAssessment.getZZQctoModule_ID() == module.getZZQctoModule_ID();
			});
			
			tmQctoLearnershipAssessments.resetMultiPo(loadSavedDatas);
		
		}
		else if (isInterventionQCTOArtisans())
		{
			if (tmQctoArtisansAssessments == null)
			{
				initQctoArtisansAssessments();
			}

			int[] moduleIds = DB.getIDsEx(null, String.format(	"SELECT %s FROM %s WHERE %s = ?", X_ZZQctoModule.COLUMNNAME_ZZQctoModule_ID,
																X_ZZQctoLearnershipModule.Table_Name,
																X_ZZQctoLearnershipModule.COLUMNNAME_ZZQctoLearnership_ID),
																qctoArtisans != null ? qctoArtisans.getZZQctoLearnership_ID() : 0);

			if (moduleIds.length == 0) {
				tmQctoArtisansAssessments.resetMultiPo(new ArrayList<>());
				return;
			}

			List<Object> ids = Arrays.stream(moduleIds).boxed().collect(Collectors.toList());
			String placeholders = MasterUtil.createPlaceHoldForInClause(ids);

			Query moduleAssessmentsQuery = MTable.get(Env.getCtx(), X_ZZQctoModule.Table_Name).createQuery(
																											String.format(	"%s IN (%s)",
																															X_ZZQctoModule.COLUMNNAME_ZZQctoModule_ID,
																															placeholders), null);
			moduleAssessmentsQuery.setParameters(ids);
			List<PO> modules = moduleAssessmentsQuery.list();

			Query learnerAssessmentsQuery = MTable.get(Env.getCtx(), I_ZZLearnerQCTOArtisansAssessments.Table_Name).createQuery(
																																String.format(	"%s IN (%s) AND %s = ?",
																																				X_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_ZZQctoModule_ID,
																																				placeholders,
																																				I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID),
																																null);

			List<Object> learnerAssessmentsParas = new ArrayList<Object>(ids);
			learnerAssessmentsParas.add(dgProgrammeId);
			learnerAssessmentsQuery.setParameters(learnerAssessmentsParas);
			List<PO> learnerAssessments = learnerAssessmentsQuery.list();

			List<List<PO>> loadSavedDatas = RowData.mergedList(modules, learnerAssessments, (po1, po2) -> {
				X_ZZQctoModule module = (X_ZZQctoModule) po1;
				X_ZZLearnerQCTOArtisansAssessments learnerAssessment = (X_ZZLearnerQCTOArtisansAssessments) po2;
				return learnerAssessment.getZZQctoModule_ID() != 0 && learnerAssessment.getZZQctoModule_ID() == module.getZZQctoModule_ID();
			});

			tmQctoArtisansAssessments.resetMultiPo(loadSavedDatas);
		}
		else if (isInterventionQCTOSkills())
		{
			if (tmQCTOSkillsAssessments == null)
			{
				initQctoSkillsAssessments();
			}

			int[] moduleIds = DB.getIDsEx(null, String.format(	"SELECT %s FROM %s WHERE %s = ?", I_ZZQctoSkillsProgrammeModule.COLUMNNAME_ZZQctoModule_ID,
																I_ZZQctoSkillsProgrammeModule.Table_Name,
																I_ZZQctoSkillsProgrammeModule.COLUMNNAME_ZZQctoSkillsProgramme_ID),
																qctoSkills != null ? qctoSkills.getZZQctoSkillsProgramme_ID() : 0);

			if (moduleIds.length == 0) {
				tmQCTOSkillsAssessments.resetMultiPo(new ArrayList<>());
				return;
			}

			List<Object> ids = Arrays.stream(moduleIds).boxed().collect(Collectors.toList());
			String placeholders = MasterUtil.createPlaceHoldForInClause(ids);

			Query moduleAssessmentsQuery = MTable.get(Env.getCtx(), X_ZZQctoModule.Table_Name).createQuery(
																											String.format(	"%s IN (%s)",
																															X_ZZQctoModule.COLUMNNAME_ZZQctoModule_ID,
																															placeholders), null);
			moduleAssessmentsQuery.setParameters(ids);
			List<PO> modules = moduleAssessmentsQuery.list();

			Query learnerAssessmentsQuery = MTable.get(Env.getCtx(), I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name).createQuery(
																																		String.format(	"%s IN (%s) AND %s = ?",
																																						I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_ZZQctoModule_ID,
																																						placeholders,
																																						I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID),
																																		null);

			List<Object> learnerAssessmentsParas = new ArrayList<Object>(ids);
			learnerAssessmentsParas.add(dgProgrammeId);
			learnerAssessmentsQuery.setParameters(learnerAssessmentsParas);
			List<PO> learnerAssessments = learnerAssessmentsQuery.list();

			List<List<PO>> loadSavedDatas = RowData.mergedList(modules, learnerAssessments, (po1, po2) -> {
				X_ZZQctoModule module = (X_ZZQctoModule) po1;
				X_ZZLearnerQCTOSkillsProgrammeAssessments learnerAssessment = (X_ZZLearnerQCTOSkillsProgrammeAssessments) po2;
				return learnerAssessment.getZZQctoModule_ID() != 0 && learnerAssessment.getZZQctoModule_ID() == module.getZZQctoModule_ID();
			});

			tmQCTOSkillsAssessments.resetMultiPo(loadSavedDatas);

		} else if (isInterventionSkillsProgrammes()) {
			if (tmSkillsProgrammeAssessments == null) {
				initSkillsProgrammeAssessments();
			}

			int[] moduleIds = DB.getIDsEx(null, String.format(	"SELECT %s FROM %s WHERE %s = ?", I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZUnitStandard_ID,
																I_ZZSkillsProgrammeUnitStandard.Table_Name,
																I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZSkillsProgramme_ID),
																skillsProgramme != null ? skillsProgramme.getZZSkillsProgramme_ID() : 0);

			if (moduleIds.length == 0) {
				tmSkillsProgrammeAssessments.resetMultiPo(new ArrayList<>());
				return;
			}

			List<Object> ids = Arrays.stream(moduleIds).boxed().collect(Collectors.toList());
			String placeholders = MasterUtil.createPlaceHoldForInClause(ids);

			Query moduleAssessmentsQuery = MTable.get(Env.getCtx(), X_ZZUnitStandard.Table_Name).createQuery(
																											String.format(	"%s IN (%s)",
																															X_ZZUnitStandard.COLUMNNAME_ZZUnitStandard_ID,
																															placeholders), null);
			moduleAssessmentsQuery.setParameters(ids);
			List<PO> modules = moduleAssessmentsQuery.list();
			
			Query junctionQuery = MTable.get(Env.getCtx(), I_ZZSkillsProgrammeUnitStandard.Table_Name).createQuery(
																											String.format(	"%s IN (%s) AND %s = ?",
																															I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZUnitStandard_ID,
																															placeholders,
																															I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZSkillsProgramme_ID), null);
			List<Object> junctionParas = new ArrayList<Object>(ids);
			junctionParas.add(skillsProgramme != null ? skillsProgramme.getZZSkillsProgramme_ID() : 0);
			junctionQuery.setParameters(junctionParas);
			List<PO> junctions = junctionQuery.list();

			Query learnerAssessmentsQuery = MTable.get(Env.getCtx(), I_ZZLearnerSkillsProgrammeAssessments.Table_Name).createQuery(
																											String.format(	"%s IN (%s) AND %s = ?",
																															I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_ZZUnitStandard_ID,
																															placeholders,
																															I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID),
																															null);

			List<Object> learnerAssessmentsParas = new ArrayList<Object>(ids);
			learnerAssessmentsParas.add(dgProgrammeId);
			learnerAssessmentsQuery.setParameters(learnerAssessmentsParas);
			List<PO> learnerAssessments = learnerAssessmentsQuery.list();

			List<List<PO>> finalLoadSavedDatas = new ArrayList<>();
			for (PO modulePo : modules) {
				X_ZZUnitStandard module = (X_ZZUnitStandard) modulePo;
				
				X_ZZSkillsProgrammeUnitStandard matchingJunction = null;
				for (PO junctionPo : junctions) {
					X_ZZSkillsProgrammeUnitStandard junction = (X_ZZSkillsProgrammeUnitStandard) junctionPo;
					if (junction.getZZUnitStandard_ID() != 0 && junction.getZZUnitStandard_ID() == module.getZZUnitStandard_ID()) {
						matchingJunction = junction;
						break;
					}
				}
				
				if (matchingJunction != null) {
					X_ZZLearnerSkillsProgrammeAssessments matchingAssessment = null;
					for (PO assessmentPo : learnerAssessments) {
						X_ZZLearnerSkillsProgrammeAssessments assessment = (X_ZZLearnerSkillsProgrammeAssessments) assessmentPo;
						if (assessment.getZZUnitStandard_ID() != 0 && assessment.getZZUnitStandard_ID() == module.getZZUnitStandard_ID()) {
							matchingAssessment = assessment;
							break;
						}
					}
					
					List<PO> row = new ArrayList<>();
					row.add(module);
					row.add(matchingJunction);
					row.add(matchingAssessment != null ? matchingAssessment : new X_ZZLearnerSkillsProgrammeAssessments(Env.getCtx(), 0, null));
					finalLoadSavedDatas.add(row);
				}
			}

			tmSkillsProgrammeAssessments.resetMultiPo(finalLoadSavedDatas);
		} else if (isInterventionLearnerships())
		{
			if (tmLearnershipAssessments == null)
			{
				initLearnershipAssessments();
			}

			List<X_ZZLearnershipUnitStandard> mods = learnership != null
					? new Query(Env.getCtx(), I_ZZLearnershipUnitStandard.Table_Name, I_ZZLearnershipUnitStandard.COLUMNNAME_ZZLearnership_ID + "=?", null)
							.setParameters(learnership.getZZLearnership_ID())
							.list()
					: new ArrayList<>();

			List<List<PO>> loadSavedDatas = new ArrayList<>();
			for (X_ZZLearnershipUnitStandard mod : mods)
			{
				X_ZZLearnerLearnershipAssessments ass = new Query(	Env.getCtx(), I_ZZLearnerLearnershipAssessments.Table_Name,
																	I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID + "=? AND " + I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZUnitStandard_ID + "=?", null)
																																.setParameters(	dgProgrammeId,
																																				mod.getZZUnitStandard_ID())
																																.first();

				if (ass == null)
				{
					ass = new X_ZZLearnerLearnershipAssessments(Env.getCtx(), 0, null);
					ass.set_ValueOfColumn(I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID, dgProgrammeId);
					ass.setZZUnitStandard_ID(mod.getZZUnitStandard_ID());
				}

				X_ZZUnitStandard std = new X_ZZUnitStandard(Env.getCtx(), mod.getZZUnitStandard_ID(), null);

				loadSavedDatas.add(List.of(ass, std, mod));
			}

			tmLearnershipAssessments.resetMultiPo(loadSavedDatas);
		}
		
		
		
		setStep("assessment");
	}
	
	private ColumnModel getStudentColumnModel()
	{
		ColumnModel studentCol = CellModel.getColModelForLabel("Student", null);
		Function<Triple<TableModel, RowModel, ColumnModel>, CellModel> originalSupplier = studentCol.getCellModelSupplier();

		studentCol.setCellModelSupplier(triple -> {
			CellModel cell = originalSupplier.apply(triple);
			if (learnerSelected != null)
			{
				String fname = learnerSelected.getZZFirstName();
				String sname = learnerSelected.getSurname();
				cell.setValue((fname != null ? fname : "") + " " + (sname != null ? sname : ""));
			}
			return cell;
		});
		return studentCol;
	}

	private ColumnModel getStudentIdColumnModel()
	{
		ColumnModel studentIdCol = CellModel.getColModelForLabel("Student ID", null);
		Function<Triple<TableModel, RowModel, ColumnModel>, CellModel> originalSupplier = studentIdCol.getCellModelSupplier();

		studentIdCol.setCellModelSupplier(triple -> {
			CellModel cell = originalSupplier.apply(triple);
			if (learnerSelected != null)
			{
				String idPassport = learnerSelected.getZZ_ID_Passport_No();
				if (idPassport == null || idPassport.trim().isEmpty())
				{
					idPassport = learnerSelected.getZZOtherIDNo();
				}
				cell.setValue(idPassport != null ? idPassport : "");
			}
			return cell;
		});
		return studentIdCol;
	}

	public static void setupAssessorSearchCol(ValueAdaptColumnModel chooseAssessorCol, String where) {
		chooseAssessorCol.setEventHandle((event, cellModel) -> {
			InfoPanelPara para = InfoPanelPara.getInstance(
					I_ZZAssessorPerson_v.Table_Name, 
					I_ZZAssessorPerson_v.COLUMNNAME_ZZAssessorPerson_v_ID
			).setWhereClause(where).setAdInfoWindowId(-1);
			
			showInfoPanel(para, (obj, infoPanel) -> {
				Object[] objs = (Object[]) obj;
				int assessorID = (int) objs[0];
				
				X_ZZAssessorPerson_v assessor = new X_ZZAssessorPerson_v(Env.getCtx(), assessorID, null); 
				cellModel.setValue(assessor);
			});
		});
		
		setupAssessorSearchColAdapters(chooseAssessorCol);
	}

	private static void setupAssessorSearchColAdapters(ValueAdaptColumnModel chooseAssessorCol) {
		
		chooseAssessorCol.setDisplayAdaptHandle(value -> {
			if (value == null)
				return null;

			X_ZZAssessorPerson_v Assessor = (X_ZZAssessorPerson_v) value;
			return Assessor.getZZFirstName() + " " + Assessor.getZZSurname();
		});

		chooseAssessorCol.setValueAdaptHandle(value -> {
			if (value == null)
				return null;

			X_ZZAssessorPerson_v schoolEmis = (X_ZZAssessorPerson_v) value;
			return schoolEmis.getAD_User_ID();
		});

		chooseAssessorCol.setValueFromDaoAdaptHandle(obj -> {
			if (obj == null)
				return null;

			int id = 0;
			if (obj instanceof Number)
			{
				id = ((Number) obj).intValue();
			}
			else if (obj instanceof String)
			{
				try
				{
					id = Integer.parseInt(obj.toString());
				}
				catch (NumberFormatException e)
				{
					return null;
				}
			}

			if (id <= 0)
				return null;

			int[] assessorIds = PO.getAllIDs("ZZAssessorPerson_v", "AD_User_ID=" + id, null);
			if (assessorIds.length > 0)
			{
				return new X_ZZAssessorPerson_v(Env.getCtx(), assessorIds[0], null);
			}
			return null;
		});
	}
	
	ValueAdaptColumnModel chooseAssessorCol;
	ColumnModel assessmentDate;
	ValueAdaptColumnModel chooseModeratorCol;
	ColumnModel moderationDatecol;
	CheckboxColumnModel competentCol;
	ColumnModel rplcol;
	ColumnModel creditsReqCol;
	ColumnModel creditsAchCol;
	ColumnModel coreAchCol;
	ColumnModel fundaAchCol;
	
	ColumnModel tradeTestNumberCol;
	ColumnModel tradeTestDateCol;
	ColumnModel nambConfirmationDateCol;

	public void initAssessmentParam() {
		List<ColumnModel> cols = new ArrayList<>();

		if (isInterventionQCTOArtisans())
		{
			tradeTestNumberCol = CellModel.getColModelForGenericCell(	MasterUtil.getNameOfColTranslated(I_ZZLearnerQCTOArtisansAssessments.Table_Name, I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_Trade_Test_Number), I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_Trade_Test_Number,
																		CellModel.TEXT_CELL).setTableName(
																													I_ZZLearnerQCTOArtisansAssessments.Table_Name).required();
			cols.add(tradeTestNumberCol);

			tradeTestDateCol = DateCellModel.getDateColumnModel(MasterUtil.getNameOfColTranslated(I_ZZLearnerQCTOArtisansAssessments.Table_Name, I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_ZZTradeTestDate), I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_ZZTradeTestDate).setTableName(
																																								I_ZZLearnerQCTOArtisansAssessments.Table_Name).required();
			cols.add(tradeTestDateCol);

			creditsReqCol = CellModel.getColModelForGenericCell("Credits Required", null, CellModel.TEXT_CELL).setReadonly(true);
			cols.add(creditsReqCol);
			
			creditsAchCol = CellModel.getColModelForGenericCell("Credits Achieved", null, CellModel.TEXT_CELL).setReadonly(true);
			cols.add(creditsAchCol);

			nambConfirmationDateCol = DateCellModel.getDateColumnModel(	MasterUtil.getNameOfColTranslated(I_ZZLearnerQCTOArtisansAssessments.Table_Name, I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_Namb_Confirmation_Date),
																		I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_Namb_Confirmation_Date).setTableName(
																																							I_ZZLearnerQCTOArtisansAssessments.Table_Name).required();
			cols.add(nambConfirmationDateCol);

			coreAchCol = CellModel.getColModelForGenericCell("Core Achieved", null, CellModel.TEXT_CELL).setReadonly(true);
			cols.add(coreAchCol);

			fundaAchCol = CellModel.getColModelForGenericCell("Fundamentals Achieved", null, CellModel.TEXT_CELL).setReadonly(true);
			cols.add(fundaAchCol);

			competentCol = CheckboxCellModel.getCheckboxColModel("Competent", null);
			competentCol.setShowTitle(false);
			cols.add(competentCol);

			ColumnModel colAssessmentBt = CellModel.getColModelForGenericCell("Assess", null, CellModel.BUTTON_CELL);
			colAssessmentBt.setShowTitle(false);
			cols.add(colAssessmentBt);

			colAssessmentBt.setEventHandle((event, cellModel) -> {
				if (!tmAssessmentParam.validate(true))
				{
					return;
				}
				try
				{
					TableModel currentLearnerAssessments = getTmLearnerAssessments();
					ISaveForm.batchManualSaveToDb(List.of(currentLearnerAssessments));
					currentLearnerAssessments.syncDaoToUI();
					populateAssessmentSummaryFields();

					X_ZZCompletedAssessments_v summary = new Query(Env.getCtx(), I_ZZCompletedAssessments_v.Table_Name, 
							I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID + "=?", null)
							.setParameters(getCurrentDGProgrammeId()).first();
					
					boolean meetsRequirements = summary != null && summary.ismet_requirements();
					String currentStatus = learnerDGProgramme.getZZ_CertificateStatus();
					
					if (meetsRequirements)
					{
						if (!X_ZZLearnerDGProgramme.ZZ_DOCSTATUS_Completed.equals(currentStatus))
						{
							learnerDGProgramme.setZZ_CertificateStatus(X_ZZLearnerDGProgramme.ZZ_DOCSTATUS_Completed);
							learnerDGProgramme.saveEx();
							
							if (tmLearnerDGProgramme != null) {
								tmLearnerDGProgramme.syncDaoToUI();
							}
						}
					}
					else if (!X_ZZLearnerDGProgramme.ZZ_DOCSTATUS_Draft.equals(currentStatus))
					{
						learnerDGProgramme.setZZ_CertificateStatus(X_ZZLearnerDGProgramme.ZZ_DOCSTATUS_Draft);
						learnerDGProgramme.saveEx();
						
						if (tmLearnerDGProgramme != null) {
							tmLearnerDGProgramme.syncDaoToUI();
						}
					}

					MasterUtil.showInfoDialog("ZZLearnerAssessmentsSuccess", null);
					clearAssessmentSelections();
				}
				catch (Exception e)
				{
					log.log(Level.WARNING, "ZZLearnerAssessmentsError", e);
					MasterUtil.showInfoDialog("ZZLearnerAssessmentsError", null);
				}
			});

			tmAssessmentParam = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerQCTOArtisansAssessments.Table_Name);
			tmAssessmentParam.setViewModel(ViewType.VIEW_FORM);
			tmAssessmentParam.setSclass("srd-LearnerAssessment-artisanAssessmentParam");
			tmAssessmentParam.init();
			
			populateAssessmentSummaryFields();
			
			return;
		}

		chooseAssessorCol = ValueAdaptCellModel.getValueAdaptColumnModel(
				"Assessor", 
				I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_Assessor_ID, 
				CellModel.SEARCH_CELL);
		chooseAssessorCol.required();
		
		cols.add(chooseAssessorCol);
		
		assessmentDate = DateCellModel.getDateColumnModel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZAssessmentDate)
				, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZAssessmentDate
				).setTableName(I_ZZLearnerQctoLearnershipAssessments.Table_Name).required();
		cols.add(assessmentDate);
		
		creditsReqCol = CellModel.getColModelForGenericCell("Credits Required", null, CellModel.TEXT_CELL).setReadonly(true);
		cols.add(creditsReqCol);
		
		creditsAchCol = CellModel.getColModelForGenericCell("Credits Achieved", null, CellModel.TEXT_CELL).setReadonly(true);
		cols.add(creditsAchCol);
		
		chooseModeratorCol = ValueAdaptCellModel.getValueAdaptColumnModel(
				"Moderator", 
				I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_Moderator_ID, 
				CellModel.SEARCH_CELL);
		cols.add(chooseModeratorCol);
		
		chooseAssessorCol.setValidateHandle((cellModel, msgs) -> {
			RowModel row = cellModel.getRowModel();
			CellModel moderatorCell = row.get(chooseModeratorCol);
			if (moderatorCell != null && moderatorCell.getValue() != null && cellModel.getValue() != null)
			{
				if (cellModel.getValue().equals(moderatorCell.getValue()))
				{
					msgs.add("The Assessor and Moderator cannot be the same person.");
				}
			}
		});

		chooseModeratorCol.setValidateHandle((cellModel, msgs) -> {
			RowModel row = cellModel.getRowModel();
			CellModel assessorCell = row.get(chooseAssessorCol);
			if (assessorCell != null && assessorCell.getValue() != null && cellModel.getValue() != null)
			{
				if (cellModel.getValue().equals(assessorCell.getValue()))
				{
					msgs.add("The Assessor and Moderator cannot be the same person.");
				}
			}
		});

		assessmentDate.setValidateHandle((cellModel, msgs) -> {
			if (cellModel.getValue() != null)
			{
				Timestamp assessDate = ((DateCellModel) cellModel).getTimestamp();
				if (assessDate != null)
				{
					if (assessDate.after(new Timestamp(System.currentTimeMillis())))
					{
						msgs.add("Assessor Date cannot be in the future.");
					}
				}
			}
		});

		moderationDatecol = DateCellModel.getDateColumnModel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZModerationDate)
				, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZModerationDate
				).setTableName(I_ZZLearnerQctoLearnershipAssessments.Table_Name);
		moderationDatecol.setValidateHandle((cellModel, msgs) -> {
			RowModel row = cellModel.getRowModel();
			CellModel moderatorCell = row.get(chooseModeratorCol);
			if (moderatorCell != null && moderatorCell.getValue() != null && cellModel.getValue() == null)
			{
				msgs.add("Moderator Date is mandatory");
			}
			
			if (cellModel.getValue() != null) {
				Timestamp modDate = ((DateCellModel) cellModel).getTimestamp();
				if (modDate != null) {
					if (modDate.after(new Timestamp(System.currentTimeMillis()))) {
						msgs.add("Moderator Date cannot be in the future.");
					}
					
					CellModel assessDateCell = row.get(assessmentDate);
					if (assessDateCell != null && assessDateCell.getValue() != null) {
						Timestamp assessDate = ((DateCellModel) assessDateCell).getTimestamp();
						if (assessDate != null && modDate.before(assessDate)) {
							msgs.add("Moderator Date must be greater than or equal to the Assessor Date.");
						}
					}
				}
			}
		});
		cols.add(moderationDatecol);
		
		coreAchCol = CellModel.getColModelForGenericCell("Core Achieved", null, CellModel.TEXT_CELL).setReadonly(true);
		cols.add(coreAchCol);

		fundaAchCol = CellModel.getColModelForGenericCell("Fundamentals Achieved", null, CellModel.TEXT_CELL).setReadonly(true);
		cols.add(fundaAchCol);
		
		competentCol = CheckboxCellModel.getCheckboxColModel("Competent", null);
		competentCol.setShowTitle(false);
		cols.add(competentCol);
		
		rplcol = CheckboxCellModel.getCheckboxColModel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZRPL)
				, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZRPL
				).setTableName(I_ZZLearnerQctoLearnershipAssessments.Table_Name);
		rplcol.setShowTitle(false);
		cols.add(rplcol);
		
		competentCol.setEventHandle((event, cellModel) -> {
			CheckboxCellModel competentCell = (CheckboxCellModel) cellModel;
			if (competentCell.isChecked()) {
				CheckboxCellModel rplCell = (CheckboxCellModel) cellModel.getRowModel().get(rplcol);
				if (rplCell != null && rplCell.isChecked()) {
					rplCell.setValue(false);
					BindUtils.postNotifyChange(null, null, rplCell, "value");
				}
			}
		});

		rplcol.setEventHandle((event, cellModel) -> {
			CheckboxCellModel rplCell = (CheckboxCellModel) cellModel;
			if (rplCell.isChecked()) {
				CheckboxCellModel competentCell = (CheckboxCellModel) cellModel.getRowModel().get(competentCol);
				if (competentCell != null && competentCell.isChecked()) {
					competentCell.setValue(false);
					BindUtils.postNotifyChange(null, null, competentCell, "value");
				}
			}
		});
		
		ColumnModel colAssessmentBt = CellModel.getColModelForGenericCell("Assess", null, CellModel.BUTTON_CELL);
		colAssessmentBt.setShowTitle(false);
		cols.add(colAssessmentBt);
		
		colAssessmentBt.setEventHandle((event, cellModel) -> {
			if (!tmAssessmentParam.validate(true))
			{
				return;
			}
			try {
				TableModel currentLearnerAssessments = getTmLearnerAssessments();
				
				ISaveForm.batchManualSaveToDb(List.of(currentLearnerAssessments));
				
				currentLearnerAssessments.syncDaoToUI();
				populateAssessmentSummaryFields();
				
				MasterUtil.showInfoDialog("ZZLearnerAssessmentsSuccess", null);
				clearAssessmentSelections();
				
			} catch (Exception e) {
				log.log(Level.WARNING, "ZZLearnerAssessmentsError", e);
				MasterUtil.showInfoDialog("ZZLearnerAssessmentsError", null);
			}
		});
		
		String whereAssessor = buildAssessorSearchQuery(X_ZZAssessorPerson_v.ZZASSESSORROLE_Assessor);
		String whereModerator = buildAssessorSearchQuery(X_ZZAssessorPerson_v.ZZASSESSORROLE_Moderator);

		setupAssessorSearchCol(chooseAssessorCol, whereAssessor);
		setupAssessorSearchCol(chooseModeratorCol, whereModerator);
		
		tmAssessmentParam = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerQctoLearnershipAssessments.Table_Name);
		tmAssessmentParam.setViewModel(ViewType.VIEW_FORM);
		tmAssessmentParam.setSclass("srd-LearnerAssessment-assessmentParam");
		tmAssessmentParam.init();
		
		populateAssessmentSummaryFields();
		
	}
	
	private void clearAssessmentSelections()
	{
		TableModel currentLearnerAssessments = getTmLearnerAssessments();
		if (currentLearnerAssessments != null && currentLearnerAssessments.getRows() != null)
		{
			for (RowModel row : currentLearnerAssessments.getRows())
			{
				for (CellModel cell : row.values())
				{
					if (cell instanceof CheckboxCellModel)
					{
						ColumnModel col = cell.getColModel();
						if (col != null && ("".equals(col.getTitle()) || col.getTitle() == null))
						{
							((CheckboxCellModel) cell).setValue(false);
							BindUtils.postNotifyChange(null, null, cell, "value");
						}
					}
				}
			}
		}

		if (tmAssessmentParam != null && tmAssessmentParam.getRow() != null)
		{
			for (CellModel cell : tmAssessmentParam.getRow().values())
			{
				if (cell instanceof CheckboxCellModel)
				{
					((CheckboxCellModel) cell).setValue(false);
					BindUtils.postNotifyChange(null, null, cell, "value");
				}
			}
		}
	}

	private void populateAssessmentSummaryFields()
	{
		int creditsRequired = 0;
		boolean hasCore = false;
		boolean hasFunda = false;

		if (isInterventionLearnerships() && learnership != null)
		{
			creditsRequired = learnership.getZZCredits();
			hasCore = new Query(Env.getCtx(), I_ZZLearnershipUnitStandard.Table_Name, 
					I_ZZLearnershipUnitStandard.COLUMNNAME_ZZLearnership_ID + "=? AND " + I_ZZLearnershipUnitStandard.COLUMNNAME_ZZUnitStandardType + "=?", null)
					.setParameters(learnership.get_ID(), X_ZZLearnershipUnitStandard.ZZUNITSTANDARDTYPE_Core).match();
			hasFunda = new Query(Env.getCtx(), I_ZZLearnershipUnitStandard.Table_Name, 
					I_ZZLearnershipUnitStandard.COLUMNNAME_ZZLearnership_ID + "=? AND " + I_ZZLearnershipUnitStandard.COLUMNNAME_ZZUnitStandardType + "=?", null)
					.setParameters(learnership.get_ID(), X_ZZLearnershipUnitStandard.ZZUNITSTANDARDTYPE_Fundamental).match();
		}
		else if (isInterventionQCTOLearnerships() && qctoLearnership != null)
		{
			creditsRequired = qctoLearnership.getZZCredits();
		}
		else if (isInterventionQCTOArtisans() && qctoArtisans != null)
		{
			creditsRequired = qctoArtisans.getZZCredits();
		}
		else if (isInterventionSkillsProgrammes() && skillsProgramme != null)
		{
			creditsRequired = skillsProgramme.getZZCredits();
			hasCore = new Query(Env.getCtx(), I_ZZSkillsProgrammeUnitStandard.Table_Name, 
					I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZSkillsProgramme_ID + "=? AND " + I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZUnitStandardType + "=?", null)
					.setParameters(skillsProgramme.get_ID(), X_ZZSkillsProgrammeUnitStandard.ZZUNITSTANDARDTYPE_Core).match();
			hasFunda = new Query(Env.getCtx(), I_ZZSkillsProgrammeUnitStandard.Table_Name, 
					I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZSkillsProgramme_ID + "=? AND " + I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZUnitStandardType + "=?", null)
					.setParameters(skillsProgramme.get_ID(), X_ZZSkillsProgrammeUnitStandard.ZZUNITSTANDARDTYPE_Fundamental).match();
		}
		else if (isInterventionQCTOSkills() && qctoSkills != null)
		{
			creditsRequired = qctoSkills.getZZCredits();
		}

		int dgProgrammeId = getCurrentDGProgrammeId();
		X_ZZCompletedAssessments_v summary = dgProgrammeId > 0
				? new Query(Env.getCtx(), I_ZZCompletedAssessments_v.Table_Name,
						I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID + "=?", null)
						.setParameters(dgProgrammeId).first()
				: null;

		String defaultCore = hasCore ? "No" : "N/A";
		String defaultFunda = hasFunda ? "No" : "N/A";

		tmAssessmentParam.getRow().get(creditsReqCol).setValue(String.valueOf(creditsRequired));

		if (summary == null)
		{
			tmAssessmentParam.getRow().get(creditsAchCol).setValue("0");
			tmAssessmentParam.getRow().get(coreAchCol).setValue(defaultCore);
			tmAssessmentParam.getRow().get(fundaAchCol).setValue(defaultFunda);
			return;
		}

		tmAssessmentParam.getRow().get(creditsAchCol).setValue(summary.gettotal_achieved_credits() != null	? String.valueOf(summary.gettotal_achieved_credits())
																											: "0");
		tmAssessmentParam.getRow().get(coreAchCol).setValue(formatRequirementMet(summary.getcore_requirements_met(), defaultCore));
		tmAssessmentParam.getRow().get(fundaAchCol).setValue(formatRequirementMet(summary.getfundamentals_met(), defaultFunda));
	}
	
	private String formatRequirementMet(String value, String defaultValue) {
		if (value == null || value.trim().isEmpty()) {
			return defaultValue;
		}
		if ("Y".equalsIgnoreCase(value)) {
			return "Yes";
		}
		if ("N".equalsIgnoreCase(value)) {
			return "No";
		}
		return value;
	}
	
	private String buildAssessorSearchQuery(String role) {
		String activeApproved = String.format(" AND %s='%s' AND (%s IS NULL OR %s >= CURRENT_DATE)",
				I_ZZAssessorPerson_v.COLUMNNAME_ZZ_DocStatus,
				X_ZZAssessorPerson_v.ZZ_DOCSTATUS_Approved,
				I_ZZAssessorPerson_v.COLUMNNAME_EndDate,
				I_ZZAssessorPerson_v.COLUMNNAME_EndDate);

		String qualificationLink = getAssessorQualificationFilter();

		return String.format("%s='%s'%s%s", 
				I_ZZAssessorPerson_v.COLUMNNAME_ZZAssessorRole, role, activeApproved, qualificationLink);
	}

	private String getAssessorQualificationFilter() {
		if (isInterventionQCTOLearnerships() && qctoLearnership != null) {
			if (qctoLearnership.getZZQctoQualification_ID() > 0) {
				return buildQualificationExistsQuery(
					I_ZZLinkAssessorQualification_v.Table_Name,
					I_ZZLinkAssessorQualification_v.COLUMNNAME_ZZAssessorPerson_ID,
					I_ZZLinkAssessorQualification_v.COLUMNNAME_ZZQctoQualification_ID,
					qctoLearnership.getZZQctoQualification_ID()
				);
			}
		} else if (isInterventionLearnerships() && learnership != null) {
			if (learnership.getZZQualification_ID() > 0) {
				return buildQualificationExistsQuery(
					I_ZZLinkAssessorQualification_v.Table_Name,
					I_ZZLinkAssessorQualification_v.COLUMNNAME_ZZAssessorPerson_ID,
					I_ZZLinkAssessorQualification_v.COLUMNNAME_ZZQualification_ID,
					learnership.getZZQualification_ID()
				);
			}
		} else if (isInterventionSkillsProgrammes() && skillsProgramme != null) {
			if (skillsProgramme.get_ID() > 0) {
				return buildQualificationExistsQuery(
					I_zzlinkassessorskillsprogramme_v.Table_Name,
					I_zzlinkassessorskillsprogramme_v.COLUMNNAME_ZZAssessorPerson_ID,
					I_zzlinkassessorskillsprogramme_v.COLUMNNAME_ZZSkillsProgramme_ID,
					skillsProgramme.get_ID()
				);
			}
		} else if (isInterventionQCTOSkills() && qctoSkills != null) {
			if (qctoSkills.get_ID() > 0) {
				return buildQualificationExistsQuery(
					I_zzlinkassessorskillsprogramme_v.Table_Name,
					I_zzlinkassessorskillsprogramme_v.COLUMNNAME_ZZAssessorPerson_ID,
					I_zzlinkassessorskillsprogramme_v.COLUMNNAME_ZZQctoSkillsProgramme_ID,
					qctoSkills.get_ID()
				);
			}
		}
		
		// If no qualification is set, force the query to return empty results.
		return " AND 1=0 ";
	}

	private String buildQualificationExistsQuery(String linkTableName, String linkPersonColumn, String linkQualColumn, int qualId) {
		return String.format(" AND EXISTS (SELECT 1 FROM %s q WHERE q.%s = %s.%s AND q.%s = %d)",
			linkTableName,
			linkPersonColumn,
			I_ZZAssessorPerson_v.Table_Name,
			I_ZZAssessorPerson_v.COLUMNNAME_ZZAssessorPerson_ID,
			linkQualColumn,
			qualId
		);
	}
	
	private ColumnModel getAssessmentStatusColModel(String tableName, String columnName) {
		ValueAdaptColumnModel col = ValueAdaptCellModel.getValueAdaptColumnModel(
			MasterUtil.getNameOfColTranslated(tableName, columnName),
			columnName,
			CellModel.LABEL_CELL
		);
		col.setValueFromDaoAdaptHandle(value -> {
			if (X_ZZLearnerQctoLearnershipAssessments.ZZASSESSMENTSTATUS_Competent.equals(value)) {
				return "Competent";
			} else if (X_ZZLearnerQctoLearnershipAssessments.ZZASSESSMENTSTATUS_NotCompetent.equals(value)) {
				return "Not Competent";
			}
			return value;
		});
		col.setTableName(tableName).setReadonly(true);
		return col;
	}

	private ColumnModel getBooleanColModel(String headerName, String tableName, String columnName)
	{
		ValueAdaptColumnModel col = ValueAdaptCellModel.getValueAdaptColumnModel(
																					headerName,
																					columnName,
																					CellModel.LABEL_CELL);
		col.setValueFromDaoAdaptHandle(value -> {
			if (value == null)
				return "N";
			if (value instanceof Boolean) {
				return ((Boolean) value) ? "Y" : "N";
			}
			String s = value.toString().toUpperCase().trim();
			return (s.equals("Y") || s.equals("TRUE")) ? "Y" : "N";
		});
		col.setTableName(tableName).setReadonly(true);
		return col;
	}

	private ColumnModel getPersonColModel(String tableName, String columnName) {
		String headerName = MasterUtil.getNameOfColTranslated(tableName, columnName);
		if (columnName.contains("Assessor")) {
			headerName = "Assessor";
		} else if (columnName.contains("Moderator")) {
			headerName = "Moderator";
		}
		
		ValueAdaptColumnModel col = ValueAdaptCellModel.getValueAdaptColumnModel(
			headerName,
			columnName,
			CellModel.LABEL_CELL
		);
		col.setValueFromDaoAdaptHandle(value -> {
			if (value == null)
				return null;
			int id = 0;
			if (value instanceof Number)
			{
				id = ((Number) value).intValue();
			}
			else if (value instanceof String)
			{
				try
				{
					id = Integer.parseInt(value.toString());
				}
				catch (NumberFormatException e)
				{
					return null;
				}
			}
			if (id <= 0)
				return null;

			int[] assessorIds = PO.getAllIDs("ZZAssessorPerson_v", "AD_User_ID=" + id, null);
			if (assessorIds.length > 0)
			{
				X_ZZAssessorPerson_v assessor = new X_ZZAssessorPerson_v(Env.getCtx(), assessorIds[0], null);
				String name = formatAssessorName(assessor);
				if (name != null)
					return name;
			}

			MUser user = new MUser(Env.getCtx(), id, null);
			return user.getName();
		});
		col.setTableName(tableName).setReadonly(true);
		return col;
	}

	private String formatAssessorName(X_ZZAssessorPerson_v assessor)
	{
		String firstName = assessor.getZZFirstName() != null ? assessor.getZZFirstName().trim() : "";
		String surname = assessor.getZZSurname() != null ? assessor.getZZSurname().trim() : "";
		if (!firstName.isEmpty() || !surname.isEmpty())
		{
			return (firstName + " " + surname).trim();
		}
		return null;
	}

	CheckboxColumnModel qctoLearnershipAssessmentsSelectedCol;
	void initQctoLearnershipAssessments() {
		List<ColumnModel> cols = new ArrayList<>();

		qctoLearnershipAssessmentsSelectedCol = CheckboxCellModel.getCheckboxColModel(
				""
				, null
				);
		cols.add(qctoLearnershipAssessmentsSelectedCol);
		
		ColumnModel col = CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleCode)
				, I_ZZQctoModule.COLUMNNAME_ZZModuleCode
				).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);
		
		col = CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleTitle)
				, I_ZZQctoModule.COLUMNNAME_ZZModuleTitle
				).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);
		
		col = getAssessmentStatusColModel(I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZAssessmentStatus);
		cols.add(col);
		
		col = CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZCredits)
				, I_ZZQctoModule.COLUMNNAME_ZZCredits
				).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);
		
		col = CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleType)
				, I_ZZQctoModule.COLUMNNAME_ZZModuleType
				).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);
		

		
		col = getBooleanColModel(MasterUtil.getNameOfColTranslated(I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZRPL), I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZRPL);
		cols.add(col);
		
		col = getBooleanColModel("Prev.\nAchieved", I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZPreviouslyAchieved);
		cols.add(col);
		
		col = getPersonColModel(I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_Assessor_ID);
		cols.add(col);
		
		col = DateCellModel.getDateColumnModel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZAssessmentDate)
				, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZAssessmentDate
				).setTableName(I_ZZLearnerQctoLearnershipAssessments.Table_Name).setReadonly(true);
		cols.add(col);
		
		col = getPersonColModel(I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_Moderator_ID);
		cols.add(col);
		
		col = DateCellModel.getDateColumnModel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZModerationDate)
				, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZModerationDate
				).setTableName(I_ZZLearnerQctoLearnershipAssessments.Table_Name).setReadonly(true);
		cols.add(col);
		
		tmQctoLearnershipAssessments = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerQctoLearnershipAssessments.Table_Name);
		tmQctoLearnershipAssessments.setViewModel(ViewType.VIEW_GRID);
		tmQctoLearnershipAssessments.setSclass("srd-LearnerAssessment-qctoLearnershipAssessments");
		tmQctoLearnershipAssessments.setRowStyleLogic(row -> {
			X_ZZLearnerQctoLearnershipAssessments a = (X_ZZLearnerQctoLearnershipAssessments) row.getRowData().getDataNullable(I_ZZLearnerQctoLearnershipAssessments.Table_Name);
			return a != null && X_ZZLearnerLearnershipAssessments.ZZASSESSMENTSTATUS_Competent.equals(a.getZZAssessmentStatus()) ? "background-color: rgba(40, 167, 69, 0.2);" : "";
		});
		
		tmQctoLearnershipAssessments.setRowSaveFilter(rowMode -> {
			CheckboxCellModel selectionCell = (CheckboxCellModel)rowMode.get(qctoLearnershipAssessmentsSelectedCol);
			return selectionCell.isChecked();
		});
		
		tmQctoLearnershipAssessments.setBeforeSave((rowDbEventArgs) -> {
			if (!rowDbEventArgs.isRowEven())
				return true;
			
			X_ZZLearnerQctoLearnershipAssessments assessment = (X_ZZLearnerQctoLearnershipAssessments)rowDbEventArgs.row().getRowData().getDataNewWhenNull(I_ZZLearnerQctoLearnershipAssessments.Table_Name);
			
			DateCellModel assessmentDateCell = (DateCellModel)tmAssessmentParam.getRow().get(assessmentDate);
			assessment.setZZAssessmentDate(appendCurrentTimeToDate(assessmentDateCell.getTimestamp()));
			
			ValueAdaptCellModel assessorSelected = (ValueAdaptCellModel) tmAssessmentParam.getRow().get(chooseAssessorCol);
			if (assessorSelected.getValue() == null)
			{
				assessment.setAssessor_ID(0);
				assessment.set_ValueOfColumn(I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZ_SDPAdmin_ID, null);
			}
			else
			{
				int assessorId = (int) assessorSelected.getValue();
				assessment.setAssessor_ID(assessorId);
				int[] assessorIds = PO.getAllIDs("ZZAssessorPerson_v", "AD_User_ID=" + assessorId, null);
				if (assessorIds.length > 0)
				{
					X_ZZAssessorPerson_v assessor = new X_ZZAssessorPerson_v(Env.getCtx(), assessorIds[0], null);
					assessment.set_ValueOfColumn(I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZ_SDPAdmin_ID, assessor.getCreatedBy());
				}
			}

			//Query checkModerationQuery = MTable.get(Env.getCtx(), I_ZZAssessorPerson.Table_Name).createQuery("", null); 

			ValueAdaptCellModel moderationSelected = (ValueAdaptCellModel) tmAssessmentParam.getRow().get(chooseModeratorCol);
			if (moderationSelected.getValue() == null)
			{
				assessment.setModerator_ID(0);
			}
			else
			{
				int moderatorId = (int) moderationSelected.getValue();
				assessment.setModerator_ID(moderatorId);
			}
			
			DateCellModel moderatorDateCell = (DateCellModel)tmAssessmentParam.getRow().get(moderationDatecol);
			assessment.setZZModerationDate(moderatorDateCell.getTimestamp());
			
			CheckboxCellModel rplCell =  (CheckboxCellModel)tmAssessmentParam.getRow().get(rplcol);
			CheckboxCellModel competentCell = (CheckboxCellModel) tmAssessmentParam.getRow().get(competentCol);
			
			if (competentCell.isChecked()) {
				boolean isCompetent = X_ZZLearnerQctoLearnershipAssessments.ZZASSESSMENTSTATUS_Competent.equals(assessment.getZZAssessmentStatus());
				if (isCompetent) {
					assessment.setZZAssessmentStatus(X_ZZLearnerQctoLearnershipAssessments.ZZASSESSMENTSTATUS_NotCompetent);
					assessment.setZZRPL(X_ZZLearnerQctoLearnershipAssessments.ZZRPL_No);
				} else {
					assessment.setZZAssessmentStatus(X_ZZLearnerQctoLearnershipAssessments.ZZASSESSMENTSTATUS_Competent);
				}
			} else if (rplCell.isChecked()) {
				boolean isRpl = X_ZZLearnerQctoLearnershipAssessments.ZZRPL_Yes.equals(assessment.getZZRPL());
				if (isRpl) {
					assessment.setZZRPL(X_ZZLearnerQctoLearnershipAssessments.ZZRPL_No);
					assessment.setZZAssessmentStatus(X_ZZLearnerQctoLearnershipAssessments.ZZASSESSMENTSTATUS_NotCompetent);
				} else {
					assessment.setZZRPL(X_ZZLearnerQctoLearnershipAssessments.ZZRPL_Yes);
					assessment.setZZAssessmentStatus(X_ZZLearnerQctoLearnershipAssessments.ZZASSESSMENTSTATUS_Competent);
				}
			}
			
			X_ZZQctoModule qctoModule = (X_ZZQctoModule)rowDbEventArgs.row().getRowData().getDataNullable(I_ZZQctoModule.Table_Name);
			assessment.setZZQctoModule_ID(qctoModule.getZZQctoModule_ID());
			if (X_ZZLearnerQctoLearnershipAssessments.ZZASSESSMENTSTATUS_Competent.equals(assessment.getZZAssessmentStatus())) {
				assessment.setZZCredits(qctoModule.getZZCredits());
			} else {
				assessment.setZZCredits(0);
			}
			assessment.set_ValueOfColumn(I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID, getCurrentDGProgrammeId());
			if (assessment.getZZDateAssessmentCaptured() == null) {
				assessment.setZZDateAssessmentCaptured(new Timestamp(System.currentTimeMillis()));
			}
			assessment.saveEx(rowDbEventArgs.trxName());
			BindUtils.postNotifyChange(null, null, rowDbEventArgs.row(), "rowStyle");
			// assessment.setZZAssessmentStatus(null)
			//assessment.setZZAssessmentStatus()
			//assessment.setZZPreviouslyAchieved(null)
			return true;
		});
		
		
	}
	
	CheckboxColumnModel qctoArtisansAssessmentsSelectedCol;

	public void initQctoArtisansAssessments()
	{
		List<ColumnModel> cols = new ArrayList<>();

		qctoArtisansAssessmentsSelectedCol = CheckboxCellModel.getCheckboxColModel("", null);
		cols.add(qctoArtisansAssessmentsSelectedCol);

		ColumnModel col = CellModel.getColModelForLabel(
														MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleCode),
														I_ZZQctoModule.COLUMNNAME_ZZModuleCode).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleTitle),
											I_ZZQctoModule.COLUMNNAME_ZZModuleTitle).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		ColumnModel statusCol = getAssessmentStatusColModel(I_ZZLearnerQCTOArtisansAssessments.Table_Name,
															I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_ZZAssessmentStatus);
		cols.add(statusCol);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZCredits),
											I_ZZQctoModule.COLUMNNAME_ZZCredits).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleType),
											I_ZZQctoModule.COLUMNNAME_ZZModuleType).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel("Trade Test No.", I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_Trade_Test_Number).setTableName(
																																			I_ZZLearnerQCTOArtisansAssessments.Table_Name);
		cols.add(col);

		col = DateCellModel	.getDateColumnModel("Trade Test Date", I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_ZZTradeTestDate).setTableName(
																																				I_ZZLearnerQCTOArtisansAssessments.Table_Name)
							.setReadonly(true);
		cols.add(col);

		col = DateCellModel	.getDateColumnModel("NAMB Conf. Date", I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_Namb_Confirmation_Date).setTableName(
																																						I_ZZLearnerQCTOArtisansAssessments.Table_Name)
							.setReadonly(true);
		cols.add(col);

		tmQctoArtisansAssessments = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerQCTOArtisansAssessments.Table_Name);
		tmQctoArtisansAssessments.setViewModel(ViewType.VIEW_GRID);
		tmQctoArtisansAssessments.setSclass("srd-LearnerAssessment-qctoArtisansAssessments");
		tmQctoArtisansAssessments.setRowStyleLogic(row -> {
			X_ZZLearnerQCTOArtisansAssessments a = (X_ZZLearnerQCTOArtisansAssessments) row.getRowData().getDataNullable(
																															I_ZZLearnerQCTOArtisansAssessments.Table_Name);
			return a != null && X_ZZLearnerQCTOArtisansAssessments.ZZASSESSMENTSTATUS_Competent.equals(a.getZZAssessmentStatus())
																																	? "background-color: rgba(40, 167, 69, 0.2);"
																																	: "";
		});

		tmQctoArtisansAssessments.setRowSaveFilter(rowMode -> {
			CheckboxCellModel selectionCell = (CheckboxCellModel) rowMode.get(qctoArtisansAssessmentsSelectedCol);
			return selectionCell.isChecked();
		});

		tmQctoArtisansAssessments.setBeforeSave((rowDbEventArgs) -> {
			if (!rowDbEventArgs.isRowEven())
				return true;

			X_ZZLearnerQCTOArtisansAssessments assessment = (X_ZZLearnerQCTOArtisansAssessments) rowDbEventArgs.row().getRowData().getDataNewWhenNull(
																																						I_ZZLearnerQCTOArtisansAssessments.Table_Name);

			if (assessment.get_ValueAsInt(I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID) == 0)
			{
				assessment.set_ValueOfColumn(I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID, getCurrentDGProgrammeId());
			}

			X_ZZQctoModule module = (X_ZZQctoModule) rowDbEventArgs.row().getRowData().getDataNullable(I_ZZQctoModule.Table_Name);
			if (assessment.getZZQctoModule_ID() == 0 && module != null)
			{
				assessment.setZZQctoModule_ID(module.getZZQctoModule_ID());
			}

			CheckboxCellModel compCell = (CheckboxCellModel) tmAssessmentParam.getRow().get(competentCol);
			if (compCell != null && compCell.isChecked())
			{
				boolean isCompetent = X_ZZLearnerQCTOArtisansAssessments.ZZASSESSMENTSTATUS_Competent.equals(assessment.getZZAssessmentStatus());
				if (isCompetent)
				{
					assessment.setZZAssessmentStatus(X_ZZLearnerQCTOArtisansAssessments.ZZASSESSMENTSTATUS_NotCompetent);
				}
				else
				{
					assessment.setZZAssessmentStatus(X_ZZLearnerQCTOArtisansAssessments.ZZASSESSMENTSTATUS_Competent);
				}
			}

			CellModel tradeTestCell = (CellModel) tmAssessmentParam.getRow().get(tradeTestNumberCol);
			DateCellModel tradeTestDateCell = (DateCellModel) tmAssessmentParam.getRow().get(tradeTestDateCol);
			DateCellModel dateCell = (DateCellModel) tmAssessmentParam.getRow().get(nambConfirmationDateCol);

			boolean hasTradeNum = tradeTestCell != null && tradeTestCell.getValue() != null && !tradeTestCell.getValue().toString().trim().isEmpty();
			boolean hasTradeDate = tradeTestDateCell != null && tradeTestDateCell.getTimestamp() != null;
			boolean hasNambDate = dateCell != null && dateCell.getTimestamp() != null;

			if (hasTradeNum)
			{
				assessment.setTrade_Test_Number((tradeTestCell.getValue().toString()));
			}
			else
			{
				assessment.setTrade_Test_Number(null);
			}

			if (hasTradeDate)
			{
				assessment.setZZTradeTestDate(tradeTestDateCell.getTimestamp());
			}
			else
			{
				assessment.setZZTradeTestDate(null);
			}

			if (hasNambDate)
			{
				assessment.setNamb_Confirmation_Date(dateCell.getTimestamp());
				assessment.setNamb_Confirmation(true);
			}
			else
			{
				assessment.setNamb_Confirmation_Date(null);
				assessment.setNamb_Confirmation(false);
			}
			if (assessment.getZZDateAssessmentCaptured() == null)
			{
				assessment.setZZDateAssessmentCaptured(new Timestamp(System.currentTimeMillis()));
			}

			assessment.saveEx(rowDbEventArgs.trxName());
			BindUtils.postNotifyChange(null, null, rowDbEventArgs.row(), "rowStyle");
			return true;
		});
	}
	
	private TableModel tmQctoLearnershipAssessments;
	private TableModel tmAssessmentParam;
	
	public TableModel getTmAssessmentParam() {
		return tmAssessmentParam;
	}
	
	TableModel					tmQctoArtisansAssessments;
	TableModel					tmQCTOSkillsAssessments;
	X_ZZSkillsProgramme			skillsProgramme;
	TableModel					tmSkillsProgrammeAssessments;
	CheckboxColumnModel			skillsProgrammeAssessmentsSelectedCol;
	TableModel					tmLearnershipAssessments;
	
	
	public void initQctoSkillsAssessments()
	{
		List<ColumnModel> cols = new ArrayList<>();

		qctoLearnershipAssessmentsSelectedCol = CheckboxCellModel.getCheckboxColModel("", null);
		cols.add(qctoLearnershipAssessmentsSelectedCol);

		ColumnModel col = CellModel.getColModelForLabel(
														MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleCode),
														I_ZZQctoModule.COLUMNNAME_ZZModuleCode).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleTitle),
											I_ZZQctoModule.COLUMNNAME_ZZModuleTitle).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = getAssessmentStatusColModel(I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name, I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_ZZAssessmentStatus);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZCredits),
											I_ZZQctoModule.COLUMNNAME_ZZCredits).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleType),
											I_ZZQctoModule.COLUMNNAME_ZZModuleType).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);



		col = getBooleanColModel(MasterUtil.getNameOfColTranslated(I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name, I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_ZZRPL), I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name, I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_ZZRPL);
		cols.add(col);
		
		col = getBooleanColModel("Prev.\nAchieved", I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name, I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_Is_Previously_Achieved);
		cols.add(col);


		col = getPersonColModel(I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name, I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_Assessor_ID);
		cols.add(col);

		col = DateCellModel	.getDateColumnModel(
												MasterUtil.getNameOfColTranslated(	I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name,
																					I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_Assessment_Date),
												I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_Assessment_Date).setTableName(
																																	I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name)
							.setReadonly(true);
		cols.add(col);

		col = getPersonColModel(I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name, I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_Moderator_ID);
		cols.add(col);

		col = DateCellModel	.getDateColumnModel(
												MasterUtil.getNameOfColTranslated(	I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name,
																					I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_Moderation_Date),
												I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_Moderation_Date).setTableName(
																																	I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name)
							.setReadonly(true);
		cols.add(col);

		tmQCTOSkillsAssessments = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name);
		tmQCTOSkillsAssessments.setViewModel(ViewType.VIEW_GRID);
		tmQCTOSkillsAssessments.setSclass("srd-LearnerAssessment-qctoSkillsProgrammeAssessments");
		tmQCTOSkillsAssessments.setRowStyleLogic(row -> {
			X_ZZLearnerQCTOSkillsProgrammeAssessments a = (X_ZZLearnerQCTOSkillsProgrammeAssessments) row.getRowData().getDataNullable(I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name);
			return a != null && X_ZZLearnerQCTOSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_Competent.equals(a.getZZAssessmentStatus()) ? "background-color: rgba(40, 167, 69, 0.2);" : "";
		});

		tmQCTOSkillsAssessments.setRowSaveFilter(rowMode -> {
			CheckboxCellModel selectionCell = (CheckboxCellModel) rowMode.get(qctoLearnershipAssessmentsSelectedCol);
			return selectionCell.isChecked();
		});

		tmQCTOSkillsAssessments.setBeforeSave((rowDbEventArgs) -> {
			if (!rowDbEventArgs.isRowEven())
				return true;

			X_ZZLearnerQCTOSkillsProgrammeAssessments assessment = (X_ZZLearnerQCTOSkillsProgrammeAssessments) rowDbEventArgs	.row().getRowData()
																																.getDataNewWhenNull(I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name);

			DateCellModel assessmentDateCell = (DateCellModel) tmAssessmentParam.getRow().get(assessmentDate);
			assessment.setAssessment_Date(appendCurrentTimeToDate(assessmentDateCell.getTimestamp()));

			ValueAdaptCellModel assessorSelected = (ValueAdaptCellModel) tmAssessmentParam.getRow().get(chooseAssessorCol);
			if (assessorSelected.getValue() == null)
			{
				assessment.setAssessor_ID(0);
				assessment.set_ValueOfColumn(I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_ZZ_SDPAdmin_ID, null);
			}
			else
			{
				int assessorId = (int) assessorSelected.getValue();
				assessment.setAssessor_ID(assessorId);
				int[] assessorIds = PO.getAllIDs("ZZAssessorPerson_v", "AD_User_ID=" + assessorId, null);
				if (assessorIds.length > 0)
				{
					X_ZZAssessorPerson_v assessor = new X_ZZAssessorPerson_v(Env.getCtx(), assessorIds[0], null);
					assessment.set_ValueOfColumn(I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_ZZ_SDPAdmin_ID, assessor.getCreatedBy());
				}
			}

			ValueAdaptCellModel moderationSelected = (ValueAdaptCellModel) tmAssessmentParam.getRow().get(chooseModeratorCol);
			if (moderationSelected.getValue() == null)
			{
				assessment.setModerator_ID(0);
			}
			else
			{
				int moderatorId = (int) moderationSelected.getValue();
				assessment.setModerator_ID(moderatorId);
			}

			DateCellModel moderatorDateCell = (DateCellModel) tmAssessmentParam.getRow().get(moderationDatecol);
			assessment.setModeration_Date(moderatorDateCell.getTimestamp());

			// Assessment Status ID and RPL (which are boolean / int in this table)
			CheckboxCellModel rplCell = (CheckboxCellModel) tmAssessmentParam.getRow().get(rplcol);

			CheckboxCellModel competentCell = (CheckboxCellModel) tmAssessmentParam.getRow().get(competentCol);
			if (competentCell.isChecked()) {
				boolean isCompetent = X_ZZLearnerQCTOSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_Competent.equals(assessment.getZZAssessmentStatus());
				if (isCompetent) {
					assessment.setZZAssessmentStatus(X_ZZLearnerQCTOSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_NotCompetent);
					assessment.setZZRPL(false);
				} else {
					assessment.setZZAssessmentStatus(X_ZZLearnerQCTOSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_Competent);
				}
			} else if (rplCell.isChecked()) {
				boolean isRpl = assessment.isZZRPL();
				if (isRpl) {
					assessment.setZZRPL(false);
					assessment.setZZAssessmentStatus(X_ZZLearnerQCTOSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_NotCompetent);
				} else {
					assessment.setZZRPL(true);
					assessment.setZZAssessmentStatus(X_ZZLearnerQCTOSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_Competent);
				}
			}

			X_ZZQctoModule qctoModule = (X_ZZQctoModule) rowDbEventArgs.row().getRowData().getDataNullable(I_ZZQctoModule.Table_Name);
			assessment.setZZQctoModule_ID(qctoModule.getZZQctoModule_ID());
			if (X_ZZLearnerQCTOSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_Competent.equals(assessment.getZZAssessmentStatus())) {
				assessment.setZZCredits(qctoModule.getZZCredits());
			} else {
				assessment.setZZCredits(0);
			}
			assessment.set_ValueOfColumn(I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID, getCurrentDGProgrammeId());
			if (assessment.getDate_Assessment_Captured() == null) {
				assessment.setDate_Assessment_Captured(new Timestamp(System.currentTimeMillis()));
			}
			assessment.saveEx(rowDbEventArgs.trxName());
			BindUtils.postNotifyChange(null, null, rowDbEventArgs.row(), "rowStyle");
			return true;
		});
	}

	public TableModel getTmLearnerAssessments()
	{
		if (isInterventionQCTOArtisans())
			return tmQctoArtisansAssessments;
		else if (isInterventionQCTOLearnerships())
			return tmQctoLearnershipAssessments;
		else if (isInterventionQCTOSkills())
			return tmQCTOSkillsAssessments;
		else if (isInterventionSkillsProgrammes())
			return tmSkillsProgrammeAssessments;
		else if (isInterventionLearnerships())
			return tmLearnershipAssessments;
		else
			throw new AdempiereException("Not Yet suport program");
	}
	
	public TableModel getTmLearnerProgram()
	{
		return tmLearnerDGProgramme;
	}

	
	void initSkillsProgrammeAssessments() {
		List<ColumnModel> cols = new ArrayList<>();

		skillsProgrammeAssessmentsSelectedCol = CheckboxCellModel.getCheckboxColModel("", null);
		cols.add(skillsProgrammeAssessmentsSelectedCol);

		ColumnModel col = CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZUnitStandard.Table_Name, I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardCode),
				I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardCode).setTableName(I_ZZUnitStandard.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZUnitStandard.Table_Name, I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardTitle),
				I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardTitle).setTableName(I_ZZUnitStandard.Table_Name);
		cols.add(col);
		
		col = getAssessmentStatusColModel(I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_ZZAssessmentStatus);
		cols.add(col);
		col = CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZUnitStandard.Table_Name, I_ZZUnitStandard.COLUMNNAME_ZZCredits),
				I_ZZUnitStandard.COLUMNNAME_ZZCredits).setTableName(I_ZZUnitStandard.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZSkillsProgrammeUnitStandard.Table_Name, I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZUnitStandardType),
				I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZUnitStandardType).setTableName(I_ZZSkillsProgrammeUnitStandard.Table_Name);
		cols.add(col);



		col = getBooleanColModel(MasterUtil.getNameOfColTranslated(I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_ZZRPL), I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_ZZRPL);
		cols.add(col);

		col = getBooleanColModel("Prev.\nAchieved", I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_ZZIsPreviouslyAchieved);
		cols.add(col);


		col = getPersonColModel(I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_Assessor_ID);
		cols.add(col);

		col = DateCellModel.getDateColumnModel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_Assessment_Date),
				I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_Assessment_Date).setTableName(I_ZZLearnerSkillsProgrammeAssessments.Table_Name).setReadonly(true);
		cols.add(col);

		col = getPersonColModel(I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_Moderator_ID);
		cols.add(col);

		col = DateCellModel.getDateColumnModel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_Moderation_Date),
				I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_Moderation_Date).setTableName(I_ZZLearnerSkillsProgrammeAssessments.Table_Name).setReadonly(true);
		cols.add(col);

		tmSkillsProgrammeAssessments = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerSkillsProgrammeAssessments.Table_Name);
		tmSkillsProgrammeAssessments.setViewModel(ViewType.VIEW_GRID);
		tmSkillsProgrammeAssessments.setSclass("srd-LearnerAssessment-skillsProgrammeAssessments");
		tmSkillsProgrammeAssessments.setRowStyleLogic(row -> {
			X_ZZLearnerSkillsProgrammeAssessments a = (X_ZZLearnerSkillsProgrammeAssessments) row.getRowData().getDataNullable(I_ZZLearnerSkillsProgrammeAssessments.Table_Name);
			return a != null && X_ZZLearnerSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_Competent.equals(a.getZZAssessmentStatus()) ? "background-color: rgba(40, 167, 69, 0.2);" : "";
		});

		tmSkillsProgrammeAssessments.setRowSaveFilter(rowMode -> {
			CheckboxCellModel selectionCell = (CheckboxCellModel) rowMode.get(skillsProgrammeAssessmentsSelectedCol);
			return selectionCell != null && selectionCell.isChecked();
		});

		tmSkillsProgrammeAssessments.setBeforeSave((rowDbEventArgs) -> {
			if (!rowDbEventArgs.isRowEven())
				return true;

			X_ZZLearnerSkillsProgrammeAssessments assessment = (X_ZZLearnerSkillsProgrammeAssessments) rowDbEventArgs.row().getRowData().getDataNewWhenNull(I_ZZLearnerSkillsProgrammeAssessments.Table_Name);

			DateCellModel assessorDateCell = (DateCellModel) tmAssessmentParam.getRow().get(assessmentDate);
			assessment.setAssessment_Date(appendCurrentTimeToDate(assessorDateCell.getTimestamp()));

			ValueAdaptCellModel assessorSelected = (ValueAdaptCellModel) tmAssessmentParam.getRow().get(chooseAssessorCol);
			if (assessorSelected.getValue() == null) {
				assessment.setAssessor_ID(0);
				assessment.set_ValueOfColumn(I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_ZZ_SDPAdmin_ID, null);
			} else {
				int assessorId = (int) assessorSelected.getValue();
				assessment.setAssessor_ID(assessorId);
				int[] assessorIds = PO.getAllIDs("ZZAssessorPerson_v", "AD_User_ID=" + assessorId, null);
				if (assessorIds.length > 0)
				{
					X_ZZAssessorPerson_v assessor = new X_ZZAssessorPerson_v(Env.getCtx(), assessorIds[0], null);
					assessment.set_ValueOfColumn(I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_ZZ_SDPAdmin_ID, assessor.getCreatedBy());
				}
			}

			ValueAdaptCellModel moderationSelected = (ValueAdaptCellModel) tmAssessmentParam.getRow().get(chooseModeratorCol);
			if (moderationSelected.getValue() == null) {
				assessment.setModerator_ID(0);
			} else {
				int moderatorId = (int) moderationSelected.getValue();
				assessment.setModerator_ID(moderatorId);
			}

			DateCellModel moderatorDateCell = (DateCellModel) tmAssessmentParam.getRow().get(moderationDatecol);
			assessment.setModeration_Date(moderatorDateCell.getTimestamp());

			CheckboxCellModel rplCell = (CheckboxCellModel) tmAssessmentParam.getRow().get(rplcol);

			CheckboxCellModel competentCell = (CheckboxCellModel) tmAssessmentParam.getRow().get(competentCol);
			if (competentCell.isChecked()) {
				boolean isCompetent = X_ZZLearnerSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_Competent.equals(assessment.getZZAssessmentStatus());
				if (isCompetent) {
					assessment.setZZAssessmentStatus(X_ZZLearnerSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_NotCompetent);
					assessment.setZZRPL(false);
				} else {
					assessment.setZZAssessmentStatus(X_ZZLearnerSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_Competent);
				}
			} else if (rplCell.isChecked()) {
				boolean isRpl = assessment.isZZRPL();
				if (isRpl) {
					assessment.setZZRPL(false);
					assessment.setZZAssessmentStatus(X_ZZLearnerSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_NotCompetent);
				} else {
					assessment.setZZRPL(true);
					assessment.setZZAssessmentStatus(X_ZZLearnerSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_Competent);
				}
			}

			X_ZZSkillsProgrammeUnitStandard unitStandard = (X_ZZSkillsProgrammeUnitStandard) rowDbEventArgs.row().getRowData().getDataNullable(I_ZZSkillsProgrammeUnitStandard.Table_Name);
			assessment.setZZUnitStandard_ID(unitStandard.getZZUnitStandard_ID());
			X_ZZUnitStandard std = (X_ZZUnitStandard) rowDbEventArgs.row().getRowData().getDataNullable(I_ZZUnitStandard.Table_Name);
			if (X_ZZLearnerSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_Competent.equals(assessment.getZZAssessmentStatus())) {
				assessment.setZZCredits(std != null ? std.getZZCredits() : 0);
			} else {
				assessment.setZZCredits(0);
			}
			assessment.set_ValueOfColumn(I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID, getCurrentDGProgrammeId());
			if (assessment.getDate_Assessment_Captured() == null) {
				assessment.setDate_Assessment_Captured(new Timestamp(System.currentTimeMillis()));
			}
			assessment.saveEx(rowDbEventArgs.trxName());
			BindUtils.postNotifyChange(null, null, rowDbEventArgs.row(), "rowStyle");
			return true;
		});
	}
	CheckboxColumnModel learnershipAssessmentsSelectedCol;

	public void initLearnershipAssessments()
	{
		List<ColumnModel> cols = new ArrayList<>();

		learnershipAssessmentsSelectedCol = CheckboxCellModel.getCheckboxColModel(
																					"", null);
		cols.add(learnershipAssessmentsSelectedCol);

		ColumnModel col = CellModel.getColModelForLabel(
														MasterUtil.getNameOfColTranslated(	I_ZZUnitStandard.Table_Name,
																							I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardCode),
														I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardCode).setTableName(I_ZZUnitStandard.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZUnitStandard.Table_Name, I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardTitle),
											I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardTitle).setTableName(I_ZZUnitStandard.Table_Name);
		cols.add(col);

		col = getAssessmentStatusColModel(I_ZZLearnerLearnershipAssessments.Table_Name, I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZAssessmentStatus);
		cols.add(col);



		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZUnitStandard.Table_Name, I_ZZUnitStandard.COLUMNNAME_ZZCredits),
											I_ZZUnitStandard.COLUMNNAME_ZZCredits).setTableName(I_ZZUnitStandard.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(	I_ZZLearnershipUnitStandard.Table_Name,
																				I_ZZLearnershipUnitStandard.COLUMNNAME_ZZUnitStandardType),
											I_ZZLearnershipUnitStandard.COLUMNNAME_ZZUnitStandardType).setTableName(I_ZZLearnershipUnitStandard.Table_Name);
		cols.add(col);



		col = getBooleanColModel(MasterUtil.getNameOfColTranslated(I_ZZLearnerLearnershipAssessments.Table_Name, I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZRPL), I_ZZLearnerLearnershipAssessments.Table_Name, I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZRPL);
		cols.add(col);

		col = getBooleanColModel("Prev.\nAchieved", I_ZZLearnerLearnershipAssessments.Table_Name, I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZIsPreviouslyAchieved);
		cols.add(col);

		col = getPersonColModel(I_ZZLearnerLearnershipAssessments.Table_Name, I_ZZLearnerLearnershipAssessments.COLUMNNAME_Assessor_ID);
		cols.add(col);

		col = DateCellModel	.getDateColumnModel(
												MasterUtil.getNameOfColTranslated(	I_ZZLearnerLearnershipAssessments.Table_Name,
																					I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZAssessmentDate),
												I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZAssessmentDate).setTableName(
																															I_ZZLearnerLearnershipAssessments.Table_Name)
							.setReadonly(true);
		cols.add(col);

		col = getPersonColModel(I_ZZLearnerLearnershipAssessments.Table_Name, I_ZZLearnerLearnershipAssessments.COLUMNNAME_Moderator_ID);
		cols.add(col);

		col = DateCellModel	.getDateColumnModel(
												MasterUtil.getNameOfColTranslated(	I_ZZLearnerLearnershipAssessments.Table_Name,
																					I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZModerationDate),
												I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZModerationDate).setTableName(
																															I_ZZLearnerLearnershipAssessments.Table_Name)
							.setReadonly(true);
		cols.add(col);

		tmLearnershipAssessments = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerLearnershipAssessments.Table_Name);
		tmLearnershipAssessments.setViewModel(ViewType.VIEW_GRID);
		tmLearnershipAssessments.setSclass("srd-LearnerAssessment-learnershipAssessments");
		tmLearnershipAssessments.setRowStyleLogic(row -> {
			X_ZZLearnerLearnershipAssessments a = (X_ZZLearnerLearnershipAssessments) row.getRowData().getDataNullable(I_ZZLearnerLearnershipAssessments.Table_Name);
			return a != null && X_ZZLearnerLearnershipAssessments.ZZASSESSMENTSTATUS_Competent.equals(a.getZZAssessmentStatus()) ? "background-color: rgba(40, 167, 69, 0.2);" : "";
		});

		tmLearnershipAssessments.setRowSaveFilter(rowMode -> {
			CheckboxCellModel selectionCell = (CheckboxCellModel) rowMode.get(learnershipAssessmentsSelectedCol);
			return selectionCell != null && selectionCell.isChecked();
		});

		tmLearnershipAssessments.setBeforeSave((rowDbEventArgs) -> {
			if (!rowDbEventArgs.isRowEven())
				return true;

			X_ZZLearnerLearnershipAssessments assessment = (X_ZZLearnerLearnershipAssessments) rowDbEventArgs.row().getRowData().getDataNewWhenNull(
																																					I_ZZLearnerLearnershipAssessments.Table_Name);

			DateCellModel assessorDateCell = (DateCellModel) tmAssessmentParam.getRow().get(assessmentDate);
			assessment.setZZAssessmentDate(appendCurrentTimeToDate(assessorDateCell.getTimestamp()));

			ValueAdaptCellModel assessorSelected = (ValueAdaptCellModel) tmAssessmentParam.getRow().get(chooseAssessorCol);
			if (assessorSelected.getValue() == null)
			{
				assessment.setAssessor_ID(0);
				assessment.set_ValueOfColumn(I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZ_SDPAdmin_ID, null);
			}
			else
			{
				int assessorId = (int) assessorSelected.getValue();
				assessment.setAssessor_ID(assessorId);
				int[] assessorIds = PO.getAllIDs("ZZAssessorPerson_v", "AD_User_ID=" + assessorId, null);
				if (assessorIds.length > 0)
				{
					X_ZZAssessorPerson_v assessor = new X_ZZAssessorPerson_v(Env.getCtx(), assessorIds[0], null);
					assessment.set_ValueOfColumn(I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZ_SDPAdmin_ID, assessor.getCreatedBy());
				}
			}

			ValueAdaptCellModel moderationSelected = (ValueAdaptCellModel) tmAssessmentParam.getRow().get(chooseModeratorCol);
			if (moderationSelected.getValue() == null)
			{
				assessment.setModerator_ID(0);
			}
			else
			{
				int moderatorId = (int) moderationSelected.getValue();
				assessment.setModerator_ID(moderatorId);
			}

			DateCellModel moderatorDateCell = (DateCellModel) tmAssessmentParam.getRow().get(moderationDatecol);
			assessment.setZZModerationDate(moderatorDateCell.getTimestamp());

			CheckboxCellModel rplCell = (CheckboxCellModel) tmAssessmentParam.getRow().get(rplcol);
			CheckboxCellModel competentCell = (CheckboxCellModel) tmAssessmentParam.getRow().get(competentCol);
			if (competentCell.isChecked()) {
				boolean isCompetent = X_ZZLearnerLearnershipAssessments.ZZASSESSMENTSTATUS_Competent.equals(assessment.getZZAssessmentStatus());
				if (isCompetent) {
					assessment.setZZAssessmentStatus(X_ZZLearnerLearnershipAssessments.ZZASSESSMENTSTATUS_NotCompetent);
					assessment.setZZRPL(X_ZZLearnerLearnershipAssessments.ZZRPL_No);
				} else {
					assessment.setZZAssessmentStatus(X_ZZLearnerLearnershipAssessments.ZZASSESSMENTSTATUS_Competent);
				}
			} else if (rplCell.isChecked()) {
				boolean isRpl = X_ZZLearnerLearnershipAssessments.ZZRPL_Yes.equals(assessment.getZZRPL());
				if (isRpl) {
					assessment.setZZRPL(X_ZZLearnerLearnershipAssessments.ZZRPL_No);
					assessment.setZZAssessmentStatus(X_ZZLearnerLearnershipAssessments.ZZASSESSMENTSTATUS_NotCompetent);
				} else {
					assessment.setZZRPL(X_ZZLearnerLearnershipAssessments.ZZRPL_Yes);
					assessment.setZZAssessmentStatus(X_ZZLearnerLearnershipAssessments.ZZASSESSMENTSTATUS_Competent);
				}
			}

			X_ZZUnitStandard std = (X_ZZUnitStandard) rowDbEventArgs.row().getRowData().getDataNullable(I_ZZUnitStandard.Table_Name);
			assessment.setZZUnitStandard_ID(std.getZZUnitStandard_ID());
			if (X_ZZLearnerLearnershipAssessments.ZZASSESSMENTSTATUS_Competent.equals(assessment.getZZAssessmentStatus())) {
				assessment.setZZCredits(std.getZZCredits());
			}
			else
			{
				assessment.setZZCredits(0);
			}
			assessment.set_ValueOfColumn(I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID, getCurrentDGProgrammeId());
			if (assessment.getZZDateAssessmentCaptured() == null) {
				assessment.setZZDateAssessmentCaptured(new Timestamp(System.currentTimeMillis()));
			}
			assessment.saveEx(rowDbEventArgs.trxName());
			BindUtils.postNotifyChange(null, null, rowDbEventArgs.row(), "rowStyle");

			return true;
		});
	}

	private Timestamp appendCurrentTimeToDate(Timestamp selectedDate)
	{
		if (selectedDate == null)
			return null;
		Calendar calDate = Calendar.getInstance();
		calDate.setTime(selectedDate);
		Calendar calTime = Calendar.getInstance();
		calDate.set(Calendar.HOUR_OF_DAY, calTime.get(Calendar.HOUR_OF_DAY));
		calDate.set(Calendar.MINUTE, calTime.get(Calendar.MINUTE));
		calDate.set(Calendar.SECOND, calTime.get(Calendar.SECOND));
		calDate.set(Calendar.MILLISECOND, calTime.get(Calendar.MILLISECOND));
		return new Timestamp(calDate.getTimeInMillis());
	}
}