package za.co.ntier.webform.sdr.component.bean;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiConsumer;

import org.adempiere.webui.exception.ApplicationException;
import org.adempiere.webui.panel.RegistrationWindow;
import org.apache.commons.lang3.StringUtils;
import org.compiere.model.MColumn;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.util.CLogger;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.jfree.util.Log;
import org.zkoss.bind.BindUtils;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.InputEvent;

import za.co.ntier.webform.form.MasterUtil;

/**
 * Represents a cell in a table, it hold data and related info
 * the cell manage single value like label, text,... can use this one
 * @author darren
 *
 */
public class CellModel implements IValueChange , IInputState{
	
	protected static final CLogger log = CLogger.getCLogger(CellModel.class);
	private String iconSclass;
	
	private TableModel tableModel;
	private RowModel rowModel;
	private ColumnModel colModel;
	
	private Object value;
	
	private final PropertyChangeSupport valuePropertyChangeSupport = new PropertyChangeSupport(this);
	
	public void addPropertyChangeListener(PropertyChangeListener pcl) {
        valuePropertyChangeSupport.addPropertyChangeListener(pcl);
    }

    public void removePropertyChangeListener(PropertyChangeListener pcl) {
        valuePropertyChangeSupport.removePropertyChangeListener(pcl);
    }
    
    protected String getTableName() {
    	String tableName = getColModel().getTableName();
		if (tableName == null)
			tableName = getTableModel().getTableName();
		
		return tableName;
	}
	/**
	 * 
	 * when a field not pass validate by org.zkoss.bind.Validator value isn't save 
	 */
	protected Object dirtyValue;
	public Object getDirtyValue() {
		return dirtyValue;
	}
	
	public static class InputCheckResult {
		StringBuilder logs = new StringBuilder(); 
		
		public InputCheckResult appendLog(String log) {
			logs.append(log);
			return this;
		}
		
		public String getLog() {
			return logs.toString();
		}
		
		public Boolean getNotChange() {
			return notChange;
		}
		public InputCheckResult setNotChange(Boolean isNotChange) {
			this.notChange = isNotChange;
			return this;
		}
		public Boolean getEmpty() {
			return empty;
		}
		public InputCheckResult setEmpty(Boolean empty) {
			this.empty = empty;
			return this;
		}
		public Boolean getFillMandatory() {
			return fillMandatory;
		}
		
		
		public InputCheckResult setFillMandatory(Boolean fillMandatory) {
			this.fillMandatory = fillMandatory;
			return this;
		}
		public Boolean getHasMandatory() {
			return hasMandatory;
		}
		public InputCheckResult setHasMandatory(Boolean hasMandatory) {
			this.hasMandatory = hasMandatory;
			return this;
		}
		
		public boolean haveMandatoryAndFullFill() {
			return getHasMandatory() && getFillMandatory();
		}
		
		public boolean haveMandatoryAndNotFullFill() {
			return getHasMandatory() && !getFillMandatory();
		}
		
		public boolean nonMandatoryOrNotFullFill() {
			return !getHasMandatory() || !getFillMandatory();
		}

		public Boolean getIgnore() {
			return ignore;
		}
		public InputCheckResult setIgnore(Boolean ignore) {
			this.ignore = ignore;
			return this;
		}

		/**
		 * empty or not change default value
		 */
	    private Boolean notChange = null;
	    /**
	     * empty or has value (ever same as default)
	     */
	    private Boolean empty = null;
	    /**
	     * is mandatory field and already enter value
	     * in case isn't mandatory field always true
	     */
	    private Boolean fillMandatory = false;
	    
	    private Boolean hasMandatory = false;
	    
	    private Boolean ignore = true;
	}
	
	public Object getDefaultValue() {
		return getColModel().getDefaultValue();
	}
	
	public boolean isChangeValueFromDefault() {
		return !Objects.equals(dirtyValue, getDefaultValue());
	}
	
	public boolean isEmpty() {
		return Objects.isNull(dirtyValue);
	}
	
