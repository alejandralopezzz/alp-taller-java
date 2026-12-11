package mx.taller.cuentas_api.service;

import java.util.List;
import mx.taller.cuentas_api.model.Sucursal;

public interface SucursalService {

    Sucursal crear(String clave, String nombre, String ciudad);

    List<Sucursal> listar();

    Sucursal buscarPorId(Long id);

    Sucursal actualizar(Long id, String nombre, String ciudad);

    void eliminar(Long id);
}