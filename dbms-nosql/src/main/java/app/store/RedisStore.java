package app.store;

import app.config.AppConfig;
import app.model.Student;
import app.util.SeedData;
import com.google.gson.Gson;
import redis.clients.jedis.*;

import java.util.stream.IntStream;

public final class RedisStore {
    private static JedisPool pool;
    private static final Gson gson = new Gson();
    private static final String SEED_MARKER_KEY = "students:seeded";

    private RedisStore() { }

    public static void init(AppConfig config) {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(16);
        if (config.getRedisPassword().isBlank()) {
            pool = new JedisPool(poolConfig, config.getRedisHost(), config.getRedisPort());
        } else {
            pool = new JedisPool(poolConfig, config.getRedisHost(), config.getRedisPort(), 2000, config.getRedisPassword());
        }
        seedIfNeeded(config.getSeedSize());
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (pool != null) {
                pool.close();
            }
        }));
    }

    private static void seedIfNeeded(int size) {
        try (Jedis jedis = pool.getResource()) {
            if (jedis.exists(SEED_MARKER_KEY)) {
                return;
            }
            Pipeline pipeline = jedis.pipelined();
            IntStream.range(0, size).forEach(i -> {
                Student s = SeedData.student(i);
                pipeline.set(s.getStudentNo(), gson.toJson(s));
            });
            pipeline.set(SEED_MARKER_KEY, "true");
            pipeline.sync();
        }
    }

    public static Student get(String id) {
        try (Jedis jedis = pool.getResource()) {
            String json = jedis.get(id);
            return json == null ? null : gson.fromJson(json, Student.class);
        }
    }
}
