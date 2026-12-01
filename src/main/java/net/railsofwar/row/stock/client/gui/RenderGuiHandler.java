package net.railsofwar.row.stock.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.stock.RoWStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.packets.PacketWarn;

@Mod.EventBusSubscriber
public class RenderGuiHandler {
    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void on(GuiOpenEvent e) {
        if (e.getGui() == null && FMLClientHandler.instance().getClient().currentScreen instanceof GuiWarning
                && !((GuiWarning) FMLClientHandler.instance().getClient().currentScreen).isExpired())
            e.setCanceled(true);
    }

    @SubscribeEvent
    public static void on(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.player instanceof EntityPlayerMP) RoWStock.network.sendTo(new PacketWarn(), (EntityPlayerMP) e.player);
    }
}
