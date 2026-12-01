package ca.ufv.comp371;

import ca.ufv.comp371.domain.EquipmentCategory;
import ca.ufv.comp371.event.LoanListener;
import ca.ufv.comp371.policy.*;
import ca.ufv.comp371.repository.*;
import ca.ufv.comp371.service.LoanService;
import ca.ufv.comp371.ui.ConsoleMenu;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.bson.Document;

import java.time.Clock;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public final class Main {
    public static void main(String[] args) {
        String uri = System.getenv("MONGODB_URI");
        if (uri == null || uri.isBlank()) {
            uri = "mongodb://localhost:27017";
        }

        String databaseName = System.getenv("MONGODB_DATABASE");
        if (databaseName == null || databaseName.isBlank()) {
            databaseName = "comp371_equipment_loan";
        }

        try {
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(new ConnectionString(uri))
                    .applyToClusterSettings(builder ->
                            builder.serverSelectionTimeout(5, TimeUnit.SECONDS))
                    .build();

            try (MongoClient client = MongoClients.create(settings);
                 Scanner scanner = new Scanner(System.in)) {

                var database = client.getDatabase(databaseName);
                database.runCommand(new Document("ping", 1));

                EquipmentRepository equipmentRepository =
                        new MongoEquipmentRepository(
                                database.getCollection("equipment"));

                LoanRepository loanRepository =
                        new MongoLoanRepository(
                                database.getCollection("loans"));

                var policies = Map.<EquipmentCategory, LoanDurationPolicy>of(
                        EquipmentCategory.LAPTOP,
                        new LaptopDurationPolicy(),
                        EquipmentCategory.CAMERA,
                        new ShortTermDurationPolicy(),
                        EquipmentCategory.PROJECTOR,
                        new ShortTermDurationPolicy());

                LoanService service = new LoanService(
                        equipmentRepository,
                        loanRepository,
                        policies,
                        Clock.systemUTC());

                LoanListener listener = loan ->
                        System.out.println("[Loan update] "
                                + loan.status() + " | " + loan.loanId());

                service.addListener(listener);

                System.out.println("Connected to MongoDB successfully.");
                new ConsoleMenu(scanner, service).run();
            }

        } catch (MongoException e) {
            System.err.println(
                    "MongoDB connection failed. Check your database setup.");
        } catch (IllegalArgumentException e) {
            System.err.println("Configuration error: " + e.getMessage());
        }
    }
}
