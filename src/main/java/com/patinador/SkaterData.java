package com.patinador;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

public final class SkaterData {
    /** Salvo no mundo: este aldeão é patinador. */
    public static final AttachmentType<Boolean> SKATER =
            AttachmentRegistry.createPersistent(id("skater"), Codec.BOOL);

    /** Salvo no mundo: recém-nascido aguardando a verificação do chão. */
    public static final AttachmentType<Boolean> PENDING =
            AttachmentRegistry.createPersistent(id("pending"), Codec.BOOL);

    /** Só enviado ao cliente: presente enquanto patina. (tickInicial << 4) | truque. */
    public static final AttachmentType<Long> ANIMATION = AttachmentRegistry.create(id("animation"),
            builder -> builder.syncWith(ByteBufCodecs.VAR_LONG, AttachmentSyncPredicate.all()));

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(PatinadorMod.ID, path);
    }

    public static void init() {
        // carrega a classe e registra os dados
    }
}
