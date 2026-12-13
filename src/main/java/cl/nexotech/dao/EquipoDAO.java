package cl.nexotech.dao;

import cl.nexotech.exception.PersistenciaException;
import cl.nexotech.model.Equipo;

import java.util.List;
import java.util.Optional;

public interface EquipoDAO {

    List<Equipo> listarTodos() throws PersistenciaException;

    Optional<Equipo> buscarPorCodigo(String codigo) throws PersistenciaException;

    void insertar(Equipo equipo) throws PersistenciaException;

    void actualizar(Equipo equipo) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
