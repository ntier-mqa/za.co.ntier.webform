package za.co.ntier.report;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.compiere.model.I_C_BPartner_Location;
import org.compiere.model.I_C_City;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MCity;
import org.compiere.model.MColumn;
import org.compiere.model.MCountry;
import org.compiere.model.MLocation;
import org.compiere.model.MRefList;
import org.compiere.model.MRegion;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Util;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperReport;
import za.co.ntier.api.model.I_AD_User;
import za.co.ntier.api.model.I_C_BP_AC;
import za.co.ntier.api.model.I_C_BP_SkillsProgramme;
import za.co.ntier.api.model.I_C_BPartner;
import za.co.ntier.api.model.I_ZZLearnerDGProgramme;
import za.co.ntier.api.model.I_ZZPerson;
import za.co.ntier.api.model.I_ZZPersonAddress;
import za.co.ntier.api.model.I_ZZProvider;
import za.co.ntier.api.model.I_ZZSkillsProgramme;
import za.co.ntier.api.model.I_ZZ_PostSchoolEducation_Details;
import za.co.ntier.api.model.X_ZZLearner;
import za.co.ntier.api.model.X_ZZLearnerDGProgramme;
import za.co.ntier.api.model.X_ZZLearnerQCTOSkillsProgramme;
import za.co.ntier.api.model.X_ZZLearnerSkillsProgramme;
import za.co.ntier.api.model.X_ZZLkpOfoOccupation;
import za.co.ntier.api.model.X_ZZLkpOfoOccupationTree;
import za.co.ntier.api.model.X_ZZLkpSchoolEmis;
import za.co.ntier.api.model.X_ZZPerson;
import za.co.ntier.api.model.X_ZZQctoSkillsProgramme;
import za.co.ntier.api.model.X_ZZSkillsProgramme;
import za.co.ntier.api.model.X_ZZ_LI_CitizenResidentialStatus;
import za.co.ntier.api.model.X_ZZ_LI_Disability;
import za.co.ntier.api.model.X_ZZ_LI_HighestEducation;
import za.co.ntier.api.model.X_ZZ_LI_HomeLanguage;
import za.co.ntier.api.model.X_ZZ_LI_SocioEconomicStatus;
import za.co.ntier.api.model.X_ZZ_Nationality;
import za.co.ntier.api.model.X_ZZ_Program_Master_Data;
import za.co.ntier.api.model.X_ZZ_SETA_Master;

/**
 * Learner Programmes Agreement (MQA/COM/00/000) report generator for
 * Mining Community Development Grant, Unemployed Youth Development Projects,
 * and Small Business and Cooperatives Support Project.
 */
public final class LearnerProgrammesAgreementReport
{
	private static final CLogger log = CLogger.getCLogger(LearnerProgrammesAgreementReport.class);

