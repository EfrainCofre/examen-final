package cl.duoc.limpioexpress.controller;

import cl.duoc.limpioexpress.dao.LavadoDAOImpl;
import cl.duoc.limpioexpress.model.*;
import cl.duoc.limpioexpress.repository.LavanderiaRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Optional;

public class LavanderiaController {

    // Controles ventana principal
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtDescripcion;
    @FXML private ComboBox<String> cmbTipoServicio;
    @FXML private VBox boxPorKilo;
    @FXML private TextField txtKilos;
    @FXML private VBox boxEnSeco;
    @FXML private TextField txtPrendas;
    @FXML private CheckBox chkDelicada;

    @FXML private TextField txtBuscar;
    @FXML private TableView<Lavado> tblLavados;
    @FXML private TableColumn<Lavado, String> colCodigo;
    @FXML private TableColumn<Lavado, String> colCliente;
    @FXML private TableColumn<Lavado, String> colTipo;
    @FXML private TableColumn<Lavado, String> colDescripcion;
    @FXML private TableColumn<Lavado, String> colEstado;
    @FXML private TableColumn<Lavado, Number> colTotal;

    // Controles ventana modal de Cliente (definida en lavanderia-view.fxml)
    @FXML private VBox modalClientePane;
    @FXML private TextField txtModalRut;
    @FXML private TextField txtModalNombre;
    @FXML private TextField txtModalTelefono;
    private Stage modalStage;

    private final LavanderiaRepository repository;
    private final ObservableList<Lavado> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Lavado> listaFiltrada;

    public LavanderiaController() {
        this.repository = new LavanderiaRepository(new LavadoDAOImpl());
    }

    @FXML
    public void initialize() {
        cmbTipoServicio.setItems(FXCollections.observableArrayList("Por Kilo", "En Seco"));
        cmbTipoServicio.getSelectionModel().selectFirst();

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoServicio()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colTotal.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calcularTotal()));

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tblLavados.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = newVal == null ? "" : newVal.toLowerCase().trim();
            listaFiltrada.setPredicate(lavado -> {
                if (filtro.isEmpty()) return true;
                return lavado.getCodigo().toLowerCase().contains(filtro)
                        || lavado.getCliente().getNombre().toLowerCase().contains(filtro)
                        || lavado.getCliente().getRut().toLowerCase().contains(filtro)
                        || lavado.getEstado().toLowerCase().contains(filtro);
            });
        });

        cargarDatosIniciales();
    }

    private void cargarDatosIniciales() {
        try {
            cmbCliente.setItems(FXCollections.observableArrayList(repository.obtenerClientes()));
            listaMaestra.setAll(repository.cargarLavados());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudo conectar con MySQL: " + e.getMessage());
        }
    }

    @FXML
    private void onCambiarTipoServicio() {
        boolean esPorKilo = "Por Kilo".equals(cmbTipoServicio.getValue());
        boxPorKilo.setVisible(esPorKilo);
        boxPorKilo.setManaged(esPorKilo);
        boxEnSeco.setVisible(!esPorKilo);
        boxEnSeco.setManaged(!esPorKilo);
    }

    @FXML
    private void abrirDialogoCliente() {
        txtModalRut.clear();
        txtModalNombre.clear();
        txtModalTelefono.clear();

        if (modalStage == null) {
            modalStage = new Stage();
            modalStage.setTitle("Nuevo Cliente");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.setScene(new Scene(modalClientePane));
        }
        modalStage.showAndWait();
    }

    @FXML
    private void guardarClienteModal() {
        String rut = txtModalRut.getText().trim();
        String nombre = txtModalNombre.getText().trim();
        String telefono = txtModalTelefono.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos", "Todos los campos del cliente son obligatorios.");
            return;
        }

        try {
            Cliente nuevo = new Cliente(rut, nombre, telefono);
            repository.registrarCliente(nuevo);
            cmbCliente.setItems(FXCollections.observableArrayList(repository.obtenerClientes()));
            cmbCliente.getSelectionModel().select(nuevo);
            cerrarModalCliente();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente Registrado", "Cliente guardado correctamente.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo guardar el cliente: " + e.getMessage());
        }
    }

    @FXML
    private void cerrarModalCliente() {
        if (modalStage != null) {
            modalStage.close();
        }
    }

    @FXML
    private void registrarLavado() {
        try {
            String codigo = txtCodigo.getText().trim();
            Cliente cliente = cmbCliente.getValue();
            String descripcion = txtDescripcion.getText().trim();
            String tipo = cmbTipoServicio.getValue();

            if (codigo.isEmpty() || cliente == null || descripcion.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos", "Complete código, cliente y descripción.");
                return;
            }

            Lavado nuevoLavado;
            if ("Por Kilo".equals(tipo)) {
                double kilos = Double.parseDouble(txtKilos.getText().trim());
                nuevoLavado = new LavadoPorKilo(codigo, descripcion, cliente, kilos);
            } else {
                int prendas = Integer.parseInt(txtPrendas.getText().trim());
                boolean delicada = chkDelicada.isSelected();
                nuevoLavado = new LavadoEnSeco(codigo, descripcion, cliente, prendas, delicada);
            }

            repository.registrarLavado(nuevoLavado);
            listaMaestra.add(nuevoLavado);
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Orden de lavado registrada.");

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato numérico inválido", "Ingrese números válidos en kilos o prendas.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        }
    }

    @FXML
    private void avanzarEstado() {
        Lavado seleccionado = tblLavados.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un lavado de la tabla.");
            return;
        }
        try {
            String nuevoEstado = repository.avanzarEstado(seleccionado);
            tblLavados.refresh();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado Actualizado", "Nuevo estado: " + nuevoEstado);
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Regla de Negocio", e.getMessage());
        }
    }

    @FXML
    private void eliminarLavado() {
        Lavado seleccionado = tblLavados.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un lavado para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar la orden " + seleccionado.getCodigo() + "?");
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                repository.eliminarLavado(seleccionado);
                listaMaestra.remove(seleccionado);
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo eliminar: " + e.getMessage());
            }
        }
    }

    private void limpiarFormulario() {
        txtCodigo.clear();
        txtDescripcion.clear();
        txtKilos.clear();
        txtPrendas.clear();
        chkDelicada.setSelected(false);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

}