	public InputCheckResult parseInputState() {
		if (colModel.getBeforeParseInputState() != null)
			colModel.getBeforeParseInputState().accept(this);
		
		InputCheckResult inputCheckResult = new InputCheckResult();
		inputCheckResult.setEmpty(true).setFillMandatory(true).setNotChange(true);
		
		inputCheckResult.setEmpty(isEmpty());
		
		boolean isNotChange = !isChangeValueFromDefault();
		inputCheckResult.setNotChange(Boolean.valueOf(isNotChange));
		
		inputCheckResult.setHasMandatory(isMandatory());
		
		inputCheckResult.setFillMandatory((isMandatory() && !inputCheckResult.empty) || (!isMandatory()));
		
		if (!inputCheckResult.getFillMandatory()) {
			inputCheckResult.appendLog("\"").appendLog(this.colModel.getTitle()).appendLog("\" is mandatory but not input. ");
		}
		
		return inputCheckResult;
	}
	
	public ColumnModel getColModel() {
		return colModel;
	}

	private String validateMsgKey = UUID.randomUUID().toString();
	
	public String getValidateMsgKey() {
		return validateMsgKey;
	}
	
	public void setColModel(ColumnModel colModel) {
		this.colModel = colModel;
	}

	public CellModel(TableModel tableModel, RowModel rowModel, ColumnModel colModel){
		this.setTableModel(tableModel);
		this.setRowModel(rowModel);
		this.colModel = colModel;
	}

	/**
	 * consider this case
	 * cell-1 is depend on (calculate) cell-2
	 * in case we call this one after calculate, value of cell-1 is reseted
	 * so this method should call by bellow way
	 * example reset all value of row
	 * 1. call reset to null for all cells
	 * 2. call initDefaultValue for all cells
	 * 
	 * for only case reset one cell we call
	 * 1. reset to null for this cell
	 * 2. call initDefaultValue for this cell
	 * @param tableModel
	 * @param rowModel
	 */
	public void initDefaultValue () {
		if (value == null || getDefaultValue() != null)
			setValue(getDefaultValue());
	}
	
	private boolean formValidate = false;
	private List<String> validateMsgs = new ArrayList<>();
	
	/**
	 * call when save or move next tab for validate form
	 */
	public boolean validate() {
		setFormValidate(true);
		setValidateMsgs(doValidate(dirtyValue));
		return validateMsgs.size() == 0;
	}
	
	protected BiConsumer<CellModel, List<String>> getValidateHandle(){
		return colModel.getValidateHandle();
	}
	
	public void resetValidate() {
		dirtyValue = getValue();
		setFormValidate(false);
	}
	
	public boolean isMandatory () {
		return getColModel().isMandatory();
	}
	
	protected List<String> doValidate(Object inputValue) {
		List<String> validateMsgs = new ArrayList<>();
		if (isIgnore())
			return validateMsgs;
		
		if (isMandatory() && inputValue == null) {
			validateMsgs.add(Msg.getMsg(Env.getCtx(), "ZZValidateNotNull"));
		}else if (inputValue == null) {
			// no validate	
		}else {
			try {
				if (getCellType() == CellModel.PHONE_CELL) {
					RegistrationWindow.validateCellNo(null, inputValue.toString());
				}else if (getCellType() == CellModel.EMAIL_CELL) {
					RegistrationWindow.validateEmail(null, inputValue.toString());
				}
			}catch (WrongValueException e) {
				validateMsgs.add(e.getMessage());
				
			}
		}
		
		if (getValidateHandle() != null) {
			getValidateHandle().accept(this, validateMsgs);
		}
		return validateMsgs;
	}
	/**
	 * call from org.zkoss.bind.Validator for immediate validate a input
	 * If validation fails, ViewModel's (or middle object's) properties will be unchanged
	 * @param inputValue
	 * @return
	 */
	public List<String> validate(Object inputValue) {
		setFormValidate(false);
		dirtyValue = inputValue;
		return doValidate(inputValue);
	}
	
	/**
	 * child classes should override this method to handle value changes
	 * @param value The new value
	 */
	@Override
	public void cmdValueChange(String value) {

	}
	
	@Override
	public void cmdValueChange(InputEvent event) {
		this.cmdValueChange(event.getValue());
		callCollModelHandle(event);
	}
	 
