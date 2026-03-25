package com.dannysaot.talentcards;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;

import java.util.*;

public class TalentStorage extends PersistentState {

    private static final String DATA_KEY = "talentcards";

    private final Map<String, Set<String>>   playerTalents  = new HashMap<>();
    private final Map<String, List<String>>  pendingOffers  = new HashMap<>();

    private static final Type<TalentStorage> TYPE = new Type<>(
            TalentStorage::new,
            TalentStorage::fromNbt,
            null
    );

    public static TalentStorage get(MinecraftServer server) {
        PersistentStateManager psm = server.getWorld(World.OVERWORLD).getPersistentStateManager();
        return psm.getOrCreate(TYPE, DATA_KEY);
    }

    private static TalentStorage fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        TalentStorage storage = new TalentStorage();

        NbtCompound playersNbt = nbt.getCompound("players");
        for (String uuidStr : playersNbt.getKeys()) {
            NbtList list = playersNbt.getList(uuidStr, 8);
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < list.size(); i++) ids.add(list.getString(i));
            storage.playerTalents.put(uuidStr, ids);
        }

        NbtCompound offersNbt = nbt.getCompound("pendingOffers");
        for (String uuidStr : offersNbt.getKeys()) {
            NbtList list = offersNbt.getList(uuidStr, 8);
            List<String> ids = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) ids.add(list.getString(i));
            storage.pendingOffers.put(uuidStr, ids);
        }

        return storage;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtCompound playersNbt = new NbtCompound();
        for (Map.Entry<String, Set<String>> entry : playerTalents.entrySet()) {
            NbtList list = new NbtList();
            for (String id : entry.getValue()) list.add(NbtString.of(id));
            playersNbt.put(entry.getKey(), list);
        }
        nbt.put("players", playersNbt);

        NbtCompound offersNbt = new NbtCompound();
        for (Map.Entry<String, List<String>> entry : pendingOffers.entrySet()) {
            NbtList list = new NbtList();
            for (String id : entry.getValue()) list.add(NbtString.of(id));
            offersNbt.put(entry.getKey(), list);
        }
        nbt.put("pendingOffers", offersNbt);

        return nbt;
    }

    // ── Owned talents ─────────────────────────────────────────────────────────

    public Set<String> getTalents(UUID playerUUID) {
        return Collections.unmodifiableSet(
                playerTalents.getOrDefault(playerUUID.toString(), Collections.emptySet()));
    }

    public boolean addTalent(UUID playerUUID, String talentId) {
        Set<String> set = playerTalents.computeIfAbsent(playerUUID.toString(), k -> new HashSet<>());
        boolean added = set.add(talentId);
        if (added) markDirty();
        return added;
    }

    public boolean hasTalent(UUID playerUUID, String talentId) {
        Set<String> set = playerTalents.get(playerUUID.toString());
        return set != null && set.contains(talentId);
    }

    public void clearTalents(UUID playerUUID) {
        playerTalents.remove(playerUUID.toString());
        markDirty();
    }

    public boolean removeTalent(UUID playerUUID, String talentId) {
        Set<String> set = playerTalents.get(playerUUID.toString());
        if (set == null) return false;
        boolean removed = set.remove(talentId);
        if (removed) markDirty();
        return removed;
    }

    // ── Pending offer ──────────────────────────────────────────────────────────

    public List<String> getPendingOffer(UUID playerUUID) {
        return pendingOffers.get(playerUUID.toString());
    }

    public void setPendingOffer(UUID playerUUID, List<String> cardIds) {
        pendingOffers.put(playerUUID.toString(), new ArrayList<>(cardIds));
        markDirty();
    }

    public void clearPendingOffer(UUID playerUUID) {
        pendingOffers.remove(playerUUID.toString());
        markDirty();
    }

    // ── Fold bonus ─────────────────────────────────────────────────────────────

    private final Set<String> foldBonusPlayers = new HashSet<>();

    public boolean hasFoldBonus(UUID playerUUID) {
        return foldBonusPlayers.contains(playerUUID.toString());
    }

    public void setFoldBonus(UUID playerUUID, boolean value) {
        if (value) foldBonusPlayers.add(playerUUID.toString());
        else foldBonusPlayers.remove(playerUUID.toString());
        markDirty();
    }
}