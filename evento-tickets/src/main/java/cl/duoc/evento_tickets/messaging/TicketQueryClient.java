package cl.duoc.evento_tickets.messaging;

import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.core.ParameterizedTypeReference;

import cl.duoc.evento_tickets.messaging.dto.TicketQuery;
import cl.duoc.evento_tickets.messaging.dto.TicketQueryResponse;
import cl.duoc.evento_tickets.messaging.dto.TicketQueryType;

@Service
public class TicketQueryClient {

    private final RabbitTemplate rabbitTemplate;
    private final String ticketsExchange;
    private final String findAllRoutingKey;
    private final String findByIdRoutingKey;
    private final String findByUserRoutingKey;
    private final String findByEventRoutingKey;
    private final String statisticsByEventRoutingKey;

    public TicketQueryClient(
            RabbitTemplate rabbitTemplate,
            @Value("${rabbitmq.exchange.tickets}") String ticketsExchange,
            @Value("${rabbitmq.routing.query.find-all}") String findAllRoutingKey,
            @Value("${rabbitmq.routing.query.find-by-id}") String findByIdRoutingKey,
            @Value("${rabbitmq.routing.query.find-by-user}") String findByUserRoutingKey,
            @Value("${rabbitmq.routing.query.find-by-event}") String findByEventRoutingKey,
            @Value("${rabbitmq.routing.query.statistics-by-event}") String statisticsByEventRoutingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.ticketsExchange = ticketsExchange;
        this.findAllRoutingKey = findAllRoutingKey;
        this.findByIdRoutingKey = findByIdRoutingKey;
        this.findByUserRoutingKey = findByUserRoutingKey;
        this.findByEventRoutingKey = findByEventRoutingKey;
        this.statisticsByEventRoutingKey = statisticsByEventRoutingKey;
    }

    public TicketQueryResponse findAll() {
        return send(new TicketQuery(TicketQueryType.FIND_ALL, null, null, null), findAllRoutingKey);
    }

    public TicketQueryResponse findById(UUID id) {
        return send(new TicketQuery(TicketQueryType.FIND_BY_ID, id, null, null), findByIdRoutingKey);
    }

    public TicketQueryResponse findByUser(String userId) {
        return send(new TicketQuery(TicketQueryType.FIND_BY_USER, null, userId, null), findByUserRoutingKey);
    }

    public TicketQueryResponse findByEvent(String eventId) {
        return send(new TicketQuery(TicketQueryType.FIND_BY_EVENT, null, null, eventId), findByEventRoutingKey);
    }

    public TicketQueryResponse statisticsByEvent(String eventId) {
        return send(
                new TicketQuery(TicketQueryType.STATISTICS_BY_EVENT, null, null, eventId),
                statisticsByEventRoutingKey);
    }

    private TicketQueryResponse send(TicketQuery query, String routingKey) {
        TicketQueryResponse response = rabbitTemplate.convertSendAndReceiveAsType(
                ticketsExchange,
                routingKey,
                query,
                new ParameterizedTypeReference<TicketQueryResponse>() {
                });
        if (response == null) {
            throw new ResponseStatusException(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "Timed out waiting for the ticket query response");
        }
        if ("UNSUPPORTED".equals(response.status())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_IMPLEMENTED,
                    "Ticket query is not supported");
        }
        if (!"OK".equals(response.status()) && !"NOT_FOUND".equals(response.status())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Ticket query service returned status " + response.status());
        }
        return response;
    }
}
