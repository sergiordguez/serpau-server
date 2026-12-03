package app.serpau.compartido;

public final class Textos {

    private Textos() {
    }

    /** Quita espacios sobrantes y convierte las cadenas vacías en null. */
    public static String limpiar(String texto) {
        if (texto == null) {
            return null;
        }
        String recortado = texto.strip();
        return recortado.isEmpty() ? null : recortado;
    }
}
