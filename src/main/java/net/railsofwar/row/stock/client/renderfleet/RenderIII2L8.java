package net.railsofwar.row.stock.client.renderfleet;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.railsofwar.row.stock.client.RenderStock;
import net.railsofwar.row.stock.client.UtilRenderStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.plugin.IBrakeScrew;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.common.client.util.UtilModels.renderModel;
import static net.railsofwar.row.stock.client.ModelsStock.*;

public class RenderIII2L8 extends RenderStock{

	public RenderIII2L8(RenderManager renderManagerIn){
		super(renderManagerIn);
	}

	@Override
	public void render(RollingStock stock, float dx, float dy, float dz, float yaw, float pitch, float partial){
		GL11.glPushMatrix();
		GL11.glTranslated(dx, dy, dz);
		GL11.glRotatef(-yaw, 0F, 1F, 0F);
		GL11.glRotatef(pitch, 1F, 0F, 0F);
		GL11.glTranslatef(0, -stock.frame2stockOffset, 0);
		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		renderModel(III2L8Body);
		UtilRenderStock.doWheelset(((RollerFrame2A) stock.getFrame()).axleFrontPos, stock.wheelAngle[0], wheelset12);
		UtilRenderStock.doWheelset(((RollerFrame2A) stock.getFrame()).axleRearPos, stock.wheelAngle[1], wheelset12);
		UtilRenderStock.doRotaryVertical(-6f/16, 10f/16, -46f/16, 0f, III2L8Door);
		UtilRenderStock.doRotaryVertical(+6f/16, 10f/16, +46f/16, 180f, III2L8Door);
		UtilRenderStock.doRotaryVertical(-15f/16, 11f/16, -58f/16, +10f*0f, III2L8FenceLeft);
		UtilRenderStock.doRotaryVertical(+15f/16, 11f/16, -58f/16, -10f*0f, III2L8FenceRight);
		UtilRenderStock.doRotaryVertical(+15f/16, 11f/16, +58f/16, 180f+10f*0f, III2L8FenceLeft);
		UtilRenderStock.doRotaryVertical(-15f/16, 11f/16, +58f/16, 180f-10f*0f, III2L8FenceRight);
		UtilRenderStock.doBrakeScrewHandle((IBrakeScrew) stock, 8.5f/16, 10f/16, -62f/16, guterwagenBrakeHandleBrems, partial);
		UtilRenderStock.doBrakeScrewHook((IBrakeScrew) stock, 8.5f/16, 4f/16, -56f/16, 6f/16, -1.5f/16, III2L8BrakeHook, 9.4836f/16, guterwagenBrakeLinkStrap, partial);
		GL11.glTranslatef(0, -6f/16, 0);
		GL11.glRotatef(180f, 0, 1, 0);
		renderCouplers(stock, false, false, 0f/16);
		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity){
		return new ResourceLocation(txIII2L8);
	}
}
