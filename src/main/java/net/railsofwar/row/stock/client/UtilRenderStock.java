package net.railsofwar.row.stock.client;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.railsofwar.row.common.client.util.UtilModels;
import net.railsofwar.row.common.math.UtilMath;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.plugin.IBrakeScrew;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;
import net.railsofwar.row.stock.core.roller.RollerFrame2T2A;
import net.railsofwar.row.stock.core.valvegear.Valvegear;
import org.lwjgl.opengl.GL11;

import javax.vecmath.Vector2f;
import javax.vecmath.Vector3f;

import static net.railsofwar.row.common.client.util.UtilModels.renderModel;
import static net.railsofwar.row.common.client.util.UtilModels.translateWOrig;

public class UtilRenderStock{

	public static void doStatic(float ox, float oy, float oz, IBakedModel model){
		GL11.glPushMatrix();{
			GL11.glTranslated(ox, oy, oz);
			renderModel(model);
		}GL11.glPopMatrix();
	}

	public static void doSlide(float ox, float oy, float oz, float ax, float ay, float az, float amp, IBakedModel model){
		doStatic(ox+amp*ax, oy+amp*ay, oz+amp*az, model);
	}

	public static void doRotary(Vector3f origin, Vector3f direction, float degree, IBakedModel model){
		doRotary(origin.x, origin.y, origin.z, direction.x, direction.y, direction.z, degree, model);
	}

	public static void doRotarySide(float ox, float oy, float oz, float degree, IBakedModel model){
		doRotary(ox, oy, oz, 1, 0, 0, degree, model);
	}

	public static void doRotaryVertical(float ox, float oy, float oz, float degree, IBakedModel model){
		doRotary(ox, oy, oz, 0, 1, 0, degree, model);
	}

	public static void doRotaryFront(float ox, float oy, float oz, float degree, IBakedModel model){
		doRotary(ox, oy, oz, 0, 0, 1, degree, model);
	}

	public static void doRotary(float ox, float oy, float oz, float ax, float ay, float az, float degree, IBakedModel model){
		GL11.glPushMatrix();{
			GL11.glTranslated(ox, oy, oz);
			GL11.glRotatef(degree, ax, ay, az);
			renderModel(model);
		}GL11.glPopMatrix();
	}

	public static void doBrakeScrewHandle(IBrakeScrew brake, float ox, float oy, float oz, IBakedModel mHandle, float partial){
		doRotaryVertical(ox, oy, oz, -360f*brake.getBrakeScrewPercentilePartial(partial)*brake.getBrakeScrewRevolutions(), mHandle);
	}

	public static void doBrakeScrewHook(IBrakeScrew brake, float ox, float oy, float oz, float xJoint, float yJoint,
										IBakedModel mHook, float rStrap, IBakedModel mStrap, float partial){
		float rHook = (float) Math.hypot(xJoint, yJoint);
		float aHook = (float) Math.atan2(yJoint, xJoint);
		float dHook = (float) Math.toDegrees(aHook);
		float y = yJoint+rStrap+brake.getBrakeScrewPercentilePartial(partial)*brake.getBrakeScrewStroke();
		float r = (float) Math.hypot(xJoint, y);
		float a = (float) Math.atan2(y, xJoint);
		float g1 = (float) (a-Math.signum(xJoint)*Math.acos((r*r+rHook*rHook-rStrap*rStrap)/(2*r*rHook)));
		float d1 = (float) Math.toDegrees(g1);
		float g2 = (float) Math.PI/2f-a;
		float g3 = Math.signum(xJoint)*(float) Math.acos((r*r+rStrap*rStrap-rHook*rHook)/(2*r*rStrap))-g2;
		float d3 = (float) Math.toDegrees(g3);
		GL11.glPushMatrix();
		GL11.glTranslated(ox, oy+y, oz-xJoint);
		GL11.glRotatef(d3, 1, 0, 0);
		renderModel(mStrap);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(ox, oy, oz);
		GL11.glRotatef((d1-dHook)%360f, 1, 0, 0);
		renderModel(mHook);
		GL11.glPopMatrix();
	}

	public static void doWheelset(RotaVec position, float angle, IBakedModel model){
		GL11.glPushMatrix();{
			GL11.glTranslated(0, 0, position.getRelZIn());
			GL11.glRotatef(angle, 1F, 0F, 0F);
			UtilModels.renderModel(model);
		}GL11.glPopMatrix();
	}


