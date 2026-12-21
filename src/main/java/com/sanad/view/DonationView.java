package com.sanad.view;

import atlantafx.base.theme.Styles;
import com.sanad.controller.DonationController;
import com.sanad.model.donation.AddOn;
import com.sanad.model.donation.Donation;
import com.sanad.model.donation.DonationComponent;
import com.sanad.model.donation.DonationMethod;
import com.sanad.model.donation.DonationMethods;
import com.sanad.model.payment.PaymentInput;
import com.sanad.model.payment.gateway.PaymentDetails;
import com.sanad.model.payment.gateway.PaymentGateway;
import com.sanad.model.user.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.math.BigDecimal;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

/**
 * VIEW: donations screen (full CRUD) with donor history, receipts, methods (Strategy) and add-ons (Decorator).
 * An online donation is paid through the chosen gateway (Adapter); a cheque records its number and bank.
 */
public class DonationView extends CrudView<Donation> {

    private final DonationController controller = new DonationController();
    private final ComboBox<User> donorBox = ViewUtil.picker(User::getUsername);
    private final TextField donorF = new TextField();
    private final TextField amountF = new TextField();
    private final ComboBox<DonationMethod> methodBox = ViewUtil.picker(DonationMethod::getLabel);
    private final List<AddOn> addOns = new ArrayList<>();
    private final Label previewLabel = new Label();
    private final ComboBox<PaymentGateway> gatewayBox = ViewUtil.picker(PaymentGateway::getName);
    private final TextField accountF = new TextField();
    private final TextField expiryF = new TextField();
    private final PasswordField secretF = new PasswordField();
    private final TextField chequeF = new TextField();
    private final TextField bankF = new TextField();
    private final VBox gatewayField = ViewUtil.field("Gateway", gatewayBox);
    private final VBox accountField = ViewUtil.field("", accountF);
    private final VBox expiryField = ViewUtil.field("", expiryF);
    private final VBox secretField = ViewUtil.field("", secretF);
    private final VBox chequeField = ViewUtil.field("Cheque number", chequeF);
    private final VBox bankField = ViewUtil.field("Bank", bankF);

    public DonationView() {
        super("Donations", "Donation");
        amountF.setPromptText("0.00");
        donorBox.setPromptText("None");
        previewLabel.getStyleClass().add(Styles.TEXT_MUTED);
        previewLabel.setWrapText(true);

        methodBox.getItems().setAll(DonationMethods.all());
        methodBox.getSelectionModel().selectFirst();
        gatewayBox.getItems().setAll(controller.getGateways());
        gatewayBox.getSelectionModel().selectFirst();
        expiryF.setPromptText("MM/YY");
        methodBox.valueProperty().addListener((o, old, m) -> showPaymentFields());
        gatewayBox.valueProperty().addListener((o, old, g) -> showPaymentFields());
        showPaymentFields();

        donorBox.setDisable(!controller.choosesDonor());
        donorF.disableProperty().bind(donorBox.valueProperty().isNotNull());
        donorBox.valueProperty().addListener((o, old, u) -> {
            if (u != null) {
                donorF.setText(u.getUsername());
            }
        });

        amountF.textProperty().addListener((o, old, text) -> updatePreview());
        updatePreview();

        table.getColumns().addAll(
                ViewUtil.<Donation>idCol(),
                ViewUtil.<Donation>col("Donor", "donorName"),
                ViewUtil.<Donation>numberCol("Amount", "amount", "EGP %,.2f"),
                ViewUtil.<Donation>col("Method", "method", ViewUtil::pretty)
        );

        HBox addOnButtons = new HBox(8);
        for (AddOn addOn : AddOn.values()) {
            Button b = new Button(addOn.getLabel() + " (+" + ViewUtil.plain(addOn.getCost()) + ")", new FontIcon(Feather.PLUS));
            b.setOnAction(e -> {
                addOns.add(addOn);
                updatePreview();
            });
            addOnButtons.getChildren().add(b);
        }
        Button clear = new Button("Clear", new FontIcon(Feather.X));
        clear.getStyleClass().add(Styles.FLAT);
        clear.setOnAction(e -> {
            addOns.clear();
            updatePreview();
        });
        addOnButtons.getChildren().add(clear);

        Label addOnLabel = new Label("Add-ons");
        addOnLabel.getStyleClass().add(Styles.TEXT_MUTED);
        VBox addOnsBox = new VBox(6, addOnLabel, addOnButtons, previewLabel);
        addOnsBox.setPrefWidth(320);
        HBox.setHgrow(addOnsBox, Priority.ALWAYS);

        HBox donationRow = new HBox(12,
                ViewUtil.field("Donor user", donorBox),
                ViewUtil.field("Donor name", donorF),
                ViewUtil.field("Amount (EGP)", amountF),
                ViewUtil.field("Method", methodBox),
                addOnsBox);
        HBox paymentRow = new HBox(12, gatewayField, accountField, expiryField, secretField, chequeField, bankField);
        donationRow.setAlignment(Pos.BOTTOM_LEFT);
        paymentRow.setAlignment(Pos.BOTTOM_LEFT);
        VBox form = new VBox(12, donationRow, paymentRow);
        HBox.setHgrow(form, Priority.ALWAYS);
        build(form);

        action("History", Feather.CLOCK, this::showHistory, "History loaded");
        action("Receipt", Feather.FILE_TEXT, this::showReceipt, "Receipt generated");
        action("Tax document", Feather.FILE, this::showTaxDocument, "Tax document generated");
    }

