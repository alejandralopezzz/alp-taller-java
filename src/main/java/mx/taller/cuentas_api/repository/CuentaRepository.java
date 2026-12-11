package mx.taller.cuentas_api.repository;

import java.util.List;
import java.util.Optional;
import mx.taller.cuentas_api.model.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    Optional<Cuenta> findByNumero(String numero);

    List<Cuenta> findByTitularContainingIgnoreCase(String titular);
}