package net.railsofwar.row.stock.client.renderfleet;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.railsofwar.row.common.math.UtilMath;
import net.railsofwar.row.stock.client.RenderStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;
import net.railsofwar.row.stock.fleet.car.CarFeldbahnwagen;
import net.railsofwar.row.stock.fleet.car.CarPlatformwagen;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.common.client.util.UtilModels.renderModel;
import static net.railsofwar.row.common.client.util.UtilModels.translateToRelIn;
import static net.railsofwar.row.stock.client.ModelsStock.*;
import static net.railsofwar.row.stock.client.UtilRenderStock.doWheelset;

public class RenderPlatformwagen extends RenderStock{
	public RenderPlatformwagen(RenderManager renderManagerIn){
		super(renderManagerIn);
	}

	@Override
	public void render(RollingStock stockIn, float dx, float dy, float dz, float yaw, float pitch, float partial){
		CarPlatformwagen stock = (CarPlatformwagen) stockIn;
		GL11.glPushMatrix();
		GL11.glTranslated(dx, dy, dz);
		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		GL11.glPushMatrix(); {
			translateToRelIn(stock.frame.jointPos, -1);
			GL11.glRotatef(-yaw, 0F, 1F, 0F);
			GL11.glRotatef(pitch, 1F, 0F, 0F);
			renderModel(platformwagenBody);
			doTruck(stock, yaw, pitch, true, -stock.wheelAngle[0], partial);
			doTruck(stock, yaw, pitch, false, stock.wheelAngle[1], partial);
			//renderCouplers(stock, false, true, -10.5f/16);
		} GL11.glPopMatrix();
		GL11.glPopMatrix();
	}

	private void doTruck(CarPlatformwagen car, float frameYaw, float framePitch, boolean isFront, float wheelsetAngle, float partial){
		RollerFrame2A truck = isFront?car.frame.truckFront:car.frame.truckRear;
		GL11.glPushMatrix(); {
			translateToRelIn(isFront?car.frame.jointFrontPos:car.frame.jointRearPos);
			GL11.glRotatef(-framePitch, 1F, 0F, 0F);
			GL11.glRotatef(frameYaw, 0F, 1F, 0F);
			GL11.glRotatef(isFront?180f:0f, 0F, 1F, 0F);
			GL11.glRotatef(-UtilMath.inpDeg(truck.azimuth, truck.azimuthPrev, partial), 0, 1, 0);
			GL11.glRotatef(+UtilMath.inpDeg(truck.zenith, truck.zenithPrev, partial)*(isFront?-1f:1f), 1, 0, 0);
			translateToRelIn(truck.jointPos, -1);
			renderModel(unterwagenFrame);
			doWheelset(truck.axleFrontPos, wheelsetAngle, unterwagenWheelset);
			doWheelset(truck.axleRearPos, wheelsetAngle, unterwagenWheelset);
		} GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity){
		return new ResourceLocation(txSpinecar);
	}
}
