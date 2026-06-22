package fr.ynov.utopios.booking.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.ynov.utopios.booking.domain.Booking;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.time.LocalDate;
import java.util.List;

@Component
public class BookingReportJob {

    private final BookingRepository bookingRepository;
    private final S3Client s3Client;
    private final ObjectMapper objectMapper;

    @Value("${aws.s3.bucket-reports}")
    private String bucketName;

    public BookingReportJob(BookingRepository bookingRepository, S3Client s3Client, ObjectMapper objectMapper) {
        this.bookingRepository = bookingRepository;
        this.s3Client = s3Client;
        this.objectMapper = objectMapper;
    }

    public void exportBookings() throws Exception {
        List<Booking> bookings = bookingRepository.findAll();
        String json = objectMapper.writeValueAsString(bookings);

        String key = "bookings/" + LocalDate.now() + "/bookings-export.json";

        s3Client.putObject(PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType("application/json")
                .build(), RequestBody.fromString(json));
    }
}