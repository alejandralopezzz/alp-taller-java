package mx.taller.cuentas_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;
import mx.taller.cuentas_api.exception.SaldoInsuficienteException;

@Entity
@Table(name = "cuentas")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String numero;

    private String titular;

    @Column(precision = 15, scale = 2)
    private BigDecimal saldo;

    @Enumerated(EnumType.STRING)
    private EstatusCuenta estatus;

    public Cuenta(String numero, String titular, BigDecimal saldoInicial) {
        if (titular == null || titular.isBlank()) {
            throw new DatoInvalidoException("El titular es obligatorio");
        }
        if (saldoInicial == null || saldoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new MontoInvalidoException("El saldo inicial no puede ser negativo");
        }
        this.numero = numero;
        this.titular = titular;
        this.saldo = saldoInicial;
        this.estatus = EstatusCuenta.ACTIVA;
    }

    public Cuenta(String numero, String titular, BigDecimal saldo, EstatusCuenta estatus) {
        this.numero = numero;
        this.titular = titular;
        this.saldo = saldo;
        this.estatus = estatus;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = titular;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public EstatusCuenta getEstatus() {
        return estatus;
    }

    public void setEstatus(EstatusCuenta estatus) {
        this.estatus = estatus;
    }

    public void actualizarTitular(String titular) {
        if (titular == null || titular.isBlank()) {
            throw new DatoInvalidoException("El titular es obligatorio");
        }
        this.titular = titular;
    }

    public void abonar(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new MontoInvalidoException("El monto a abonar debe ser mayor que cero");
        }
        this.saldo = this.saldo.add(monto);
    }

    public void cargar(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new MontoInvalidoException("El monto a cargar debe ser mayor que cero");
        }
        if (this.saldo.compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente para realizar el cargo");
        }
        this.saldo = this.saldo.subtract(monto);
    }

    public void bloquear() {
        this.estatus = EstatusCuenta.BLOQUEADA;
    }

    public void desbloquear() {
        this.estatus = EstatusCuenta.ACTIVA;
    }

    public void cerrar() {
        this.estatus = EstatusCuenta.CERRADA;
    }
}