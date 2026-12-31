package org.jabref.gui.shared;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.jabref.gui.testutils.JavaFxTest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SharedDatabaseLoginDialogLargeFontTest extends JavaFxTest {
    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
    }

    @Test
    void browseButtonFitsWithoutReadingTheSystemClipboard() throws Exception {
        String markup;
        try (var input = SharedDatabaseLoginDialogLargeFontTest.class
                .getResourceAsStream("/org/jabref/gui/shared/SharedDatabaseLoginDialog.fxml")) {
            markup = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
        markup = markup.replaceAll(" fx:controller=\"[^\"]+\"", "")
                       .replaceAll(" onAction=\"#[^\"]+\"", "")
                       .replaceAll("%([^\"]+)\"", "$1\"");
        String layoutMarkup = markup;

        interact(() -> {
            FXMLLoader loader = new FXMLLoader();
            Parent root;
            try {
                root = loader.load(new ByteArrayInputStream(layoutMarkup.getBytes(StandardCharsets.UTF_8)));
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
            root.setStyle("-fx-font-size: 16pt;");
            stage.setScene(new javafx.scene.Scene(root));
            stage.sizeToScene();
            stage.show();
            root.applyCss();
            root.layout();

            Button browseButton = root.lookupAll(".button").stream()
                    .filter(Button.class::isInstance)
                    .map(Button.class::cast)
                    .filter(button -> "Browse".equals(button.getText()))
                    .findFirst().orElseThrow();
            Text text = (Text) browseButton.lookup(".text");
            assertEquals("Browse", text.getText());
            assertTrue(browseButton.getWidth() >= text.getLayoutBounds().getWidth(),
                    "Browse button is narrower than its label");
            stage.hide();
        });
    }
}
