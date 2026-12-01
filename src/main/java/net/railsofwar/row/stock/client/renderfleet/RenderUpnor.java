package net.railsofwar.row.stock.client.renderfleet;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.railsofwar.row.stock.client.RenderStock;
import net.railsofwar.row.stock.client.UtilRenderStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.plugin.IBrakeScrew;
import net.railsofwar.row.stock.core.plugin.IRegulatorD5;
import net.railsofwar.row.stock.core.plugin.IReverseD3;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.common.client.util.UtilModels.renderModel;
import static net.railsofwar.row.stock.client.ModelsStock.*;

public class RenderUpnor extends RenderStock{

	public RenderUpnor(RenderManager renderManagerIn){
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

		renderModel(upnorBody);

		GL11.glPushMatrix();
		GL11.glTranslated(0, 29f/16, -15f/16);
		GL11.glRotatef(-50F*(((IReverseD3) stock).getReverse().ordinal()-1), 0F, 1F, 0F);
		renderModel(upnorReverse);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(0, 28.5f/16, -12f/16);
		GL11.glRotatef(-12F*(((IRegulatorD5) stock).getRegulator().ordinal()), 1F, 0F, 0F);
		renderModel(upnorRegulator);
		GL11.glPopMatrix();

		UtilRenderStock.doBrakeScrewHandle((IBrakeScrew) stock, 8.5f/16, 28f/16, -31f/16, upnorHandbrake, partial);

		GL11.glPushMatrix();
		GL11.glTranslated(0, 0f/16, -14.5f/16);
		GL11.glRotatef(stock.wheelAngle[1], 1F, 0F, 0F);
		renderModel(upnorWheelset);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(0, 0f/16, 14.5f/16);
		GL11.glRotatef(stock.wheelAngle[0], 1F, 0F, 0F);
		renderModel(upnorWheelset);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glRotatef(180, 0F, 1F, 0F);
		GL11.glTranslatef(0, -5f/16, 0);
		renderCouplers(stock, false, false, 0f/16);
		GL11.glPopMatrix();

		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity){
		return new ResourceLocation(txKof);
	}
}
