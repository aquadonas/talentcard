package com.dannysaot.talentcards;

import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerTalentData {

    private PlayerTalentData() {}

    // ── IFrames ───────────────────────────────────────────────────────────────
    private static final Map<UUID, Long> iframeExpiry = new ConcurrentHashMap<>();

    public static void grantIFrames(UUID uuid, int ticks) {
        long expiry = System.currentTimeMillis() + (ticks * 50L);
        iframeExpiry.merge(uuid, expiry, Math::max);
    }

    public static boolean hasIFrames(UUID uuid) {
        Long expiry = iframeExpiry.get(uuid);
        return expiry != null && System.currentTimeMillis() < expiry;
    }

    /** No-op — iframe expiry is timestamp-based. */
    public static void tickIFrames(UUID uuid) {}

    // ── Immortal (once per life) ──────────────────────────────────────────────
    private static final Set<UUID> immortalUsed = ConcurrentHashMap.newKeySet();

    public static boolean isImmortalOnCooldown(UUID uuid) {
        return immortalUsed.contains(uuid);
    }

    public static void setImmortalCooldown(UUID uuid) {
        immortalUsed.add(uuid);
    }

    // ── Reflex cooldown ───────────────────────────────────────────────────────
    private static final Map<UUID, Long> reflexCooldown = new ConcurrentHashMap<>();
    private static final long REFLEX_COOLDOWN_MS = 5000L;

    public static boolean isReflexOnCooldown(UUID uuid) {
        Long last = reflexCooldown.get(uuid);
        return last != null && System.currentTimeMillis() - last < REFLEX_COOLDOWN_MS;
    }

    public static void setReflexCooldown(UUID uuid) {
        reflexCooldown.put(uuid, System.currentTimeMillis());
    }

    // ── Second wind / emergency gas (once per life) ───────────────────────────
    private static final Set<UUID> secondWindUsed   = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> emergencyGasUsed = ConcurrentHashMap.newKeySet();

    public static boolean hasUsedSecondWind(UUID uuid)  { return secondWindUsed.contains(uuid); }
    public static void markSecondWindUsed(UUID uuid)     { secondWindUsed.add(uuid); }
    public static boolean hasUsedEmergencyGas(UUID uuid) { return emergencyGasUsed.contains(uuid); }
    public static void markEmergencyGasUsed(UUID uuid)   { emergencyGasUsed.add(uuid); }

    // ── Tempo cooldown ────────────────────────────────────────────────────────
    private static final Map<UUID, Long> tempoCooldown = new ConcurrentHashMap<>();
    private static final long TEMPO_COOLDOWN_MS = 3000L;

    public static boolean isTempoCooldown(UUID uuid) {
        Long last = tempoCooldown.get(uuid);
        return last != null && System.currentTimeMillis() - last < TEMPO_COOLDOWN_MS;
    }

    public static void setTempoCooldown(UUID uuid) {
        tempoCooldown.put(uuid, System.currentTimeMillis());
    }

    /** No-op — tempo cooldown is timestamp-based. */
    public static void tickTempo(UUID uuid) {}

    // ── Respawn ───────────────────────────────────────────────────────────────

    public static void onRespawn(UUID uuid) {
        iframeExpiry.remove(uuid);
        immortalUsed.remove(uuid);
        reflexCooldown.remove(uuid);
        secondWindUsed.remove(uuid);
        emergencyGasUsed.remove(uuid);
        tempoCooldown.remove(uuid);
    }

    // ── Talent check helper ───────────────────────────────────────────────────

    public static boolean hasTalent(ServerPlayerEntity player, String talentId) {
        if (player.getServer() == null) return false;
        return TalentStorage.get(player.getServer()).hasTalent(player.getUuid(), talentId);
    }
}