package net.immortaldevs.colorizer;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Config {
    private static final Map<String, Map<BlockPos, BlockColor>> values = new ConcurrentHashMap<>();

    public static BlockColor getColor(String worldName, BlockPos position) {
        if (worldName == null) return null;
        Map<BlockPos, BlockColor> colors = values.get(worldName);
        return colors == null ? null : colors.get(position);
    }

    public static synchronized void setColor(String worldName, BlockPos position, BlockColor color) {
        if (worldName == null) return;
        values.computeIfAbsent(worldName, k -> new ConcurrentHashMap<>()).put(position, color);
        save();
    }

    public static synchronized void removeColor(String worldName, BlockPos position) {
        if (worldName == null) return;
        Map<BlockPos, BlockColor> colors = values.get(worldName);
        if (colors == null) return;
        colors.remove(position);
        save();
    }

    public static synchronized void renameWorld(String from, String to) {
        if (from.equals(to) || values.containsKey(to)) return;
        Map<BlockPos, BlockColor> colors = values.remove(from);
        if (colors == null) return;
        values.put(to, colors);
        save();
    }

    public static synchronized void load() {
        try {
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("config/colorizer.csv").toFile();
            if (!file.exists()) {
                file.createNewFile();
                save();
                return;
            }
            deserialize(FileUtils.readFileToString(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static synchronized void save() {
        try {
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("config/colorizer.csv").toFile();
            FileUtils.write(file, serialize(), "UTF-8");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static String serialize() {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, Map<BlockPos, BlockColor>> world : values.entrySet()) {
            for (Map.Entry<BlockPos, BlockColor> entry : world.getValue().entrySet()) {
                BlockPos position = entry.getKey();
                builder.append(world.getKey()).append(";")
                        .append(position.getX()).append(";")
                        .append(position.getY()).append(";")
                        .append(position.getZ()).append(";")
                        .append(entry.getValue().getSerializedName())
                        .append("\n");
            }
        }
        return builder.toString();
    }

    static synchronized void deserialize(String data) {
        values.clear();
        for (String line : data.split("\\R")) {
            String[] parts = line.split(";", -1);
            if (parts.length < 5) continue;
            int n = parts.length;
            String worldName = String.join(";", Arrays.copyOf(parts, n - 4));
            BlockColor color = BlockColor.fromName(parts[n - 1]);
            if (color == null) continue;
            BlockPos position;
            try {
                position = new BlockPos(Integer.parseInt(parts[n - 4]), Integer.parseInt(parts[n - 3]), Integer.parseInt(parts[n - 2]));
            } catch (NumberFormatException e) {
                continue;
            }
            values.computeIfAbsent(worldName, k -> new ConcurrentHashMap<>()).put(position, color);
        }
    }
}

