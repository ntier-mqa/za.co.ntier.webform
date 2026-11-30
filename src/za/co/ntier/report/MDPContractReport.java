package za.co.ntier.report;

import java.util.Map;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperReport;
import za.co.ntier.api.model.X_ZZLearnerDGProgramme;

/**
 * Management Development Programme (MDP) Contract report generator.
 */
public final class MDPContractReport
{
	private static final String REPORT_PATH = "/za/co/ntier/report/jrxmls/MDPContract.jrxml";
	private static JasperReport cachedReport;

	private MDPContractReport()
	{
	}

	/**
	 * Compile or retrieve the cached JasperReport instance.
	 */
	public static synchronized JasperReport getReport() throws JRException
	{
		if (cachedReport == null)
		{
			cachedReport = ContractReportSupport.compileReport(MDPContractReport.class, REPORT_PATH, "MDP Contract report");
		}
		return cachedReport;
	}

	/**
	 * Render the MDP Contract to PDF bytes from a map of data values.
	 */
	public static byte[] render(Map<String, Object> data) throws JRException
	{
		return ContractReportSupport.renderPdf(MDPContractReport.class, getReport(), data);
	}

	/**
	 * Build report data from an MDP learner registration record.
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
		return ContractReportSupport.getContractFileName("MDP_Contract", data);
	}
}
