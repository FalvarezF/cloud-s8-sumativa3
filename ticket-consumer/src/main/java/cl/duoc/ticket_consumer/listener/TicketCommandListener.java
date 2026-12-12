package cl.duoc.ticket_consumer.listener;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;

import com.rabbitmq.client.Channel;

import cl.duoc.evento_tickets.messaging.dto.TicketCommand;
import cl.duoc.ticket_consumer.service.TicketPersistenceService;

@Component
public class TicketCommandListener {

    private static final Logger log = LoggerFactory.getLogger(TicketCommandListener.class);

    private final TicketPersistenceService ticketPersistenceService;
    private final RetryTemplate listenerRetryTemplate;

    public TicketCommandListener(
            TicketPersistenceService ticketPersistenceService,
            RetryTemplate listenerRetryTemplate) {
        this.ticketPersistenceService = ticketPersistenceService;
        this.listenerRetryTemplate = listenerRetryTemplate;
    }

    @RabbitListener(queues = "${rabbitmq.queue.commands}")
    public void process(TicketCommand command, Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        try {
            listenerRetryTemplate.execute(context -> {
                log.info("Processing ticket command attempt {} for ticket {}",
                        context.getRetryCount() + 1, command.ticketId());
                ticketPersistenceService.apply(command);
                return null;
            });
        } catch (Exception exception) {
            log.error("Ticket command failed after configured retries: ticketId={}",
                    command.ticketId(), exception);
            channel.basicNack(deliveryTag, false, false);
            return;
        }

        channel.basicAck(deliveryTag, false);
    }
}
