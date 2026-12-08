package net.immortaldevs.colorizer;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;

public class Config {
    private static final HashMap<String, HashMap<BlockPos, BlockColor>> values = new HashMap<>();

    public static BlockColor getColor(String worldName, BlockPos position) {
        if (!values.containsKey(worldName)) return null;
        return values.get(worldName).get(position);
    }

    public static void setColor(String worldName, BlockPos position, BlockColor color) {
        if (!values.containsKey(worldName)) values.put(worldName, new HashMap<>());
        values.get(worldName).put(position, color);
        save();
    }

    public static void removeColor(String worldName, BlockPos position) {
        if (!values.containsKey(worldName)) return;
        values.get(worldName).remove(position);
        save();
    }

    public static void load() {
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

    public static void save() {
        try {
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("config/colorizer.csv").toFile();
            FileUtils.write(file, serialize(), "UTF-8");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static String serialize() {
        StringBuilder builder = new StringBuilder();
        for (String worldName : values.keySet()) {
            for (BlockPos position : values.get(worldName).keySet()) {
                builder.append(worldName).append(";")
                        .append(position.getX()).append(";")
                        .append(position.getY()).append(";")
                        .append(position.getZ()).append(";")
                        .append(values.get(worldName).get(position).getSerializedName())
                        .append("\n");
            }
        }
        return builder.toString();
    }

    static void deserialize(String data) {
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
            values.computeIfAbsent(worldName, k -> new HashMap<>()).put(position, color);
        }
    }
}

