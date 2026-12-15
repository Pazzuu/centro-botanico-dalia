package cl.duoc.centrobotanicodalia.controller;

import cl.duoc.centrobotanicodalia.dao.PersistenciaException;
import cl.duoc.centrobotanicodalia.dao.PlantaDAO;
import cl.duoc.centrobotanicodalia.dao.PlantaMysqlDAO;
import cl.duoc.centrobotanicodalia.model.Encargado;
import cl.duoc.centrobotanicodalia.model.EstadoPlanta;
import cl.duoc.centrobotanicodalia.model.Intercambiable;
import cl.duoc.centrobotanicodalia.model.Planta;
import cl.duoc.centrobotanicodalia.model.PlantaInterior;
import cl.duoc.centrobotanicodalia.model.PlantaSuculenta;
import cl.duoc.centrobotanicodalia.repository.PlantaRepository;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.util.Locale;
public class MainController {

    private final PlantaRepository repository = new PlantaRepository(new PlantaMysqlDAO());
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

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
    @FXML private TextField txtBuscar;
    private final ObservableList<Planta> masterData = FXCollections.observableArrayList();
    private FilteredList<Planta> filteredData;

    private Planta enEdicion;

    @FXML
    private void handleGuardar() {
        if (!hayDao()){
            return;
        }
        Planta planta;
        try{
            planta = crearDesdeFormulario();
        }catch (IllegalArgumentException e){
            mostrarError(e.getMessage());
            return;
        }

        try{
            if(enEdicion == null){
                repository.registrarPlanta(planta);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(planta) + " registrada correctamente.");
            }else{
                planta.setId(enEdicion.getId());
                repository.actualizarPlanta(planta);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(planta) + " actualizada correctamente.");
            }
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void handleCancelarEdicion() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void handleRecargar() {
        cargarTabla();
        mostrarInfo("Listado de plantas recargado.");
    }

