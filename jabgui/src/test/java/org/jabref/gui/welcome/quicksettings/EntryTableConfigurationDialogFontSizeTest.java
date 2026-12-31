package org.jabref.gui.welcome.quicksettings;

import javafx.scene.control.Label;

import org.jabref.gui.preferences.GuiPreferences;
import org.jabref.logic.l10n.Language;
import org.jabref.logic.l10n.Localization;

import org.junit.jupiter.api.Test;

import static org.jabref.gui.testutils.JavaFxExtension.invokeAndWait;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

class EntryTableConfigurationDialogFontSizeTest {
    @Test
    void explanatoryCopyUsesWrappingBodyAtLargeFonts() {
        invokeAndWait(() -> {
            Localization.setLanguage(Language.ENGLISH);
            EntryTableConfigurationDialog dialog = new EntryTableConfigurationDialog(
                    mock(GuiPreferences.class, RETURNS_DEEP_STUBS));

            assertNull(dialog.getHeaderText());
            Label explanation = (Label) dialog.getDialogPane().lookup(".label");
            assertTrue(explanation.isWrapText());
        });
    }
}
