package cl.duoc.fotolumen.model;

import java.time.LocalDate;

/**
 * Reserva especializada en fotografia comercial de productos para catalogo o e-commerce.
 */
public class Producto extends ReservaFoto {
    private static final int COSTO_POR_PRODUCTO = 5000;
    private static final int COSTO_FONDO_PERSONALIZADO = 20000;

    private int cantidadProductos;
    private boolean fondoPersonalizado;

    public Producto() {
    }

    public Producto(String codigo, Cliente cliente, LocalDate fechaSesion, int valorBase, String estado,
                    int cantidadProductos, boolean fondoPersonalizado) {
        super(codigo, cliente, fechaSesion, valorBase, estado);
        setCantidadProductos(cantidadProductos);
        this.fondoPersonalizado = fondoPersonalizado;
    }

    public int getCantidadProductos() {
        return cantidadProductos;
    }

    public void setCantidadProductos(int cantidadProductos) {
        if (cantidadProductos < 1 || cantidadProductos > 100) {
            throw new IllegalArgumentException("La cantidad de productos debe estar entre 1 y 100.");
        }
        this.cantidadProductos = cantidadProductos;
    }

    public boolean isFondoPersonalizado() {
        return fondoPersonalizado;
    }

    public void setFondoPersonalizado(boolean fondoPersonalizado) {
        this.fondoPersonalizado = fondoPersonalizado;
    }

    @Override
    public int calcularTotal() {
        int recargoProductos = cantidadProductos * COSTO_POR_PRODUCTO;
        int recargoFondo = fondoPersonalizado ? COSTO_FONDO_PERSONALIZADO : 0;
        return getValorBase() + recargoProductos + recargoFondo;
    }

    @Override
    public String getTipoServicio() {
        return "PRODUCTO";
    }

    @Override
    public String obtenerResumen() {
        return super.obtenerResumen() + String.format(" | Productos: %d | Fondo pers.: %s",
                cantidadProductos, fondoPersonalizado ? "Si" : "No");
    }
}