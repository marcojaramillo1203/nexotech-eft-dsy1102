package cl.nexotech.repository;

import cl.nexotech.dao.EquipoDAO;
import cl.nexotech.exception.PersistenciaException;
import cl.nexotech.exception.ValidacionException;
import cl.nexotech.model.Equipo;
import cl.nexotech.model.EstadoPedido;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class EquipoRepository {

    private final EquipoDAO equipoDAO;
    private final List<Equipo> cacheEquipos;

    public EquipoRepository(EquipoDAO equipoDAO) {
        this.equipoDAO = equipoDAO;
        this.cacheEquipos = new ArrayList<>();
    }

    public List<Equipo> obtenerTodos() throws PersistenciaException {
        cacheEquipos.clear();
        cacheEquipos.addAll(equipoDAO.listarTodos());
        return Collections.unmodifiableList(cacheEquipos);
    }

    public Optional<Equipo> buscarPorCodigo(String codigo) throws PersistenciaException {
        return equipoDAO.buscarPorCodigo(codigo);
    }

    public void registrar(Equipo equipo) throws PersistenciaException, ValidacionException {
        if (equipoDAO.buscarPorCodigo(equipo.getCodigo()).isPresent()) {
            throw new ValidacionException("El codigo " + equipo.getCodigo() + " ya se encuentra registrado.");
        }
        equipoDAO.insertar(equipo);
        cacheEquipos.add(equipo);
    }

    public void actualizar(Equipo equipo) throws PersistenciaException {
        equipoDAO.actualizar(equipo);
        for (int i = 0; i < cacheEquipos.size(); i++) {
            if (cacheEquipos.get(i).getCodigo().equals(equipo.getCodigo())) {
                cacheEquipos.set(i, equipo);
                break;
            }
        }
    }

    public void eliminar(String codigo) throws PersistenciaException {
        equipoDAO.eliminar(codigo);
        cacheEquipos.removeIf(e -> e.getCodigo().equals(codigo));
    }

    public int contarTotal() {
        return cacheEquipos.size();
    }

    public double calcularValorTotal() {
        double suma = 0;
        for (Equipo equipo : cacheEquipos) {
            suma += equipo.calcularPrecioFinal();
        }
        return suma;
    }

    public long contarPorEstado(EstadoPedido estado) {
        long cantidad = 0;
        for (Equipo equipo : cacheEquipos) {
            if (equipo.getEstado() == estado) {
                cantidad++;
            }
        }
        return cantidad;
    }
}
