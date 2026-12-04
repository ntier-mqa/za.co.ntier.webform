package za.co.ntier.webform.sdr.viewmodel;

import java.io.File;
import java.nio.file.Files;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.stream.Collectors;

import org.adempiere.util.ProcessUtil;
import org.compiere.model.I_AD_Column;
import org.compiere.model.I_AD_Process;
import org.compiere.model.MColumn;
import org.compiere.model.MPInstance;
import org.compiere.model.MProcess;
import org.compiere.model.MRole;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.compiere.model.PO;
import org.compiere.process.ProcessInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.compiere.util.ValueNamePair;
import org.zkoss.bind.annotation.BindingParam;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.ContextParam;
import org.zkoss.bind.annotation.ContextType;
import org.zkoss.bind.annotation.ExecutionArgParam;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.util.media.AMedia;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Filedownload;
import org.zkoss.zul.ListModelList;
import org.zkoss.zul.event.PagingEvent;

import za.co.ntier.api.model.I_ZZLearner;
import za.co.ntier.api.model.I_ZZLearnerDGProgramme;
import za.co.ntier.api.model.I_ZZLearner_v;
import za.co.ntier.api.model.I_ZZPerson;
import za.co.ntier.api.model.I_ZZ_AlternateIDType;
import za.co.ntier.api.model.I_ZZ_Institution;
import za.co.ntier.api.model.I_ZZ_Program_Master_Data;
import za.co.ntier.api.model.X_ZZLearnerDGProgramme;
import za.co.ntier.webform.form.MasterUtil;
import za.co.ntier.webform.form.MenuContextInfo;
import za.co.ntier.webform.form.WebForm;

public class DashboardLearnerVM {
	private static final CLogger log = CLogger.getCLogger(DashboardLearnerVM.class);

	private static final String VIEW_LEARNER_INFO = "ZZ_LearnerInfo_V";
	private static final String COL_LEARNER_INFO_V_ID = "ZZ_LearnerInfo_V_ID";
	private static final String COL_ZZ_EMPLOYER_NAME = "zz_employer_name";

	private static final String ROLE_SDP_ADMIN_UU = "b61dca59-07ad-46d6-8cf0-183588b3b9f2";
	private static final String ROLE_AGENT_ADMIN_UU = "5ece75f4-3d6f-4670-9d8f-c2cf864f834a";
	private static final String ROLE_AGENT_DG_APPLICATION_UU = "6f73cc43-f497-4a1e-be09-dfe9c8cfaad5";
	private static final String PRINT_LETTER_PROCESS_VALUE = "PrintLearnerRegistrationLetter";
	private static final String PRINT_LETTER_PROCESS_CLASS = "za.co.ntier.learner.process.PrintLearnerRegistrationLetter";
	private static final String PARAM_REGISTRATION_IDS = "ZZLearnerDGProgramme_IDs";
	private static final String LEARNER_REGISTRATION_FORM_UU = "1cca2356-f004-4d7b-9a75-20078cf071b0";

	private MenuContextInfo menuContextInfo;
	private ListModelList<DashboardLearnerRow> learners = new ListModelList<>();
	private final Set<Integer> selectedRegistrationIds = new LinkedHashSet<>();
	private final Map<String, String> docStatusNames = new HashMap<>();

	private boolean isSdpAdmin;
	private boolean isAgentUser;
	private boolean canPrintRegistrationLetter;
	private boolean canUploadTrancheDocs;
	private int userBpId;

	private String searchFirstName;
	private String searchSurname;
	private String searchIdNumber;

	private int activePage = 0;
	private int pageSize = 20;
	private int totalSize = 0;

	public static class DashboardLearnerRow {
		private final int registrationId;
		private final String firstName;
		private final String surname;
		private final String idType;
		private final String idNumber;
		private final String programme;
		private final String status;
		private final String employer;

		public DashboardLearnerRow(int registrationId, String firstName, String surname,
				String idType, String idNumber, String programme, String status, String employer) {
			this.registrationId = registrationId;
			this.firstName = firstName;
			this.surname = surname;
			this.idType = idType;
			this.idNumber = idNumber;
			this.programme = programme;
			this.status = status;
			this.employer = employer;
		}

		public int getRegistrationId() {
			return registrationId;
		}

