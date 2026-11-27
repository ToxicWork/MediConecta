package ar.externos.consola;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Estado de los sistemas externos simulados. La consola de la demo lo cambia en caliente para
 * mostrar cómo reacciona MediConecta cuando un tercero se cae o responde lento.
 */
@ApplicationScoped
public class EstadoSimuladores {

    /** Comportamiento del sistema legado de la obra social. */
    /** AFILIADO_DE_BAJA: el legado responde, pero con un SOAP Fault de negocio (Client): el padrón lo dio de baja. */
    public enum ModoObraSocial { EN_LINEA, LENTO, CAIDO, AFILIADO_DE_BAJA }

    /** Qué responde la auditoría médica de la obra social a las solicitudes de autorización. */
    public enum ModoAutorizacion { APROBAR, RECHAZAR }

    public enum ModoServicio { EN_LINEA, CAIDO }

    /** La pasarela, además: SIN_REEMBOLSOS cobra bien pero responde 503 a los reembolsos (para provocar el D-06). */
    public enum ModoPasarela { EN_LINEA, CAIDO, SIN_REEMBOLSOS }

    /**
     * El proveedor de IA (orientación de especialidad). LENTO demora 8 s; MALICIOSO devuelve lo que devolvería un
     * modelo comprometido por una inyección de prompt: una especialidad que no está en la lista, las instrucciones del
     * sistema y un enlace. MediConecta tiene que descartar esa respuesta y usar su fallback.
     */
    public enum ModoIa { EN_LINEA, LENTO, CAIDO, MALICIOSO }

    private static final int MAXIMO_REGISTROS = 60;

    private volatile ModoObraSocial obraSocial = ModoObraSocial.EN_LINEA;
    private volatile ModoAutorizacion autorizaciones = ModoAutorizacion.APROBAR;
    private volatile ModoPasarela pasarela = ModoPasarela.EN_LINEA;
    private volatile ModoServicio videoconsulta = ModoServicio.EN_LINEA;
    private volatile ModoIa ia = ModoIa.EN_LINEA;
    private volatile long demoraAutorizacionMs = 1500;

    private final Deque<RegistroLlamada> registro = new ArrayDeque<>();

    public synchronized void registrar(String sistema, String operacion, String resultado) {
        registro.addFirst(new RegistroLlamada(LocalDateTime.now(), sistema, operacion, resultado));
        while (registro.size() > MAXIMO_REGISTROS) {
            registro.removeLast();
        }
    }

    public synchronized List<RegistroLlamada> getRegistro() {
        return new ArrayList<>(registro);
    }

    public ModoObraSocial getObraSocial() {
        return obraSocial;
    }

    public void setObraSocial(ModoObraSocial obraSocial) {
        this.obraSocial = obraSocial;
    }

    public ModoAutorizacion getAutorizaciones() {
        return autorizaciones;
    }

    public void setAutorizaciones(ModoAutorizacion autorizaciones) {
        this.autorizaciones = autorizaciones;
    }

    public ModoPasarela getPasarela() {
        return pasarela;
    }

    public void setPasarela(ModoPasarela pasarela) {
        this.pasarela = pasarela;
    }

    public ModoServicio getVideoconsulta() {
        return videoconsulta;
    }

    public void setVideoconsulta(ModoServicio videoconsulta) {
        this.videoconsulta = videoconsulta;
    }

    public ModoIa getIa() {
        return ia;
    }

    public void setIa(ModoIa ia) {
        this.ia = ia;
    }

    public long getDemoraAutorizacionMs() {
        return demoraAutorizacionMs;
    }

    public void setDemoraAutorizacionMs(long demoraAutorizacionMs) {
        this.demoraAutorizacionMs = Math.max(0, Math.min(demoraAutorizacionMs, 20_000));
    }

    public record RegistroLlamada(LocalDateTime cuando, String sistema, String operacion, String resultado) {
    }
}
