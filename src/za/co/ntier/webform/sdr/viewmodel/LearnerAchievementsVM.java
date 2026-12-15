package za.co.ntier.webform.sdr.viewmodel;

import java.nio.file.Files;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.util.ProcessUtil;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.window.Dialog;
import org.compiere.model.MPInstance;
import org.compiere.model.MProcess;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.model.X_AD_Process;
import org.compiere.process.ProcessInfo;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.ValueNamePair;
import org.zkoss.bind.BindUtils;
import org.zkoss.bind.annotation.ExecutionArgParam;
import org.zkoss.bind.annotation.Init;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.SelectEvent;
import org.zkoss.zul.Filedownload;
import org.zkoss.zul.Listbox;
import org.zkoss.zul.Listitem;
import org.zkoss.zul.Window;

import za.co.ntier.api.model.I_ZZCompletedAssessments_v;
import za.co.ntier.api.model.I_ZZLearnerDGProgramme;
import za.co.ntier.api.model.I_ZZLearnerLearnershipAssessments;
import za.co.ntier.api.model.I_ZZLearnerQCTOArtisansAssessments;
import za.co.ntier.api.model.I_ZZLearnerQCTOSkillsProgrammeAssessments;
import za.co.ntier.api.model.I_ZZLearnerQctoLearnershipAssessments;
import za.co.ntier.api.model.I_ZZLearnerSkillsProgrammeAssessments;
import za.co.ntier.api.model.I_ZZLearner_v;
import za.co.ntier.api.model.I_ZZLearnershipUnitStandard;
import za.co.ntier.api.model.I_ZZQctoModule;
import za.co.ntier.api.model.I_ZZQctoSkillsProgrammeModule;
import za.co.ntier.api.model.I_ZZSkillsProgrammeUnitStandard;
import za.co.ntier.api.model.I_ZZUnitStandard;
import za.co.ntier.api.model.X_ZZAssessorPerson_v;
import za.co.ntier.api.model.X_ZZCompletedAssessments_v;
import za.co.ntier.api.model.X_ZZLearner;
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
import za.co.ntier.webform.sdr.component.bean.RowModel.RowData;
import za.co.ntier.webform.sdr.component.bean.TableModel;
import za.co.ntier.webform.sdr.component.bean.TableModel.ViewType;
import za.co.ntier.webform.sdr.component.bean.cell.CheckboxCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.ListCellModel;
import za.co.ntier.webform.sdr.component.bean.cell.ValueAdaptCellModel;
import za.co.ntier.webform.sdr.component.bean.column.CheckboxColumnModel;
import za.co.ntier.webform.sdr.component.bean.column.ListColumnModel;
import za.co.ntier.webform.sdr.component.bean.column.ValueAdaptColumnModel;

public class LearnerAchievementsVM extends StepAppVM
{
	private TableModel	tmLearnerSelection;
	private TableModel	tmLearnerSelectionInfo;
	ValueNamePair		selectedIntervention;

	private boolean		canDownload;

	public boolean isCanDownload()
	{
		return canDownload;
	}

	public void downloadCertificate(CellModel cellModel)
	{
		try {
			PO po = cellModel.getRowModel().getRowData().getDataNullable(I_ZZCompletedAssessments_v.Table_Name);
			if (po == null || po.get_ID() <= 0) {
				MasterUtil.showInfoDialog("Please select an assessment to download.", null);
				return;
			}
			
			int recordId = po.get_ID();
			int processId = DB.getSQLValue(null, "SELECT " + X_AD_Process.COLUMNNAME_AD_Process_ID + " FROM " + X_AD_Process.Table_Name + " WHERE " + X_AD_Process.COLUMNNAME_Value + " = ?", "GenerateSORProcess");
			if (processId <= 0) {
				MasterUtil.showInfoDialog("Process not found! Please log in as System Administrator and create a Report & Process record with Search Key: GenerateSORProcess", null);
				return;
			}

			MProcess proc = new MProcess(Env.getCtx(), processId, null);
			ProcessInfo pi = new ProcessInfo(proc.getName(), processId, po.get_Table_ID(), recordId);
			pi.setClassName(proc.getClassname());
			pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
			pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));

			MPInstance instance = new MPInstance(Env.getCtx(), processId, po.get_Table_ID(), recordId, null);
			instance.saveEx();
			pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
			
