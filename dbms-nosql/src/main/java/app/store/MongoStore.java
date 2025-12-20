package app.store;

import app.config.AppConfig;
import app.model.Student;
import app.util.SeedData;
import com.mongodb.client.*;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.InsertOneModel;
import com.mongodb.client.model.WriteModel;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public final class MongoStore {
    private static MongoClient client;
    private static MongoCollection<Document> collection;

    private MongoStore() { }

    public static void init(AppConfig config) {
        client = MongoClients.create(config.getMongoUri());
        MongoDatabase db = client.getDatabase(config.getMongoDb());
        collection = db.getCollection(config.getMongoCollection());
        collection.createIndex(new Document("studentNo", 1), new IndexOptions().unique(true));
        seedIfNeeded(config.getSeedSize());
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (client != null) {
                client.close();
            }
        }));
    }

    private static void seedIfNeeded(int size) {
        if (collection.countDocuments() > 0) {
            return;
        }
        List<WriteModel<Document>> writes = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            Student s = SeedData.student(i);
            Document doc = new Document("studentNo", s.getStudentNo())
                    .append("name", s.getName())
                    .append("department", s.getDepartment());
            writes.add(new InsertOneModel<>(doc));
            if (writes.size() == 500) {
                collection.bulkWrite(writes);
                writes.clear();
            }
        }
        if (!writes.isEmpty()) {
            collection.bulkWrite(writes);
        }
    }

    public static Student get(String id) {
        Document doc = collection.find(Filters.eq("studentNo", id)).first();
        if (doc == null) {
            return null;
        }
        return new Student(
                doc.getString("studentNo"),
                doc.getString("name"),
                doc.getString("department"));
    }
}
