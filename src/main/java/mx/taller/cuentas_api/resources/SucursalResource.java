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
import mx.taller.cuentas_api.dto.SucursalRequestDto;
import mx.taller.cuentas_api.model.Sucursal;
import mx.taller.cuentas_api.service.SucursalService;
import org.springframework.stereotype.Component;

@Component
@Path("/sucursales")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SucursalResource {

    private final SucursalService sucursalService;

    public SucursalResource(SucursalService sucursalService) {
        this.sucursalService = sucursalService;
    }

    @GET
    public Response listar() {
        List<Sucursal> sucursales = sucursalService.listar();
        return Response.ok(sucursales).build();
    }

    @GET
    @Path("/{id}")
    public Response consultar(@PathParam("id") Long id) {
        Sucursal sucursal = sucursalService.buscarPorId(id);
        return Response.ok(sucursal).build();
    }

    @POST
    public Response crear(SucursalRequestDto request) {
        Sucursal creada = sucursalService.crear(
                request.getClave(),
                request.getNombre(),
                request.getCiudad());
        URI location = URI.create("/sucursales/" + creada.getId());
        return Response.created(location).entity(creada).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, SucursalRequestDto request) {
        Sucursal actualizada = sucursalService.actualizar(
                id,
                request.getNombre(),
                request.getCiudad());
        return Response.ok(actualizada).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") Long id) {
        sucursalService.eliminar(id);
        return Response.noContent().build();
    }
}