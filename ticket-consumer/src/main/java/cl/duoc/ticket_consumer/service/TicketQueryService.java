package cl.duoc.ticket_consumer.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import cl.duoc.evento_tickets.messaging.dto.TicketQuery;
import cl.duoc.evento_tickets.messaging.dto.TicketQueryResponse;
import cl.duoc.evento_tickets.messaging.dto.TicketQueryType;
import cl.duoc.evento_tickets.messaging.dto.TicketStatistics;
import cl.duoc.evento_tickets.messaging.dto.TicketView;
import cl.duoc.ticket_consumer.model.TicketEntity;
import cl.duoc.ticket_consumer.repository.TicketRepository;

@Service
public class TicketQueryService {

    private final TicketRepository ticketRepository;

    public TicketQueryService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public TicketQueryResponse execute(TicketQuery query) {
        if (query == null || query.type() == null) {
            throw new IllegalArgumentException("Ticket query type is required");
        }

        return switch (query.type()) {
            case FIND_ALL -> successWithTickets(ticketRepository.findAll());
            case FIND_BY_ID -> findById(query);
            case FIND_BY_USER -> successWithTickets(ticketRepository.findAllByUserId(
                    requireValue(query.userId(), "userId")));
            case FIND_BY_EVENT -> successWithTickets(ticketRepository.findAllByEventId(
                    requireValue(query.eventId(), "eventId")));
            case STATISTICS_BY_EVENT -> statisticsByEvent(
                    requireValue(query.eventId(), "eventId"));
            case GET_PDF_URL -> new TicketQueryResponse("UNSUPPORTED", null, null, null, null);
        };
    }

    private TicketQueryResponse findById(TicketQuery query) {
        return ticketRepository.findById(Objects.requireNonNull(query.ticketId(), "ticketId is required"))
                .map(ticket -> new TicketQueryResponse("OK", toView(ticket), null, null, null))
                .orElseGet(() -> new TicketQueryResponse("NOT_FOUND", null, null, null, null));
    }

    private TicketQueryResponse statisticsByEvent(String eventId) {
        List<TicketEntity> tickets = ticketRepository.findAllByEventId(eventId);
        BigDecimal totalSales = tickets.stream()
                .map(TicketEntity::getPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        TicketStatistics statistics = new TicketStatistics(eventId, tickets.size(), totalSales);
        return new TicketQueryResponse("OK", null, null, statistics, null);
    }

    private TicketQueryResponse successWithTickets(List<TicketEntity> entities) {
        return new TicketQueryResponse("OK", null, entities.stream().map(this::toView).toList(), null, null);
    }

    private TicketView toView(TicketEntity entity) {
        return new TicketView(
                entity.getId(),
                entity.getUserId(),
                entity.getEventId(),
                entity.getEventName(),
                entity.getHolderName(),
                entity.getPrice(),
                entity.getCreatedAt());
    }

    private String requireValue(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value;
    }
}
