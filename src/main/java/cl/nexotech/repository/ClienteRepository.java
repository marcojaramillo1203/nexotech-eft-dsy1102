package cl.nexotech.repository;

import cl.nexotech.dao.ClienteDAO;
import cl.nexotech.exception.PersistenciaException;
import cl.nexotech.exception.ValidacionException;
import cl.nexotech.model.Cliente;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ClienteRepository {

    private final ClienteDAO clienteDAO;
    private final List<Cliente> cacheClientes;

    public ClienteRepository(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
        this.cacheClientes = new ArrayList<>();
    }

    public List<Cliente> obtenerTodos() throws PersistenciaException {
        cacheClientes.clear();
        cacheClientes.addAll(clienteDAO.listarTodos());
        return Collections.unmodifiableList(cacheClientes);
    }

    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException {
        return clienteDAO.buscarPorRut(rut);
    }

    public Cliente registrar(Cliente cliente) throws PersistenciaException, ValidacionException {
        if (clienteDAO.buscarPorRut(cliente.getRut()).isPresent()) {
            throw new ValidacionException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        Cliente creado = clienteDAO.insertar(cliente);
        cacheClientes.add(creado);
        return creado;
    }
}
