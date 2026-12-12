package cl.duoc.limpioexpress.controller;

import cl.duoc.limpioexpress.model.Cliente;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClienteDialogController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    private Cliente clienteCreado;

    @FXML
    private void guardar() {
        String rut = txtRut.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Todos los campos del cliente son obligatorios.");
            alert.showAndWait();
            return;
        }

        clienteCreado = new Cliente(rut, nombre, telefono);
        cerrar();
    }

    @FXML
    private void cancelar() {
        clienteCreado = null;
        cerrar();
    }

    private void cerrar() {
        Stage stage = (Stage) txtRut.getScene().getWindow();
        stage.close();
    }

    public Cliente getClienteCreado() {
        return clienteCreado;
    }
}