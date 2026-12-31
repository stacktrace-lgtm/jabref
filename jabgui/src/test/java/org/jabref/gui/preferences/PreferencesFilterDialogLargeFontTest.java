package org.jabref.gui.preferences;

import java.util.List;
import java.util.Map;

import javafx.scene.control.TableView;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.jabref.gui.testutils.JavaFxTest;
import org.jabref.gui.util.BaseDialog;
import org.jabref.logic.l10n.Language;
import org.jabref.logic.l10n.Localization;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

class PreferencesFilterDialogLargeFontTest extends JavaFxTest {
    private PreferencesFilterDialog dialog;

    @Override
    public void start(Stage stage) {
        Localization.setLanguage(Language.ENGLISH);
        GuiPreferences preferences = mock(GuiPreferences.class, RETURNS_DEEP_STUBS);
        doReturn(Map.of(
                "exportWorkingDirectory", "/some/long/path/to/a/configuration",
                "previewMode", "formatted text",
                "allowedPdfTypes", List.of("PDF", "PS", "URL", "DOI", "Full text"),
                "fontSize", 16)).when(preferences).getPreferences();
        doReturn(Map.of(
                "exportWorkingDirectory", "",
                "previewMode", "formatted text",
                "allowedPdfTypes", List.of("PDF", "PS", "URL", "DOI", "Full text"),
                "fontSize", 9)).when(preferences).getDefaults();
        dialog = new PreferencesFilterDialog(new PreferencesFilter(preferences));
    }

    @Test
    void preferencesTableShowsLongKeyAndListValuesAtBothSizes() {
        for (int fontSize : new int[] {9, 16}) {
            interact(() -> {
                var pane = dialog.getDialogPane();
                pane.setStyle("-fx-font-size: " + fontSize + "pt;");
                ((Stage) pane.getScene().getWindow()).show();
                BaseDialog.fitWindowToContent(pane);
            });
            awaitEvents();
            interact(() -> {
                TableView<?> table = (TableView<?>) dialog.getDialogPane().lookup("#table");
                table.applyCss();
                table.layout();
                assertFalse(table.getColumns().isEmpty());
                table.lookupAll(".table-cell .text").stream()
                     .filter(Text.class::isInstance)
                     .map(Text.class::cast)
                     .filter(text -> text.isVisible())
                     .forEach(text -> assertFalse(text.getText().endsWith("...") || text.getText().endsWith("…"),
                             "Truncated preference cell at " + fontSize + " pt: " + text.getText()));
                table.getScene().getWindow().hide();
            });
        }
    }
}
