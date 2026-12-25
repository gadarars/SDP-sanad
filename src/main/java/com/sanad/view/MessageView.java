package com.sanad.view;

import com.sanad.controller.NotificationController;
import com.sanad.model.notification.RecipientGroup;
import com.sanad.model.user.User;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;

import java.util.List;

/**
 * VIEW: staff send a message to a recipient group, or remind attendees of upcoming events.
 * The table shows who is in the picked group; every message sent appears in the Notifications screen.
 */
public class MessageView extends CrudView<User> {

    private final NotificationController controller = new NotificationController();
    private final ComboBox<RecipientGroup> groupBox = ViewUtil.picker(MessageView::label);
    private final TextField messageF = new TextField(), daysF = new TextField("7");

    public MessageView() {
        super("Messages", "Message");
        table.setPlaceholder(new Label("Pick a recipient group to see who gets the message."));
        groupBox.valueProperty().addListener((o, old, now) -> refresh());

        table.getColumns().addAll(ViewUtil.<User>col("Username", "username"),
                ViewUtil.<User>col("Role", "role", ViewUtil::pretty), ViewUtil.<User>col("Email", "email"),
                ViewUtil.<User>col("Phone", "phone"));

        VBox message = ViewUtil.field("Message", messageF);
        message.setPrefWidth(400);
        build(ViewUtil.field("Recipients", groupBox), message,
                ViewUtil.field("Remind events in the next (days)", daysF));
        commandsOnly();
        command("Send", Feather.SEND, () -> controller.send(groupBox.getValue(), messageF.getText()));
        command("Send reminders", Feather.BELL,
                () -> controller.sendReminders(ViewUtil.number(daysF, "Days").intValue()));
    }

    private static String label(RecipientGroup g) {
        return switch (g.kind()) {
            case DONORS -> "All donors";
            case VOLUNTEERS -> "Volunteers skilled in " + ViewUtil.pretty(g.name()).toLowerCase();
            case BENEFICIARIES -> "Beneficiaries needing " + ViewUtil.pretty(g.name()).toLowerCase();
            case ATTENDEES -> "Attendees of " + g.name();
        };
    }

    @Override
    protected List<User> load() {
        List<RecipientGroup> groups = controller.getGroups();
        if (!groups.equals(groupBox.getItems())) groupBox.getItems().setAll(groups);
        return groupBox.getValue() == null ? List.of() : controller.getMembers(groupBox.getValue());
    }

    @Override
    protected void fill(User u) {
    }

    @Override
    protected void clearForm() {
        messageF.clear();
    }

    @Override
    protected void add() {
    }

    @Override
    protected void update(User u) {
    }

    @Override
    protected void delete(User u) {
    }

    @Override
    protected String describe(User u) {
        return u.getUsername();
    }
}
