package net.railsofwar.row.stock.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.stock.core.RollingStock;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(Side.CLIENT)
public class HandlerPlayerRender{
	private static boolean didGL3 = false;

	@SubscribeEvent
	public static void on(RenderPlayerEvent.Pre event){
		EntityPlayer player = event.getEntityPlayer();
		if(player != null && player.isRiding() && player.getRidingEntity() != null &&
				player.getRidingEntity() instanceof RollingStock && !event.isCanceled()){
			didGL3 = true;
			RollingStock stock = (RollingStock) player.getRidingEntity();
//			stock.updateFrame();
//			stock.updatePassenger(player);
			float yaw = stock.prevRotationYaw+
					MathHelper.wrapDegrees(stock.rotationYaw-stock.prevRotationYaw)*event.getPartialRenderTick();
			float pitch = stock.prevRotationPitch+
					MathHelper.wrapDegrees(stock.rotationPitch-stock.prevRotationPitch)*event.getPartialRenderTick();
			double radian = Math.toRadians(yaw);
			GL11.glPushMatrix();
			GL11.glRotated(pitch, Math.cos(radian), 0F, Math.sin(radian));
		}
	}
	@SubscribeEvent
	public static void on(RenderPlayerEvent.Post event){
		if(didGL3) GL11.glPopMatrix();
		didGL3 = false;
	}
}
