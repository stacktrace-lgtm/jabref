package org.jabref.gui.texparser;

import java.nio.file.Path;

import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.jabref.gui.DialogService;
import org.jabref.gui.desktop.os.NativeDesktop;
import org.jabref.gui.testutils.JavaFxTest;
import org.jabref.gui.util.BaseDialog;
import org.jabref.logic.l10n.Language;
import org.jabref.logic.l10n.Localization;
import org.jabref.logic.preferences.CliPreferences;
import org.jabref.logic.util.TaskExecutor;
import org.jabref.model.database.BibDatabaseContext;
import org.jabref.model.util.FileUpdateMonitor;

import com.airhacks.afterburner.injection.Injector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ParseLatexDialogLargeFontTest extends JavaFxTest {
    private ParseLatexDialogView dialog;

    @Override
    public void start(Stage stage) {
        Localization.setLanguage(Language.ENGLISH);
        CliPreferences preferences = mock(CliPreferences.class, RETURNS_DEEP_STUBS);
        when(preferences.getFilePreferences().getWorkingDirectory()).thenReturn(Path.of(".").toAbsolutePath());
        Injector.setModelOrService(CliPreferences.class, preferences);
        Injector.setModelOrService(DialogService.class, mock(DialogService.class));
        Injector.setModelOrService(TaskExecutor.class, mock(TaskExecutor.class));
        Injector.setModelOrService(FileUpdateMonitor.class, mock(FileUpdateMonitor.class));
        Injector.setModelOrService(NativeDesktop.class, mock(NativeDesktop.class));
        dialog = new ParseLatexDialogView(new BibDatabaseContext());
    }

    @AfterEach
    void tearDown() {
        Injector.forgetAll();
    }

    @Test
    void browseAndSearchButtonsKeepTheirLabelsAtLargeFontSize() {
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
            for (String id : new String[] {"browseButton", "searchButton"}) {
                Button button = (Button) pane.lookup("#" + id);
                assertEquals(button.getText(), ((Text) button.lookup(".text")).getText());
            }
            pane.getScene().getWindow().hide();
        });
    }
}
