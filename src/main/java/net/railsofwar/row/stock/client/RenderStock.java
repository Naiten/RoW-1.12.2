package net.railsofwar.row.stock.client;

import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.auxiliary.AuxTractor;
import net.railsofwar.row.stock.core.plugin.IBrakeScrew;
import net.railsofwar.row.stock.core.plugin.IRegulatorA;
import net.railsofwar.row.stock.core.plugin.IReverseA;
import net.railsofwar.row.stock.core.plugin.IReverseD3;
import net.railsofwar.row.stock.fleet.car.CarBrigadetender;
import net.railsofwar.row.stock.fleet.loco.LocoFowler;
import net.railsofwar.row.stock.fleet.loco.LocoKof;
import net.railsofwar.row.stock.fleet.loco.LocoMinelok;
import net.railsofwar.row.stock.fleet.loco.LocoShay;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.common.client.util.UtilModels.*;
import static net.railsofwar.row.stock.client.ModelsStock.*;
import static net.railsofwar.row.stock.core.UtilPhysics.mpt2kmph;
import static net.railsofwar.row.stock.core.UtilPhysics.mpt2miph;

public abstract class RenderStock extends Render{
	protected RenderStock(RenderManager renderManager){
		super(renderManager);
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity){
		return null;
	}

	public abstract void render(RollingStock stock, float dx, float dy, float dz, float yaw, float pitch, float partial);

