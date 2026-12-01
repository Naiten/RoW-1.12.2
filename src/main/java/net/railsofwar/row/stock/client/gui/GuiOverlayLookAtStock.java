package net.railsofwar.row.stock.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.railsofwar.row.RoW;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.fleet.car.CarBrigadetender;

import static net.railsofwar.row.common.math.UtilMath.*;

@Mod.EventBusSubscriber
public class GuiOverlayLookAtStock extends Gui {

    private final int tex_width = 102, tex_height = 8, bar_width = 100, bar_height = 6;

    @SubscribeEvent
    public void renderOverlay(RenderGameOverlayEvent event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.TEXT) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == RayTraceResult.Type.ENTITY
                    && mc.objectMouseOver.entityHit instanceof RollingStock) {
                GlStateManager.disableAlpha();
                drawLine(mc, mc.objectMouseOver.entityHit.getName(), -2*mc.fontRenderer.FONT_HEIGHT);
                GlStateManager.enableAlpha();
            }
            for (RollingStock stock : RoW.getRespectiveStockMap(mc.world).values())
                if (stock != null && mc.world.isBlockLoaded(stock.getPosition()) && stock instanceof CarBrigadetender) {
                    CarBrigadetender car = (CarBrigadetender) stock;
                    EntityPlayer player = mc.player;
                    double reach = mc.playerController.getBlockReachDistance();
                    Vec3d eyes = player.getPositionEyes(0.0f);
                    Vec3d look = player.getLook(1.0f);
                    Vec3d end = eyes.addVector(look.x * reach, look.y * reach, look.z * reach);
                    float dist = (float) dist(stock.posX, stock.posY, stock.posZ, eyes, look);
                    if (dist <= car.stockRadius) {
                        double t = getProjT(stock.posX, stock.posY, stock.posZ, eyes, look);
                        Vec3d proj = new Vec3d(getProjX(t, eyes, look), getProjY(t, eyes, look), getProjZ(t, eyes, look));
                        boolean flag = isInVec(proj, eyes, end);
                        if (flag) {
                            if (false && mc.getRenderManager().isDebugBoundingBox())
                                car.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, proj);
                            RayTraceResult resultSeatFront = car.seatBoxRear.calculateIntercept(eyes, end);
                            RayTraceResult resultSeatRear = car.seatBoxFront.calculateIntercept(eyes, end);
                            RayTraceResult resultCouplerFront = car.couplerBoxFront.calculateIntercept(eyes, end);
                            RayTraceResult resultCouplerRear = car.couplerBoxRear.calculateIntercept(eyes, end);
                            if (resultSeatFront != null) {
                                if (false && mc.getRenderManager().isDebugBoundingBox())
                                    car.spawnParticle(EnumParticleTypes.REDSTONE, resultSeatFront.hitVec);
                                GlStateManager.disableAlpha();
                                drawLine(mc, "Brigadetender front seat", -2 * mc.fontRenderer.FONT_HEIGHT);
                                GlStateManager.enableAlpha();
                            } else if (resultSeatRear != null) {
                                if (false && mc.getRenderManager().isDebugBoundingBox())
                                    car.spawnParticle(EnumParticleTypes.REDSTONE, resultSeatRear.hitVec);
                                GlStateManager.disableAlpha();
//                                drawLine(mc, "Brigadetender rear seat", -2 * mc.fontRenderer.FONT_HEIGHT);
                                GlStateManager.enableAlpha();
                            } else if (resultCouplerFront != null) {
                                if (false && mc.getRenderManager().isDebugBoundingBox())
                                    car.spawnParticle(EnumParticleTypes.REDSTONE, resultCouplerFront.hitVec);
                                GlStateManager.disableAlpha();
                                drawLine(mc, "Brigadetender front coupler", -2 * mc.fontRenderer.FONT_HEIGHT);
                                GlStateManager.enableAlpha();
                            } else if (resultCouplerRear != null) {
                                if (false && mc.getRenderManager().isDebugBoundingBox())
                                    car.spawnParticle(EnumParticleTypes.REDSTONE, resultCouplerRear.hitVec);
                                GlStateManager.disableAlpha();
//                                drawLine(mc, "Brigadetender rear coupler", -2 * mc.fontRenderer.FONT_HEIGHT);
                                GlStateManager.enableAlpha();
                            }
                        }
                    }
                }

        }
    }

    public void drawLine(Minecraft mc, String line, int h) {
        ScaledResolution scaled = new ScaledResolution(mc);
        int width = scaled.getScaledWidth();
        int height = scaled.getScaledHeight();
        drawCenteredString(mc.fontRenderer, line,
                width / 2, height / 2 + (h += mc.fontRenderer.FONT_HEIGHT),
                Integer.parseInt("FFAA00", 16));
    }

    public void drawLines(Minecraft mc, String[] lines, int h) {
        for (String line : lines)
            drawCenteredString(mc.fontRenderer, line,
                    mc.displayWidth / 2, (mc.displayHeight / 2) + (h += mc.fontRenderer.FONT_HEIGHT),
                    Integer.parseInt("FFAA00", 16));
    }
}
