
package cl.duoc.campuslab.audit.service;

import cl.duoc.campuslab.audit.entity.AuditEvent;
import cl.duoc.campuslab.audit.repository.AuditEventRepository;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditEventService {

    private final AuditEventRepository repository;

    private final ApplicationEventPublisher eventPublisher;

    public AuditEventService(
            AuditEventRepository repository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    // ==========================================
    // GUARDAR EVENTO - VERSION ORIGINAL
    // ==========================================

    @Transactional
    public void saveEvent(
            String eventId,
            String eventType,
            Long bookingId,
            String status,
            LocalDateTime timestamp
    ) {

        saveEvent(
                eventId,
                eventType,
                bookingId,
                null,
                status,
                timestamp
        );
    }

    // ==========================================
    // GUARDAR EVENTO KAFKA CON RESOURCE ID
    // ==========================================

    @Transactional
    public void saveEvent(
            String eventId,
            String eventType,
            Long bookingId,
            String resourceId,
            String status,
            LocalDateTime timestamp
    ) {

        // Evitar guardar el mismo evento dos veces.
        if (repository.existsByEventId(eventId)) {

            return;
        }

        AuditEvent event = new AuditEvent(
                eventId,
                eventType,
                bookingId,
                resourceId,
                status,
                timestamp
        );

        // Persistir el evento recibido desde Kafka.
        repository.saveAndFlush(event);

        // Publicar un evento interno de Spring.
        // El listener SSE lo procesara solamente
        // despues de confirmar la transaccion.
        eventPublisher.publishEvent(
                new AuditSavedNotification(eventId)
        );
    }

    // ==========================================
    // CONSULTAR TODOS LOS EVENTOS
    // ==========================================

    @Transactional(readOnly = true)
    public List<AuditEvent> getAllEvents() {

        return repository.findAllByOrderByReceivedAtDesc();
    }

    // ==========================================
    // CONSULTAR EVENTOS POR RESERVA
    // ==========================================

    @Transactional(readOnly = true)
    public List<AuditEvent> getEventsByBookingId(
            Long bookingId
    ) {

        return repository.findByBookingIdOrderByReceivedAtDesc(
                bookingId
        );
    }

    // ==========================================
    // NOTIFICACION INTERNA DE SPRING
    // ==========================================

    public record AuditSavedNotification(
            String eventId
    ) {}
}
