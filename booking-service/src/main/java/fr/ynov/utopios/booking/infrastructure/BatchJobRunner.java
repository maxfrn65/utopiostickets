package fr.ynov.utopios.booking.infrastructure;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("batch")
public class BatchJobRunner implements CommandLineRunner {

    private final BookingReportJob bookingReportJob;

    public BatchJobRunner(BookingReportJob bookingReportJob) {
        this.bookingReportJob = bookingReportJob;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("[BATCH] Démarrage de l'export des réservations...");
        try {
            bookingReportJob.exportBookings();
            System.out.println("[BATCH] Export terminé avec succès !");
            System.exit(0);
        } catch (Exception e) {
            System.err.println("[BATCH] Erreur lors de l'export :");
            e.printStackTrace();
            System.exit(1);
        }
    }
}
