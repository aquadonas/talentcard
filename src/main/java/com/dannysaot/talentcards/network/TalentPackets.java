package com.dannysaot.talentcards.network;

import com.dannysaot.talentcards.TalentCard;
import com.dannysaot.talentcards.TalentRegistry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.*;

public final class TalentPackets {

    private TalentPackets() {}

    private static final String MOD_ID = "talentcards";

    public record RequestOffersPayload() implements CustomPayload {
        public static final Id<RequestOffersPayload> ID = new Id<>(Identifier.of(MOD_ID, "request_offers"));
        public static final PacketCodec<RegistryByteBuf, RequestOffersPayload> CODEC = PacketCodec.unit(new RequestOffersPayload());
        @Override public Id<RequestOffersPayload> getId() { return ID; }
    }

    public record SendOffersPayload(List<String> cardIds) implements CustomPayload {
        public static final Id<SendOffersPayload> ID = new Id<>(Identifier.of(MOD_ID, "send_offers"));
        public static final PacketCodec<RegistryByteBuf, SendOffersPayload> CODEC = PacketCodec.of(
                (v, buf) -> { buf.writeInt(v.cardIds().size()); for (String id : v.cardIds()) buf.writeString(id); },
                buf -> { int c = buf.readInt(); List<String> ids = new ArrayList<>(); for (int i=0;i<c;i++) ids.add(buf.readString()); return new SendOffersPayload(ids); }
        );
        @Override public Id<SendOffersPayload> getId() { return ID; }
        public List<TalentCard> resolveCards() {
            List<TalentCard> r = new ArrayList<>();
            for (String id : cardIds) { TalentCard c = TalentRegistry.getById(id); if (c!=null) r.add(c); }
            return r;
        }
    }

    public record PickCardPayload(String cardId) implements CustomPayload {
        public static final Id<PickCardPayload> ID = new Id<>(Identifier.of(MOD_ID, "pick_card"));
        public static final PacketCodec<RegistryByteBuf, PickCardPayload> CODEC = PacketCodec.of(
                (v, buf) -> buf.writeString(v.cardId()), buf -> new PickCardPayload(buf.readString()));
        @Override public Id<PickCardPayload> getId() { return ID; }
    }

    public record PickConfirmedPayload(String cardId) implements CustomPayload {
        public static final Id<PickConfirmedPayload> ID = new Id<>(Identifier.of(MOD_ID, "pick_confirmed"));
        public static final PacketCodec<RegistryByteBuf, PickConfirmedPayload> CODEC = PacketCodec.of(
                (v, buf) -> buf.writeString(v.cardId()), buf -> new PickConfirmedPayload(buf.readString()));
        @Override public Id<PickConfirmedPayload> getId() { return ID; }
    }

    public record OpenViewerPayload(Set<String> ownedIds) implements CustomPayload {
        public static final Id<OpenViewerPayload> ID = new Id<>(Identifier.of(MOD_ID, "open_viewer"));
        public static final PacketCodec<RegistryByteBuf, OpenViewerPayload> CODEC = PacketCodec.of(
                (v, buf) -> { buf.writeInt(v.ownedIds().size()); for (String id : v.ownedIds()) buf.writeString(id); },
                buf -> { int c = buf.readInt(); Set<String> ids = new HashSet<>(); for (int i=0;i<c;i++) ids.add(buf.readString()); return new OpenViewerPayload(ids); }
        );
        @Override public Id<OpenViewerPayload> getId() { return ID; }
    }

    public record FoldPayload() implements CustomPayload {
        public static final Id<FoldPayload> ID = new Id<>(Identifier.of(MOD_ID, "fold"));
        public static final PacketCodec<RegistryByteBuf, FoldPayload> CODEC = PacketCodec.unit(new FoldPayload());
        @Override public Id<FoldPayload> getId() { return ID; }
    }

    /** Tells the client whether they have a pending talent hand (shows/hides star icon). */
    public record HandStatusPayload(boolean hasPending) implements CustomPayload {
        public static final Id<HandStatusPayload> ID = new Id<>(Identifier.of(MOD_ID, "hand_status"));
        public static final PacketCodec<RegistryByteBuf, HandStatusPayload> CODEC = PacketCodec.of(
                (v, buf) -> buf.writeBoolean(v.hasPending()), buf -> new HandStatusPayload(buf.readBoolean()));
        @Override public Id<HandStatusPayload> getId() { return ID; }
    }
}
