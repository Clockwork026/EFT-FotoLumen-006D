package cl.duoc.fotolumen.controller;

import cl.duoc.fotolumen.dao.PersistenciaException;
import cl.duoc.fotolumen.model.Cliente;
import cl.duoc.fotolumen.model.Producto;
import cl.duoc.fotolumen.model.ReservaFoto;
import cl.duoc.fotolumen.model.Retrato;
import cl.duoc.fotolumen.repository.ClienteRepository;
import cl.duoc.fotolumen.repository.ReservaFotoRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador principal de la interfaz JavaFX de FotoLumen.
 * Conecta la vista FXML con los repositorios de clientes y reservas.
 */
public class MainController {

    // Indicadores superiores
    @FXML private Label lblTotalClientes;
    @FXML private Label lblTotalReservas;
    @FXML private Label lblIngresosActivos;

    // Formulario Reservas
    @FXML private TextField txtReservaCodigo;
    @FXML private ComboBox<Cliente> cmbReservaCliente;
    @FXML private ComboBox<String> cmbTipoServicio;
    @FXML private DatePicker dpFechaSesion;
    @FXML private TextField txtValorBase;
    @FXML private ComboBox<String> cmbEstadoReserva;

    // Campos dinamicos por subclase
    @FXML private VBox boxCamposRetrato;
    @FXML private TextField txtCantidadPersonas;
    @FXML private CheckBox chkMaquillaje;

    @FXML private VBox boxCamposProducto;
    @FXML private TextField txtCantidadProductos;
    @FXML private CheckBox chkFondoPersonalizado;

    // Filtros y Tabla Reservas
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TableView<ReservaFoto> tblReservas;
    @FXML private TableColumn<ReservaFoto, String> colResCodigo;
    @FXML private TableColumn<ReservaFoto, String> colResCliente;
    @FXML private TableColumn<ReservaFoto, String> colResTipo;
    @FXML private TableColumn<ReservaFoto, String> colResFecha;
    @FXML private TableColumn<ReservaFoto, Number> colResBase;
    @FXML private TableColumn<ReservaFoto, Number> colResTotal;
    @FXML private TableColumn<ReservaFoto, String> colResEstado;

    // Formulario y Tabla Clientes
    @FXML private TextField txtClienteCodigo;
    @FXML private TextField txtClienteNombre;
    @FXML private TextField txtClienteCorreo;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colCliCodigo;
    @FXML private TableColumn<Cliente, String> colCliNombre;
    @FXML private TableColumn<Cliente, String> colCliCorreo;

    private ClienteRepository clienteRepository;
    private ReservaFotoRepository reservaRepository;

    private final ObservableList<Cliente> clientesObservable = FXCollections.observableArrayList();
    private final ObservableList<ReservaFoto> reservasObservable = FXCollections.observableArrayList();
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTablas();
        configurarListeners();

