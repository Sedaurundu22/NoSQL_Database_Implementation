package app;

import app.config.AppConfig;
import app.model.Student;
import app.store.HazelcastStore;
import app.store.MongoStore;
import app.store.RedisStore;
import com.google.gson.Gson;

import java.util.Map;

import static spark.Spark.*;

public class Main {
    private static final Gson gson = new Gson();

    public static void main(String[] args) {
        AppConfig config = new AppConfig();
        ipAddress("0.0.0.0");
        port(config.getHttpPort());

        RedisStore.init(config);
        HazelcastStore.init(config);
        MongoStore.init(config);

        before((req, res) -> res.type("application/json"));

        get("/nosql-lab-rd/student_no/:id", (req, res) -> respond(RedisStore.get(req.params(":id")), res));
        get("/nosql-lab-hz/student_no/:id", (req, res) -> respond(HazelcastStore.get(req.params(":id")), res));
        get("/nosql-lab-mon/student_no/:id", (req, res) -> respond(MongoStore.get(req.params(":id")), res));
        get("/health", (req, res) -> gson.toJson(Map.of("status", "ok")));

        notFound((req, res) -> {
            res.type("application/json");
            res.status(404);
            return gson.toJson(Map.of("error", "route not found"));
        });

        exception(Exception.class, (e, req, res) -> {
            res.type("application/json");
            res.status(500);
            res.body(gson.toJson(Map.of("error", "internal error", "details", e.getMessage())));
        });
    }

    private static String respond(Student student, spark.Response res) {
        if (student == null) {
            res.status(404);
            return gson.toJson(Map.of("error", "student not found"));
        }
        return gson.toJson(student);
    }
}
