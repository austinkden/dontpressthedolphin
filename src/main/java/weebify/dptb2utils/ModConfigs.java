package weebify.dptb2utils;

import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModConfigs {
    // TODO: a map specifically for class of properties
    // like Map<String, Class<?>> propertyTypes = new LinkedHashMap<>();
    // propertyTypes.put("shopUpdate", Boolean.class);

    public Map<String, JsonElement> othersMap = new LinkedHashMap<>();
    public Map<String, JsonElement> notifsMap = new LinkedHashMap<>();
    public Map<String, JsonElement> buttonTimerMap = new LinkedHashMap<>();
    public Map<String, JsonElement> itemCooldownMap = new LinkedHashMap<>();
    public Map<String, JsonElement> waypointsMap = new LinkedHashMap<>();
    public Map<String, JsonElement> microTimerMap = new LinkedHashMap<>();

    public static final Map<String, JsonElement> othersDefaultMap = new LinkedHashMap<>();
    public static final Map<String, JsonElement> notifsDefaultMap = new LinkedHashMap<>();
    public static final Map<String, JsonElement> buttonTimerDefaultMap = new LinkedHashMap<>();
    public static final Map<String, JsonElement> itemCooldownDefaultMap = new LinkedHashMap<>();
    public static final Map<String, JsonElement> waypointsDefaultMap = new LinkedHashMap<>();
    public static final Map<String, JsonElement> microTimerDefaultMap = new LinkedHashMap<>();

    public static Map<String, Class<?>> propertyTypes = new LinkedHashMap<>();

    @Nullable
    private Map<String, JsonElement>[] getMap(String prop) {
        String category = prop.split("\\.")[0];
        /*
        switch (category) {
            case "others":
                return new Map[]{othersMap, othersDefaultMap};
            case "notifs":
                return new Map[]{notifsMap, notifsDefaultMap};
            case "buttonTimer":
                return new Map[]{buttonTimerMap, buttonTimerDefaultMap};
            case "itemCooldown":
                return new Map[]{itemCooldownMap, itemCooldownDefaultMap};
            case "waypoints":
                return new Map[]{waypointsMap, waypointsDefaultMap};
            default:
                return null;
        }
        */
        return switch (category) {
            case "others" -> new Map[]{othersMap, othersDefaultMap};
            case "notifs" -> new Map[]{notifsMap, notifsDefaultMap};
            case "buttonTimer" -> new Map[]{buttonTimerMap, buttonTimerDefaultMap};
            case "itemCooldown" -> new Map[]{itemCooldownMap, itemCooldownDefaultMap};
            case "waypoints" -> new Map[]{waypointsMap, waypointsDefaultMap};
            case "microTimer" -> new Map[]{microTimerMap, microTimerDefaultMap};
            default -> null;
        };
    }

    private <T> void createNewConfig(String prop, String defaultValue, Class<T> clazz) {
        String key = prop.split("\\.")[1];
        Map<String, JsonElement>[] maps = getMap(prop);
        Map<String, JsonElement> map = maps[0];
        Map<String, JsonElement> defaultMap = maps[1];
        Type type = TypeToken.get(clazz).getType();

        propertyTypes.put(prop, clazz);
        try {
            T TDefaultValue = DPTB2Utils.GSON.fromJson(defaultValue, type);
            map.put(key, DPTB2Utils.GSON.toJsonTree(TDefaultValue));
            defaultMap.put(key, DPTB2Utils.GSON.toJsonTree(TDefaultValue));
        } catch (Exception e) {
            map.put(key, DPTB2Utils.GSON.toJsonTree(defaultValue));
            defaultMap.put(key, DPTB2Utils.GSON.toJsonTree(defaultValue));
        }
    }

    public ModConfigs() {
        createNewConfig("notifs.shopUpdate", "false", Boolean.class);
        createNewConfig("notifs.bootsCollected", "false", Boolean.class);
        createNewConfig("notifs.slimeBoots", "true", Boolean.class);
        createNewConfig("notifs.doorSwitch", "false", Boolean.class);
        createNewConfig("notifs.buttonMayhem", "false", Boolean.class);
        createNewConfig("notifs.buttonDisable", "false", Boolean.class);
        createNewConfig("notifs.buttonImmunity", "false", Boolean.class);
        createNewConfig("notifs.dontDelaySfx", "false", Boolean.class);

        createNewConfig("others.autoCheer", "false", Boolean.class);
        createNewConfig("others.autoWelcome", "false", Boolean.class);

        // mistakes were made.
        createNewConfig("others.discordRamper", "true", Boolean.class);
        createNewConfig("others.consentRamper", "true", Boolean.class);
        createNewConfig("others.dptbotHost", "87.106.105.24", String.class);
        createNewConfig("others.dptbotPort", "10092", Integer.class);
        createNewConfig("others.broadcastToast", "false", Boolean.class);
        createNewConfig("others.broadcastChat", "true", Boolean.class);
        createNewConfig("others.woahSecretSetting", "false", Boolean.class); // lol
        createNewConfig("others.indicatorPath", "textures/indicator/icon.png", String.class);
        createNewConfig("others.incognito", "false", Boolean.class);
        createNewConfig("others.discColor", "5555FF", String.class);
        createNewConfig("others.wptbColor", "D2FFC8", String.class);
        createNewConfig("others.larpColor", "F5C8FF", String.class);
        createNewConfig("others.discBlocks", "[]", List.class);
        createNewConfig("others.wptbBlocks", "[]", List.class);
        createNewConfig("others.broadcastSounds", "true", Boolean.class);
        createNewConfig("others.connectAnywhere", "false", Boolean.class);

        createNewConfig("buttonTimer.enabled", "false", Boolean.class);
        createNewConfig("buttonTimer.textShadow", "false", Boolean.class);
        createNewConfig("buttonTimer.renderBackground", "true", Boolean.class);
        createNewConfig("buttonTimer.bgColor", "000000", String.class);
        createNewConfig("buttonTimer.bgOpacity", "39", Integer.class);
        createNewConfig("buttonTimer.renderBorder", "false", Boolean.class);
        createNewConfig("buttonTimer.borderColor", "FFFFFF", String.class);
        createNewConfig("buttonTimer.textColor", "FFFFFF", String.class);
        createNewConfig("buttonTimer.padding", "4", Integer.class);
        createNewConfig("buttonTimer.showLabel", "false", Boolean.class);
        createNewConfig("buttonTimer.labelText", "Button: ", String.class);
        createNewConfig("buttonTimer.showDecimals", "false", Boolean.class);
        createNewConfig("buttonTimer.colorCoding", "true", Boolean.class);
        createNewConfig("buttonTimer.warn1Seconds", "10", Integer.class);
        createNewConfig("buttonTimer.warn2Seconds", "12", Integer.class);
        createNewConfig("buttonTimer.warn3Seconds", "15", Integer.class);
        createNewConfig("buttonTimer.warn1Color", "FFFF55", String.class);
        createNewConfig("buttonTimer.warn2Color", "FFAA00", String.class);
        createNewConfig("buttonTimer.warn3Color", "FF5555", String.class);
        createNewConfig("buttonTimer.mayhemColor", "FF5555", String.class);
        createNewConfig("buttonTimer.chaos1Color", "00AAAA", String.class);
        createNewConfig("buttonTimer.chaos2Color", "FF55FF", String.class);
        createNewConfig("buttonTimer.chaos3Color", "AA00AA", String.class);
        createNewConfig("buttonTimer.hideWhenNA", "false", Boolean.class);
        createNewConfig("buttonTimer.posX", "0.5", Float.class);
        createNewConfig("buttonTimer.posY", "0.5", Float.class);
        createNewConfig("buttonTimer.scale", "1.0", Float.class);

        createNewConfig("itemCooldown.enabled", "false", Boolean.class);
        createNewConfig("itemCooldown.textShadow", "false", Boolean.class);
        createNewConfig("itemCooldown.renderBackground", "true", Boolean.class);
        createNewConfig("itemCooldown.bgColor", "000000", String.class);
        createNewConfig("itemCooldown.bgOpacity", "39", Integer.class);
        createNewConfig("itemCooldown.renderBorder", "false", Boolean.class);
        createNewConfig("itemCooldown.borderColor", "FFFFFF", String.class);
        createNewConfig("itemCooldown.textColor", "FFFFFF", String.class);
        createNewConfig("itemCooldown.padding", "5", Integer.class);
        createNewConfig("itemCooldown.lineSpacing", "20", Integer.class);
        createNewConfig("itemCooldown.textAlign", "left", String.class);
        createNewConfig("itemCooldown.showIcons", "true", Boolean.class);
        createNewConfig("itemCooldown.showBars", "true", Boolean.class);
        createNewConfig("itemCooldown.showText", "true", Boolean.class);
        createNewConfig("itemCooldown.showDecimals", "false", Boolean.class);
        createNewConfig("itemCooldown.barWidthScale", "1.0", Float.class);
        createNewConfig("itemCooldown.barHeight", "8", Integer.class);
        createNewConfig("itemCooldown.barColorStart", "55FF55", String.class);
        createNewConfig("itemCooldown.barColorEnd", "FF5555", String.class);
        createNewConfig("itemCooldown.barBgColor", "555555", String.class);
        createNewConfig("itemCooldown.sortOrder", "added", String.class);
        createNewConfig("itemCooldown.posX", "0", Float.class);
        createNewConfig("itemCooldown.posY", "0.5", Float.class);
        createNewConfig("itemCooldown.scale", "1.0", Float.class);

        createNewConfig("microTimer.enabled", "false", Boolean.class);
        createNewConfig("microTimer.textShadow", "false", Boolean.class);
        createNewConfig("microTimer.renderBackground", "true", Boolean.class);
        createNewConfig("microTimer.bgColor", "000000", String.class);
        createNewConfig("microTimer.bgOpacity", "39", Integer.class);
        createNewConfig("microTimer.renderBorder", "false", Boolean.class);
        createNewConfig("microTimer.borderColor", "FFFFFF", String.class);
        createNewConfig("microTimer.textColor", "FFFFFF", String.class);
        createNewConfig("microTimer.padding", "4", Integer.class);
        createNewConfig("microTimer.lineSpacing", "3", Integer.class);
        createNewConfig("microTimer.textAlign", "left", String.class);
        createNewConfig("microTimer.compactMode", "false", Boolean.class);
        createNewConfig("microTimer.doorCountdown", "true", Boolean.class);
        createNewConfig("microTimer.colorCoding", "true", Boolean.class);
        createNewConfig("microTimer.warn1Color", "FFFF55", String.class);
        createNewConfig("microTimer.warn2Color", "FFAA00", String.class);
        createNewConfig("microTimer.warn3Color", "FF5555", String.class);
        createNewConfig("microTimer.goodColor", "55FF55", String.class);
        createNewConfig("microTimer.hideWhenNA", "false", Boolean.class);
        createNewConfig("microTimer.showEvent", "true", Boolean.class);
        createNewConfig("microTimer.showBlessing", "true", Boolean.class);
        createNewConfig("microTimer.showTraffic", "true", Boolean.class);
        createNewConfig("microTimer.showDoor", "true", Boolean.class);
        createNewConfig("microTimer.showBank", "true", Boolean.class);
        createNewConfig("microTimer.posX", "0.25", Float.class);
        createNewConfig("microTimer.posY", "0.5", Float.class);
        createNewConfig("microTimer.scale", "1.0", Float.class);

        createNewConfig("waypoints.enabled", "false", Boolean.class);
    }

    public <T> T getConfig(String prop) {
        Map<String, JsonElement>[] maps = getMap(prop);
        String key = prop.split("\\.")[1];
        if (maps == null) return null;
        Map<String, JsonElement> map = maps[0];
        Map<String, JsonElement> defaultMap = maps[1];
        if (map == null || defaultMap == null) return null;
        Class<T> clazz = (Class<T>) propertyTypes.get(prop);

        if (!map.containsKey(key) || map.get(key) == null) {
            map.put(key, defaultMap.get(key));
        }
        try {
            T val = DPTB2Utils.GSON.fromJson(map.get(key), clazz);
            if (val == null) {
                map.put(key, defaultMap.get(key));
                return DPTB2Utils.GSON.fromJson(defaultMap.get(key), clazz);
            }
            return val;
        } catch (Exception e) {
            map.put(key, defaultMap.get(key));
            return DPTB2Utils.GSON.fromJson(defaultMap.get(key), clazz);
        }
    }

    public void resetCategory(String category) {
        Map<String, JsonElement>[] maps = getMap(category + ".enabled");
        if (maps == null || maps[0] == null || maps[1] == null) return;
        maps[0].clear();
        for (Map.Entry<String, JsonElement> entry : maps[1].entrySet()) {
            maps[0].put(entry.getKey(), entry.getValue().deepCopy());
        }
    }

    public <T> T setConfig(String prop, T value) {
        Map<String, JsonElement>[] maps = getMap(prop);
        String key = prop.split("\\.")[1];
        if (maps == null) return null;
        Map<String, JsonElement> map = maps[0];
        Map<String, JsonElement> defaultMap = maps[1];
        if (map == null || defaultMap == null) return null;
        Class<T> clazz = (Class<T>) propertyTypes.get(prop);

        JsonElement jsonValue = DPTB2Utils.GSON.toJsonTree(value, clazz);
        JsonElement oldValue = map.put(key, jsonValue);
        return oldValue == null ? null : DPTB2Utils.GSON.fromJson(oldValue, clazz);
    }

    public <T> T getDefaultConfig(String prop) {
        Map<String, JsonElement>[] maps = getMap(prop);
        String key = prop.split("\\.")[1];
        if (maps == null) return null;
        Map<String, JsonElement> defaultMap = maps[1];
        Class<T> clazz = (Class<T>) propertyTypes.get(prop);

        return DPTB2Utils.GSON.fromJson(defaultMap.get(key), clazz);
    }
}
