package za.co.ntier.report;

import java.util.LinkedHashMap;
import java.util.Map;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperReport;
import za.co.ntier.api.model.X_ZZLearnerDGProgramme;

/**
 * Training for Workplace Coaches Contract report generator.
 */
public final class TrainingForWorkplaceCoachesContractReport
{
	private static final String REPORT_PATH = "/za/co/ntier/report/jrxmls/TrainingForWorkplaceCoachesContract.jrxml";
	private static final String FOOTER_IMAGE_PATH = "/za/co/ntier/report/jrxmls/MQA-Footer.png";
	private static JasperReport cachedReport;

	private TrainingForWorkplaceCoachesContractReport()
	{
	}

	/**
	 * Compile or retrieve the cached JasperReport instance.
	 */
	public static synchronized JasperReport getReport() throws JRException
	{
		if (cachedReport == null)
		{
			cachedReport = ContractReportSupport.compileReport(
					TrainingForWorkplaceCoachesContractReport.class,
					REPORT_PATH,
					"Training for Workplace Coaches Contract report");
		}
		return cachedReport;
	}

	/**
	 * Render the Training for Workplace Coaches Contract to PDF bytes from a map of data values.
	 */
	public static byte[] render(Map<String, Object> data) throws JRException
	{
		Map<String, Object> reportData = new LinkedHashMap<>();
		if (data != null)
		{
			reportData.putAll(data);
		}
		applyCoachAliases(reportData);
		if (!reportData.containsKey("FooterImage"))
		{
			reportData.put("FooterImage", TrainingForWorkplaceCoachesContractReport.class.getResource(FOOTER_IMAGE_PATH));
		}
		return ContractReportSupport.renderPdf(TrainingForWorkplaceCoachesContractReport.class, getReport(), reportData);
	}

	/**
	 * Build report data from a learner registration record.
	 */
	public static Map<String, Object> buildData(X_ZZLearnerDGProgramme registration, String trxName)
	{
		Map<String, Object> data = ContractReportSupport.buildLearnerEmployerData(registration, trxName);
		applyCoachAliases(data);
		return data;
	}

	/**
	 * Helper to format default file name for the generated contract PDF.
	 */
	public static String getContractFileName(Map<String, Object> data)
	{
		return ContractReportSupport.getContractFileName("Training_For_Workplace_Coaches_Contract", data);
	}

	private static void applyCoachAliases(Map<String, Object> data)
	{
		putIfBlank(data, "CoachName",
				ContractReportSupport.firstNonEmpty(
						ContractReportSupport.safeText(data.get("EmployeeName")),
						ContractReportSupport.safeText(data.get("LearnerName"))));
		putIfBlank(data, "CoachAttention", ContractReportSupport.safeText(data.get("LearnerAttention")));
		putIfBlank(data, "CoachPhysicalAddress", ContractReportSupport.safeText(data.get("LearnerPhysicalAddress")));
		putIfBlank(data, "CoachEmail", ContractReportSupport.safeText(data.get("LearnerEmail")));
	}

	private static void putIfBlank(Map<String, Object> data, String key, String fallback)
	{
		if (ContractReportSupport.safeText(data.get(key)).isEmpty() && !fallback.isEmpty())
		{
			data.put(key, fallback);
		}
	}
}
