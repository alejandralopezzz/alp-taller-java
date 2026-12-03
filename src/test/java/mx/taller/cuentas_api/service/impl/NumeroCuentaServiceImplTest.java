package mx.taller.cuentas_api.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mx.taller.cuentas_api.service.NumeroCuentasService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NumeroCuentaServiceImplTest {

    private NumeroCuentasService service;

    @BeforeEach
    void setUp() {
        service = new NumeroCuentaServiceImpl();
    }

    @Test
    void siguienteDevuelveDiezDigitos() {
        String cuenta = service.siguiente();
        assertTrue(cuenta.matches("\\d{10}"));
    }

    @Test
    void llamadasConsecutivasGeneranNumerosDistintosYConsecutivos() {
        long primera = Long.parseLong(service.siguiente());
        long segunda = Long.parseLong(service.siguiente());
        assertEquals(primera + 1, segunda);
    }
}