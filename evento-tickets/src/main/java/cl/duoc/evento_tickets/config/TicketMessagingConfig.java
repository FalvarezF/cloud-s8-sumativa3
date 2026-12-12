package cl.duoc.evento_tickets.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarable;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TicketMessagingConfig {

    @Bean
    MessageConverter ticketMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter ticketMessageConverter,
            @Value("${rabbitmq.query.reply-timeout:5000}") long replyTimeout) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(ticketMessageConverter);
        rabbitTemplate.setReplyTimeout(replyTimeout);
        return rabbitTemplate;
    }

    @Bean
    Declarables ticketTopology(
            @Value("${rabbitmq.exchange.tickets}") String ticketsExchangeName,
            @Value("${rabbitmq.exchange.dlx}") String deadLetterExchangeName,
            @Value("${rabbitmq.queue.commands}") String commandsQueueName,
            @Value("${rabbitmq.queue.queries}") String queriesQueueName,
            @Value("${rabbitmq.queue.commands.dlq}") String commandsDlqName,
            @Value("${rabbitmq.queue.queries.dlq}") String queriesDlqName,
            @Value("${rabbitmq.routing.command.create}") String commandCreateRoutingKey,
            @Value("${rabbitmq.routing.command.update}") String commandUpdateRoutingKey,
            @Value("${rabbitmq.routing.command.delete}") String commandDeleteRoutingKey,
            @Value("${rabbitmq.routing.command.failed}") String commandFailedRoutingKey,
            @Value("${rabbitmq.routing.query.find-all}") String queryFindAllRoutingKey,
            @Value("${rabbitmq.routing.query.find-by-user}") String queryFindByUserRoutingKey,
            @Value("${rabbitmq.routing.query.find-by-event}") String queryFindByEventRoutingKey,
            @Value("${rabbitmq.routing.query.find-by-id}") String queryFindByIdRoutingKey,
            @Value("${rabbitmq.routing.query.pdf-url}") String queryPdfUrlRoutingKey,
            @Value("${rabbitmq.routing.query.statistics-by-event}") String queryStatisticsRoutingKey,
            @Value("${rabbitmq.routing.query.failed}") String queryFailedRoutingKey) {

        DirectExchange ticketsExchange = new DirectExchange(ticketsExchangeName, true, false);
        DirectExchange deadLetterExchange = new DirectExchange(deadLetterExchangeName, true, false);

        Map<String, Object> commandQueueArguments = new HashMap<>();
        commandQueueArguments.put("x-dead-letter-exchange", deadLetterExchangeName);
        commandQueueArguments.put("x-dead-letter-routing-key", commandFailedRoutingKey);

        Map<String, Object> queryQueueArguments = new HashMap<>();
        queryQueueArguments.put("x-dead-letter-exchange", deadLetterExchangeName);
        queryQueueArguments.put("x-dead-letter-routing-key", queryFailedRoutingKey);

        Queue commandsQueue = new Queue(commandsQueueName, true, false, false, commandQueueArguments);
        Queue queriesQueue = new Queue(queriesQueueName, true, false, false, queryQueueArguments);
        Queue commandsDlq = new Queue(commandsDlqName, true);
        Queue queriesDlq = new Queue(queriesDlqName, true);

        List<Declarable> declarations = new ArrayList<>(List.of(
                ticketsExchange,
                deadLetterExchange,
                commandsQueue,
                queriesQueue,
                commandsDlq,
                queriesDlq,
                BindingBuilder.bind(commandsQueue).to(ticketsExchange).with(commandCreateRoutingKey),
                BindingBuilder.bind(commandsQueue).to(ticketsExchange).with(commandUpdateRoutingKey),
                BindingBuilder.bind(commandsQueue).to(ticketsExchange).with(commandDeleteRoutingKey),
                BindingBuilder.bind(commandsDlq).to(deadLetterExchange).with(commandFailedRoutingKey),
                BindingBuilder.bind(queriesDlq).to(deadLetterExchange).with(queryFailedRoutingKey),
                BindingBuilder.bind(queriesQueue).to(ticketsExchange).with(queryFindAllRoutingKey),
                BindingBuilder.bind(queriesQueue).to(ticketsExchange).with(queryFindByUserRoutingKey),
                BindingBuilder.bind(queriesQueue).to(ticketsExchange).with(queryFindByEventRoutingKey),
                BindingBuilder.bind(queriesQueue).to(ticketsExchange).with(queryFindByIdRoutingKey),
                BindingBuilder.bind(queriesQueue).to(ticketsExchange).with(queryPdfUrlRoutingKey),
                BindingBuilder.bind(queriesQueue).to(ticketsExchange).with(queryStatisticsRoutingKey)));

        return new Declarables(declarations.toArray(Declarable[]::new));
    }
}
