package dev.ghost.client;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ModuleRegistry {
    private final Map<String, ClientModule> modules = new LinkedHashMap<>();
    private final Map<String, Boolean> previous = new LinkedHashMap<>();

    public void register(ClientModule module) {
        modules.put(module.id(), module);
        previous.put(module.id(), module.enabled());
    }

    public void registerDefaults() {
        register(new ClientModule("toggle_sprint", "Toggle Sprint", "Movement", "Automatically sprint while moving.", false));
        register(new ClientModule("zoom", "Zoom", "Visual", "Hold Use Item to zoom in.", false));
        register(new ClientModule("fullbright", "Fullbright", "Visual", "Sets vanilla brightness to maximum.", false));
        register(new ClientModule("coordinates", "Coordinates", "HUD", "Coordinate HUD module slot.", false));
        register(new ClientModule("fps_counter", "FPS Counter", "HUD", "FPS display module slot.", false));
        register(new ClientModule("keystrokes", "Keystrokes", "HUD", "Keystrokes display module slot.", false));
        register(new ClientModule("armor_status", "Armor Status", "HUD", "Armor status module slot.", false));
        register(new ClientModule("item_durability", "Item Durability", "HUD", "Durability display module slot.", false));
        register(new ClientModule("clock", "World Clock", "HUD", "World time display module slot.", false));
        register(new ClientModule("crosshair_custom", "Custom Crosshair", "Visual", "Custom crosshair module slot.", false));
        register(new ClientModule("hit_color", "Hit Color", "Visual", "Hit feedback module slot.", false));
        register(new ClientModule("custom_sky", "Custom Sky", "Visual", "Tint the overworld sky with a selectable preset.", false));
        register(new ClientModule("rainbow_hud", "Rainbow HUD", "HUD", "Animated rainbow strip across the HUD.", false));
        register(new ClientModule("chat_timestamps", "Chat Timestamps", "Interface", "Chat timestamp module slot.", false));
        register(new ClientModule("anti_chat", "ANTI CHAT - MASTER", "Protection", "Master switch for local incoming-chat filtering.", true));
        register(new ClientModule("anti_chat_spam", "Anti Spam / Flood", "Protection", "Rate-limit repeated incoming messages per sender.", true));
        register(new ClientModule("anti_chat_repeat", "Anti Repeat", "Protection", "Hide duplicate messages from the same sender.", true));
        register(new ClientModule("anti_chat_links", "Anti Scam Links", "Protection", "Hide common invite, shortener, website and IP:port links.", true));
        register(new ClientModule("anti_chat_toxic", "Anti Toxic", "Protection", "Hide messages matching a conservative Turkish/English blocklist.", true));
        register(new ClientModule("anti_chat_scams", "Anti Scam Phrases", "Protection", "Hide common fake reward, verification and Nitro bait.", true));
        register(new ClientModule("anti_chat_unicode", "Anti Unicode Abuse", "Protection", "Hide messages using suspicious invisible or directional Unicode controls.", true));
        register(new ClientModule("anti_chat_caps", "Anti Caps Flood", "Protection", "Hide long messages written almost entirely in uppercase.", true));
    }

    public Collection<ClientModule> all() { return modules.values(); }
    public boolean enabled(String id) { return modules.containsKey(id) && modules.get(id).enabled(); }
    public boolean wasEnabled(String id) { return previous.getOrDefault(id, false); }
    public void finishTick() { modules.forEach((id, module) -> previous.put(id, module.enabled())); }
    public void toggle(String id) {
        ClientModule module = modules.get(id);
        if (module != null) {
            module.toggle();
            GhostConfig.save();
        }
    }
    public void setEnabled(String id, boolean enabled) {
        ClientModule module = modules.get(id);
        if (module != null) {
            module.setEnabled(enabled);
            GhostConfig.save();
        }
    }
    public void restore(Map<String, Boolean> states) {
        states.forEach((id, value) -> {
            if (modules.containsKey(id)) modules.get(id).setEnabled(value);
        });
    }
    public Map<String, Boolean> states() {
        Map<String, Boolean> out = new LinkedHashMap<>();
        modules.forEach((id, module) -> out.put(id, module.enabled()));
        return out;
    }
}
