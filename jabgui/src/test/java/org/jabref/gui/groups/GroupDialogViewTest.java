package org.jabref.gui.groups;

import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.jabref.gui.DialogService;
import org.jabref.gui.StateManager;
import org.jabref.gui.desktop.os.NativeDesktop;
import org.jabref.gui.preferences.GuiPreferences;
import org.jabref.gui.testutils.JavaFxTest;
import org.jabref.logic.l10n.Language;
import org.jabref.logic.l10n.Localization;
import org.jabref.model.database.BibDatabaseContext;
import org.jabref.model.groups.GroupHierarchyType;
import org.jabref.model.util.FileUpdateMonitor;

import com.airhacks.afterburner.injection.Injector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GroupDialogViewTest extends JavaFxTest {
    private GroupDialogView dialog;

    @Override
    public void start(Stage stage) {
        Localization.setLanguage(Language.ENGLISH);
        GuiPreferences preferences = mock(GuiPreferences.class, RETURNS_DEEP_STUBS);
        when(preferences.getGroupsPreferences().getDefaultHierarchicalContext()).thenReturn(GroupHierarchyType.INDEPENDENT);
        Injector.setModelOrService(GuiPreferences.class, preferences);
        Injector.setModelOrService(StateManager.class, mock(StateManager.class, RETURNS_DEEP_STUBS));
        Injector.setModelOrService(FileUpdateMonitor.class, mock(FileUpdateMonitor.class));
        Injector.setModelOrService(DialogService.class, mock(DialogService.class));
        Injector.setModelOrService(NativeDesktop.class, mock(NativeDesktop.class));
        dialog = new GroupDialogView(new BibDatabaseContext(), null, null, GroupDialogHeader.GROUP);
    }

    @AfterEach
    void tearDown() {
        Injector.forgetAll();
    }

    @Test
    void hierarchicalContextLabelFitsAtLargeFontSize() {
        interact(() -> {
            dialog.getDialogPane().setStyle("-fx-font-size: 16pt;");
            Stage window = (Stage) dialog.getDialogPane().getScene().getWindow();
            window.show();
            dialog.getDialogPane().applyCss();
            dialog.getDialogPane().autosize();
            dialog.getDialogPane().layout();
        });
        awaitEvents();
        interact(() -> {
            Label label = dialog.getDialogPane().lookupAll(".label").stream()
                                .filter(Label.class::isInstance)
                                .map(Label.class::cast)
                                .filter(candidate -> "Hierarchical context".equals(candidate.getText()))
                                .findFirst().orElseThrow();
            assertEquals(label.getText(), ((Text) label.lookup(".text")).getText());
            dialog.getDialogPane().lookupAll(".radio-button").stream()
                  .filter(Labeled.class::isInstance)
                  .map(Labeled.class::cast)
                  .forEach(radioButton -> assertFalse(
                          ((Text) radioButton.lookup(".text")).getText().endsWith("..."),
                          "Truncated group option: " + radioButton.getText()));
            dialog.getDialogPane().getScene().getWindow().hide();
        });
    }
}
