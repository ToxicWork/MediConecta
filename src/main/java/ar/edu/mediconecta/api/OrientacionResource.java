package ar.edu.mediconecta.api;

import ar.edu.mediconecta.api.dto.OrientacionApi;
import ar.edu.mediconecta.api.dto.PedidoOrientacionApi;
import ar.edu.mediconecta.negocio.ServicioDeOrientacion;
import ar.edu.mediconecta.negocio.orientacion.MotivoInvalidoException;
import ar.edu.mediconecta.negocio.orientacion.ResultadoOrientacion;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code POST /api/v1/orientacion}: el asistente con IA sugiere con qué especialidad sacar turno (HU-11, ADR-0025).
 * Sólo pacientes. 200 con la sugerencia (de la IA o del fallback por palabras clave), 422 si el motivo está vacío o es
 * largo, 429 si el paciente pasó el límite de consultas. Nunca devuelve el texto del modelo sin validar.
 */
@Path("/v1/orientacion")
@Stateless
@DeclareRoles({"PACIENTE", "PROFESIONAL", "ADMINISTRATIVO"})
@RolesAllowed("PACIENTE")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrientacionResource {

    @Inject
    private ServicioDeOrientacion orientacion;

    @POST
    public OrientacionApi orientar(PedidoOrientacionApi pedido) {
        if (pedido == null) {
            throw new MotivoInvalidoException("Enviá un JSON con el motivo de la consulta.");
        }
        ResultadoOrientacion resultado = orientacion.orientar(pedido.getMotivo());
        List<String> avisos = new ArrayList<>();
        avisos.add(ResultadoOrientacion.AVISO);
        if (resultado.emergencia()) {
            avisos.add(ResultadoOrientacion.AVISO_EMERGENCIA);
        }
        return new OrientacionApi(resultado.especialidad(), resultado.explicacion(), resultado.fuente().name(),
                resultado.emergencia(), avisos, resultado.detalle(),
                orientacion.profesionalesDe(resultado.especialidad()).stream().map(EnsambladorApi::profesional).toList());
    }
}
