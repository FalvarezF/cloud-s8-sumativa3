package cl.duoc.evento_tickets.service;

import cl.duoc.evento_tickets.model.Ticket;
import cl.duoc.evento_tickets.messaging.TicketCommandPublisher;
import cl.duoc.evento_tickets.messaging.TicketQueryClient;
import cl.duoc.evento_tickets.messaging.dto.TicketQueryResponse;
import cl.duoc.evento_tickets.messaging.dto.TicketOperation;
import cl.duoc.evento_tickets.messaging.dto.TicketStatistics;
import cl.duoc.evento_tickets.messaging.dto.TicketView;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TicketService {

    private final TicketCommandPublisher commandPublisher;
    private final TicketQueryClient queryClient;

    public TicketService(TicketCommandPublisher commandPublisher, TicketQueryClient queryClient) {
        this.commandPublisher = commandPublisher;
        this.queryClient = queryClient;
    }

    public Ticket create(Ticket ticket) {

        ticket.setId(UUID.randomUUID());
        ticket.setCreatedAt(LocalDateTime.now());

        commandPublisher.publish(ticket, TicketOperation.CREATE);

        return ticket;
    }

    public List<Ticket> findAll() {
        return toTickets(queryClient.findAll());
    }

    public Ticket findById(UUID id) {
        TicketQueryResponse response = queryClient.findById(id);
        if ("NOT_FOUND".equals(response.status())) {
            return null;
        }
        if (response.ticket() == null) {
            throw new IllegalStateException("Ticket query response did not contain a ticket");
        }
        return toTicket(response.ticket());
    }

    public List<Ticket> findByUser(String userId) {
        return toTickets(queryClient.findByUser(userId));
    }

    public List<Ticket> findByEvent(String eventId) {
        return toTickets(queryClient.findByEvent(eventId));
    }

    public Ticket update(UUID id, Ticket updatedTicket) {

        Ticket existing = findById(id);
        if (existing == null) {
            return null;
        }

        updatedTicket.setId(id);
        updatedTicket.setCreatedAt(existing.getCreatedAt());

        commandPublisher.publish(updatedTicket, TicketOperation.UPDATE);

        return updatedTicket;
    }

    public boolean delete(UUID id) {
        Ticket existing = findById(id);
        if (existing == null) {
            return false;
        }

        commandPublisher.publish(existing, TicketOperation.DELETE);
        return true;
    }

    public TicketStatistics getStatistics(String eventId) {
        TicketQueryResponse response = queryClient.statisticsByEvent(eventId);
        if (response.statistics() == null) {
            throw new IllegalStateException("Ticket query response did not contain statistics");
        }
        return response.statistics();
    }

    private List<Ticket> toTickets(TicketQueryResponse response) {
        if (response.tickets() == null) {
            throw new IllegalStateException("Ticket query response did not contain a ticket list");
        }
        return response.tickets().stream().map(this::toTicket).toList();
    }

    private Ticket toTicket(TicketView view) {
        return new Ticket(
                view.id(),
                view.userId(),
                view.eventId(),
                view.eventName(),
                view.holderName(),
                view.price(),
                view.createdAt());
    }
}