package codechicken.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GuiModListScrollTest {

    @Test
    void reservesSpaceForVisibleLogoAndMetadata() {
        assertEquals(162, GuiModListScroll.calculateDescriptionY(true, true, false));
        assertEquals(172, GuiModListScroll.calculateDescriptionY(true, true, true));
    }

    @Test
    void keepsDescriptionBelowMetadataWithoutLogo() {
        assertEquals(97, GuiModListScroll.calculateDescriptionY(false, true, false));
        assertEquals(87, GuiModListScroll.calculateDescriptionY(false, false, false));
    }
}
