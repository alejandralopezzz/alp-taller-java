package mx.taller.cuentas_api.service.impl;

import java.math.BigDecimal;
import java.util.List;
import mx.taller.cuentas_api.exception.CuentaConSaldoException;
import mx.taller.cuentas_api.exception.CuentaNoEncontradaException;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.repository.CuentaRepository;
import mx.taller.cuentas_api.service.CuentaService;
import mx.taller.cuentas_api.service.NumeroCuentasService;
import org.springframework.stereotype.Service;

@Service
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;
    private final NumeroCuentasService numeroCuentasService;

    public CuentaServiceImpl(
            CuentaRepository cuentaRepository,
            NumeroCuentasService numeroCuentasService) {
        this.cuentaRepository = cuentaRepository;
        this.numeroCuentasService = numeroCuentasService;
    }

    @Override
    public Cuenta abrir(String titular, BigDecimal saldoInicial) {
        String numero = numeroCuentasService.siguiente();
        Cuenta cuenta = new Cuenta(numero, titular, saldoInicial);
        return cuentaRepository.save(cuenta);
    }

    @Override
    public Cuenta consultar(Long id) {
        return cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNoEncontradaException(id));
    }

    @Override
    public List<Cuenta> listar() {
        return cuentaRepository.findAll();
    }

    @Override
    public Cuenta actualizarTitular(Long id, String titular) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNoEncontradaException(id));
        cuenta.actualizarTitular(titular);
        return cuentaRepository.save(cuenta);
    }

    @Override
    public void cerrar(Long id) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNoEncontradaException(id));
        if (cuenta.getSaldo() != null && cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0) {
            throw new CuentaConSaldoException("No se puede cerrar una cuenta con saldo mayor que cero");
        }
        cuentaRepository.deleteById(id);
    }
}