	protected void callCollModelHandle(Event event) {
		getColModel().cellValueChange(event, this);
	}
	
	public void cmdCellAction(Event event) {
		callCollModelHandle(event);
		
	}
	
	
	/**
	 * @return the tableModel
	 */
	public TableModel getTableModel() {
		return tableModel;
	}
	/**
	 * @param tableModel the tableModel to set
	 */
	public void setTableModel(TableModel tableModel) {
		this.tableModel = tableModel;
	}
	/**
	 * @return the rowModel
	 */
	public RowModel getRowModel() {
		return rowModel;
	}
	/**
	 * @param rowModel the rowModel to set
	 */
	public void setRowModel(RowModel rowModel) {
		this.rowModel = rowModel;
	}

	public static int LABEL_CELL=1;
	public static int TEXT_CELL=2;
	public static int LIST_CELL=3;
	public static int CHECK_CELL=4;
	public static int RADIO_CELL=5;
	public static int BTUPLOAD_CELL=6;
	public static int DATE_CELL=7;
	public static int POSITIVE_NUM_CELL=8;
	public static int BUTTON_CELL=10;
	public static int PHONE_CELL=11;
	public static int EMAIL_CELL=12;
	public static int ID_PASSPORTNO_CELL=13;
	public static int PRESET_TITLE_CELL=14;
	public static int SEARCH_CELL=15;

	private int cellType;

	public int getCellType() {
		if (cellType == 0) {
			throw new IllegalStateException("Cell type not set for " + this.getClass().getName());
		}
		return cellType;
	}
	
	protected void setCellType(int cellType) {
		this.cellType = cellType;
	}
	
	public static record CellModelInfo<CO extends ColumnModel, CE extends CellModel>(Class<CO> colClass, Class<CE> cellClass, BiConsumer<CO, CE> cellModelDecorator) {
		public static <CO extends ColumnModel, CE extends CellModel> CellModelInfo<CO, CE>  of(Class<CO> colClass, Class<CE> cellClass, BiConsumer<CO, CE> cellModelDecorator) {
	        return new CellModelInfo<>(colClass, cellClass, cellModelDecorator);
	    }
	}
	
	public static record CellModelParams(String title, String daoPropertyName, Integer colType) {
		public static CellModelParams of(String title, String daoPropertyName, Integer colType) {
	        return new CellModelParams(title, daoPropertyName, colType);
	    }
	}
	
	/**
	 * 
	 * @param <CO>
	 * @param <CE>
	 * @param main triple of column model class, cell model class, cell decorator
	 * @param properties triple of title, dao property name, cell type
	 * @return
	 */
	public static <CO extends ColumnModel, CE extends CellModel> CO getColModelForCell(
			CellModelInfo<CO, CE> main, CellModelParams properties) {
		CO colModel;
		
		try {
			Constructor<CO> cons = main.colClass.getConstructor(String.class);
			colModel = cons.newInstance(properties.title);
			colModel.setDaoPropertyName(properties.daoPropertyName);
			if (properties.colType != null && properties.colType == CellModel.LABEL_CELL) {
				colModel.setReadonly(true);
				colModel.setMandatory(false);
			}
		} catch (NoSuchMethodException | InstantiationException | IllegalAccessException | IllegalArgumentException
				| InvocationTargetException e) {
			e.printStackTrace();
			throw new IllegalStateException("Error creating col model for " + main.colClass.getName());
		}

		colModel.setCellModelSupplier(models -> {
			try {
				Constructor<CE> cons = main.cellClass.getConstructor(models.getLeft().getClass(), models.getMiddle().getClass(), models.getRight().getClass());
				CE cellModel = cons.newInstance(models.getLeft(), models.getMiddle(), models.getRight());
				if (properties.colType != null)
					cellModel.setCellType(properties.colType.intValue());
				
				if (main.cellModelDecorator != null) {
					main.cellModelDecorator.accept(colModel, cellModel);
				}
				return cellModel;
			} catch (NoSuchMethodException | InstantiationException | IllegalAccessException | IllegalArgumentException
					| InvocationTargetException e) {
				e.printStackTrace();
				throw new IllegalStateException("Error creating cell model for " + main.cellClass.getName());
			}

		});

		return colModel;
	}

