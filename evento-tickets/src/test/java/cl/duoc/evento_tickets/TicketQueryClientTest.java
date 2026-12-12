package cl.duoc.evento_tickets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.mockito.ArgumentCaptor;
import org.springframework.core.ParameterizedTypeReference;

import cl.duoc.evento_tickets.messaging.TicketQueryClient;
import cl.duoc.evento_tickets.messaging.dto.TicketQuery;
import cl.duoc.evento_tickets.messaging.dto.TicketQueryResponse;
import cl.duoc.evento_tickets.messaging.dto.TicketQueryType;

class TicketQueryClientTest {

    @Test
    void findByIdSendsQueryToConfiguredRoutingKey() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        TicketQueryResponse response = new TicketQueryResponse("OK", null, null, null, null);
        when(rabbitTemplate.<TicketQueryResponse>convertSendAndReceiveAsType(
                eq("tickets.exchange"),
                eq("query.find-by-id"),
                any(TicketQuery.class),
                org.mockito.ArgumentMatchers.<ParameterizedTypeReference<TicketQueryResponse>>any()))
                .thenReturn(response);

        TicketQueryClient client = new TicketQueryClient(
                rabbitTemplate,
                "tickets.exchange",
                "query.find-all",
                "query.find-by-id",
                "query.find-by-user",
                "query.find-by-event",
                "query.statistics-by-event");
        UUID ticketId = UUID.randomUUID();

        assertThat(client.findById(ticketId)).isSameAs(response);
        ArgumentCaptor<TicketQuery> queryCaptor = ArgumentCaptor.forClass(TicketQuery.class);
        verify(rabbitTemplate).<TicketQueryResponse>convertSendAndReceiveAsType(
                eq("tickets.exchange"),
                eq("query.find-by-id"),
                queryCaptor.capture(),
                org.mockito.ArgumentMatchers.<ParameterizedTypeReference<TicketQueryResponse>>any());
        assertThat(queryCaptor.getValue().type()).isEqualTo(TicketQueryType.FIND_BY_ID);
        assertThat(queryCaptor.getValue().ticketId()).isEqualTo(ticketId);
    }

    @Test
    void missingReplyRaisesGatewayTimeout() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        when(rabbitTemplate.<TicketQueryResponse>convertSendAndReceiveAsType(
                eq("tickets.exchange"),
                eq("query.find-all"),
                any(TicketQuery.class),
                org.mockito.ArgumentMatchers.<ParameterizedTypeReference<TicketQueryResponse>>any()))
                .thenReturn(null);

        TicketQueryClient client = new TicketQueryClient(
                rabbitTemplate,
                "tickets.exchange",
                "query.find-all",
                "query.find-by-id",
                "query.find-by-user",
                "query.find-by-event",
                "query.statistics-by-event");

        assertThatThrownBy(client::findAll)
                .isInstanceOf(ResponseStatusException.class)
                .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
                .isEqualTo(HttpStatus.GATEWAY_TIMEOUT);
    }
}
