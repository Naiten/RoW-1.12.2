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

public class RenderFlatbed extends RenderStock{

	public RenderFlatbed(RenderManager renderManagerIn){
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
		UtilModels.renderModel(flatbedBody);
		UtilModels.renderModel(flatbedDoorsClosed);

		GL11.glPushMatrix();
		GL11.glTranslated(0, 6f/16, 22f/16);
		GL11.glRotatef(-stock.wheelAngle[1], 1F, 0F, 0F);
		UtilModels.renderModel(wheelset12);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(0, 6f/16, -22f/16);
		GL11.glRotatef(-stock.wheelAngle[0], 1F, 0F, 0F);
		UtilModels.renderModel(wheelset12);
		GL11.glPopMatrix();

		renderCouplers(stock, false, false, 0f/16);
		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity){
		return new ResourceLocation(txFlatbed);
	}
}
