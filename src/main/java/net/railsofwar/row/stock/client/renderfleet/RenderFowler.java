package net.railsofwar.row.stock.client.renderfleet;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.railsofwar.row.stock.client.RenderStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.valvegear.StephensonRadial;
import net.railsofwar.row.stock.fleet.loco.LocoFowler;
import org.lwjgl.opengl.GL11;

import javax.vecmath.Vector2f;

import static net.railsofwar.row.common.client.util.UtilModels.renderModel;
import static net.railsofwar.row.stock.client.ModelsStock.*;
import static net.railsofwar.row.stock.client.UtilRenderStock.doDrive;

public class RenderFowler extends RenderStock{
	public RenderFowler(RenderManager renderManagerIn){
		super(renderManagerIn);
	}

	@Override
	public void render(RollingStock stock, float dx, float dy, float dz, float yaw, float pitch, float partial){
		LocoFowler loco = (LocoFowler) stock;
		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		GL11.glPushMatrix();
		GL11.glTranslated(dx, dy, dz);
		GL11.glRotatef(-yaw, 0F, 1F, 0F);
		GL11.glRotatef(pitch, 1F, 0F, 0F);
		GL11.glTranslatef(0, -stock.frame2stockOffset, 0);
		renderModel(fowlerBody);
		float reverse = -13f*loco.getReverseMult();
		float regulator = -10f+60f*loco.getRegulatorMult();
		float regulatorShift = 1.5f/16*(float)Math.tan(Math.toRadians(regulator));
		float wheelset = loco.wheelAngle[0];

		GL11.glPushMatrix();
		GL11.glTranslatef(-5f/16, 27.5f/16, -15.5f/16);
		GL11.glRotatef(-regulator, 1f, 0, 0);
		renderModel(fowlerRegHandle);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(-5f/16, 29f/16, -15.5f/16-regulatorShift);
		renderModel(fowlerRegLink);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(0, 31f/16, 3f/16);
//		GL11.glRotatef(-15f*((IWhistle)stock).getWhistlePercentile(), 1f, 0, 0);
		renderModel(fowlerWhistle);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(-7.5f/16, 12.5f/16, -21.5f/16);
		GL11.glRotatef(-reverse, 1f, 0, 0);
		renderModel(fowlerRevHandle);
		GL11.glTranslatef(0, 5f/16, 0);
		GL11.glRotatef(reverse, 1f, 0, 0);
		renderModel(fowlerRevLink);
		GL11.glPopMatrix();

		doDrive(loco.valvegear, wheelset, loco.wheelShift, fowlerWheelsetDriving, fowlerWheelset, fowlerSiderod, 8.5f/16, fowlerConrod, 1f/16, fowlerPiston);
		GL11.glPushMatrix();
		GL11.glTranslatef(0, 0, loco.wheelShift[0]);
		doValvegear(loco.valvegear, wheelset, reverse, fowlerLinkEcc, -11.5f/16, fowlerLinkEcc, -12.5f/16, fowlerLinkLiftRight, -11.5f/16,
				fowlerLinkExpansion, -.5f/16, fowlerValveRight);
		doValvegear(loco.valvegear, wheelset+90, reverse, fowlerLinkEcc, 11.5f/16, fowlerLinkEcc, 12.5f/16, fowlerLinkLiftLeft, 11.5f/16,
				fowlerLinkExpansion, .5f/16, fowlerValveLeft);
		GL11.glTranslatef(0, loco.valvegear.pReverse.y, loco.valvegear.pReverse.x);
		GL11.glRotatef(-reverse, 1, 0, 0);
		renderModel(fowlerRevLever);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glRotatef(180, 0F, 1F, 0F);
		GL11.glTranslatef(0, -4f/16, 0);
		renderCouplers(loco, false, false, 0f/16);
		GL11.glPopMatrix();
		GL11.glPopMatrix();
	}


