package fr.ynov.utopios.ticket.infrastructure;

import fr.ynov.utopios.ticket.domain.TicketInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.time.Duration;

@Service
public class TicketService {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    @Value("${aws.s3.bucket-tickets}")
    private String bucketName;

    @Value("${aws.s3.ticket-duration-minutes:15}")
    private int ticketDurationMinutes;

    public TicketService(S3Client s3Client, S3Presigner s3Presigner) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
    }

    public String generateAndUploadTicket(TicketInfo info) {
        String content = formatTicketContent(info);
        String key = "tickets/" + info.getBookingId() + ".txt";

        // Upload sur S3
        s3Client.putObject(PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType("text/plain")
                .build(), RequestBody.fromString(content));

        return generatePresignedUrl(key);
    }

    public String generatePresignedUrl(String key) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(ticketDurationMinutes))
                .getObjectRequest(getObjectRequest)
                .build();

        PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);
        return presignedRequest.url().toString();
    }

    private String formatTicketContent(TicketInfo info) {
        return "------------------------------------------\n" +
               "          UTOPIOS TICKETS - BILLET        \n" +
               "------------------------------------------\n" +
               "R\u00e9f\u00e9rence : " + info.getBookingId() + "\n" +
               "Client    : " + info.getCustomerName() + "\n" +
               "------------------------------------------\n" +
               "\u00c9v\u00e9nement : " + info.getEventName() + "\n" +
               "Date      : " + info.getEventDate() + "\n" +
               "Lieu      : " + info.getEventLocation() + "\n" +
               "------------------------------------------\n" +
               "Quantit\u00e9  : " + info.getQuantity() + " place(s)\n" +
               "Montant   : " + info.getTotalAmount() + " EUR\n" +
               "------------------------------------------\n" +
               "Merci de votre confiance !\n";
    }
}