	@Override
	public void doRender(Entity entity, double dx, double dy, double dz, float vanillaYaw, float partial){
		entity.world.profiler.startSection("rollingStockRender");
		RollingStock stock = (RollingStock) entity;
		float yaw = entity.prevRotationYaw+
				MathHelper.wrapDegrees(entity.rotationYaw-entity.prevRotationYaw)*partial;
		float pitch = entity.prevRotationPitch+
				MathHelper.wrapDegrees(entity.rotationPitch-entity.prevRotationPitch)*partial;
		render(stock, (float) dx, (float) dy, (float) dz, yaw, pitch, partial);
		if(FMLClientHandler.instance().getClient().gameSettings.showDebugInfo){
			if(stock instanceof IReverseA){
				float val = ((IReverseA)stock).getReverseMult();
				renderOverhead(stock, String.format("Reverse: %.2f", val), -130, (float) dx, (float) dy, (float) dz);
			}
			if(stock instanceof IRegulatorA){
				float val = ((IRegulatorA)stock).getRegulatorMult();
				renderOverhead(stock, String.format("Regulator: %.2f", val), -120, (float) dx, (float) dy, (float) dz);
			}
			if(stock instanceof AuxTractor.I){
				float effort = ((AuxTractor.I)stock).get().getEffortBySpeed();
				renderOverhead(stock, String.format("Effort: %.3f", effort), -110, (float) dx, (float) dy, (float) dz);
			}
			renderOverhead(stock, String.format("Speed: %.4f m/ti", Math.abs(stock.speed)), -100, (float) dx, (float) dy, (float) dz);
			renderOverhead(stock, String.format("Speed: %.2f km/h", mpt2kmph(Math.abs(stock.speed))), -90, (float) dx, (float) dy, (float) dz);
			renderOverhead(stock, String.format("Speed: %.2f mi/h", mpt2miph(Math.abs(stock.speed))), -80, (float) dx, (float) dy, (float) dz);
			renderOverhead(stock, String.format("Self: %.2f t", stock.getMassSelf()), -40, (float) dx, (float) dy, (float) dz);
			if(stock instanceof IBrakeScrew){
				float brake = ((IBrakeScrew)stock).getBrakeScrewPercentile();
				renderOverhead(stock, String.format("Screw: %.2f", brake), -30, (float) dx, (float) dy, (float) dz);
			}
			if(stock instanceof LocoShay || stock instanceof LocoFowler){
				renderOverhead(stock, String.format("Crank: %.2f rpm", stock.crankRPM), -20, (float) dx, (float) dy, (float) dz);
			}
			if(stock instanceof LocoKof || stock instanceof LocoMinelok){
				float reverse = stock instanceof IReverseA ? ((IReverseA) stock).getReverseMult() :
						stock instanceof IReverseD3 ? ((IReverseD3) stock).getReverseMult() : 0f;
				float massDrawn = -stock.getMassSelf()+(reverse > 0 ? stock.getMassDrawnRear() : reverse < 0 ? stock.getMassDrawnFront() : stock.getMassSelf());
				float massBuffered = -stock.getMassSelf()+(reverse > 0 ? stock.getMassBufferedFront() : reverse < 0 ? stock.getMassBufferedRear() : stock.getMassSelf());
				float massTotal = massDrawn+massBuffered+stock.getMassSelf();
				renderOverhead(stock, String.format("Total: %.2f t", massTotal), -20, (float) dx, (float) dy, (float) dz);
				renderOverhead(stock, String.format("Buff: %.2f t", massBuffered), -50, (float) dx, (float) dy, (float) dz);
				renderOverhead(stock, String.format("Draw: %.2f t", massDrawn), -60, (float) dx, (float) dy, (float) dz);
			}
//			if(stock instanceof LocoFowler){
//				float whistlePercentile = ((IWhistle)stock).getWhistlePercentile();
//				boolean whistlePressed = ((IWhistle)stock).getIsWhistlePressed() || ((IWhistle)stock).getIsWhistleDoublePressed();
//				renderOverhead(stock, String.format("Whistle: %.2f", whistlePercentile), -30, (float) dx, (float) dy, (float) dz);
//				renderOverhead(stock, String.format("Whistle: %s", whistlePressed), -20, (float) dx, (float) dy, (float) dz);
//			}
		}

        if (renderManager.isDebugBoundingBox()) {
			GL11.glPushMatrix();
			GL11.glTranslated(dx, dy, dz);
			doAxes(0f, 0f, 0f, 32f/16, 2);
			GL11.glTranslated(-stock.posX, -stock.posY, -stock.posZ);
            if (!(stock instanceof CarBrigadetender)) {
                doVector(stock.couplerPosFront.getX(), stock.couplerPosFront.getY() - 0.5f, stock.couplerPosFront.getZ(), 0, 1, 0, 1f, 1f, 1f, 1f, 2);
                doVector(stock.couplerPosRear.getX(), stock.couplerPosRear.getY() - 0.5f, stock.couplerPosRear.getZ(), 0, 1, 0, 1f, 1f, 0f, 0f, 2);
            }
            doAxes(stock.couplerPosFront, 3f / 16, 2, true);
//			doAxes(stock.couplerPosRear, 3f/16, 2, true);

			if(stock instanceof CarBrigadetender) {
				CarBrigadetender car = (CarBrigadetender) stock;
//				doAxes(car.driverPosRear, car.seatBoxRadius, 2, true);
                doAxes(car.driverPosFront, car.seatBoxRadius, 2, true);
//				doAxes(car.couplerLinkRear, 3f/16, 2, true);
                doAxes(car.couplerLinkFront, 3f / 16, 2, true);
//				doBox(car.seatBoxRear, 2);
				doBox(car.seatBoxFront, 2);
//				doBox(car.couplerBoxRear, 2);
//				doBox(car.couplerBoxFront, 2);
			}
			GL11.glPopMatrix();
		}
		entity.world.profiler.endSection();
	}

