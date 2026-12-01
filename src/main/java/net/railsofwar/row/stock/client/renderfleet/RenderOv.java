package net.railsofwar.row.stock.client.renderfleet;

import com.sun.javafx.geom.Vec2d;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.railsofwar.row.stock.client.RenderStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.valvegear.Walschaert;
import net.railsofwar.row.stock.fleet.loco.LocoOv;
import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.common.client.util.UtilModels.renderModel;
import static net.railsofwar.row.stock.client.ModelsStock.*;

public class RenderOv extends RenderStock{

	public RenderOv(RenderManager renderManagerIn){
		super(renderManagerIn);
	}

	public static boolean updateFlag = true;
	public static float fix = 0f;
	public static float w = 0f;

	private final float[] locW = {42f/16, 21f/16, -21f/16};

	@Override
	public void render(RollingStock stock, float dx, float dy, float dz, float yaw, float pitch, float partial){
		LocoOv loco = (LocoOv) stock;

		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		GL11.glPushMatrix();
		GL11.glTranslated(dx, dy-1f/16+5f/16, dz);
		GL11.glRotatef(-yaw, 0F, 1F, 0F);
		GL11.glRotatef(-pitch, 1F, 0F, 0F);
		//renderModel(ovBody);


		//float

		//w = 160;
		if(updateFlag){
			w = loco.wheelAngle[0];
			w = (float) ((System.currentTimeMillis()*0.01d)%360D);
		}else
			w = fix;

		w = (float) ((System.currentTimeMillis()*0.01d)%360D);

		doDrive(loco.valvegear, w, 0f, locW, null);
		doValvegear(loco.valvegear, w);

		float rA = -10f*(loco.getReverse().ordinal()-1f)*(loco.getRegulator().ordinal()/5f);
		//(float) (stock.world.getTotalWorldTime()*1d%360);
		float wheelset = loco.wheelAngle[0];
		wheelset = (float) ((System.currentTimeMillis()*0.03d)%360D);
		//float crank = MathHelper.wrapDegrees(-wheelset*loco.gearRatio);

		//renderCouplers(stock);

		GL11.glPushMatrix();
		GL11.glPopMatrix();

		GL11.glPopMatrix();
	}

	private Vec2d rot(Vec2d origin, double radius, double radian){
		return new Vec2d((origin.x+radius*Math.cos(radian)), (origin.y+radius*Math.sin(radian)));
	}

	private void doLink(IBakedModel model, Vec2d origin, double depth, double degree){
		GL11.glPushMatrix();
		GL11.glTranslated(depth, origin.y, origin.x);
		GL11.glRotated(degree, 1, 0, 0);
		renderModel(model);
		GL11.glPopMatrix();
	}