    @Override
    protected List<Donation> load() {
        List<User> donors = new ArrayList<>();
        if (controller.choosesDonor()) donors.add(null);
        donors.addAll(controller.getDonors());
        donorBox.getItems().setAll(donors);
        if (!controller.choosesDonor()) donorBox.setValue(donors.get(0));
        return controller.getAll();
    }

    @Override
    protected void fill(Donation d) {
        donorBox.setValue(donorBox.getItems().stream()
                .filter(u -> u != null && d.getUserId() != null && u.getId() == d.getUserId())
                .findFirst().orElse(null));
        donorF.setText(d.getDonorName());
        amountF.setText(ViewUtil.plain(d.getAmount()));
        methodBox.setValue(d.getDonationMethod());
        addOns.clear();
        addOns.addAll(d.getAddOns());
        updatePreview();
        clearPaymentFields();
    }

    @Override
    protected void clearForm() {
        if (controller.choosesDonor()) donorBox.setValue(null);
        donorF.setText(controller.choosesDonor() ? "" : donorBox.getValue().getUsername());
        amountF.clear();
        methodBox.getSelectionModel().selectFirst();
        addOns.clear();
        updatePreview();
        clearPaymentFields();
    }

    @Override
    protected void add() {
        controller.add(donorId(), donorF.getText(), ViewUtil.number(amountF, "Amount"), methodBox.getValue(), addOns,
                payment());
    }

    @Override
    protected void update(Donation d) {
        controller.update(d.getId(), donorId(), donorF.getText(), ViewUtil.number(amountF, "Amount"),
                methodBox.getValue(), addOns, payment());
    }

    @Override
    protected void delete(Donation d) {
        controller.delete(d.getId());
    }

    @Override
    protected String describe(Donation d) {
        return "the donation from " + d.getDonorName();
    }

    /** The payment fields; the donation's method reads the ones it needs. */
    private PaymentInput payment() {
        return new PaymentInput(gatewayBox.getValue(),
                new PaymentDetails(accountF.getText(), expiryF.getText(), secretF.getText()),
                chequeF.getText(), bankF.getText());
    }

    /** Card details are never shown again, so the fields start empty for each donation. */
    private void clearPaymentFields() {
        accountF.clear();
        expiryF.clear();
        secretF.clear();
        chequeF.clear();
        bankF.clear();
    }

