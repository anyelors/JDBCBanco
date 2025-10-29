package modelo;

import java.time.LocalDate;
import java.util.Objects;

public class Cuenta {

    private long id;
    private String iban;
    private float saldo;
    private float interes;
    private Cliente cliente;
    private LocalDate fecha;

    public Cuenta(long id, Cliente cliente, String iban, LocalDate fecha, float interes, float saldo) {
        this.cliente = cliente;
        this.iban = iban;
        this.fecha = fecha;
        this.id = id;
        this.interes = interes;
        this.saldo = saldo;
    }

    public Cuenta(Cliente cliente, String iban, LocalDate fecha) {
        this.cliente = cliente;
        this.iban = iban;
        this.fecha = fecha;
        this.interes = 0.5f;    // interes inicial
        this.saldo = 0.0f;      // saldo inicial
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getIban() {
        return iban;
    }

    public void setIban(String iban) {
        this.iban = iban;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public long getId() {
        return id;
    }

    public void setId( long id ) {
        this.id = id;
    }

    public float getInteres() {
        return interes;
    }

    public float getSaldo() {
        return saldo;
    }

    public void ingresar( float cantidad ) {
        this.saldo += cantidad;
    }

    public void retirar( float cantidad) {
        this.saldo -= cantidad;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Cuenta cuenta)) return false;
        return id == cuenta.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Cuenta{" +
                "id=" + id +
                ", iban='" + iban + '\'' +
                ", saldo=" + saldo +
                ", interes=" + interes +
                ", fecha=" + fecha +
                '}';
    }
}
