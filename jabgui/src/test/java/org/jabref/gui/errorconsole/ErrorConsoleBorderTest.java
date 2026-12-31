package org.jabref.gui.errorconsole;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.DialogPane;
import javafx.stage.Stage;

import org.jabref.gui.testutils.JavaFxTest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ErrorConsoleBorderTest extends JavaFxTest {
    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
    }

    @Test
    void eventLogDialogHasACompleteBorderAtBothSizes() throws Exception {
        String markup;
        try (var input = ErrorConsoleBorderTest.class.getResourceAsStream("/org/jabref/gui/errorconsole/ErrorConsole.fxml")) {
            markup = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
        String layoutMarkup = markup.replaceAll(" fx:controller=\"[^\"]+\"", "")
                                    .replaceAll(" onKeyPressed=\"#[^\"]+\"", "")
                                    .replaceAll("%([^\"]+)\"", "$1\"");

        interact(() -> {
            FXMLLoader loader = new FXMLLoader();
            DialogPane pane;
            try {
                pane = loader.load(new ByteArrayInputStream(layoutMarkup.getBytes(StandardCharsets.UTF_8)));
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
            Scene scene = new Scene(pane);
            scene.getStylesheets().add(ErrorConsoleBorderTest.class
                    .getResource("/org/jabref/gui/theme/internal/jabref-base.css").toExternalForm());
            scene.getStylesheets().add(ErrorConsoleBorderTest.class
                    .getResource("/org/jabref/gui/theme/themes.jabref.org/jabref-theme.css").toExternalForm());
            stage.setScene(scene);
            stage.show();
            pane.applyCss();
            for (int fontSize : new int[] {9, 16}) {
                pane.setStyle("-fx-font-size: " + fontSize + "pt;");
                pane.applyCss();
                pane.layout();
                assertTrue(pane.getStyleClass().contains("bordered"));
                assertEquals(1.0, pane.getBorder().getStrokes().getFirst().getWidths().getBottom(), 0.01);
            }
            stage.hide();
        });
    }
}
