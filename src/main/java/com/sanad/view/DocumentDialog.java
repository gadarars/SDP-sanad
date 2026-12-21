package com.sanad.view;

import com.sanad.model.document.GeneratedDocument;
import javafx.event.ActionEvent;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * VIEW: shows a generated document and saves it to a text file.
 */
public class DocumentDialog {

    public static void show(Window owner, GeneratedDocument document) {
        TextArea area = new TextArea(document.generate());
        area.setEditable(false);
        area.setStyle("-fx-font-family: monospace;");
        area.setPrefColumnCount(70);
        area.setPrefRowCount(20);

        ButtonType save = new ButtonType("Save to file", ButtonBar.ButtonData.LEFT);
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle(document.getTitle());
        dialog.setHeaderText(document.getTitle());
        dialog.getDialogPane().setContent(area);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CLOSE);
        dialog.getDialogPane().lookupButton(save).addEventFilter(ActionEvent.ACTION, e -> {
            e.consume();
            FileChooser chooser = new FileChooser();
            chooser.setInitialFileName(document.getTitle() + ".txt");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text files", "*.txt"));
            File file = chooser.showSaveDialog(dialog.getDialogPane().getScene().getWindow());
            if (file == null) return;
            try {
                Files.writeString(file.toPath(), area.getText());
                dialog.setHeaderText("Saved to " + file);
            } catch (IOException ex) {
                dialog.setHeaderText("Could not save: " + ex.getMessage());
            }
        });
        dialog.showAndWait();
    }
}
