package com.op.minerhelper;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(MinerHelper.MODID)
public class MinerHelper {
    public static final String MODID = "minerhelper";

    public MinerHelper(IEventBus modBus) {
        if (FMLEnvironment.dist != Dist.CLIENT) return;

        Config.load();

        modBus.register(Keybinds.class);

        MinecraftForge.EVENT_BUS.register(new SelectionHandler());
        MinecraftForge.EVENT_BUS.register(new MiningHandler());
        MinecraftForge.EVENT_BUS.register(new RenderHandler());
        MinecraftForge.EVENT_BUS.register(new Keybinds());
    }
}
