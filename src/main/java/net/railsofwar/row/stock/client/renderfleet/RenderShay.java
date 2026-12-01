package net.railsofwar.row.stock.client.renderfleet;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.client.RenderStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;
import net.railsofwar.row.stock.fleet.loco.LocoShay;
import org.lwjgl.opengl.GL11;

import javax.vecmath.Vector2f;
import javax.vecmath.Vector3f;

import static net.railsofwar.row.common.client.util.UtilModels.renderModel;
import static net.railsofwar.row.common.client.util.UtilModels.translateToRelIn;
import static net.railsofwar.row.common.math.UtilMath.*;
import static net.railsofwar.row.stock.client.ModelsStock.*;
import static net.railsofwar.row.stock.client.UtilRenderStock.*;

public class RenderShay extends RenderStock{

	public RenderShay(RenderManager renderManagerIn){
		super(renderManagerIn);
	}

	@Override
	public void render(RollingStock stock, float dx, float dy, float dz, float yaw, float pitch, float partial){
		LocoShay loco = (LocoShay) stock;
		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		GL11.glPushMatrix(); {
			GL11.glTranslated(dx, dy, dz);
			float crank = loco.crankAngle;
			GL11.glPushMatrix(); {
				translateToRelIn(loco.frame.jointPos, -1);
				GL11.glRotatef(-yaw, 0F, 1F, 0F);
				GL11.glRotatef(pitch, 1F, 0F, 0F);
				renderModel(shayBody);
				float shaft_front =
						doShaftNew(loco, true, shaySleeveFront, shaySquareFront,
								loco.shaftEnginePivotFront, loco.shaftEngineDirFrontAx, loco.shaftEngineDirFrontRef1, loco.shaftEngineDirFrontRef2, crank,
								loco.shaftTruckPivotFront, loco.shaftTruckDirFrontAx, loco.shaftTruckDirFrontRef1, loco.shaftTruckDirFrontRef2, yaw, pitch, partial);
				float shaft_rear =
						doShaftNew(loco, false, shaySleeveRear, shaySquareRear,
								loco.shaftEnginePivotRear, loco.shaftEngineDirRearAx, loco.shaftEngineDirRearRef1, loco.shaftEngineDirRearRef2, crank,
								loco.shaftTruckPivotRear, loco.shaftTruckDirRearAx, loco.shaftTruckDirRearRef1, loco.shaftTruckDirRearRef2, yaw, pitch, partial);
				doTruckShay(loco, yaw, pitch, true, getWheelset(crank, shaft_front, loco.gearRatio), shaft_front, partial, shayShaftFront);
				doTruckShay(loco, yaw, pitch, false, getWheelset(crank, shaft_rear, loco.gearRatio), shaft_rear, partial, shayShaftRear);
				doEngine(crank, -doControls(loco));
				renderCouplers(loco, false, true, -13f/16);
			} GL11.glPopMatrix();
		} GL11.glPopMatrix();
	}

	private static float doControls(LocoShay loco){
		doStatic(0, -13f/16, 0, shayArrows);
		doRotaryVertical(-8.5f/16, 22f/16, -14.5f/16, 0*45f, shayBrakeLoco);
		doRotaryVertical(-7.5f/16, 22f/16, -19.5f/16, 0*45f, shayBrakeTrain);
		doRegulator(loco);
		return doReverse(loco);
	}

	private static void doRegulator(LocoShay loco){
		float amp = -1.25f/16;
		float dz = 4.0f/16 - amp*(loco.getRegulatorMult()-0.5f);
		float dx = 2.5f/16;
		float l1 = (float) Math.sqrt(dx*dx + dz*dz);
		float l2 = 4f/16;
		float l3 = 2.5f/16;
		float a1 = (float) Math.atan(dx / dz);
		float a2 = (float) Math.acos((l1*l1 + l2*l2 - l3*l3)/(2*l1*l2));
		float a3 = (float) Math.acos((l1*l1 + l3*l3 - l2*l2)/(2*l1*l3));
		GL11.glPushMatrix(); {
			GL11.glTranslatef(2f/16, 24f/16, -17f/16+amp*(loco.getRegulatorMult()-0.5f));
			renderModel(shayRegC);
			GL11.glRotatef((float) Math.toDegrees(a1+a3)-90f, 0, 1, 0);
			GL11.glTranslatef(2.5f/16, 0, 0);
			renderModel(shayRegB);
			GL11.glRotatef((float) Math.toDegrees(-a1-a3)+90f, 0, 1, 0);
			GL11.glRotatef((float) Math.toDegrees(+a1-a2), 0, 1, 0);
			GL11.glTranslatef(0, 0, 4f/16);
			renderModel(shayRegA);
		} GL11.glPopMatrix();
	}

