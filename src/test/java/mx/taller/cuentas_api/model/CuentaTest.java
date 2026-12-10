package mx.taller.cuentas_api.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;
import mx.taller.cuentas_api.exception.SaldoInsuficienteException;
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

    @Test
    @DisplayName("abonar de cero o negativo lanza MontoInvalidoException y el saldo no cambia")
    void deberiaRechazarAbonoCeroONegativoSinCambiarSaldo() {
        assertAll(
                () -> assertThrows(
                        MontoInvalidoException.class,
                        () -> cuenta.abonar(BigDecimal.ZERO)
                ),
                () -> assertThrows(
                        MontoInvalidoException.class,
                        () -> cuenta.abonar(new BigDecimal("-10.00"))
                ),
                () -> assertEquals(0, new BigDecimal("100.00").compareTo(cuenta.getSaldo()))
        );
    }

    @Test
    @DisplayName("cargar(30.00) deja el saldo en 70.00")
    void deberiaCargarMontoYActualizarSaldo() {
        cuenta.cargar(new BigDecimal("30.00"));

        assertEquals(0, new BigDecimal("70.00").compareTo(cuenta.getSaldo()));
    }

    @Test
    @DisplayName("cargar de cero o negativo lanza MontoInvalidoException y el saldo no cambia")
    void deberiaRechazarCargoCeroONegativoSinCambiarSaldo() {
        assertAll(
                () -> assertThrows(
                        MontoInvalidoException.class,
                        () -> cuenta.cargar(BigDecimal.ZERO)
                ),
                () -> assertThrows(
                        MontoInvalidoException.class,
                        () -> cuenta.cargar(new BigDecimal("-10.00"))
                ),
                () -> assertEquals(0, new BigDecimal("100.00").compareTo(cuenta.getSaldo()))
        );
    }

    @Test
    @DisplayName("cargar(100.01) con saldo 100.00 lanza SaldoInsuficienteException y el saldo no cambia")
    void deberiaRechazarCargoMayorAlSaldoSinCambiarSaldo() {
        assertAll(
                () -> assertThrows(
                        SaldoInsuficienteException.class,
                        () -> cuenta.cargar(new BigDecimal("100.01"))
                ),
                () -> assertEquals(0, new BigDecimal("100.00").compareTo(cuenta.getSaldo()))
        );
    }

    @Test
    @DisplayName("Ciclo 14: actualizarTitular(\"Ana María López\") cambia el titular")
    void deberiaActualizarTitular() {
        cuenta.actualizarTitular("Ana María López");

        assertEquals("Ana María López", cuenta.getTitular());
    }

    @Test
    @DisplayName("Ciclo 15 (R1): actualizarTitular vacío o nulo lanza DatoInvalidoException y no cambia el titular")
    void deberiaRechazarTitularVacioONuloAlActualizar() {
        assertAll(
                () -> assertThrows(
                        DatoInvalidoException.class,
                        () -> cuenta.actualizarTitular(" ")
                ),
                () -> assertThrows(
                        DatoInvalidoException.class,
                        () -> cuenta.actualizarTitular(null)
                ),
                () -> assertEquals("Ana López", cuenta.getTitular())
        );
    }
}