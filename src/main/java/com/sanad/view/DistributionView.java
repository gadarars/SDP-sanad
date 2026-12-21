package com.sanad.view;

import com.sanad.controller.BeneficiaryController;
import com.sanad.model.beneficiary.Beneficiary;
import com.sanad.model.beneficiary.Distribution;
import com.sanad.model.beneficiary.Program;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.converter.LocalDateStringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * VIEW: one beneficiary's distribution history (full CRUD).
 */
public class DistributionView extends CrudView<Distribution> {

    private final BeneficiaryController controller = new BeneficiaryController();
    private final TextField itemF = new TextField(), quantityF = new TextField();
    private final DatePicker datePicker = new DatePicker();
    private final ComboBox<Program> programBox = ViewUtil.picker(Program::getName);
    private Beneficiary beneficiary;

    public DistributionView() {
        super("Distribution history", "Distribution");
        setPadding(Insets.EMPTY);
        datePicker.setConverter(new LocalDateStringConverter(DateTimeFormatter.ISO_LOCAL_DATE, DateTimeFormatter.ISO_LOCAL_DATE));
        itemF.setPromptText("e.g. Food basket");
        quantityF.setPromptText("1");
        programBox.setPromptText("None");

        table.getColumns().addAll(ViewUtil.<Distribution>idCol(), ViewUtil.<Distribution>col("Date", "givenOn"),
                ViewUtil.<Distribution>col("What", "item"),
                ViewUtil.<Distribution>col("How much", "quantity", q -> ViewUtil.plain((BigDecimal) q)),
                ViewUtil.<Distribution>col("Program", "programName"));

        build(ViewUtil.field("What", itemF), ViewUtil.field("How much", quantityF), ViewUtil.field("Date", datePicker),
                ViewUtil.field("Program", programBox));
        if (!controller.canEdit()) readOnly();
        showFor(null);
    }

    void showFor(Beneficiary b) {
        beneficiary = b;
        table.setPlaceholder(new Label(b == null ? "Select a beneficiary above to see what they received."
                : b.getName() + " has not received anything yet."));
        clearForm();
        refresh();
    }

    @Override
    protected List<Distribution> load() {
        List<Program> programs = new ArrayList<>();
        programs.add(null);
        programs.addAll(controller.getPrograms());
        programBox.getItems().setAll(programs);
        return beneficiary == null ? List.of() : controller.getHistory(beneficiary.getId());
    }

    @Override
    protected void fill(Distribution d) {
        itemF.setText(d.getItem());
        quantityF.setText(ViewUtil.plain(d.getQuantity()));
        datePicker.setValue(d.getGivenOn());
        programBox.setValue(programBox.getItems().stream()
                .filter(p -> p != null && d.getProgramId() != null && p.getId() == d.getProgramId())
                .findFirst().orElse(null));
    }

    @Override
    protected void clearForm() {
        itemF.clear();
        quantityF.clear();
        datePicker.setValue(LocalDate.now());
        programBox.setValue(null);
    }

    @Override
    protected void add() {
        controller.addDistribution(beneficiary == null ? 0 : beneficiary.getId(), programBox.getValue(), itemF.getText(),
                ViewUtil.number(quantityF, "How much"), datePicker.getValue());
    }

    @Override
    protected void update(Distribution d) {
        controller.updateDistribution(d.getId(), programBox.getValue(), itemF.getText(),
                ViewUtil.number(quantityF, "How much"), datePicker.getValue());
    }

    @Override
    protected void delete(Distribution d) {
        controller.deleteDistribution(d.getId());
    }

    @Override
    protected String describe(Distribution d) {
        return "the " + d.getItem() + " given on " + d.getGivenOn();
    }
}
