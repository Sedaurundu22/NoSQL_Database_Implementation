package app.store;

import app.config.AppConfig;
import app.model.Student;
import app.util.SeedData;
import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.client.config.ClientNetworkConfig;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.IMap;

import java.util.HashMap;
import java.util.Map;

public final class HazelcastStore {
    private static HazelcastInstance hz;
    private static IMap<String, Student> map;

    private HazelcastStore() { }

    public static void init(AppConfig config) {
        ClientConfig clientConfig = new ClientConfig();
        clientConfig.getGroupConfig().setName(config.getHazelcastClusterName());
        ClientNetworkConfig net = clientConfig.getNetworkConfig();
        config.getHazelcastMembers().forEach(net::addAddress);

        hz = HazelcastClient.newHazelcastClient(clientConfig);
        map = hz.getMap("ogrenciler");
        seedIfNeeded(config.getSeedSize());
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (hz != null) {
                hz.shutdown();
            }
        }));
    }

    private static void seedIfNeeded(int size) {
        if (!map.isEmpty()) {
            return;
        }
        Map<String, Student> batch = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            Student s = SeedData.student(i);
            batch.put(s.getStudentNo(), s);
        }
        map.putAll(batch);
    }

    public static Student get(String id) {
        return map.get(id);
    }
}
