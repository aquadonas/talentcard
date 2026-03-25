package com.dannysaot.talentcards;

import com.dannysaot.talentcards.network.TalentPackets;
import com.dannysaot.talentcards.network.TalentServerPacketHandler;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class TalentCardCommand {

    private TalentCardCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess access,
                                CommandManager.RegistrationEnvironment env) {

        dispatcher.register(
                CommandManager.literal("talentcards")
                        .requires(src -> src.hasPermissionLevel(2))
                        // /talentcards <targets> — gives 1 hand
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ctx -> {
                                    Collection<ServerPlayerEntity> targets =
                                            EntityArgumentType.getPlayers(ctx, "targets");
                                    int count = 0;
                                    for (ServerPlayerEntity player : targets) {
                                        giveHand(player, ctx.getSource().getServer());
                                        count++;
                                    }
                                    final int fc = count;
                                    ctx.getSource().sendFeedback(
                                            () -> Text.literal("§aTriggered talent hand for " + fc + " player(s)."), true);
                                    return count;
                                })
                                // /talentcards <targets> <hands> — gives multiple hands
                                .then(CommandManager.argument("hands", IntegerArgumentType.integer(1, 100))
                                        .executes(ctx -> {
                                            Collection<ServerPlayerEntity> targets =
                                                    EntityArgumentType.getPlayers(ctx, "targets");
                                            int hands = IntegerArgumentType.getInteger(ctx, "hands");
                                            int count = 0;
                                            for (ServerPlayerEntity player : targets) {
                                                for (int i = 0; i < hands; i++) {
                                                    giveHand(player, ctx.getSource().getServer());
                                                }
                                                count++;
                                            }
                                            final int fc = count;
                                            final int fh = hands;
                                            ctx.getSource().sendFeedback(
                                                    () -> Text.literal("§aTriggered " + fh + " talent hand(s) for " + fc + " player(s)."), true);
                                            return count;
                                        })
                                )
                        )
                        .then(CommandManager.literal("clear")
                                .requires(src -> src.hasPermissionLevel(4))
                                .then(CommandManager.argument("target", EntityArgumentType.player())
                                        .executes(ctx -> {
                                            ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                                            TalentStorage storage = TalentStorage.get(ctx.getSource().getServer());
                                            storage.clearTalents(target.getUuid());
                                            storage.clearPendingOffer(target.getUuid());
                                            storage.setFoldBonus(target.getUuid(), false);
                                            ctx.getSource().sendFeedback(
                                                    () -> Text.literal("§aCleared all talent data for " + target.getName().getString()), true);
                                            target.sendMessage(Text.literal("§cAn admin cleared all your talents."), false);
                                            return 1;
                                        })
                                )
                        )
                        // /talentcards discard <target> <talentId> — removes a specific talent
                        .then(CommandManager.literal("discard")
                                .requires(src -> src.hasPermissionLevel(2))
                                .then(CommandManager.argument("target", EntityArgumentType.player())
                                        .then(CommandManager.argument("talentId", StringArgumentType.word())
                                                .executes(ctx -> {
                                                    ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                                                    String talentId = StringArgumentType.getString(ctx, "talentId");
                                                    TalentStorage storage = TalentStorage.get(ctx.getSource().getServer());

                                                    if (!storage.hasTalent(target.getUuid(), talentId)) {
                                                        ctx.getSource().sendError(Text.literal("§c" + target.getName().getString()
                                                                + " does not have talent: " + talentId));
                                                        return 0;
                                                    }

                                                    storage.removeTalent(target.getUuid(), talentId);
                                                    ctx.getSource().sendFeedback(
                                                            () -> Text.literal("§aRemoved talent §e" + talentId
                                                                    + "§a from " + target.getName().getString()), true);
                                                    target.sendMessage(Text.literal(
                                                            "§cAn admin removed your talent: §e" + talentId), false);
                                                    return 1;
                                                })
                                        )
                                )
                        )
        );

        dispatcher.register(
                CommandManager.literal("mytalents")
                        .executes(ctx -> {
                            try {
                                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                Set<String> owned = TalentStorage.get(ctx.getSource().getServer())
                                        .getTalents(player.getUuid());
                                ServerPlayNetworking.send(player, new TalentPackets.OpenViewerPayload(owned));
                                return 1;
                            } catch (Exception e) {
                                ctx.getSource().sendError(Text.literal("Only players can use /mytalents."));
                                return 0;
                            }
                        })
        );
    }

    public static void giveHand(ServerPlayerEntity player, MinecraftServer server) {
        TalentStorage storage = TalentStorage.get(server);

        if (storage.getPendingOffer(player.getUuid()) != null) {
            player.sendMessage(Text.literal("§eYou already have a Talent Hand waiting! Press H to open it."), false);
            return;
        }

        boolean hasFoldBonus = storage.hasFoldBonus(player.getUuid());
        int cardCount = hasFoldBonus ? 4 : 3;
        if (hasFoldBonus) {
            storage.setFoldBonus(player.getUuid(), false);
        }

        Set<String> owned = storage.getTalents(player.getUuid());
        List<TalentCard> offers = TalentRegistry.rollN(owned, new Random(), cardCount);

        if (offers.isEmpty()) {
            player.sendMessage(Text.literal("§eYou have already unlocked every talent!"), false);
            return;
        }

        List<String> ids = offers.stream().map(c -> c.id).toList();
        storage.setPendingOffer(player.getUuid(), ids);

        player.sendMessage(Text.literal(
                "§6✦ §eA Talent Hand awaits! §7Press §eH §7to reveal your " + cardCount + " cards."), false);

        TalentServerPacketHandler.notifyHandAvailable(player);
    }
}