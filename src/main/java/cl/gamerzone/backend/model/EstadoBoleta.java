package cl.gamerzone.backend.model;

public enum EstadoBoleta {
    EMITIDA("Emitida"),
    DEVUELTA("Devuelta"),
    ANULADA("Anulada");

    private final String etiqueta;

    EstadoBoleta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
