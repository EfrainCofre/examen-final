package cl.duoc.limpioexpress.repository;

import cl.duoc.limpioexpress.dao.ILavadoDAO;
import cl.duoc.limpioexpress.model.Cliente;
import cl.duoc.limpioexpress.model.Lavado;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LavanderiaRepository {

    private final ILavadoDAO lavadoDAO;
    private final List<Lavado> lavadosEnMemoria;

    public LavanderiaRepository(ILavadoDAO lavadoDAO) {
        this.lavadoDAO = lavadoDAO;
        this.lavadosEnMemoria = new ArrayList<>();
    }

    public List<Lavado> cargarLavados() throws SQLException {
        lavadosEnMemoria.clear();
        lavadosEnMemoria.addAll(lavadoDAO.obtenerTodos());
        return new ArrayList<>(lavadosEnMemoria);
    }

    public List<Cliente> obtenerClientes() throws SQLException {
        return lavadoDAO.obtenerTodosClientes();
    }

    public void registrarCliente(Cliente cliente) throws SQLException {
        lavadoDAO.guardarClienteSiNoExiste(cliente);
    }

    public void registrarLavado(Lavado lavado) throws Exception {
        // Regla R2: Máximo 3 lavados activos por cliente
        int activos = lavadoDAO.contarActivosPorCliente(lavado.getCliente().getRut());
        if (activos >= 3) {
            throw new IllegalStateException(
                    "Regla de negocio R2: El cliente ya tiene 3 lavados activos sin entregar."
            );
        }
        lavado.setEstado("RECIBIDO");
        lavadoDAO.crear(lavado);
        lavadosEnMemoria.add(lavado);
    }

    public String avanzarEstado(Lavado lavado) throws Exception {
        // Regla R1: Flujo estricto RECIBIDO -> LAVANDO -> LISTO -> ENTREGADO
        String estadoActual = lavado.getEstado().toUpperCase();
        String siguienteEstado = switch (estadoActual) {
            case "RECIBIDO", "PENDIENTE" -> "LAVANDO";
            case "LAVANDO", "EN PROCESO" -> "LISTO";
            case "LISTO" -> "ENTREGADO";
            default -> throw new IllegalStateException(
                    "Regla de negocio R1: El lavado ya fue ENTREGADO y no admite más cambios."
            );
        };

        lavadoDAO.actualizarEstado(lavado.getCodigo(), siguienteEstado);
        lavado.setEstado(siguienteEstado);
        return siguienteEstado;
    }

    public void eliminarLavado(Lavado lavado) throws SQLException {
        lavadoDAO.eliminar(lavado.getCodigo());
        lavadosEnMemoria.remove(lavado);
    }
}