package org.jabref.gui.edit;

import javafx.scene.control.Labeled;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.jabref.gui.LibraryTab;
import org.jabref.gui.testutils.JavaFxTest;
import org.jabref.gui.util.BaseDialog;
import org.jabref.logic.l10n.Language;
import org.jabref.logic.l10n.Localization;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class ReplaceStringLargeFontTest extends JavaFxTest {
    private ReplaceStringView dialog;

    @Override
    public void start(Stage stage) {
        Localization.setLanguage(Language.ENGLISH);
        dialog = new ReplaceStringView(mock(LibraryTab.class));
    }

    @Test
    void labelsRemainReadableAtLargeFontSize() {
        interact(() -> {
            var pane = dialog.getDialogPane();
            pane.setStyle("-fx-font-size: 16pt;");
            ((Stage) pane.getScene().getWindow()).show();
            BaseDialog.fitWindowToContent(pane);
        });
        awaitEvents();
        interact(() -> {
            var pane = dialog.getDialogPane();
            pane.applyCss();
            pane.layout();
            pane.lookupAll(".label, .button, .check-box, .radio-button").stream()
                .filter(Labeled.class::isInstance)
                .map(Labeled.class::cast)
                .filter(labeled -> labeled.isVisible() && labeled.lookup(".text") instanceof Text)
                .forEach(labeled -> assertEquals(labeled.getText(),
                        ((Text) labeled.lookup(".text")).getText(), "Truncated text: " + labeled.getText()));
            pane.getScene().getWindow().hide();
        });
    }
}
