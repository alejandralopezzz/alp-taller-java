package mx.taller.cuentas_api.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import mx.taller.cuentas_api.exception.ClaveDuplicadaException;
import mx.taller.cuentas_api.exception.SucursalNoEncontradaException;
import mx.taller.cuentas_api.model.Sucursal;
import mx.taller.cuentas_api.repository.SucursalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SucursalServiceImplTest {

    @Mock
    private SucursalRepository sucursalRepository;

    @InjectMocks
    private SucursalServiceImpl sucursalService;

    @Test
    void deberiaCrearSucursalCuandoClaveNoExiste() {
        when(sucursalRepository.findByClave("SUC-001")).thenReturn(Optional.empty());
        when(sucursalRepository.save(any(Sucursal.class))).thenAnswer(invocation -> {
            Sucursal s = invocation.getArgument(0);
            s.setId(1L);
            return s;
        });

        Sucursal creada = sucursalService.crear("SUC-001", "Sucursal Centro", "CDMX");

        assertNotNull(creada);
        assertEquals(1L, creada.getId());
        assertEquals("SUC-001", creada.getClave());
        assertEquals("Sucursal Centro", creada.getNombre());
        assertEquals("CDMX", creada.getCiudad());
        verify(sucursalRepository).save(any(Sucursal.class));
    }

    @Test
    void deberiaLanzarExcepcionAlCrearConClaveRepetida() {
        Sucursal existente = new Sucursal("SUC-001", "Sucursal Centro", "CDMX");
        when(sucursalRepository.findByClave("SUC-001")).thenReturn(Optional.of(existente));

        assertThrows(
                ClaveDuplicadaException.class,
                () -> sucursalService.crear("SUC-001", "Otra Sucursal", "Monterrey"));

        verify(sucursalRepository, never()).save(any());
    }

    @Test
    void deberiaBuscarSucursalPorIdCuandoExiste() {
        Sucursal sucursal = new Sucursal("SUC-001", "Sucursal Centro", "CDMX");
        sucursal.setId(1L);
        when(sucursalRepository.findById(1L)).thenReturn(Optional.of(sucursal));

        Sucursal encontrada = sucursalService.buscarPorId(1L);

        assertEquals(1L, encontrada.getId());
        assertEquals("SUC-001", encontrada.getClave());
    }

    @Test
    void deberiaLanzarExcepcionCuandoNoEncuentraSucursalPorId() {
        when(sucursalRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(SucursalNoEncontradaException.class, () -> sucursalService.buscarPorId(99L));
    }
}