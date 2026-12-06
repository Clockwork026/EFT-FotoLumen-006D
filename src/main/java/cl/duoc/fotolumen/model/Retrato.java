package cl.duoc.fotolumen.model;

import java.time.LocalDate;

/**
 * Reserva especializada en sesiones de retrato (individual, familiar o corporativo).
 */
public class Retrato extends ReservaFoto {
    private static final int COSTO_PERSONA_EXTRA = 15000;
    private static final int COSTO_MAQUILLAJE = 25000;

    private int cantidadPersonas;
    private boolean incluyeMaquillaje;

    public Retrato() {
    }

    public Retrato(String codigo, Cliente cliente, LocalDate fechaSesion, int valorBase, String estado,
                   int cantidadPersonas, boolean incluyeMaquillaje) {
        super(codigo, cliente, fechaSesion, valorBase, estado);
        setCantidadPersonas(cantidadPersonas);
        this.incluyeMaquillaje = incluyeMaquillaje;
    }

    public int getCantidadPersonas() {
        return cantidadPersonas;
    }

    public void setCantidadPersonas(int cantidadPersonas) {
        if (cantidadPersonas < 1 || cantidadPersonas > 15) {
            throw new IllegalArgumentException("La cantidad de personas en un retrato debe estar entre 1 y 15.");
        }
        this.cantidadPersonas = cantidadPersonas;
    }

    public boolean isIncluyeMaquillaje() {
        return incluyeMaquillaje;
    }

    public void setIncluyeMaquillaje(boolean incluyeMaquillaje) {
        this.incluyeMaquillaje = incluyeMaquillaje;
    }

    @Override
    public int calcularTotal() {
        int personasExtra = Math.max(0, cantidadPersonas - 1);
        int recargoPersonas = personasExtra * COSTO_PERSONA_EXTRA;
        int recargoMaquillaje = incluyeMaquillaje ? COSTO_MAQUILLAJE : 0;
        return getValorBase() + recargoPersonas + recargoMaquillaje;
    }

    @Override
    public String getTipoServicio() {
        return "RETRATO";
    }

    @Override
    public String obtenerResumen() {
        return super.obtenerResumen() + String.format(" | Personas: %d | Maquillaje: %s",
                cantidadPersonas, incluyeMaquillaje ? "Si" : "No");
    }
}