    @FXML
    private void handleEditar() {
        Planta seleccionada = tblPlantas.getSelectionModel().getSelectedItem();
        if(seleccionada == null){
            mostrarError("Selecciona una planta de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        cmbTipo.setValue(seleccionada.getTipo());
        cmbTipo.setDisable(true);
        txtCodigoUnico.setText(seleccionada.getCodigoUnico());
        txtNombre.setText(seleccionada.getNombre());
        txtEdadMeses.setText(String.valueOf(seleccionada.getEdadMeses()));
        txtAlturaCm.setText(String.valueOf(seleccionada.getAlturaCm()));
        cmbEstado.setValue(seleccionada.getEstado());

        if (seleccionada instanceof Intercambiable intercambiable){
            chkIntercambio.setSelected(intercambiable.estaDisponibleParaIntercambio());
        }else{
            chkIntercambio.setSelected(false);
        }

        if (seleccionada instanceof PlantaInterior interior){
            txtEspecie.setText(interior.getEspecie());
            chkRequiereSombra.setSelected(interior.isRequiereSombra());
            cmbNivelRiego.setValue(null);
            chkEnFloracion.setSelected(false);
        }else if(seleccionada instanceof PlantaSuculenta suculenta){
            cmbNivelRiego.setValue(suculenta.getNivelRiego());
            chkEnFloracion.setSelected(suculenta.isEnFloracion());
            txtEspecie.clear();
            chkRequiereSombra.setSelected(false);
        }

        Encargado encargado = seleccionada.getEncargado();
        if(encargado != null){
            txtRutEncargado.setText(encargado.getRut());
            txtNombreEncargado.setText(encargado.getNombreCompleto());
            txtTelefonoEncargado.setText(encargado.getTelefono());
            txtCorreoEncargado.setText(encargado.getCorreo());
        }else{
            limpiarCamposEncargado();
        }
        btnGuardar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtCodigoUnico.requestFocus();
        mostrarInfo("Editando" + describir(seleccionada) + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void handleEliminar() {
        if(!hayDao()){
            return;
        }
        Planta seleccionada = tblPlantas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una planta de la tabla para eliminar.");
            return;
        }
        try{
            repository.eliminarPlanta(seleccionada.getId());
            if(enEdicion != null && enEdicion.getId() == seleccionada.getId()){
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionada) + " se eliminó correctamente.");
        }catch(PersistenciaException e){
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(
                PlantaInterior.TIPO,
                PlantaSuculenta.TIPO
        ));
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoPlanta.values()));
        cmbNivelRiego.setItems(FXCollections.observableArrayList("Escaso", "Moderado"));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoUnico()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEdad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEdadMeses()));
        colAltura.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAlturaCm()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEstado() != null ? c.getValue().getEstado().name() : ""));
        colEncargado.setCellValueFactory(c -> new SimpleStringProperty(formatearEncargado(c.getValue().getEncargado())));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(
                formatearCosto(c.getValue().calcularCostoMantenimiento())));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(formatearDetalle(c.getValue())));

        tblPlantas.setPlaceholder(new Label("No hay plantas para mostrar."));
        filteredData = new FilteredList<>(masterData, p -> true);
        tblPlantas.setItems(filteredData);

        txtBuscar.textProperty().addListener((obs, anterior, filtro) -> {
            String texto = (filtro == null) ? "" : filtro.trim().toLowerCase();
            filteredData.setPredicate(planta -> {
                if (texto.isEmpty()) return true;
                String encargado = (planta.getEncargado() != null)
                        ? planta.getEncargado().getNombreCompleto() + " " + planta.getEncargado().getRut()
                        : "";
                return planta.getCodigoUnico().toLowerCase().contains(texto)
                        || planta.getNombre().toLowerCase().contains(texto)
                        || planta.getTipo().toLowerCase().contains(texto)
                        || planta.getEstado().name().toLowerCase().contains(texto)
                        || encargado.toLowerCase().contains(texto);
            });
        });

        limpiarFormulario();
        cargarTabla();
    }

    private void cargarTabla(){
        if(!hayDao()){
            masterData.clear();
        return;
        }
        try{
            masterData.setAll(repository.listarPlantas());
        }catch(PersistenciaException e){
            masterData.clear();
            mostrarError("Error al leer la informacion: "+ e.getMessage());
        }
    }

    private boolean hayDao(){
        if (repository == null){
            mostrarError("Aún no hay una implementacion de PlantaDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Planta crearDesdeFormulario(){
        String tipo = cmbTipo.getValue();
        if (tipo == null){
            throw new IllegalArgumentException("Selecciona el tipo de planta.");
        }

        String codigoUnico = txtCodigoUnico.getText();
        String nombre = txtNombre.getText();
        int edadMeses = leerEntero(txtEdadMeses.getText(), "Edad(meses): debe ser un número entero.");
        double alturaCm = leerDecimal(txtAlturaCm.getText(), "Altura(cm): debe ser un número.");
        EstadoPlanta estado = cmbEstado.getValue();
        boolean intercambio = chkIntercambio.isSelected();

        Encargado encargado = new Encargado(
                txtRutEncargado.getText(),
                txtNombreEncargado.getText(),
                txtTelefonoEncargado.getText(),
                txtCorreoEncargado.getText()
        );

        if(PlantaInterior.TIPO.equals(tipo)){
            return new PlantaInterior(
                    codigoUnico, nombre, edadMeses, alturaCm, estado, encargado, txtEspecie.getText(),
                    chkRequiereSombra.isSelected(), intercambio
            );
        }
        return new PlantaSuculenta(
                codigoUnico, nombre, edadMeses, alturaCm, estado, encargado,
                chkEnFloracion.isSelected(), cmbNivelRiego.getValue(), intercambio
        );
    }

    private int leerEntero(String texto, String mensajeError){
        try{
            return Integer.parseInt(texto.trim());
        }catch(NumberFormatException | NullPointerException e){
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError){
        try{
            return Double.parseDouble(texto.trim().replace(',', '.'));
        }catch (NumberFormatException | NullPointerException e){
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo(){
        boolean esInterior = PlantaInterior.TIPO.equals(cmbTipo.getValue());
        boolean esSuculenta = PlantaSuculenta.TIPO.equals(cmbTipo.getValue());

        boxInterior.setDisable(!esInterior);
        txtEspecie.setDisable(!esInterior);
        chkRequiereSombra.setDisable(!esInterior);

        boxSuculenta.setDisable(!esSuculenta);
        cmbNivelRiego.setDisable(!esSuculenta);
        chkEnFloracion.setDisable(!esSuculenta);
    }

    private void limpiarFormulario(){
        enEdicion = null;
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        txtCodigoUnico.clear();
        txtNombre.clear();
        txtEdadMeses.clear();
        txtAlturaCm.clear();
        cmbEstado.setValue(null);
        chkIntercambio.setSelected(false);

        txtEspecie.clear();
        chkRequiereSombra.setSelected(false);
        cmbNivelRiego.setValue(null);
        chkEnFloracion.setSelected(false);

        limpiarCamposEncargado();

        btnGuardar.setText("Registrar Planta");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tblPlantas.getSelectionModel().clearSelection();
    }

    private void limpiarCamposEncargado(){
        txtRutEncargado.clear();
        txtNombreEncargado.clear();
        txtTelefonoEncargado.clear();
        txtCorreoEncargado.clear();
    }

    private String formatearEncargado(Encargado encargado){
        if(encargado == null){
            return "";
        }
        if(encargado.getNombreCompleto() != null && !encargado.getNombreCompleto().isBlank()){
            return encargado.getNombreCompleto() + " ("+ encargado.getRut() + ")";
        }
        return encargado.getRut() != null ? encargado.getRut() : "";
    }

    private String formatearDetalle(Planta planta){
        String intercambio = (planta instanceof Intercambiable inter && inter.estaDisponibleParaIntercambio())
                ? "Intercambio: Si"
                : "Intercambio: No";

        if(planta instanceof PlantaInterior interior){
            return interior.getEspecie() + (interior.isRequiereSombra() ? " ▸ Sombra" : " ▸ Luz") + " ▸ " + intercambio;
        }
        if(planta instanceof PlantaSuculenta suculenta){
            return "Riego: " +suculenta.getNivelRiego()+(suculenta.isEnFloracion() ? " ▸ Floración" : "") + " ▸ "+ intercambio;
        }
        return intercambio;
    }

    private String describir(Planta planta){
        return planta.getCodigoUnico() + " (" + planta.getTipo() + " )";
    }

    private String formatearCosto(double costo){
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje){ mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");}

    private void mostrarInfo(String mensaje){ mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");}

    private void mostrarError(String mensaje){
        mostrarMensaje(mensaje, "#fbeeee","#e0a3a3","#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto){
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo + "; -fx-border-color: " + borde+ "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
