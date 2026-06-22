package fr.ynov.utopios.ticket.application;

import fr.ynov.utopios.ticket.domain.TicketInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.net.URL;
import java.time.Duration;

@Service
public class TicketService {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    @Value("${s3.bucket.name}")
    private String bucketName;

    @Value("${s3.presigned-url.duration:10}")
    private int presignedUrlDuration;

    public TicketService(S3Client s3Client, S3Presigner s3Presigner) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
    }

    public URL generateTicket(TicketInfo ticketInfo) {
        String ticketContent = createTicketContent(ticketInfo);
        String objectKey = "tickets/" + ticketInfo.getBookingId() + ".txt";

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromString(ticketContent));

        return createPresignedUrl(objectKey);
    }

    private String createTicketContent(TicketInfo ticketInfo) {
        return "Booking ID: " + ticketInfo.getBookingId() + "\n" +
                "Customer: " + ticketInfo.getCustomerName() + "\n" +
                "Event: " + ticketInfo.getEventName() + "\n" +
                "Date: " + ticketInfo.getEventDate() + "\n" +
                "Location: " + ticketInfo.getEventLocation() + "\n" +
                "Quantity: " + ticketInfo.getQuantity() + "\n" +
                "Total Amount: " + ticketInfo.getTotalAmount() + "\n";
    }

    private URL createPresignedUrl(String objectKey) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .build();

        GetObjectPresignRequest getObjectPresignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(presignedUrlDuration))
                .getObjectRequest(getObjectRequest)
                .build();

        PresignedGetObjectRequest presignedGetObjectRequest = s3Presigner.presignGetObject(getObjectPresignRequest);
        return presignedGetObjectRequest.url();
    }
}