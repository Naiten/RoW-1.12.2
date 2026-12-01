package net.railsofwar.row.stock.client.renderfleet;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.railsofwar.row.common.client.util.UtilModels;
import net.railsofwar.row.stock.client.RenderStock;
import net.railsofwar.row.stock.core.RollingStock;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.stock.client.ModelsStock.*;

public class RenderMinecart extends RenderStock{

	public RenderMinecart(RenderManager manager){
		super(manager);
	}

	@Override
	public void render(RollingStock stock, float dx, float dy, float dz, float yaw, float pitch, float partial){
		GL11.glPushMatrix();
		GL11.glTranslated(dx, dy, dz);

		GL11.glRotatef(-yaw, 0f, 1f, 0f);
		GL11.glRotatef(pitch, 1f, 0f, 0f);
		GL11.glTranslatef(0, -stock.frame2stockOffset, 0);
		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		UtilModels.renderModel(minecartFrame);

		GL11.glPushMatrix();
		GL11.glTranslated(0, 12.5f/16, 0);
		UtilModels.renderModel(minecartBody);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(0, 0, 7f/16);
		GL11.glRotatef(stock.wheelAngle[1], 1f, 0f, 0f);
		UtilModels.renderModel(minecartWheelset);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(0, 0, -7f/16);
		GL11.glRotatef(stock.wheelAngle[0], 1f, 0f, 0f);
		UtilModels.renderModel(minecartWheelset);
		GL11.glPopMatrix();

		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity){
		return new ResourceLocation(txFlatbed);
	}
}
