package cl.duoc.fotolumen.model;

import java.time.LocalDate;

/**
 * Clase base abstracta para todas las reservas fotograficas de FotoLumen.
 * Implemente un Resumible y defini el calculo polimorfico del monto total.
 */
public abstract class ReservaFoto implements Resumible {
    private String codigo;
    private Cliente cliente;
    private LocalDate fechaSesion;
    private int valorBase;
    private String estado;

    public ReservaFoto() {
    }

    public ReservaFoto(String codigo, Cliente cliente, LocalDate fechaSesion, int valorBase, String estado) {
        setCodigo(codigo);
        setCliente(cliente);
        setFechaSesion(fechaSesion);
        setValorBase(valorBase);
        setEstado(estado);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("^RES-\\d{4}$")) {
            throw new IllegalArgumentException("El codigo de reserva debe tener el formato RES-0001.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("La reserva debe estar asociada a un cliente valido.");
        }
        this.cliente = cliente;
    }

    public LocalDate getFechaSesion() {
        return fechaSesion;
    }

    public void setFechaSesion(LocalDate fechaSesion) {
        if (fechaSesion == null) {
            throw new IllegalArgumentException("La fecha de sesion es obligatoria.");
        }
        this.fechaSesion = fechaSesion;
    }

    public int getValorBase() {
        return valorBase;
    }

    public void setValorBase(int valorBase) {
        if (valorBase <= 0) {
            throw new IllegalArgumentException("El valor base debe ser mayor a cero.");
        }
        this.valorBase = valorBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado de la reserva es obligatorio.");
        }
        String estadoNormalizado = estado.trim().toUpperCase();
        if (!estadoNormalizado.equals("PENDIENTE")
                && !estadoNormalizado.equals("CONFIRMADA")
                && !estadoNormalizado.equals("COMPLETADA")
                && !estadoNormalizado.equals("CANCELADA")) {
            throw new IllegalArgumentException("Estado invalido. Debe ser PENDIENTE, CONFIRMADA, COMPLETADA o CANCELADA.");
        }
        this.estado = estadoNormalizado;
    }

    /**
     * Metodo de polimorfismo que cada subclase implementa segun sus reglas de tarifa.
     */
    public abstract int calcularTotal();

    /**
     * Identificador del tipo de servicio para persistencia relacional y tablas.
     */
    public abstract String getTipoServicio();

    @Override
    public String obtenerResumen() {
        return String.format("[%s] %s | Cliente: %s | Fecha: %s | Total: $%d (%s)",
                codigo, getTipoServicio(), cliente.getNombre(), fechaSesion, calcularTotal(), estado);
    }
}