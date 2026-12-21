package com.sanad.view;

import com.sanad.controller.ProgramController;
import com.sanad.model.beneficiary.Program;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.kordamp.ikonli.feather.Feather;

import java.math.BigDecimal;
import java.util.List;

/**
 * VIEW: programs screen (full CRUD) showing each program's impact.
 */
public class ProgramView extends CrudView<Program> {

    private final ProgramController controller = new ProgramController();
    private final TextField nameF = new TextField();
    private final ComboBox<String> needBox = ViewUtil.picker(ViewUtil::pretty);

    public ProgramView() {
        super("Programs", "Program");
        needBox.setPromptText("Pick a need");

        table.getColumns().addAll(ViewUtil.<Program>idCol(), ViewUtil.<Program>col("Name", "name"),
                ViewUtil.<Program>col("Need", "need", ViewUtil::pretty),
                ViewUtil.<Program>numberCol("Beneficiaries reached", "reached", "%d"),
                ViewUtil.<Program>col("Items distributed", "itemsDistributed", q -> ViewUtil.plain((BigDecimal) q)),
                ViewUtil.<Program>numberCol("Average first score", "firstScore", "%.2f"),
                ViewUtil.<Program>numberCol("Average latest score", "latestScore", "%.2f"));

        build(ViewUtil.field("Name", nameF), ViewUtil.field("Need", needBox));
        if (!controller.canEdit()) readOnly();
        action("Impact report", Feather.FILE_TEXT, this::showReport, "Impact report generated");
    }

    @Override
    protected List<Program> load() {
        needBox.getItems().setAll(controller.getNeedTypes());
        return controller.getAll();
    }

    @Override
    protected void fill(Program p) {
        nameF.setText(p.getName());
        needBox.setValue(p.getNeed());
    }

    @Override
    protected void clearForm() {
        nameF.clear();
        needBox.setValue(null);
    }

    @Override
    protected void add() {
        controller.add(nameF.getText(), needBox.getValue());
    }

    @Override
    protected void update(Program p) {
        controller.update(p.getId(), nameF.getText(), needBox.getValue());
    }

    @Override
    protected void delete(Program p) {
        controller.delete(p.getId());
    }

    @Override
    protected String describe(Program p) {
        return "program " + p.getName() + " and its assessments";
    }

    private void showReport(Program p) {
        DocumentDialog.show(getScene().getWindow(), controller.impactReport(p.getId()));
    }
}