	private static float doReverse(LocoShay loco){
		float lim = 12f;
		float a1 = -toRadians(lim)*loco.getReverseMult();
		float R0 = 3.5f/16;
		float R = 8f/16;
		float r = 3.5f/16;
		Vector3f p0 = new Vector3f(-12.5f/16, 9f/16, -17f/16);
		Vector3f p3 = new Vector3f(-16f/16, 1f/16, -13f/16);
		float d = R0 * (1-cos(a1));
		float R1 = sqrt(R*R - d*d);
		Vector3f p1 = new Vector3f(p0.getX(), p0.getY()+R0*sin(a1), p0.getZ()+R0*cos(a1));
		Vector3f p11 = new Vector3f(p1.getX(), p1.getY(), p3.getZ());
		Vector3f p11p3 = new Vector3f(p3);
		p11p3.sub(p11);
		float h = 0.5f + (R1*R1 - r*r)/(2f*p11p3.lengthSquared());
		float e = -sqrt(R1*R1 - h*h*p11p3.lengthSquared());
		Vector3f dir = new Vector3f(0f, 0f, 1f);
		Vector3f t = new Vector3f();
		t.cross(p11p3, dir);
		t.normalize();
		Vector3f pi = new Vector3f(p11p3);
		pi.scale(h);
		pi.add(p11);
		Vector3f p2 = new Vector3f(t);
		p2.scale(e);
		p2.add(pi);
		float shaft = (float) Math.atan2(p2.getY() - p3.getY(), p2.getX() - p3.getX());
		float shaftD = toDegrees(shaft);
		float ax = (float) -Math.atan2(p2.getZ() - p1.getZ(), -p2.getY() + p1.getY());
		float axD = toDegrees(ax);
		float az = (float) Math.atan2(p2.getX() - p1.getX(), -p2.getY() + p1.getY());
		float azD = toDegrees(az);
		GL11.glPushMatrix(); {
			GL11.glTranslatef(p0.getX(), p0.getY(), p0.getZ());
			renderModel(shayRevStand);
			GL11.glPushMatrix(); {
				GL11.glRotatef(lim*loco.getReverseMult(), 1, 0, 0);
				renderModel(shayRevLever);
				GL11.glTranslatef(0, 0, R0);
				GL11.glRotatef(-lim*loco.getReverseMult()+axD, 1, 0, 0);
				GL11.glRotatef(azD, 0, 0, 1);
				renderModel(shayRevLink);
			} GL11.glPopMatrix();
		} GL11.glPopMatrix();
		return shaftD;
	}

	private static float getWheelset(float crank, float shaft, float ratio){
		if(shaft < 0f) shaft += 360f;
		float ar = shaft/ratio;
		float br = (float) Math.floor(crank/360f);
		if(crank == -360f) br = -2f;
		if(crank == -720f) br = -3f;
		return -ar - br * 120f;
	}

