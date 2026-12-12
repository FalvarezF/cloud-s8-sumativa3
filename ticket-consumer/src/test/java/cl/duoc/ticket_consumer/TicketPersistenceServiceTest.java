package cl.duoc.ticket_consumer;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import cl.duoc.evento_tickets.messaging.dto.TicketCommand;
import cl.duoc.evento_tickets.messaging.dto.TicketOperation;
import cl.duoc.evento_tickets.messaging.dto.TicketPayload;
import cl.duoc.evento_tickets.messaging.dto.TicketQuery;
import cl.duoc.evento_tickets.messaging.dto.TicketQueryType;
import cl.duoc.ticket_consumer.model.TicketEntity;
import cl.duoc.ticket_consumer.repository.TicketRepository;
import cl.duoc.ticket_consumer.service.TicketPersistenceService;
import cl.duoc.ticket_consumer.service.TicketQueryService;

@SpringBootTest
@ActiveProfiles("test")
class TicketPersistenceServiceTest {

    @Autowired
    private TicketPersistenceService ticketPersistenceService;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private TicketQueryService ticketQueryService;

    @BeforeEach
    void clearTickets() {
        ticketRepository.deleteAll();
    }

    @Test
    void createAndUpdateCommandsPersistTicketWithoutChangingCreationTime() {
        UUID ticketId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-12-12T12:00:00Z");
        ticketPersistenceService.apply(new TicketCommand(
                UUID.randomUUID(),
                ticketId,
                TicketOperation.CREATE,
                createdAt,
                new TicketPayload("user-1", "event-1", "Concert", "Alex", new BigDecimal("25.00"))));

        ticketPersistenceService.apply(new TicketCommand(
                UUID.randomUUID(),
                ticketId,
                TicketOperation.UPDATE,
                createdAt.plusSeconds(60),
                new TicketPayload("user-1", "event-1", "Concert", "Alex Updated", new BigDecimal("30.00"))));

        TicketEntity saved = ticketRepository.findById(ticketId).orElseThrow();
        assertThat(saved.getHolderName()).isEqualTo("Alex Updated");
        assertThat(saved.getPrice()).isEqualByComparingTo("30.00");
        assertThat(saved.getCreatedAt()).isEqualTo(
                java.time.LocalDateTime.ofInstant(createdAt, java.time.ZoneOffset.UTC));
    }

    @Test
    void deleteCommandRemovesTicket() {
        UUID ticketId = UUID.randomUUID();
        ticketPersistenceService.apply(new TicketCommand(
                UUID.randomUUID(),
                ticketId,
                TicketOperation.CREATE,
                Instant.now(),
                new TicketPayload("user-1", "event-1", "Concert", "Alex", new BigDecimal("25.00"))));

        ticketPersistenceService.apply(new TicketCommand(
                UUID.randomUUID(),
                ticketId,
                TicketOperation.DELETE,
                Instant.now(),
                null));

        assertThat(ticketRepository.existsById(ticketId)).isFalse();
    }

    @Test
    void queryReturnsTicketPersistedInDatabase() {
        UUID ticketId = UUID.randomUUID();
        ticketPersistenceService.apply(new TicketCommand(
                UUID.randomUUID(),
                ticketId,
                TicketOperation.CREATE,
                Instant.now(),
                new TicketPayload("user-1", "event-1", "Concert", "Alex", new BigDecimal("25.00"))));

        var response = ticketQueryService.execute(
                new TicketQuery(TicketQueryType.FIND_BY_ID, ticketId, null, null));

        assertThat(response.status()).isEqualTo("OK");
        assertThat(response.ticket().id()).isEqualTo(ticketId);
        assertThat(response.ticket().holderName()).isEqualTo("Alex");
    }

    @Test
    void statisticsAreCalculatedFromPersistedTickets() {
        ticketPersistenceService.apply(new TicketCommand(
                UUID.randomUUID(),
                UUID.randomUUID(),
                TicketOperation.CREATE,
                Instant.now(),
                new TicketPayload("user-1", "event-1", "Concert", "Alex", new BigDecimal("25.00"))));
        ticketPersistenceService.apply(new TicketCommand(
                UUID.randomUUID(),
                UUID.randomUUID(),
                TicketOperation.CREATE,
                Instant.now(),
                new TicketPayload("user-2", "event-1", "Concert", "Sam", new BigDecimal("30.00"))));

        var response = ticketQueryService.execute(
                new TicketQuery(TicketQueryType.STATISTICS_BY_EVENT, null, null, "event-1"));

        assertThat(response.statistics().totalTickets()).isEqualTo(2);
        assertThat(response.statistics().totalSales()).isEqualByComparingTo("55.00");
    }
}
