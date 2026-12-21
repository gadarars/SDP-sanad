package com.sanad.view;

import com.sanad.controller.TaskController;
import com.sanad.model.volunteer.VolunteerTask;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.util.converter.LocalDateStringConverter;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * VIEW: volunteer tasks screen (full CRUD for staff, read-only for volunteers).
 */
public class TaskView extends CrudView<VolunteerTask> {

    private final TaskController controller = new TaskController();
    private final TextField titleF = new TextField(), hoursF = new TextField();
    private final DatePicker datePicker = new DatePicker();
    private final ComboBox<String> skillBox = ViewUtil.picker(ViewUtil::pretty);

    public TaskView() {
        super("Tasks", "Task");
        datePicker.setConverter(new LocalDateStringConverter(DateTimeFormatter.ISO_LOCAL_DATE, DateTimeFormatter.ISO_LOCAL_DATE));
        datePicker.setPromptText("2026-12-01");
        titleF.setPromptText("e.g. Sort donated clothes");
        hoursF.setPromptText("3");

        table.getColumns().addAll(ViewUtil.<VolunteerTask>idCol(), ViewUtil.<VolunteerTask>col("Title", "title"),
                ViewUtil.<VolunteerTask>col("Date", "date"),
                ViewUtil.<VolunteerTask>col("Required skill", "skill", ViewUtil::pretty),
                ViewUtil.<VolunteerTask>numberCol("Estimated hours", "estimatedHours", "%,.2f"));

        build(ViewUtil.field("Title", titleF), ViewUtil.field("Date", datePicker), ViewUtil.field("Required skill", skillBox),
                ViewUtil.field("Estimated hours", hoursF));
        if (!controller.canEdit()) readOnly();
    }

    @Override
    protected List<VolunteerTask> load() {
        skillBox.getItems().setAll(controller.getSkills());
        return controller.getAll();
    }

    @Override
    protected void fill(VolunteerTask t) {
        titleF.setText(t.getTitle());
        datePicker.setValue(t.getDate());
        skillBox.setValue(t.getSkill());
        hoursF.setText(ViewUtil.plain(t.getEstimatedHours()));
    }

    @Override
    protected void clearForm() {
        titleF.clear();
        datePicker.setValue(null);
        skillBox.setValue(null);
        hoursF.clear();
    }

    @Override
    protected void add() {
        controller.add(titleF.getText(), datePicker.getValue(), skillBox.getValue(), ViewUtil.number(hoursF, "Estimated hours"));
    }

    @Override
    protected void update(VolunteerTask t) {
        controller.update(t.getId(), titleF.getText(), datePicker.getValue(), skillBox.getValue(),
                ViewUtil.number(hoursF, "Estimated hours"));
    }

    @Override
    protected void delete(VolunteerTask t) {
        controller.delete(t.getId());
    }

    @Override
    protected String describe(VolunteerTask t) {
        return "task " + t.getTitle() + " with its assignments and logged hours";
    }
}
