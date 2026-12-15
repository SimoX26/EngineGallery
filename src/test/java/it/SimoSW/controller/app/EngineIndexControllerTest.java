package it.SimoSW.controller.app;

import it.SimoSW.controller.app.EngineIndexController.DiameterRange;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class EngineIndexControllerTest {

    @Test
    void validatesManualValuesAndPrintRanges() {
        var values = EngineIndexController.parseValues("86,1", "", "", null, "A\r\nB");
        assertEquals(new BigDecimal("86.10"), values.cylinderDiameterMm());
        assertNull(values.engineModel());
        assertNull(values.displacementCc());
        assertEquals("A\nB", values.engineCode());
        assertThrows(IllegalArgumentException.class, () -> EngineIndexController.parseValues("86,123", "", "", "", ""));
        assertThrows(IllegalArgumentException.class, () -> EngineIndexController.parseValues("80", "", "", "0", ""));
        assertThrows(IllegalArgumentException.class, () -> DiameterRange.parse(false, "82", "81"));
        assertEquals(new DiameterRange(new BigDecimal("80.00"), new BigDecimal("80.00")),
                DiameterRange.parse(false, "80", "80.00"));
        assertSame(DiameterRange.ALL, DiameterRange.parse(true, "errato", null));
    }
}
