package net.immortaldevs.colorizer;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ColorizerMixinPluginTest {
    @Test
    void everySodiumMixinIsGatedOnSodium() throws Exception {
        JsonObject config;
        try (Reader reader = new InputStreamReader(
                ColorizerMixinPluginTest.class.getResourceAsStream("/colorizer.mixins.json"), StandardCharsets.UTF_8)) {
            config = JsonParser.parseReader(reader).getAsJsonObject();
        }
        String mixinPackage = config.get("package").getAsString();

        Field field = ColorizerMixinPlugin.class.getDeclaredField("CONDITIONS");
        field.setAccessible(true);
        Map<?, ?> conditions = (Map<?, ?>) field.get(null);

        config.getAsJsonArray("client").forEach(entry -> {
            String mixin = entry.getAsString();
            if (!mixin.startsWith("sodium.")) return;
            String className = mixinPackage + "." + mixin;
            assertTrue(conditions.containsKey(className),
                    className + " has no condition; known conditions: " + conditions.keySet());
        });
    }
}
