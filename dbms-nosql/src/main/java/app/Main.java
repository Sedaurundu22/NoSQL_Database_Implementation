package app;

import app.config.AppConfig;
import app.model.Student;
import app.store.HazelcastStore;
import app.store.MongoStore;
import app.store.RedisStore;
import app.util.ErrorResponse;
import com.google.gson.Gson;

import java.util.Map;

import static spark.Spark.*;

public class Main {
    private static final Gson gson = new Gson();
    private static final int MAX_STUDENT_ID_LENGTH = 100;

    public static void main(String[] args) {
        AppConfig config = new AppConfig();
        ipAddress("0.0.0.0");
        port(config.getHttpPort());

        RedisStore.init(config);
        HazelcastStore.init(config);
        MongoStore.init(config);

        before((req, res) -> res.type("application/json"));

        get("/nosql-lab-rd/student_no/:id", (req, res) -> {
            String id = validateStudentId(req.params(":id"));
            return respond(RedisStore.get(id), res);
        });
        get("/nosql-lab-hz/student_no/:id", (req, res) -> {
            String id = validateStudentId(req.params(":id"));
            return respond(HazelcastStore.get(id), res);
        });
        get("/nosql-lab-mon/student_no/:id", (req, res) -> {
            String id = validateStudentId(req.params(":id"));
            return respond(MongoStore.get(id), res);
        });
        get("/health", (req, res) -> gson.toJson(Map.of("status", "ok")));

        notFound((req, res) -> {
            res.type("application/json");
            res.status(404);
            return gson.toJson(ErrorResponse.notFound("route not found"));
        });

        exception(IllegalArgumentException.class, (e, req, res) -> {
            res.type("application/json");
            res.status(400);
            res.body(gson.toJson(ErrorResponse.badRequest(e.getMessage())));
        });

        exception(Exception.class, (e, req, res) -> {
            res.type("application/json");
            res.status(500);
            res.body(gson.toJson(ErrorResponse.serverError(e.getMessage())));
        });
    }

    private static String respond(Student student, spark.Response res) {
        if (student == null) {
            res.status(404);
            return gson.toJson(ErrorResponse.notFound("student not found"));
        }
        return gson.toJson(student);
    }

    private static String validateStudentId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Student ID cannot be empty");
        }
        if (id.length() > MAX_STUDENT_ID_LENGTH) {
            throw new IllegalArgumentException("Student ID too long (max " + MAX_STUDENT_ID_LENGTH + " chars)");
        }
        return id.trim();
    }
}
