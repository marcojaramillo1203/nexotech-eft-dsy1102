package cl.nexotech.controller;

import cl.nexotech.exception.ValidacionException;
import cl.nexotech.model.Equipo;
import cl.nexotech.util.Validador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.stage.Stage;

public class DetalleEquipoController {

    @FXML
    private Label lblCodigoTipo;

    @FXML
    private Label lblMarcaModelo;

    @FXML
    private Label lblEstado;

    @FXML
    private Label lblEspecificaciones;

    @FXML
    private Label lblGarantia;

    @FXML
    private Label lblClienteNombre;

    @FXML
    private Label lblClienteContacto;

    @FXML
    private Label lblPrecioBase;

    @FXML
    private Label lblPrecioFinal;

    @FXML
    private Slider sldDescuento;

    @FXML
    private Label lblPorcentajeDescuento;

    @FXML
    private Label lblPrecioConDescuento;

    private Equipo equipoActual;

    @FXML
    public void initialize() {
        sldDescuento.valueProperty().addListener((obs, anterior, nuevo) -> actualizarSimulacion(nuevo.doubleValue()));
    }

    public void cargarEquipo(Equipo equipo) {
        this.equipoActual = equipo;
        lblCodigoTipo.setText(equipo.getCodigo() + "  |  " + equipo.getTipo());
        lblMarcaModelo.setText(equipo.getMarcaModelo());
        lblEstado.setText(equipo.getEstadoEtiqueta());
        lblEspecificaciones.setText(equipo.obtenerDetalleTecnico());
        lblGarantia.setText(equipo.obtenerMesesGarantia() + " meses de garantia oficial");
        lblClienteNombre.setText(equipo.getCliente().getNombreCompleto() + " (" + equipo.getCliente().getRut() + ")");
        lblClienteContacto.setText("Tel: " + equipo.getCliente().getTelefono() + "  |  " + equipo.getCliente().getCorreo());
        lblPrecioBase.setText(Validador.formatearPesos(equipo.getPrecioBase()));
        lblPrecioFinal.setText(Validador.formatearPesos(equipo.calcularPrecioFinal()));
        actualizarSimulacion(sldDescuento.getValue());
    }

    private void actualizarSimulacion(double porcentaje) {
        int porcentajeEntero = (int) Math.round(porcentaje);
        lblPorcentajeDescuento.setText(porcentajeEntero + "%");
        if (equipoActual != null) {
            try {
                double totalConDescuento = equipoActual.calcularPrecioFinal(porcentajeEntero);
                lblPrecioConDescuento.setText(Validador.formatearPesos(totalConDescuento));
            } catch (ValidacionException e) {
                lblPrecioConDescuento.setText("-");
            }
        }
    }

    @FXML
    private void handleCerrar() {
        Stage stage = (Stage) lblCodigoTipo.getScene().getWindow();
        stage.close();
    }
}
