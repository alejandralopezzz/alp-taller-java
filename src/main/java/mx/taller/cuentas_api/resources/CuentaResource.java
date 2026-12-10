package mx.taller.cuentas_api.resources;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import mx.taller.cuentas_api.dto.CuentaRequestDto;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.service.CuentaService;
import org.springframework.stereotype.Component;

@Component
@Path("/cuentas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CuentaResource {

    private final CuentaService cuentaService;

    public CuentaResource(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @GET
    public List<Cuenta> listar() {
        return cuentaService.listar();
    }

    @GET
    @Path("/{id}")
    public Response consultar(@PathParam("id") Long id) {
        return Response.ok(cuentaService.consultar(id)).build();
    }

    @POST
    public Response abrir(CuentaRequestDto request) {
        Cuenta cuentaCreada = cuentaService.abrir(request.getTitular(), request.getSaldoInicial());
        URI location = URI.create("/cuentas/" + cuentaCreada.getId());
        return Response.created(location).entity(cuentaCreada).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizarTitular(@PathParam("id") Long id, CuentaRequestDto request) {
        Cuenta cuentaActualizada = cuentaService.actualizarTitular(id, request.getTitular());
        return Response.ok(cuentaActualizada).build();
    }

    @DELETE
    @Path("/{id}")
    public Response cerrar(@PathParam("id") Long id) {
        cuentaService.cerrar(id);
        return Response.noContent().build();
    }
}