package ar.edu.mediconecta.negocio.orientacion;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;

import java.time.Clock;
import java.time.Duration;

/**
 * El límite del asistente en el servidor: 10 consultas cada 10 minutos por paciente. {@code @Typed}: se inyecta por
 * esta clase, que tiene el constructor sin argumentos que necesita el proxy de CDI.
 */
@ApplicationScoped
@Typed(LimiteDeConsultasDeIa.class)
public class LimiteDeConsultasDeIa extends LimiteDeConsultas {

    public static final int MAXIMO = 10;
    public static final Duration VENTANA = Duration.ofMinutes(10);

    public LimiteDeConsultasDeIa() {
        super(MAXIMO, VENTANA, Clock.systemUTC());
    }
}
