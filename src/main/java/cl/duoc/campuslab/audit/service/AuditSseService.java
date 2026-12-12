
package cl.duoc.campuslab.audit.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class AuditSseService {

    private static final Logger log =
            LoggerFactory.getLogger(AuditSseService.class);

    // Conexiones SSE activas.
    private final CopyOnWriteArrayList<SseEmitter> emitters =
            new CopyOnWriteArrayList<>();

    // ==========================================
    // CREAR CONEXION SSE
    // ==========================================

    public SseEmitter subscribe() {

        // 30 minutos. El frontend podrá reconectar.
        SseEmitter emitter = new SseEmitter(1800000L);

        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));

        emitter.onTimeout(() -> emitters.remove(emitter));

        emitter.onError(error -> {
            emitters.remove(emitter);
            log.debug("Conexion SSE finalizada: {}", error.getMessage());
        });

        try {

            synchronized (emitter) {
                emitter.send(
                        SseEmitter.event()
                                .name("connected")
                                .data(
                                        "Conexion SSE de Auditoria establecida",
                                        MediaType.TEXT_PLAIN
                                )
                );
            }

            log.info(
                    "Cliente SSE conectado. Conexiones activas: {}",
                    emitters.size()
            );

        } catch (IOException | IllegalStateException exception) {

            emitters.remove(emitter);

            log.warn(
                    "No fue posible establecer SSE: {}",
                    exception.getMessage()
            );

            emitter.complete();
        }

        return emitter;
    }

    // ==========================================
    // NOTIFICAR DESPUES DEL COMMIT
    // ==========================================

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void onAuditSaved(
            AuditEventService.AuditSavedNotification notification
    ) {

        notifyClients(notification.eventId());
    }

    // ==========================================
    // ENVIAR NOTIFICACION A NAVEGADORES
    // ==========================================

    private void notifyClients(String eventId) {

        for (SseEmitter emitter : emitters) {

            try {

                synchronized (emitter) {
                    emitter.send(
                            SseEmitter.event()
                                    .name("audit-updated")
                                    .data(
                                            new AuditUpdateMessage(
                                                    "AUDIT_UPDATED",
                                                    eventId
                                            ),
                                            MediaType.APPLICATION_JSON
                                    )
                    );
                }

            } catch (IOException | IllegalStateException exception) {

                emitters.remove(emitter);

                log.debug(
                        "Se desconecto un cliente SSE: {}",
                        exception.getMessage()
                );
            }
        }

        log.info(
                "Auditoria SSE: evento {} notificado a clientes",
                eventId
        );
    }

    // ==========================================
    // MENSAJE SSE
    // ==========================================

    // HEARTBEAT SSE CADA 15 SEGUNDOS
    @Scheduled(fixedRate = 15000)
    public void sendHeartbeat() {
        for (SseEmitter emitter : emitters) {
            try {
                synchronized (emitter) {
                    emitter.send(
                        SseEmitter.event().comment("heartbeat")
                    );
                }
            } catch (IOException | IllegalStateException exception) {
                emitters.remove(emitter);
                log.debug(
                    "Cliente SSE desconectado durante heartbeat: {}",
                    exception.getMessage()
                );
            }
        }
    }
    public record AuditUpdateMessage(
            String type,
            String eventId
    ) {}
}
