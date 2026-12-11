package com.op.minerhelper;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SelectionHandler {
    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide()) return;
        if (event.getEntity() != Minecraft.getInstance().player) return;
        if (!Minecraft.getInstance().player.isShiftKeyDown()) return;
        BlockPos pos = event.getPos();
        Config.addSaved(pos);
        event.setCanceled(true);
    }
}
