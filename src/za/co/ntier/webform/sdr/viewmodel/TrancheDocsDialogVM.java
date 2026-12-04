package za.co.ntier.webform.sdr.viewmodel;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.AdempiereWebUI;
import org.compiere.model.I_C_Year;
import org.compiere.model.MTable;
import org.compiere.model.MYear;
import org.compiere.model.Query;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.zkoss.bind.annotation.BindingParam;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.ExecutionArgParam;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.Component;
import org.zkoss.zul.Filedownload;
import org.zkoss.zul.ListModelList;
import org.zkoss.zul.Window;

import za.co.ntier.api.model.I_ZZLearnerDGProgramme;
import za.co.ntier.api.model.I_ZZ_TrancheDocs;
import za.co.ntier.api.model.I_ZZ_TrancheLine;
import za.co.ntier.api.model.I_ZZ_Tranches;
import za.co.ntier.api.model.X_ZZLearnerDGProgramme;
import za.co.ntier.api.model.X_ZZ_Program_Master_Data;
import za.co.ntier.api.model.X_ZZ_TrancheDocs;
import za.co.ntier.api.model.X_ZZ_TrancheLine;
import za.co.ntier.api.model.X_ZZ_Tranches;
import za.co.ntier.webform.form.AttachmentUtil;
import za.co.ntier.webform.form.MasterUtil;

/**
 * ViewModel for the Learner Dashboard modal that uploads, deletes, and re-uploads
 * Tranche required documents ({@code ZZ_TrancheDocs}) per {@code ZZ_TrancheLine}.
 */
public class TrancheDocsDialogVM {

	private static final CLogger log = CLogger.getCLogger(TrancheDocsDialogVM.class);

	public static final String ARG_REGISTRATION_ID = "registrationId";
	public static final String ARG_LEARNER_NAME = "learnerName";
	public static final String ARG_ID_NUMBER = "idNumber";
	public static final String ARG_PROGRAMME_NAME = "programmeName";

	private static final String VIEW_LEARNER_INFO = "ZZ_LearnerInfo_V";
	private static final String COL_LEARNER_INFO_V_ID = "ZZ_LearnerInfo_V_ID";
	private static final String COL_LEARNER_INFO_V_UU = "ZZ_LearnerInfo_V_UU";

	private X_ZZLearnerDGProgramme dgProgramme;
	private int viewTableId;
	private int viewRecordId;
	private String recordUU;

	private String learnerName = "";
	private String idNumber = "";
	private String programmeName = "";
	private String financialYearLabel = "";

	private final ListModelList<X_ZZ_TrancheLine> trancheOptions = new ListModelList<>();
	private X_ZZ_TrancheLine selectedTranche;
	private final ListModelList<TrancheDocRow> docRows = new ListModelList<>();
	private final Map<Integer, List<TrancheDocRow>> rowsByTrancheLineId = new LinkedHashMap<>();

	/** Holds the resolved Tranches header and its lines for a learner registration. */
	public record TrancheConfig(X_ZZ_Tranches header, List<X_ZZ_TrancheLine> lines) {}

	/** Represents one required document row for a specific tranche line. */
	public static class TrancheDocRow {
		private final int trancheNo;
		private final String docName;
		private final boolean mandatory;
		private final String attachmentPrefix;
		private String persistedFileName;
		private String fileName;
		private byte[] pendingBytes;
		private boolean pendingDelete;

		public TrancheDocRow(int trancheNo, String docName, boolean mandatory, String existingFileName) {
			this.trancheNo = trancheNo;
			this.docName = docName;
			this.mandatory = mandatory;
			this.attachmentPrefix = buildAttachmentPrefix(trancheNo, docName);
			this.persistedFileName = existingFileName;
			this.fileName = existingFileName;
		}

		public int getTrancheNo() {
			return trancheNo;
		}

		public String getDocName() {
			return docName;
		}

		public boolean isMandatory() {
			return mandatory;
		}

		public String getAttachmentPrefix() {
			return attachmentPrefix;
		}

