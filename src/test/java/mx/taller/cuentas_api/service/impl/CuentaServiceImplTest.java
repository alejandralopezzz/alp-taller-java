package mx.taller.cuentas_api.service.impl;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import mx.taller.cuentas_api.exception.CuentaConSaldoException;
import mx.taller.cuentas_api.exception.CuentaNoEncontradaException;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.repository.CuentaRepository;
import mx.taller.cuentas_api.service.NumeroCuentasService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CuentaServiceImplTest {

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private NumeroCuentasService numeroCuentasService;

    @InjectMocks
    private CuentaServiceImpl cuentaService;

    @Test
    @DisplayName("P1: abrir pide número, crea cuenta, la guarda con id 1 y verifica llamadas")
    void deberiaAbrirYGuardarCuenta() {
        when(numeroCuentasService.siguiente()).thenReturn("1000000000");
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(invocation -> {
            Cuenta cuentaGuardada = invocation.getArgument(0);
            cuentaGuardada.setId(1L);
            return cuentaGuardada;
        });

        Cuenta resultado = cuentaService.abrir("Ana López", new BigDecimal("100.00"));

        assertAll(
                () -> assertNotNull(resultado),
                () -> assertEquals(1L, resultado.getId()),
                () -> assertEquals("1000000000", resultado.getNumero()),
                () -> assertEquals("Ana López", resultado.getTitular())
        );
        verify(numeroCuentasService).siguiente();
        verify(cuentaRepository).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("P2: consultar(1L) devuelve la cuenta que da findById")
    void deberiaConsultarCuentaPorId() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        Cuenta resultado = cuentaService.consultar(1L);

        assertSame(cuenta, resultado);
        verify(cuentaRepository).findById(1L);
    }

    @Test
    @DisplayName("P3 (R5): consultar(99L) con findById vacío lanza CuentaNoEncontradaException")
    void deberiaLanzarExcepcionCuandoNoExisteCuentaAlConsultar() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                CuentaNoEncontradaException.class,
                () -> cuentaService.consultar(99L)
        );
        verify(cuentaRepository).findById(99L);
    }

    @Test
    @DisplayName("P4: listar() devuelve las cuentas que da findAll con tamaño 2")
    void deberiaListarTodasLasCuentas() {
        Cuenta cuenta1 = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        cuenta1.setId(1L);
        Cuenta cuenta2 = new Cuenta("1000000001", "Luis Pérez", new BigDecimal("250.00"));
        cuenta2.setId(2L);
        List<Cuenta> cuentas = List.of(cuenta1, cuenta2);

        when(cuentaRepository.findAll()).thenReturn(cuentas);

        List<Cuenta> resultado = cuentaService.listar();

        assertAll(
                () -> assertEquals(2, resultado.size()),
                () -> assertEquals(cuentas, resultado)
        );
        verify(cuentaRepository).findAll();
    }

    @Test
    @DisplayName("P5 (R5): actualizarTitular(99L, ...) de cuenta inexistente lanza CuentaNoEncontradaException y no llama save")
    void deberiaRechazarActualizarTitularCuandoCuentaNoExiste() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                CuentaNoEncontradaException.class,
                () -> cuentaService.actualizarTitular(99L, "Ana María López")
        );
        verify(cuentaRepository).findById(99L);
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("P6: actualizarTitular(1L, \"Ana María López\") cambia el titular de la cuenta y la guarda")
    void deberiaActualizarTitularYGuardarCuenta() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cuenta resultado = cuentaService.actualizarTitular(1L, "Ana María López");

        assertAll(
                () -> assertNotNull(resultado),
                () -> assertEquals(1L, resultado.getId()),
                () -> assertEquals("Ana María López", resultado.getTitular())
        );
        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository).save(cuenta);
    }

    @Test
    @DisplayName("P7 (R5): cerrar(99L) de cuenta inexistente lanza CuentaNoEncontradaException y no llama deleteById")
    void deberiaRechazarCerrarCuandoCuentaNoExiste() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                CuentaNoEncontradaException.class,
                () -> cuentaService.cerrar(99L)
        );
        verify(cuentaRepository).findById(99L);
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("P8: cerrar(1L) de una cuenta con saldo 0.00 la borra")
    void deberiaCerrarCuentaConSaldoCero() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("0.00"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        cuentaService.cerrar(1L);

        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository).deleteById(1L);
    }

    @Test
    @DisplayName("P9 (R6): cerrar(1L) de una cuenta con saldo 100.00 lanza CuentaConSaldoException y no llama deleteById")
    void deberiaRechazarCerrarCuentaConSaldoMayorQueCero() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        assertThrows(
                CuentaConSaldoException.class,
                () -> cuentaService.cerrar(1L)
        );
        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("P10: si deleteById falla con IllegalStateException, la excepción llega a quien llamó")
    void deberiaPropagarExcepcionCuandoRepositorioFallaAlBorrar() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("0.00"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));
        doThrow(new IllegalStateException("Falla al borrar en repositorio"))
                .when(cuentaRepository)
                .deleteById(1L);

        assertThrows(
                IllegalStateException.class,
                () -> cuentaService.cerrar(1L)
        );
        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository).deleteById(1L);
    }
}