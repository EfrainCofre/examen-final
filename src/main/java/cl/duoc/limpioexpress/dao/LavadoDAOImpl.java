package cl.duoc.limpioexpress.dao;

import cl.duoc.limpioexpress.model.*;
import cl.duoc.limpioexpress.utils.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LavadoDAOImpl implements ILavadoDAO {

    @Override
    public void guardarClienteSiNoExiste(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), telefono = VALUES(telefono)";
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
        String sql = "SELECT rut, nombre, telefono FROM cliente ORDER BY nombre";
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
                        rs.getString("nombre"),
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

        String sql = "INSERT INTO lavado (codigo, descripcion, tipo_servicio, cantidad_kilos, " +
                "cantidad_prendas, es_delicada, estado, total, rut_cliente) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = Conexion.getConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, lavado.getCodigo());
            ps.setString(2, lavado.getDescripcion());
            ps.setString(3, lavado.getTipoServicio());

            if (lavado instanceof LavadoPorKilo lpk) {
                ps.setDouble(4, lpk.getKilos());
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.BOOLEAN);
            } else if (lavado instanceof LavadoEnSeco les) {
                ps.setNull(4, Types.DOUBLE);
                ps.setInt(5, les.getCantidadPrendas());
                ps.setBoolean(6, les.isEsDelicada());
            }

            ps.setString(7, lavado.getEstado());
            ps.setDouble(8, lavado.calcularTotal());
            ps.setString(9, lavado.getCliente().getRut());
            ps.executeUpdate();
        } finally {
            if (ps != null) ps.close();
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public List<Lavado> obtenerTodos() throws SQLException {
        List<Lavado> lista = new ArrayList<>();
        String sql = "SELECT l.*, c.nombre, c.telefono FROM lavado l " +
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
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );
                String tipo = rs.getString("tipo_servicio");
                Lavado lavado;
                if ("POR_KILO".equalsIgnoreCase(tipo) || "Por Kilo".equalsIgnoreCase(tipo)) {
                    lavado = new LavadoPorKilo(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            cliente,
                            rs.getDouble("cantidad_kilos")
                    );
                } else {
                    lavado = new LavadoEnSeco(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            cliente,
                            rs.getInt("cantidad_prendas"),
                            rs.getBoolean("es_delicada")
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
            ps.setString(1, nuevoEstado);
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
        String sql = "SELECT COUNT(*) FROM lavado WHERE rut_cliente = ? AND estado <> 'Entregado'";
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
}