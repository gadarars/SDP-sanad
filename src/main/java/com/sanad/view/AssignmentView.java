package com.sanad.view;

import com.sanad.controller.AssignmentController;
import com.sanad.controller.EventController;
import com.sanad.controller.TaskController;
import com.sanad.controller.VolunteerController;
import com.sanad.model.event.Event;
import com.sanad.model.volunteer.Assignment;
import com.sanad.model.volunteer.Volunteer;
import com.sanad.model.volunteer.VolunteerTask;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * VIEW: volunteer assignments to events and tasks (full CRUD).
 */
public class AssignmentView extends CrudView<Assignment> {

    private final AssignmentController controller = new AssignmentController();
    private final VolunteerController volunteers = new VolunteerController();
    private final EventController events = new EventController();
    private final TaskController tasks = new TaskController();
    private final ComboBox<Event> eventBox = ViewUtil.picker(e -> e.getName() + (e.getDate() == null ? "" : " (" + e.getDate() + ")"));
    private final ComboBox<VolunteerTask> taskBox = ViewUtil.picker(t -> t.getTitle() + " (" + t.getDate() + ")");
    private final ComboBox<String> skillBox = ViewUtil.picker(ViewUtil::pretty);
    private final ComboBox<Volunteer> volunteerBox = ViewUtil.picker(Volunteer::getName);
    private final Label suitable = new Label();

    public AssignmentView() {
        super("Volunteer assignments", "Assignment");
        suitable.setWrapText(true);
        eventBox.valueProperty().addListener((o, old, now) -> {
            if (now != null) taskBox.setValue(null);
            showSuitable();
        });
        taskBox.valueProperty().addListener((o, old, now) -> {
            if (now != null) {
                eventBox.setValue(null);
                skillBox.setValue(now.getSkill());
            }
            skillBox.setDisable(now != null);
            showSuitable();
        });
        skillBox.valueProperty().addListener((o, old, now) -> showSuitable());

        table.getColumns().addAll(ViewUtil.<Assignment>idCol(), ViewUtil.<Assignment>col("Volunteer", "volunteerName"),
                ViewUtil.<Assignment>col("Event or task", "activity"), ViewUtil.<Assignment>col("Date", "date"),
                ViewUtil.<Assignment>col("Skill", "skill", ViewUtil::pretty),
                ViewUtil.<Assignment>numberCol("Hours logged", "hours", "%,.2f"));

        build(ViewUtil.field("Event", eventBox), ViewUtil.field("Task", taskBox), ViewUtil.field("Skill", skillBox),
                ViewUtil.field("Volunteer", volunteerBox), ViewUtil.field("Suitable volunteers", suitable));
        if (!controller.canEdit()) readOnly();
    }

    @Override
    protected List<Assignment> load() {
        eventBox.getItems().setAll(events.getAll());
        taskBox.getItems().setAll(tasks.getAll());
        skillBox.getItems().setAll(volunteers.getSkills());
        volunteerBox.getItems().setAll(volunteers.getAll());
        showSuitable();
        return controller.getAll();
    }

    @Override
    protected void fill(Assignment a) {
        eventBox.setValue(eventBox.getItems().stream().filter(e -> Objects.equals(e.getId(), a.getEventId()))
                .findFirst().orElse(null));
        taskBox.setValue(taskBox.getItems().stream().filter(t -> Objects.equals(t.getId(), a.getTaskId()))
                .findFirst().orElse(null));
        skillBox.setValue(a.getSkill());
        volunteerBox.setValue(volunteerBox.getItems().stream().filter(v -> v.getId() == a.getVolunteerId())
                .findFirst().orElse(null));
    }

    @Override
    protected void clearForm() {
        eventBox.setValue(null);
        taskBox.setValue(null);
        skillBox.setValue(null);
        volunteerBox.setValue(null);
    }

    @Override
    protected void add() {
        controller.add(volunteerBox.getValue(), eventBox.getValue(), taskBox.getValue(), skillBox.getValue());
    }

    @Override
    protected void update(Assignment a) {
        controller.update(a.getId(), volunteerBox.getValue(), eventBox.getValue(), taskBox.getValue(), skillBox.getValue());
    }

    @Override
    protected void delete(Assignment a) {
        controller.delete(a.getId());
    }

    @Override
    protected String describe(Assignment a) {
        return "the assignment of " + a.getVolunteerName() + " to " + a.getActivity();
    }

    private void showSuitable() {
        Event event = eventBox.getValue();
        VolunteerTask task = taskBox.getValue();
        if (task != null) {
            show(controller.suitableVolunteers(task), v -> v.prefersTaskType(task.getSkill()));
        } else if (event != null && skillBox.getValue() != null) {
            show(controller.suitableVolunteers(event, skillBox.getValue()), v -> v.prefersCategory(event.getCategory()));
        } else {
            suitable.setText("Pick a task, or an event and a skill");
        }
    }

    private void show(List<Volunteer> matches, Predicate<Volunteer> prefers) {
        suitable.setText(matches.isEmpty() ? "None" : matches.stream()
                .map(v -> v.getName() + (prefers.test(v) ? " (preferred)" : "")).collect(Collectors.joining(", ")));
    }
}