	private Pair<Boolean, Double> getLiftRad(Walschaert gear, Vec2d A, Vec2d H, Vec2d G, Vec2d R){
		double tol1 = 3f/16;
		double tol2 = 0.1f/16;
		double a1 = 1.0d*(float) Math.PI;
		Pair<Boolean, Double> p = estimate(gear, A, H, G, R, a1, false);
		if(!p.getLeft() || Math.abs(p.getRight()-gear.hValve) > tol1){
			a1 = 1.0d*(float) Math.PI;
			while(a1 < 2.0d*(float) Math.PI){
				a1 += 0.001d*Math.PI;
				p = estimate(gear, A, H, G, R, a1, false);
				if(p.getLeft() && Math.abs(p.getRight()-gear.hValve) < tol1)
					break;
			}
			if(!p.getLeft()) return Pair.of(false, 0d);
		}
		//estimate(gear, A, H, G, a1, true);
		double h1 = p.getRight();
		double a2 = a1+0.0001f*Math.signum(h1-gear.hValve);
		p = estimate(gear, A, H, G, R, a2, false);
		//if(!p.getLeft()) return Pair.of(false, 0d);
		double h2 = p.getRight();
		int i = 0;
		double d1 = 0, d2 = 0;
		while(Math.abs(h2-gear.hValve) > tol2){
			double da = 0.1d*Math.abs(a2-a1)*(h2-gear.hValve)/Math.abs(h2-h1);
			a2 += -0.5d*(a2-a1)*(d2/gear.hValve)*Math.signum(d1-d2);
			da = 0.00005d;
			a1 = a2;
			a2 += da;
			d1 = d2;
			p = estimate(gear, A, H, G, R, a2, false);
			d2 = Math.abs(h2-gear.hValve);
			if(!p.getLeft()){
//				System.out.println("ouch");
				estimate(gear, A, H, G, R, a2, false);
				h2 = h1;
				a2 = a1;
				//break;
			}
			h1 = h2;
			h2 = p.getRight();
			i += 1;
			if(i > 1000) break;
			if(Double.isNaN(h2)){
				estimate(gear, A, H, G, R, a2, false);
				h2 = h1;
				a2 = a1;
//				System.out.println("NANANANANA BATMAN");
				break;
			}
		}
		estimate(gear, A, H, G, R, a2, true);
//		System.out.println(i);
//		if(Math.abs(p.getRight()-gear.hValve) > tol2){
//			double d1 = 0, d2 = 0, h1 = p.getRight(), h2 = 0;
//			while(Math.abs(h2-gear.hValve) > tol2){
//				p = estimate(gear, A, H, G, a2, false);
//				d1 = d2;
//				h1 = h2;
//				h2 = p.getRight();
//				d2 = Math.abs(h2-gear.hValve);
//				a2 += 0.5d * (a2 - a1) * (d2 / gear.hValve) * Math.signum(d1 - d2);
//				a1 = a2;
//				if(p.getLeft() && Math.abs(p.getRight()-gear.hValve) < tol2){
//					break;
//				}
//			}
//			//if(!p.getLeft()) return Pair.of(false, 0f);
//		}
		//if(p.getLeft()&& Math.abs(p.getRight()-gear.hValve) < tol) estimate(gear, A, H, G, a1, true);
		if(p.getLeft() && Math.abs(p.getRight()-gear.hValve) < tol2) return Pair.of(true, a2);
		//if(p.getLeft()&& Math.abs(p.getRight()-gear.hValve) < tol) System.out.println(a1);;
		/*
		//p = estimate(gear, A, H, G, a1, true);
		float h1 = p.getRight();
		float a2 = a1+0.005f*Math.signum(h1-gear.hValve);
		p = estimate(gear, A, H, G, a2, false);
		if(!p.getLeft()) return Pair.of(false, 0f);
		float h2 = p.getRight();
		int i = 0;
		float tol = 8f/16;
		while(Math.abs(h2-gear.hValve) > tol){
			float da = 0.001f*Math.abs(a2-a1)*-(h2-gear.hValve)/Math.abs(h2-h1);
			a1 = a2;
			a2 += da;
			p = estimate(gear, A, H, G, a2, false);
			if(!p.getLeft()) break;
			h1 = h2;
			h2 = p.getRight();
			i += 1;
		}
		p = estimate(gear, A, H, G, a2, true);*/

		//System.out.println(i);
		return Pair.of(false, a2);
	}

