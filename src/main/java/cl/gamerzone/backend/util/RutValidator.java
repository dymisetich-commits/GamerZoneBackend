package cl.gamerzone.backend.util;

public final class RutValidator {

    private RutValidator() {
    }

    public static String normalizar(String rut) {
        if (rut == null) {
            return "";
        }
        return rut.replaceAll("[^0-9kK]", "").toLowerCase();
    }

    public static String formatear(String rut) {
        String limpio = normalizar(rut).toUpperCase();
        if (limpio.length() <= 1) {
            return limpio;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        String dv = limpio.substring(limpio.length() - 1);
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            sb.insert(0, cuerpo.charAt(i));
            count++;
            if (count % 3 == 0 && i != 0) {
                sb.insert(0, '.');
            }
        }
        return sb + "-" + dv;
    }

    public static boolean esValido(String rut) {
        if (rut == null || rut.isBlank()) {
            return false;
        }
        String limpio = rut.replaceAll("[^0-9kK]", "").toUpperCase();
        if (limpio.length() < 8) {
            return false;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dvIngresado = limpio.charAt(limpio.length() - 1);

        if (!cuerpo.matches("\\d+")) {
            return false;
        }

        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int dvCalculado = 11 - (suma % 11);
        char dvEsperado;
        if (dvCalculado == 11) {
            dvEsperado = '0';
        } else if (dvCalculado == 10) {
            dvEsperado = 'K';
        } else {
            dvEsperado = Character.forDigit(dvCalculado, 10);
        }

        return dvIngresado == dvEsperado;
    }
}
