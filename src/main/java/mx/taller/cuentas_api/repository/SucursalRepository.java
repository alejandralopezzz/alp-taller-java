package mx.taller.cuentas_api.repository;

import java.util.Optional;
import mx.taller.cuentas_api.model.Sucursal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SucursalRepository extends JpaRepository<Sucursal, Long> {

    Optional<Sucursal> findByClave(String clave);
}