package net.railsofwar.row.stock.client.renderfleet;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.railsofwar.row.common.math.UtilMath;
import net.railsofwar.row.stock.client.RenderStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;
import net.railsofwar.row.stock.fleet.car.CarBrigadetender;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.common.client.util.UtilModels.renderModel;
import static net.railsofwar.row.common.client.util.UtilModels.translateToRelIn;
import static net.railsofwar.row.stock.client.ModelsStock.*;
import static net.railsofwar.row.stock.client.UtilRenderStock.doWheelset;

public class RenderBrigadetender extends RenderStock{
	public RenderBrigadetender(RenderManager renderManagerIn){
		super(renderManagerIn);
	}

	@Override
	public void render(RollingStock stockIn, float dx, float dy, float dz, float yaw, float pitch, float partial){
		CarBrigadetender stock = (CarBrigadetender) stockIn;
		GL11.glPushMatrix();
		GL11.glTranslated(dx, dy, dz);
		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		GL11.glPushMatrix(); {
			translateToRelIn(stock.frame.jointPos, -1);
			GL11.glRotatef(-yaw, 0F, 1F, 0F);
			GL11.glRotatef(pitch, 1F, 0F, 0F);
			renderModel(brigadetenderBody);
			doTruck(stock, yaw, pitch, true, stock.wheelAngle[0], partial);
			doTruck(stock, yaw, pitch, false, stock.wheelAngle[1], partial);
            translateToRelIn(stock.frame.jointPos, 1);
            if (stock.renderCouplerFront) {
                GL11.glPushMatrix();
                {
                    translateToRelIn(stock.couplerPosFront, 1);
                    translateToRelIn(stock.couplerLinkFront, 1);
                    renderModel(couplerLNPLink);
                }
                GL11.glPopMatrix();
            }
            if (stock.renderCouplerRear) {
                GL11.glPushMatrix();
                {
                    translateToRelIn(stock.couplerPosRear, 1);
                    translateToRelIn(stock.couplerLinkRear, 1);
                    GL11.glRotatef(180, 0F, 1F, 0F);
                    renderModel(couplerLNPLink);
                }
                GL11.glPopMatrix();
            }
		} GL11.glPopMatrix();
		GL11.glPopMatrix();
	}

	private void doTruck(CarBrigadetender car, float frameYaw, float framePitch, boolean isFront, float wheelsetAngle, float partial){
		RollerFrame2A truck = isFront?car.frame.truckFront:car.frame.truckRear;
		GL11.glPushMatrix(); {
			translateToRelIn(isFront?car.frame.jointFrontPos:car.frame.jointRearPos);
			GL11.glRotatef(-framePitch, 1F, 0F, 0F);
			GL11.glRotatef(frameYaw, 0F, 1F, 0F);
			GL11.glRotatef(-UtilMath.inpDeg(truck.azimuth, truck.azimuthPrev, partial), 0, 1, 0);
			GL11.glRotatef(+UtilMath.inpDeg(truck.zenith, truck.zenithPrev, partial), 1, 0, 0);
			translateToRelIn(truck.jointPos, -1);
			renderModel(brigadetenderTruck);
			doWheelset(truck.axleFrontPos, wheelsetAngle, brigadetenderWheelset);
			doWheelset(truck.axleRearPos, wheelsetAngle, brigadetenderWheelset);
		} GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity){
		return new ResourceLocation(txSpinecar);
	}
}