		public String getFileName() {
			return fileName;
		}

		public boolean isUploaded() {
			return !Util.isEmpty(fileName, true);
		}

		public byte[] getPendingBytes() {
			return pendingBytes;
		}

		public boolean isPendingDelete() {
			return pendingDelete;
		}

		public boolean isDirty() {
			return (pendingBytes != null && pendingBytes.length > 0) || pendingDelete;
		}

		void stageUpload(String newFileName, byte[] newBytes) {
			this.fileName = newFileName;
			this.pendingBytes = newBytes;
			this.pendingDelete = false;
		}

		void stageDelete() {
			this.fileName = null;
			this.pendingBytes = null;
			this.pendingDelete = !Util.isEmpty(persistedFileName, true);
		}

		void markCommitted() {
			this.persistedFileName = this.fileName;
			this.pendingBytes = null;
			this.pendingDelete = false;
		}
	}

	@Init
	public void init(
			@ExecutionArgParam(ARG_REGISTRATION_ID) Integer registrationId,
			@ExecutionArgParam(ARG_LEARNER_NAME) String learnerName,
			@ExecutionArgParam(ARG_ID_NUMBER) String idNumber,
			@ExecutionArgParam(ARG_PROGRAMME_NAME) String programmeName) {
		this.learnerName = textOrEmpty(learnerName);
		this.idNumber = textOrEmpty(idNumber);
		this.programmeName = textOrEmpty(programmeName);

		if (registrationId == null || registrationId <= 0) {
			return;
		}

		dgProgramme = new X_ZZLearnerDGProgramme(Env.getCtx(), registrationId, null);
		if (dgProgramme.get_ID() <= 0) {
			dgProgramme = null;
			return;
		}

		resolveAttachmentTarget();

		TrancheConfig config = resolveTrancheConfig(dgProgramme);
		if (config.header() != null && config.header().getC_Year_ID() > 0) {
			MYear year = new MYear(Env.getCtx(), config.header().getC_Year_ID(), null);
			this.financialYearLabel = year.get_ID() > 0 ? textOrEmpty(year.getFiscalYear()) : "";
		}

		trancheOptions.clear();
		trancheOptions.addAll(config.lines());
		if (!trancheOptions.isEmpty()) {
			selectedTranche = trancheOptions.get(0);
			loadDocsForSelectedTranche();
		}
	}

	/**
	 * Resolves the {@code ZZ_Tranches} header and active {@code ZZ_TrancheLine} records
	 * for a {@code ZZLearnerDGProgramme}.
	 */
	public static TrancheConfig resolveTrancheConfig(X_ZZLearnerDGProgramme dg) {
		if (dg == null || dg.get_ID() <= 0) {
			return new TrancheConfig(null, List.of());
		}

		int programMasterId = dg.getZZ_DGProgram_ID() > 0
				? dg.getZZ_DGProgram_ID()
				: dg.getZZ_Program_Master_Data_ID();
		if (programMasterId <= 0) {
			return new TrancheConfig(null, List.of());
		}

		int yearId = resolveFinancialYearId(dg, programMasterId);
		X_ZZ_Tranches header = findTranchesHeader(programMasterId, yearId);
		if (header == null) {
			return new TrancheConfig(null, List.of());
		}

		List<X_ZZ_TrancheLine> lines = new Query(Env.getCtx(), I_ZZ_TrancheLine.Table_Name,
				I_ZZ_TrancheLine.COLUMNNAME_ZZ_Tranches_ID + " = ?", null)
				.setParameters(header.getZZ_Tranches_ID())
				.setOnlyActiveRecords(true)
				.setOrderBy(I_ZZ_TrancheLine.COLUMNNAME_ZZ_Tranche + ", " + I_ZZ_TrancheLine.COLUMNNAME_ZZ_TrancheLine_ID)
				.list();

		return new TrancheConfig(header, lines);
	}