			Trx trx = null;
			try {
				trx = Trx.get(Trx.createTrxName("SOR"), true);
				boolean success = ProcessUtil.startJavaProcess(Env.getCtx(), pi, trx);
				
				if (success && pi.getExportFile() != null) {
					
					String idPassport = learnerSelected.getZZ_ID_Passport_No();
					if (idPassport == null || idPassport.isBlank())
					{
						idPassport = learnerSelected.getZZOtherIDNo();
					}
					
					String interventionName = selectedIntervention != null ? selectedIntervention.getValue().replaceAll(" ", "") : "Program";
					String fileName = "SOR_" + interventionName + "_" + idPassport + ".pdf";
					
					byte[] pdfBytes = Files.readAllBytes(pi.getExportFile().toPath());
					Filedownload.save(pdfBytes, "application/pdf", fileName);
				} else {
					MasterUtil.showInfoDialog("Process failed: " + pi.getSummary(), null);
				}
			} finally {
				if (trx != null) trx.close();
			}

		} catch (Exception e) {
			MasterUtil.showInfoDialog("Error generating SOR: " + e.getMessage(), null);
		}
	}



	public TableModel getTmLearnerSelectionInfo()
	{
		return tmLearnerSelectionInfo;
	}

	public void setTmLearnerSelectionInfo(TableModel tmLearnerSelectionInfo)
	{
		this.tmLearnerSelectionInfo = tmLearnerSelectionInfo;
	}

	@Override
	public List<String> getSteps()
	{
		List<String> parentSteps = super.getSteps();
		if (parentSteps != null && parentSteps.contains("assessment"))
		{
			return Arrays.asList("selectAssessment", "assessment");
		}
		return parentSteps;
	}

	public TableModel getTmLearnerSelection()
	{
		return tmLearnerSelection;
	}

	public TableModel getTmInterventionSelection()
	{
		return tmInterventionSelection;
	}

	public void setTmLearnerSelection(TableModel tmLearnerSelection)
	{
		this.tmLearnerSelection = tmLearnerSelection;
	}

	private int adminBpId;

	@Init(superclass = true)
	public void init(@ExecutionArgParam(WebForm.menuContextInfoKey)
	MenuContextInfo menuContextInfo)
	{
		int loginId = Env.getAD_User_ID(Env.getCtx());
		if (loginId > 0)
		{
			MUser sdpAdmin = new MUser(Env.getCtx(), loginId, null);
			adminBpId = sdpAdmin.getC_BPartner_ID();
		}

		initStep("selectAssessment");
		initLearnerSelection();
		initInterventionSelection();
		initLearnerSelectionInfo();

		if (menuContextInfo != null && menuContextInfo.getRecordID() > 0)
		{
			int learnerId = menuContextInfo.getRecordID();
			learnerSelected = new X_ZZLearner_v(Env.getCtx(), learnerId, null);
			tmLearnerSelectionInfo.reset(learnerSelected);

			// Set the value in the search cell so it visually appears
			if (tmLearnerSelection != null && tmLearnerSelection.getRow() != null)
			{
				for (ColumnModel col : tmLearnerSelection.getRow().keySet())
				{
					if (col instanceof ValueAdaptColumnModel && Boolean.FALSE.equals(col.getShowTitle()))
					{
						CellModel cell = tmLearnerSelection.getRow().get(col);
						cell.setValue(learnerSelected);
					}
				}
			}
		}
	}

	X_ZZLearner_v learnerSelected;

	boolean isInterventionQCTOArtisans()
	{
		return selectedIntervention != null && "QCTO Artisans".equals(selectedIntervention.getValue());
	}

	boolean isInterventionQCTOLearnerships()
	{
		return selectedIntervention != null && "QCTO Learnerships".equals(selectedIntervention.getValue());
	}

	boolean isInterventionQCTOSkills()
	{
		return selectedIntervention != null && "QCTO Skills Programmes".equals(selectedIntervention.getValue());
	}

	boolean isInterventionSkillsProgrammes()
	{
		return selectedIntervention != null && "Skills Programmes".equals(selectedIntervention.getValue());
	}

	boolean isInterventionLearnerships()
	{
		return selectedIntervention != null && "Learnerships".equals(selectedIntervention.getValue());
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
			return 0;
		}
	}

	X_ZZLearnerDGProgramme			learnerDGProgramme;
	TableModel						tmLearnerDGProgramme;

	X_ZZQctoLearnership				qctoArtisans;
	X_ZZQctoLearnership				qctoLearnership;
	X_ZZLearnership					learnership;
	X_ZZQctoSkillsProgramme			qctoSkills;

	private String buildSdpLearnerFilter()
	{
		if (adminBpId <= 0)
			return "1=0";

		return String.format(
								I_ZZLearner_v.COLUMNNAME_ZZLearner_ID + " IN (" +
								"SELECT " + I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearner_ID +
								" FROM " + I_ZZLearnerDGProgramme.Table_Name +
								" WHERE " + I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID + " = %d)",
								adminBpId);
	}

	public void initLearnerSelection()
	{
		List<ColumnModel> cols = new ArrayList<>();

		ValueAdaptColumnModel chooseLearnerCol = ValueAdaptCellModel.getValueAdaptColumnModel(
																								"Select Learner",
																								null,
																								CellModel.SEARCH_CELL);

		chooseLearnerCol.setShowTitle(false);
		cols.add(chooseLearnerCol);

		chooseLearnerCol.setEventHandle((event, cellModel) -> {
			InfoPanelPara infoPara = InfoPanelPara.getInstance(I_ZZLearner_v.Table_Name, I_ZZLearner_v.COLUMNNAME_ZZLearner_ID);
			String sdpFilter = buildSdpLearnerFilter();
			if (sdpFilter != null && !sdpFilter.isBlank())
			{
				infoPara.setWhereClause(sdpFilter);
			}

			showInfoPanel(infoPara, (obj, infoPanel) -> {
				Object[] objs = (Object[]) obj;
				int learnerIdSelected = (int) objs[0];
				learnerSelected = new X_ZZLearner_v(Env.getCtx(), learnerIdSelected, null);

				tmLearnerSelectionInfo.reset(learnerSelected);

				selectedIntervention = null;
				if (tmInterventionSelection != null && tmInterventionSelection.getRow() != null)
				{
					List<ColumnModel> intCols = tmInterventionSelection.getColumnInfos();
					tmInterventionSelection.getRow().get(intCols.get(0)).setValue(null);
					tmInterventionSelection.getRow().get(intCols.get(1)).setVisible(false);
				}
				initStep("selectAssessment");
				BindUtils.postNotifyChange(null, null, LearnerAchievementsVM.this, "steps");

				// Make intervention table visible by notifying binder
				BindUtils.postNotifyChange(null, null, LearnerAchievementsVM.this, "learnerSelected");
			});
		});

		tmLearnerSelection = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearner_v.Table_Name);
		tmLearnerSelection.setViewModel(ViewType.VIEW_FORM);
		tmLearnerSelection.setSclass("srd-LearnerAssessment-selectLearner");
		tmLearnerSelection.init();
	}

	TableModel tmInterventionSelection;

	public void initInterventionSelection()
	{
		List<ColumnModel> cols = new ArrayList<>();

		List<ValueNamePair> legacyInterventions = MasterUtil.getLkpInterventionList().stream()
															.filter(vnp -> !vnp.getValue().contains("QCTO") || vnp.getValue().equals("QCTO Artisans"))
															.collect(Collectors.toList());

		ListColumnModel<ValueNamePair> interventionListCol = ListCellModel.getListColumnModel(
																								Msg.getElement(Env.getCtx(), "ZZInterventionList"), null,
																								legacyInterventions, title -> {
																									return title.getName();
																								}, title -> {
																									return title.getValue();
																								});
		interventionListCol.setTableName(I_ZZLearner_v.Table_Name);

		interventionListCol.setzClass(ValueNamePair.class).required();
		cols.add(interventionListCol);

		ColumnModel actionCol = CellModel.getColModelForGenericCell("", null, CellModel.BUTTON_CELL);
		actionCol.setShowTitle(false);
		cols.add(actionCol);

		interventionListCol.setEventHandle((event, cellModel) -> {
			@SuppressWarnings("unchecked")
			SelectEvent<Listitem, ValueNamePair> selectEvent = (SelectEvent<Listitem, ValueNamePair>) event;
			selectedIntervention = selectEvent.getSelectedObjects().iterator().next();

			CellModel actionCell = cellModel.getRowModel().get(actionCol);
			actionCol.setTitle("Select " + selectedIntervention.getName());
			actionCell.setVisible(true);
		});

		actionCol.setEventHandle((event, cellModel) -> {
			showInfoPanelForIntervention();
		});

		tmInterventionSelection = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearner_v.Table_Name);
		tmInterventionSelection.setViewModel(ViewType.VIEW_FORM);
		tmInterventionSelection.setSclass("srd-LearnerAssessment-selectIntervention");
		tmInterventionSelection.init();

		tmInterventionSelection.getRow().get(actionCol).setVisible(false);
	}

	public X_ZZLearner_v getLearnerSelected()
	{
		return learnerSelected;
	}

	void initLearnerSelectionInfo()
	{
		List<ColumnModel> cols = new ArrayList<>();

		ColumnModel col = CellModel.getColModelForLabel(
														MasterUtil.getNameOfColTranslated(I_ZZLearner_v.Table_Name, I_ZZLearner_v.COLUMNNAME_ZZFirstName),
														I_ZZLearner_v.COLUMNNAME_ZZFirstName);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZLearner_v.Table_Name, I_ZZLearner_v.COLUMNNAME_Surname),
											I_ZZLearner_v.COLUMNNAME_Surname);
		cols.add(col);

		ValueAdaptColumnModel idCol = ValueAdaptCellModel.getValueAdaptColumnModel(
											MasterUtil.getNameOfColTranslated(I_ZZLearner_v.Table_Name, I_ZZLearner_v.COLUMNNAME_ZZ_ID_Passport_No),
											I_ZZLearner_v.COLUMNNAME_ZZ_ID_Passport_No,
											CellModel.LABEL_CELL);
		idCol.setValueFromDaoAdaptHandle(obj -> {
			String idPassport = (String) obj;
			if (idPassport == null || idPassport.isBlank()) {
				if (learnerSelected != null) {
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

	void showInfoPanelForIntervention()
	{
		if (learnerSelected == null)
		{
			Dialog.warn(0, "Warning", "Please select a learner first.");
			return;
		}
		String programType = getProgramTypeForIntervention();
		if (programType == null)
		{
			Dialog.warn(0, "Warning", "Unsupported intervention selected.");
			return;
		}

		StringBuilder whereClause = new StringBuilder()
				.append(I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearner_ID).append(" = ? AND ")
				.append(I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramType).append(" = ?");
		List<Object> params = new ArrayList<>();
		params.add(learnerSelected.getZZLearner_ID());
		params.add(programType);

		if (adminBpId > 0)
		{
			whereClause.append(" AND ").append(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID).append(" = ?");
			params.add(adminBpId);
		}

		List<PO> records = new Query(Env.getCtx(), I_ZZLearnerDGProgramme.Table_Name, whereClause.toString(), null)
				.setParameters(params)
				.setOnlyActiveRecords(true)
				.list();
		if (records == null || records.isEmpty())
		{
			Dialog.warn(0, "Warning", "No enrolled record found for this learner and intervention.");
			return;
		}

		if (records.size() == 1)
		{
			showAssessmentSteo(records.get(0).get_ID());
			return;
		}

		showProgramSelectionPopup(records);
	}

	private void showProgramSelectionPopup(List<PO> records)
	{
		Window win = new Window();
		win.setTitle("Select Program");
		win.setWidth("550px");
		win.setClosable(true);
		win.setBorder("normal");
		win.setPosition("center");

		Listbox listbox = new Listbox();
		listbox.setEmptyMessage("No programs available");
		for (PO record : records)
		{
			String label = getProgramLabel(record);
			Listitem item = new Listitem(label, record.get_ID());
			listbox.appendChild(item);
		}
		listbox.addEventListener(Events.ON_SELECT, evt -> {
			Listitem selected = listbox.getSelectedItem();
			if (selected != null)
			{
				int selectedId = (Integer) selected.getValue();
				win.detach();
				showAssessmentSteo(selectedId);
			}
		});
		win.appendChild(listbox);
		AEnv.showWindow((org.adempiere.webui.component.Window) win);
	}

	private String getProgramLabel(PO record)
	{
		if (record == null)
			return "";
		try
		{
			String code = record.get_ValueAsString(I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramCode);
			String title = record.get_ValueAsString(I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramTitle);
			if ((code != null && !code.isBlank()) || (title != null && !title.isBlank()))
			{
				return (code != null ? code : "") + (code != null && !code.isBlank() && title != null && !title.isBlank() ? " - " : "") + (title != null ? title : "");
			}

			int progId = parseProgramId(record.get_ValueAsString(I_ZZLearnerDGProgramme.COLUMNNAME_zzlearnerprogram_id));
			if (progId > 0)
			{
				if (isInterventionQCTOArtisans() || isInterventionQCTOLearnerships())
				{
					X_ZZQctoLearnership prog = new X_ZZQctoLearnership(Env.getCtx(), progId, null);
					return prog.getZZLearnershipCode() + " - " + prog.getZZLearnershipTitle();
				}
				else if (isInterventionQCTOSkills())
				{
					X_ZZQctoSkillsProgramme prog = new X_ZZQctoSkillsProgramme(Env.getCtx(), progId, null);
					return prog.getZZSkillsProgrammeCode() + " - " + prog.getZZSkillsProgrammeTitle();
				}
				else if (isInterventionSkillsProgrammes())
				{
					X_ZZSkillsProgramme prog = new X_ZZSkillsProgramme(Env.getCtx(), progId, null);
					return prog.getZZSkillsProgrammeCode() + " - " + prog.getZZSkillsProgrammeTitle();
				}
				else if (isInterventionLearnerships())
				{
					X_ZZLearnership prog = new X_ZZLearnership(Env.getCtx(), progId, null);
					return prog.getZZLearnershipCode() + " - " + prog.getZZLearnershipTitle();
				}
			}
		}
		catch (Exception e)
		{
			// fallback
		}
		return record.toString();
	}

	private void initLearnerDGProgramme()
	{
		List<ColumnModel> cols = new ArrayList<>();

		cols.add(CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerDGProgramme.Table_Name, I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramCode),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramCode)
				.setTableName(I_ZZLearnerDGProgramme.Table_Name));

		cols.add(CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerDGProgramme.Table_Name, I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramTitle),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramTitle)
				.setTableName(I_ZZLearnerDGProgramme.Table_Name));

		cols.add(CellModel.getColModelForLabel(
				MasterUtil.getNameOfColTranslated(I_ZZLearnerDGProgramme.Table_Name, I_ZZLearnerDGProgramme.COLUMNNAME_ZZStudentNumber),
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZStudentNumber)
				.setTableName(I_ZZLearnerDGProgramme.Table_Name));

		cols.add(getReadOnlyDateColModel(I_ZZLearnerDGProgramme.Table_Name, I_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate));
		cols.add(getReadOnlyDateColModel(I_ZZLearnerDGProgramme.Table_Name, I_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate));

		tmLearnerDGProgramme = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerDGProgramme.Table_Name);
		tmLearnerDGProgramme.setViewModel(ViewType.VIEW_GRID);
		tmLearnerDGProgramme.setSclass("srd-LearnerAchievement-learnerLearnership");
	}

	void showAssessmentSteo(int id)
	{
		canDownload = false;

		learnerDGProgramme = new X_ZZLearnerDGProgramme(Env.getCtx(), id, null);
		int dgProgrammeId = learnerDGProgramme.getZZLearnerDGProgramme_ID();
		int masterProgramId = parseProgramId(learnerDGProgramme.getzzlearnerprogram_id());

		if (tmLearnerDGProgramme == null)
			initLearnerDGProgramme();
		tmLearnerDGProgramme.resetMultiPo(List.of(List.of(learnerDGProgramme)));

		if (isInterventionQCTOArtisans())
		{
			qctoArtisans = masterProgramId > 0 ? new X_ZZQctoLearnership(Env.getCtx(), masterProgramId, null) : null;
		}
		else if (isInterventionQCTOLearnerships())
		{
			qctoLearnership = masterProgramId > 0 ? new X_ZZQctoLearnership(Env.getCtx(), masterProgramId, null) : null;
		}
		else if (isInterventionQCTOSkills())
		{
			qctoSkills = masterProgramId > 0 ? new X_ZZQctoSkillsProgramme(Env.getCtx(), masterProgramId, null) : null;
		}
		else if (isInterventionSkillsProgrammes())
		{
			skillsProgramme = masterProgramId > 0 ? new X_ZZSkillsProgramme(Env.getCtx(), masterProgramId, null) : null;
		}
		else if (isInterventionLearnerships())
		{
			learnership = masterProgramId > 0 ? new X_ZZLearnership(Env.getCtx(), masterProgramId, null) : null;
		}

		initLearnerCompletions();

		X_ZZCompletedAssessments_v completedAssessment = dgProgrammeId > 0
				? new Query(Env.getCtx(), X_ZZCompletedAssessments_v.Table_Name,
						I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID + "=?", null)
						.setParameters(dgProgrammeId).first()
				: null;

		boolean isCompleted = false;
		if (completedAssessment != null && !X_ZZLearner.ZZ_DOCSTATUS_Draft.equalsIgnoreCase(completedAssessment.getZZ_DocStatus()))
		{
			if (completedAssessment.get_Value(I_ZZCompletedAssessments_v.COLUMNNAME_ZZFirstName) == null)
			{
				completedAssessment.set_ValueNoCheck(I_ZZCompletedAssessments_v.COLUMNNAME_ZZFirstName, learnerSelected.getZZFirstName());
				completedAssessment.set_ValueNoCheck(I_ZZCompletedAssessments_v.COLUMNNAME_Surname, learnerSelected.getSurname());
				
				String idPassport = learnerSelected.getZZ_ID_Passport_No();
				if (idPassport == null || idPassport.isBlank()) {
					idPassport = learnerSelected.getZZOtherIDNo();
				}
				completedAssessment.set_ValueNoCheck(I_ZZCompletedAssessments_v.COLUMNNAME_ZZ_ID_Passport_No, idPassport);
			}

			List<PO> dummyRow = new ArrayList<>();
			dummyRow.add(completedAssessment);
			tmLearnerCompletions.resetMultiPo(List.of(dummyRow));

			String status = completedAssessment.getZZ_DocStatus();
			isCompleted = (status != null && status.equalsIgnoreCase(X_ZZLearner.ZZ_DOCSTATUS_Completed));
			if (!isCompleted || isInterventionQCTOLearnerships() || isInterventionQCTOSkills())
			{
				tmLearnerCompletions.getRow().get(downloadActionCol).setVisible(false);
			}
			else
			{
				canDownload = true;
			}
		}
		else
		{
			tmLearnerCompletions.resetMultiPo(new ArrayList<>());
			tmLearnerCompletions.getRow().get(downloadActionCol).setVisible(false);
		}

		BindUtils.postNotifyChange(null, null, this, "*");

		if (isInterventionQCTOLearnerships())
		{
			if (tmQctoLearnershipAssessments == null)
			{
				initQctoLearnershipAssessments();
			}

			if (isCompleted)
			{
				int[] moduleIds = DB.getIDsEx(null, String.format(	"SELECT %s FROM %s WHERE %s = ?", X_ZZQctoModule.COLUMNNAME_ZZQctoModule_ID,
																	X_ZZQctoLearnershipModule.Table_Name,
																	X_ZZQctoLearnershipModule.COLUMNNAME_ZZQctoLearnership_ID),
																	qctoLearnership != null ? qctoLearnership.getZZQctoLearnership_ID() : 0);

				if (moduleIds.length == 0) {
					tmQctoLearnershipAssessments.resetMultiPo(new ArrayList<>());
				} else {
				List<Object> ids = Arrays.stream(moduleIds).boxed().collect(Collectors.toList());
				String placeholders = MasterUtil.createPlaceHoldForInClause(ids);

				Query moduleAssessmentsQuery = MTable.get(Env.getCtx(), X_ZZQctoModule.Table_Name).createQuery(
																												String.format(	"%s IN (%s)",
																																X_ZZQctoModule.COLUMNNAME_ZZQctoModule_ID,
																																placeholders), null);
				moduleAssessmentsQuery.setParameters(ids);
				List<PO> modules = moduleAssessmentsQuery.list();

				Query learnerAssessmentsQuery = MTable.get(Env.getCtx(), I_ZZLearnerQctoLearnershipAssessments.Table_Name).createQuery(
																																		String.format(	"%s IN (%s) AND %s = ? AND %s = '%s'",
																																						X_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZQctoModule_ID,
																																						placeholders,
																																						I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID,
																																						X_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZAssessmentStatus,
																																						X_ZZLearnerLearnershipAssessments.ZZASSESSMENTSTATUS_Competent),
																																		null);

				List<Object> learnerAssessmentsParas = new ArrayList<Object>(ids);
				learnerAssessmentsParas.add(dgProgrammeId);
				learnerAssessmentsQuery.setParameters(learnerAssessmentsParas);
				List<PO> learnerAssessments = learnerAssessmentsQuery.list();

				List<List<PO>> loadSavedDatas = RowData.mergedList(modules, learnerAssessments, (po1, po2) -> {
					X_ZZQctoModule module = (X_ZZQctoModule) po1;
					X_ZZLearnerQctoLearnershipAssessments learnerAssessment = (X_ZZLearnerQctoLearnershipAssessments) po2;
					return learnerAssessment.getZZQctoModule_ID() != 0 && learnerAssessment.getZZQctoModule_ID() == module.getZZQctoModule_ID();
				});

				loadSavedDatas = loadSavedDatas.stream().filter(row -> {
					if (row.size() < 2) return false;
					X_ZZLearnerQctoLearnershipAssessments ass = (X_ZZLearnerQctoLearnershipAssessments) row.get(1);
					return ass != null && ass.get_ID() > 0;
				}).collect(Collectors.toList());

				tmQctoLearnershipAssessments.resetMultiPo(loadSavedDatas);
				}
			}
			else
			{
				tmQctoLearnershipAssessments.resetMultiPo(new ArrayList<>());
			}

		}
		else if (isInterventionQCTOArtisans())
		{
			if (tmQctoArtisansAssessments == null)
			{
				initQctoArtisansAssessments();
			}

			if (isCompleted)
			{
				int[] moduleIds = DB.getIDsEx(null, String.format(	"SELECT %s FROM %s WHERE %s = ?", X_ZZQctoModule.COLUMNNAME_ZZQctoModule_ID,
																	X_ZZQctoLearnershipModule.Table_Name,
																	X_ZZQctoLearnershipModule.COLUMNNAME_ZZQctoLearnership_ID),
																	qctoArtisans != null ? qctoArtisans.getZZQctoLearnership_ID() : 0);

				if (moduleIds.length == 0) {
					tmQctoArtisansAssessments.resetMultiPo(new ArrayList<>());
				} else {
				List<Object> ids = Arrays.stream(moduleIds).boxed().collect(Collectors.toList());
				String placeholders = MasterUtil.createPlaceHoldForInClause(ids);

				Query moduleAssessmentsQuery = MTable.get(Env.getCtx(), X_ZZQctoModule.Table_Name).createQuery(
																												String.format(	"%s IN (%s)",
																																X_ZZQctoModule.COLUMNNAME_ZZQctoModule_ID,
																																placeholders), null);
				moduleAssessmentsQuery.setParameters(ids);
				List<PO> modules = moduleAssessmentsQuery.list();

				Query learnerAssessmentsQuery = MTable.get(Env.getCtx(), I_ZZLearnerQCTOArtisansAssessments.Table_Name).createQuery(
																																	String.format(	"%s IN (%s) AND %s = ? AND %s = '%s'",
																																					X_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_ZZQctoModule_ID,
																																					placeholders,
																																					I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID,
																																					X_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_ZZAssessmentStatus,
																																					X_ZZLearnerQCTOArtisansAssessments.ZZASSESSMENTSTATUS_Competent),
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

				loadSavedDatas = loadSavedDatas.stream().filter(row -> {
					if (row.size() < 2) return false;
					X_ZZLearnerQCTOArtisansAssessments ass = (X_ZZLearnerQCTOArtisansAssessments) row.get(1);
					return ass != null && ass.get_ID() > 0;
				}).collect(Collectors.toList());

				tmQctoArtisansAssessments.resetMultiPo(loadSavedDatas);
				}
			}
			else
			{
				tmQctoArtisansAssessments.resetMultiPo(new ArrayList<>());
			}
		}
		else if (isInterventionQCTOSkills())
		{
			if (tmQCTOSkillsAssessments == null)
			{
				initQctoSkillsAssessments();
			}

			if (isCompleted) {
				int[] moduleIds = DB.getIDsEx(null, String.format(	"SELECT %s FROM %s WHERE %s = ?", I_ZZQctoSkillsProgrammeModule.COLUMNNAME_ZZQctoModule_ID,
																	I_ZZQctoSkillsProgrammeModule.Table_Name,
																	I_ZZQctoSkillsProgrammeModule.COLUMNNAME_ZZQctoSkillsProgramme_ID),
																	qctoSkills != null ? qctoSkills.getZZQctoSkillsProgramme_ID() : 0);

				if (moduleIds.length == 0) {
					tmQCTOSkillsAssessments.resetMultiPo(new ArrayList<>());
				} else {
				List<Object> ids = Arrays.stream(moduleIds).boxed().collect(Collectors.toList());
				String placeholders = MasterUtil.createPlaceHoldForInClause(ids);

				Query moduleAssessmentsQuery = MTable.get(Env.getCtx(), X_ZZQctoModule.Table_Name).createQuery(
																												String.format(	"%s IN (%s)",
																																X_ZZQctoModule.COLUMNNAME_ZZQctoModule_ID,
																																placeholders), null);
				moduleAssessmentsQuery.setParameters(ids);
				List<PO> modules = moduleAssessmentsQuery.list();

				Query learnerAssessmentsQuery = MTable.get(Env.getCtx(), I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name).createQuery(
																																			String.format(	"%s IN (%s) AND %s = ? AND %s = '%s'",
																																							I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_ZZQctoModule_ID,
																																							placeholders,
																																							I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID,
																																							I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_ZZAssessmentStatus,
																																							X_ZZLearnerQCTOSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_Competent),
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

				loadSavedDatas = loadSavedDatas.stream().filter(row -> {
					if (row.size() < 2) return false;
					X_ZZLearnerQCTOSkillsProgrammeAssessments ass = (X_ZZLearnerQCTOSkillsProgrammeAssessments) row.get(1);
					return ass != null && ass.get_ID() > 0;
				}).collect(Collectors.toList());

				tmQCTOSkillsAssessments.resetMultiPo(loadSavedDatas);
				}
			} else {
				tmQCTOSkillsAssessments.resetMultiPo(new ArrayList<>());
			}

		}
		else if (isInterventionSkillsProgrammes())
		{
			if (tmSkillsProgrammeAssessments == null)
			{
				initSkillsProgrammeAssessments();
			}

			if (isCompleted) {
				int[] moduleIds = DB.getIDsEx(null, String.format(	"SELECT %s FROM %s WHERE %s = ?", I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZUnitStandard_ID,
																	I_ZZSkillsProgrammeUnitStandard.Table_Name,
																	I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZSkillsProgramme_ID),
																	skillsProgramme != null ? skillsProgramme.getZZSkillsProgramme_ID() : 0);

				if (moduleIds.length == 0) {
					tmSkillsProgrammeAssessments.resetMultiPo(new ArrayList<>());
				} else {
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
																																		I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZSkillsProgramme_ID),
																														null);
				List<Object> junctionParas = new ArrayList<Object>(ids);
				junctionParas.add(skillsProgramme != null ? skillsProgramme.getZZSkillsProgramme_ID() : 0);
				junctionQuery.setParameters(junctionParas);
				List<PO> junctions = junctionQuery.list();

				Query learnerAssessmentsQuery = MTable.get(Env.getCtx(), I_ZZLearnerSkillsProgrammeAssessments.Table_Name).createQuery(
																																		String.format(	"%s IN (%s) AND %s = ? AND %s = '%s'",
																																						I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_ZZUnitStandard_ID,
																																						placeholders,
																																						I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID,
																																						I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_ZZAssessmentStatus,
																																						X_ZZLearnerSkillsProgrammeAssessments.ZZASSESSMENTSTATUS_Competent),
																																		null);

				List<Object> learnerAssessmentsParas = new ArrayList<Object>(ids);
				learnerAssessmentsParas.add(dgProgrammeId);
				learnerAssessmentsQuery.setParameters(learnerAssessmentsParas);
				List<PO> learnerAssessments = learnerAssessmentsQuery.list();

				List<List<PO>> finalLoadSavedDatas = new ArrayList<>();
				for (PO modulePo : modules)
				{
					X_ZZUnitStandard module = (X_ZZUnitStandard) modulePo;

					X_ZZSkillsProgrammeUnitStandard matchingJunction = null;
					for (PO junctionPo : junctions)
					{
						X_ZZSkillsProgrammeUnitStandard junction = (X_ZZSkillsProgrammeUnitStandard) junctionPo;
						if (junction.getZZUnitStandard_ID() != 0 && junction.getZZUnitStandard_ID() == module.getZZUnitStandard_ID())
						{
							matchingJunction = junction;
							break;
						}
					}

					if (matchingJunction != null)
					{
						X_ZZLearnerSkillsProgrammeAssessments matchingAssessment = null;
						for (PO assessmentPo : learnerAssessments)
						{
							X_ZZLearnerSkillsProgrammeAssessments assessment = (X_ZZLearnerSkillsProgrammeAssessments) assessmentPo;
							if (assessment.getZZUnitStandard_ID() != 0 && assessment.getZZUnitStandard_ID() == module.getZZUnitStandard_ID())
							{
								matchingAssessment = assessment;
								break;
							}
						}

						if (matchingAssessment != null)
						{
							List<PO> row = new ArrayList<>();
							row.add(module);
							row.add(matchingJunction);
							row.add(matchingAssessment);
							finalLoadSavedDatas.add(row);
						}
					}
				}

				tmSkillsProgrammeAssessments.resetMultiPo(finalLoadSavedDatas);
				}
			} else {
				tmSkillsProgrammeAssessments.resetMultiPo(new ArrayList<>());
			}
		}
		else if (isInterventionLearnerships())
		{
			if (tmLearnershipAssessments == null)
			{
				initLearnershipAssessments();
			}

			if (isCompleted && learnership != null) {
				List<X_ZZLearnershipUnitStandard> mods = new Query(Env.getCtx(), I_ZZLearnershipUnitStandard.Table_Name, I_ZZLearnershipUnitStandard.COLUMNNAME_ZZLearnership_ID + "=?", null)
																																					.setParameters(learnership.getZZLearnership_ID())
																																					.list();

				List<List<PO>> loadSavedDatas = new ArrayList<>();
				for (X_ZZLearnershipUnitStandard mod : mods)
				{
					X_ZZLearnerLearnershipAssessments ass = new Query(	Env.getCtx(), I_ZZLearnerLearnershipAssessments.Table_Name,
																		I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID + "=? AND " + I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZUnitStandard_ID + "=? AND " + I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZAssessmentStatus + "=?", null)
																																		.setParameters(	dgProgrammeId,
																																						mod.getZZUnitStandard_ID(),
																																						X_ZZLearnerLearnershipAssessments.ZZASSESSMENTSTATUS_Competent)
																																		.first();

					if (ass != null)
					{
						X_ZZUnitStandard std = new X_ZZUnitStandard(Env.getCtx(), mod.getZZUnitStandard_ID(), null);
						loadSavedDatas.add(List.of(ass, std, mod));
					}
				}

				tmLearnershipAssessments.resetMultiPo(loadSavedDatas);
			} else {
				tmLearnershipAssessments.resetMultiPo(new ArrayList<>());
			}
		}

		setStep("assessment");
	}

	public TableModel getTmLearnerCompletions()
	{
		return tmLearnerCompletions;
	}

	TableModel	tmLearnerCompletions;

	ColumnModel	downloadActionCol;

	public void initLearnerCompletions()
	{
		List<ColumnModel> cols = new ArrayList<>();

		ColumnModel col = CellModel.getColModelForLabel(MasterUtil.getNameOfColTranslated(	I_ZZCompletedAssessments_v.Table_Name,
																							I_ZZCompletedAssessments_v.COLUMNNAME_ZZFirstName),
														I_ZZCompletedAssessments_v.COLUMNNAME_ZZFirstName).setTableName(I_ZZCompletedAssessments_v.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(MasterUtil.getNameOfColTranslated(	I_ZZCompletedAssessments_v.Table_Name,
																				I_ZZCompletedAssessments_v.COLUMNNAME_Surname),
											I_ZZCompletedAssessments_v.COLUMNNAME_Surname).setTableName(I_ZZCompletedAssessments_v.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(MasterUtil.getNameOfColTranslated(	I_ZZCompletedAssessments_v.Table_Name,
																				I_ZZCompletedAssessments_v.COLUMNNAME_ZZ_ID_Passport_No),
											I_ZZCompletedAssessments_v.COLUMNNAME_ZZ_ID_Passport_No).setTableName(I_ZZCompletedAssessments_v.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(MasterUtil.getNameOfColTranslated(	I_ZZCompletedAssessments_v.Table_Name,
																				I_ZZCompletedAssessments_v.COLUMNNAME_total_achieved_credits),
											I_ZZCompletedAssessments_v.COLUMNNAME_total_achieved_credits).setTableName(I_ZZCompletedAssessments_v.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(MasterUtil.getNameOfColTranslated(	I_ZZCompletedAssessments_v.Table_Name,
																				I_ZZCompletedAssessments_v.COLUMNNAME_minimum_required_credits),
											I_ZZCompletedAssessments_v.COLUMNNAME_minimum_required_credits).setTableName(I_ZZCompletedAssessments_v.Table_Name);
		cols.add(col);

		col = getReadOnlyDateColModel(I_ZZCompletedAssessments_v.Table_Name, I_ZZCompletedAssessments_v.COLUMNNAME_Assessment_Date);
		cols.add(col);

		ValueAdaptColumnModel statusCol = ValueAdaptCellModel.getValueAdaptColumnModel(	MasterUtil.getNameOfColTranslated(	I_ZZCompletedAssessments_v.Table_Name,
																															I_ZZCompletedAssessments_v.COLUMNNAME_ZZ_DocStatus),
																						I_ZZCompletedAssessments_v.COLUMNNAME_ZZ_DocStatus,
																						CellModel.LABEL_CELL);
		statusCol.setTableName(I_ZZCompletedAssessments_v.Table_Name);
		statusCol.setValueAdaptHandle(value -> {
			if (value == null)
				return "";
			for (ValueNamePair vp : MasterUtil.getZZDocStatus())
			{
				if (vp.getValue().equals(value.toString()))
					return vp.getName();
			}
			return value.toString();
		});
		cols.add(statusCol);

		downloadActionCol = CellModel.getColModelForCell(
				CellModel.CellModelInfo.of(ColumnModel.class, CellModel.class, (columnModel, cell) -> {
					cell.setIconSclass("z-icon-download");
				}),
				CellModel.CellModelParams.of("Download SOR", null, CellModel.BUTTON_CELL)).setBtText("");
		downloadActionCol.setEventHandle((event, cellModel) -> downloadCertificate(cellModel));
		cols.add(downloadActionCol);

		tmLearnerCompletions = TableModel.getTableBean(TableModel.class, cols, false, I_ZZCompletedAssessments_v.Table_Name);
		tmLearnerCompletions.setViewModel(ViewType.VIEW_GRID);
		tmLearnerCompletions.setSclass("srd-LearnerAssessment-completions");
	}

	CheckboxColumnModel qctoLearnershipAssessmentsSelectedCol;

	public void initQctoLearnershipAssessments()
	{
		List<ColumnModel> cols = new ArrayList<>();

		qctoLearnershipAssessmentsSelectedCol = CheckboxCellModel.getCheckboxColModel(
																						"", null);

		ColumnModel col = CellModel.getColModelForLabel(
														MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleCode),
														I_ZZQctoModule.COLUMNNAME_ZZModuleCode).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleTitle),
											I_ZZQctoModule.COLUMNNAME_ZZModuleTitle).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZCredits),
											I_ZZQctoModule.COLUMNNAME_ZZCredits).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleType),
											I_ZZQctoModule.COLUMNNAME_ZZModuleType).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = getBooleanColModel(MasterUtil.getNameOfColTranslated(I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZRPL), I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZRPL);
		cols.add(col);

		col = getBooleanColModel("Prev.\nAchieved", I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZPreviouslyAchieved);
		cols.add(col);

		col = getAssessorPersonColModel("Assessor", I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_Assessor_ID);
		cols.add(col);

		col = getReadOnlyDateColModel(I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZAssessmentDate);
		cols.add(col);

		col = getAssessorPersonColModel("Moderator", I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_Moderator_ID);
		cols.add(col);

		col = getReadOnlyDateColModel(I_ZZLearnerQctoLearnershipAssessments.Table_Name, I_ZZLearnerQctoLearnershipAssessments.COLUMNNAME_ZZModerationDate);
		cols.add(col);

		tmQctoLearnershipAssessments = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerQctoLearnershipAssessments.Table_Name);
		tmQctoLearnershipAssessments.setViewModel(ViewType.VIEW_GRID);
		tmQctoLearnershipAssessments.setSclass("srd-LearnerAssessment-certificateAssessments");

		// read-only in certificate view

	}

	private TableModel			tmQctoLearnershipAssessments;

	TableModel					tmQctoArtisansAssessments;
	TableModel					tmQCTOSkillsAssessments;
	X_ZZSkillsProgramme			skillsProgramme;
	TableModel					tmSkillsProgrammeAssessments;
	CheckboxColumnModel			skillsProgrammeAssessmentsSelectedCol;
	TableModel					tmLearnershipAssessments;

	public void initQctoArtisansAssessments()
	{
		List<ColumnModel> cols = new ArrayList<>();

		ColumnModel col = CellModel.getColModelForLabel(
														MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleCode),
														I_ZZQctoModule.COLUMNNAME_ZZModuleCode).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleTitle),
											I_ZZQctoModule.COLUMNNAME_ZZModuleTitle).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(MasterUtil.getNameOfColTranslated(	I_ZZLearnerQCTOArtisansAssessments.Table_Name,
																				I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_Trade_Test_Number),
											I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_Trade_Test_Number).setTableName(
																															I_ZZLearnerQCTOArtisansAssessments.Table_Name);
		cols.add(col);

		col = getReadOnlyDateColModel(I_ZZLearnerQCTOArtisansAssessments.Table_Name, I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_ZZTradeTestDate);
		cols.add(col);

		col = getBooleanColModel(	MasterUtil.getNameOfColTranslated(	I_ZZLearnerQCTOArtisansAssessments.Table_Name,
																		I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_Namb_Confirmation),
									I_ZZLearnerQCTOArtisansAssessments.Table_Name, I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_Namb_Confirmation);
		cols.add(col);

		col = getReadOnlyDateColModel(I_ZZLearnerQCTOArtisansAssessments.Table_Name, I_ZZLearnerQCTOArtisansAssessments.COLUMNNAME_Namb_Confirmation_Date);
		cols.add(col);

		tmQctoArtisansAssessments = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerQCTOArtisansAssessments.Table_Name);
		tmQctoArtisansAssessments.setViewModel(ViewType.VIEW_GRID);
		tmQctoArtisansAssessments.setSclass("srd-LearnerAssessment-artisanAssessments");
	}

	public void initQctoSkillsAssessments()
	{
		List<ColumnModel> cols = new ArrayList<>();

		qctoLearnershipAssessmentsSelectedCol = CheckboxCellModel.getCheckboxColModel("", null);
		// cols.add(qctoLearnershipAssessmentsSelectedCol);

		ColumnModel col = CellModel.getColModelForLabel(
														MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleCode),
														I_ZZQctoModule.COLUMNNAME_ZZModuleCode).setTableName(I_ZZQctoModule.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZQctoModule.Table_Name, I_ZZQctoModule.COLUMNNAME_ZZModuleTitle),
											I_ZZQctoModule.COLUMNNAME_ZZModuleTitle).setTableName(I_ZZQctoModule.Table_Name);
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



		col = getAssessorPersonColModel("Assessor", I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name, I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_Assessor_ID);
		cols.add(col);

		col = getReadOnlyDateColModel(I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name, I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_Assessment_Date);
		cols.add(col);

		col = getAssessorPersonColModel("Moderator", I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name, I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_Moderator_ID);
		cols.add(col);

		col = getReadOnlyDateColModel(I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name, I_ZZLearnerQCTOSkillsProgrammeAssessments.COLUMNNAME_Moderation_Date);
		cols.add(col);

		tmQCTOSkillsAssessments = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerQCTOSkillsProgrammeAssessments.Table_Name);
		tmQCTOSkillsAssessments.setViewModel(ViewType.VIEW_GRID);
		tmQCTOSkillsAssessments.setSclass("srd-LearnerAssessment-certificateAssessments");

		// read-only in certificate view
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

	public void initSkillsProgrammeAssessments()
	{
		List<ColumnModel> cols = new ArrayList<>();

		skillsProgrammeAssessmentsSelectedCol = CheckboxCellModel.getCheckboxColModel("", null);
		// cols.add(skillsProgrammeAssessmentsSelectedCol);

		ColumnModel col = CellModel.getColModelForLabel(
														MasterUtil.getNameOfColTranslated(	I_ZZUnitStandard.Table_Name,
																							I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardCode),
														I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardCode).setTableName(I_ZZUnitStandard.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZUnitStandard.Table_Name, I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardTitle),
											I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardTitle).setTableName(I_ZZUnitStandard.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZUnitStandard.Table_Name, I_ZZUnitStandard.COLUMNNAME_ZZCredits),
											I_ZZUnitStandard.COLUMNNAME_ZZCredits).setTableName(I_ZZUnitStandard.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(	I_ZZSkillsProgrammeUnitStandard.Table_Name,
																				I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZUnitStandardType),
											I_ZZSkillsProgrammeUnitStandard.COLUMNNAME_ZZUnitStandardType).setTableName(
																														I_ZZSkillsProgrammeUnitStandard.Table_Name);
		cols.add(col);

		col = getBooleanColModel(MasterUtil.getNameOfColTranslated(I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_ZZRPL), I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_ZZRPL);
		cols.add(col);

		col = getBooleanColModel("Prev.\nAchieved", I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_ZZIsPreviouslyAchieved);
		cols.add(col);



		col = getAssessorPersonColModel("Assessor", I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_Assessor_ID);
		cols.add(col);

		col = getReadOnlyDateColModel(I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_Assessment_Date);
		cols.add(col);

		col = getAssessorPersonColModel("Moderator", I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_Moderator_ID);
		cols.add(col);

		col = getReadOnlyDateColModel(I_ZZLearnerSkillsProgrammeAssessments.Table_Name, I_ZZLearnerSkillsProgrammeAssessments.COLUMNNAME_Moderation_Date);
		cols.add(col);

		tmSkillsProgrammeAssessments = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerSkillsProgrammeAssessments.Table_Name);
		tmSkillsProgrammeAssessments.setViewModel(ViewType.VIEW_GRID);
		tmSkillsProgrammeAssessments.setSclass("srd-LearnerAssessment-certificateAssessments");

		// read-only in certificate view
	}

	CheckboxColumnModel learnershipAssessmentsSelectedCol;

	public void initLearnershipAssessments()
	{
		List<ColumnModel> cols = new ArrayList<>();

		learnershipAssessmentsSelectedCol = CheckboxCellModel.getCheckboxColModel(
																					"", null);
		// cols.add(learnershipAssessmentsSelectedCol);

		ColumnModel col = CellModel.getColModelForLabel(
														MasterUtil.getNameOfColTranslated(	I_ZZUnitStandard.Table_Name,
																							I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardCode),
														I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardCode).setTableName(I_ZZUnitStandard.Table_Name);
		cols.add(col);

		col = CellModel.getColModelForLabel(
											MasterUtil.getNameOfColTranslated(I_ZZUnitStandard.Table_Name, I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardTitle),
											I_ZZUnitStandard.COLUMNNAME_ZZSaqaUnitStandardTitle).setTableName(I_ZZUnitStandard.Table_Name);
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
		col = getAssessorPersonColModel("Assessor", I_ZZLearnerLearnershipAssessments.Table_Name, I_ZZLearnerLearnershipAssessments.COLUMNNAME_Assessor_ID);
		cols.add(col);

		col = getReadOnlyDateColModel(I_ZZLearnerLearnershipAssessments.Table_Name, I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZAssessmentDate);
		cols.add(col);

		col = getAssessorPersonColModel("Moderator", I_ZZLearnerLearnershipAssessments.Table_Name, I_ZZLearnerLearnershipAssessments.COLUMNNAME_Moderator_ID);
		cols.add(col);

		col = getReadOnlyDateColModel(I_ZZLearnerLearnershipAssessments.Table_Name, I_ZZLearnerLearnershipAssessments.COLUMNNAME_ZZModerationDate);
		cols.add(col);

		tmLearnershipAssessments = TableModel.getTableBean(TableModel.class, cols, false, I_ZZLearnerLearnershipAssessments.Table_Name);
		tmLearnershipAssessments.setViewModel(ViewType.VIEW_GRID);
		tmLearnershipAssessments.setSclass("srd-LearnerAssessment-certificateAssessments");

		// read-only in certificate view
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

	private ColumnModel getAssessorPersonColModel(String headerName, String tableName, String columnName)
	{
		ValueAdaptColumnModel col = ValueAdaptCellModel.getValueAdaptColumnModel(
																					headerName,
																					columnName,
																					CellModel.LABEL_CELL);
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

	private ColumnModel getReadOnlyDateColModel(String tableName, String columnName)
	{
		ValueAdaptColumnModel col = ValueAdaptCellModel.getValueAdaptColumnModel(
																					MasterUtil.getNameOfColTranslated(tableName, columnName), columnName,
																					CellModel.LABEL_CELL);
		col.setValueFromDaoAdaptHandle(value -> {
			if (value == null)
				return null;
			if (value instanceof Timestamp)
			{
				return new SimpleDateFormat("yyyy/MM/dd").format((Timestamp) value);
			}
			return value.toString();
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
}
