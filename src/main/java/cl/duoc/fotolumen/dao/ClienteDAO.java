package cl.duoc.fotolumen.dao;

import cl.duoc.fotolumen.database.DatabaseConnection;
import cl.duoc.fotolumen.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO encargado de las operaciones CRUD sobre la tabla clientes en MySQL.
 */
public class ClienteDAO {

    public void insertar(Cliente cliente) {
        String sql = "INSERT INTO clientes (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un cliente registrado con el codigo " + cliente.getCodigo() + ".", e);
            }
            throw new PersistenciaException("Error al registrar el cliente en la base de datos.", e);
        }
    }

    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, correo FROM clientes ORDER BY codigo ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los clientes desde la base de datos.", e);
        }
        return lista;
    }

    public Optional<Cliente> buscarPorCodigo(String codigo) {
        String sql = "SELECT codigo, nombre, correo FROM clientes WHERE codigo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCliente(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el cliente " + codigo + ".", e);
        }
        return Optional.empty();
    }

    public boolean actualizar(Cliente cliente) {
        String sql = "UPDATE clientes SET nombre = ?, correo = ? WHERE codigo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el cliente " + cliente.getCodigo() + ".", e);
        }
    }

    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM clientes WHERE codigo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new PersistenciaException("No se puede eliminar el cliente " + codigo + " porque tiene reservas asociadas.", e);
            }
            throw new PersistenciaException("Error al eliminar el cliente " + codigo + ".", e);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("correo")
        );
    }
}