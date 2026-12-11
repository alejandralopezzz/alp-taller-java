package mx.taller.cuentas_api.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.net.URI;
import mx.taller.cuentas_api.dto.CuentaRequestDto;
import mx.taller.cuentas_api.exception.CuentaNoEncontradaException;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.resources.CuentaResource;
import mx.taller.cuentas_api.service.CuentaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CuentaResourceTest {

    @Mock
    private CuentaService cuentaService;

    @InjectMocks
    private CuentaResource cuentaResource;

    @Test
    @DisplayName("consultar responde 200 con la cuenta que devuelve el servicio")
    void consultarResponde200ConLaCuenta() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        cuenta.setId(1L);
        when(cuentaService.consultar(1L)).thenReturn(cuenta);

        Response response = cuentaResource.consultar(1L);

        assertEquals(200, response.getStatus());
        assertSame(cuenta, response.getEntity());
    }

    @Test
    @DisplayName("consultar una cuenta inexistente deja pasar la excepción")
    void consultarInexistenteLanzaLaExcepcion() {
        when(cuentaService.consultar(99L)).thenThrow(new CuentaNoEncontradaException(99L));

        assertThrows(CuentaNoEncontradaException.class, () -> cuentaResource.consultar(99L));
    }

    @Test
    @DisplayName("abrir responde 201 con Location /cuentas/1 y llama al servicio")
    void abrirResponde201ConLocationYInvocaServicio() {
        BigDecimal saldoInicial = new BigDecimal("100.00");
        CuentaRequestDto request = new CuentaRequestDto();
        request.setTitular("Ana López");
        request.setSaldoInicial(saldoInicial);

        Cuenta cuentaGuardada = new Cuenta("1000000000", "Ana López", saldoInicial);
        cuentaGuardada.setId(1L);
        when(cuentaService.abrir("Ana López", saldoInicial)).thenReturn(cuentaGuardada);

        Response response = cuentaResource.abrir(request);

        assertEquals(201, response.getStatus());
        assertEquals(URI.create("/cuentas/1"), response.getLocation());
        verify(cuentaService).abrir("Ana López", saldoInicial);
    }

    @Test
    @DisplayName("cerrar responde 204 y llama a cerrar del servicio con el id")
    void cerrarResponde204YInvocaServicio() {
        Response response = cuentaResource.cerrar(1L);

        assertEquals(204, response.getStatus());
        verify(cuentaService).cerrar(1L);
    }
}