package ar.edu.mediconecta.negocio.orientacion;

/** De dónde sale la sugerencia que ve el paciente. */
public enum FuenteDeOrientacion {

    /** El modelo de IA respondió y su respuesta pasó todas las validaciones. */
    IA("Sugerencia del asistente con IA"),
    /** El fallback: el modelo no respondió a tiempo o su respuesta no pasó las validaciones. */
    REGLAS("Sugerencia automática por palabras clave");

    private final String etiqueta;

    FuenteDeOrientacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
