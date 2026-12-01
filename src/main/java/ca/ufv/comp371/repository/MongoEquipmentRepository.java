package ca.ufv.comp371.repository;

import ca.ufv.comp371.domain.*;
import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;
import java.util.*;
import static com.mongodb.client.model.Filters.eq;

public final class MongoEquipmentRepository implements EquipmentRepository {
    private final MongoCollection<Document> collection;

    public MongoEquipmentRepository(MongoCollection<Document> collection) {
        this.collection = Objects.requireNonNull(collection);
    }

    @Override
    public void save(Equipment equipment) {
        try {
            Document doc = new Document("_id", equipment.equipmentId())
                    .append("name", equipment.name())
                    .append("category", equipment.category().name());
            collection.replaceOne(eq("_id", equipment.equipmentId()),
                    doc, new ReplaceOptions().upsert(true));
        } catch (MongoException e) {
            throw new RepositoryException("Cannot save equipment.", e);
        }
    }

    @Override
    public Optional<Equipment> findById(String id) {
        try {
            Document doc = collection.find(eq("_id", id)).first();
            return Optional.ofNullable(doc).map(this::map);
        } catch (MongoException e) {
            throw new RepositoryException("Cannot find equipment.", e);
        }
    }

    @Override
    public List<Equipment> findAll() {
        try {
            List<Equipment> result = new ArrayList<>();
            for (Document doc : collection.find()) {
                result.add(map(doc));
            }
            return result;
        } catch (MongoException e) {
            throw new RepositoryException("Cannot list equipment.", e);
        }
    }

    private Equipment map(Document doc) {
        return new Equipment(doc.getString("_id"),
                doc.getString("name"),
                EquipmentCategory.valueOf(doc.getString("category")));
    }
}
