package net.railsofwar.row.stock.client.renderfleet;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.railsofwar.row.stock.client.RenderStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.fleet.loco.LocoPakisBaru;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.common.client.util.UtilModels.renderModel;
import static net.railsofwar.row.stock.client.ModelsStock.*;

public class RenderPakisBaru extends RenderStock{

	public RenderPakisBaru(RenderManager renderManagerIn){
		super(renderManagerIn);
	}

	@Override
	public void render(RollingStock stock, float dx, float dy, float dz, float yaw, float pitch, float partial){
		LocoPakisBaru baru = (LocoPakisBaru) stock;
		float yawTruck = baru.getFrame().truck.azimuthPrev+
				MathHelper.wrapDegrees(baru.getFrame().truck.azimuth-baru.getFrame().truck.azimuthPrev)*partial;
		GL11.glPushMatrix();
		GL11.glTranslated(dx, dy, dz);
		GL11.glRotatef(-yaw, 0F, 1F, 0F);
		GL11.glRotatef(pitch, 1F, 0F, 0F);
		GL11.glTranslatef(0, -stock.frame2stockOffset, 0);

		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);

		renderModel(pakisbaruBody);
		GL11.glPushMatrix();
		GL11.glRotatef(180f, 0F, 1F, 0F);
		GL11.glTranslatef(0, -6f/16, 0);
		renderCouplerRear(stock, true, false, 0f/16);
		GL11.glPopMatrix();
		GL11.glPushMatrix();
		GL11.glTranslated(0, 0, 7.5f/16);
		GL11.glRotatef(stock.wheelAngle[1], 1F, 0F, 0F);
		renderModel(pakisbaruWheelset);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(0, 0, -7.5f/16);
		GL11.glRotatef(stock.wheelAngle[0], 1F, 0F, 0F);
		renderModel(pakisbaruWheelset);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(0, 0, 17.5f/16);
		GL11.glRotatef(yaw-yawTruck, 0F, 1F, 0F);
		renderModel(pakisbaruTruck);

		GL11.glPushMatrix();
		GL11.glTranslated(0, 0, 26f/16);
		GL11.glRotatef(stock.wheelAngle[1], 1F, 0F, 0F);
		renderModel(pakisbaruWheelset);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(0, 0, 11f/16);
		GL11.glRotatef(stock.wheelAngle[0], 1F, 0F, 0F);
		renderModel(pakisbaruWheelset);
		GL11.glPopMatrix();
		GL11.glPushMatrix();
		GL11.glRotatef(180f, 0F, 1F, 0F);
		GL11.glTranslatef(0, -6f/16, 0);
//		renderCouplerFront(stock, true);
		GL11.glPopMatrix();
		GL11.glPopMatrix();

//		renderCouplers(stock, true);

//		Minecraft.getMinecraft().entityRenderer.disableLightmap();
//		renderModel(KofLightsOn);
//		Minecraft.getMinecraft().entityRenderer.enableLightmap();
		/*GlStateManager.enableColorMaterial();
		GlStateManager.enableOutlineMode(0xFFFFFF);
		renderModel(KofLightsOn);
		GlStateManager.disableOutlineMode();
		GlStateManager.disableColorMaterial();*/

		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity){
		return new ResourceLocation(txKof);
	}
}
