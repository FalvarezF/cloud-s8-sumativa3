package cl.duoc.evento_tickets.service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Objects;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import cl.duoc.evento_tickets.model.Ticket;

@Service
public class TicketPdfService {

    public byte[] generate(Ticket ticket) throws IOException {
        Objects.requireNonNull(ticket, "El ticket es obligatorio");
        Objects.requireNonNull(ticket.getId(), "El ticket debe tener ID");
        Objects.requireNonNull(ticket.getHolderName(), "El ticket debe tener titular");
        Objects.requireNonNull(ticket.getEventName(), "El ticket debe tener evento");

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream content =
                         new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.newLineAtOffset(50, 740);
                content.showText("Ticket: " + ticket.getId());
                content.newLineAtOffset(0, -20);
                content.showText("Evento: " + ticket.getEventName());
                content.newLineAtOffset(0, -20);
                content.showText("Titular: " + ticket.getHolderName());
                content.newLineAtOffset(0, -20);
                content.showText("Precio: " + ticket.getPrice());
                content.endText();
            }

            document.save(output);
            return output.toByteArray();
        }
    }
}