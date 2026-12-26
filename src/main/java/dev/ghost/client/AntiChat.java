package dev.ghost.client;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Local-only incoming chat protection. It never changes packets or server moderation. */
public final class AntiChat {
    private static final long WINDOW_MS = 8_000L;
    private static final int MAX_MESSAGES_PER_WINDOW = 7;
    private static final Map<String, SenderState> SENDERS = new ConcurrentHashMap<>();
    private static final Map<String, Long> RECENT_GLOBAL = new ConcurrentHashMap<>();

    private AntiChat() {}

    public static void register() {
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
            if (!GhostClient.MODULES.enabled("anti_chat")) return true;
            String raw = message.getString();
            String normalized = normalize(raw);
            String senderId = sender == null ? "unknown" : sender.id().toString();
            return allow(raw, normalized, senderId);
        });
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (!GhostClient.MODULES.enabled("anti_chat") || overlay) return true;
            String raw = message.getString();
            String normalized = normalize(raw);
            return allow(raw, normalized, "system");
        });
    }

    private static boolean allow(String raw, String normalized, String sender) {
        if (raw == null || raw.isBlank()) return true;
        long now = System.currentTimeMillis();
        if (GhostClient.MODULES.enabled("anti_chat_unicode") && looksLikeUnicodeAbuse(raw)) return false;
        if (GhostClient.MODULES.enabled("anti_chat_links") && containsRiskyLink(raw)) return false;
        if (GhostClient.MODULES.enabled("anti_chat_toxic") && containsToxicity(normalized)) return false;
        if (GhostClient.MODULES.enabled("anti_chat_scams") && containsScam(normalized)) return false;
        if (GhostClient.MODULES.enabled("anti_chat_caps") && isCapsFlood(raw)) return false;
        if (GhostClient.MODULES.enabled("anti_chat_repeat") && isRepeated(sender, normalized, now)) return false;
        if (GhostClient.MODULES.enabled("anti_chat_spam") && isRateLimited(sender, now)) return false;
        return true;
    }

    private static String normalize(String value) {
        String s = Normalizer.normalize(value, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        s = s.replaceAll("(?i)https?://", " http ");
        s = s.replaceAll("[\\p{Z}\\p{Punct}]+", " ");
        return s.replaceAll("\\s+", " ").trim();
    }

    private static boolean looksLikeUnicodeAbuse(String text) {
        int suspicious = 0;
        int visible = 0;
        for (int i = 0; i < text.length();) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            if (!Character.isWhitespace(cp)) visible++;
            int type = Character.getType(cp);
            if (type == Character.FORMAT || type == Character.PRIVATE_USE ||
                    (type == Character.NON_SPACING_MARK && cp > 0x036F) ||
                    (cp >= 0x202A && cp <= 0x202E) || (cp >= 0x2066 && cp <= 0x2069)) suspicious++;
        }
        return suspicious >= 3 || (visible > 8 && suspicious * 3 > visible);
    }

    private static boolean containsRiskyLink(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        return lower.matches("(?s).*https?://\\S+.*")
                || lower.matches("(?s).*www\\.[^\\s]+.*")
                || lower.matches("(?s).*(discord\\.gg/|discordapp\\.com/invite/|t\\.me/|bit\\.ly/|tinyurl\\.com/)[^\\s]*.*")
                || lower.matches("(?s).*\\b\\d{1,3}(?:\\.\\d{1,3}){3}:\\d{2,5}\\b.*");
    }

    private static boolean containsToxicity(String text) {
        // Conservative starter list; users can disable this filter if it catches ordinary words.
        String[] terms = {"fuck you", "f u c k", "shithead", "bastard", "orospu", "siktir", "amk", "aq", "yarrak", "pic", "piç", "ibne"};
        for (String term : terms) if ((" " + text + " ").contains(" " + normalize(term) + " ")) return true;
        return false;
    }

    private static boolean containsScam(String text) {
        String[] phrases = {"free nitro", "free minecoins", "claim your reward", "claim now", "you won a giveaway",
                "verify your account", "password", "bedava nitro", "bedava minecoin", "hesabini dogrula", "ödülünü al"};
        for (String phrase : phrases) if (text.contains(normalize(phrase))) return true;
        return false;
    }

    private static boolean isCapsFlood(String raw) {
        int letters = 0, upper = 0;
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (Character.isLetter(c)) { letters++; if (Character.isUpperCase(c)) upper++; }
        }
        return letters >= 12 && upper >= 10 && upper * 100 / letters >= 85;
    }

    private static boolean isRepeated(String sender, String normalized, long now) {
        if (normalized.length() < 4) return false;
        String key = sender + ':' + normalized;
        Long previous = RECENT_GLOBAL.put(key, now);
        RECENT_GLOBAL.entrySet().removeIf(e -> now - e.getValue() > WINDOW_MS);
        return previous != null && now - previous < WINDOW_MS;
    }

    private static boolean isRateLimited(String sender, long now) {
        SenderState state = SENDERS.computeIfAbsent(sender, ignored -> new SenderState());
        synchronized (state) {
            if (now - state.windowStart > WINDOW_MS) {
                state.windowStart = now;
                state.count = 0;
            }
            state.count++;
            return state.count > MAX_MESSAGES_PER_WINDOW;
        }
    }

    private static final class SenderState {
        long windowStart = System.currentTimeMillis();
        int count;
    }
}
