package com.sanad.view;

import com.sanad.controller.VolunteerController;
import com.sanad.model.user.User;
import com.sanad.model.volunteer.Volunteer;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.kordamp.ikonli.feather.Feather;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * VIEW: volunteers screen (full CRUD).
 */
public class VolunteerView extends CrudView<Volunteer> {

    private final VolunteerController controller = new VolunteerController();
    private final TextField nameF = new TextField();
    private final ComboBox<User> userBox = ViewUtil.picker(User::getUsername);
    private final CheckMenu<String> skillsMenu = new CheckMenu<>();
    private final CheckMenu<DayOfWeek> daysMenu = new CheckMenu<>();
    private final CheckMenu<String> categoriesMenu = new CheckMenu<>();
    private final CheckMenu<String> taskTypesMenu = new CheckMenu<>();

    public VolunteerView() {
        super("Volunteers", "Volunteer");
        daysMenu.setOptions(Arrays.asList(DayOfWeek.values()));

        table.getColumns().addAll(ViewUtil.<Volunteer>idCol(), ViewUtil.<Volunteer>col("Name", "name"),
                ViewUtil.<Volunteer>col("User", "username"),
                ViewUtil.<Volunteer>col("Skills", "skills", VolunteerView::prettyList),
                ViewUtil.<Volunteer>col("Available days", "availableDays", VolunteerView::prettyList),
                ViewUtil.<Volunteer>col("Preferred events", "preferredCategories", VolunteerView::prettyList),
                ViewUtil.<Volunteer>col("Preferred tasks", "preferredTaskTypes", VolunteerView::prettyList),
                ViewUtil.<Volunteer>numberCol("Total hours", "totalHours", "%,.2f"));

        build(ViewUtil.field("Name", nameF), ViewUtil.field("User", userBox), ViewUtil.field("Skills", skillsMenu),
                ViewUtil.field("Available days", daysMenu), ViewUtil.field("Preferred event categories", categoriesMenu),
                ViewUtil.field("Preferred task types", taskTypesMenu));
        action("Certificate", Feather.AWARD, this::showCertificate, "Certificate created");
    }

    @Override
    protected List<Volunteer> load() {
        userBox.getItems().setAll(controller.getVolunteerUsers());
        skillsMenu.setOptions(controller.getSkills());
        categoriesMenu.setOptions(controller.getCategories());
        taskTypesMenu.setOptions(controller.getSkills());
        return controller.getAll();
    }

    @Override
    protected void fill(Volunteer v) {
        nameF.setText(v.getName());
        userBox.setValue(userBox.getItems().stream().filter(u -> v.getUserId() != null && u.getId() == v.getUserId())
                .findFirst().orElse(null));
        skillsMenu.setChecked(v.skillNames());
        daysMenu.setChecked(v.days());
        categoriesMenu.setChecked(v.preferredCategoryNames());
        taskTypesMenu.setChecked(v.preferredTaskTypeNames());
    }

    @Override
    protected void clearForm() {
        nameF.clear();
        userBox.setValue(null);
        skillsMenu.setChecked(List.of());
        daysMenu.setChecked(List.of());
        categoriesMenu.setChecked(List.of());
        taskTypesMenu.setChecked(List.of());
    }

    @Override
    protected void add() {
        controller.add(nameF.getText(), userBox.getValue(), skillsMenu.getChecked(), daysMenu.getChecked(),
                categoriesMenu.getChecked(), taskTypesMenu.getChecked());
    }

    @Override
    protected void update(Volunteer v) {
        controller.update(v.getId(), nameF.getText(), userBox.getValue(), skillsMenu.getChecked(), daysMenu.getChecked(),
                categoriesMenu.getChecked(), taskTypesMenu.getChecked());
    }

    @Override
    protected void delete(Volunteer v) {
        controller.delete(v.getId());
    }

    @Override
    protected String describe(Volunteer v) {
        return "volunteer " + v.getName();
    }

    private void showCertificate(Volunteer v) {
        DocumentDialog.show(getScene().getWindow(), controller.certificate(v.getId()));
    }

    private static String prettyList(Object csv) {
        return Arrays.stream(csv.toString().split(",")).map(ViewUtil::pretty).collect(Collectors.joining(", "));
    }
}
