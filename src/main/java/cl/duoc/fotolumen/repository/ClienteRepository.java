package cl.duoc.fotolumen.repository;

import cl.duoc.fotolumen.dao.ClienteDAO;
import cl.duoc.fotolumen.model.Cliente;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de clientes que coordina las reglas de negocio,
 */
public class ClienteRepository {

    private final ClienteDAO clienteDAO;
    private final List<Cliente> clientes;

    public ClienteRepository() {
        this.clienteDAO = new ClienteDAO();
        this.clientes = new ArrayList<>();
        recargarDesdeBD();
    }

    public void recargarDesdeBD() {
        clientes.clear();
        clientes.addAll(clienteDAO.listarTodos());
    }

    public List<Cliente> obtenerTodos() {
        return Collections.unmodifiableList(clientes);
    }

    public Optional<Cliente> buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return Optional.empty();
        }
        String codigoNormalizado = codigo.trim().toUpperCase();
        return clientes.stream()
                .filter(c -> c.getCodigo().equalsIgnoreCase(codigoNormalizado))
                .findFirst();
    }

    public void registrar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        if (buscarPorCodigo(cliente.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el codigo " + cliente.getCodigo() + ".");
        }
        clienteDAO.insertar(cliente);
        clientes.add(cliente);
    }

    public void actualizar(Cliente clienteActualizado) {
        if (clienteActualizado == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        Cliente existente = buscarPorCodigo(clienteActualizado.getCodigo())
                .orElseThrow(() -> new IllegalArgumentException("No existe un cliente con codigo " + clienteActualizado.getCodigo() + "."));

        boolean actualizadoEnBD = clienteDAO.actualizar(clienteActualizado);
        if (!actualizadoEnBD) {
            throw new IllegalStateException("No se pudo actualizar el cliente en la base de datos.");
        }
        existente.setNombre(clienteActualizado.getNombre());
        existente.setCorreo(clienteActualizado.getCorreo());
    }

    public void eliminar(String codigo) {
        Cliente existente = buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException("No existe un cliente con codigo " + codigo + "."));

        boolean eliminadoEnBD = clienteDAO.eliminar(existente.getCodigo());
        if (!eliminadoEnBD) {
            throw new IllegalStateException("No se pudo eliminar el cliente en la base de datos.");
        }
        clientes.remove(existente);
    }

    public String generarSiguienteCodigo() {
        int maxNumero = 0;
        for (Cliente c : clientes) {
            String numeroStr = c.getCodigo().replace("ENT-", "");
            try {
                int num = Integer.parseInt(numeroStr);
                if (num > maxNumero) {
                    maxNumero = num;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return String.format("ENT-%04d", maxNumero + 1);
    }
}