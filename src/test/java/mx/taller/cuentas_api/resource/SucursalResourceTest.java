package mx.taller.cuentas_api.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.ws.rs.core.Response;
import java.net.URI;
import mx.taller.cuentas_api.dto.SucursalRequestDto;
import mx.taller.cuentas_api.exception.ClaveDuplicadaException;
import mx.taller.cuentas_api.exception.SucursalNoEncontradaException;
import mx.taller.cuentas_api.model.Sucursal;
import mx.taller.cuentas_api.resources.SucursalResource;
import mx.taller.cuentas_api.service.SucursalService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SucursalResourceTest {

    @Mock
    private SucursalService sucursalService;

    @InjectMocks
    private SucursalResource sucursalResource;

    @Test
    @DisplayName("crear responde 201 con Location /sucursales/1 y devuelve la sucursal")
    void crearResponde201ConLocation() {
        SucursalRequestDto request = new SucursalRequestDto();
        request.setClave("SUC-001");
        request.setNombre("Sucursal Centro");
        request.setCiudad("CDMX");

        Sucursal guardada = new Sucursal("SUC-001", "Sucursal Centro", "CDMX");
        guardada.setId(1L);
        when(sucursalService.crear("SUC-001", "Sucursal Centro", "CDMX")).thenReturn(guardada);

        Response response = sucursalResource.crear(request);

        assertEquals(201, response.getStatus());
        assertEquals(URI.create("/sucursales/1"), response.getLocation());
        assertSame(guardada, response.getEntity());
        verify(sucursalService).crear("SUC-001", "Sucursal Centro", "CDMX");
    }

    @Test
    @DisplayName("crear con clave duplicada deja pasar ClaveDuplicadaException")
    void crearConClaveRepetidaLanzaExcepcion() {
        SucursalRequestDto request = new SucursalRequestDto();
        request.setClave("SUC-001");
        request.setNombre("Sucursal Repetida");
        request.setCiudad("Monterrey");

        when(sucursalService.crear("SUC-001", "Sucursal Repetida", "Monterrey"))
                .thenThrow(new ClaveDuplicadaException("SUC-001"));

        assertThrows(ClaveDuplicadaException.class, () -> sucursalResource.crear(request));
    }

    @Test
    @DisplayName("consultar id inexistente deja pasar SucursalNoEncontradaException")
    void consultarInexistenteLanzaExcepcion() {
        when(sucursalService.buscarPorId(99L)).thenThrow(new SucursalNoEncontradaException(99L));

        assertThrows(SucursalNoEncontradaException.class, () -> sucursalResource.consultar(99L));
    }
}