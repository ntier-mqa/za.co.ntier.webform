package za.co.ntier.webform.sdr.component.bean.cell;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import org.compiere.util.KeyNamePair;

import za.co.ntier.webform.form.MasterUtil;
import za.co.ntier.webform.sdr.component.bean.CellModel;
import za.co.ntier.webform.sdr.component.bean.RowModel;
import za.co.ntier.webform.sdr.component.bean.TableModel;
import za.co.ntier.webform.sdr.component.bean.column.ListColumnModel;

/**
 * Municipality dropdown of an address block (MQA-438). Lists the metropolitan and local
 * municipalities of the province selected in the same row ({@link ProvinceCellModel}); the list
 * is refilled whenever the province changes, whether the user picks it or it is filled in from
 * the area, a saved record or the "Use Physical Address" copy.
 * <p>
 * The value is ZZ_Municipalities_ID. Put the column after the province column, so a saved
 * record loads its province first.
 */
public class MunicipalityCellModel extends ListCellModel<KeyNamePair> {

	public static final String COLUMNNAME_ZZ_Municipalities_ID = "ZZ_Municipalities_ID";

	public MunicipalityCellModel(TableModel tableModel, RowModel rowModel, ListColumnModel<KeyNamePair> colModel) {
		super(tableModel, rowModel, colModel);
	}

	/** Municipalities of the province currently selected in this row. */
	@Override
	public List<KeyNamePair> getDataProvider() {
		return MasterUtil.getMunicipalities(getRegionId());
	}

	private int getRegionId() {
		if (getRowModel() == null)
			return 0;
		ProvinceCellModel provinceCellModel = getCellModelByType(ProvinceCellModel.class);
		if (provinceCellModel == null)
			return 0;
		Object regionId = provinceCellModel.getValue();
		return regionId instanceof Number ? ((Number) regionId).intValue() : 0;
	}

	/**
	 * Refill the list for the row's current province. The selected municipality stays when it
	 * belongs to that province, otherwise the selection is cleared.
	 */
	public void refreshForProvince() {
		Object selectedId = getSelectedID();
		List<KeyNamePair> municipalities = getDataProvider();
		setDataProvider(municipalities);

		boolean keep = selectedId != null
				&& municipalities.stream().anyMatch(m -> Objects.equals(m.getKey(), selectedId));
		setValue(keep ? selectedId : null);
	}

	private Function<KeyNamePair, Object> defaultValueConvert = municipality -> {
		return municipality.getKey();
	};

	@Override
	public Function<KeyNamePair, Object> getValueConvert() {
		if (getColModel().getSelectedItemValueConvert() == null) {
			return defaultValueConvert;
		} else {
			return getColModel().getSelectedItemValueConvert();
		}
	}

	@Override
	public String getDisplayText(KeyNamePair item) {
		return item.getName();
	}

	public static ListColumnModel<KeyNamePair> getMunicipalityColumnModel(String title, String daoPropertyName) {
		if (title == null)
			title = "Municipality";
		if (daoPropertyName == null)
			daoPropertyName = COLUMNNAME_ZZ_Municipalities_ID;
		@SuppressWarnings("unchecked")
		ListColumnModel<KeyNamePair> listColumnModel = ListCellModel.getListColumnModel(
				ListColumnModel.class,
				MunicipalityCellModel.class,
				title, daoPropertyName,
				null, null, null,
				CellModel.LIST_CELL)
		.setzClass(KeyNamePair.class);
		listColumnModel.setUseForID(true);
		return listColumnModel;
	}
}
