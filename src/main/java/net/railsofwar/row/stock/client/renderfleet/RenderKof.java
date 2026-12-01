package net.railsofwar.row.stock.client.renderfleet;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.railsofwar.row.stock.client.RenderStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.plugin.IRegulatorD5;
import net.railsofwar.row.stock.core.plugin.IReverseD3;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.common.client.util.UtilModels.renderModel;
import static net.railsofwar.row.stock.client.ModelsStock.*;

public class RenderKof extends RenderStock{

	public RenderKof(RenderManager renderManagerIn){
		super(renderManagerIn);
	}

	@Override
	public void render(RollingStock stock, float dx, float dy, float dz, float yaw, float pitch, float partial){
		GL11.glPushMatrix();
		GL11.glTranslated(dx, dy, dz);
		GL11.glRotatef(180-yaw, 0F, 1F, 0F);
		GL11.glRotatef(-pitch, 1F, 0F, 0F);
		GL11.glTranslatef(0, -stock.frame2stockOffset-6f/16, 0);

		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		GL11.glPushMatrix();
		GL11.glTranslated(0F, 29f/16, 11.5f/16);
		GL11.glRotatef(-45F*(((IReverseD3) stock).getReverse().ordinal()-1), 1F, 0F, 0F);
		renderModel(KofReverse);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(-4f/16, 0F, 11f/16);
		GL11.glRotatef(-20F*(((IRegulatorD5) stock).getRegulator().ordinal()), 0F, 1F, 0F);
		renderModel(KofRegulator);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(18f/16, 0F, 10f/16);
		//GL11.glRotatef(90F, 0F, 1F, 0F);
		renderModel(KofBrake);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(0f/16, 26f/16, 12f/16);
		//GL11.glRotatef(15F, 1F, 0F, 0F);
		renderModel(KofHorn);
		GL11.glPopMatrix();

		renderModel(KofBody);
		GL11.glPushMatrix();
		GL11.glTranslated(0, 6f/16, 18f/16);
		GL11.glRotatef(-stock.wheelAngle[1], 1F, 0F, 0F);
		renderModel(wheelset12);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(0, 6f/16, -18f/16);
		GL11.glRotatef(-stock.wheelAngle[0], 1F, 0F, 0F);
		renderModel(wheelset12);
		GL11.glPopMatrix();
		renderCouplers(stock, false, false, 0f/16);

		//renderModel(KofLightsOff);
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
