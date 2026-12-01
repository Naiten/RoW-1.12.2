package net.railsofwar.row.stock.client.renderfleet;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.railsofwar.row.common.client.util.UtilModels;
import net.railsofwar.row.stock.client.RenderStock;
import net.railsofwar.row.stock.client.UtilRenderStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.plugin.IBrakeScrew;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;
import net.railsofwar.row.stock.fleet.car.CarGuterwagenBrems;
import net.railsofwar.row.stock.fleet.car.CarGuterwagenBremserhaus;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.stock.client.ModelsStock.*;

public class RenderGuterwagen extends RenderStock{
	public RenderGuterwagen(RenderManager renderManagerIn){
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
		if(stock instanceof CarGuterwagenBremserhaus){
			UtilModels.renderModel(guterwagenBremserhausBody);
			UtilRenderStock.doBrakeScrewHandle((IBrakeScrew) stock, 4.5f/16, 12f/16, -37f/16, guterwagenBrakeHandleBremserhaus, partial);
			UtilRenderStock.doBrakeScrewHook((IBrakeScrew) stock, 4.5f/16, 6f/16, -43f/16, -6f/16, -1.5f/16, guterwagenBrakeHookBremserhaus, 9.4836f/16, guterwagenBrakeLinkStrap, partial);
		}else if(stock instanceof CarGuterwagenBrems){
			UtilModels.renderModel(guterwagenBremsBody);
			UtilRenderStock.doBrakeScrewHandle((IBrakeScrew) stock, 8.5f/16, 10f/16, -49f/16, guterwagenBrakeHandleBrems, partial);
			UtilRenderStock.doBrakeScrewHook((IBrakeScrew) stock, 8.5f/16, 4f/16, -43f/16, 6f/16, -1.5f/16, guterwagenBrakeHookBrems, 9.4836f/16, guterwagenBrakeLinkStrap, partial);
		}else
			UtilModels.renderModel(guterwagenRegularBody);

		UtilRenderStock.doWheelset(((RollerFrame2A) stock.getFrame()).axleFrontPos, stock.wheelAngle[0], wheelset12);
		UtilRenderStock.doWheelset(((RollerFrame2A) stock.getFrame()).axleRearPos, stock.wheelAngle[0], wheelset12);

		GL11.glPushMatrix();
		GL11.glRotatef(180, 0F, 1F, 0F);
		GL11.glTranslatef(0, -6f/16, 0);
		renderCouplers(stock, false, false, 0f/16);
		GL11.glPopMatrix();
		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity){
		return new ResourceLocation(txFlatbed);
	}
}
