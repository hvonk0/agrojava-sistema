package agrojava;

import java.util.Locale;

public final class Formatador {
    private Formatador() {
    }

    public static String numero(double valor) {
        if (valor == Math.rint(valor)) {
            return String.format(Locale.US, "%.0f", valor);
        }
        return String.format(Locale.US, "%.1f", valor);
    }

    public static String decimal(double valor) {
        return String.format(Locale.US, "%.1f", valor);
    }

    public static double converterNumero(String texto) {
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }
}
