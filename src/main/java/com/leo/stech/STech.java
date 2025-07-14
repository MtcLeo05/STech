package com.leo.stech;

import com.leo.stech.init.STAttachmentTypes;
import com.leo.stech.init.BlockRegistry;
import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.config.ServerResourcePackConfigurationTask;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent;
import org.slf4j.Logger;

import java.util.UUID;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(STech.MODID)
public class STech {
    public static final String MODID = "stech";
    public static final Logger LOGGER = LogUtils.getLogger();


    public STech(IEventBus modEventBus, ModContainer modContainer) {
        STAttachmentTypes.ATTACHMENT_TYPES.register(modEventBus);

        BlockRegistry.init();

        modEventBus.addListener(STech::registerConfigurationTasks);
    }

    @SubscribeEvent
    public static void registerConfigurationTasks(RegisterConfigurationTasksEvent event) {
        event.register(new ServerResourcePackConfigurationTask(
            new MinecraftServer.ServerResourcePackInfo(
                UUID.fromString("9ffbe058-e6b8-4e41-8114-cd44a10741b4"),
                "https://github.com/MtcLeo05/STech-Resources/raw/refs/heads/main/STech-Resources.zip",
                "65b2faba46ea22147d980921ac9821a541dc15bc",
                true,
                null
            )));
    }
}
