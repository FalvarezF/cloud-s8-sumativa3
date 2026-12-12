package cl.duoc.evento_tickets.messaging;

import java.time.Instant;
import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import cl.duoc.evento_tickets.messaging.dto.TicketCommand;
import cl.duoc.evento_tickets.messaging.dto.TicketOperation;
import cl.duoc.evento_tickets.messaging.dto.TicketPayload;
import cl.duoc.evento_tickets.model.Ticket;

@Service
public class TicketCommandPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String ticketsExchange;
    private final String createRoutingKey;
    private final String updateRoutingKey;
    private final String deleteRoutingKey;

    public TicketCommandPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${rabbitmq.exchange.tickets}") String ticketsExchange,
            @Value("${rabbitmq.routing.command.create}") String createRoutingKey,
            @Value("${rabbitmq.routing.command.update}") String updateRoutingKey,
            @Value("${rabbitmq.routing.command.delete}") String deleteRoutingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.ticketsExchange = ticketsExchange;
        this.createRoutingKey = createRoutingKey;
        this.updateRoutingKey = updateRoutingKey;
        this.deleteRoutingKey = deleteRoutingKey;
    }

    public void publish(Ticket ticket, TicketOperation operation) {
        String routingKey = switch (operation) {
            case CREATE -> createRoutingKey;
            case UPDATE -> updateRoutingKey;
            case DELETE -> deleteRoutingKey;
        };

        TicketPayload payload = operation == TicketOperation.DELETE
                ? null
                : new TicketPayload(
                        ticket.getUserId(),
                        ticket.getEventId(),
                        ticket.getEventName(),
                        ticket.getHolderName(),
                        ticket.getPrice());

        TicketCommand command = new TicketCommand(
                UUID.randomUUID(),
                ticket.getId(),
                operation,
                Instant.now(),
                payload);

        rabbitTemplate.convertAndSend(ticketsExchange, routingKey, command);
    }
}