	public static void doTruck(RollingStock stock, boolean isFront, float wheelsetAngle, float partial,
						 IBakedModel modelTruck, IBakedModel modelWheelset){
		RollerFrame2T2A frame = (RollerFrame2T2A) stock.getFrame();
		RollerFrame2A truck = isFront?frame.truckFront:frame.truckRear;
		GL11.glPushMatrix(); {
			translateWOrig(truck, stock, partial);
			GL11.glRotatef(-UtilMath.inpDeg(truck.azimuth, truck.azimuthPrev, partial), 0, 1, 0);
			GL11.glRotatef(+UtilMath.inpDeg(truck.zenith, truck.zenithPrev, partial), 1F, 0, 0F);
			renderModel(modelTruck);
			doWheelset(truck.axleFrontPos, wheelsetAngle, modelWheelset);
			doWheelset(truck.axleRearPos, wheelsetAngle, modelWheelset);
		} GL11.glPopMatrix();
	}

	public static void doDrive(Valvegear gear, float w, float[] sWl, IBakedModel mDrive, IBakedModel mWl,
							   IBakedModel mSiderod, float wSiderod, IBakedModel mConrod, float wConrod, IBakedModel mPiston){
		float wRad = (float) Math.toRadians(w);
		float c1 = (float) Math.toDegrees(Math.asin(gear.rCrank/gear.lConrod*Math.sin(wRad+gear.iCylinderRad)));
		float c2 = (float) Math.toDegrees(Math.asin(gear.rCrank/gear.lConrod*Math.sin(wRad+gear.iCylinderRad+Math.PI/2f)));
		GL11.glPushMatrix();
		GL11.glTranslated(0, 0, sWl[0]);
		GL11.glRotatef(w, 1, 0, 0);
		renderModel(mDrive);
		GL11.glPushMatrix();
		GL11.glTranslated(-wSiderod, 0, -gear.rCrank);
		GL11.glRotatef(-w, 1, 0, 0);
		renderModel(mSiderod);
		GL11.glTranslated(-wConrod, 0, 0);
		GL11.glRotatef(-gear.iCylinder+c1, 1, 0, 0);
		renderModel(mConrod);
		GL11.glTranslated(0, 0, gear.lConrod);
		GL11.glRotatef(-c1, 1, 0, 0);
		renderModel(mPiston);
		GL11.glPopMatrix();
		GL11.glPushMatrix();
		GL11.glTranslated(wSiderod, gear.rCrank, 0);
		GL11.glRotatef(-w, 1, 0, 0);
		renderModel(mSiderod);
		GL11.glTranslated(wConrod, 0, 0f/16);
		GL11.glRotatef(-gear.iCylinder+c2, 1, 0, 0);
		renderModel(mConrod);
		GL11.glTranslated(0, 0, gear.lConrod);
		GL11.glRotatef(-c2, 1, 0, 0);
		renderModel(mPiston);
		GL11.glPopMatrix();
		GL11.glPopMatrix();
		for(int i = 1; i < sWl.length; i++){
			GL11.glPushMatrix();
			GL11.glTranslated(0, 0, sWl[i]);
			GL11.glRotatef(w, 1, 0, 0);
			renderModel(mWl);
			GL11.glPopMatrix();
		}
	}

	private Vector2f rot(Vector2f origin, float radius, float radian){
		return new Vector2f((float) (origin.x+radius*Math.cos(radian)), (float) (origin.y+radius*Math.sin(radian)));
	}

	private void doLink(IBakedModel model, Vector2f origin, float depth, float degree){
		GL11.glPushMatrix();
		GL11.glTranslated(depth, origin.y, origin.x);
		GL11.glRotatef(degree, 1, 0, 0);
		renderModel(model);
		GL11.glPopMatrix();
	}