	private Pair<Boolean, Double> estimate(Walschaert gear, Vec2d A, Vec2d H, Vec2d G, Vec2d R, double liftRad, boolean flag){
		Vec2d F = rot(H, gear.lLift, liftRad);
		double l1Sq = (F.y-G.y)*(F.y-G.y)+(F.x-G.x)*(F.x-G.x);
		double l1 = Math.sqrt(l1Sq);
		Vec2d u = new Vec2d((F.x-G.x)/l1, (F.y-G.y)/l1);
		Vec2d E = new Vec2d(G.x-gear.sLift, R.y);
		Vec2d D = new Vec2d(G.x+(gear.lRadius-gear.sLift), R.y);
		if(Math.abs(G.y-R.y) > 0.01d){
			double arg = gear.k1*l1Sq-(l1Sq+gear.k2)*(l1Sq+gear.k2);
			if(arg < 0 && arg > -0.05) arg = 0d;
			if(arg < 0){
//				if(flag) System.out.println("TRIANG ONE");
				return Pair.of(false, 0d);
			}
			double d = l1-gear.sLift+gear.lRadius;
			if(d > 0 && d < 0.01) d = gear.sLift+gear.lRadius;
			if(l1 > gear.sLift+gear.lRadius){
//				if(flag) System.out.println("TRIANG ONE");
				return Pair.of(false, 0d);
			}
			double s1 = (l1Sq+gear.k2)/(2*l1);
			double s2 = Math.sqrt(arg)/(2*l1);
			Vec2d E1 = new Vec2d(G.x+s1*u.x+s2*-u.y, G.y+s1*u.y+s2*u.x);
			Vec2d E2 = new Vec2d(G.x+s1*u.x-s2*-u.y, G.y+s1*u.y-s2*u.x);
			Vec2d D1 = new Vec2d(F.x+(E1.x-F.x)*gear.r1, F.y+(E1.y-F.y)*gear.r1);
			Vec2d D2 = new Vec2d(F.x+(E2.x-F.x)*gear.r1, F.y+(E2.y-F.y)*gear.r1);
			E = Math.abs(D1.y-gear.hValve) < Math.abs(D2.y-gear.hValve) ? E1 : E2;
			D = Math.abs(D1.y-gear.hValve) < Math.abs(D2.y-gear.hValve) ? D1 : D2;
		}else{
			if(Math.abs(liftRad-1.5d*Math.PI) > 0.001d){
				return Pair.of(false, 0d);
			}
//			double l2 = Math.sqrt((F.x-E.x)*(F.x-E.x)+(F.y-E.y)*(F.y-E.y));
//			if(l2 > 0.001d){
//				return Pair.of(false, 0d);
//			}
		}
		double fRadiusRad = Math.atan2(E.y-F.y, E.x-F.x);

		double l2Sq = (D.y-A.y)*(D.y-A.y)+(D.x-A.x)*(D.x-A.x);
		double f3Rad = Math.atan2(A.y-D.y, A.x-D.x);
//		double frac2 = ((l2Sq+gear.lSqSum3)/(2*Math.sqrt(l2Sq)*gear.lCombo));
//		if(Math.abs(frac2) > 1){
//			//System.out.println("frac2");
//			return Pair.of(false, 0d);
//		}
//		float f4Rad = (float) Math.acos(frac2);
//		float f5Rad = (float) Math.acos((l2Sq-gear.lSqSum3)/(2*Math.sqrt(l2Sq)*gear.lUnion));
//		Vec2d C = rot(D, gear.sValve, f3Rad+f4Rad);
		if(flag){
			doLink(ovLinkLiftLeft, H, -20.0f/16, -(float) Math.toDegrees(liftRad));
			doLink(ovLinkRadius, F, -20.0f/16, -(float) Math.toDegrees(fRadiusRad));
//			doLink(ovLinkCombo, D, -20.0f/16, -(float) Math.toDegrees(f3Rad+f4Rad)-90f);
//			doLink(ovLinkUnion, A, -20.0f/16, -(float) Math.toDegrees(f3Rad-f5Rad)+180f);
//			doLink(fowlerLinkUnion, F, -24.0f/16, -(float) Math.toDegrees(fRadiusRad));
//			doLink(fowlerLinkUnion, E, -24.0f/16, -(float) Math.toDegrees(fRadiusRad)+90);
//			doLink(fowlerLinkUnion, D, -21.0f/16, 0);
//			doLink(fowlerLinkUnion, C, -21.0f/16, 0);
			//doLink(ovLinkCombo, D, -20.5f/16, -(float) Math.toDegrees(f3Rad+f4Rad)-90f);
//			doLink(fowlerLinkValveRight, C, -20.5f/16, 0);
//			doLink(ovLinkUnion, A, -20.5f/16, );
		}
		return Pair.of(true, D.y);
	}