	private void renderDebugBoundingBox(Entity entityIn, double x, double y, double z, float partialTicks)
	{
		/*
		GlStateManager.depthMask(false);
		GlStateManager.disableTexture2D();
		GlStateManager.disableLighting();
		GlStateManager.disableCull();
		GlStateManager.disableBlend();
		float f = entityIn.width / 2.0F;
		AxisAlignedBB axisalignedbb = entityIn.getEntityBoundingBox();
		RenderGlobal.drawBoundingBox(axisalignedbb.minX - entityIn.posX + x, axisalignedbb.minY - entityIn.posY + y, axisalignedbb.minZ - entityIn.posZ + z, axisalignedbb.maxX - entityIn.posX + x, axisalignedbb.maxY - entityIn.posY + y, axisalignedbb.maxZ - entityIn.posZ + z, 1.0F, 1.0F, 1.0F, 1.0F);

				double d0 = (entityIn.posX - entityIn.prevPosX) * (double)partialTicks;
				double d1 = (entityIn.posY - entityIn.prevPosY) * (double)partialTicks;
				double d2 = (entityIn.posZ - entityIn.prevPosZ) * (double)partialTicks;
				AxisAlignedBB axisalignedbb1 = entityIn.getEntityBoundingBox();
				RenderGlobal.drawBoundingBox(axisalignedbb1.minX - this.renderPosX + d0, axisalignedbb1.minY - this.renderPosY + d1, axisalignedbb1.minZ - this.renderPosZ + d2, axisalignedbb1.maxX - this.renderPosX + d0, axisalignedbb1.maxY - this.renderPosY + d1, axisalignedbb1.maxZ - this.renderPosZ + d2, 0.25F, 1.0F, 0.0F, 1.0F);


		if (entityIn instanceof EntityLivingBase)
		{
			float f1 = 0.01F;
			RenderGlobal.drawBoundingBox(x - (double)f, y + (double)entityIn.getEyeHeight() - 0.009999999776482582D, z - (double)f, x + (double)f, y + (double)entityIn.getEyeHeight() + 0.009999999776482582D, z + (double)f, 1.0F, 0.0F, 0.0F, 1.0F);
		}

		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder bufferbuilder = tessellator.getBuffer();
		Vec3d vec3d = entityIn.getLook(partialTicks);
		bufferbuilder.begin(3, DefaultVertexFormats.POSITION_COLOR);
		bufferbuilder.pos(x, y + (double)entityIn.getEyeHeight(), z).color(0, 0, 255, 255).endVertex();
		bufferbuilder.pos(x + vec3d.x * 2.0D, y + (double)entityIn.getEyeHeight() + vec3d.y * 2.0D, z + vec3d.z * 2.0D).color(0, 0, 255, 255).endVertex();
		tessellator.draw();
		GlStateManager.enableTexture2D();
		GlStateManager.enableLighting();
		GlStateManager.enableCull();
		GlStateManager.disableBlend();
		GlStateManager.depthMask(true);
		*/
	}

	public void renderCouplers(RollingStock stock, boolean plain, boolean flip, float offset){
		renderCouplerFront(stock, plain, flip, offset);
		renderCouplerRear(stock, plain, flip, offset);
	}

