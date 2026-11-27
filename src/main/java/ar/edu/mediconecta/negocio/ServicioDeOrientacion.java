package ar.edu.mediconecta.negocio;

import ar.edu.mediconecta.integracion.ia.OrientacionGateway;
import ar.edu.mediconecta.modelo.Profesional;
import ar.edu.mediconecta.negocio.orientacion.LimiteDeConsultasDeIa;
import ar.edu.mediconecta.negocio.orientacion.Orientador;
import ar.edu.mediconecta.negocio.orientacion.ResultadoOrientacion;
import ar.edu.mediconecta.negocio.orientacion.SaneadorDeMotivo;
import jakarta.annotation.Resource;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;

import java.util.List;
import java.util.logging.Logger;

/**
 * Orientación con IA (HU-11, ADR-0025): el paciente cuenta qué le pasa y el asistente le sugiere con qué especialidad
 * sacar turno, entre las de la cartilla. Sólo para pacientes, con un límite de consultas por paciente. El motivo es un
 * dato de salud: no se guarda ni se escribe en el log (Ley 25.326, SEC-D02).
 *
 * <p>{@code NOT_SUPPORTED}: no toca la base salvo para leer la cartilla, y no tiene sentido tener una transacción
 * abierta mientras se espera al proveedor de IA (hasta 5 s).
 */
@Stateless
@RolesAllowed("PACIENTE")
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ServicioDeOrientacion {

    private static final Logger LOG = Logger.getLogger(ServicioDeOrientacion.class.getName());

    @Inject
    private OrientacionGateway gateway;

    @Inject
    private ServicioDeAgenda agenda;

    @Inject
    private LimiteDeConsultasDeIa limite;

    @Resource
    private SessionContext contexto;

    public ResultadoOrientacion orientar(String motivo) {
        SaneadorDeMotivo.sanear(motivo); // un motivo inválido no gasta una consulta
        limite.registrar(contexto.getCallerPrincipal().getName());
        List<String> especialidades = agenda.profesionales().stream().map(Profesional::getEspecialidad).toList();
        long inicio = System.nanoTime();
        ResultadoOrientacion resultado = new Orientador(gateway).orientar(motivo, especialidades);
        long milis = (System.nanoTime() - inicio) / 1_000_000;
        LOG.info(() -> "Orientación: fuente " + resultado.fuente() + " en " + milis + " ms"
                + (resultado.detalle() == null ? "" : " (" + resultado.detalle() + ")"));
        return resultado;
    }

    /** Los profesionales de la cartilla con esa especialidad, para ofrecérselos al paciente. */
    public List<Profesional> profesionalesDe(String especialidad) {
        if (especialidad == null) {
            return List.of();
        }
        String buscada = SaneadorDeMotivo.normalizar(especialidad);
        return agenda.profesionales().stream()
                .filter(p -> SaneadorDeMotivo.normalizar(p.getEspecialidad()).equals(buscada))
                .toList();
    }
}
