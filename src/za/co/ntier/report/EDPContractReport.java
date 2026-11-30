package za.co.ntier.report;

import java.util.LinkedHashMap;
import java.util.Map;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperReport;
import za.co.ntier.api.model.X_ZZLearnerDGProgramme;

/**
 * Executive Development Programme (EDP) Contract report generator.
 */
public final class EDPContractReport
{
	private static final String REPORT_PATH = "/za/co/ntier/report/jrxmls/EDPContract.jrxml";
	private static final String FOOTER_IMAGE_PATH = "/za/co/ntier/report/jrxmls/MQA-Footer.png";
	private static JasperReport cachedReport;

	private EDPContractReport()
	{
	}

	/**
	 * Compile or retrieve the cached JasperReport instance.
	 */
	public static synchronized JasperReport getReport() throws JRException
	{
		if (cachedReport == null)
		{
			cachedReport = ContractReportSupport.compileReport(EDPContractReport.class, REPORT_PATH, "EDP Contract report");
		}
		return cachedReport;
	}

	/**
	 * Render the EDP Contract to PDF bytes from a map of data values.
	 */
	public static byte[] render(Map<String, Object> data) throws JRException
	{
		Map<String, Object> reportData = new LinkedHashMap<>();
		if (data != null)
		{
			reportData.putAll(data);
		}
		if (!reportData.containsKey("FooterImage"))
		{
			reportData.put("FooterImage", EDPContractReport.class.getResource(FOOTER_IMAGE_PATH));
		}
		return ContractReportSupport.renderPdf(EDPContractReport.class, getReport(), reportData);
	}

	/**
	 * Build report data from an EDP learner registration record.
	 */
	public static Map<String, Object> buildData(X_ZZLearnerDGProgramme registration, String trxName)
	{
		return ContractReportSupport.buildLearnerEmployerData(registration, trxName);
	}

	/**
	 * Helper to format default file name for the generated contract PDF.
	 */
	public static String getContractFileName(Map<String, Object> data)
	{
		return ContractReportSupport.getContractFileName("EDP_Contract", data);
	}
}