	private static final String REPORT_PATH = "/za/co/ntier/report/jrxmls/LearnerProgrammesAgreement.jrxml";
	private static final DateTimeFormatter DISPLAY_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ENGLISH);

	private static final String VIEW_LEARNER_INFO = "ZZ_LearnerInfo_V";
	private static final String COL_LEARNER_INFO_V_ID = "ZZ_LearnerInfo_V_ID";
	private static final String COL_IDNO = "idno";
	private static final String COL_ORG_PHONE = "ZZOrgPhone";
	private static final String COL_ORG_EMAIL = "ZZOrgEmail";
	private static final String COL_ORG_REG_NO = "ZZOrgRegistrationNumber";
	private static final String COL_SAQA_PROVIDER_CODE = "Saqa_Provider_Code";

	private static final String ADDR_TYPE_POSTAL = "Postal";
	private static final String ADDR_TYPE_PHYSICAL = "Physical";
	private static final String BPL_POSTAL_ADDRESS = "Postal Address";
	private static final String BPL_BUSINESS_ADDRESS = "Business Address";

	private static JasperReport cachedReport;

	private LearnerProgrammesAgreementReport()
	{
	}

	/** Compile or retrieve the cached JasperReport template. */
	public static synchronized JasperReport getReport() throws JRException
	{
		if (cachedReport == null)
		{
			cachedReport = ContractReportSupport.compileReport(
					LearnerProgrammesAgreementReport.class,
					REPORT_PATH,
					"Learner Programmes Agreement report");
		}
		return cachedReport;
	}

	/** Render PDF bytes from a populated agreement data map. */
	public static byte[] render(Map<String, Object> data) throws JRException
	{
		Map<String, Object> reportData = new LinkedHashMap<>();
		if (data != null)
		{
			reportData.putAll(data);
		}
		if (!reportData.containsKey("PrintDate"))
		{
			reportData.put("PrintDate", LocalDate.now().format(DISPLAY_DATE_FORMAT));
		}
		return ContractReportSupport.renderPdf(LearnerProgrammesAgreementReport.class, getReport(), reportData);
	}

	/** Build report data from a saved registration record via ZZ_LearnerInfo_V. */
	public static Map<String, Object> buildData(X_ZZLearnerDGProgramme registration, String trxName)
	{
		if (registration == null)
		{
			return new LinkedHashMap<>();
		}
		return buildDataFromView(registration.getCtx(), registration.getZZLearnerDGProgramme_ID(), registration, trxName);
	}

	/** Build report data from ZZ_LearnerInfo_V by ZZ_LearnerInfo_V_ID. */
	public static Map<String, Object> buildDataFromView(Properties ctx, int learnerInfoVId, String trxName)
	{
		return buildDataFromView(ctx, learnerInfoVId, null, trxName);
	}

	private static Map<String, Object> buildDataFromView(
			Properties ctx,
			int learnerInfoVId,
			X_ZZLearnerDGProgramme fallbackRegistration,
			String trxName)
	{
		Map<String, Object> data = new LinkedHashMap<>();
		Properties safeCtx = ctx != null ? ctx : Env.getCtx();

		ViewRow viewRow = learnerInfoVId > 0 ? loadViewRow(learnerInfoVId, trxName) : null;
		X_ZZLearnerDGProgramme registration = fallbackRegistration;
		if (registration == null && learnerInfoVId > 0)
		{
			registration = new X_ZZLearnerDGProgramme(safeCtx, learnerInfoVId, trxName);
		}

		int learnerId = viewRow != null && viewRow.learnerId > 0
				? viewRow.learnerId
				: (registration != null ? registration.getZZLearner_ID() : 0);
		int programMasterId = viewRow != null && viewRow.programMasterDataId > 0
				? viewRow.programMasterDataId
				: (registration != null ? resolveProgramMasterDataId(registration) : 0);
		int agentId = viewRow != null && viewRow.agentId > 0
				? viewRow.agentId
				: (registration != null ? registration.getZZ_Agent_ID() : 0);
		int sdpId = viewRow != null && viewRow.sdpId > 0
				? viewRow.sdpId
				: (registration != null ? registration.getZZ_SDP_ID() : 0);
		int setaMasterId = viewRow != null && viewRow.setaMasterId > 0
				? viewRow.setaMasterId
				: (registration != null ? registration.getZZ_SETA_Master_ID() : 0);

		String programTitle = viewRow != null && !Util.isEmpty(viewRow.programTitle)
				? viewRow.programTitle
				: (registration != null ? ContractReportSupport.safeText(registration.getZZProgramTitle()) : "");
		String programCode = viewRow != null && !Util.isEmpty(viewRow.programCode)
				? viewRow.programCode
				: (registration != null ? ContractReportSupport.safeText(registration.getZZProgramCode()) : "");
		Timestamp commencementDate = viewRow != null && viewRow.commencementDate != null
				? viewRow.commencementDate
				: (registration != null ? registration.getZZCommencementDate() : null);
		Timestamp completionDate = viewRow != null && viewRow.completionDate != null
				? viewRow.completionDate
				: (registration != null ? registration.getZZCompletionDate() : null);

		int learnerSkillsId = viewRow != null && viewRow.learnerSkillsProgrammeId > 0
				? viewRow.learnerSkillsProgrammeId
				: (registration != null ? registration.getZZLearnerSkillsProgramme_ID() : 0);
		int learnerQctoSkillsId = viewRow != null && viewRow.learnerQctoSkillsProgrammeId > 0
				? viewRow.learnerQctoSkillsProgrammeId
				: (registration != null ? registration.getZZLearnerQCTOSkillsProgramme_ID() : 0);

		populateBannerTitle(safeCtx, programMasterId, data, trxName);
		populateLearnerDetails(safeCtx, learnerId, viewRow, data, trxName);
		SkillsProgrammeSelection progSelection = populateLearningProgrammeDetails(
				safeCtx, registration, learnerSkillsId, learnerQctoSkillsId,
				programTitle, programCode, commencementDate, completionDate, data, trxName);
		populateTrainingProviderDetails(safeCtx, agentId, progSelection, data, trxName);
		populateServiceProviderDetails(safeCtx, sdpId, registration, data, trxName);
		populateSetaDetails(safeCtx, setaMasterId, data, trxName);
		data.put("PrintDate", LocalDate.now().format(DISPLAY_DATE_FORMAT));

		return data;
	}

	/** Format download filename as &lt;Project_Title&gt;_Agreement_&lt;Learner&gt;.pdf. */
	public static String getAgreementFileName(Map<String, Object> data)
	{
		String projectTitle = data != null ? ContractReportSupport.safeText(data.get("ProjectTitle")) : "";
		String sanitizedProject = projectTitle.trim()
				.replaceAll("\\s+", "_")
				.replaceAll("[^a-zA-Z0-9_]+", "")
				.replaceAll("_+", "_")
				.replaceAll("^_+|_+$", "");
		String prefix = !sanitizedProject.isEmpty()
				? sanitizedProject + "_Agreement"
				: "Learner_Programmes_Agreement";
		return ContractReportSupport.getContractFileName(prefix, data);
	}

	private static ViewRow loadViewRow(int learnerInfoVId, String trxName)
	{
		String sql = "SELECT "
				+ I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearner_ID + ", "
				+ I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Program_Master_Data_ID + ", "
				+ I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_Agent_ID + ", "
				+ I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SDP_ID + ", "
				+ I_ZZLearnerDGProgramme.COLUMNNAME_ZZ_SETA_Master_ID + ", "
				+ I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramCode + ", "
				+ I_ZZLearnerDGProgramme.COLUMNNAME_ZZProgramTitle + ", "
				+ I_ZZLearnerDGProgramme.COLUMNNAME_ZZCommencementDate + ", "
				+ I_ZZLearnerDGProgramme.COLUMNNAME_ZZCompletionDate + ", "
				+ I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerSkillsProgramme_ID + ", "
				+ I_ZZLearnerDGProgramme.COLUMNNAME_ZZLearnerQCTOSkillsProgramme_ID + ", "
				+ COL_IDNO + ", "
				+ I_ZZPerson.COLUMNNAME_ZZFirstName + ", "
				+ I_ZZPerson.COLUMNNAME_Surname
				+ " FROM " + VIEW_LEARNER_INFO
				+ " WHERE " + COL_LEARNER_INFO_V_ID + " = ?";

		try (PreparedStatement pstmt = DB.prepareStatement(sql, trxName))
		{
			pstmt.setInt(1, learnerInfoVId);
			try (ResultSet rs = pstmt.executeQuery())
			{
				if (rs.next())
				{
					ViewRow row = new ViewRow();
					row.learnerId = rs.getInt(1);
					row.programMasterDataId = rs.getInt(2);
					row.agentId = rs.getInt(3);
					row.sdpId = rs.getInt(4);
					row.setaMasterId = rs.getInt(5);
					row.programCode = ContractReportSupport.safeText(rs.getString(6));
					row.programTitle = ContractReportSupport.safeText(rs.getString(7));
					row.commencementDate = rs.getTimestamp(8);
					row.completionDate = rs.getTimestamp(9);
					row.learnerSkillsProgrammeId = rs.getInt(10);
					row.learnerQctoSkillsProgrammeId = rs.getInt(11);
					row.idNo = ContractReportSupport.safeText(rs.getString(12));
					row.firstName = ContractReportSupport.safeText(rs.getString(13));
					row.surname = ContractReportSupport.safeText(rs.getString(14));
					return row;
				}
			}
		}
		catch (SQLException e)
		{
			log.log(Level.WARNING, "Failed to query " + VIEW_LEARNER_INFO + " for ID=" + learnerInfoVId, e);
		}
		return null;
	}

	private static int resolveProgramMasterDataId(X_ZZLearnerDGProgramme registration)
	{
		if (registration.getZZ_DGProgram_ID() > 0)
		{
			return registration.getZZ_DGProgram_ID();
		}
		return registration.getZZ_Program_Master_Data_ID();
	}

	private static void populateBannerTitle(
			Properties ctx,
			int programMasterId,
			Map<String, Object> data,
			String trxName)
	{
		String projectTitle = "";
		if (programMasterId > 0)
		{
			X_ZZ_Program_Master_Data pmd = new X_ZZ_Program_Master_Data(ctx, programMasterId, trxName);
			if (pmd.get_ID() > 0)
			{
				projectTitle = ContractReportSupport.firstNonEmpty(pmd.getTitle(), pmd.getName());
			}
		}
		data.put("ProjectTitle", projectTitle);
		String banner = Util.isEmpty(projectTitle)
				? "SKILLS PROGRAMMES"
				: "SKILLS PROGRAMMES: " + projectTitle.toUpperCase(Locale.ENGLISH);
		data.put("BannerTitle", banner);
	}

	private static void populateLearnerDetails(
			Properties ctx,
			int learnerId,
			ViewRow viewRow,
			Map<String, Object> data,
			String trxName)
	{
		X_ZZLearner learner = learnerId > 0 ? new X_ZZLearner(ctx, learnerId, trxName) : null;
		X_ZZPerson person = learner != null && learner.getZZPerson_ID() > 0
				? new X_ZZPerson(ctx, learner.getZZPerson_ID(), trxName)
				: null;

		if (person == null)
		{
			String firstName = viewRow != null ? viewRow.firstName : "";
			String surname = viewRow != null ? viewRow.surname : "";
			data.put("LearnerFirstNames", firstName);
			data.put("LearnerSurname", surname);
			data.put("LearnerName", joinSpace(firstName, surname));
			data.put("LearnerId", viewRow != null ? viewRow.idNo : "");
			data.put("SignLearnerSurname", surname);
			data.put("SignLearnerFullNames", firstName);
			return;
		}

		populateLearnerIdentity(ctx, person, viewRow, data, trxName);
		populateLearnerAddresses(ctx, person, data, trxName);
		populateLearnerEducation(ctx, learnerId, person, data, trxName);
	}

	private static void populateLearnerIdentity(
			Properties ctx,
			X_ZZPerson person,
			ViewRow viewRow,
			Map<String, Object> data,
			String trxName)
	{
		data.put("LearnerTitle", displayRefList(ctx, person, I_ZZPerson.COLUMNNAME_ZZLkpTitle));
		String firstNames = joinSpace(person.getZZFirstName(), person.getZZMiddleName(), person.getZZMiddleName2());
		if (Util.isEmpty(firstNames) && viewRow != null)
		{
			firstNames = viewRow.firstName;
		}
		String surname = ContractReportSupport.firstNonEmpty(
				person.getSurname(),
				viewRow != null ? viewRow.surname : "");

		data.put("LearnerFirstNames", firstNames);
		data.put("LearnerSurname", surname);
		data.put("LearnerName", joinSpace(firstNames, surname));
		data.put("SignLearnerSurname", surname);
		data.put("SignLearnerFullNames", firstNames);

		data.put("LearnerId", ContractReportSupport.firstNonEmpty(
				person.getZZ_ID_Passport_No(),
				person.getZZOtherIDNo(),
				viewRow != null ? viewRow.idNo : ""));
		data.put("LearnerDob", formatDate(person.getBirthday()));
		data.put("LearnerGender", displayRefList(ctx, person, I_ZZPerson.COLUMNNAME_ZZGender));

		int citizenStatusId = person.getZZ_LI_CitizenResidentialStatus_ID();
		String citizenStatusName = recordName(citizenStatusId > 0
				? new X_ZZ_LI_CitizenResidentialStatus(ctx, citizenStatusId, trxName) : null);
		data.put("LearnerSACitizen", isSouthAfrican(citizenStatusName));

		int nationalityId = person.getZZ_Nationality_ID();
		String nationalityName = recordName(nationalityId > 0
				? new X_ZZ_Nationality(ctx, nationalityId, trxName) : null);
		data.put("LearnerCitizenship", ContractReportSupport.firstNonEmpty(nationalityName, citizenStatusName));

		populateEquityCheckboxes(
				ContractReportSupport.safeText(person.getZZEquity()),
				displayRefList(ctx, person, I_ZZPerson.COLUMNNAME_ZZEquity),
				data);

		boolean hasDisability = person.isZZ_IsDisability();
		data.put("DisabilityYes", hasDisability ? "X" : "");
		data.put("DisabilityNo", person.get_Value(I_ZZPerson.COLUMNNAME_ZZ_IsDisability) != null && !hasDisability ? "X" : "");
		int disabilityId = person.getZZ_LI_Disability_ID();
		data.put("DisabilityStatus", hasDisability && disabilityId > 0
				? recordName(new X_ZZ_LI_Disability(ctx, disabilityId, trxName)) : "");

		int homeLangId = person.getZZ_LI_HomeLanguage_ID();
		data.put("LearnerHomeLanguage", recordName(homeLangId > 0
				? new X_ZZ_LI_HomeLanguage(ctx, homeLangId, trxName) : null));

		// Living in Rural or Urban Area has no direct schema field in ZZPerson / ZZLkpStatssaAreaCode.
		data.put("LearnerRuralUrban", "");

		int socioId = person.getZZ_LI_SocioEconomicStatus_ID();
		data.put("LearnerSocioEconomicStatus", recordName(socioId > 0
				? new X_ZZ_LI_SocioEconomicStatus(ctx, socioId, trxName) : null));
	}

	private static void populateLearnerAddresses(
			Properties ctx,
			X_ZZPerson person,
			Map<String, Object> data,
			String trxName)
	{
		AddressParts postal = extractLocationParts(ctx, person.getZZPostalLocation_ID(), trxName);
		AddressParts physical = extractLocationParts(ctx, person.getZZPhysicalLocation_ID(), trxName);

		data.put("LearnerPostalAddress", postal.streetLines);
		data.put("LearnerPostalTown", postal.town);
		data.put("LearnerPostalCode", postal.postalCode);

		data.put("LearnerHomeAddress", physical.streetLines);
		data.put("LearnerHomeTown", physical.town);
		data.put("LearnerHomeCode", physical.postalCode);

		data.put("LearnerCountry", ContractReportSupport.firstNonEmpty(physical.country, postal.country));
		data.put("LearnerProvince", ContractReportSupport.firstNonEmpty(physical.province, postal.province));
		// C_Location has no Municipality column.
		data.put("LearnerMunicipality", "");

		PhonePair learnerPhones = resolvePhones(person.getPhone(), person.getPhone2());
		data.put("LearnerPhone", learnerPhones.landline);
		data.put("LearnerCell", learnerPhones.mobile);
		data.put("LearnerEmail", ContractReportSupport.safeText(person.getEMail()));
	}

	private static void populateLearnerEducation(
			Properties ctx,
			int learnerId,
			X_ZZPerson person,
			Map<String, Object> data,
			String trxName)
	{
		int highestEdId = person.getZZ_LI_HighestEducation_ID();
		String highestLevel = recordName(highestEdId > 0
				? new X_ZZ_LI_HighestEducation(ctx, highestEdId, trxName) : null);

		String highestTitle = "";
		List<PO> postSchoolList = new Query(
				ctx, I_ZZ_PostSchoolEducation_Details.Table_Name,
				I_ZZ_PostSchoolEducation_Details.COLUMNNAME_ZZLearner_ID + " = ?", trxName)
				.setParameters(learnerId)
				.setOnlyActiveRecords(true)
				.list();
		if (postSchoolList.size() == 1)
		{
			PO ps = postSchoolList.get(0);
			String qual = ContractReportSupport.safeText(
					ps.get_ValueAsString(I_ZZ_PostSchoolEducation_Details.COLUMNNAME_Qualification));
			String name = ContractReportSupport.safeText(
					ps.get_ValueAsString(I_ZZ_PostSchoolEducation_Details.COLUMNNAME_Name));
			if (Util.isEmpty(highestLevel))
			{
				highestLevel = qual;
			}
			highestTitle = ContractReportSupport.firstNonEmpty(name, qual);
		}

		data.put("LearnerHighestLevel", highestLevel);
		data.put("LearnerHighestTitle", highestTitle);

		int schoolId = person.getZZLkpSchoolEmis_ID();
		data.put("LearnerLastSchool", recordName(schoolId > 0
				? new X_ZZLkpSchoolEmis(ctx, schoolId, trxName) : null));
		data.put("LearnerYearAttendance", person.getZZLastSchoolYear() > 0 ? String.valueOf(person.getZZLastSchoolYear()) : "");
	}

	private static SkillsProgrammeSelection populateLearningProgrammeDetails(
			Properties ctx,
			X_ZZLearnerDGProgramme registration,
			int learnerSkillsId,
			int learnerQctoSkillsId,
			String fallbackTitle,
			String fallbackCode,
			Timestamp commencementDate,
			Timestamp completionDate,
			Map<String, Object> data,
			String trxName)
	{
		SkillsProgrammeSelection selection = new SkillsProgrammeSelection();

		int spId = 0;
		int qctoSpId = 0;

		if (learnerSkillsId > 0)
		{
			X_ZZLearnerSkillsProgramme lsp = new X_ZZLearnerSkillsProgramme(ctx, learnerSkillsId, trxName);
			if (lsp.get_ID() > 0)
			{
				spId = lsp.getZZSkillsProgramme_ID();
			}
		}
		if (learnerQctoSkillsId > 0)
		{
			X_ZZLearnerQCTOSkillsProgramme lqsp = new X_ZZLearnerQCTOSkillsProgramme(ctx, learnerQctoSkillsId, trxName);
			if (lqsp.get_ID() > 0)
			{
				qctoSpId = lqsp.getZZQctoSkillsProgramme_ID();
			}
		}

		if (spId <= 0 && registration != null)
		{
			String rawProgId = ContractReportSupport.safeText(registration.getzzlearnerprogram_id());
			if (rawProgId.matches("\\d+"))
			{
				int parsedId = Integer.parseInt(rawProgId);
				if (parsedId > 0)
				{
					X_ZZSkillsProgramme candidate = new X_ZZSkillsProgramme(ctx, parsedId, trxName);
					if (candidate.get_ID() > 0)
					{
						spId = candidate.get_ID();
					}
				}
			}
		}

		if (spId <= 0 && !Util.isEmpty(fallbackCode))
		{
			PO byCode = new Query(
					ctx, I_ZZSkillsProgramme.Table_Name,
					I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgrammeCode + " = ?", trxName)
					.setParameters(fallbackCode)
					.setOnlyActiveRecords(true)
					.first();
			if (byCode != null)
			{
				spId = byCode.get_ID();
			}
		}

		PO programmeRecord = null;
		if (spId > 0)
		{
			X_ZZSkillsProgramme sp = new X_ZZSkillsProgramme(ctx, spId, trxName);
			if (sp.get_ID() > 0)
			{
				selection.skillsProgrammeId = sp.get_ID();
				programmeRecord = sp;
			}
		}
		else if (qctoSpId > 0)
		{
			X_ZZQctoSkillsProgramme qsp = new X_ZZQctoSkillsProgramme(ctx, qctoSpId, trxName);
			if (qsp.get_ID() > 0)
			{
				selection.qctoSkillsProgrammeId = qsp.get_ID();
				programmeRecord = qsp;
			}
		}

		applySkillsProgrammeFields(ctx, programmeRecord, fallbackTitle, fallbackCode, data, trxName);
		data.put("ProgrammeStartDate", formatDate(commencementDate));
		data.put("ProgrammeEndDate", formatDate(completionDate));
		return selection;
	}

	private static void applySkillsProgrammeFields(
			Properties ctx,
			PO programmeRecord,
			String fallbackTitle,
			String fallbackCode,
			Map<String, Object> data,
			String trxName)
	{
		String title = fallbackTitle;
		String code = fallbackCode;
		String nqfLevel = "";
		String credits = "";
		String ofoCode = "";

		if (programmeRecord != null && programmeRecord.get_ID() > 0)
		{
			title = ContractReportSupport.firstNonEmpty(
					getOptionalString(programmeRecord, I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgrammeTitle),
					getOptionalString(programmeRecord, I_ZZSkillsProgramme.COLUMNNAME_Name),
					title);
			code = ContractReportSupport.firstNonEmpty(
					getOptionalString(programmeRecord, I_ZZSkillsProgramme.COLUMNNAME_ZZSkillsProgrammeCode),
					code);
			nqfLevel = getOptionalString(programmeRecord, I_ZZSkillsProgramme.COLUMNNAME_ZZNqfLevel);
			int creditVal = getOptionalInt(programmeRecord, I_ZZSkillsProgramme.COLUMNNAME_ZZCredits);
			credits = creditVal > 0 ? String.valueOf(creditVal) : "";
			ofoCode = resolveOfoCode(ctx,
					getOptionalInt(programmeRecord, I_ZZSkillsProgramme.COLUMNNAME_ZZLkpOfoOccupationTree_ID),
					getOptionalInt(programmeRecord, I_C_BP_SkillsProgramme.COLUMNNAME_ZZLkpOfoOccupation_ID),
					trxName);
		}

		data.put("ProgrammeTitle", title);
		data.put("ProgrammeCode", code);
		data.put("ProgrammeNqfLevel", nqfLevel);
		data.put("ProgrammeCredits", credits);
		data.put("ProgrammeOfoCode", ofoCode);
	}

	private static void populateTrainingProviderDetails(
			Properties ctx,
			int agentId,
			SkillsProgrammeSelection progSelection,
			Map<String, Object> data,
			String trxName)
	{
		if (agentId <= 0)
		{
			return;
		}

		MBPartner agent = new MBPartner(ctx, agentId, trxName);
		if (agent.get_ID() <= 0)
		{
			return;
		}

		data.put("TpName", ContractReportSupport.safeText(agent.getName()));
		data.put("TpProviderCode", resolveProviderCode(ctx, agent, trxName));
		data.put("TpAccreditationNo", resolveAccreditationNumber(ctx, agentId, progSelection, trxName));
		data.put("TpSdlNo", ContractReportSupport.firstNonEmpty(
				agent.get_ValueAsString(I_C_BPartner.COLUMNNAME_ZZ_SDL_No),
				agent.getValue()));
		// No Capacity column exists on C_BPartner / ZZProvider.
		data.put("TpCapacity", "");

		MUser contact = findBestContact(agent, 0, trxName);
		String contactName = contact != null ? formatContactDisplayName(contact) : "";
		data.put("TpContactPerson", contactName);

		String bpOrgPhone = getOptionalString(agent, COL_ORG_PHONE);
		String bpOrgEmail = getOptionalString(agent, COL_ORG_EMAIL);
		String userPhone = contact != null ? ContractReportSupport.safeText(contact.getPhone()) : "";
		String userPhone2 = contact != null ? ContractReportSupport.safeText(contact.getPhone2()) : "";
		PhonePair tpPhones = resolvePhones(
				ContractReportSupport.firstNonEmpty(userPhone, bpOrgPhone),
				userPhone2);

		data.put("TpContactNo", ContractReportSupport.firstNonEmpty(tpPhones.mobile, tpPhones.landline, bpOrgPhone));
		data.put("TpPhone", tpPhones.landline);
		data.put("TpCell", tpPhones.mobile);
		data.put("TpEmail", ContractReportSupport.firstNonEmpty(
				contact != null ? contact.getEMail() : "",
				bpOrgEmail));

		AddressParts postal = resolvePartnerAddress(ctx, agent, ADDR_TYPE_POSTAL, BPL_POSTAL_ADDRESS, false, trxName);
		AddressParts business = resolvePartnerAddress(ctx, agent, ADDR_TYPE_PHYSICAL, BPL_BUSINESS_ADDRESS, true, trxName);

		data.put("TpPostalAddress", postal.streetLines);
		data.put("TpPostalTown", postal.town);
		data.put("TpPostalCode", postal.postalCode);

		data.put("TpBusinessAddress", business.streetLines);
		data.put("TpBusinessTown", business.town);
		data.put("TpBusinessCode", business.postalCode);

		data.put("TpCountry", ContractReportSupport.firstNonEmpty(business.country, postal.country));
		data.put("TpProvince", ContractReportSupport.firstNonEmpty(business.province, postal.province));
		data.put("TpMunicipality", ContractReportSupport.safeText(
				agent.get_ValueAsString(I_C_BPartner.COLUMNNAME_ZZ_Municipality_District)));

		if (contact != null)
		{
			SignatureNames sig = extractSignatureNames(contact);
			data.put("SignTpSurname", sig.surname);
			data.put("SignTpFullNames", sig.fullNames);
		}
	}

	private static void populateServiceProviderDetails(
			Properties ctx,
			int sdpId,
			X_ZZLearnerDGProgramme registration,
			Map<String, Object> data,
			String trxName)
	{
		if (sdpId <= 0)
		{
			return;
		}

		MBPartner sdp = new MBPartner(ctx, sdpId, trxName);
		if (sdp.get_ID() <= 0)
		{
			return;
		}

		String spName = ContractReportSupport.safeText(sdp.getName());
		String tradingName = ContractReportSupport.safeText(sdp.getName2());
		if (tradingName.equalsIgnoreCase(spName))
		{
			tradingName = "";
		}

		String regNo = ContractReportSupport.firstNonEmpty(
				sdp.get_ValueAsString(I_C_BPartner.COLUMNNAME_ZZ_Business_Reg_No),
				getOptionalString(sdp, COL_ORG_REG_NO));

		data.put("SpName", spName);
		data.put("SpCompanyRegNo", regNo);
		data.put("SpTradingName", tradingName);
		data.put("SpSdlNo", ContractReportSupport.firstNonEmpty(
				sdp.get_ValueAsString(I_C_BPartner.COLUMNNAME_ZZ_SDL_No),
				sdp.getValue()));

		int preferredContactId = registration != null ? registration.getZZLeadSDProviderContact_ID() : 0;
		MUser contact = findBestContact(sdp, preferredContactId, trxName);
		if (contact != null)
		{
			data.put("SpContactPerson", formatContactDisplayName(contact));
			data.put("SpContactNo", ContractReportSupport.firstNonEmpty(
					contact.getPhone(),
					contact.getPhone2(),
					getOptionalString(sdp, COL_ORG_PHONE)));
			data.put("SpEmail", ContractReportSupport.firstNonEmpty(
					contact.getEMail(),
					getOptionalString(sdp, COL_ORG_EMAIL)));

			SignatureNames sig = extractSignatureNames(contact);
			data.put("SignSpSurname", sig.surname);
			data.put("SignSpFullNames", sig.fullNames);
		}
		else
		{
			data.put("SpContactNo", getOptionalString(sdp, COL_ORG_PHONE));
			data.put("SpEmail", getOptionalString(sdp, COL_ORG_EMAIL));
		}
	}

	private static void populateSetaDetails(
			Properties ctx,
			int setaMasterId,
			Map<String, Object> data,
			String trxName)
	{
		if (setaMasterId <= 0)
		{
			return;
		}
		X_ZZ_SETA_Master seta = new X_ZZ_SETA_Master(ctx, setaMasterId, trxName);
		if (seta.get_ID() > 0)
		{
			data.put("SetaName", ContractReportSupport.safeText(seta.getName()));
			data.put("SetaNumber", ContractReportSupport.safeText(seta.getValue()));
		}
	}

	private static String resolveProviderCode(Properties ctx, MBPartner partner, String trxName)
	{
		PO provider = new Query(
				ctx, I_ZZProvider.Table_Name,
				I_C_BPartner.COLUMNNAME_C_BPartner_ID + " = ?", trxName)
				.setParameters(partner.get_ID())
				.setOnlyActiveRecords(true)
				.first();
		if (provider != null)
		{
			String code = ContractReportSupport.firstNonEmpty(
					getOptionalString(provider, I_ZZProvider.COLUMNNAME_ZZProviderCode),
					getOptionalString(provider, COL_SAQA_PROVIDER_CODE),
					getOptionalString(provider, I_ZZProvider.COLUMNNAME_Value));
			if (!Util.isEmpty(code))
			{
				return code;
			}
		}
		return ContractReportSupport.safeText(partner.getValue());
	}

	private static String resolveAccreditationNumber(
			Properties ctx,
			int partnerId,
			SkillsProgrammeSelection progSelection,
			String trxName)
	{
		if (progSelection != null)
		{
			String spAccred = findBpSkillsAccreditation(
					ctx, partnerId, I_C_BP_SkillsProgramme.COLUMNNAME_ZZSkillsProgramme_ID,
					progSelection.skillsProgrammeId, trxName);
			if (!Util.isEmpty(spAccred))
			{
				return spAccred;
			}
			String qctoAccred = findBpSkillsAccreditation(
					ctx, partnerId, I_C_BP_SkillsProgramme.COLUMNNAME_ZZQctoSkillsProgramme_ID,
					progSelection.qctoSkillsProgrammeId, trxName);
			if (!Util.isEmpty(qctoAccred))
			{
				return qctoAccred;
			}
		}

		List<PO> acRecords = new Query(
				ctx, I_C_BP_AC.Table_Name,
				I_C_BP_AC.COLUMNNAME_C_BPartner_ID + " = ?", trxName)
				.setParameters(partnerId)
				.setOnlyActiveRecords(true)
				.list();
		if (acRecords.size() == 1)
		{
			return ContractReportSupport.safeText(
					acRecords.get(0).get_ValueAsString(I_C_BP_AC.COLUMNNAME_ZZ_AccreditationNumber));
		}
		return "";
	}

	private static String findBpSkillsAccreditation(
			Properties ctx,
			int partnerId,
			String columnName,
			int programmeId,
			String trxName)
	{
		if (programmeId <= 0)
		{
			return "";
		}
		PO bpSp = new Query(
				ctx, I_C_BP_SkillsProgramme.Table_Name,
				I_C_BP_SkillsProgramme.COLUMNNAME_C_BPartner_ID + " = ? AND " + columnName + " = ?",
				trxName)
				.setParameters(partnerId, programmeId)
				.setOnlyActiveRecords(true)
				.first();
		return bpSp != null
				? ContractReportSupport.safeText(
						bpSp.get_ValueAsString(I_C_BP_SkillsProgramme.COLUMNNAME_ZZ_AccreditationNumber)).trim()
				: "";
	}

	private static MUser findBestContact(MBPartner partner, int preferredUserId, String trxName)
	{
		if (preferredUserId > 0)
		{
			MUser preferred = new MUser(partner.getCtx(), preferredUserId, trxName);
			if (preferred.isActive() && preferred.getC_BPartner_ID() == partner.get_ID())
			{
				return preferred;
			}
		}

		List<MUser> contacts = new Query(
				partner.getCtx(), I_AD_User.Table_Name,
				I_AD_User.COLUMNNAME_C_BPartner_ID + " = ?", trxName)
				.setParameters(partner.get_ID())
				.setOnlyActiveRecords(true)
				.setOrderBy(I_AD_User.COLUMNNAME_AD_User_ID + " ASC")
				.list();
		if (contacts.isEmpty())
		{
			return null;
		}
		for (MUser user : contacts)
		{
			if (!Util.isEmpty(user.getEMail()))
			{
				return user;
			}
		}
		return contacts.get(0);
	}

	private static AddressParts resolvePartnerAddress(
			Properties ctx,
			MBPartner partner,
			String personAddressType,
			String bplName,
			boolean allowDefaultLocationFallback,
			String trxName)
	{
		// Per OrgAddressLocationSync, named C_BPartner_Location ("Business Address" / "Postal Address")
		// is the master record for organisation addresses.
		List<MBPartnerLocation> bpls = new Query(
				ctx, I_C_BPartner_Location.Table_Name,
				I_C_BPartner_Location.COLUMNNAME_C_BPartner_ID + " = ?", trxName)
				.setParameters(partner.get_ID())
				.setOnlyActiveRecords(true)
				.setOrderBy(I_C_BPartner_Location.COLUMNNAME_Updated + " DESC, "
						+ I_C_BPartner_Location.COLUMNNAME_C_BPartner_Location_ID + " DESC")
				.list();

		for (MBPartnerLocation bpl : bpls)
		{
			if (bplName.equalsIgnoreCase(ContractReportSupport.safeText(bpl.getName()).trim())
					&& bpl.getC_Location_ID() > 0)
			{
				AddressParts namedParts = extractLocationParts(ctx, bpl.getC_Location_ID(), trxName);
				if (hasAddressData(namedParts))
				{
					return namedParts;
				}
			}
		}

		PO pa = new Query(
				ctx, I_ZZPersonAddress.Table_Name,
				I_ZZPersonAddress.COLUMNNAME_C_BPartner_ID + " = ? AND "
						+ I_ZZPersonAddress.COLUMNNAME_ZZAddressType + " = ?",
				trxName)
				.setParameters(partner.get_ID(), personAddressType)
				.setOnlyActiveRecords(true)
				.setOrderBy(I_ZZPersonAddress.COLUMNNAME_Updated + " DESC, "
						+ I_ZZPersonAddress.COLUMNNAME_ZZPersonAddress_ID + " DESC")
				.first();

		if (pa != null)
		{
			AddressParts parts = extractPersonAddressParts(ctx, pa, trxName);
			if (hasAddressData(parts))
			{
				return parts;
			}
		}

		if (allowDefaultLocationFallback)
		{
			for (MBPartnerLocation bpl : bpls)
			{
				if (bpl.getC_Location_ID() > 0)
				{
					AddressParts fallbackParts = extractLocationParts(ctx, bpl.getC_Location_ID(), trxName);
					if (hasAddressData(fallbackParts))
					{
						return fallbackParts;
					}
				}
			}
		}
		return new AddressParts();
	}

	private static boolean hasAddressData(AddressParts parts)
	{
		return parts != null
				&& (!Util.isEmpty(parts.streetLines) || !Util.isEmpty(parts.town) || !Util.isEmpty(parts.postalCode));
	}

	private static AddressParts extractPersonAddressParts(Properties ctx, PO pa, String trxName)
	{
		AddressParts parts = new AddressParts();
		parts.streetLines = Stream.of(
				pa.get_ValueAsString(I_ZZPersonAddress.COLUMNNAME_ZZComplexSectionFarm),
				pa.get_ValueAsString(I_ZZPersonAddress.COLUMNNAME_Address1),
				pa.get_ValueAsString(I_ZZPersonAddress.COLUMNNAME_Address2),
				pa.get_ValueAsString(I_ZZPersonAddress.COLUMNNAME_Address3))
				.filter(s -> !Util.isEmpty(s))
				.map(String::trim)
				.collect(Collectors.joining(", "));
		int fallbackRegionId = 0;
		int countryId = 0;
		int cityId = pa.get_ValueAsInt(I_ZZPersonAddress.COLUMNNAME_C_City_ID);
		if (cityId > 0)
		{
			MCity city = new MCity(ctx, cityId, trxName);
			parts.town = ContractReportSupport.safeText(city.getName());
			fallbackRegionId = city.getC_Region_ID();
			countryId = city.getC_Country_ID();
		}
		parts.postalCode = ContractReportSupport.safeText(pa.get_ValueAsString(I_ZZPersonAddress.COLUMNNAME_Postal));
		int regionId = pa.get_ValueAsInt(I_ZZPersonAddress.COLUMNNAME_C_Region_ID);
		if (regionId <= 0)
		{
			regionId = fallbackRegionId;
		}
		String regionName = "";
		if (regionId > 0)
		{
			MRegion region = MRegion.get(ctx, regionId);
			if (region != null)
			{
				regionName = ContractReportSupport.safeText(region.getName());
				if (countryId <= 0)
				{
					countryId = region.getC_Country_ID();
				}
			}
		}
		parts.country = resolveCountryName(ctx, countryId);
		parts.province = ContractReportSupport.firstNonEmpty(
				regionName, pa.get_ValueAsString(I_ZZPersonAddress.COLUMNNAME_ZZProvince));
		return parts;
	}

	private static AddressParts extractLocationParts(Properties ctx, int locationId, String trxName)
	{
		AddressParts parts = new AddressParts();
		if (locationId <= 0)
		{
			return parts;
		}
		MLocation loc = MLocation.getCopy(ctx, locationId, trxName);
		if (loc == null)
		{
			return parts;
		}
		String cityName = ContractReportSupport.safeText(loc.getCity());
		int fallbackRegionId = 0;
		int fallbackCountryId = 0;
		String matchedLegacyCityText = "";
		if (Util.isEmpty(cityName) && loc.getC_City_ID() > 0)
		{
			MCity city = new MCity(ctx, loc.getC_City_ID(), trxName);
			cityName = ContractReportSupport.safeText(city.getName());
			fallbackRegionId = city.getC_Region_ID();
			fallbackCountryId = city.getC_Country_ID();
		}
		if (Util.isEmpty(cityName))
		{
			for (String candidate : new String[] { loc.getAddress2(), loc.getAddress3() })
			{
				MCity matchedCity = findCityByName(ctx, candidate, loc.getPostal(), trxName);
				if (matchedCity != null)
				{
					cityName = ContractReportSupport.safeText(matchedCity.getName());
					matchedLegacyCityText = ContractReportSupport.safeText(candidate).trim();
					fallbackRegionId = matchedCity.getC_Region_ID();
					fallbackCountryId = matchedCity.getC_Country_ID();
					break;
				}
			}
		}
		final String skipCityToken = matchedLegacyCityText;
		parts.streetLines = Stream.of(loc.getAddress1(), loc.getAddress2(), loc.getAddress3(), loc.getAddress4())
				.filter(s -> !Util.isEmpty(s))
				.map(String::trim)
				.filter(s -> Util.isEmpty(skipCityToken) || !s.equalsIgnoreCase(skipCityToken))
				.collect(Collectors.joining(", "));
		parts.town = cityName;
		parts.postalCode = ContractReportSupport.safeText(loc.getPostal());
		String province = ContractReportSupport.safeText(loc.getRegionName(true));
		if (Util.isEmpty(province) && fallbackRegionId > 0)
		{
			MRegion region = MRegion.get(ctx, fallbackRegionId);
			if (region != null)
			{
				province = ContractReportSupport.safeText(region.getName());
				if (fallbackCountryId <= 0)
				{
					fallbackCountryId = region.getC_Country_ID();
				}
			}
		}
		parts.province = province;
		parts.country = resolveCountryName(ctx, loc.getC_Country_ID() > 0 ? loc.getC_Country_ID() : fallbackCountryId);
		return parts;
	}

	private static String resolveCountryName(Properties ctx, int countryId)
	{
		if (countryId <= 0)
		{
			return "";
		}
		MCountry country = MCountry.get(ctx, countryId);
		return country != null ? ContractReportSupport.safeText(country.getName()) : "";
	}

	private static MCity findCityByName(Properties ctx, String name, String postal, String trxName)
	{
		String trimmed = ContractReportSupport.safeText(name).trim();
		if (Util.isEmpty(trimmed))
		{
			return null;
		}
		String cleanPostal = ContractReportSupport.safeText(postal).trim();
		return new Query(
				ctx, I_C_City.Table_Name,
				I_C_City.COLUMNNAME_AD_Client_ID + " IN (0, ?) AND UPPER(TRIM(" + I_C_City.COLUMNNAME_Name + ")) = UPPER(?)",
				trxName)
				.setParameters(Env.getAD_Client_ID(ctx), trimmed)
				.setOnlyActiveRecords(true)
				.setOrderBy("CASE WHEN TRIM(COALESCE(" + I_C_City.COLUMNNAME_Postal + ",'')) = "
						+ DB.TO_STRING(cleanPostal) + " THEN 0 ELSE 1 END, "
						+ I_C_City.COLUMNNAME_C_City_ID)
				.first();
	}

	private static String resolveOfoCode(Properties ctx, int ofoTreeId, int ofoOccupationId, String trxName)
	{
		if (ofoTreeId > 0)
		{
			X_ZZLkpOfoOccupationTree tree = new X_ZZLkpOfoOccupationTree(ctx, ofoTreeId, trxName);
			if (tree.get_ID() > 0)
			{
				return ContractReportSupport.firstNonEmpty(tree.getValue(), tree.getName());
			}
		}
		if (ofoOccupationId > 0)
		{
			X_ZZLkpOfoOccupation occ = new X_ZZLkpOfoOccupation(ctx, ofoOccupationId, trxName);
			if (occ.get_ID() > 0)
			{
				return ContractReportSupport.firstNonEmpty(occ.getValue(), occ.getName());
			}
		}
		return "";
	}

	private static void populateEquityCheckboxes(String rawValue, String displayValue, Map<String, Object> data)
	{
		String combined = (rawValue + " " + displayValue).toLowerCase(Locale.ENGLISH);
		data.put("EquityAfrican", combined.contains("afr") ? "X" : "");
		data.put("EquityColoured", combined.contains("col") ? "X" : "");
		data.put("EquityIndian", combined.contains("ind") ? "X" : "");
		data.put("EquityWhite", combined.contains("wh") ? "X" : "");
		data.put("EquityUnknown", combined.contains("unk") ? "X" : "");
		data.put("EquityOther", combined.contains("oth") ? "X" : "");
	}

	private static String isSouthAfrican(String statusName)
	{
		if (Util.isEmpty(statusName))
		{
			return "";
		}
		String trimmed = statusName.trim();
		return "South African".equalsIgnoreCase(trimmed) || "South Africa".equalsIgnoreCase(trimmed)
				? "Yes"
				: "No";
	}

	private static PhonePair resolvePhones(String phone1, String phone2)
	{
		String p1 = ContractReportSupport.safeText(phone1);
		String p2 = ContractReportSupport.safeText(phone2);
		PhonePair pair = new PhonePair();

		if (!Util.isEmpty(p1) && !Util.isEmpty(p2))
		{
			if (isMobile(p1) && !isMobile(p2))
			{
				pair.mobile = p1;
				pair.landline = p2;
			}
			else if (!isMobile(p1) && isMobile(p2))
			{
				pair.landline = p1;
				pair.mobile = p2;
			}
			else
			{
				pair.mobile = p1;
				pair.landline = p2;
			}
		}
		else if (!Util.isEmpty(p1))
		{
			if (isMobile(p1))
			{
				pair.mobile = p1;
			}
			else
			{
				pair.landline = p1;
			}
		}
		else if (!Util.isEmpty(p2))
		{
			if (isMobile(p2))
			{
				pair.mobile = p2;
			}
			else
			{
				pair.landline = p2;
			}
		}
		return pair;
	}

	private static boolean isMobile(String phone)
	{
		if (Util.isEmpty(phone))
		{
			return false;
		}
		String digits = phone.replaceAll("[^0-9]", "");
		if (digits.startsWith("27"))
		{
			digits = "0" + digits.substring(2);
		}
		return digits.startsWith("06") || digits.startsWith("07") || digits.startsWith("08");
	}

	private static String formatContactDisplayName(MUser contact)
	{
		if (contact == null)
		{
			return "";
		}
		String joined = joinSpace(
				getOptionalString(contact, I_AD_User.COLUMNNAME_ZZFirstName),
				getOptionalString(contact, I_AD_User.COLUMNNAME_ZZSurname));
		return ContractReportSupport.firstNonEmpty(joined, contact.getName());
	}

	private static SignatureNames extractSignatureNames(MUser contact)
	{
		SignatureNames names = new SignatureNames();
		if (contact == null)
		{
			return names;
		}
		String first = getOptionalString(contact, I_AD_User.COLUMNNAME_ZZFirstName);
		String surname = getOptionalString(contact, I_AD_User.COLUMNNAME_ZZSurname);
		if (!Util.isEmpty(first) || !Util.isEmpty(surname))
		{
			names.fullNames = first;
			names.surname = surname;
			return names;
		}
		String fullName = ContractReportSupport.safeText(contact.getName());
		int lastSpace = fullName.lastIndexOf(' ');
		if (lastSpace > 0)
		{
			names.fullNames = fullName.substring(0, lastSpace).trim();
			names.surname = fullName.substring(lastSpace + 1).trim();
		}
		else
		{
			names.fullNames = fullName;
		}
		return names;
	}

	private static String recordName(PO po)
	{
		return po != null && po.get_ID() > 0 ? getOptionalString(po, X_ZZ_Nationality.COLUMNNAME_Name) : "";
	}

	private static String displayRefList(Properties ctx, PO record, String columnName)
	{
		if (record == null || record.get_ColumnIndex(columnName) < 0)
		{
			return "";
		}
		String raw = ContractReportSupport.safeText(record.get_ValueAsString(columnName));
		if (Util.isEmpty(raw))
		{
			return "";
		}
		MColumn col = MTable.get(ctx, record.get_TableName()).getColumn(columnName);
		if (col != null && DisplayType.isList(col.getAD_Reference_ID()) && col.getAD_Reference_Value_ID() > 0)
		{
			String listName = MRefList.getListName(ctx, col.getAD_Reference_Value_ID(), raw);
			return ContractReportSupport.firstNonEmpty(listName, raw);
		}
		return raw;
	}

	private static String formatDate(Timestamp ts)
	{
		if (ts == null)
		{
			return "";
		}
		return ts.toLocalDateTime().toLocalDate().format(DISPLAY_DATE_FORMAT);
	}

	private static String getOptionalString(PO po, String columnName)
	{
		if (po == null || columnName == null || po.get_ColumnIndex(columnName) < 0)
		{
			return "";
		}
		return ContractReportSupport.safeText(po.get_ValueAsString(columnName));
	}

	private static int getOptionalInt(PO po, String columnName)
	{
		if (po == null || columnName == null || po.get_ColumnIndex(columnName) < 0)
		{
			return 0;
		}
		return po.get_ValueAsInt(columnName);
	}

	private static String joinSpace(String... values)
	{
		return Stream.of(values)
				.filter(s -> !Util.isEmpty(s))
				.map(String::trim)
				.collect(Collectors.joining(" "));
	}

	private static final class ViewRow
	{
		int learnerId;
		int programMasterDataId;
		int agentId;
		int sdpId;
		int setaMasterId;
		String programCode = "";
		String programTitle = "";
		Timestamp commencementDate;
		Timestamp completionDate;
		int learnerSkillsProgrammeId;
		int learnerQctoSkillsProgrammeId;
		String idNo = "";
		String firstName = "";
		String surname = "";
	}

	private static final class SkillsProgrammeSelection
	{
		int skillsProgrammeId;
		int qctoSkillsProgrammeId;
	}

	private static final class AddressParts
	{
		String streetLines = "";
		String town = "";
		String postalCode = "";
		String province = "";
		String country = "";
	}

	private static final class PhonePair
	{
		String landline = "";
		String mobile = "";
	}

	private static final class SignatureNames
	{
		String surname = "";
		String fullNames = "";
	}
}
