package cl.duoc.centrobotanicodalia.controller;

import cl.duoc.centrobotanicodalia.model.EstadoPlanta;
import cl.duoc.centrobotanicodalia.model.Planta;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import cl.duoc.centrobotanicodalia.model.PlantaInterior;
import cl.duoc.centrobotanicodalia.model.PlantaSuculenta;
import javafx.collections.FXCollections;

public class MainController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigoUnico;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdadMeses;
    @FXML private TextField txtAlturaCm;
    @FXML private ComboBox<EstadoPlanta> cmbEstado;
    @FXML private CheckBox chkIntercambio;

    @FXML private VBox boxInterior;
    @FXML private TextField txtEspecie;
    @FXML private CheckBox chkRequiereSombra;

    @FXML private VBox boxSuculenta;
    @FXML private ComboBox<String> cmbNivelRiego;
    @FXML private CheckBox chkEnFloracion;

    @FXML private TextField txtRutEncargado;
    @FXML private TextField txtNombreEncargado;
    @FXML private TextField txtTelefonoEncargado;
    @FXML private TextField txtCorreoEncargado;

    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Button btnRecargar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Planta> tblPlantas;
    @FXML private TableColumn<Planta, Integer> colId;
    @FXML private TableColumn<Planta, String> colCodigo;
    @FXML private TableColumn<Planta, String> colTipo;
    @FXML private TableColumn<Planta, String> colNombre;
    @FXML private TableColumn<Planta, Integer> colEdad;
    @FXML private TableColumn<Planta, Double> colAltura;
    @FXML private TableColumn<Planta, String> colEstado;
    @FXML private TableColumn<Planta, String> colEncargado;
    @FXML private TableColumn<Planta, String> colCosto;
    @FXML private TableColumn<Planta, String> colDetalle;

    @FXML private Label lblMensaje;

    @FXML
    private void handleGuardar() {
    }

    @FXML
    private void handleCancelarEdicion() {
    }

    @FXML
    private void handleRecargar() {
    }

    @FXML
    private void handleEditar() {
    }

    @FXML
    private void handleEliminar() {
    }

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(
                PlantaInterior.TIPO,
                PlantaSuculenta.TIPO
        ));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoPlanta.values()));
        cmbNivelRiego.setItems(FXCollections.observableArrayList("Escaso", "Moderado"));
    }
}
