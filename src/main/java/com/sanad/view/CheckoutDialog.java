package com.sanad.view;

import atlantafx.base.theme.Styles;
import com.sanad.model.document.GeneratedDocument;
import com.sanad.model.payment.PaymentInput;
import com.sanad.model.payment.gateway.PaymentDetails;
import javafx.event.ActionEvent;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;

/**
 * VIEW: asks for a gateway and its details, pays, and returns the receipt.
 * It stays open with the gateway's message when the payment is refused.
 */
public class CheckoutDialog extends Dialog<ButtonType> {

    private final ComboBox<String> gatewayBox = new ComboBox<>();
    private final TextField accountF = new TextField();
    private final TextField expiryF = new TextField();
    private final PasswordField secretF = new PasswordField();
    private final VBox accountField = ViewUtil.field("", accountF);
    private final VBox expiryField = ViewUtil.field("", expiryF);
    private final VBox secretField = ViewUtil.field("", secretF);
    private final Label error = new Label();
    private final ButtonType payType = new ButtonType("Pay", ButtonBar.ButtonData.OK_DONE);
    private GeneratedDocument receipt;

    /** {@code pay} takes the payment and returns its receipt, or throws when it is refused. */
    public CheckoutDialog(Window owner, BigDecimal total, List<String> gateways,
                          Function<PaymentInput, GeneratedDocument> pay) {
        initOwner(owner);
        setTitle("Checkout");
        setHeaderText(String.format("Pay EGP %,.2f online", total));

        expiryF.setPromptText("MM/YY");
        error.getStyleClass().add(Styles.DANGER);
        error.setWrapText(true);
        gatewayBox.getItems().setAll(gateways);
        gatewayBox.valueProperty().addListener((o, old, gateway) -> showFields(gateway));
        gatewayBox.getSelectionModel().selectFirst();

        VBox content = new VBox(12, ViewUtil.field("Gateway", gatewayBox), accountField, expiryField, secretField, error);
        content.setPrefSize(360, 290);
        getDialogPane().setContent(content);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, payType);
        getDialogPane().lookupButton(payType).addEventFilter(ActionEvent.ACTION, e -> {
            try {
                receipt = pay.apply(new PaymentInput(gatewayBox.getValue(),
                        new PaymentDetails(accountF.getText(), expiryF.getText(), secretF.getText()), null, null));
            } catch (RuntimeException ex) {
                error.setText(ex.getMessage());
                e.consume();
            }
        });
    }

    /** Shows the dialog until the payment is taken; throws when the user cancels. */
    public GeneratedDocument checkout() {
        if (showAndWait().filter(payType::equals).isEmpty()) throw new IllegalArgumentException("Checkout cancelled");
        return receipt;
    }

    /** Shows the fields the gateway asks for, empty. */
    private void showFields(String gateway) {
        Captions captions = captions(gateway);
        show(accountField, captions.account());
        show(expiryField, captions.expiry());
        show(secretField, captions.secret());
        accountF.clear();
        expiryF.clear();
        secretF.clear();
        error.setText("");
    }

    /** Captions of a gateway's payment fields; null for a field it does not ask for. */
    private record Captions(String account, String expiry, String secret) {
    }

    private static Captions captions(String gateway) {
        return switch (gateway) {
            case "Card" -> new Captions("Card number", "Expiry (MM/YY)", "CVV");
            case "Fawry" -> new Captions("Fawry payment code", null, null);
            case "Mobile wallet" -> new Captions("Wallet number", null, "Wallet PIN");
            default -> new Captions("Account", null, null);
        };
    }

    private static void show(VBox field, String caption) {
        ((Label) field.getChildren().get(0)).setText(caption);
        field.setVisible(caption != null);
        field.setManaged(caption != null);
    }
}
