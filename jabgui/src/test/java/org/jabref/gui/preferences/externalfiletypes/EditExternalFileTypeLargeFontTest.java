package org.jabref.gui.preferences.externalfiletypes;

import java.util.concurrent.atomic.AtomicReference;

import javafx.collections.FXCollections;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.jabref.gui.DialogService;
import org.jabref.gui.StateManager;
import org.jabref.gui.desktop.os.NativeDesktop;
import org.jabref.gui.preferences.GuiPreferences;
import org.jabref.gui.testutils.JavaFxTest;
import org.jabref.gui.util.BaseDialog;
import org.jabref.logic.l10n.Language;
import org.jabref.logic.l10n.Localization;

import com.airhacks.afterburner.injection.Injector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

class EditExternalFileTypeLargeFontTest extends JavaFxTest {
    private EditExternalFileTypeEntryDialog dialog;

    @Override
    public void start(Stage stage) {
        Localization.setLanguage(Language.ENGLISH);
        Injector.setModelOrService(GuiPreferences.class, mock(GuiPreferences.class, RETURNS_DEEP_STUBS));
        Injector.setModelOrService(StateManager.class, mock(StateManager.class, RETURNS_DEEP_STUBS));
        Injector.setModelOrService(DialogService.class, mock(DialogService.class));
        Injector.setModelOrService(NativeDesktop.class, mock(NativeDesktop.class));
        dialog = new EditExternalFileTypeEntryDialog(new ExternalFileTypeItemViewModel(), "File type",
                FXCollections.observableArrayList());
    }

    @AfterEach
    void tearDown() {
        Injector.forgetAll();
    }

    @Test
    void nameExtensionAndMimeTypeFieldsDoNotOverlapAtLargeFontSize() {
        AtomicReference<Stage> window = new AtomicReference<>();
        interact(() -> {
            var pane = dialog.getDialogPane();
            pane.setStyle("-fx-font-size: 16pt;");
            window.set((Stage) pane.getScene().getWindow());
            window.get().show();
            pane.applyCss();
            pane.layout();
            BaseDialog.fitWindowToContent(pane);
        });
        awaitEvents();
        interact(() -> {
            var pane = dialog.getDialogPane();
            pane.applyCss();
            pane.layout();
            for (String field : new String[] {"name", "extension", "mimeType"}) {
                Label label = pane.lookupAll(".label").stream()
                        .filter(Label.class::isInstance)
                        .map(Label.class::cast)
                        .filter(candidate -> candidate.getText().equals(switch (field) {
                            case "name" -> "Name";
                            case "extension" -> "Extension";
                            default -> "MIME type";
                        }))
                        .findFirst().orElseThrow();
                TextField input = (TextField) pane.lookup("#" + field);
                var labelBounds = label.localToScene(label.getBoundsInLocal());
                var inputBounds = input.localToScene(input.getBoundsInLocal());
                assertFalse(labelBounds.intersects(inputBounds), field + " label " + labelBounds + " overlaps field " + inputBounds);
            }
            window.get().hide();
        });
    }
}
