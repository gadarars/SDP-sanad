package com.sanad.view;

import com.sanad.controller.AdminController;
import com.sanad.model.admin.AuditEntry;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.util.converter.LocalDateStringConverter;

import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.List;

/**
 * VIEW: every admin action, filtered by user and date (admins only).
 */
public class AuditLogView extends ReadOnlyView<AuditEntry> {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AdminController controller = new AdminController();
    private final ComboBox<String> userBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker();

    public AuditLogView() {
        super("Audit log", "Action");
        table.setPlaceholder(new Label("No actions match."));
        addColumns(table);

        userBox.setPromptText("Everyone");
        datePicker.setPromptText("Any day");
        datePicker.setConverter(new LocalDateStringConverter(DateTimeFormatter.ISO_LOCAL_DATE, DateTimeFormatter.ISO_LOCAL_DATE));
        Button filter = new Button("Filter");
        filter.setOnAction(e -> refresh());
        Button clear = new Button("Clear");
        clear.setOnAction(e -> {
            userBox.setValue(null);
            datePicker.setValue(null);
            refresh();
        });
        HBox filters = new HBox(12, ViewUtil.field("User", userBox), ViewUtil.field("Date", datePicker), filter, clear);
        filters.setAlignment(Pos.BOTTOM_LEFT);
        getChildren().add(1, filters);
    }

    /**
     * The audit log columns, also used by the dashboard.
     */
    static void addColumns(TableView<AuditEntry> table) {
        table.getColumns().addAll(ViewUtil.<AuditEntry>col("When", "doneAt", t -> TIME.format((TemporalAccessor) t)),
                ViewUtil.<AuditEntry>col("Who", "username"), ViewUtil.<AuditEntry>col("Action", "action"),
                ViewUtil.<AuditEntry>col("Record", "record"));
    }

    @Override
    protected List<AuditEntry> load() {
        String chosen = userBox.getValue();
        userBox.getItems().setAll(controller.getAuditUsernames());
        userBox.setValue(chosen);
        return controller.getAuditLog(chosen, datePicker.getValue());
    }
}