		public String getFirstName() {
			return firstName;
		}

		public String getSurname() {
			return surname;
		}

		public String getIdType() {
			return idType;
		}

		public String getIdNumber() {
			return idNumber;
		}

		public String getProgramme() {
			return programme;
		}

		public String getStatus() {
			return status;
		}

		public String getEmployer() {
			return employer;
		}
	}

	@Init
	public void init(@ExecutionArgParam(WebForm.menuContextInfoKey) MenuContextInfo menuContextInfo) {
		this.setMenuContextInfo(menuContextInfo);
		MRole currentRole = MRole.get(Env.getCtx(), Env.getAD_Role_ID(Env.getCtx()));
		String roleUU = currentRole != null ? currentRole.getAD_Role_UU() : null;
		this.isSdpAdmin = ROLE_SDP_ADMIN_UU.equals(roleUU);
		this.isAgentUser = ROLE_AGENT_ADMIN_UU.equals(roleUU) || ROLE_AGENT_DG_APPLICATION_UU.equals(roleUU);
		boolean isAdminRole = this.isSdpAdmin || ROLE_AGENT_ADMIN_UU.equals(roleUU);
		this.canPrintRegistrationLetter = isAdminRole;
		this.canUploadTrancheDocs = isAdminRole;

		int loginUserId = Env.getAD_User_ID(Env.getCtx());
		MUser loginUser = loginUserId > 0 ? MUser.get(Env.getCtx(), loginUserId) : null;
		this.userBpId = loginUser != null ? loginUser.getC_BPartner_ID() : 0;

		for (ValueNamePair pair : MasterUtil.getRefList(MasterUtil.ZZDocStatus)) {
			docStatusNames.put(pair.getValue(), pair.getName());
		}
		initList();
	}

	@Command
	@NotifyChange({"learners", "totalSize", "activePage", "allPageSelected"})
	public void cmdRefreshList() {
		initList();
	}

	@Command
	@NotifyChange({"learners", "totalSize", "activePage", "searchFirstName", "searchSurname", "searchIdNumber", "allPageSelected"})
	public void cmdClearSearch() {
		searchFirstName = null;
		searchSurname = null;
		searchIdNumber = null;
		initList();
	}

	@Command
	@NotifyChange({"learners", "allPageSelected"})
	public void cmdPaging(@ContextParam(ContextType.TRIGGER_EVENT) PagingEvent event) {
		this.activePage = event.getActivePage();
		fetchPage();
	}

	@Command
	@NotifyChange({"allPageSelected", "selectedCount", "printButtonLabel"})
	public void cmdToggleSelectLearner(@BindingParam("row") DashboardLearnerRow row,
			@BindingParam("checked") boolean checked) {
		if (canPrintRegistrationLetter && row != null) {
			setRegistrationSelected(row.getRegistrationId(), checked);
		}
	}

	@Command
	@NotifyChange({"learners", "allPageSelected", "selectedCount", "printButtonLabel"})
	public void cmdToggleSelectAllPage(@BindingParam("checked") boolean checked) {
		if (!canPrintRegistrationLetter) {
			return;
		}
		for (DashboardLearnerRow row : learners) {
			if (row != null) {
				setRegistrationSelected(row.getRegistrationId(), checked);
			}
		}
	}

	private void setRegistrationSelected(int registrationId, boolean selected) {
		if (registrationId <= 0) {
			return;
		}
		if (selected) {
			selectedRegistrationIds.add(registrationId);
		} else {
			selectedRegistrationIds.remove(registrationId);
		}
	}

	@Command
	@NotifyChange({"learners", "allPageSelected", "selectedCount", "printButtonLabel"})
	public void cmdClearSelection() {
		selectedRegistrationIds.clear();
	}

	@Command
	public void cmdAmendLearner(@BindingParam("row") DashboardLearnerRow row) {
		if (row == null || row.getRegistrationId() <= 0) {
			return;
		}
		PO reg = MTable.get(Env.getCtx(), I_ZZLearnerDGProgramme.Table_Name)
				.getPO(row.getRegistrationId(), null);
		int learnerId = reg != null ? reg.get_ValueAsInt(I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearner_ID) : 0;
		if (learnerId <= 0) {
			showLetterMessage("Learner record could not be found for this registration.");
			return;
		}
		MasterUtil.openFormByUU(
				LEARNER_REGISTRATION_FORM_UU,
				new KeyNamePair(learnerId, WebForm.recordIDMenuContextKeyNonPlus),
				new ValueNamePair(LearnerRegistrationVM.OPEN_MODEL_AMEND, MenuContextInfo.OpenFormModelKey));
	}

