package cl.duoc.ticket_consumer.service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duoc.evento_tickets.messaging.dto.TicketCommand;
import cl.duoc.evento_tickets.messaging.dto.TicketOperation;
import cl.duoc.evento_tickets.messaging.dto.TicketPayload;
import cl.duoc.ticket_consumer.model.TicketEntity;
import cl.duoc.ticket_consumer.repository.TicketRepository;

@Service
public class TicketPersistenceService {

    private final TicketRepository ticketRepository;

    public TicketPersistenceService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public void apply(TicketCommand command) {
        validate(command);

        switch (command.operation()) {
            case CREATE, UPDATE -> save(command);
            case DELETE -> ticketRepository.deleteById(command.ticketId());
        }
    }

    private void save(TicketCommand command) {
        TicketPayload payload = command.ticket();
        if (payload == null) {
            throw new IllegalArgumentException("Ticket payload is required for create/update commands");
        }

        TicketEntity entity = ticketRepository.findById(command.ticketId())
                .orElseGet(TicketEntity::new);

        entity.setId(command.ticketId());
        entity.setUserId(payload.userId());
        entity.setEventId(payload.eventId());
        entity.setEventName(payload.eventName());
        entity.setHolderName(payload.holderName());
        entity.setPrice(payload.price());

        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(LocalDateTime.ofInstant(command.occurredAt(), ZoneOffset.UTC));
        }

        ticketRepository.save(entity);
    }

    private void validate(TicketCommand command) {
        if (command == null
                || command.ticketId() == null
                || command.operation() == null
                || command.occurredAt() == null) {
            throw new IllegalArgumentException("Ticket command is missing required fields");
        }
    }
}
