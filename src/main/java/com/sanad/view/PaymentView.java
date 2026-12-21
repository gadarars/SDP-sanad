package com.sanad.view;

import com.sanad.controller.PaymentController;
import com.sanad.model.payment.Payment;
import com.sanad.model.payment.PaymentStatus;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import org.kordamp.ikonli.feather.Feather;

import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.List;

/**
 * VIEW: every payment and its status. Staff see all of them and can refund or settle cheques; a donor sees their own.
 * Payments are taken from the Donations screen.
 */
public class PaymentView extends ReadOnlyView<Payment> {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final PaymentController controller = new PaymentController();

    public PaymentView() {
        super("Payments", "Payment");
        table.setPlaceholder(new Label("No payments yet. Payments are taken when a donation is recorded."));
        table.getColumns().addAll(
                ViewUtil.<Payment>idCol(),
                ViewUtil.<Payment>col("For", "paysFor"),
                ViewUtil.<Payment>col("Payer", "payer"),
                ViewUtil.<Payment>numberCol("Amount", "amount", "EGP %,.2f"),
                ViewUtil.<Payment>col("Method", "method", m -> Payment.CHEQUE.equals(m) ? "Cheque" : "Online"),
                ViewUtil.<Payment>col("Gateway", "gateway"),
                ViewUtil.<Payment>col("Reference", "gatewayReference"),
                ViewUtil.<Payment>col("Card", "cardLast4", v -> "•••• " + v),
                ViewUtil.<Payment>col("Cheque", "cheque"),
                ViewUtil.<Payment>col("Status", "status", ViewUtil::pretty),
                ViewUtil.<Payment>col("Updated", "updatedAt", t -> TIME.format((TemporalAccessor) t)));

        if (controller.canManage()) {
            build();
            readOnly();
            action("Refund", Feather.ROTATE_CCW, this::refund, "Payment refunded", p -> p.getStatus() == PaymentStatus.PAID);
            action("Cheque cleared", Feather.CHECK_CIRCLE, controller::markCleared, "Cheque marked cleared",
                    Payment::isPendingCheque);
            action("Cheque bounced", Feather.X_CIRCLE, controller::markBounced, "Cheque marked bounced",
                    Payment::isPendingCheque);
        }
    }

    @Override
    protected List<Payment> load() {
        return controller.getAll();
    }

    private void refund(Payment p) {
        ButtonType refund = new ButtonType("Refund", ButtonBar.ButtonData.OK_DONE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "The money goes back to the payer. This cannot be undone.",
                ButtonType.CANCEL, refund);
        alert.initOwner(getScene().getWindow());
        alert.setTitle("Refund payment");
        alert.setHeaderText(String.format("Refund EGP %,.2f to %s?", p.getAmount(), p.getPayer()));
        if (alert.showAndWait().filter(refund::equals).isEmpty()) throw new IllegalArgumentException("Refund cancelled");
        controller.refund(p);
    }
}