	private static float doShaftNew(LocoShay loco, boolean isFront, IBakedModel mSleeve, IBakedModel mSquare,
									RotaVec inPos, RotaVec inDirAx, RotaVec inDirRef1, RotaVec inDirRef2, float inDeg,
									RotaVec outPos, RotaVec outDirAx, RotaVec outDirRef1, RotaVec outDirRef2,
									float frameYaw, float framePitch, float partial){
		float a_in = (float) Math.toRadians(inDeg);

		Vector3f
				i_pos 	= inPos.getAbs(),
				i_ax 	= inDirAx.getAbs(),
				i_ref1 	= inDirRef1.getAbs(),
				i_ref2 	= inDirRef2.getAbs();

		Vector3f
				o_pos 	= outPos.getAbs(),
				o_ax 	= outDirAx.getAbs(),
				o_ref1 	= outDirRef1.getAbs(),
				o_ref2 	= outDirRef2.getAbs();

		i_ax.normalize();
		i_ref1.normalize();
		i_ref2.normalize();

		o_ax.normalize();
		o_ref1.normalize();
		o_ref2.normalize();

		float sin_a_in = (float) Math.sin(a_in);
		float cos_a_in = (float) Math.cos(a_in);

		Vector3f rot1 = new Vector3f(
				sin_a_in*i_ref1.getX() + cos_a_in*i_ref2.getX(),
				sin_a_in*i_ref1.getY() + cos_a_in*i_ref2.getY(),
				sin_a_in*i_ref1.getZ() + cos_a_in*i_ref2.getZ());

		Vector3f i_ort = new Vector3f(
				cos_a_in*i_ref1.getX() - sin_a_in*i_ref2.getX(),
				cos_a_in*i_ref1.getY() - sin_a_in*i_ref2.getY(),
				cos_a_in*i_ref1.getZ() - sin_a_in*i_ref2.getZ());

		Vector3f s = new Vector3f(o_pos);
		s.sub(i_pos);
		float l = s.length();
		s.normalize();

		Vector3f rot2 = new Vector3f();
		rot2.cross(s, rot1);
		rot2.normalize();

		Vector3f rot3 = new Vector3f();
		rot3.cross(o_ax, rot2);
		rot3.scale(-1f);
		rot3.normalize();

		Vector3f o_ort = new Vector3f();
		o_ort.cross(o_ax, rot3);
		o_ort.normalize();

		Vector3f rej1 = new Vector3f(rot2);
		rej1.sub(i_ort);
		rej1.normalize();

		Vector3f rej2 = new Vector3f(rot2);
		rej2.sub(o_ort);
		rej2.normalize();

		float p_u = rot3.dot(o_ref1);
		float p_v = rot3.dot(o_ref2);
		float a_out = (float) Math.atan2(p_u, p_v);
		float out_d = (float) Math.toDegrees(a_out);

		float p2_u = s.dot(i_ref1);
		float p2_v = s.dot(i_ref2);
		float sleeve = (float) Math.atan2(p2_v, p2_u);
		float sleeve_d = (float) Math.toDegrees(sleeve);

		float bend = (float) Math.acos(s.dot(i_ax));
		float bend_d = (float) Math.toDegrees(bend);
		if(Math.abs(bend_d) > 90f) bend_d -= 180f;
		float mid = (float) -Math.atan2(Math.sin(a_in), Math.cos(a_in)*Math.cos(bend))+sleeve;
		float mid_d = (float) Math.toDegrees(mid);

		float joint = (float) Math.acos(rot2.dot(i_ort))*Math.signum(rej1.dot(s));
		float jointDeg = (float) Math.toDegrees(joint);
		float joint2 = (float) Math.acos(rot2.dot(o_ort))*Math.signum(rej2.dot(s));
		float joint2Deg = (float) Math.toDegrees(joint2);

		RollerFrame2A truck = isFront?loco.frame.truckFront:loco.frame.truckRear;

		GL11.glPushMatrix(); {
			GL11.glPushMatrix(); {
				GL11.glTranslatef(inPos.getRelXIn(), inPos.getRelYIn(), inPos.getRelZIn());
				GL11.glRotatef(-sleeve_d, 0, 0, 1);
				GL11.glRotatef(bend_d*(inDirAx.getRelZIn()>0?-1:1), 1, 0, 0);
				GL11.glRotatef(mid_d, 0, 0, 1);
				renderModel(mSleeve);
			} GL11.glPopMatrix();
			GL11.glPushMatrix();{
				GL11.glTranslatef(inPos.getRelXIn(), inPos.getRelYIn(), inPos.getRelZIn());
				GL11.glRotatef(inDeg, 0, 0, 1);
				GL11.glRotatef(jointDeg, 1, 0, 0);
				renderModel(shayJoint);
			}GL11.glPopMatrix();
		} GL11.glPopMatrix();
		GL11.glPushMatrix();{
			translateToRelIn(isFront?loco.frame.jointFrontPos:loco.frame.jointRearPos);
			GL11.glRotatef(-framePitch, 1F, 0F, 0F);
			GL11.glRotatef(frameYaw, 0F, 1F, 0F);
			GL11.glRotatef(-inpDeg(truck.azimuth, truck.azimuthPrev, partial), 0, 1, 0);
			GL11.glRotatef(+inpDeg(truck.zenith, truck.zenithPrev, partial), 1, 0, 0);
			translateToRelIn(truck.jointPos, -1);
			translateToRelIn(outPos);
			GL11.glPushMatrix(); {
				GL11.glRotatef(out_d, 0, 0, 1);
				GL11.glRotatef(joint2Deg, 1, 0, 0);
				renderModel(shayJoint);
			} GL11.glPopMatrix();
			GL11.glRotatef(-inpDeg(truck.zenith, truck.zenithPrev, partial), 1, 0, 0);
			GL11.glRotatef(+inpDeg(truck.azimuth, truck.azimuthPrev, partial), 0, 1, 0);
			GL11.glPushMatrix(); {
				GL11.glRotatef(-frameYaw, 0F, 1F, 0F);
				GL11.glRotatef(framePitch, 1F, 0F, 0F);
				GL11.glRotatef(-sleeve_d, 0, 0, 1);
				GL11.glRotatef(bend_d*(inDirAx.getRelZIn()>0?-1:1), 1, 0, 0);
				GL11.glRotatef(mid_d, 0, 0, 1);
				renderModel(mSquare);
			} GL11.glPopMatrix();
		}GL11.glPopMatrix();

		return out_d;
	}