	private Pair<Boolean, Double> getLiftRad2(Walschaert gear, Vec2d A, Vec2d H, Vec2d G, Vec2d R){
		double tol1 = 3f/16;
		double tol2 = 0.1f/16;
		double a1 = 1.0d*Math.PI;

		Pair<Boolean, Double> p = estimate2(gear, A, H, G, R, a1, false);
		if(!p.getLeft() || Math.abs(p.getRight()-gear.hValve) > tol1){
			while(a1 < 1.9d*Math.PI){
				a1 += 0.01d;
				p = estimate2(gear, A, H, G, R, a1, false);
				if(p.getLeft() && Math.abs(p.getRight()-gear.hValve) <= tol1){
					//estimate2(gear, A, H, G, R, a1, true);
					//return Pair.of(true, a1);
					//a1 -= 0.01d;
					break;
				}
			}
			//if(!p.getLeft()) return Pair.of(false, 0d);
		}
		double a2 = a1+0.0001d;
		double h1 = p.getRight();
		double d1 = Math.abs(h1-gear.hValve);
		p = estimate2(gear, A, H, G, R, a2, false);
		double h2 = p.getRight();
		double d2 = Math.abs(h2-gear.hValve);
		int i =0;
		if(Math.abs(p.getRight()-gear.hValve) > tol2){
			while(a1 < 2.0d*Math.PI && Math.abs(p.getRight()-gear.hValve) > tol2){
//				a1 += 0.000001d;
				double da = 0.5d*Math.abs((a2 - a1)*(gear.hValve-h2)/(h1-h2))* Math.signum(d1 - d2);
				a1 = a2;
				a2 += da;
				d1 = d2;
				h1 = h2;
				p = estimate2(gear, A, H, G, R, a2, false);
				h2 = p.getRight();
				d2 = Math.abs(h2-gear.hValve);
				if(p.getLeft() && Math.abs(p.getRight()-gear.hValve) <= tol2){
					//return Pair.of(true, a1);
					//a1 -= 0.00001d;
					if(p.getLeft() && (Math.abs(p.getRight()-gear.hValve) <= tol2))
						estimate2(gear, A, H, G, R, a2, true);
					break;
				}
				if(i > 100){
//					System.out.println("OVER");
					break;
				}
			}
			//if(!p.getLeft()) return Pair.of(false, 0d);
		}

		return Pair.of(false, a1);
	}

