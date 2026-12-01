package cl.gamerzone.backend.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RutValidatorTest {

    @Test
    void debeValidarRutsChilenosCorrectos() {
        assertTrue(RutValidator.esValido("18.765.432-7"));
        assertTrue(RutValidator.esValido("11.111.111-1"));
        assertTrue(RutValidator.esValido("12345678-5"));
    }

    @Test
    void debeRechazarRutsInvalidos() {
        assertFalse(RutValidator.esValido(null));
        assertFalse(RutValidator.esValido(""));
        assertFalse(RutValidator.esValido("12345"));
        assertFalse(RutValidator.esValido("18.765.432-9"));
    }

    @Test
    void debeFormatearYNormalizarRut() {
        assertEquals("18.765.432-1", RutValidator.formatear("187654321"));
        assertEquals("187654321", RutValidator.normalizar("18.765.432-1"));
    }
}
