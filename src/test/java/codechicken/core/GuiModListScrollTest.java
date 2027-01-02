package codechicken.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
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

    @Test
    void convertsDescriptionRectangleToOpenGLScissorCoordinates() {
        assertArrayEquals(
                new int[] { 40, 320, 200, 100 },
                GuiModListScroll.calculateScissor(20, 30, 100, 50, 320, 240, 640, 480));
    }

    @Test
    void roundsFractionalScissorCoordinatesOutwards() {
        assertArrayEquals(
                new int[] { 10, 81, 31, 82 },
                GuiModListScroll.calculateScissor(10, 20, 30, 40, 100, 100, 101, 203));
    }

    @Test
    void keepsEmptyScissorRectanglesEmpty() {
        assertArrayEquals(
                new int[] { 0, 0, 0, 0 },
                GuiModListScroll.calculateScissor(20, 30, 0, 50, 320, 240, 640, 480));
    }
}