	public void renderCouplerFront(RollingStock stock, boolean plain, boolean flip, float offset){
		GL11.glPushMatrix();
		if(flip) GL11.glRotatef(180f, 0F, 1F, 0F);
		GL11.glTranslated(0, offset, -stock.frontCouplerShift+10f/16);
		if(stock.isCoupledFront() && !stock.frontCartUUID.equals("")
				&& (stock.couplerCartFront.frontCartUUID.equals(stock.UUID) || stock.couplerCartFront.rearCartUUID.equals(stock.UUID))){
			float dx = stock.couplerCartFront.couplerAxisPosFront.getX()-stock.couplerAxisPosFront.getX();
			float dz = stock.couplerCartFront.couplerAxisPosFront.getZ()-stock.couplerAxisPosFront.getZ();
			float beam = MathHelper.wrapDegrees((stock.couplerCartFront.rotationYaw+stock.rotationYaw+180)/2F-stock.rotationYaw);
			if(stock.couplerCartFront.rearCartUUID.equals(stock.UUID)){
				beam = MathHelper.wrapDegrees((stock.couplerCartFront.rotationYaw+stock.rotationYaw)/2F-stock.rotationYaw);
				dx = stock.couplerCartFront.couplerAxisPosRear.getX()-stock.couplerAxisPosFront.getX();
				dz = stock.couplerCartFront.couplerAxisPosRear.getZ()-stock.couplerAxisPosFront.getZ();
			}
			if(beam > 90) beam -= 180F;
			if(beam < -90) beam += 180F;
			float a = (float) Math.toDegrees(Math.atan2(dx, dz))+stock.rotationYaw+beam;
			float d = (float) Math.sqrt(dx*dx+dz*dz);// + 11f/16;
			float l = (d-6f/16)/2F;
			float h = (float) Math.sqrt(4f/16*4f/16-l*l);
			float b = (float) Math.toDegrees(Math.acos(l/(4f/16)));
			if(4f/16*4f/16-l*l < 0){
				h = 0;
				b = 0;
			}
			//			float buffer = (float) Math.min(Math.max(stock.couplerStretchRear*.5f, -EnumCoupler.BufferNChains750.getBufferFree()/2f), 0);
			GL11.glPushMatrix();
//			GL11.glTranslated(0, 0, -buffer);
			renderModel(couplerBuffer);
			GL11.glPopMatrix();
			renderModel(couplerBase);

			GL11.glTranslated(0, 0, -4.5f/16);
			GL11.glRotatef(-beam, 0F, 1F, 0F);
			renderModel(couplerBeam);

			GL11.glPushMatrix();
			GL11.glTranslated(-6f/16, 11f/16, 0);
			GL11.glRotatef(a, 0F, 1F, 0F);
			renderModel(couplerHook);
			GL11.glTranslated(0, 1f/16, -0.177F);
			GL11.glRotatef(-b, 1F, 0F, 0F);
			renderModel(couplerLinkSide);
			GL11.glPopMatrix();

			GL11.glPushMatrix();
			GL11.glTranslated(6f/16, 11f/16, 0);
			GL11.glRotatef(a, 0F, 1F, 0F);
			renderModel(couplerEye);
			GL11.glPushMatrix();
			GL11.glTranslated(0, 1f/16, -0.177F);
			GL11.glRotatef(-b, 1F, 0F, 0F);
			renderModel(couplerLinkSide);
			GL11.glPopMatrix();

			GL11.glTranslated(0, 1.25f/16-h, -d/2F);
			renderModel(couplerLink);
			GL11.glPopMatrix();
		}else{
			renderModel(stock.couplingModeOn ? plain ? couplerActivePlain : couplerActive : plain ? couplerFreePlain : couplerFree);
		}
		GL11.glPopMatrix();
	}

