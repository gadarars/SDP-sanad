package com.sanad.view;

import com.sanad.controller.AdminController;
import com.sanad.model.admin.OrganizationSettings;
import javafx.scene.control.TextField;

import java.util.List;

/**
 * VIEW: the organization's name, address and tax number (admins only). There is one row and it can only be updated.
 */
public class SettingsView extends CrudView<OrganizationSettings> {

    private final AdminController controller = new AdminController();
    private final TextField nameF = new TextField(), addressF = new TextField(), taxF = new TextField();

    public SettingsView() {
        super("Organization settings", "Settings");
        table.getColumns().addAll(ViewUtil.<OrganizationSettings>col("Name", "name"),
                ViewUtil.<OrganizationSettings>col("Address", "address"),
                ViewUtil.<OrganizationSettings>col("Tax registration number", "taxNumber"));
        build(ViewUtil.field("Name", nameF), ViewUtil.field("Address", addressF),
                ViewUtil.field("Tax registration number", taxF));
        updateOnly();
    }

    /**
     * Selects the only row, so the form is always filled in.
     */
    @Override
    void refresh() {
        super.refresh();
        table.getSelectionModel().selectFirst();
    }

    @Override
    protected List<OrganizationSettings> load() {
        return List.of(controller.getSettings());
    }

    @Override
    protected void fill(OrganizationSettings s) {
        nameF.setText(s.getName());
        addressF.setText(s.getAddress());
        taxF.setText(s.getTaxNumber());
    }

    @Override
    protected void clearForm() {
        nameF.clear();
        addressF.clear();
        taxF.clear();
    }

    @Override
    protected void add() {
    }

    @Override
    protected void update(OrganizationSettings s) {
        controller.updateSettings(nameF.getText(), addressF.getText(), taxF.getText());
    }

    @Override
    protected void delete(OrganizationSettings s) {
    }

    @Override
    protected String describe(OrganizationSettings s) {
        return "the settings";
    }
}
