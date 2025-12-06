package app.config;

import java.util.Arrays;
import java.util.List;

public class AppConfig {
    private final String redisHost = env("REDIS_HOST", "localhost");
    private final int redisPort = envInt("REDIS_PORT", 6379);
    private final String redisPassword = env("REDIS_PASSWORD", "");
    private final List<String> hazelcastMembers = envList("HAZELCAST_MEMBERS", "localhost:5701");
    private final String hazelcastClusterName = env("HAZELCAST_CLUSTER_NAME", "dev");
    private final String mongoUri = env("MONGODB_URI", "mongodb://localhost:27017");
    private final String mongoDb = env("MONGODB_DATABASE", "nosqllab");
    private final String mongoCollection = env("MONGODB_COLLECTION", "ogrenciler");
    private final int seedSize = envInt("STUDENT_SEED_SIZE", 10000);
    private final int httpPort = envInt("HTTP_PORT", 8080);

    public String getRedisHost() { return redisHost; }
    public int getRedisPort() { return redisPort; }
    public String getRedisPassword() { return redisPassword; }
    public List<String> getHazelcastMembers() { return hazelcastMembers; }
    public String getHazelcastClusterName() { return hazelcastClusterName; }
    public String getMongoUri() { return mongoUri; }
    public String getMongoDb() { return mongoDb; }
    public String getMongoCollection() { return mongoCollection; }
    public int getSeedSize() { return seedSize; }
    public int getHttpPort() { return httpPort; }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }

    private static int envInt(String key, int fallback) {
        try {
            return Integer.parseInt(env(key, String.valueOf(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static List<String> envList(String key, String fallback) {
        return Arrays.asList(env(key, fallback).split("\\s*,\\s*"));
    }
}