	private void doEngine(float shaftA, float revA){
		float crank = 2.5f/16, conrod = 9.5f/16;
		float conrod1A = (float) Math.toDegrees(Math.asin(crank*Math.cos(Math.toRadians(shaftA))/conrod));
		float conrod2A = (float) Math.toDegrees(Math.asin(crank*Math.cos(Math.toRadians(shaftA+90f))/conrod));

		GL11.glPushMatrix(); {
			GL11.glTranslatef(-12f/16, -7f/16, 0);
			doValvegear(shaftA, revA, -10f/16, -7f/16, -8f/16, -7f/16, shayRevRod1, shayRevSlider1, shayRevEccentric1, shayRevEccentric2);
			doValvegear(shaftA+90, revA, 10f/16, 7f/16, 7f/16, 8f/16, shayRevRod2, shayRevSlider2, shayRevEccentric1, shayRevEccentric3);
			GL11.glPushMatrix(); {
				GL11.glTranslatef(-4f/16, 8f/16, 0);
				GL11.glRotatef(-revA, 0, 0, 1);
				renderModel(shayRevShaft);
			} GL11.glPopMatrix();
			GL11.glRotatef(shaftA, 0, 0, 1);
			renderModel(shayCrankshaft);
			GL11.glPushMatrix(); {
				GL11.glTranslatef(-crank, 0, -3f/16);
				GL11.glRotatef(-shaftA-conrod1A, 0, 0, 1);
				renderModel(shayConrod);
				GL11.glTranslatef(0, conrod, 0);
				GL11.glRotatef(conrod1A, 0, 0, 1);
				renderModel(shayPiston);
			} GL11.glPopMatrix();
			GL11.glPushMatrix(); {
				GL11.glTranslatef(0, -crank, 3f/16);
				GL11.glRotatef(-shaftA-conrod2A, 0, 0, 1);
				renderModel(shayConrod);
				GL11.glTranslatef(0, conrod, 0);
				GL11.glRotatef(conrod2A, 0, 0, 1);
				renderModel(shayPiston);
			} GL11.glPopMatrix();
		} GL11.glPopMatrix();
	}

