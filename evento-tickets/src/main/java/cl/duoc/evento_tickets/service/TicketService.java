package cl.duoc.evento_tickets.service;

import cl.duoc.evento_tickets.model.Ticket;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TicketService {

    private final ConcurrentHashMap<UUID, Ticket> tickets =
            new ConcurrentHashMap<>();

    public Ticket create(Ticket ticket) {

        ticket.setId(UUID.randomUUID());
        ticket.setCreatedAt(LocalDateTime.now());

        tickets.put(ticket.getId(), ticket);

        return ticket;
    }

    public List<Ticket> findAll() {
        return new ArrayList<>(tickets.values());
    }

    public Ticket findById(UUID id) {
        return tickets.get(id);
    }

    public List<Ticket> findByUser(String userId) {

        return tickets.values()
                .stream()
                .filter(ticket -> ticket.getUserId().equals(userId))
                .toList();
    }

    public List<Ticket> findByEvent(String eventId) {

        return tickets.values()
                .stream()
                .filter(ticket -> ticket.getEventId().equals(eventId))
                .toList();
    }

    public Ticket update(UUID id, Ticket updatedTicket) {

        if (!tickets.containsKey(id)) {
            return null;
        }

        updatedTicket.setId(id);
        updatedTicket.setCreatedAt(tickets.get(id).getCreatedAt());

        tickets.put(id, updatedTicket);

        return updatedTicket;
    }

    public boolean delete(UUID id) {
        return tickets.remove(id) != null;
    }

    public BigDecimal getTotalSales(String eventId) {

        return tickets.values()
                .stream()
                .filter(ticket -> ticket.getEventId().equals(eventId))
                .map(Ticket::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getTotalTickets(String eventId) {

        return tickets.values()
                .stream()
                .filter(ticket -> ticket.getEventId().equals(eventId))
                .count();
    }
}