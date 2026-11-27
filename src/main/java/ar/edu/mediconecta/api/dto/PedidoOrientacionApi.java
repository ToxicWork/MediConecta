package ar.edu.mediconecta.api.dto;

/**
 * Cuerpo de {@code POST /api/v1/orientacion}: lo que le pasa al paciente, en sus palabras (hasta 500 caracteres). Clase
 * con setters (y no un record) para que JSON-B la lea; cualquier otro campo del JSON se ignora (mass assignment).
 */
public class PedidoOrientacionApi {

    private String motivo;

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
