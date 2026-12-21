package com.sanad.view;

import com.sanad.controller.BeneficiaryController;
import com.sanad.model.beneficiary.Assessment;
import com.sanad.model.beneficiary.Beneficiary;
import com.sanad.model.beneficiary.Program;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.converter.LocalDateStringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * VIEW: one beneficiary's assessments (full CRUD).
 */
public class AssessmentView extends CrudView<Assessment> {

    private final BeneficiaryController controller = new BeneficiaryController();
    private final ComboBox<Program> programBox = ViewUtil.picker(Program::getName);
    private final DatePicker datePicker = new DatePicker();
    private final ComboBox<Integer> scoreBox = ViewUtil.picker(String::valueOf);
    private final TextField notesF = new TextField();
    private Beneficiary beneficiary;

    public AssessmentView() {
        super("Assessments", "Assessment");
        setPadding(Insets.EMPTY);
        datePicker.setConverter(new LocalDateStringConverter(DateTimeFormatter.ISO_LOCAL_DATE, DateTimeFormatter.ISO_LOCAL_DATE));
        programBox.setPromptText("Pick a program");
        scoreBox.getItems().setAll(1, 2, 3, 4, 5);
        scoreBox.setPromptText("1 to 5");

        table.getColumns().addAll(ViewUtil.<Assessment>idCol(), ViewUtil.<Assessment>col("Date", "assessedOn"),
                ViewUtil.<Assessment>col("Program", "programName"), ViewUtil.<Assessment>col("Score", "score"),
                ViewUtil.<Assessment>col("Notes", "notes"));

        build(ViewUtil.field("Program", programBox), ViewUtil.field("Date", datePicker), ViewUtil.field("Score", scoreBox),
                ViewUtil.field("Notes", notesF));
        if (!controller.canEdit()) readOnly();
        showFor(null);
    }

    void showFor(Beneficiary b) {
        beneficiary = b;
        table.setPlaceholder(new Label(b == null ? "Select a beneficiary above to see their assessments."
                : b.getName() + " has not been assessed yet."));
        clearForm();
        refresh();
    }

    @Override
    protected List<Assessment> load() {
        programBox.getItems().setAll(controller.getPrograms());
        return beneficiary == null ? List.of() : controller.getAssessments(beneficiary.getId());
    }

    @Override
    protected void fill(Assessment a) {
        programBox.setValue(programBox.getItems().stream().filter(p -> p.getId() == a.getProgramId()).findFirst().orElse(null));
        datePicker.setValue(a.getAssessedOn());
        scoreBox.setValue(a.getScore());
        notesF.setText(a.getNotes());
    }

    @Override
    protected void clearForm() {
        programBox.setValue(null);
        datePicker.setValue(LocalDate.now());
        scoreBox.setValue(null);
        notesF.clear();
    }

    @Override
    protected void add() {
        controller.addAssessment(beneficiary == null ? 0 : beneficiary.getId(), programBox.getValue(), datePicker.getValue(),
                scoreBox.getValue(), notesF.getText());
    }

    @Override
    protected void update(Assessment a) {
        controller.updateAssessment(a.getId(), programBox.getValue(), datePicker.getValue(), scoreBox.getValue(),
                notesF.getText());
    }

    @Override
    protected void delete(Assessment a) {
        controller.deleteAssessment(a.getId());
    }

    @Override
    protected String describe(Assessment a) {
        return "the " + a.getProgramName() + " assessment on " + a.getAssessedOn();
    }
}
