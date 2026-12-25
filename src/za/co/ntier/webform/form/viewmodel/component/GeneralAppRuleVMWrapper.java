package za.co.ntier.webform.form.viewmodel.component;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.regex.Pattern;

import org.apache.commons.lang3.RegExUtils;
import org.apache.commons.lang3.StringUtils;
import org.compiere.model.Query;
import org.compiere.util.Env;
import org.zkoss.bind.annotation.Init;

import za.co.ntier.api.model.I_ZZ_Program_Gen_Rules;
import za.co.ntier.api.model.X_ZZ_Program_Gen_Rules;

@Init(superclass = true)
public class GeneralAppRuleVMWrapper extends ComponentVMWrapper<Object>{

	private List<Entry<String, List<String>>> generalAppRules;

	/**
	 * @return the generalAppRules
	 */
	public List<Entry<String, List<String>>> getGeneralAppRules() {
		return generalAppRules;
	}

	/** Rules text authored as HTML in the Program definition window (rendered as-is, no auto numbering) */
	private String rulesHtml;

	/**
	 * @return true when the rules text contains HTML markup and must be rendered as-is
	 */
	public boolean isHtmlRules() {
		return rulesHtml != null;
	}

	/**
	 * @return the rules HTML, or null when the legacy plain-text rules are used
	 */
	public String getRulesHtml() {
		return rulesHtml;
	}

	/** Detects HTML markup: an opening/closing tag, or a comment */
	public static final Pattern regHtmlTag = Pattern.compile("<\\s*/?\\s*[a-zA-Z][a-zA-Z0-9]*(\\s[^>]*)?/?\\s*>|<!--");

	public static final Pattern regIndex = Pattern.compile("^[\\d\\s\\.]+");
	public static final Pattern regSubIndex = Pattern.compile("^[•\\s\\.]+");
	public static final Pattern regSplit = Pattern.compile(System.lineSeparator());
	
	@Override
	public void afterInit() {
		super.afterInit();
		
		X_ZZ_Program_Gen_Rules programGenRule = new Query(Env.getCtx(),
			  	I_ZZ_Program_Gen_Rules.Table_Name, 
			  	String.format("%s = ?",
			  			I_ZZ_Program_Gen_Rules.COLUMNNAME_ZZ_Program_Master_Data_ID), null)
			  			.setParameters(getMenuContextInfo().getProgramMasterData().getZZ_Program_Master_Data_ID()).
			  			setClient_ID()
			  			.setOrderBy(I_ZZ_Program_Gen_Rules.COLUMNNAME_Line + ", " + I_ZZ_Program_Gen_Rules.COLUMNNAME_ZZ_Program_Gen_Rules_ID)
			  			.first();
	 
	
		if (programGenRule != null) {
			String despcription = programGenRule.getName();
			
			if (StringUtils.isNotBlank(despcription) && regHtmlTag.matcher(despcription).find()) {
				// MQA-477: HTML rules are shown exactly as authored; numbering is up to the user
				rulesHtml = despcription;
			} else if (StringUtils.isNotBlank(despcription)) {
				// Legacy plain-text rules: parse lines into an auto-numbered list
				despcription = RegExUtils.removeFirst(despcription, regIndex);
				
				List<String> generalAppRules = List.of(regSplit.split(despcription));
				List<Entry<String, List<String>>> removeIndexAppRules = new ArrayList<>();
					
				List<String> sub = null;
				for (String appRule :  generalAppRules) {
					if(appRule.startsWith("• ") && sub != null) {
						appRule = RegExUtils.removeFirst(appRule, regSubIndex);
						sub.add(appRule);
					}else {
						sub = new ArrayList<>();
						appRule = RegExUtils.removeFirst(appRule, regIndex);
						removeIndexAppRules.add(new AbstractMap.SimpleEntry<>(appRule, sub));
					}
				}
				setGeneralAppRules(removeIndexAppRules);
			}
		}
		
	}
	/**
	 * @param generalAppRules the generalAppRules to set
	 */
	public void setGeneralAppRules(List<Entry<String, List<String>>> generalAppRules) {
		this.generalAppRules = generalAppRules;
	}
}
