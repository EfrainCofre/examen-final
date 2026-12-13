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
    @FXML private Label LabelLimpioExpressGestionDeLavanderia;
    @FXML private Button ButtonNuevoCliente;
    @FXML private Label LabelNuevaOrdenDeLavado;
    @FXML private TextField TextFieldCodigo;
    @FXML private ComboBox<Cliente> ComboBoxCliente;
    @FXML private TextField TextFieldDescripcion;
    @FXML private ComboBox<String> ComboBoxTipoDeServicio;
    @FXML private VBox VBoxPorKilo;
    @FXML private TextField TextFieldPeso;
    @FXML private VBox VBoxEnSeco;
    @FXML private TextField TextFieldCantidadDePrendas;
    @FXML private CheckBox CheckBoxPrendaDelicada;
    @FXML private Button ButtonRegistrarLavado;

    @FXML private TextField TextFieldBuscar;
    @FXML private TableView<Lavado> TableViewLavados;
    @FXML private TableColumn<Lavado, String> TableColumnCodigo;
    @FXML private TableColumn<Lavado, String> TableColumnCliente;
    @FXML private TableColumn<Lavado, String> TableColumnServicio;
    @FXML private TableColumn<Lavado, String> TableColumnDescripcion;
    @FXML private TableColumn<Lavado, String> TableColumnEstado;
    @FXML private TableColumn<Lavado, Number> TableColumnTotal;
    @FXML private Button ButtonAvanzarEstado;
    @FXML private Button ButtonEliminarSeleccionado;

    // Controles ventana modal de Cliente (definida en lavanderia-view.fxml)
    @FXML private VBox VBoxModalCliente;
    @FXML private Label LabelRegistrarNuevoCliente;
    @FXML private TextField TextFieldModalRut;
    @FXML private TextField TextFieldModalNombre;
    @FXML private TextField TextFieldModalTelefono;
    @FXML private Button ButtonCancelarModal;
    @FXML private Button ButtonGuardarClienteModal;
    private Stage modalStage;

    private final LavanderiaRepository repository;
    private final ObservableList<Lavado> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Lavado> listaFiltrada;

    public LavanderiaController() {
        this.repository = new LavanderiaRepository(new LavadoDAOImpl());
    }

    @FXML
    public void initialize() {
        ComboBoxTipoDeServicio.setItems(FXCollections.observableArrayList("Por Kilo", "En Seco"));
        ComboBoxTipoDeServicio.getSelectionModel().selectFirst();

        TableColumnCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        TableColumnCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        TableColumnServicio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoServicio()));
        TableColumnDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        TableColumnEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        TableColumnTotal.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calcularTotal()));

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        TableViewLavados.setItems(listaFiltrada);

        TextFieldBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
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
            ComboBoxCliente.setItems(FXCollections.observableArrayList(repository.obtenerClientes()));
            listaMaestra.setAll(repository.cargarLavados());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudo conectar con MySQL: " + e.getMessage());
        }
    }

    @FXML
    private void onCambiarTipoServicio() {
        boolean esPorKilo = "Por Kilo".equals(ComboBoxTipoDeServicio.getValue());
        VBoxPorKilo.setVisible(esPorKilo);
        VBoxPorKilo.setManaged(esPorKilo);
        VBoxEnSeco.setVisible(!esPorKilo);
        VBoxEnSeco.setManaged(!esPorKilo);
    }

    @FXML
    private void abrirDialogoCliente() {
        TextFieldModalRut.clear();
        TextFieldModalNombre.clear();
        TextFieldModalTelefono.clear();

        if (modalStage == null) {
            modalStage = new Stage();
            modalStage.setTitle("Nuevo Cliente");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.setScene(new Scene(VBoxModalCliente));
        }
        modalStage.showAndWait();
    }

    @FXML
    private void guardarClienteModal() {
        String rut = TextFieldModalRut.getText().trim();
        String nombre = TextFieldModalNombre.getText().trim();
        String telefono = TextFieldModalTelefono.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos", "Todos los campos del cliente son obligatorios.");
            return;
        }

        try {
            Cliente nuevo = new Cliente(rut, nombre, telefono);
            repository.registrarCliente(nuevo);
            ComboBoxCliente.setItems(FXCollections.observableArrayList(repository.obtenerClientes()));
            ComboBoxCliente.getSelectionModel().select(nuevo);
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
            String codigo = TextFieldCodigo.getText().trim();
            Cliente cliente = ComboBoxCliente.getValue();
            String descripcion = TextFieldDescripcion.getText().trim();
            String tipo = ComboBoxTipoDeServicio.getValue();

            if (codigo.isEmpty() || cliente == null || descripcion.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos", "Complete código, cliente y descripción.");
                return;
            }

            Lavado nuevoLavado;
            if ("Por Kilo".equals(tipo)) {
                double kilos = Double.parseDouble(TextFieldPeso.getText().trim());
                nuevoLavado = new LavadoPorKilo(codigo, descripcion, cliente, kilos);
            } else {
                int prendas = Integer.parseInt(TextFieldCantidadDePrendas.getText().trim());
                boolean delicada = CheckBoxPrendaDelicada.isSelected();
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
        Lavado seleccionado = TableViewLavados.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un lavado de la tabla.");
            return;
        }
        try {
            String nuevoEstado = repository.avanzarEstado(seleccionado);
            TableViewLavados.refresh();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado Actualizado", "Nuevo estado: " + nuevoEstado);
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Regla de Negocio", e.getMessage());
        }
    }

    @FXML
    private void eliminarLavado() {
        Lavado seleccionado = TableViewLavados.getSelectionModel().getSelectedItem();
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
        TextFieldCodigo.clear();
        TextFieldDescripcion.clear();
        TextFieldPeso.clear();
        TextFieldCantidadDePrendas.clear();
        CheckBoxPrendaDelicada.setSelected(false);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}