package cl.duoc.fotolumen.repository;

import cl.duoc.fotolumen.dao.ReservaFotoDAO;
import cl.duoc.fotolumen.model.ReservaFoto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repositorio de reservas fotograficas que gestiona reglas de negocio,
 * filtros, calculos polimorficos y persistencia mediante ReservaFotoDAO.
 */
public class ReservaFotoRepository {

    private final ReservaFotoDAO reservaFotoDAO;
    private final List<ReservaFoto> reservas;

    public ReservaFotoRepository() {
        this.reservaFotoDAO = new ReservaFotoDAO();
        this.reservas = new ArrayList<>();
        recargarDesdeBD();
    }

    public void recargarDesdeBD() {
        reservas.clear();
        reservas.addAll(reservaFotoDAO.listarTodas());
    }

    public List<ReservaFoto> obtenerTodas() {
        return Collections.unmodifiableList(reservas);
    }

    public Optional<ReservaFoto> buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return Optional.empty();
        }
        String codigoNormalizado = codigo.trim().toUpperCase();
        return reservas.stream()
                .filter(r -> r.getCodigo().equalsIgnoreCase(codigoNormalizado))
                .findFirst();
    }

    public void registrar(ReservaFoto reserva) {
        if (reserva == null) {
            throw new IllegalArgumentException("La reserva no puede ser nula.");
        }
        if (buscarPorCodigo(reserva.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe una reserva registrada con el codigo " + reserva.getCodigo() + ".");
        }
        validarDisponibilidadClienteFecha(reserva.getCliente().getCodigo(), reserva.getFechaSesion(), null);

        reservaFotoDAO.insertar(reserva);
        reservas.add(reserva);
    }

    public void actualizar(ReservaFoto reservaActualizada) {
        if (reservaActualizada == null) {
            throw new IllegalArgumentException("La reserva no puede ser nula.");
        }
        ReservaFoto existente = buscarPorCodigo(reservaActualizada.getCodigo())
                .orElseThrow(() -> new IllegalArgumentException("No existe una reserva con codigo " + reservaActualizada.getCodigo() + "."));

        if ("FINALIZADA".equalsIgnoreCase(existente.getEstado())) {
            throw new IllegalArgumentException("No se puede modificar una reserva en estado FINALIZADA.");
        }

        validarDisponibilidadClienteFecha(
                reservaActualizada.getCliente().getCodigo(),
                reservaActualizada.getFechaSesion(),
                reservaActualizada.getCodigo()
        );

        boolean actualizadoEnBD = reservaFotoDAO.actualizar(reservaActualizada);
        if (!actualizadoEnBD) {
            throw new IllegalStateException("No se pudo actualizar la reserva en la base de datos.");
        }

        int indice = reservas.indexOf(existente);
        if (indice >= 0) {
            reservas.set(indice, reservaActualizada);
        }
    }

    public void eliminar(String codigo) {
        ReservaFoto existente = buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException("No existe una reserva con codigo " + codigo + "."));

        if ("FINALIZADA".equalsIgnoreCase(existente.getEstado())) {
            throw new IllegalArgumentException("No se puede eliminar una reserva en estado FINALIZADA.");
        }

        boolean eliminadoEnBD = reservaFotoDAO.eliminar(existente.getCodigo());
        if (!eliminadoEnBD) {
            throw new IllegalStateException("No se pudo eliminar la reserva en la base de datos.");
        }
        reservas.remove(existente);
    }

    public List<ReservaFoto> filtrarPorTipoYEstado(String tipoServicio, String estado) {
        return reservas.stream()
                .filter(r -> tipoServicio == null || tipoServicio.equalsIgnoreCase("TODOS")
                        || r.getTipoServicio().equalsIgnoreCase(tipoServicio))
                .filter(r -> estado == null || estado.equalsIgnoreCase("TODOS")
                        || r.getEstado().equalsIgnoreCase(estado))
                .collect(Collectors.toList());
    }

    public boolean clienteTieneReservas(String codigoCliente) {
        return reservas.stream()
                .anyMatch(r -> r.getCliente().getCodigo().equalsIgnoreCase(codigoCliente));
    }

    public int calcularIngresosTotalesActivos() {
        return reservas.stream()
                .filter(r -> !r.getEstado().equalsIgnoreCase("CANCELADA"))
                .mapToInt(ReservaFoto::calcularTotal)
                .sum();
    }

    public String generarSiguienteCodigo() {
        int maxNumero = 0;
        for (ReservaFoto r : reservas) {
            String numeroStr = r.getCodigo().replace("RES-", "");
            try {
                int num = Integer.parseInt(numeroStr);
                if (num > maxNumero) {
                    maxNumero = num;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return String.format("RES-%04d", maxNumero + 1);
    }

    private void validarDisponibilidadClienteFecha(String codigoCliente, LocalDate fecha, String codigoReservaExcluida) {
        boolean conflicto = reservas.stream()
                .filter(r -> !r.getEstado().equalsIgnoreCase("CANCELADA"))
                .filter(r -> codigoReservaExcluida == null || !r.getCodigo().equalsIgnoreCase(codigoReservaExcluida))
                .anyMatch(r -> r.getCliente().getCodigo().equalsIgnoreCase(codigoCliente)
                        && r.getFechaSesion().equals(fecha));

        if (conflicto) {
            throw new IllegalArgumentException("El cliente ya tiene una reserva activa agendada para la fecha " + fecha + ".");
        }
    }
}