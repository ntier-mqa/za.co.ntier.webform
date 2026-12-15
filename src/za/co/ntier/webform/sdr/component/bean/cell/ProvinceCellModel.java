package za.co.ntier.webform.sdr.component.bean.cell;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.compiere.model.MCity;
import org.compiere.model.MRegion;
import org.zkoss.bind.BindUtils;
import org.zkoss.zk.ui.event.Event;

import za.co.ntier.webform.form.MasterUtil;
import za.co.ntier.webform.sdr.component.bean.CellModel;
import za.co.ntier.webform.sdr.component.bean.RowModel;
import za.co.ntier.webform.sdr.component.bean.TableModel;
import za.co.ntier.webform.sdr.component.bean.column.ListColumnModel;

public class ProvinceCellModel extends ListCellModel<MRegion>{

	public ProvinceCellModel(TableModel tableModel, RowModel rowModel, ListColumnModel<MRegion> colModel){
		super(tableModel, rowModel, colModel);
	}

	@Override
	public void cmdSelectedHandle(Event selectedEvent) {
		MRegion selectedProvince = getSelectedObj(selectedEvent);
		refreshMunicipalities();
		if (getTableModel() != null && getRowModel() != null) {
			if (selectedProvince == null) {
				return;
				// do nothing
			}

			AreaCellModel areaCellModel = getCellModelByType(AreaCellModel.class);
			if (areaCellModel != null) {
				List<MCity> areaFilters = new ArrayList<>();

				MasterUtil.getCities().stream().filter(city -> city.getC_Region_ID() == selectedProvince.getC_Region_ID())
				.limit(MasterUtil.limitItem).forEach(city -> {
					areaFilters.add(city);
				});
				areaCellModel.setDataProvider(areaFilters);
			}

			PostalCellModel postalCellModel = getCellModelByType(PostalCellModel.class);
			if (postalCellModel != null && areaCellModel != null) {
				if (areaCellModel.isSelected()) {
					postalCellModel.setValue(areaCellModel.getSelectedItem().getPostal());
				}else {
					postalCellModel.setValue(null);
				}

				BindUtils.postNotifyChange(postalCellModel, "value");
			}

		}
	}

	/**
	 * Province set from code (area picked, saved record loaded, address copied): refill the
	 * municipality list of the row as well.
	 */
	@Override
	public void setValue(Object value) {
		super.setValue(value);
		refreshMunicipalities();
	}

	/** Refill the row's municipality dropdown, if it has one, for the selected province. */
	private void refreshMunicipalities() {
		if (getRowModel() == null)
			return;
		MunicipalityCellModel municipalityCellModel = getCellModelByType(MunicipalityCellModel.class);
		if (municipalityCellModel != null)
			municipalityCellModel.refreshForProvince();
	}

	@Override
	public List<MRegion> getDataProvider() {
		return MasterUtil.getRegions();// search on all cities, not only in data provider
	}
	
	private Function<MRegion, Object> defaultValueConvert = province -> {
		return province.getC_Region_ID();
	};
	
	@Override
	public Function<MRegion, Object> getValueConvert() {
		if (getColModel().getSelectedItemValueConvert() == null) {
			return defaultValueConvert;
		}else {
			return getColModel().getSelectedItemValueConvert();
		}
	}

	@Override
	public String getDisplayText(MRegion item) {
		return item.getName();
	}

	public static ListColumnModel<MRegion> getProvinceColumnModel(String title, String daoPropertyName) {
		if (title == null)
			title = "Province";
		@SuppressWarnings("unchecked")
		ListColumnModel<MRegion> listColumnModel = ListCellModel.getListColumnModel(
				ListColumnModel.class, 
				ProvinceCellModel.class, 
				title, daoPropertyName, 
				MasterUtil.getRegions(), null, null, 
				CellModel.LIST_CELL)
		.setzClass(MRegion.class);
		listColumnModel.setUseForID(true);
		return listColumnModel;
	}

}
