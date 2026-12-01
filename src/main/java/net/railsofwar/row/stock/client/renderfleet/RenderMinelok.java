package net.railsofwar.row.stock.client.renderfleet;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.railsofwar.row.stock.client.RenderStock;
import net.railsofwar.row.stock.client.UtilRenderStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.plugin.IRegulatorD2;
import net.railsofwar.row.stock.core.plugin.IReverseD3;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.common.client.util.UtilModels.renderModel;
import static net.railsofwar.row.stock.client.ModelsStock.*;

public class RenderMinelok extends RenderStock{

	public RenderMinelok(RenderManager renderManagerIn){
		super(renderManagerIn);
	}

	@Override
	public void render(RollingStock stock, float dx, float dy, float dz, float yaw, float pitch, float partial){
		RollerFrame2A frame = (RollerFrame2A) stock.getFrame();
		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		GL11.glPushMatrix();{
			GL11.glTranslated(dx, dy, dz);
			GL11.glRotatef(-yaw, 0F, 1F, 0F);
			GL11.glRotatef(pitch, 1F, 0F, 0F);
			GL11.glTranslatef(0, -stock.frame2stockOffset, 0);
			renderModel(minelokBody);
			UtilRenderStock.doWheelset(frame.axleFrontPos, stock.wheelAngle[0], minelokWheelset);
			UtilRenderStock.doWheelset(frame.axleRearPos, stock.wheelAngle[0], minelokWheelset);

			GL11.glPushMatrix();
			GL11.glTranslated(1.5f/16, 17f/16, -14f/16);
			GL11.glRotatef(30F*(((IReverseD3) stock).getReverse().ordinal()-1), 0, 1, 0);
			renderModel(minelokReverse);
			GL11.glPopMatrix();

			GL11.glPushMatrix();
			GL11.glTranslated(6.5f/16, 18f/16, -14f/16);
			GL11.glRotatef(-15F*(((IRegulatorD2) stock).getRegulator().ordinal()), 0F, 1F, 0F);
			renderModel(minelokRegulator);
			GL11.glPopMatrix();

			GL11.glPushMatrix();
			GL11.glTranslated(-5f/16, 19f/16, -12f/16);
			renderModel(minelokBrake);
			GL11.glPopMatrix();
		}GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity){
		return new ResourceLocation(txKof);
	}
}
