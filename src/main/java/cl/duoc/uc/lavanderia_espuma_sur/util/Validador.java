package cl.duoc.uc.lavanderia_espuma_sur.util;

import java.time.LocalDate;

// Validaciones del proyecto. Si un dato es incorrecto se lanza IllegalArgumentException
public final class Validador {

    private Validador() {
    }

    // Acepta 12.345.678-5 o 12345678-5 y devuelve el RUT sin puntos
    public static String validarRut(String rut) {
        String limpio = validarTexto(rut, "El RUT").replace(".", "").toUpperCase();
        if (!limpio.matches("\\d{7,8}-[\\dK]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-5");
        }
        String[] partes = limpio.split("-");
        if (calcularDigitoVerificador(partes[0]) != partes[1].charAt(0)) {
            throw new IllegalArgumentException("El dígito verificador del RUT no es correcto");
        }
        return limpio;
    }

    // Cálculo del dígito verificador (módulo 11)
    private static char calcularDigitoVerificador(String numero) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(numero.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return Character.forDigit(resto, 10);
    }

    public static String validarNombreCompleto(String nombre) {
        String limpio = validarTexto(nombre, "El nombre completo");
        if (limpio.length() > 80 || !limpio.matches("[\\p{L} '\\-]+")) {
            throw new IllegalArgumentException("El nombre solo admite letras y hasta 80 caracteres");
        }
        return limpio;
    }

    public static String validarTelefono(String telefono) {
        String limpio = validarTexto(telefono, "El teléfono");
        if (!limpio.matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos");
        }
        return limpio;
    }

    // Identificador único (C5): LV-0001
    public static String validarCodigoPedido(String codigo) {
        String limpio = validarTexto(codigo, "El código");
        if (!limpio.matches("LV-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato LV-0001");
        }
        return limpio;
    }

    public static String validarDescripcion(String descripcion) {
        String limpio = validarTexto(descripcion, "La descripción");
        if (limpio.length() < 3 || limpio.length() > 40) {
            throw new IllegalArgumentException("La descripción debe tener de 3 a 40 caracteres");
        }
        return limpio;
    }

    public static LocalDate validarFechaIngreso(LocalDate fecha) {
        if (fecha == null || fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de ingreso es obligatoria y no puede ser futura");
        }
        return fecha;
    }

    public static int validarCantidadPiezas(int cantidad) {
        validarRango(cantidad, 1, 50, "La cantidad de piezas");
        return cantidad;
    }

    public static double validarPesoKilos(double kilos) {
        validarRango(kilos, 1, 30, "El peso en kilos");
        return kilos;
    }

    public static int validarPlazas(int plazas) {
        validarRango(plazas, 1, 3, "Las plazas");
        return plazas;
    }

    public static double validarMetrosCuadrados(double metros) {
        validarRango(metros, 1, 40, "Los metros cuadrados");
        return metros;
    }

    private static String validarTexto(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + ": dato obligatorio");
        }
        return texto.trim();
    }

    private static void validarRango(double valor, int minimo, int maximo, String campo) {
        if (!(valor >= minimo && valor <= maximo)) {
            throw new IllegalArgumentException(campo + ": el valor debe estar entre " + minimo + " y " + maximo);
        }
    }
}