	public static  ColumnModel getColModelForLabel(String title) {
		return getColModelForCell(CellModelInfo.of(ColumnModel.class, CellModel.class, null), CellModelParams.of(title, null, LABEL_CELL));
	}
	
	public static  ColumnModel getColModelForLabel(String title, String daoPropertyName) {
		return getColModelForCell(CellModelInfo.of(ColumnModel.class, CellModel.class, null), CellModelParams.of(title, daoPropertyName, LABEL_CELL));
	}

	public static  ColumnModel getColModelForText(String title, String daoPropertyName) {
		return getColModelForCell(CellModelInfo.of(ColumnModel.class, CellModel.class, null), CellModelParams.of(title, daoPropertyName, TEXT_CELL));
	}
	
	public static  ColumnModel getColModelForPositiveNumber(String title, String daoPropertyName) {
		return getColModelForCell(CellModelInfo.of(ColumnModel.class, CellModel.class, null), CellModelParams.of(title, daoPropertyName, POSITIVE_NUM_CELL));
	}
	
	public static  ColumnModel getColModelForPhone(String title, String daoPropertyName) {
		return getColModelForCell(CellModelInfo.of(ColumnModel.class, CellModel.class, null), CellModelParams.of(title, daoPropertyName, PHONE_CELL));
	}
	
	public static  ColumnModel getColModelForEmail(String title, String daoPropertyName) {
		return getColModelForCell(CellModelInfo.of(ColumnModel.class, CellModel.class, null), CellModelParams.of(title, daoPropertyName, EMAIL_CELL));
	}
	
	public static  ColumnModel getColModelForRadio(String title, String daoPropertyName) {
		return getColModelForCell(CellModelInfo.of(ColumnModel.class, CellModel.class, null), CellModelParams.of(title, daoPropertyName, RADIO_CELL));
	}
	
	public static ColumnModel getColModelForGenericCell(
			String title, String daoPropertyName, int cellType) {
		return getColModelForCell(CellModelInfo.of(ColumnModel.class, CellModel.class, null)
				, CellModelParams.of(title, daoPropertyName, cellType));
	}

	public boolean isTextfield () {
		return getCellType() == TEXT_CELL || getCellType() == EMAIL_CELL || getCellType() == ID_PASSPORTNO_CELL || getCellType() == PHONE_CELL; 
	}
	/**
	 * @return the value
	 */
	public Object getValue() {
		return value;
	}

	/**
	 * @param value the value to set
	 */
	public void setValue(Object value) {
		Object oldValue = this.value;
		this.value = value;
		this.dirtyValue = value;
		valuePropertyChangeSupport.firePropertyChange("value", oldValue, value);
		BindUtils.postNotifyChange(this, "value");
	}

	/**
	 * Get a cell model in the row by its type
	 * it use for postal, area, province lookup together
	 * in case row has multiple columns use same cell model type, it's not guaranteed which one will be returned
	 * @param <T>
	 * @param clazz
	 * @return
	 */
	public <T> T getCellModelByType(Class<T> clazz) {
		for (CellModel cellMode : getRowModel().values()) {
			if (cellMode.getClass().equals(clazz)) {
				return clazz.cast(cellMode);
			}
		}

		return null;
	}

	private String btText;
	public String getBtText() {
		return btText;
	}
	public void setBtText(String btText) {
		this.btText = btText;
		BindUtils.postNotifyChange(this, "btText");
	}

	public String getIconSclass() {
		return iconSclass;
	}

	public void setIconSclass(String iconSclass) {
		this.iconSclass = iconSclass;
	}

	public void setValueFromDao(PO daoPerCol) {
		if (StringUtils.isNotBlank(getColModel().getDaoPropertyName())) {
			Object fieldValue = daoPerCol.get_Value(getColModel().getDaoPropertyName());
			setValue(fieldValue);
		}else {
			if(Log.isInfoEnabled()) {
				log.info("Column " + getColModel().getTitle() + " don't set matching to dao");
			}
			
		}
		
	}

	public boolean isFormValidate() {
		return formValidate;
	}

	public boolean isFieldValidate() {
		return !formValidate;
	}
	
