package cl.duoc.ticket_consumer.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import cl.duoc.evento_tickets.messaging.dto.TicketQuery;
import cl.duoc.evento_tickets.messaging.dto.TicketQueryResponse;
import cl.duoc.ticket_consumer.service.TicketQueryService;

@Component
public class TicketQueryListener {

    private final TicketQueryService ticketQueryService;

    public TicketQueryListener(TicketQueryService ticketQueryService) {
        this.ticketQueryService = ticketQueryService;
    }

    @RabbitListener(
            queues = "${rabbitmq.queue.queries}",
            containerFactory = "queryRabbitListenerContainerFactory")
    public TicketQueryResponse process(TicketQuery query) {
        return ticketQueryService.execute(query);
    }
}