	/*
	Pair<Boolean, Float> getLiftRad(Walschaert gear, Vec2f A, Vec2f H, Vec2f G){
		float a1 = 1.5f*(float) Math.PI;
		Pair<Boolean, Float> p = estimate(gear, A, H, G, a1, false);
		if(!p.getLeft()){
			a1 = 1.25f*(float) Math.PI;
			while(a1 < 1.75*(float) Math.PI){
				a1 += 0.0025*Math.PI;
				p = estimate(gear, A, H, G, a1, false);
				if(p.getLeft()) break;
			}
			if(!p.getLeft()) return Pair.of(false, 0f);
		}
		float h1 = p.getRight();
		float a2 = a1+0.005f*Math.signum(h1-gear.hValve);
		p = estimate(gear, A, H, G, a2, false);
		if(!p.getLeft()) return Pair.of(false, 0f);
		float h2 = p.getRight();
		int i = 0;
		float tol = 0.5f/16;
		while(Math.abs(h2-gear.hValve) > tol){
			float da = 0.01f*Math.abs(a2-a1)*(h2-gear.hValve)/Math.abs(h2-h1);
			a1 = a2;
			a2 += da;
			p = estimate(gear, A, H, G, a2, false);
			if(!p.getLeft()) break;
			h1 = h2;
			h2 = p.getRight();
			i += 1;
		}
		p = estimate(gear, A, H, G, a2, true);
		//System.out.println(i);
		return Pair.of(true, a2);
	}

	private Pair<Boolean, Float> estimate(Walschaert gear, Vec2f A, Vec2f H, Vec2f G, float liftRad, boolean flag){
		Vec2f F = rot(H, gear.lLift, liftRad);
		float l1Sq = (F.y-G.y)*(F.y-G.y)+(F.x-G.x)*(F.x-G.x);
		float f1Rad = (float) Math.atan2(F.y-G.y, F.x-G.x);
		float frac1 = (float) ((l1Sq+gear.lSqSum2)/(2*Math.sqrt(l1Sq)*Math.abs(gear.sLift*gear.lRadius)));
		if(Math.abs(frac1) > 1){
			//System.out.println("frac1 " + (l1Sq+gear.lSqSum2) + " " + (2*Math.sqrt(l1Sq)*Math.abs(gear.sLift*gear.lRadius)));
			System.out.println("frac1");
			return Pair.of(false, 0f);
		}
		float f2Rad = (float) Math.acos(frac1);
		Vec2f D = rot(F, gear.lRadius*(1f+gear.sLift), f1Rad-f2Rad);
		float l2Sq = (D.y-A.y)*(D.y-A.y)+(D.x-A.x)*(D.x-A.x);
		float f3Rad = (float) Math.atan2(A.y-D.y, A.x-D.x);
		float frac2 = (float) ((l2Sq+gear.lSqSum3)/(2*Math.sqrt(l2Sq)*gear.lCombo));
		if(Math.abs(frac2) > 1){
			System.out.println("frac2");
			return Pair.of(false, 0f);
		}
		float f4Rad = (float) Math.acos(frac2);
		float f5Rad = (float) Math.acos((l2Sq-gear.lSqSum3)/(2*Math.sqrt(l2Sq)*gear.lUnion));
		Vec2f C = rot(D, -gear.lCombo*gear.sValve, f3Rad+f4Rad);
		if(flag){
			doLink(fowlerLinkLiftLeft, H, -10.5f/16, -(float) Math.toDegrees(liftRad)-90f);
			doLink(fowlerLinkRadius, F, -10.5f/16, -(float) Math.toDegrees(f1Rad-f2Rad));
			doLink(fowlerLinkCombo, D, -10.5f/16, -(float) Math.toDegrees(f3Rad+f4Rad)-90f);
			doLink(fowlerLinkValveRight, C, -10.5f/16, 0);
			doLink(fowlerLinkUnion, A, -10.5f/16, -(float) Math.toDegrees(f3Rad-f5Rad+Math.PI));
		}
		return Pair.of(true, C.y);
	}

	private void doValvegear(Walschaert gear, float w){
		float wRad = (float) Math.toRadians(w);
		float eccCrankRad = (float) Math.toRadians(-w+90);
		float aRev = 0f, aRevRad = (float) Math.toRadians(aRev);

		Vec2f wheel = new Vec2f(-4f/16, 0);
		Vec2f ecc = rot(wheel, 0.5f*gear.rEccentric, eccCrankRad);
		Vec2f expo = new Vec2f(3f/16, 5f/16);

		float lEccExpoSq = (expo.y-ecc.y)*(expo.y-ecc.y)+(expo.x-ecc.x)*(expo.x-ecc.x);
		float f1Rad = (float) Math.atan2(expo.y-ecc.y, expo.x-ecc.x);
		float f2Rad = (float) Math.acos((lEccExpoSq+gear.lSqSum1)/(2*Math.sqrt(lEccExpoSq)*gear.lEccentric));
		float f3Rad = (float) Math.acos((lEccExpoSq-gear.lSqSum1)/(2*Math.sqrt(lEccExpoSq)*gear.rExpansion));
		float alpha = -wRad-gear.iCylinderRad;
		float d = (float) (gear.rCrank*Math.cos(alpha)+Math.sqrt(gear.lConrodSq-Math.pow(gear.rCrank*Math.sin(alpha), 2)));

		Vec2f revLever = new Vec2f(2f/16, 11f/16);
		Vec2f lift = rot(revLever, gear.rRev, aRevRad);
		Vec2f expoR = rot(expo, gear.lExpansion, (float) -(0.5f*Math.PI-f1Rad-f3Rad+Math.toRadians(12f)));
		//Vec2f union = rot(rot(wheel, d, gear.iCylinderRad), 2f/16, (float) (gear.iCylinderRad-0.5f*Math.PI));
		Vec2f union = rot(wheel, 18f/16, 0f);

		doLink(fowlerLinkEcc, ecc, -11.5f/16, -(float) Math.toDegrees(f1Rad-f2Rad));
		doLink(fowlerLinkExpoRight, expo, -10.5f/16, 90f+12f-(float) Math.toDegrees(f1Rad+f3Rad));
		doLink(fowlerLinkUnion, expoR, -12.5f/16, 0);
		doLink(fowlerRevLever, revLever, 0f, -aRev);
		Pair<Boolean, Float> p = getLiftRad(gear, union, lift, expoR);
	}
*/
}