	@Command
	public void cmdOpenTrancheDocs(@BindingParam("row") DashboardLearnerRow row) {
		if (!canUploadTrancheDocs || row == null || row.getRegistrationId() <= 0) {
			return;
		}
		X_ZZLearnerDGProgramme dg = new X_ZZLearnerDGProgramme(Env.getCtx(), row.getRegistrationId(), null);
		if (dg.get_ID() <= 0) {
			MasterUtil.showInfoDialog("Upload Tranche Documents",
					List.of("Learner record could not be found for this registration."), null);
			return;
		}
		TrancheDocsDialogVM.TrancheConfig config = TrancheDocsDialogVM.resolveTrancheConfig(dg);
		if (config.lines().isEmpty()) {
			MasterUtil.showInfoDialog("Upload Tranche Documents",
					List.of("No tranches have been configured for this programme."), null);
			return;
		}

		Map<String, Object> args = new HashMap<>();
		args.put(TrancheDocsDialogVM.ARG_REGISTRATION_ID, row.getRegistrationId());
		args.put(TrancheDocsDialogVM.ARG_LEARNER_NAME, (row.getFirstName() + " " + row.getSurname()).trim());
		args.put(TrancheDocsDialogVM.ARG_ID_NUMBER, row.getIdNumber());
		args.put(TrancheDocsDialogVM.ARG_PROGRAMME_NAME, row.getProgramme());
		Executions.createComponents(WebForm.getBundleResourcePath("sdr/zul/trancheDocsDialog.zul"), null, args);
	}

	@Command
	public void cmdPrintRegistrationLetter() {
		if (!canPrintRegistrationLetter) {
			return;
		}
		if (selectedRegistrationIds.isEmpty()) {
			showLetterMessage("Please select at least one learner to print the Registration Letter.");
			return;
		}

		String joinedIds = selectedRegistrationIds.stream()
				.map(String::valueOf)
				.collect(Collectors.joining(","));

		Trx trx = Trx.get(Trx.createTrxName("PrintLearnerRegLetter"), true);
		try {
			ProcessInfo pi = createPrintProcessInfo(joinedIds);
			boolean success = ProcessUtil.startJavaProcess(Env.getCtx(), pi, trx);
			List<File> pdfFiles = extractPdfFiles(pi);
			if (success && !pi.isError() && !pdfFiles.isEmpty()) {
				downloadPdfFiles(pdfFiles);
				return;
			}
			String summary = pi.getSummary();
			showLetterMessage(summary != null && !summary.isBlank()
					? summary
					: "Could not generate the Registration Letter.");
		} catch (Exception e) {
			showLetterMessage("Error generating the Registration Letter: " + e.getMessage());
		} finally {
			trx.close();
		}
	}

	private static ProcessInfo createPrintProcessInfo(String registrationIdsCsv) {
		int processId = DB.getSQLValue(null,
				"SELECT " + I_AD_Process.COLUMNNAME_AD_Process_ID
				+ " FROM " + I_AD_Process.Table_Name
				+ " WHERE " + I_AD_Process.COLUMNNAME_Value + " = ? AND "
				+ I_AD_Process.COLUMNNAME_IsActive + " = 'Y'",
				PRINT_LETTER_PROCESS_VALUE);

		ProcessInfo pi;
		if (processId > 0) {
			MProcess proc = new MProcess(Env.getCtx(), processId, null);
			pi = new ProcessInfo(proc.getName(), processId);
			pi.setClassName(proc.getClassname());

			MPInstance instance = new MPInstance(Env.getCtx(), processId, 0, 0, null);
			instance.saveEx();
			pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		} else {
			pi = new ProcessInfo("Print Learner Registration Letter", 0);
			pi.setClassName(PRINT_LETTER_PROCESS_CLASS);
		}
		pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		pi.setParameter(new ProcessInfoParameter[] {
				new ProcessInfoParameter(PARAM_REGISTRATION_IDS, registrationIdsCsv, null, null, null)
		});
		return pi;
	}

