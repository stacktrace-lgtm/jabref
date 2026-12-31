package org.jabref.gui;

import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import org.jabref.gui.testutils.JavaFxTest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JabRefDialogServiceFontSizeTest extends JavaFxTest {
    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
    }

    @Test
    void sharedMessageAreaKeepsItsBorderAtDefaultAndLargeFontSizes() {
        interact(() -> {
            TextArea area = JabRefDialogService.createMessageArea("A wrapped shared dialog message.", false);
            area.setPrefSize(420, 120);
            StackPane root = new StackPane(area);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(JabRefDialogServiceFontSizeTest.class
                    .getResource("/org/jabref/gui/theme/internal/jabref-base.css").toExternalForm());
            scene.getStylesheets().add(JabRefDialogServiceFontSizeTest.class
                    .getResource("/org/jabref/gui/theme/themes.jabref.org/jabref-theme.css").toExternalForm());
            stage.setScene(scene);
            stage.show();

            for (int fontSize : new int[] {9, 16}) {
                root.setStyle("-fx-font-size: " + fontSize + "pt;");
                root.applyCss();
                root.layout();
                assertTrue(area.getStyleClass().contains("dialog-message-area"));
                assertEquals(1.0, area.getBorder().getStrokes().getFirst().getWidths().getTop(), 0.01);
                assertEquals(1.0, area.getBorder().getStrokes().getFirst().getWidths().getBottom(), 0.01);
            }
            stage.hide();
        });
    }
}