    /** Online shows the gateway and the fields it asks for, a cheque its number and bank, in-kind nothing. */
    private void showPaymentFields() {
        DonationMethod m = methodBox.getValue();
        boolean online = m != null && "ONLINE".equals(m.getName());
        boolean cheque = m != null && "CHECK".equals(m.getName());
        PaymentGateway g = gatewayBox.getValue();
        Captions captions = g == null ? new Captions(null, null, null) : captions(g);
        show(gatewayField, online);
        show(accountField, online && captions.account() != null);
        show(expiryField, online && captions.expiry() != null);
        show(secretField, online && captions.secret() != null);
        show(chequeField, cheque);
        show(bankField, cheque);
        caption(accountField, captions.account());
        caption(expiryField, captions.expiry());
        caption(secretField, captions.secret());
    }

    /** Captions of a gateway's payment fields; null for a field it does not ask for. */
    private record Captions(String account, String expiry, String secret) {
    }

    private static Captions captions(PaymentGateway g) {
        return switch (g.getName()) {
            case "Card" -> new Captions("Card number", "Expiry (MM/YY)", "CVV");
            case "Fawry" -> new Captions("Fawry payment code", null, null);
            case "Mobile wallet" -> new Captions("Wallet number", null, "Wallet PIN");
            default -> new Captions("Account", null, null);
        };
    }

    private static void show(VBox field, boolean visible) {
        field.setVisible(visible);
        field.setManaged(visible);
    }

    private static void caption(VBox field, String text) {
        ((Label) field.getChildren().get(0)).setText(text == null ? "" : text);
    }

    private Integer donorId() {
        return donorBox.getValue() == null ? null : donorBox.getValue().getId();
    }

    private void updatePreview() {
        try {
            String text = amountF.getText().strip();
            BigDecimal amount = text.isEmpty() ? BigDecimal.ZERO : new BigDecimal(text);
            DonationComponent donation = controller.preview(amount, addOns);
            previewLabel.setText(donation.getDescription() + " — EGP " + String.format("%,.2f", donation.cost()));
        } catch (NumberFormatException ex) {
            previewLabel.setText("Invalid amount");
        }
    }

    private void showHistory(Donation d) {
        List<Donation> history = controller.getHistory(d);
        BigDecimal total = controller.total(history);

        TableView<Donation> historyTable = new TableView<>();
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        historyTable.getStyleClass().add(Styles.STRIPED);
        historyTable.getColumns().addAll(
                ViewUtil.<Donation>idCol(),
                ViewUtil.<Donation>numberCol("Amount", "amount", "EGP %,.2f"),
                ViewUtil.<Donation>col("Method", "method", ViewUtil::pretty)
        );
        historyTable.getItems().setAll(history);
        historyTable.setPrefHeight(260);

        Label summary = new Label("Total with add-ons: EGP " + String.format("%,.2f", total) + " (" + history.size() + " records)");
        summary.getStyleClass().add(Styles.TEXT_BOLD);

        VBox content = new VBox(12, summary, historyTable);
        content.setPadding(new Insets(16));
        content.setPrefWidth(480);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(getScene().getWindow());
        dialog.setTitle("Donor history");
        dialog.setHeaderText("Donation history for " + d.getDonorName());
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void showReceipt(Donation d) {
        DocumentDialog.show(getScene().getWindow(), controller.receipt(d));
    }

    private void showTaxDocument(Donation d) {
        TextInputDialog ask = new TextInputDialog(String.valueOf(Year.now().getValue()));
        ask.initOwner(getScene().getWindow());
        ask.setTitle("Tax document");
        ask.setHeaderText("Yearly statement for " + d.getDonorName());
        ask.setContentText("Tax year");
        ask.showAndWait().ifPresent(year -> DocumentDialog.show(getScene().getWindow(), controller.taxDocument(d, year)));
    }
}