	private static List<File> extractPdfFiles(ProcessInfo pi) {
		List<File> files = new ArrayList<>();
		Object obj = pi.getSerializableObject();
		if (obj instanceof List<?>) {
			for (Object item : (List<?>) obj) {
				if (item instanceof File file && file.exists()) {
					files.add(file);
				}
			}
		}
		if (files.isEmpty() && pi.getExportFile() != null && pi.getExportFile().exists()) {
			files.add(pi.getExportFile());
		}
		return files;
	}

	private static void downloadPdfFiles(List<File> pdfFiles) throws Exception {
		if (pdfFiles.size() == 1) {
			File file = pdfFiles.get(0);
			byte[] pdfBytes = Files.readAllBytes(file.toPath());
			Filedownload.save(pdfBytes, "application/pdf", file.getName());
			return;
		}

		// ZK's Filedownload.save reuses a single #zk_download iframe and cancels earlier files
		// when called multiple times in one response; stagger separate hidden iframes instead.
		Desktop desktop = Executions.getCurrent().getDesktop();
		StringBuilder js = new StringBuilder();
		for (int i = 0; i < pdfFiles.size(); i++) {
			File file = pdfFiles.get(i);
			byte[] pdfBytes = Files.readAllBytes(file.toPath());
			String fileName = file.getName();
			AMedia media = new AMedia(fileName, "pdf", "application/pdf", pdfBytes);
			String downloadUri = desktop.getDownloadMediaURI(media, "/" + fileName);
			String escapedUri = downloadUri.replace("\\", "\\\\").replace("'", "\\'");
			js.append("setTimeout(function(){")
					.append("var ifr=document.createElement('iframe');")
					.append("ifr.style.display='none';")
					.append("ifr.src='").append(escapedUri).append("';")
					.append("document.body.appendChild(ifr);")
					.append("setTimeout(function(){if(ifr.parentNode){ifr.parentNode.removeChild(ifr);}},60000);")
					.append("},").append(i * 300).append(");");
		}
		Clients.evalJavaScript(js.toString());
	}

	private void initList() {
		activePage = 0;
		List<Object> params = new ArrayList<>();
		String whereClause = buildWhereClause(params);
		String countSql = "SELECT COUNT(*) FROM " + VIEW_LEARNER_INFO + " v WHERE " + whereClause;
		try {
			totalSize = DB.getSQLValueEx(null, countSql, params.toArray());
			if (totalSize < 0) {
				totalSize = 0;
			}
		} catch (Exception e) {
			log.log(Level.WARNING, "Failed to count learner dashboard records", e);
			totalSize = 0;
		}
		fetchPage();
	}

