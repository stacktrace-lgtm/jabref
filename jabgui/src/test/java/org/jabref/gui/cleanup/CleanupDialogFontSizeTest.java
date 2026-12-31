package org.jabref.gui.cleanup;

import java.util.EnumSet;
import java.util.Optional;

import javafx.scene.control.Labeled;
import javafx.scene.control.TabPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.jabref.gui.DialogService;
import org.jabref.gui.StateManager;
import org.jabref.gui.desktop.os.NativeDesktop;
import org.jabref.gui.preferences.GuiPreferences;
import org.jabref.gui.testutils.JavaFxTest;
import org.jabref.gui.util.BaseDialog;
import org.jabref.logic.cleanup.CleanupPreferences;
import org.jabref.logic.journals.JournalAbbreviationRepository;
import org.jabref.logic.l10n.Language;
import org.jabref.logic.l10n.Localization;
import org.jabref.logic.preferences.CliPreferences;
import org.jabref.logic.undo.UndoManager;
import org.jabref.model.database.BibDatabaseContext;

import com.airhacks.afterburner.injection.Injector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CleanupDialogFontSizeTest extends JavaFxTest {
    private CleanupDialog dialog;

    @Override
    public void start(Stage stage) {
        Localization.setLanguage(Language.ENGLISH);
        CliPreferences preferences = mock(CliPreferences.class, RETURNS_DEEP_STUBS);
        when(preferences.getCleanupPreferences())
                .thenReturn(new CleanupPreferences(EnumSet.noneOf(CleanupPreferences.CleanupStep.class)));
        when(preferences.getFilePreferences().getUserAndHost()).thenReturn("test");
        when(preferences.getFilePreferences().getFileNamePattern()).thenReturn("[citationkey]");
        Injector.setModelOrService(CliPreferences.class, preferences);
        Injector.setModelOrService(GuiPreferences.class, mock(GuiPreferences.class, RETURNS_DEEP_STUBS));
        Injector.setModelOrService(DialogService.class, mock(DialogService.class));
        Injector.setModelOrService(StateManager.class, mock(StateManager.class));
        Injector.setModelOrService(NativeDesktop.class, mock(NativeDesktop.class));

        BibDatabaseContext database = mock(BibDatabaseContext.class);
        when(database.getFirstExistingFileDir(preferences.getFilePreferences())).thenReturn(Optional.empty());
        dialog = new CleanupDialog(database, preferences, mock(DialogService.class), mock(StateManager.class),
                mock(UndoManager.class), null, null, mock(JournalAbbreviationRepository.class));
    }

    @AfterEach
    void tearDown() {
        Injector.forgetAll();
    }

    @Test
    void tabsFitAtLargeFontSize() {
        interact(() -> {
            var pane = dialog.getDialogPane();
            String stylesheet = CleanupDialogFontSizeTest.class
                    .getResource("/org/jabref/gui/theme/internal/jabref-base.css").toExternalForm();
            pane.getScene().getStylesheets().add(stylesheet);
            pane.setStyle("-fx-font-size: 16pt;");
            ((Stage) pane.getScene().getWindow()).show();
            BaseDialog.fitWindowToContent(pane);
        });
        awaitEvents();
        interact(() -> {
            var pane = dialog.getDialogPane();
            TabPane tabs = (TabPane) pane.lookup(".tab-pane");
            for (var tab : tabs.getTabs()) {
                tabs.getSelectionModel().select(tab);
                pane.applyCss();
                pane.layout();
                assertFalse(pane.lookupAll(".control-buttons-tab").stream().anyMatch(node -> node.isVisible()));
                pane.lookupAll(".label, .button, .check-box, .radio-button, .tab-label").stream()
                    .filter(Labeled.class::isInstance)
                    .map(Labeled.class::cast)
                    .filter(labeled -> labeled.isVisible() && labeled.lookup(".text") instanceof Text)
                    .forEach(labeled -> assertEquals(labeled.getText(),
                            ((Text) labeled.lookup(".text")).getText(), "Truncated text: " + labeled.getText()));
            }
            pane.getScene().getWindow().hide();
        });
    }
}
