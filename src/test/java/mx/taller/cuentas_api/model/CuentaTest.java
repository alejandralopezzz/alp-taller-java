package mx.taller.cuentas_api.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CuentaTest {

    private Cuenta cuenta;

    @BeforeEach
    void setUp() {
        cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("Una cuenta nueva guarda número, titular y saldo inicial, y su id es null")
    void deberiaCrearCuentaConDatosInicialesYIdNull() {
        assertAll(
                () -> assertNull(cuenta.getId()),
                () -> assertEquals("1000000000", cuenta.getNumero()),
                () -> assertEquals("Ana López", cuenta.getTitular()),
                () -> assertEquals(0, new BigDecimal("100.00").compareTo(cuenta.getSaldo()))
        );
    }

    @Test
    @DisplayName("Titular vacío o nulo lanza DatoInvalidoException")
    void deberiaLanzarExcepcionCuandoTitularEsVacioONulo() {
        assertAll(
                () -> assertThrows(
                        DatoInvalidoException.class,
                        () -> new Cuenta("1000000000", " ", new BigDecimal("100.00"))
                ),
                () -> assertThrows(
                        DatoInvalidoException.class,
                        () -> new Cuenta("1000000000", null, new BigDecimal("100.00"))
                )
        );
    }

    @Test
    @DisplayName("Saldo inicial negativo lanza MontoInvalidoException")
    void deberiaLanzarExcepcionCuandoSaldoInicialEsNegativo() {
        assertThrows(
                MontoInvalidoException.class,
                () -> new Cuenta("1000000000", "Ana López", new BigDecimal("-0.01"))
        );
    }

    @Test
    @DisplayName("abonar(50.00) deja el saldo en 150.00")
    void deberiaAbonarMontoYActualizarSaldo() {
        cuenta.abonar(new BigDecimal("50.00"));

        assertEquals(0, new BigDecimal("150.00").compareTo(cuenta.getSaldo()));
    }
}