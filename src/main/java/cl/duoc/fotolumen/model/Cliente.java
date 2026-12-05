package cl.duoc.fotolumen.model;

/**
 * Representa a un cliente del estudio fotografico FotoLumen.
 * Nombre y correo obligatorios.
 */
public class Cliente {
    private String codigo;
    private String nombre;
    private String correo;

    public Cliente() {
    }

    public Cliente(String codigo, String nombre, String correo) {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("^ENT-\\d{4}$")) {
            throw new IllegalArgumentException("El codigo de cliente debe tener el formato ENT-0001.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("El correo del cliente debe tener un formato valido (ejemplo@dominio.cl).");
        }
        this.correo = correo.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}