	private Pair<Boolean, Double> estimate2(Walschaert gear, Vec2d A, Vec2d H, Vec2d G, Vec2d R, double liftRad, boolean flag){
		double tolT1 = 0.1f;
		Vec2d F = rot(H, gear.lLift, liftRad);
		double l1Sq = (F.y-G.y)*(F.y-G.y)+(F.x-G.x)*(F.x-G.x);
		double fFG = Math.atan2(G.y-F.y, G.x-F.x);

		//if(flag)
		//	System.out.println(fFG);

		if(l1Sq >= gear.sumT1Sq && l1Sq-gear.sumT1Sq > tolT1){
			//System.out.println("TRIANGLE ONE LENGTH");
			return Pair.of(false, 0d);
		}
		Vec2d E = rot(G, -gear.lExpansion, fFG);
		Vec2d D = rot(E, gear.sLiftInv, fFG);
		double fRadius = fFG;

		if(l1Sq < gear.sumT1Sq){
			double radicand = gear.C2*l1Sq-(gear.C1+l1Sq)*(gear.C1+l1Sq);
			if(radicand < 0d){
				//System.out.println("TRIANGLE ONE RADICAND");
				return Pair.of(false, 0d);
			}
			double nom = Math.sqrt(radicand);
			double denom = gear.C1+l1Sq;
			double f1 = Math.atan2(nom, denom);
			Vec2d D1 = rot(F, gear.lRadius, fFG+f1);
			Vec2d D2 = rot(F, gear.lRadius, fFG-f1);
			if(Math.abs(D1.y-gear.hValve) <= Math.abs(D2.y-gear.hValve)) fRadius = fFG+f1;
			else fRadius = fFG-f1;
			E = rot(F, gear.sLift, fRadius);
			D = rot(F, gear.lRadius, fRadius);
		}else{
			//updateFlag = false;
			//fix = w;
			//System.out.println(updateFlag);
		}

		if(D.x < E.x){
			updateFlag = false;
			fix = w;
			return Pair.of(false, 0d);
		}

/*
		double l2Sq = (A.y-D.y)*(A.y-D.y)+(A.x-D.x)*(A.x-D.x);
		double fDA = Math.atan2(A.y-D.y, A.x-D.x);

		double f2 = Math.acos((gear.C3+l2Sq)/(2*gear.lCombo*Math.sqrt(l2Sq)));

//		double radicand2 = gear.C4*l2Sq-(gear.C3+l2Sq)*(gear.C3+l2Sq);
//		if(radicand2 < 0d){
//			//System.out.println("TRIANGLE TWO RADICAND");
//			return Pair.of(false, 0d);
//		}
//		double nom = Math.sqrt(radicand2);
//		double denom = gear.C3+l2Sq;
//		double f2 = Math.atan2(nom, denom);

		double fCombo = fDA+f2;

		Vec2d B = rot(D, gear.lCombo, fCombo);
		Vec2d C = rot(F, gear.sValve, fCombo);

		double fUnion = Math.atan2(B.y-A.y, B.x-A.x);
*/
		if(flag){
			doLink(ovLinkLiftLeft, H, -20.0f/16, -(float) Math.toDegrees(liftRad));
			doLink(ovLinkRadius, F, -20.0f/16, -(float) Math.toDegrees(fRadius));
			doLink(ovLinkCombo, D, -20.0f/16, 0);
			//doLink(ovLinkCombo, D, -20.0f/16, -(float) Math.toDegrees(fCombo)-90);
			//doLink(ovLinkUnion, A, -20.0f/16, -(float) Math.toDegrees(fUnion));
//			doLink(fowlerLinkUnion, F, -24.0f/16, -(float) Math.toDegrees(fRadius));
//			doLink(fowlerLinkUnion, E, -24.0f/16, -(float) Math.toDegrees(fRadius)+90);
//			doLink(fowlerLinkUnion, D, -21.0f/16, 0);
//			doLink(fowlerLinkUnion, A, -21.0f/16, 0);
//			doLink(fowlerLinkUnion, C, -21.0f/16, 0);
		}
		if(Math.abs(D.y-gear.hValve) < 1f/16) return Pair.of(true, D.y);
		return Pair.of(false, 0d);
	}

	private void doValvegear(Walschaert gear, float w){
		float wRad = (float) Math.toRadians(w);
		float eccCrankRad = (float) Math.toRadians(-w+90);
		float aRev = -20f, aRevRad = (float) Math.toRadians(aRev);

		Vec2d wheel = new Vec2d(0, 0);
		Vec2d ecc = rot(wheel, 1f*gear.rEccentric, eccCrankRad);
		Vec2d expo = new Vec2d(26f/16, 10f/16);

		double lEccExpoSq = (expo.y-ecc.y)*(expo.y-ecc.y)+(expo.x-ecc.x)*(expo.x-ecc.x);
		double f1Rad = (float) Math.atan2(expo.y-ecc.y, expo.x-ecc.x);
		double f2Rad = (float) Math.acos((lEccExpoSq+gear.lSqSum1)/(2*Math.sqrt(lEccExpoSq)*gear.lEccentric));
		double f3Rad = (float) Math.acos((lEccExpoSq-gear.lSqSum1)/(2*Math.sqrt(lEccExpoSq)*gear.rExpansion));
		double alpha = -wRad-gear.iCylinderRad;
		double d = (float) (gear.rCrank*Math.cos(alpha)+Math.sqrt(gear.lConrodSq-Math.pow(gear.rCrank*Math.sin(alpha), 2)));

		Vec2d revLever = new Vec2d(30f/16, 18f/16);
		Vec2d lift = rot(revLever, gear.rRev, (float) (aRevRad-Math.PI));
		Vec2d expoR = rot(expo, gear.lExpansion, (float) -(0.5f*Math.PI-f1Rad-f3Rad-Math.toRadians(7.217f)
				-gear.iCylinderRad));
		Vec2d union = rot(rot(wheel, d, 0), gear.rUnion, (float) (gear.iCylinderRad-0.5f*Math.PI));
		//union = rot(wheel, d, 0);
		//Vec2f union = rot(wheel, 18f/16, 0f);
		GL11.glPushMatrix();
		GL11.glRotatef(-gear.iCylinder*0, 1.0F, 0, 0);
		doLink(ovRevLever, revLever, 0f, -aRev);
		doLink(ovLinkEccentric, ecc, -20.0f/16, -(float) Math.toDegrees(f1Rad-f2Rad));
		doLink(ovLinkExpansion, expo, -20.0f/16, 90f-(float) Math.toDegrees(f1Rad+f3Rad)-7.217f);
		//doLink(fowlerLinkUnion, expoR, -27.0f/16, -90f-(float) Math.toDegrees(f1Rad+f3Rad)-7.217f);
		//doLink(fowlerLinkUnion, expoR, -20.0f/16, 0);
		//doLink(fowlerLinkUnion, lift, -20.0f/16, 0);
		//doLink(fowlerLinkUnion, union, -21.0f/16, 0);
		Pair<Boolean, Double> p = getLiftRad2(gear, union, lift, expoR, expo);
		//if(p.getLeft()) System.out.println(w);
		//if(p.getLeft()) System.out.println(w);
		GL11.glPopMatrix();
	}