	private static int resolveFinancialYearId(X_ZZLearnerDGProgramme dg, int programMasterId) {
		if (dg.getZZFinancialYear_ID() > 0) {
			return dg.getZZFinancialYear_ID();
		}

		String fundingYear = dg.getZZ_Funding_Year();
		if (!Util.isEmpty(fundingYear, true)) {
			I_C_Year matchedYear = new Query(Env.getCtx(), I_C_Year.Table_Name,
					"UPPER(TRIM(" + I_C_Year.COLUMNNAME_FiscalYear + ")) = UPPER(TRIM(?))", null)
					.setParameters(fundingYear.trim())
					.setClient_ID()
					.setOnlyActiveRecords(true)
					.first();
			if (matchedYear != null) {
				return matchedYear.getC_Year_ID();
			}
		}

		X_ZZ_Program_Master_Data pmd = new X_ZZ_Program_Master_Data(Env.getCtx(), programMasterId, null);
		return pmd.get_ID() > 0 ? pmd.getC_Year_ID() : 0;
	}

	private static X_ZZ_Tranches findTranchesHeader(int programMasterId, int yearId) {
		if (yearId > 0) {
			X_ZZ_Tranches exact = new Query(Env.getCtx(), I_ZZ_Tranches.Table_Name,
					I_ZZ_Tranches.COLUMNNAME_ZZ_Program_Master_Data_ID + " = ? AND "
					+ I_ZZ_Tranches.COLUMNNAME_C_Year_ID + " = ?", null)
					.setParameters(programMasterId, yearId)
					.setOnlyActiveRecords(true)
					.setOrderBy(I_ZZ_Tranches.COLUMNNAME_ZZ_Tranches_ID + " DESC")
					.first();
			if (exact != null) {
				return exact;
			}

			X_ZZ_Tranches noYear = new Query(Env.getCtx(), I_ZZ_Tranches.Table_Name,
					I_ZZ_Tranches.COLUMNNAME_ZZ_Program_Master_Data_ID + " = ? AND "
					+ I_ZZ_Tranches.COLUMNNAME_C_Year_ID + " IS NULL", null)
					.setParameters(programMasterId)
					.setOnlyActiveRecords(true)
					.setOrderBy(I_ZZ_Tranches.COLUMNNAME_ZZ_Tranches_ID + " DESC")
					.first();
			if (noYear != null) {
				return noYear;
			}
		}

		return new Query(Env.getCtx(), I_ZZ_Tranches.Table_Name,
				I_ZZ_Tranches.COLUMNNAME_ZZ_Program_Master_Data_ID + " = ?", null)
				.setParameters(programMasterId)
				.setOnlyActiveRecords(true)
				.setOrderBy(I_ZZ_Tranches.COLUMNNAME_C_Year_ID + " DESC, " + I_ZZ_Tranches.COLUMNNAME_ZZ_Tranches_ID + " DESC")
				.first();
	}

	private void resolveAttachmentTarget() {
		recordUU = dgProgramme.get_UUID();
		viewTableId = MTable.getTable_ID(VIEW_LEARNER_INFO);
		if (viewTableId > 0) {
			viewRecordId = findLearnerInfoViewRecordId(dgProgramme.getZZLearnerDGProgramme_ID(), recordUU);
		}
	}

	private static int findLearnerInfoViewRecordId(int dgId, String uuid) {
		if (dgId <= 0 && Util.isEmpty(uuid, true)) {
			return 0;
		}
		if (!Util.isEmpty(uuid, true)) {
			int id = DB.getSQLValue(null,
					"SELECT " + COL_LEARNER_INFO_V_ID + " FROM " + VIEW_LEARNER_INFO
					+ " WHERE " + COL_LEARNER_INFO_V_UU + " = ? ORDER BY " + COL_LEARNER_INFO_V_ID + " DESC",
					uuid);
			if (id > 0) {
				return id;
			}
		}
		if (dgId > 0) {
			int id = DB.getSQLValue(null,
					"SELECT " + COL_LEARNER_INFO_V_ID + " FROM " + VIEW_LEARNER_INFO
					+ " WHERE " + I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerDGProgramme_ID
					+ " = ? ORDER BY " + COL_LEARNER_INFO_V_ID + " DESC",
					dgId);
			if (id > 0) {
				return id;
			}
		}
		return 0;
	}

