package mx.taller.cuentas_api.service;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mx.taller.cuentas_api.service.impl.NumeroCuentaServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class NumeroCuentaServiceContextTest {

    private final NumeroCuentasService numeroCuentaService;

    @Autowired
    NumeroCuentaServiceContextTest(NumeroCuentasService numeroCuentaService) {
        this.numeroCuentaService = numeroCuentaService;
    }

    @Test
    void beanExisteYEsImplementacionEsperada() {
        assertNotNull(numeroCuentaService);
        assertInstanceOf(NumeroCuentaServiceImpl.class, numeroCuentaService);
    }

    @Test
    void beanDevuelveNumeroDeDiezDigitos() {
        String cuenta = numeroCuentaService.siguiente();
        assertTrue(cuenta.matches("\\d{10}"));
    }
}