	public void renderCouplerRear(RollingStock stock, boolean plain, boolean flip, float offset){
		GL11.glPushMatrix();
		if(!flip) GL11.glRotatef(180f, 0F, 1F, 0F);
		GL11.glTranslated(0, offset, -stock.rearCouplerShift+10f/16);
		if(stock.isCoupledRear() && !stock.rearCartUUID.equals("")
				&& (stock.couplerCartRear.frontCartUUID.equals(stock.UUID) || stock.couplerCartRear.rearCartUUID.equals(stock.UUID))){
			float dx = stock.couplerCartRear.couplerAxisPosRear.getX()-stock.couplerAxisPosRear.getX();
			float dz = stock.couplerCartRear.couplerAxisPosRear.getZ()-stock.couplerAxisPosRear.getZ();
			float beam = MathHelper.wrapDegrees((stock.couplerCartRear.rotationYaw+stock.rotationYaw+180)/2F-stock.rotationYaw);
			if(stock.couplerCartRear.frontCartUUID.equals(stock.UUID)){
				beam = MathHelper.wrapDegrees((stock.couplerCartRear.rotationYaw+stock.rotationYaw)/2F-stock.rotationYaw);
				dx = stock.couplerCartRear.couplerAxisPosFront.getX()-stock.couplerAxisPosRear.getX();
				dz = stock.couplerCartRear.couplerAxisPosFront.getZ()-stock.couplerAxisPosRear.getZ();
			}
			if(beam > 90) beam -= 180F;
			if(beam < -90) beam += 180F;
			float a = 180F+(float) Math.toDegrees(Math.atan2(dx, dz))+stock.rotationYaw+beam;
			float d = (float) Math.sqrt(dx*dx+dz*dz);// + 11f/16;
			float l = (d-6f/16)/2F;
			float h = (float) Math.sqrt(4f/16*4f/16-l*l);
			float b = (float) Math.toDegrees(Math.acos(l/(4f/16)));
			if(4f/16*4f/16-l*l < 0){
				h = 0;
				b = 0;
			}
//			float buffer = (float) Math.min(Math.max(stock.couplerStretchRear*.5f, -EnumCoupler.BufferNChains750.getBufferFree()/2f), 0);
			GL11.glPushMatrix();
//			GL11.glTranslated(0, 0, -buffer);
			renderModel(couplerBuffer);
			GL11.glPopMatrix();

			renderModel(couplerBase);
			GL11.glTranslated(0, 0, -4.5f/16);
			GL11.glRotatef(-beam, 0F, 1F, 0F);
			renderModel(couplerBeam);

			GL11.glPushMatrix();
			GL11.glTranslated(-6f/16, 11f/16, 0);
			GL11.glRotatef(a, 0F, 1F, 0F);
			renderModel(couplerHook);
			GL11.glTranslated(0, 1f/16, -0.177F);
			GL11.glRotatef(-b, 1F, 0F, 0F);
			renderModel(couplerLinkSide);
			GL11.glPopMatrix();

			GL11.glPushMatrix();
			GL11.glTranslated(6f/16, 11f/16, 0);
			GL11.glRotatef(a, 0F, 1F, 0F);
			renderModel(couplerEye);
			GL11.glPushMatrix();
			GL11.glTranslated(0, 1f/16, -0.177F);
			GL11.glRotatef(-b, 1F, 0F, 0F);
			renderModel(couplerLinkSide);
			GL11.glPopMatrix();

			GL11.glTranslated(0, 1.25f/16-h, -d/2F);
			renderModel(couplerLink);
			GL11.glPopMatrix();
		}else{
			renderModel(stock.couplingModeOn ? plain ? couplerActivePlain : couplerActive : plain ? couplerFreePlain : couplerFree);
		}
		GL11.glPopMatrix();
	}

	private void renderOverheadDebugInfo(RollingStock stock, float dx, float dy, float dz){
		//if(stock instanceof RoWLocomotive)
		//	RenderUtils.renderOverhead(stock, String.format("%.3f tfu", ((RoWLocomotive) stock).getForce()), 40f/16, dx, dy, dz);
		renderOverhead(stock, String.format("%.2f m/ti", stock.speed), 10, dx, dy, dz);
		renderOverhead(stock, String.format("%.2f km/h", mpt2kmph(stock.speed)), 20, dx, dy, dz);
//		RenderUtils.renderOverhead(stock, String.format("%.2f, %.2f, %.2f", stock.tangent[0], stock.tangent[1], stock.tangent[2]), 35f/16, dx, dy, dz);
//		RenderUtils.renderOverhead(stock, String.format("%.2f / %.2f t", stock.workingMass, stock.bareMass), 30f/16, dx, dy, dz);
//		if(stock instanceof RoWLocomotive || stock instanceof RoWTender)
//			RenderUtils.renderOverhead(stock, String.format("%.3f / %.3f teu", stock.fuel/1000F, stock.fuelCap/1000F), 25f/16, dx, dy, dz);
//		if(stock instanceof Compressor)
//			RenderUtils.renderOverhead(stock, String.format("%.2f / %.2f kPa", ((Compressor) stock).getPressure(), ((Compressor) stock).getPressureCap()), 20f/16, dx, dy, dz);
	}

	public void renderOverhead(RollingStock stock, String s, int h, float dx, float dy, float dz){
		RenderManager rm = FMLClientHandler.instance().getClient().getRenderManager();
		double d0 = stock.getDistanceSq(rm.renderViewEntity);
		if(d0 <= 64F*64F)
			EntityRenderer.drawNameplate(rm.getFontRenderer(), s, dx, dy+stock.height, dz,
					h, rm.playerViewY, rm.playerViewX, rm.options.thirdPersonView == 2, stock.isSneaking());
	}
}