	@Command
	@NotifyChange({"selectedTranche", "docRows", "hasPendingChanges"})
	public void cmdSelectTranche(@BindingParam("line") X_ZZ_TrancheLine line) {
		if (line != null) {
			this.selectedTranche = line;
		}
		loadDocsForSelectedTranche();
	}

	private void loadDocsForSelectedTranche() {
		docRows.clear();
		if (selectedTranche == null || selectedTranche.getZZ_TrancheLine_ID() <= 0) {
			return;
		}

		int trancheLineId = selectedTranche.getZZ_TrancheLine_ID();
		List<TrancheDocRow> cached = rowsByTrancheLineId.get(trancheLineId);
		if (cached == null) {
			cached = buildRowsForTrancheLine(selectedTranche);
			rowsByTrancheLineId.put(trancheLineId, cached);
		}
		docRows.addAll(cached);
	}

	private List<TrancheDocRow> buildRowsForTrancheLine(X_ZZ_TrancheLine line) {
		List<X_ZZ_TrancheDocs> defs = new Query(Env.getCtx(), I_ZZ_TrancheDocs.Table_Name,
				I_ZZ_TrancheDocs.COLUMNNAME_ZZ_TrancheLine_ID + " = ?", null)
				.setParameters(line.getZZ_TrancheLine_ID())
				.setOnlyActiveRecords(true)
				.setOrderBy(I_ZZ_TrancheDocs.COLUMNNAME_Name + ", " + I_ZZ_TrancheDocs.COLUMNNAME_ZZ_TrancheDocs_ID)
				.list();

		List<TrancheDocRow> rows = new ArrayList<>(defs.size());
		for (X_ZZ_TrancheDocs def : defs) {
			String docName = textOrEmpty(def.getName());
			String prefix = buildAttachmentPrefix(line.getZZ_Tranche(), docName);
			String existingFile = findExistingFileName(prefix);
			rows.add(new TrancheDocRow(
					line.getZZ_Tranche(),
					docName,
					def.isMandatory(),
					existingFile));
		}
		return rows;
	}

	@FunctionalInterface
	private interface AttachmentReader<T> {
		T read(int tableId, int recordId);
	}

	private <T> T readFromAttachmentTargets(AttachmentReader<T> reader, Predicate<T> isPresent) {
		if (viewTableId > 0 && viewRecordId > 0) {
			T value = reader.read(viewTableId, viewRecordId);
			if (isPresent.test(value)) {
				return value;
			}
		}
		if (dgProgramme != null && dgProgramme.get_ID() > 0) {
			return reader.read(dgProgramme.get_Table_ID(), dgProgramme.get_ID());
		}
		return null;
	}

	private String findExistingFileName(String prefix) {
		return readFromAttachmentTargets(
				(tableId, recId) -> AttachmentUtil.getFileNameFromAttachmentEntries(tableId, recId, recordUU, prefix, null),
				name -> !Util.isEmpty(name, true));
	}

	@Command
	@NotifyChange({"docRows", "hasPendingChanges"})
	public void cmdUploadDoc(@BindingParam("row") TrancheDocRow row, @BindingParam("media") Media media) {
		if (row == null || media == null) {
			return;
		}
		byte[] data = readMediaBytes(media);
		if (data == null || data.length == 0) {
			MasterUtil.showInfoDialog("Upload Tranche Documents", List.of("The selected file is empty."), null);
			return;
		}
		String cleanFileName = extractSimpleFileName(media.getName());
		row.stageUpload(cleanFileName, data);
	}

	@Command
	@NotifyChange({"docRows", "hasPendingChanges"})
	public void cmdDeleteDoc(@BindingParam("row") TrancheDocRow row) {
		if (row == null) {
			return;
		}
		row.stageDelete();
	}

