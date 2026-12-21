package com.sanad.view;

import com.sanad.controller.EventController;
import com.sanad.controller.RegistrationController;
import com.sanad.model.document.GeneratedDocument;
import com.sanad.model.event.Event;
import com.sanad.model.event.Registration;
import com.sanad.model.user.User;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Window;
import org.kordamp.ikonli.feather.Feather;

import java.util.List;

/**
 * VIEW: event registrations, their tickets and attendance (full CRUD; delete cancels a registration).
 * A priced event's ticket is paid in the checkout dialog.
 */
public class RegistrationView extends CrudView<Registration> {

    private final RegistrationController controller = new RegistrationController();
    private final EventController events = new EventController();
    private final ComboBox<Event> eventBox = ViewUtil.picker(e -> e.getName() + (e.getDate() == null ? "" : " (" + e.getDate() + ")")
            + (e.getTicketPrice() == null ? "" : String.format(" EGP %,.2f", e.getTicketPrice())));
    private final ComboBox<User> userBox = ViewUtil.picker(u -> u.getUsername() + " (" + ViewUtil.pretty(u.getRole()) + ")");
    private final Label registered = new Label();

    public RegistrationView() {
        super("Event registrations", "Registration");
        registered.setWrapText(true);
        eventBox.valueProperty().addListener((o, old, now) -> showRegistered());

        table.getColumns().addAll(ViewUtil.<Registration>idCol(), ViewUtil.<Registration>col("Event", "eventName"),
                ViewUtil.<Registration>col("Date", "eventDate"), ViewUtil.<Registration>col("User", "username"),
                ViewUtil.<Registration>col("Ticket", "ticketCode"),
                ViewUtil.<Registration>col("Attended", "attended", v -> (Boolean) v ? "Yes" : "No"));

        build(ViewUtil.field("Event", eventBox), ViewUtil.field("User", userBox),
                ViewUtil.field("Registered", registered));
        action("Ticket", Feather.FILE_TEXT, r -> DocumentDialog.show(getScene().getWindow(), controller.ticket(r)), "Ticket shown");
        if (controller.canMarkAttended()) {
            action("Mark attended", Feather.CHECK_SQUARE, controller::markAttended, "Attendance marked");
            command("Attended by code", Feather.HASH, this::markAttendedByCode);
        }
    }

    @Override
    protected List<Registration> load() {
        eventBox.getItems().setAll(events.getAll());
        userBox.getItems().setAll(controller.getUsers());
        showRegistered();
        return controller.getAll();
    }

    @Override
    protected void fill(Registration r) {
        eventBox.setValue(eventBox.getItems().stream().filter(e -> e.getId() == r.getEventId()).findFirst().orElse(null));
        userBox.setValue(userBox.getItems().stream().filter(u -> u.getId() == r.getUserId()).findFirst().orElse(null));
    }

    @Override
    protected void clearForm() {
        eventBox.setValue(null);
        userBox.setValue(null);
    }

    /** Registering issues a ticket; a priced event is paid in the checkout first. */
    @Override
    protected void add() {
        User user = userBox.getValue();
        Event event = controller.check(user, eventBox.getValue());
        Window window = getScene().getWindow();
        GeneratedDocument ticket = event.getTicketPrice() == null ? controller.add(user, event, null)
                : new CheckoutDialog(window, event.getTicketPrice(), controller.getGateways(),
                payment -> controller.add(user, event, payment)).checkout();
        DocumentDialog.show(window, ticket);
    }

    @Override
    protected void update(Registration r) {
        controller.update(r.getId(), userBox.getValue(), eventBox.getValue());
    }

    @Override
    protected void delete(Registration r) {
        controller.delete(r.getId());
    }

    @Override
    protected String describe(Registration r) {
        return "the registration of " + r.getUsername() + " for " + r.getEventName();
    }

    /** Asks for a ticket code and marks its holder as attended; returns the message to show. */
    private String markAttendedByCode() {
        TextInputDialog ask = new TextInputDialog();
        ask.initOwner(getScene().getWindow());
        ask.setTitle("Mark attendance");
        ask.setHeaderText("Enter the code on the attendee's ticket");
        ask.setContentText("Ticket code");
        return ask.showAndWait().map(code -> {
            Registration r = controller.markAttendedByCode(code);
            return r.getUsername() + " marked as attended at " + r.getEventName();
        }).orElse("No code entered");
    }

    private void showRegistered() {
        if (eventBox.getValue() == null) {
            registered.setText("Pick an event");
            return;
        }
        List<String> names = controller.registeredNames(eventBox.getValue());
        registered.setText(names.isEmpty() ? "None" : String.join(", ", names));
    }
}
