package cl.nexotech.util;

import cl.nexotech.exception.ValidacionException;

import java.util.List;
import java.util.regex.Pattern;

public final class Validador {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^NX-\\d{4}$");
    private static final Pattern PATRON_RUT = Pattern.compile("^\\d{7,8}-[0-9Kk]$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^\\d{9}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    private Validador() {
    }

    public static String validarTextoObligatorio(String valor, String nombreCampo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        return valor.trim();
    }

    public static String validarCodigoEquipo(String codigo) throws ValidacionException {
        String limpio = validarTextoObligatorio(codigo, "Codigo").toUpperCase();
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw new ValidacionException("El codigo debe tener formato NX-0000 (ejemplo: NX-1045).");
        }
        return limpio;
    }

    public static String validarRut(String rut) throws ValidacionException {
        String limpio = validarTextoObligatorio(rut, "RUT").toUpperCase();
        if (!PATRON_RUT.matcher(limpio).matches()) {
            throw new ValidacionException("El RUT debe ingresarse sin puntos y con guion (ejemplo: 18456123-K).");
        }
        return limpio;
    }

    public static String validarTelefono(String telefono) throws ValidacionException {
        String limpio = validarTextoObligatorio(telefono, "Telefono");
        if (!PATRON_TELEFONO.matcher(limpio).matches()) {
            throw new ValidacionException("El telefono debe contener exactamente 9 digitos numericos.");
        }
        return limpio;
    }

    public static String validarCorreo(String correo) throws ValidacionException {
        String limpio = validarTextoObligatorio(correo, "Correo");
        if (!PATRON_CORREO.matcher(limpio).matches()) {
            throw new ValidacionException("Ingrese un correo electronico valido (ejemplo: cliente@correo.cl).");
        }
        return limpio;
    }

    public static int validarEnteroEnRango(String texto, int min, int max, String nombreCampo) throws ValidacionException {
        String limpio = validarTextoObligatorio(texto, nombreCampo);
        try {
            int numero = Integer.parseInt(limpio);
            if (numero < min || numero > max) {
                throw new ValidacionException("El campo '" + nombreCampo + "' debe estar entre " + min + " y " + max + ".");
            }
            return numero;
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo '" + nombreCampo + "' debe ser un numero entero valido.");
        }
    }

    public static double validarDecimalEnRango(String texto, double min, double max, String nombreCampo) throws ValidacionException {
        String limpio = validarTextoObligatorio(texto, nombreCampo).replace(",", ".");
        try {
            double numero = Double.parseDouble(limpio);
            if (numero < min || numero > max) {
                throw new ValidacionException("El campo '" + nombreCampo + "' debe estar entre " + formatearPesos(min) + " y " + formatearPesos(max) + ".");
            }
            return numero;
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo '" + nombreCampo + "' debe ser un numero valido.");
        }
    }

    public static String validarOpcion(String valor, List<String> opcionesValidas, String nombreCampo) throws ValidacionException {
        if (valor == null || !opcionesValidas.contains(valor)) {
            throw new ValidacionException("Debe seleccionar una opcion valida para '" + nombreCampo + "'.");
        }
        return valor;
    }

    public static String formatearPesos(double monto) {
        return "$" + String.format("%,.0f", monto).replace(',', '.');
    }
}