	@Command
	public void cmdDownloadDoc(@BindingParam("row") TrancheDocRow row) {
		if (row == null || !row.isUploaded()) {
			return;
		}
		byte[] bytes = row.getPendingBytes();
		if (bytes == null || bytes.length == 0) {
			bytes = loadPersistedBytes(row.getAttachmentPrefix());
		}
		if (bytes == null || bytes.length == 0) {
			MasterUtil.showInfoDialog("Upload Tranche Documents", List.of("Attachment content could not be found."), null);
			return;
		}
		Filedownload.save(bytes, "application/octet-stream", row.getFileName());
	}

	private byte[] loadPersistedBytes(String prefix) {
		return readFromAttachmentTargets(
				(tableId, recId) -> AttachmentUtil.getAttachmentEntryBytes(tableId, recId, recordUU, prefix, null),
				bytes -> bytes != null && bytes.length > 0);
	}

	@Command
	@NotifyChange({"docRows", "hasPendingChanges"})
	public void cmdSave(@BindingParam("win") Component comp) {
		if (dgProgramme == null || dgProgramme.get_ID() <= 0 || !isHasPendingChanges()) {
			return;
		}

		List<String> missingMandatoryDocs = findMissingMandatoryDocsForModifiedTranches();
		if (!missingMandatoryDocs.isEmpty()) {
			List<String> dialogMessages = new ArrayList<>();
			dialogMessages.add("Please upload all mandatory documents before saving:");
			dialogMessages.addAll(missingMandatoryDocs);
			MasterUtil.showInfoDialog("Mandatory Document Required", dialogMessages, null);
			return;
		}

		Trx trx = Trx.get(Trx.createTrxName("TrancheDocsSave"), true);
		try {
			for (List<TrancheDocRow> trancheRows : rowsByTrancheLineId.values()) {
				for (TrancheDocRow row : trancheRows) {
					if (!row.isDirty()) {
						continue;
					}
					persistRowChange(row, trx.getTrxName());
				}
			}
			trx.commit(true);
			for (List<TrancheDocRow> trancheRows : rowsByTrancheLineId.values()) {
				for (TrancheDocRow row : trancheRows) {
					row.markCommitted();
				}
			}
			detachWindow(comp);
			MasterUtil.showInfoDialog("Upload Tranche Documents", List.of("Tranche documents saved successfully."), null);
		} catch (Exception e) {
			trx.rollback();
			log.log(Level.SEVERE, "Failed to save tranche documents for registration " + dgProgramme.get_ID(), e);
			MasterUtil.showInfoDialog("Upload Tranche Documents",
					List.of("Failed to save tranche documents: " + e.getMessage()), null);
		} finally {
			trx.close();
		}
	}

	private List<String> findMissingMandatoryDocsForModifiedTranches() {
		List<String> missing = new ArrayList<>();
		for (List<TrancheDocRow> trancheRows : rowsByTrancheLineId.values()) {
			boolean trancheModified = trancheRows.stream().anyMatch(TrancheDocRow::isDirty);
			if (!trancheModified) {
				continue;
			}
			for (TrancheDocRow row : trancheRows) {
				if (row.isMandatory() && !row.isUploaded()) {
					missing.add("• Tranche " + row.getTrancheNo() + " - " + row.getDocName());
				}
			}
		}
		return missing;
	}

	private void persistRowChange(TrancheDocRow row, String trxName) {
		String prefix = row.getAttachmentPrefix();
		if (row.getPendingBytes() != null && row.getPendingBytes().length > 0 && !Util.isEmpty(row.getFileName(), true)) {
			boolean uploadedInView = false;
			if (viewTableId > 0 && viewRecordId > 0) {
				try {
					AttachmentUtil.addOrReplaceAttachmentEntry(
							viewTableId, viewRecordId, recordUU, row.getFileName(), row.getPendingBytes(), prefix, trxName);
					uploadedInView = true;
				} catch (Exception e) {
					log.log(Level.WARNING, "Failed to save attachment on ZZ_LearnerInfo_V, falling back to ZZLearnerDGProgramme", e);
				}
			}
			if (!uploadedInView) {
				AttachmentUtil.addOrReplaceAttachmentEntry(
						dgProgramme.get_Table_ID(), dgProgramme.get_ID(), recordUU,
						row.getFileName(), row.getPendingBytes(), prefix, trxName);
			}
		} else if (row.isPendingDelete()) {
			if (viewTableId > 0 && viewRecordId > 0) {
				try {
					AttachmentUtil.removeAttachmentEntry(viewTableId, viewRecordId, recordUU, prefix, trxName);
				} catch (Exception e) {
					log.log(Level.WARNING, "Failed to remove attachment on ZZ_LearnerInfo_V", e);
				}
			}
			AttachmentUtil.removeAttachmentEntry(
					dgProgramme.get_Table_ID(), dgProgramme.get_ID(), recordUU, prefix, trxName);
		}
	}

