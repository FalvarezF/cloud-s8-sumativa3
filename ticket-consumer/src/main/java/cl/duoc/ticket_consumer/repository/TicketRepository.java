package cl.duoc.ticket_consumer.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.duoc.ticket_consumer.model.TicketEntity;

public interface TicketRepository extends JpaRepository<TicketEntity, UUID> {

    List<TicketEntity> findAllByUserId(String userId);

    List<TicketEntity> findAllByEventId(String eventId);
}
