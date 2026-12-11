package cl.duoc.evento_tickets;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import cl.duoc.evento_tickets.model.Ticket;
import cl.duoc.evento_tickets.service.TicketPdfService;

class TicketPdfServiceTest {

    private final TicketPdfService service = new TicketPdfService();

    @Test
    void generateCreatesReadablePdf() throws IOException {
        Ticket ticket = new Ticket(
                UUID.randomUUID(),
                "user-1",
                "event-1",
                "Concierto de prueba",
                "Ana Perez",
                new BigDecimal("25.00"),
                LocalDateTime.now()
        );

        byte[] pdf = service.generate(ticket);

        // para probar que el pdf es legible 
        Path output = Path.of("target", "ticket-prueba.pdf");
        Files.write(output, pdf);
        System.out.println("PDF generado en: " + output.toAbsolutePath());

        try (PDDocument document = Loader.loadPDF(pdf)) {
            assertEquals(1, document.getNumberOfPages());

            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains("Concierto de prueba"));
            assertTrue(text.contains("Ana Perez"));
        }
    }
}