        try {
            clienteRepository = new ClienteRepository();
            reservaRepository = new ReservaFotoRepository();
            refrescarDatosEnPantalla();
            prepararNuevoCliente();
            prepararNuevaReserva();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexion",
                    "No se pudo conectar con MySQL. Verifica que XAMPP (MySQL) este encendido y la base fotolumen_db exista.\n\nDetalle: " + e.getMessage());
        }
    }

    private void configurarCombos() {
        cmbTipoServicio.setItems(FXCollections.observableArrayList("RETRATO", "PRODUCTO"));
        cmbTipoServicio.setValue("RETRATO");

        cmbEstadoReserva.setItems(FXCollections.observableArrayList("PENDIENTE", "CONFIRMADA", "FINALIZADA", "CANCELADA"));
        cmbEstadoReserva.setValue("PENDIENTE");

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("TODOS", "RETRATO", "PRODUCTO"));
        cmbFiltroTipo.setValue("TODOS");

        cmbFiltroEstado.setItems(FXCollections.observableArrayList("TODOS", "PENDIENTE", "CONFIRMADA", "FINALIZADA", "CANCELADA"));
        cmbFiltroEstado.setValue("TODOS");
    }

    private void configurarTablas() {
        colCliCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colCliNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colCliCorreo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCorreo()));
        tblClientes.setItems(clientesObservable);

        colResCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colResCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCliente().getNombre()));
        colResTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoServicio()));
        colResFecha.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFechaSesion().toString()));
        colResBase.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getValorBase()));
        colResTotal.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().calcularTotal()));
        colResEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        tblReservas.setItems(reservasObservable);
    }

    private void configurarListeners() {
        cmbTipoServicio.valueProperty().addListener((obs, anterior, nuevo) -> actualizarVisibilidadSubclase(nuevo));

        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltrosReservas());
        cmbFiltroEstado.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltrosReservas());

        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, clienteSel) -> {
            if (clienteSel != null) {
                txtClienteCodigo.setText(clienteSel.getCodigo());
                txtClienteNombre.setText(clienteSel.getNombre());
                txtClienteCorreo.setText(clienteSel.getCorreo());
            }
        });

        tblReservas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, reservaSel) -> {
            if (reservaSel != null) {
                cargarReservaEnFormulario(reservaSel);
            }
        });
    }

    private void actualizarVisibilidadSubclase(String tipoServicio) {
        boolean esRetrato = "RETRATO".equalsIgnoreCase(tipoServicio);
        boxCamposRetrato.setVisible(esRetrato);
        boxCamposRetrato.setManaged(esRetrato);
        boxCamposProducto.setVisible(!esRetrato);
        boxCamposProducto.setManaged(!esRetrato);
    }

    private void refrescarDatosEnPantalla() {
        if (clienteRepository == null || reservaRepository == null) {
            return;
        }
        clientesObservable.setAll(clienteRepository.obtenerTodos());
        cmbReservaCliente.setItems(clientesObservable);
        aplicarFiltrosReservas();
        actualizarIndicadores();
    }

    private void aplicarFiltrosReservas() {
        if (reservaRepository == null) {
            return;
        }
        reservasObservable.setAll(reservaRepository.filtrarPorTipoYEstado(
                cmbFiltroTipo.getValue(),
                cmbFiltroEstado.getValue()
        ));
    }

    private void actualizarIndicadores() {
        lblTotalClientes.setText(String.valueOf(clienteRepository.obtenerTodos().size()));
        lblTotalReservas.setText(String.valueOf(reservaRepository.obtenerTodas().size()));
        lblIngresosActivos.setText(formatoMoneda.format(reservaRepository.calcularIngresosTotalesActivos()));
    }

    // ==================== ACCIONES DE RESERVAS ====================

    @FXML
    private void handleRegistrarReserva() {
        try {
            ReservaFoto nuevaReserva = construirReservaDesdeFormulario(reservaRepository.generarSiguienteCodigo());
            reservaRepository.registrar(nuevaReserva);
            refrescarDatosEnPantalla();
            prepararNuevaReserva();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Reserva Registrada",
                    "Se registro correctamente la reserva " + nuevaReserva.getCodigo() +
                            "\nTotal calculado: " + formatoMoneda.format(nuevaReserva.calcularTotal()));
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion de Reserva", e.getMessage());
        }
    }

    @FXML
    private void handleActualizarReserva() {
        ReservaFoto seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion Requerida", "Selecciona una reserva de la tabla para actualizar.");
            return;
        }
        try {
            ReservaFoto actualizada = construirReservaDesdeFormulario(seleccionada.getCodigo());
            reservaRepository.actualizar(actualizada);
            refrescarDatosEnPantalla();
            prepararNuevaReserva();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Reserva Actualizada",
                    "La reserva " + actualizada.getCodigo() + " fue actualizada correctamente.");
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error al Actualizar", e.getMessage());
        }
    }

    @FXML
    private void handleEliminarReserva() {
        ReservaFoto seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion Requerida", "Selecciona una reserva de la tabla para eliminar.");
            return;
        }

        Optional<ButtonType> confirmacion = mostrarConfirmacion("Eliminar Reserva",
                "¿Seguro que deseas eliminar la reserva " + seleccionada.getCodigo() + "?");
        if (confirmacion.isPresent() && confirmacion.get() == ButtonType.OK) {
            try {
                reservaRepository.eliminar(seleccionada.getCodigo());
                refrescarDatosEnPantalla();
                prepararNuevaReserva();
            } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleVerResumenReserva() {
        ReservaFoto seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion Requerida", "Selecciona una reserva de la tabla para ver su resumen.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle Polimorfico de Reserva", seleccionada.obtenerResumen());
    }

    @FXML
    private void handleLimpiarFormularioReserva() {
        prepararNuevaReserva();
    }

    private void prepararNuevaReserva() {
        tblReservas.getSelectionModel().clearSelection();
        if (reservaRepository != null) {
            txtReservaCodigo.setText(reservaRepository.generarSiguienteCodigo());
        }
        cmbReservaCliente.getSelectionModel().clearSelection();
        cmbTipoServicio.setValue("RETRATO");
        dpFechaSesion.setValue(LocalDate.now().plusDays(1));
        txtValorBase.clear();
        cmbEstadoReserva.setValue("PENDIENTE");
        txtCantidadPersonas.clear();
        chkMaquillaje.setSelected(false);
        txtCantidadProductos.clear();
        chkFondoPersonalizado.setSelected(false);
    }

    private void cargarReservaEnFormulario(ReservaFoto reserva) {
        txtReservaCodigo.setText(reserva.getCodigo());
        cmbReservaCliente.setValue(reserva.getCliente());
        cmbTipoServicio.setValue(reserva.getTipoServicio());
        dpFechaSesion.setValue(reserva.getFechaSesion());
        txtValorBase.setText(String.valueOf(reserva.getValorBase()));
        cmbEstadoReserva.setValue(reserva.getEstado());

        if (reserva instanceof Retrato retrato) {
            txtCantidadPersonas.setText(String.valueOf(retrato.getCantidadPersonas()));
            chkMaquillaje.setSelected(retrato.isIncluyeMaquillaje());
            txtCantidadProductos.clear();
            chkFondoPersonalizado.setSelected(false);
        } else if (reserva instanceof Producto producto) {
            txtCantidadProductos.setText(String.valueOf(producto.getCantidadProductos()));
            chkFondoPersonalizado.setSelected(producto.isFondoPersonalizado());
            txtCantidadPersonas.clear();
            chkMaquillaje.setSelected(false);
        }
    }

    private ReservaFoto construirReservaDesdeFormulario(String codigo) {
        Cliente cliente = cmbReservaCliente.getValue();
        if (cliente == null) {
            throw new IllegalArgumentException("Debes seleccionar un cliente para la reserva.");
        }
        LocalDate fecha = dpFechaSesion.getValue();
        if (fecha == null) {
            throw new IllegalArgumentException("Debes seleccionar una fecha de sesion valida.");
        }
        int valorBase = parsearEnteroPositivo(txtValorBase.getText(), "El valor base debe ser un numero entero mayor a 0.");
        String estado = cmbEstadoReserva.getValue();
        String tipoServicio = cmbTipoServicio.getValue();

        if ("RETRATO".equalsIgnoreCase(tipoServicio)) {
            int personas = parsearEnteroPositivo(txtCantidadPersonas.getText(), "La cantidad de personas debe ser un numero entero mayor a 0.");
            return new Retrato(codigo, cliente, fecha, valorBase, estado, personas, chkMaquillaje.isSelected());
        } else {
            int productos = parsearEnteroPositivo(txtCantidadProductos.getText(), "La cantidad de productos debe ser un numero entero mayor a 0.");
            return new Producto(codigo, cliente, fecha, valorBase, estado, productos, chkFondoPersonalizado.isSelected());
        }
    }

    // ==================== ACCIONES DE CLIENTES ====================

    @FXML
    private void handleRegistrarCliente() {
        try {
            Cliente nuevo = new Cliente(
                    clienteRepository.generarSiguienteCodigo(),
                    txtClienteNombre.getText(),
                    txtClienteCorreo.getText()
            );
            clienteRepository.registrar(nuevo);
            refrescarDatosEnPantalla();
            prepararNuevoCliente();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente Registrado",
                    "Cliente " + nuevo.getNombre() + " registrado con codigo " + nuevo.getCodigo() + ".");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion de Cliente", e.getMessage());
        }
    }

    @FXML
    private void handleActualizarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion Requerida", "Selecciona un cliente de la tabla para actualizar.");
            return;
        }
        try {
            Cliente actualizado = new Cliente(
                    seleccionado.getCodigo(),
                    txtClienteNombre.getText(),
                    txtClienteCorreo.getText()
            );
            clienteRepository.actualizar(actualizado);
            reservaRepository.recargarDesdeBD();
            refrescarDatosEnPantalla();
            prepararNuevoCliente();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente Actualizado", "Datos del cliente actualizados correctamente.");
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error al Actualizar", e.getMessage());
        }
    }

    @FXML
    private void handleEliminarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion Requerida", "Selecciona un cliente de la tabla para eliminar.");
            return;
        }
        if (reservaRepository.clienteTieneReservas(seleccionado.getCodigo())) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operacion Bloqueada",
                    "No se puede eliminar al cliente " + seleccionado.getNombre() + " porque tiene reservas registradas.");
            return;
        }

        Optional<ButtonType> confirmacion = mostrarConfirmacion("Eliminar Cliente",
                "¿Seguro que deseas eliminar al cliente " + seleccionado.getNombre() + "?");
        if (confirmacion.isPresent() && confirmacion.get() == ButtonType.OK) {
            try {
                clienteRepository.eliminar(seleccionado.getCodigo());
                refrescarDatosEnPantalla();
                prepararNuevoCliente();
            } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleLimpiarFormularioCliente() {
        prepararNuevoCliente();
    }

    private void prepararNuevoCliente() {
        tblClientes.getSelectionModel().clearSelection();
        if (clienteRepository != null) {
            txtClienteCodigo.setText(clienteRepository.generarSiguienteCodigo());
        }
        txtClienteNombre.clear();
        txtClienteCorreo.clear();
    }

    // ==================== UTILIDADES ====================

    @FXML
    private void handleRecargarTodo() {
        try {
            clienteRepository.recargarDesdeBD();
            reservaRepository.recargarDesdeBD();
            refrescarDatosEnPantalla();
            prepararNuevoCliente();
            prepararNuevaReserva();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Sincronizacion Completa", "Datos recargados correctamente desde MySQL.");
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexion", e.getMessage());
        }
    }

    private int parsearEnteroPositivo(String texto, String mensajeError) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor <= 0) {
                throw new IllegalArgumentException(mensajeError);
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private Optional<ButtonType> mostrarConfirmacion(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        return alerta.showAndWait();
    }
}