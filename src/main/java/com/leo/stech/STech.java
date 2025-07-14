package com.leo.stech;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(STech.MODID)
public class STech {
    public static final String MODID = "stech";
    private static final Logger LOGGER = LogUtils.getLogger();

    public STech(IEventBus modEventBus, ModContainer modContainer) {
    }
}
