package ca.ufv.comp371.repository;

import ca.ufv.comp371.domain.*;
import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;
import java.time.Instant;
import java.util.*;
import static com.mongodb.client.model.Filters.eq;

public final class MongoLoanRepository implements LoanRepository {
    private final MongoCollection<Document> collection;

    public MongoLoanRepository(MongoCollection<Document> collection) {
        this.collection = Objects.requireNonNull(collection);
    }

    @Override
    public void save(Loan loan) {
        try {
            Document doc = new Document("_id", loan.loanId())
                    .append("studentId", loan.studentId())
                    .append("equipmentId", loan.equipmentId())
                    .append("requestedDays", loan.requestedDays())
                    .append("status", loan.status().name())
                    .append("requestedAt", date(loan.requestedAt()))
                    .append("checkoutAt", date(loan.checkoutAt()))
                    .append("dueAt", date(loan.dueAt()))
                    .append("returnedAt", date(loan.returnedAt()));

            collection.replaceOne(eq("_id", loan.loanId()), doc,
                    new ReplaceOptions().upsert(true));
        } catch (MongoException e) {
            throw new RepositoryException("Cannot save loan.", e);
        }
    }

    @Override
    public Optional<Loan> findById(String id) {
        try {
            Document doc = collection.find(eq("_id", id)).first();
            return Optional.ofNullable(doc).map(this::map);
        } catch (MongoException e) {
            throw new RepositoryException("Cannot find loan.", e);
        }
    }

    @Override
    public List<Loan> findAll() {
        try {
            List<Loan> result = new ArrayList<>();
            for (Document doc : collection.find()) {
                result.add(map(doc));
            }
            return result;
        } catch (MongoException e) {
            throw new RepositoryException("Cannot list loans.", e);
        }
    }

    @Override
    public List<Loan> findByEquipmentId(String equipmentId) {
        try {
            List<Loan> result = new ArrayList<>();
            for (Document doc :
                    collection.find(eq("equipmentId", equipmentId))) {
                result.add(map(doc));
            }
            return result;
        } catch (MongoException e) {
            throw new RepositoryException("Cannot find equipment loans.", e);
        }
    }

    private Loan map(Document doc) {
        return new Loan(
                doc.getString("_id"),
                doc.getString("studentId"),
                doc.getString("equipmentId"),
                doc.getInteger("requestedDays"),
                LoanStatus.valueOf(doc.getString("status")),
                instant(doc, "requestedAt"),
                instant(doc, "checkoutAt"),
                instant(doc, "dueAt"),
                instant(doc, "returnedAt"));
    }

    private static Date date(Instant value) {
        return value == null ? null : Date.from(value);
    }

    private static Instant instant(Document doc, String field) {
        Date value = doc.getDate(field);
        return value == null ? null : value.toInstant();
    }
}