	private void doDrive(Walschaert gear, float w, float locDrive, float[] locWheelset, IBakedModel wheelset){
		float wRad = (float) Math.toRadians(180f+w);
		float c1 = (float) Math.toDegrees(Math.asin(gear.rCrank/gear.lConrod*Math.sin(wRad+gear.iCylinderRad)));
		float c2 = (float) Math.toDegrees(Math.asin(gear.rCrank/gear.lConrod*Math.sin(wRad+gear.iCylinderRad+Math.PI/2f)));
		GL11.glPushMatrix();
		GL11.glRotatef(-gear.iCylinder*0, 1.0F, 0, 0);
		renderModel(ovCylinders);
		GL11.glPopMatrix();
		GL11.glPushMatrix();
		GL11.glTranslated(0, 0, locDrive);
		GL11.glRotatef(180f+w, 1, 0, 0);
		renderModel(getOvWheelset3);
		GL11.glPushMatrix();
		GL11.glTranslated(-14.5f/16, 0, -gear.rCrank);
		GL11.glRotatef(180f-w, 1, 0, 0);
		renderModel(ovSiderodRight);
		GL11.glTranslated(-2f/16, 0, 0);
		GL11.glRotatef(-gear.iCylinder+c1, 1, 0, 0);
		renderModel(ovConrodRight);
		GL11.glTranslated(-1f/16, 0, gear.lConrod);
		GL11.glRotatef(-c1, 1, 0, 0);
		renderModel(ovPistonRight);
		GL11.glPopMatrix();
		GL11.glPushMatrix();
		GL11.glTranslated(14.5f/16, gear.rCrank, 0);
		GL11.glRotatef(180f-w, 1, 0, 0);
		renderModel(ovSiderodLeft);
		GL11.glTranslated(2f/16, 0, 0);
		GL11.glRotatef(-gear.iCylinder+c2, 1, 0, 0);
		renderModel(ovConrodLeft);
		GL11.glTranslated(1f/16, 0, gear.lConrod);
		GL11.glRotatef(-c2, 1, 0, 0);
		renderModel(ovPistonLeft);
		GL11.glPopMatrix();
		GL11.glPopMatrix();

		for(float s : locWheelset){
			GL11.glPushMatrix();
			GL11.glTranslated(0, 0, s);
			GL11.glRotatef(180f+w, 1, 0, 0);
			renderModel(ovWheelset124);
			GL11.glPopMatrix();
		}
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity){
		return new ResourceLocation(txKof);
	}
}