	private void doValvegear(float shaftA, float revA, float yRod, float ySlider, float yEcc1, float yEcc2,
							 IBakedModel rod, IBakedModel slider, IBakedModel eccentric1, IBakedModel eccentric2){
		float alpha = (float) Math.toRadians(shaftA), rho = (float) Math.toRadians(revA);
		float re = 1f/16, rs = 6f/16, rer = 14f/16, rsr = 6.4499f/16, rx = 4.8968f/16, ro = 13.9638f/16, ra = 15f/16;
		Vector2f B = new Vector2f(-re*(float) Math.sin(-alpha), -re*(float) Math.cos(-alpha));
		Vector2f D = new Vector2f(-4f/16+rs*(float) Math.sin(rho), 8f/16+rs*(float) Math.cos(rho));
		float lx = D.x-B.x, ly = D.y-B.y, l = (float) Math.sqrt(lx*lx+ly*ly);
		float gamma1 = (float) Math.atan2(ly, -lx);
		float gamma2 = (float) Math.acos((l*l+rer*rer-rsr*rsr)/(2*rer*l));
		Vector2f E = new Vector2f(B.x-rer*(float) Math.cos(gamma1+gamma2), B.y+rer*(float) Math.sin(gamma1+gamma2));
		float gamma4 = (float) Math.atan2(D.y-E.y, -D.x+E.x);
		float gamma5 = (float) Math.atan2(E.x-B.x, E.y-B.y);
		Vector2f F = new Vector2f(re*(float) Math.sin(-alpha), re*(float) Math.cos(-alpha));
		float mx = E.x-F.x, my = E.y-F.y, m = (float) Math.sqrt(mx*mx+my*my);
		float gamma6 = (float) Math.atan2(my, mx);
		float gamma7 = (float) Math.acos((m*m+rer*rer-rx*rx)/(2*rer*m));
		Vector2f G = new Vector2f(F.x+rer*(float) Math.cos(gamma6+gamma7), F.y+rer*(float) Math.sin(gamma6+gamma7));
		float gamma8 = (float) Math.atan2(G.y-E.y, -G.x+E.x);
		float gamma9 = (float) Math.atan2(G.x-F.x, G.y-F.y);
		float rodShaftA = (float) Math.toDegrees(gamma4);
		float rodEccA = (float) Math.toDegrees(gamma5);
		float rodExpoA = (float) Math.toDegrees(gamma8);
		float rodEccA2 = (float) Math.toDegrees(gamma9);
		Vector2f N = new Vector2f((E.x+G.x)/2, (E.y+G.y)/2);
		Vector2f O = new Vector2f(N.x-ro*(float) Math.cos(gamma8-Math.PI/2), N.y+ro*(float) Math.sin(gamma8-Math.PI/2));
		float s = O.y+ra*(float) Math.sin(Math.acos(O.x/ra));
		GL11.glPushMatrix(); {
			GL11.glPushMatrix(); {
				GL11.glTranslatef(-4f/16, 8f/16, 0);
				GL11.glRotatef(-revA, 0, 0, 1);
				GL11.glTranslatef(0, rs, yRod);
				GL11.glRotatef(revA-rodShaftA, 0, 0, 1);
				renderModel(rod);
			} GL11.glPopMatrix();
			GL11.glPushMatrix(); {
				GL11.glTranslatef(0, s, ySlider);
				renderModel(slider);
			} GL11.glPopMatrix();
			GL11.glRotatef(shaftA, 0, 0, 1);
			GL11.glPushMatrix(); {
				GL11.glTranslatef(0, -re, yEcc2);
				GL11.glRotatef(-shaftA-rodEccA, 0, 0, 1);
				renderModel(eccentric2);
			} GL11.glPopMatrix();
			GL11.glPushMatrix(); {
				GL11.glTranslatef(0, re, yEcc1);
				GL11.glRotatef(-shaftA-rodEccA2, 0, 0, 1);
				renderModel(eccentric1);
				GL11.glTranslatef(0, rer, 0.5f/16);
				GL11.glRotatef(rodEccA2-rodExpoA, 0, 0, 1);
				renderModel(shayRevExpo);
			} GL11.glPopMatrix();
		} GL11.glPopMatrix();
	}

	private void doTruckShay(LocoShay loco, float frameYaw, float framePitch, boolean isFront, float wheelsetAngle, float shaft, float partial, IBakedModel modelShaft){
		RollerFrame2A truck = isFront?loco.frame.truckFront:loco.frame.truckRear;
		GL11.glPushMatrix(); {
			translateToRelIn(isFront?loco.frame.jointFrontPos:loco.frame.jointRearPos);
			GL11.glRotatef(-framePitch, 1F, 0F, 0F);
			GL11.glRotatef(frameYaw, 0F, 1F, 0F);
			GL11.glRotatef(-inpDeg(truck.azimuth, truck.azimuthPrev, partial), 0, 1, 0);
			GL11.glRotatef(+inpDeg(truck.zenith, truck.zenithPrev, partial), 1, 0, 0);
			translateToRelIn(truck.jointPos, -1);
			renderModel(shayTruck);
			doWheelset(truck.axleFrontPos, wheelsetAngle, shayWheelset);
			doWheelset(truck.axleRearPos, wheelsetAngle, shayWheelset);
			translateToRelIn(isFront?loco.shaftTruckPivotFront:loco.shaftTruckPivotRear);
			GL11.glRotatef(shaft, 0, 0, 1);
			renderModel(modelShaft);
		} GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity){
		return new ResourceLocation(txShay);
	}
}
