package com.selume.nero.core.config;

import com.google.gson.*;
import com.selume.nero.Nero;
import com.selume.nero.game.module.Module;
import com.selume.nero.game.setting.Setting;
import com.selume.nero.game.setting.impl.*;
import net.minecraft.client.MinecraftClient;

import java.io.*;

public class ConfigManager {
    private final File ROOT_DIR = new File(MinecraftClient.getInstance().runDirectory, "Nero");
    private final File MODULES_FILE = new File(ROOT_DIR, "Modules.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ConfigManager() {
        if (!ROOT_DIR.exists()) ROOT_DIR.mkdirs();
    }

    public void save() {
        try {
            JsonObject json = new JsonObject();
            for (Module m : Nero.INSTANCE.moduleManager.getModules()) {
                JsonObject mJson = new JsonObject();
                mJson.addProperty("enabled", m.isEnabled());
                mJson.addProperty("key", m.getKey());

                JsonObject sJson = new JsonObject();
                for (Setting<?> s : m.getSettings()) {
                    sJson.addProperty(s.getName(), String.valueOf(s.getValue()));
                }
                mJson.add("settings", sJson);
                json.add(m.getName(), mJson);
            }
            PrintWriter writer = new PrintWriter(new FileWriter(MODULES_FILE));
            writer.println(gson.toJson(json));
            writer.close();
        } catch (Exception e) {
            Nero.LOGGER.error("Failed to save Nero config!");
        }
    }

    public void load() {
        if (!MODULES_FILE.exists()) return;
        try {
            JsonObject json = JsonParser.parseReader(new FileReader(MODULES_FILE)).getAsJsonObject();
            for (Module m : Nero.INSTANCE.moduleManager.getModules()) {
                if (!json.has(m.getName())) continue;
                JsonObject mJson = json.getAsJsonObject(m.getName());
                
                if (mJson.has("enabled") && !m.getName().equalsIgnoreCase("ClickGui")) {
                    m.setEnabled(mJson.get("enabled").getAsBoolean());
                }
                if (mJson.has("key")) m.setKey(mJson.get("key").getAsInt());

                if (mJson.has("settings")) {
                    JsonObject sJson = mJson.getAsJsonObject("settings");
                    for (Setting<?> s : m.getSettings()) {
                        if (sJson.has(s.getName())) {
                            String val = sJson.get(s.getName()).getAsString();
                            try {
                                if (s instanceof BooleanSetting) ((BooleanSetting) s).setValue(Boolean.parseBoolean(val));
                                if (s instanceof NumberSetting) ((NumberSetting) s).setValue(Double.parseDouble(val));
                                if (s instanceof ColorSetting) ((ColorSetting) s).setValue(Integer.parseInt(val));
                            } catch (Exception ignored) {}
                        }
                    }
                }
            }
        } catch (Exception e) {
            Nero.LOGGER.error("Config corrupted, using defaults.");
        }
    }
}