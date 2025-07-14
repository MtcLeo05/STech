package com.leo.stech.init;

import com.leo.stech.STech;
import com.leo.stech.data.BasicInventory;
import com.leo.stech.data.FaceConfiguration;
import com.mojang.serialization.Codec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class STAttachmentTypes {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, STech.MODID);

    public static final Supplier<AttachmentType<BasicInventory>> INVENTORY = ATTACHMENT_TYPES.register(
        "inventory",
        () -> AttachmentType.builder(() -> BasicInventory.EMPTY)
            .serialize(BasicInventory.CODEC)
            .build()
    );

    public static final Supplier<AttachmentType<FaceConfiguration>> FACE_CONFIGURATION = ATTACHMENT_TYPES.register(
        "face_configuration",
        () -> AttachmentType.builder(() -> new FaceConfiguration())
            .serialize(FaceConfiguration.CODEC)
            .build()
    );

    public static final Supplier<AttachmentType<String>> CUSTOM_BLOCK_ID = ATTACHMENT_TYPES.register(
        "custom_block_id",
        () -> AttachmentType.builder(() -> "")
            .serialize(Codec.STRING)
            .build()
    );
}
