package com.sanad.view;

import com.sanad.controller.EventController;
import com.sanad.controller.SocialMediaController;
import com.sanad.model.event.Event;
import com.sanad.model.event.EventState;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.util.converter.LocalDateStringConverter;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.feather.Feather;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/**
 * VIEW: events screen (full CRUD and lifecycle actions for staff, read-only for volunteers).
 */
public class EventView extends CrudView<Event> {

    private final EventController controller = new EventController();
    private final TextField nameF = new TextField(), locF = new TextField(), capacityF = new TextField(),
            priceF = new TextField();
    private final ComboBox<String> categoryBox = ViewUtil.picker(ViewUtil::pretty);
    private final DatePicker datePicker = new DatePicker();
    private final SocialMediaController social = new SocialMediaController();
    private final CheckMenu<String> platformsMenu = new CheckMenu<>();

    public EventView() {
        super("Events", "Event");
        datePicker.setConverter(new LocalDateStringConverter(DateTimeFormatter.ISO_LOCAL_DATE, DateTimeFormatter.ISO_LOCAL_DATE));
        datePicker.setPromptText("2026-12-01");
        capacityF.setPromptText("50");
        priceF.setPromptText("Free");
        platformsMenu.setOptions(social.getPlatforms());

        table.getColumns().addAll(ViewUtil.<Event>idCol(), ViewUtil.<Event>col("Name", "name"),
                ViewUtil.<Event>col("Date", "date"), ViewUtil.<Event>col("Location", "location"),
                ViewUtil.<Event>col("Category", "category", ViewUtil::pretty),
                ViewUtil.<Event>col("Status", "status", ViewUtil::pretty),
                ViewUtil.<Event>col("Registered", "registered"), ViewUtil.<Event>col("Capacity", "capacity"),
                ViewUtil.<Event>numberCol("Ticket price", "ticketPrice", "EGP %,.2f"));

        build(ViewUtil.field("Event name", nameF), ViewUtil.field("Date", datePicker),
                ViewUtil.field("Location", locF), ViewUtil.field("Category", categoryBox),
                ViewUtil.field("Capacity", capacityF), ViewUtil.field("Ticket price (EGP, empty if free)", priceF),
                ViewUtil.field("Announce on", platformsMenu));
        if (!controller.canEdit()) {
            readOnly();
            return;
        }
        lifecycle(EventState.OPEN_REGISTRATION, Feather.UNLOCK, controller::openRegistration, "Registration opened");
        lifecycle(EventState.CLOSE_REGISTRATION, Feather.LOCK, controller::closeRegistration, "Registration closed");
        lifecycle(EventState.COMPLETE, Feather.CHECK_CIRCLE, controller::complete, "Event completed");
        lifecycle(EventState.CANCEL, Feather.X_CIRCLE, controller::cancel, "Event cancelled");
        // ADAPTER: the announcement goes to every checked platform through its adapter
        command("Post announcement", Feather.SHARE_2,
                () -> social.announce(table.getSelectionModel().getSelectedItem(), platformsMenu.getChecked()));
    }

    /** STATE: the button is enabled only when the selected event's state allows the action. */
    private void lifecycle(String name, Ikon icon, Consumer<Event> action, String okMessage) {
        action(name, icon, action, okMessage, e -> e.getAllowedActions().contains(name));
    }

    @Override
    protected List<Event> load() {
        categoryBox.getItems().setAll(controller.getCategories());
        return controller.getAll();
    }

    @Override
    protected void fill(Event v) {
        nameF.setText(v.getName());
        datePicker.setValue(v.getDate());
        locF.setText(v.getLocation());
        categoryBox.setValue(v.getCategory());
        capacityF.setText(String.valueOf(v.getCapacity()));
        priceF.setText(v.getTicketPrice() == null ? "" : ViewUtil.plain(v.getTicketPrice()));
    }

    @Override
    protected void clearForm() {
        nameF.clear();
        datePicker.setValue(null);
        locF.clear();
        categoryBox.setValue(null);
        capacityF.clear();
        priceF.clear();
    }

    @Override
    protected void add() {
        controller.add(nameF.getText(), datePicker.getValue(), locF.getText(), categoryBox.getValue(), capacity(), price());
    }

    @Override
    protected void update(Event v) {
        controller.update(v.getId(), nameF.getText(), datePicker.getValue(), locF.getText(), categoryBox.getValue(), capacity(), price());
    }

    @Override
    protected void delete(Event v) {
        controller.delete(v.getId());
    }

    @Override
    protected String describe(Event v) {
        return "event " + v.getName();
    }

    private int capacity() {
        return ViewUtil.number(capacityF, "Capacity").intValue();
    }

    /** An empty price makes the event free. */
    private BigDecimal price() {
        return priceF.getText().isBlank() ? null : ViewUtil.number(priceF, "Ticket price");
    }
}
