
package cl.duoc.campuslab.audit.controller;

import cl.duoc.campuslab.audit.entity.AuditEvent;
import cl.duoc.campuslab.audit.service.AuditEventService;
import cl.duoc.campuslab.audit.service.AuditSseService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@CrossOrigin(origins = "http://localhost:4200")
public class AuditController {

    private final AuditEventService auditEventService;

    private final AuditSseService auditSseService;

    public AuditController(
            AuditEventService auditEventService,
            AuditSseService auditSseService
    ) {
        this.auditEventService = auditEventService;
        this.auditSseService = auditSseService;
    }

    // ==========================================
    // CONSULTAR TODOS LOS EVENTOS
    // ==========================================

    @GetMapping
    public ResponseEntity<List<AuditEvent>> getAllEvents() {

        return ResponseEntity.ok(
                auditEventService.getAllEvents()
        );
    }

    // ==========================================
    // CONSULTAR EVENTOS POR RESERVA
    // ==========================================

    @GetMapping("/bookings/{bookingId}")
    public ResponseEntity<List<AuditEvent>> getByBookingId(
            @PathVariable Long bookingId
    ) {

        return ResponseEntity.ok(
                auditEventService.getEventsByBookingId(bookingId)
        );
    }

    // ==========================================
    // STREAMING SSE DE AUDITORIA
    // ==========================================

    @GetMapping(
            value = "/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter streamAuditEvents() {

        return auditSseService.subscribe();
    }
}
