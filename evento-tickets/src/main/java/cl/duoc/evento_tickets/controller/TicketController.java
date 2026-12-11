package cl.duoc.evento_tickets.controller;

import cl.duoc.evento_tickets.model.Ticket;
import cl.duoc.evento_tickets.service.TicketService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // Generar ticket
    @PostMapping
    public ResponseEntity<Ticket> create(@RequestBody Ticket ticket) {

        Ticket created = ticketService.create(ticket);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Obtener todos los tickets
    @GetMapping
    public List<Ticket> findAll() {
        return ticketService.findAll();
    }

    // Descargar ticket por ID
    @GetMapping("/{id}")
    public ResponseEntity<Ticket> findById(@PathVariable UUID id) {

        Ticket ticket = ticketService.findById(id);

        if (ticket == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(ticket);
    }

    // Obtener tickets por usuario
    @GetMapping("/user/{userId}")
    public List<Ticket> findByUser(@PathVariable String userId) {
        return ticketService.findByUser(userId);
    }

    // Obtener tickets por evento
    @GetMapping("/event/{eventId}")
    public List<Ticket> findByEvent(@PathVariable String eventId) {
        return ticketService.findByEvent(eventId);
    }

    // Modificar ticket
    @PutMapping("/{id}")
    public ResponseEntity<Ticket> update(
            @PathVariable UUID id,
            @RequestBody Ticket ticket) {

        Ticket updated = ticketService.update(id, ticket);

        if (updated == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updated);
    }

    // Eliminar ticket
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {

        boolean deleted = ticketService.delete(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // Estadísticas de ventas y reservas por evento
    @GetMapping("/statistics/{eventId}")
    public Map<String, Object> statistics(@PathVariable String eventId) {

        long totalTickets = ticketService.getTotalTickets(eventId);

        BigDecimal totalSales =
                ticketService.getTotalSales(eventId);

        return Map.of(
                "eventId", eventId,
                "totalTickets", totalTickets,
                "totalSales", totalSales
        );
    }
}