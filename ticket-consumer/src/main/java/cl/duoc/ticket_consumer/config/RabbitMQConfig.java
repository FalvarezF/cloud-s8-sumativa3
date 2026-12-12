package cl.duoc.ticket_consumer.config;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.rabbitmq.autoconfigure.RabbitProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.support.RetryTemplate;


// prepara como spring procesará mensajes de rabbitmq, como convertirlos a json y como reintentar en caso de error

@Configuration
public class RabbitMQConfig {

    @Bean
    MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }


    // politica de reintentos
    @Bean
    RetryTemplate listenerRetryTemplate(RabbitProperties rabbitProperties) {
        var retry = rabbitProperties.getListener().getSimple().getRetry();

        int maxAttempts = retry.isEnabled()
                ? Math.toIntExact(retry.getMaxRetries() + 1)
                : 1;

        var builder = RetryTemplate.builder()
                .maxAttempts(maxAttempts);

        long interval = retry.getInitialInterval().toMillis();

        if (interval > 0) {
            builder.fixedBackoff(interval);
        } else {
            builder.noBackoff();
        }

        return builder.build();
    }



    @Bean
    SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter jsonMessageConverter,
            RabbitProperties rabbitProperties) {

        var factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        factory.setPrefetchCount(
                rabbitProperties.getListener().getSimple().getPrefetch());

        return factory;
    }
}