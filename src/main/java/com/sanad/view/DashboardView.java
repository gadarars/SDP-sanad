package com.sanad.view;

import atlantafx.base.controls.Card;
import atlantafx.base.theme.Styles;
import com.sanad.controller.AdminController;
import com.sanad.model.admin.AuditEntry;
import com.sanad.model.admin.DashboardCounts;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.List;

/**
 * VIEW: the admin's overview: totals at the top and the latest actions below (admins only).
 */
public class DashboardView extends ReadOnlyView<AuditEntry> {

    private final AdminController controller = new AdminController();
    private final Label month = new Label(), year = new Label(), volunteers = new Label(), events = new Label(), served = new Label();

    public DashboardView() {
        super("Dashboard", "Action");
        table.setPlaceholder(new Label("No actions yet."));
        AuditLogView.addColumns(table);
        getChildren().add(1, new HBox(12, card("Donated this month", month), card("Donated this year", year),
                card("Active volunteers", volunteers), card("Upcoming events", events),
                card("Served this month", served)));
        Label latest = new Label("Latest actions");
        latest.getStyleClass().add(Styles.TITLE_4);
        getChildren().add(2, latest);
    }

    @Override
    protected List<AuditEntry> load() {
        month.setText(money(controller.donatedThisMonth()));
        year.setText(money(controller.donatedThisYear()));
        DashboardCounts counts = controller.getCounts();
        volunteers.setText(String.valueOf(counts.getActiveVolunteers()));
        events.setText(String.valueOf(counts.getUpcomingEvents()));
        served.setText(String.valueOf(counts.getBeneficiariesServed()));
        return controller.getLatestActions();
    }

    private static String money(BigDecimal amount) {
        return String.format("EGP %,.2f", amount);
    }

    private static Card card(String caption, Label value) {
        Label label = new Label(caption);
        label.setWrapText(true);
        label.getStyleClass().add(Styles.TEXT_MUTED);
        value.getStyleClass().add(Styles.TITLE_3);
        Card card = new Card();
        card.setBody(new VBox(6, label, value));
        card.setPrefWidth(160);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }
}
