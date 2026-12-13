package cl.duoc.limpioexpress.dao;

import cl.duoc.limpioexpress.model.*;
import cl.duoc.limpioexpress.utils.Conexion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LavadoDAOImpl implements ILavadoDAO {

    @Override
    public void guardarClienteSiNoExiste(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo), telefono = VALUES(telefono)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = Conexion.getConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
        } finally {
            if (ps != null) ps.close();
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public List<Cliente> obtenerTodosClientes() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = Conexion.getConexion();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
            }
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            Conexion.cerrarConexion(conn);
        }
        return clientes;
    }

    @Override
    public void crear(Lavado lavado) throws SQLException {
        guardarClienteSiNoExiste(lavado.getCliente());

        String sql = "INSERT INTO lavado (codigo, rut_cliente, tipo_lavado, fecha_ingreso, urgente, " +
                "estado, peso_kg, tipo_secado, cantidad_prendas, tipo_prenda, costo_total) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = Conexion.getConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, lavado.getCodigo());
            ps.setString(2, lavado.getCliente().getRut());

            if (lavado instanceof LavadoPorKilo lpk) {
                ps.setString(3, "POR_KILO");
                ps.setDate(4, Date.valueOf(LocalDate.now()));
                ps.setBoolean(5, false);
                ps.setString(6, mapearEstadoABD(lavado.getEstado()));
                ps.setDouble(7, lpk.getKilos());
                ps.setString(8, lavado.getDescripcion());
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
            } else if (lavado instanceof LavadoEnSeco les) {
                ps.setString(3, "EN_SECO");
                ps.setDate(4, Date.valueOf(LocalDate.now()));
                ps.setBoolean(5, les.isEsDelicada());
                ps.setString(6, mapearEstadoABD(lavado.getEstado()));
                ps.setNull(7, Types.DECIMAL);
                ps.setNull(8, Types.VARCHAR);
                ps.setInt(9, les.getCantidadPrendas());
                ps.setString(10, lavado.getDescripcion());
            }

            ps.setInt(11, (int) Math.round(lavado.calcularTotal()));
            ps.executeUpdate();
        } finally {
            if (ps != null) ps.close();
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public List<Lavado> obtenerTodos() throws SQLException {
        List<Lavado> lista = new ArrayList<>();
        String sql = "SELECT l.*, c.nombre_completo, c.telefono FROM lavado l " +
                "INNER JOIN cliente c ON l.rut_cliente = c.rut ORDER BY l.codigo";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = Conexion.getConexion();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut_cliente"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );
                String tipo = rs.getString("tipo_lavado");
                Lavado lavado;
                if ("POR_KILO".equalsIgnoreCase(tipo)) {
                    String desc = rs.getString("tipo_secado");
                    lavado = new LavadoPorKilo(
                            rs.getString("codigo"),
                            desc != null ? desc : "Lavado por kilo",
                            cliente,
                            rs.getDouble("peso_kg")
                    );
                } else {
                    String desc = rs.getString("tipo_prenda");
                    lavado = new LavadoEnSeco(
                            rs.getString("codigo"),
                            desc != null ? desc : "Lavado en seco",
                            cliente,
                            rs.getInt("cantidad_prendas"),
                            rs.getBoolean("urgente")
                    );
                }
                lavado.setEstado(rs.getString("estado"));
                lista.add(lavado);
            }
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            Conexion.cerrarConexion(conn);
        }
        return lista;
    }

    @Override
    public void actualizarEstado(String codigo, String nuevoEstado) throws SQLException {
        String sql = "UPDATE lavado SET estado = ? WHERE codigo = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = Conexion.getConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, mapearEstadoABD(nuevoEstado));
            ps.setString(2, codigo);
            ps.executeUpdate();
        } finally {
            if (ps != null) ps.close();
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM lavado WHERE codigo = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = Conexion.getConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);
            ps.executeUpdate();
        } finally {
            if (ps != null) ps.close();
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public int contarActivosPorCliente(String rutCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM lavado WHERE rut_cliente = ? AND estado <> 'ENTREGADO'";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = Conexion.getConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, rutCliente);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            Conexion.cerrarConexion(conn);
        }
    }

    private String mapearEstadoABD(String estado) {
        if (estado == null) return "RECIBIDO";
        return switch (estado.toUpperCase()) {
            case "PENDIENTE", "RECIBIDO" -> "RECIBIDO";
            case "EN PROCESO", "LAVANDO" -> "LAVANDO";
            case "LISTO" -> "LISTO";
            case "ENTREGADO" -> "ENTREGADO";
            default -> "RECIBIDO";
        };
    }
}