	public void setFormValidate(boolean formValidate) {
		this.formValidate = formValidate;
		BindUtils.postNotifyChange(this, "formValidate");
		BindUtils.postNotifyChange(this, "fieldValidate");
		
	}

	public List<String> getValidateMsgs() {
		return validateMsgs;
	}

	public void setValidateMsgs(List<String> validateMsgs) {
		this.validateMsgs = validateMsgs;
		BindUtils.postNotifyChange(this, "validateMsgs");
	}

	public void copyTo(CellModel cellModel) {
		cellModel.setValue(getValue());
		
	}	
	
	public void reset(boolean perRow) {
		dirtyValue = null;//TODO: move to reset function of cell
		value = null;
		if (!perRow) {
			initDefaultValue();
		}
		
	}
	
	private boolean visible = true;
	
	/**
	 * don't validate, don't save to dao, clean current value to null (remove in case attachment button)
	 */
	@Override
	public boolean isIgnore(){
		return !isVisible() || colModel.isReadonly() || 
				(getCellType() != CellModel.BTUPLOAD_CELL && StringUtils.isBlank(colModel.getDaoPropertyName()));
	}

	public void saveUIToDao(PO daoPerCol) {
		if (daoPerCol == null) {
			return;
		}
		Object value = CellModel.convertDataType(daoPerCol, this);//TODO maybe don't need to covert
		if (value == null) {
			daoPerCol.set_ValueOfColumn(getColModel().getDaoPropertyName(), null);
		}else {
			MasterUtil.setObjectProperty(daoPerCol, getColModel().getDaoPropertyName(), value);
		}
		
	}
	
	public static Object convertDataType(PO daoPerCol, CellModel cellModel) {
		if (cellModel.getValue() == null)
			return null;

		int cellType = cellModel.getCellType();
		if (cellType != CellModel.PHONE_CELL && cellType != CellModel.POSITIVE_NUM_CELL) {
			return cellModel.getValue();
		}

		MTable table = MTable.get(Env.getCtx(), daoPerCol.get_TableName());
		MColumn column = table != null ? table.getColumn(cellModel.getColModel().getDaoPropertyName()) : null;
		if (column == null) {
			return cellModel.getValue();
		}

		int colDataType = column.getAD_Reference_ID();
		if (cellType == CellModel.PHONE_CELL) {
			if (cellModel.getValue() instanceof String && (colDataType == DisplayType.Amount
					|| colDataType == DisplayType.Number || colDataType == DisplayType.CostPrice
					|| colDataType == DisplayType.Quantity)) {
				String digits = ((String) cellModel.getValue()).replaceAll("[^0-9]", "");
				return digits.isBlank() ? null : new BigDecimal(digits);
			}
			return cellModel.getValue();
		}
		
		if (colDataType == DisplayType.Amount || colDataType == DisplayType.Number || colDataType == DisplayType.CostPrice
				|| colDataType == DisplayType.Quantity) {
			if (cellModel.getValue() instanceof Integer) {
				return BigDecimal.valueOf(((Integer)cellModel.getValue()).longValue());
			}else if (cellModel.getValue() instanceof BigDecimal) {
				return cellModel.getValue();
			}else {
				throw new ApplicationException(Msg.getMsg(Env.getCtx(), "ZZCellDataWrongDataType"));
			}
		}else if (cellModel.getValue() instanceof BigDecimal){
			// DisplayType.Integer
			// on tab org information, field "Number of Employees" is Positive Number. when load from I_ZZ_Application_Form.COLUMNNAME_NumberEmployees or input by user it's integer
			// but when sdl is change, value can be set from MBPartner_New.getZZ_Number_Of_Employees()
			// in this case value become BigDecimal
			return ((BigDecimal)cellModel.getValue()).intValueExact();
		}else if (cellModel.getValue() instanceof Integer){
			return cellModel.getValue();
		}else {
			throw new ApplicationException(Msg.getMsg(Env.getCtx(), "ZZCellDataWrongDataType"));
		}
		
		
	}

	public boolean isVisible() {
		return visible;
	}

	public void setVisible(boolean visible) {
		this.visible = visible;
		BindUtils.postNotifyChange(this, "visible");
	}
}
