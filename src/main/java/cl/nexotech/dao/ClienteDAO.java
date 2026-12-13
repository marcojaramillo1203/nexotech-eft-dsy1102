package cl.nexotech.dao;

import cl.nexotech.exception.PersistenciaException;
import cl.nexotech.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDAO {

    List<Cliente> listarTodos() throws PersistenciaException;

    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;

    Cliente insertar(Cliente cliente) throws PersistenciaException;
}
