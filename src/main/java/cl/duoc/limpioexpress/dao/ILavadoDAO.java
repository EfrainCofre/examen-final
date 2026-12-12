package cl.duoc.limpioexpress.dao;

import cl.duoc.limpioexpress.model.Cliente;
import cl.duoc.limpioexpress.model.Lavado;
import java.sql.SQLException;
import java.util.List;

public interface ILavadoDAO {
    void guardarClienteSiNoExiste(Cliente cliente) throws SQLException;
    List<Cliente> obtenerTodosClientes() throws SQLException;
    void crear(Lavado lavado) throws SQLException;
    List<Lavado> obtenerTodos() throws SQLException;
    void actualizarEstado(String codigo, String nuevoEstado) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    int contarActivosPorCliente(String rutCliente) throws SQLException;
}