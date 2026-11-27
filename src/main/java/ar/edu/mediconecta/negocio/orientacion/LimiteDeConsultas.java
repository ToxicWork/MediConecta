package ar.edu.mediconecta.negocio.orientacion;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ventana deslizante por usuario: como máximo {@code maximo} consultas al asistente cada {@code ventana}. Acota el
 * gasto y el abuso del modelo (OWASP Top 10 para LLM: LLM10). Vive en memoria: alcanza para un solo servidor, y un
 * reinicio sólo hace que el límite empiece de nuevo. Cada actualización es atómica ({@code ConcurrentHashMap.compute}),
 * sin bloques sincronizados.
 */
public class LimiteDeConsultas {

    private final int maximo;
    private final Duration ventana;
    private final Clock reloj;
    private final Map<String, List<Instant>> consultas = new ConcurrentHashMap<>();

    public LimiteDeConsultas(int maximo, Duration ventana, Clock reloj) {
        this.maximo = maximo;
        this.ventana = ventana;
        this.reloj = reloj;
    }

    /**
     * Registra una consulta del usuario.
     *
     * @throws DemasiadasConsultasException si ya hizo {@code maximo} consultas dentro de la ventana
     */
    public void registrar(String usuario) {
        Instant ahora = reloj.instant();
        Instant desde = ahora.minus(ventana);
        Duration[] espera = new Duration[1];
        consultas.compute(usuario, (clave, anteriores) -> {
            List<Instant> vigentes = new ArrayList<>();
            if (anteriores != null) {
                anteriores.stream().filter(cuando -> cuando.isAfter(desde)).forEach(vigentes::add);
            }
            if (vigentes.size() >= maximo) {
                espera[0] = Duration.between(ahora, vigentes.get(0).plus(ventana));
                return vigentes;
            }
            vigentes.add(ahora);
            return vigentes;
        });
        if (espera[0] != null) {
            throw new DemasiadasConsultasException(espera[0]);
        }
    }
}