	private void doValvegear(StephensonRadial gear, float shaft, float reverse,
							 IBakedModel mEcc1, float wEcc1, IBakedModel mEcc2, float wEcc2, IBakedModel mLift, float wLift,
							 IBakedModel mExpo, float wExpo, IBakedModel mValve){
		float alpha = (float) Math.toRadians(shaft), rho = (float) Math.toRadians(reverse);
		float rer = gear.lEccentric;
		float rsr = gear.lLift;
		float rx = 2*gear.rExpansion;
		float ro = 5.5f/16;
		float ra = gear.lExpansion;
		Vector2f B = new Vector2f(-gear.rEccentric*(float) Math.sin(alpha), -gear.rEccentric*(float) Math.cos(alpha));
		Vector2f F = new Vector2f(gear.rEccentric*(float) Math.sin(alpha), gear.rEccentric*(float) Math.cos(alpha));
		Vector2f D = new Vector2f(gear.pReverse.x+gear.rRev*(float) Math.cos(rho), gear.pReverse.y+gear.rRev*(float) Math.sin(rho));
		float lx = D.x-B.x, ly = D.y-B.y, l = (float) Math.sqrt(lx*lx+ly*ly);
		float gamma1 = (float) Math.atan2(ly, lx);
		float gamma2 = (float) Math.acos((l*l+rer*rer-rsr*rsr)/(2*rer*l));
		Vector2f E = new Vector2f(B.x+rer*(float) Math.cos(gamma1-gamma2), B.y+rer*(float) Math.sin(gamma1-gamma2));
		float gamma4 = (float) Math.atan2(E.y-D.y, E.x-D.x);
		float gamma5 = (float) Math.atan2(E.y-B.y, E.x-B.x);
		float mx = E.x-F.x, my = E.y-F.y, m = (float) Math.sqrt(mx*mx+my*my);
		float gamma6 = (float) Math.atan2(my, mx);
		float gamma7 = (float) Math.acos((m*m+rer*rer-rx*rx)/(2*rer*m));
		Vector2f G = new Vector2f(F.x+rer*(float) Math.cos(gamma6+gamma7), F.y+rer*(float) Math.sin(gamma6+gamma7));
		float gamma8 = (float) Math.atan2(G.y-E.y, G.x-E.x);
		float gamma9 = (float) Math.atan2(G.y-F.y, G.x-F.x);
		float rodShaftA = (float) Math.toDegrees(gamma4);
		float rodEccA = (float) Math.toDegrees(gamma5);
		float rodExpoA = (float) Math.toDegrees(gamma8);
		float rodEccA2 = (float) Math.toDegrees(gamma9);
		Vector2f N = new Vector2f((E.x+G.x)/2, (E.y+G.y)/2);
		Vector2f O = new Vector2f(N.x+ro*(float) Math.cos(gamma8+Math.PI/2), N.y+ro*(float) Math.sin(gamma8+Math.PI/2));
		float n = (float) Math.sqrt(O.x*O.x+O.y*O.y);
		float gamma10 = (float) Math.atan2(O.y, O.x)-(gear.iValveRad+gear.iCylinderRad);
		float cosg = (float) Math.cos(gamma10);
		float rp = (float) (n*cosg+Math.sqrt(ra*ra-n*n*(1-cosg*cosg)));
		Vector2f P = new Vector2f(rp*(float) Math.cos(gear.iValveRad+gear.iCylinderRad), rp*(float) Math.sin(gear.iValveRad+gear.iCylinderRad));
		GL11.glPushMatrix();
		GL11.glPushMatrix();
		GL11.glTranslatef(0, gear.pReverse.y, gear.pReverse.x);
		GL11.glRotatef(-reverse, 1, 0, 0);
		GL11.glTranslatef(wLift, 0, gear.rRev);
		GL11.glRotatef(reverse-rodShaftA, 1, 0, 0);
		renderModel(mLift);
		GL11.glPopMatrix();
		GL11.glPushMatrix();
		GL11.glTranslatef(wEcc1, P.y, P.x);
		GL11.glRotatef(-gear.iValve-gear.iCylinder, 1, 0, 0);
		renderModel(mValve);
		GL11.glPopMatrix();
		GL11.glRotatef(shaft, 1, 0, 0);
		GL11.glPushMatrix();
		GL11.glTranslatef(wEcc2, gear.rEccentric, 0);
		GL11.glRotatef(-shaft-rodEccA2, 1, 0, 0);
		renderModel(mEcc2);
		GL11.glPopMatrix();
		GL11.glPushMatrix();
		GL11.glTranslatef(wEcc1, -gear.rEccentric, 0);
		GL11.glRotatef(-shaft-rodEccA, 1, 0, 0);
		renderModel(mEcc1);
		GL11.glTranslatef(wExpo, 0, rer);
		GL11.glRotatef(rodEccA-rodExpoA, 1, 0, 0);
		renderModel(mExpo);
		GL11.glPopMatrix();
		GL11.glPopMatrix();
	}
}
