package cl.nexotech.dao;

import cl.nexotech.exception.PersistenciaException;
import cl.nexotech.model.Celular;
import cl.nexotech.model.Cliente;
import cl.nexotech.model.Equipo;
import cl.nexotech.model.EstadoPedido;
import cl.nexotech.model.Notebook;
import cl.nexotech.model.PcEscritorio;
import cl.nexotech.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EquipoDAOImpl implements EquipoDAO {

    private static final String SELECT_BASE =
            "SELECT e.codigo, e.tipo, e.marca, e.modelo, e.precio_base, e.estado, " +
            "c.id_cliente, c.rut, c.nombre_completo, c.telefono, c.correo, " +
            "n.ram_gb, n.tipo_almacenamiento, " +
            "cel.almacenamiento_gb, cel.red_movil, " +
            "pc.potencia_fuente_w, pc.formato_gabinete " +
            "FROM equipos e " +
            "INNER JOIN clientes c ON e.id_cliente = c.id_cliente " +
            "LEFT JOIN notebooks n ON e.codigo = n.codigo " +
            "LEFT JOIN celulares cel ON e.codigo = cel.codigo " +
            "LEFT JOIN pcs_escritorio pc ON e.codigo = pc.codigo ";

    @Override
    public List<Equipo> listarTodos() throws PersistenciaException {
        List<Equipo> equipos = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY e.codigo";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                equipos.add(mapearEquipo(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los equipos desde la base de datos.", e);
        }
        return equipos;
    }

    @Override
    public Optional<Equipo> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE e.codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearEquipo(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el equipo por codigo.", e);
        }
        return Optional.empty();
    }

    @Override
    public void insertar(Equipo equipo) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            String sqlEquipo = "INSERT INTO equipos (codigo, tipo, marca, modelo, precio_base, estado, id_cliente) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlEquipo)) {
                ps.setString(1, equipo.getCodigo());
                ps.setString(2, equipo.getTipoBD());
                ps.setString(3, equipo.getMarca());
                ps.setString(4, equipo.getModelo());
                ps.setDouble(5, equipo.getPrecioBase());
                ps.setString(6, equipo.getEstado().name());
                ps.setInt(7, equipo.getCliente().getIdCliente());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se inserto el registro principal del equipo.");
                }
            }

            insertarDetalleSubtipo(conn, equipo);
            conn.commit();
        } catch (SQLException e) {
            revertirTransaccion(conn);
            throw new PersistenciaException("Error al registrar el equipo en la base de datos: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(Equipo equipo) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            String sqlEquipo = "UPDATE equipos SET tipo = ?, marca = ?, modelo = ?, precio_base = ?, estado = ?, id_cliente = ? WHERE codigo = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlEquipo)) {
                ps.setString(1, equipo.getTipoBD());
                ps.setString(2, equipo.getMarca());
                ps.setString(3, equipo.getModelo());
                ps.setDouble(4, equipo.getPrecioBase());
                ps.setString(5, equipo.getEstado().name());
                ps.setInt(6, equipo.getCliente().getIdCliente());
                ps.setString(7, equipo.getCodigo());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontro el equipo para actualizar.");
                }
            }

            limpiarSubtipos(conn, equipo.getCodigo());
            insertarDetalleSubtipo(conn, equipo);
            conn.commit();
        } catch (SQLException e) {
            revertirTransaccion(conn);
            throw new PersistenciaException("Error al actualizar el equipo en la base de datos: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM equipos WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontro el equipo con codigo " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el equipo de la base de datos.", e);
        }
    }

    private void insertarDetalleSubtipo(Connection conn, Equipo equipo) throws SQLException, PersistenciaException {
        if (equipo instanceof Notebook notebook) {
            String sql = "INSERT INTO notebooks (codigo, ram_gb, tipo_almacenamiento) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, notebook.getCodigo());
                ps.setInt(2, notebook.getRamGb());
                ps.setString(3, notebook.getTipoAlmacenamiento());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle del notebook.");
                }
            }
        } else if (equipo instanceof Celular celular) {
            String sql = "INSERT INTO celulares (codigo, almacenamiento_gb, red_movil) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, celular.getCodigo());
                ps.setInt(2, celular.getAlmacenamientoGb());
                ps.setString(3, celular.getRedMovil());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle del celular.");
                }
            }
        } else if (equipo instanceof PcEscritorio pc) {
            String sql = "INSERT INTO pcs_escritorio (codigo, potencia_fuente_w, formato_gabinete) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, pc.getCodigo());
                ps.setInt(2, pc.getPotenciaFuenteW());
                ps.setString(3, pc.getFormatoGabinete());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle del PC de escritorio.");
                }
            }
        }
    }

    private void limpiarSubtipos(Connection conn, String codigo) throws SQLException {
        String[] sentencias = {
                "DELETE FROM notebooks WHERE codigo = ?",
                "DELETE FROM celulares WHERE codigo = ?",
                "DELETE FROM pcs_escritorio WHERE codigo = ?"
        };
        for (String sql : sentencias) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigo);
                ps.executeUpdate();
            }
        }
    }

    private void revertirTransaccion(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private Equipo mapearEquipo(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("correo")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        double precioBase = rs.getDouble("precio_base");
        EstadoPedido estado = EstadoPedido.valueOf(rs.getString("estado"));

        return switch (tipo) {
            case "NOTEBOOK" -> new Notebook(
                    codigo, marca, modelo, precioBase, estado, cliente,
                    rs.getInt("ram_gb"), rs.getString("tipo_almacenamiento")
            );
            case "CELULAR" -> new Celular(
                    codigo, marca, modelo, precioBase, estado, cliente,
                    rs.getInt("almacenamiento_gb"), rs.getString("red_movil")
            );
            case "PC_ESCRITORIO" -> new PcEscritorio(
                    codigo, marca, modelo, precioBase, estado, cliente,
                    rs.getInt("potencia_fuente_w"), rs.getString("formato_gabinete")
            );
            default -> throw new SQLException("Tipo de equipo no reconocido: " + tipo);
        };
    }
}
