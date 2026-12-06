package cl.duoc.fotolumen.dao;

import cl.duoc.fotolumen.database.DatabaseConnection;
import cl.duoc.fotolumen.model.Cliente;
import cl.duoc.fotolumen.model.Producto;
import cl.duoc.fotolumen.model.ReservaFoto;
import cl.duoc.fotolumen.model.Retrato;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO encargado de las operaciones CRUD sobre la tabla reservas_foto en MySQL.
 */
public class ReservaFotoDAO {

    private final ClienteDAO clienteDAO = new ClienteDAO();

    public void insertar(ReservaFoto reserva) {
        String sql = """
                INSERT INTO reservas_foto (
                    codigo, codigo_cliente, tipo_servicio, fecha_sesion, valor_base, estado,
                    cantidad_personas, incluye_maquillaje, cantidad_productos, fondo_personalizado
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reserva.getCodigo());
            ps.setString(2, reserva.getCliente().getCodigo());
            ps.setString(3, reserva.getTipoServicio());
            ps.setDate(4, Date.valueOf(reserva.getFechaSesion()));
            ps.setInt(5, reserva.getValorBase());
            ps.setString(6, reserva.getEstado());
            asignarParametrosSubclase(ps, reserva, 7);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe una reserva registrada con el codigo " + reserva.getCodigo() + ".", e);
            }
            throw new PersistenciaException("Error al registrar la reserva en la base de datos.", e);
        }
    }

    public List<ReservaFoto> listarTodas() {
        List<ReservaFoto> lista = new ArrayList<>();
        String sql = "SELECT * FROM reservas_foto ORDER BY fecha_sesion ASC, codigo ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearReserva(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las reservas desde la base de datos.", e);
        }
        return lista;
    }

    public Optional<ReservaFoto> buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM reservas_foto WHERE codigo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearReserva(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la reserva " + codigo + ".", e);
        }
        return Optional.empty();
    }

    public boolean actualizar(ReservaFoto reserva) {
        String sql = """
                UPDATE reservas_foto
                SET codigo_cliente = ?, tipo_servicio = ?, fecha_sesion = ?, valor_base = ?, estado = ?,
                    cantidad_personas = ?, incluye_maquillaje = ?, cantidad_productos = ?, fondo_personalizado = ?
                WHERE codigo = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reserva.getCliente().getCodigo());
            ps.setString(2, reserva.getTipoServicio());
            ps.setDate(3, Date.valueOf(reserva.getFechaSesion()));
            ps.setInt(4, reserva.getValorBase());
            ps.setString(5, reserva.getEstado());
            asignarParametrosSubclase(ps, reserva, 6);
            ps.setString(10, reserva.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la reserva " + reserva.getCodigo() + ".", e);
        }
    }

    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM reservas_foto WHERE codigo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la reserva " + codigo + ".", e);
        }
    }

    private void asignarParametrosSubclase(PreparedStatement ps, ReservaFoto reserva, int indiceInicio) throws SQLException {
        if (reserva instanceof Retrato retrato) {
            ps.setInt(indiceInicio, retrato.getCantidadPersonas());
            ps.setBoolean(indiceInicio + 1, retrato.isIncluyeMaquillaje());
            ps.setNull(indiceInicio + 2, Types.INTEGER);
            ps.setNull(indiceInicio + 3, Types.BOOLEAN);
        } else if (reserva instanceof Producto producto) {
            ps.setNull(indiceInicio, Types.INTEGER);
            ps.setNull(indiceInicio + 1, Types.BOOLEAN);
            ps.setInt(indiceInicio + 2, producto.getCantidadProductos());
            ps.setBoolean(indiceInicio + 3, producto.isFondoPersonalizado());
        } else {
            throw new IllegalArgumentException("Tipo de reserva no soportado: " + reserva.getClass().getName());
        }
    }

    private ReservaFoto mapearReserva(ResultSet rs) throws SQLException {
        String codigoCliente = rs.getString("codigo_cliente");
        Cliente cliente = clienteDAO.buscarPorCodigo(codigoCliente)
                .orElseThrow(() -> new PersistenciaException("No se encontro el cliente asociado: " + codigoCliente));

        String codigo = rs.getString("codigo");
        String tipoServicio = rs.getString("tipo_servicio");
        var fechaSesion = rs.getDate("fecha_sesion").toLocalDate();
        int valorBase = rs.getInt("valor_base");
        String estado = rs.getString("estado");

        if ("RETRATO".equalsIgnoreCase(tipoServicio)) {
            int cantidadPersonas = rs.getInt("cantidad_personas");
            boolean incluyeMaquillaje = rs.getBoolean("incluye_maquillaje");
            return new Retrato(codigo, cliente, fechaSesion, valorBase, estado, cantidadPersonas, incluyeMaquillaje);
        } else if ("PRODUCTO".equalsIgnoreCase(tipoServicio)) {
            int cantidadProductos = rs.getInt("cantidad_productos");
            boolean fondoPersonalizado = rs.getBoolean("fondo_personalizado");
            return new Producto(codigo, cliente, fechaSesion, valorBase, estado, cantidadProductos, fondoPersonalizado);
        }

        throw new PersistenciaException("Tipo de servicio desconocido en base de datos: " + tipoServicio);
    }
}