	private void fetchPage() {
		List<Object> params = new ArrayList<>();
		String whereClause = buildWhereClause(params);
		String baseSql = "SELECT v." + COL_LEARNER_INFO_V_ID
				+ ", v." + I_ZZLearner_v.COLUMNNAME_ZZFirstName
				+ ", v." + I_ZZLearner_v.COLUMNNAME_Surname
				+ ", COALESCE(NULLIF(TRIM(ait." + I_ZZ_AlternateIDType.COLUMNNAME_Name + "), ''), 'National ID/Passport') AS id_type_name"
				+ ", COALESCE(NULLIF(TRIM(v." + I_ZZLearner_v.COLUMNNAME_ZZOtherIDNo + "), ''), v." + I_ZZLearner_v.COLUMNNAME_ZZ_ID_Passport_No + ") AS id_number"
				+ ", COALESCE(NULLIF(TRIM(pmd." + I_ZZ_Program_Master_Data.COLUMNNAME_Title + "), ''), NULLIF(TRIM(pmd." + I_ZZ_Program_Master_Data.COLUMNNAME_Name + "), ''), NULLIF(TRIM(v." + I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramTitle + "), ''), v." + I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramType + ") AS programme_name"
				+ ", v." + I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_DocStatus
				+ ", COALESCE(NULLIF(TRIM(v." + COL_ZZ_EMPLOYER_NAME + "), ''), inst." + I_ZZ_Institution.COLUMNNAME_Name + ") AS employer_name"
				+ " FROM " + VIEW_LEARNER_INFO + " v"
				+ " LEFT JOIN " + I_ZZLearner.Table_Name + " lrn ON lrn." + I_ZZLearner.COLUMNNAME_ZZLearner_ID + " = v." + I_ZZLearner_v.COLUMNNAME_ZZLearner_ID
				+ " LEFT JOIN " + I_ZZPerson.Table_Name + " per ON per." + I_ZZPerson.COLUMNNAME_ZZPerson_ID + " = lrn." + I_ZZLearner.COLUMNNAME_ZZPerson_ID
				+ " LEFT JOIN " + I_ZZ_AlternateIDType.Table_Name + " ait ON ait." + I_ZZ_AlternateIDType.COLUMNNAME_ZZ_AlternateIDType_ID + " = per." + I_ZZPerson.COLUMNNAME_ZZ_AlternateIDType_ID
				+ " LEFT JOIN " + I_ZZLearnerDGProgramme.Table_Name + " dgp ON dgp." + I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID + " = v." + COL_LEARNER_INFO_V_ID
				+ " LEFT JOIN " + I_ZZ_Program_Master_Data.Table_Name + " pmd ON pmd." + I_ZZ_Program_Master_Data.COLUMNNAME_ZZ_Program_Master_Data_ID
				+ " = COALESCE(NULLIF(v." + I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_DGProgram_ID + ", 0), dgp." + I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Program_Master_Data_ID + ")"
				+ " LEFT JOIN " + I_ZZ_Institution.Table_Name + " inst ON inst." + I_ZZ_Institution.COLUMNNAME_ZZ_Institution_ID + " = v." + I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Institution_ID
				+ " WHERE " + whereClause
				+ " ORDER BY v." + I_ZZLearnerDGProgramme.COLUMNNAME_Created + " DESC, v." + COL_LEARNER_INFO_V_ID + " DESC";

		int startRow = activePage * pageSize + 1;
		int endRow = startRow + pageSize - 1;
		String pagedSql = DB.getDatabase().addPagingSQL(baseSql, startRow, endRow);

		List<DashboardLearnerRow> rows = new ArrayList<>();
		try (PreparedStatement pstmt = DB.prepareStatement(pagedSql, null)) {
			DB.setParameters(pstmt, params);
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					int regId = rs.getInt(1);
					String firstName = textOrEmpty(rs.getString(2));
					String surname = textOrEmpty(rs.getString(3));
					String idType = textOrEmpty(rs.getString(4));
					String idNumber = textOrEmpty(rs.getString(5));
					String programme = textOrEmpty(rs.getString(6));
					String status = resolveStatusName(rs.getString(7));
					String employer = textOrEmpty(rs.getString(8));
					rows.add(new DashboardLearnerRow(regId, firstName, surname, idType, idNumber, programme, status, employer));
				}
			}
		} catch (SQLException e) {
			log.log(Level.WARNING, "Failed to load learner dashboard rows", e);
		}

		learners.clear();
		learners.addAll(rows);
	}

	private String buildWhereClause(List<Object> params) {
		StringBuilder whereClause = new StringBuilder("v.")
				.append(I_ZZLearnerDGProgramme.COLUMNNAME_IsActive).append("='Y'")
				.append(" AND v.").append(I_ZZLearnerDGProgramme.COLUMNNAME_AD_Client_ID).append("=?");
		params.add(Env.getAD_Client_ID(Env.getCtx()));

		if (isSdpAdmin) {
			if (userBpId <= 0) {
				whereClause.append(" AND 1=0");
			} else {
				whereClause.append(" AND v.").append(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID).append("=?");
				params.add(userBpId);
			}
		} else if (isAgentUser) {
			if (userBpId <= 0) {
				whereClause.append(" AND 1=0");
			} else {
				whereClause.append(" AND v.").append(I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Agent_ID).append("=?");
				params.add(userBpId);
			}
		}

		if (searchFirstName != null && !searchFirstName.trim().isEmpty()) {
			whereClause.append(" AND UPPER(v.").append(I_ZZLearner_v.COLUMNNAME_ZZFirstName).append(") LIKE UPPER(?)");
			params.add("%" + searchFirstName.trim() + "%");
		}

		if (searchSurname != null && !searchSurname.trim().isEmpty()) {
			whereClause.append(" AND UPPER(v.").append(I_ZZLearner_v.COLUMNNAME_Surname).append(") LIKE UPPER(?)");
			params.add("%" + searchSurname.trim() + "%");
		}

		if (searchIdNumber != null && !searchIdNumber.trim().isEmpty()) {
			String pattern = "%" + searchIdNumber.trim() + "%";
			whereClause.append(" AND (UPPER(v.").append(I_ZZLearner_v.COLUMNNAME_ZZ_ID_Passport_No).append(") LIKE UPPER(?)")
					.append(" OR UPPER(v.").append(I_ZZLearner_v.COLUMNNAME_ZZOtherIDNo).append(") LIKE UPPER(?))");
			params.add(pattern);
			params.add(pattern);
		}

		return whereClause.toString();
	}

	private String resolveStatusName(String statusCode) {
		if (Util.isEmpty(statusCode, true)) {
			return "";
		}
		return docStatusNames.getOrDefault(statusCode, statusCode);
	}

	private static String textOrEmpty(String value) {
		return value != null ? value : "";
	}

	private static String getTranslatedColumnTitle(String tableName, String columnName, String fallback) {
		MColumn col = MColumn.get(Env.getCtx(), tableName, columnName);
		if (col != null) {
			String translated = col.get_Translation(I_AD_Column.COLUMNNAME_Name);
			if (!Util.isEmpty(translated, true)) {
				return translated;
			}
		}
		return fallback;
	}

	public boolean isLearnerSelected(DashboardLearnerRow row) {
		return row != null && row.getRegistrationId() > 0 && selectedRegistrationIds.contains(row.getRegistrationId());
	}

	public boolean isAllPageSelected() {
		if (learners.isEmpty()) {
			return false;
		}
		boolean hasSelectableRow = false;
		for (DashboardLearnerRow row : learners) {
			if (row != null && row.getRegistrationId() > 0) {
				hasSelectableRow = true;
				if (!selectedRegistrationIds.contains(row.getRegistrationId())) {
					return false;
				}
			}
		}
		return hasSelectableRow;
	}

	public int getSelectedCount() {
		return selectedRegistrationIds.size();
	}

	public String getPrintButtonLabel() {
		return selectedRegistrationIds.isEmpty()
				? "Print Registration Letter"
				: "Print Registration Letter (" + selectedRegistrationIds.size() + ")";
	}

	public boolean isCanPrintRegistrationLetter() {
		return canPrintRegistrationLetter;
	}

	public boolean isCanUploadTrancheDocs() {
		return canUploadTrancheDocs;
	}

	public String getStatusHeader() {
		return getTranslatedColumnTitle(I_ZZLearnerDGProgramme.Table_Name,
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_DocStatus, "Status");
	}

	public String getEmployerHeader() {
		return getTranslatedColumnTitle(I_ZZLearnerDGProgramme.Table_Name,
				I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Employer_ID, "Employer");
	}

	private static void showLetterMessage(String message) {
		MasterUtil.showInfoDialog("Registration Letter", List.of(message), null);
	}

	public MenuContextInfo getMenuContextInfo() {
		return menuContextInfo;
	}

	public void setMenuContextInfo(MenuContextInfo menuContextInfo) {
		this.menuContextInfo = menuContextInfo;
	}

	public ListModelList<DashboardLearnerRow> getLearners() {
		return learners;
	}

	public void setLearners(ListModelList<DashboardLearnerRow> learners) {
		this.learners = learners;
	}

	public String getSearchFirstName() {
		return searchFirstName;
	}

	public void setSearchFirstName(String searchFirstName) {
		this.searchFirstName = searchFirstName;
	}

	public String getSearchSurname() {
		return searchSurname;
	}

	public void setSearchSurname(String searchSurname) {
		this.searchSurname = searchSurname;
	}

	public String getSearchIdNumber() {
		return searchIdNumber;
	}

	public void setSearchIdNumber(String searchIdNumber) {
		this.searchIdNumber = searchIdNumber;
	}

	public int getActivePage() {
		return activePage;
	}

	public void setActivePage(int activePage) {
		this.activePage = activePage;
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int pageSize) {
		this.pageSize = pageSize;
	}

	public int getTotalSize() {
		return totalSize;
	}

	public void setTotalSize(int totalSize) {
		this.totalSize = totalSize;
	}
}