	@Command
	public void cmdClose(@BindingParam("win") Component comp) {
		detachWindow(comp);
	}

	private static void detachWindow(Component comp) {
		if (comp instanceof Window win) {
			win.detach();
		}
	}

	private static byte[] readMediaBytes(Media media) {
		try {
			if (media.isBinary() && media.getByteData() != null) {
				return media.getByteData();
			}
			try (InputStream in = media.getStreamData();
					ByteArrayOutputStream out = new ByteArrayOutputStream(32 * 1024)) {
				if (in != null) {
					byte[] buf = new byte[32 * 1024];
					int n;
					while ((n = in.read(buf)) > 0) {
						out.write(buf, 0, n);
					}
					return out.toByteArray();
				}
			}
			if (!media.isBinary() && media.getStringData() != null) {
				return media.getStringData().getBytes(StandardCharsets.UTF_8);
			}
			return null;
		} catch (Exception e) {
			throw new AdempiereException("Unable to read uploaded file", e);
		}
	}

	private static String extractSimpleFileName(String rawName) {
		if (Util.isEmpty(rawName, true)) {
			return "document";
		}
		String normalized = rawName.replace('\\', '/');
		int slashIdx = normalized.lastIndexOf('/');
		return slashIdx >= 0 ? normalized.substring(slashIdx + 1) : normalized;
	}

	private static String buildAttachmentPrefix(int trancheNo, String docName) {
		String cleanName = docName == null ? "" : docName.trim().replace(":", " -").replace("/", "");
		if (cleanName.isEmpty()) {
			cleanName = "Document";
		}
		return "Tranche " + trancheNo + " - " + cleanName;
	}

	private static String textOrEmpty(String value) {
		return value != null ? value : "";
	}

	public boolean isHasPendingChanges() {
		for (List<TrancheDocRow> trancheRows : rowsByTrancheLineId.values()) {
			for (TrancheDocRow row : trancheRows) {
				if (row.isDirty()) {
					return true;
				}
			}
		}
		return false;
	}

	public String getTrancheLabel(X_ZZ_TrancheLine line) {
		return line != null ? "Tranche " + line.getZZ_Tranche() : "";
	}

	public String getDocNameHeader() {
		String title = MasterUtil.getNameOfColTranslated(I_ZZ_TrancheDocs.Table_Name, I_ZZ_TrancheDocs.COLUMNNAME_Name);
		return Util.isEmpty(title, true) ? "Document Name" : title;
	}

	public String getUploadSetting() {
		return AdempiereWebUI.getUploadSetting() + ",multiple=false";
	}

	public String getLearnerName() {
		return learnerName;
	}

	public String getIdNumber() {
		return idNumber;
	}

	public String getProgrammeName() {
		return programmeName;
	}

	public String getFinancialYearLabel() {
		return financialYearLabel;
	}

	public ListModelList<X_ZZ_TrancheLine> getTrancheOptions() {
		return trancheOptions;
	}

	public X_ZZ_TrancheLine getSelectedTranche() {
		return selectedTranche;
	}

	public void setSelectedTranche(X_ZZ_TrancheLine selectedTranche) {
		this.selectedTranche = selectedTranche;
	}

	public ListModelList<TrancheDocRow> getDocRows() {
		return docRows;
	}
}
