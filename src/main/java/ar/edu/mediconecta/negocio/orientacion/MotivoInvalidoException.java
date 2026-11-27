package ar.edu.mediconecta.negocio.orientacion;

import ar.edu.mediconecta.modelo.ErrorDeNegocioException;

/** El motivo de la orientación está vacío o es demasiado largo. La API responde 422 {@code datos_invalidos}. */
public class MotivoInvalidoException extends ErrorDeNegocioException {

    public MotivoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
