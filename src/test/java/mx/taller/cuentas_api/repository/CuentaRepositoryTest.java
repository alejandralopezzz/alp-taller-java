package mx.taller.cuentas_api.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Optional;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.model.EstatusCuenta;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest
class CuentaRepositoryTest {

    private final CuentaRepository cuentaRepository;
    private final TestEntityManager entityManager;

    @Autowired
    CuentaRepositoryTest(CuentaRepository cuentaRepository, TestEntityManager entityManager) {
        this.cuentaRepository = cuentaRepository;
        this.entityManager = entityManager;
    }

    @Test
    void deberiaGuardarCuentaYGenerarId() {
        Cuenta cuenta = new Cuenta("1000000001", "Ana López", new BigDecimal("500.00"), EstatusCuenta.ACTIVA);

        Cuenta guardada = cuentaRepository.save(cuenta);

        assertNotNull(guardada.getId());
    }

    @Test
    void deberiaBuscarCuentaPorIdDespuesDeFlushYClear() {
        Cuenta cuenta = new Cuenta("1000000001", "Ana López", new BigDecimal("500.00"), EstatusCuenta.ACTIVA);
        Cuenta guardada = cuentaRepository.save(cuenta);

        entityManager.flush();
        entityManager.clear();

        Optional<Cuenta> encontrada = cuentaRepository.findById(guardada.getId());
        assertTrue(encontrada.isPresent());
        assertEquals("1000000001", encontrada.get().getNumero());
        assertEquals("Ana López", encontrada.get().getTitular());
        assertEquals(0, new BigDecimal("500.00").compareTo(encontrada.get().getSaldo()));
        assertEquals(EstatusCuenta.ACTIVA, encontrada.get().getEstatus());
    }

    @Test
    void deberiaBuscarPorNumeroExistenteYDevolverVacioSiNoExiste() {
        Cuenta cuenta = new Cuenta("1000000001", "Ana López", new BigDecimal("500.00"), EstatusCuenta.ACTIVA);
        cuentaRepository.save(cuenta);

        entityManager.flush();
        entityManager.clear();

        Optional<Cuenta> encontrada = cuentaRepository.findByNumero("1000000001");
        Optional<Cuenta> noEncontrada = cuentaRepository.findByNumero("9999999999");

        assertTrue(encontrada.isPresent());
        assertEquals("Ana López", encontrada.get().getTitular());
        assertTrue(noEncontrada.isEmpty());
        assertFalse(noEncontrada.isPresent());
    }

    @Test
    void deberiaEliminarCuentaPorIdDespuesDeFlushYClear() {
        Cuenta cuenta = new Cuenta("1000000001", "Ana López", new BigDecimal("500.00"), EstatusCuenta.ACTIVA);
        Cuenta guardada = cuentaRepository.save(cuenta);
        entityManager.flush();

        cuentaRepository.deleteById(guardada.getId());
        entityManager.flush();
        entityManager.clear();

        assertTrue(cuentaRepository.findById(guardada.getId()).isEmpty());
    }
}