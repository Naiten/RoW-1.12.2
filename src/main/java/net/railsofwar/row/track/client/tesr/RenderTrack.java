package net.railsofwar.row.track.client.tesr;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.pipeline.LightUtil;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.railsofwar.row.common.Config;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.block.BlockTrackBase;
import net.railsofwar.row.track.client.ModelsTrack;
import net.railsofwar.row.track.enumeration.EnumDiagonal;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.tileentity.TileTrackBase;
import net.railsofwar.row.track.tileentity.TileTrackSWNE;
import net.railsofwar.row.track.tileentity.TileTurntable;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.common.client.util.UtilModels.renderModel;
import static net.railsofwar.row.common.math.UtilMath.inpDeg;
import static net.railsofwar.row.track.client.ModelsTrack.*;
import static net.railsofwar.row.track.client.util.UtilModelTRSR.st;
import static net.railsofwar.row.track.util.UtilTrackGeometry.*;

public class RenderTrack extends TileEntitySpecialRenderer<TileTrackBase>{

	@Override
	public void render(TileTrackBase t, double dx, double dy, double dz, float partial, int destroyStage, float alpha){
		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		if(Config.renderTrackBoxes)
			renderTrackBox(dx, dy, dz, 0xFF0000FF);
		if(t instanceof TileTurntable){
			TileTurntable tile = (TileTurntable)t;
			IBlockState blockState = tile.getWorld().getBlockState(tile.getPos());
			IBlockState tryState = RoWTracks.blockTurntable.getExtendedState(blockState, tile.getWorld(), tile.getPos());
			if(!(tryState instanceof IExtendedBlockState)) return;
			IExtendedBlockState exState = (IExtendedBlockState)tryState;
			bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
			renderTurntable(tile, exState, dx, dy, dz, partial);
		}
		if(t instanceof TileTrackSWNE){
			TileTrackSWNE tile = (TileTrackSWNE)t;
			IBlockState blockState = tile.getWorld().getBlockState(tile.getPos());
			IBlockState tryState = RoWTracks.blockTrackSWNE.getExtendedState(blockState, tile.getWorld(), tile.getPos());
			if(!(tryState instanceof IExtendedBlockState)) return;
			IExtendedBlockState exState = (IExtendedBlockState)tryState;
			EnumTrackShape shape = exState.getValue(BlockTrackBase.shape);
			bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
			if(shape == EnumTrackShape.SWITCH_CIRCULAR)
				renderSwitchCircular(tile, exState, dx, dy, dz);
			else if(shape == EnumTrackShape.SWITCH_WYE)
				renderSwitchWye(tile, exState, dx, dy, dz);
		}
	}

	public static void renderTrackBox(double dx, double dy, double dz, int colour){
		GlStateManager.pushMatrix();
		GlStateManager.pushAttrib();

		GlStateManager.translate(dx+.5F, dy, dz+.5F);
		GlStateManager.disableRescaleNormal();
		RenderHelper.disableStandardItemLighting();
		if(Minecraft.isAmbientOcclusionEnabled())
			GlStateManager.shadeModel(GL11.GL_SMOOTH);
		else
			GlStateManager.shadeModel(GL11.GL_FLAT);
		Tessellator tessellator = Tessellator.getInstance();
		tessellator.getBuffer().begin(GL11.GL_QUADS, DefaultVertexFormats.ITEM);
		for(BakedQuad bakedquad : ModelsTrack.trackGag.bake(st(), DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter()).getQuads(null, null, 0))
			LightUtil.renderQuadColor(tessellator.getBuffer(), bakedquad, colour);
		tessellator.draw();
		RenderHelper.enableStandardItemLighting();

		GlStateManager.popAttrib();
		GlStateManager.popMatrix();
	}

	public void renderTurntable(TileTurntable tile, IExtendedBlockState exState, double dx, double dy, double dz, float partial){
		GlStateManager.disableLighting();
		if(Minecraft.isAmbientOcclusionEnabled()) GlStateManager.shadeModel(GL11.GL_SMOOTH);
		else GlStateManager.shadeModel(GL11.GL_FLAT);

		GlStateManager.pushMatrix();{
			GL11.glTranslated(dx+.5F, dy, dz+.5F);
			GlStateManager.pushMatrix();{
				GL11.glRotatef(-inpDeg(tile.azimuth, tile.azimuthPrev, partial), 0F, 1F, 0F);
				renderModel(ttPlate);
				renderModel(ttRails);
			}GlStateManager.popMatrix();
			GL11.glTranslated(0, 4.5/16f, -23/16f);
			GL11.glRotatef(-tile.getLockAngle(partial), 1, 0, 0);
			renderModel(ttLock);
		}GlStateManager.popMatrix();

		GlStateManager.enableLighting();
	}

	public void renderSwitchWye(TileTrackSWNE tile, IExtendedBlockState exState, double dx, double dy, double dz){
		EnumRailway railway = exState.getValue(BlockTrackBase.railway);
		int scalarA = exState.getValue(BlockTrackBase.scalarA);
		int scalarB = exState.getValue(BlockTrackBase.scalarB);
		float radian = EnumDiagonal.byOrdinal(scalarB).getRadian();
		float progress = tile.progress/20F;
		float lever = -65F+130*progress;
		float p = tile.activated ? (lever < 25 ? 0 : (lever-25F)/40F) : (lever > -25 ? 1 : (lever+65F)/40F);
		float g = railway.getGauge().getWidth();
		float gap = getCircularGap(scalarA+0.5f, ANGLE45);

		float pivot = getSwitchWyeBladePivot(railway, scalarA+0.5f, ANGLE45);
		float angleCurve = 1.02f*getSwitchBladeAngleWye(railway, scalarA+0.5f, ANGLE45);
		float axisRadius = getCircularRadius(scalarA+0.5f, ANGLE45);
		float curveRadius = axisRadius+railway.getGauge().getWidth()/2f+railway.getRailProfile().getHeadWidth();
		float lengthCurve = angleCurve*curveRadius;

		float height = getSwitchBladeHeight(railway, scalarA+0.5f, ANGLE45);
		float bladeRotation = (float) Math.toDegrees(Math.atan(1f/16f/(pivot-height)))*1f;
		float bladeScale = getSwitchBladeScaleWye(scalarA+0.5f, ANGLE45);
		float bladeTwist = getSwitchBladeTwistWye(scalarA+0.5f, ANGLE45);
		float initialAngle = (float) Math.toDegrees(getSwitchBladeInitialAngleWye(railway, scalarA+0.5f, ANGLE45));
		float pointerHeight = getSwitchPointerHeight(railway, scalarA+0.5f, ANGLE45);

		GlStateManager.disableLighting();
		if(Minecraft.isAmbientOcclusionEnabled()) GlStateManager.shadeModel(GL11.GL_SMOOTH);
		else GlStateManager.shadeModel(GL11.GL_FLAT);

		GlStateManager.pushMatrix();
		GL11.glTranslated(dx+.5F, dy, dz+.5F);
		GL11.glRotatef(-tile.direction.getAzimuth(), 0F, 1F, 0F);
		GL11.glTranslatef(0, 0, -0.5f);

		GlStateManager.pushMatrix();
		GL11.glTranslatef(2.0f/16, 0.001f, gap+pivot);
		GL11.glRotatef(2f*bladeRotation*p, 0F, 1F, 0F);
		GL11.glTranslatef(g/2f-2.0f/16, 0, -pivot+height);
		GlStateManager.pushMatrix();
		GL11.glTranslatef(0.5f/16, 0, 0);
		GL11.glRotatef(-bladeTwist, 0F, 1F, 0F);
		GL11.glScalef(1, 1, bladeScale*1.01f);
		renderModel(rail750SwitchBlade_wl);
		GlStateManager.popMatrix();
		GL11.glTranslatef(1.5f/16, 0, 1.0625f*bladeScale);
		float transverse, axial, azimuth;
		float deg = (float) Math.toDegrees(angleCurve);
		int rails = Math.round(lengthCurve/(8f/16));
		float scale = lengthCurve/(rails*8f/16);
		GL11.glRotatef(-initialAngle*0.65f, 0F, 1F, 0F);
		for(int i = 0; i < rails; i++){
			transverse = -curveRadius+curveRadius*(float) (Math.cos(i*angleCurve/rails));
			axial = curveRadius*(float) Math.sin(i*angleCurve/rails);
			azimuth = (i+0.5f)*deg/rails;
			GlStateManager.pushMatrix();
			GL11.glTranslatef(transverse, 0, axial);
			GL11.glRotatef(-azimuth, 0F, 1F, 0F);
			GL11.glScalef(1f, 1f, scale);
			renderModel(rail750SwitchFiller_r);
			GlStateManager.popMatrix();
		}
		GlStateManager.popMatrix();

		GlStateManager.pushMatrix();
		GL11.glTranslatef(-2.0f/16, 0.001f, gap+pivot);
		GL11.glRotatef(2f*bladeRotation*(p-1f), 0F, 1F, 0F);
		GL11.glTranslatef(-g/2f+2.0f/16, 0, -pivot+height);
		GlStateManager.pushMatrix();
		GL11.glTranslatef(-0.5f/16, 0, 0);
		GL11.glRotatef(bladeTwist, 0F, 1F, 0F);
		GL11.glScalef(1, 1, bladeScale*1.01f);
		renderModel(rail750SwitchBlade_wr);
		GlStateManager.popMatrix();
		GL11.glTranslatef(-1.5f/16, 0, 1.0625f*bladeScale);
		deg = (float) Math.toDegrees(angleCurve);
		rails = Math.round(lengthCurve/(8f/16));
		scale = lengthCurve/(rails*8f/16);
		GL11.glRotatef(initialAngle*0.65f, 0F, 1F, 0F);
		for(int i = 0; i < rails; i++){
			transverse = +curveRadius-curveRadius*(float) (Math.cos(i*angleCurve/rails));
			axial = curveRadius*(float) Math.sin(i*angleCurve/rails);
			azimuth = (i+0.5f)*deg/rails;
			GlStateManager.pushMatrix();
			GL11.glTranslatef(transverse, 0, axial);
			GL11.glRotatef(azimuth, 0F, 1F, 0F);
			GL11.glScalef(1f, 1f, scale);
			renderModel(rail750SwitchFiller_l);
			GlStateManager.popMatrix();
		}
		GlStateManager.popMatrix();
		GlStateManager.pushMatrix();
		GL11.glTranslated(1f/16-2.0f/16*p, 0, pointerHeight);
		renderModel(pointerLinkBar);
		GlStateManager.popMatrix();
		GlStateManager.popMatrix();
		GlStateManager.enableLighting();
	}

	public void renderSwitchCircular(TileTrackSWNE tile, IExtendedBlockState exState, double dx, double dy, double dz){
		EnumRailway railway = exState.getValue(BlockTrackBase.railway);
		int scalarA = exState.getValue(BlockTrackBase.scalarA);
		int scalarB = exState.getValue(BlockTrackBase.scalarB);
		float radian = EnumDiagonal.byOrdinal(scalarB).getRadian();
		float progress = tile.progress/20F;
		float lever = -65F+130*progress;
		float p = tile.activated ? (lever < 25 ? 0 : (lever-25F)/40F) : (lever > -25 ? 1 : (lever+65F)/40F);
		float g = railway.getGauge().getWidth();
		float gap = getCircularGap(scalarA+0.5f, radian);

		float height = getSwitchBladeHeight(railway, scalarA+0.5f, radian);
		float straightPivot = getSwitchBladeStraightPivot(railway, scalarA+0.5f, radian);
		float curvePivot = getSwitchBladeCurvePivot(railway, scalarA+0.5f, radian);
		float bladeScale = getSwitchBladeScale(scalarA+0.5f, radian);
		float straightLength = getSwitchBladeLength(railway, scalarA+0.5f, radian);
		float axisRadius = getCircularRadius(scalarA+0.5f, radian);
		float curveRadius = axisRadius+railway.getGauge().getWidth()/2f+railway.getRailProfile().getHeadWidth();
		float angleCurve = 1.02f*getSwitchBladeAngle(railway, scalarA+0.5f, radian);
		float lengthCurve = angleCurve*curveRadius;
		float initialAngle = (float) Math.toDegrees(getSwitchBladeInitialAngle(railway, scalarA+0.5f, radian));
		float pointerHeight = getSwitchPointerHeight(railway, scalarA+0.5f, radian);
		float bladeRotation = (float) Math.toDegrees(Math.atan(1f/16f/straightLength));

		GlStateManager.disableLighting();
		if(Minecraft.isAmbientOcclusionEnabled()) GlStateManager.shadeModel(GL11.GL_SMOOTH);
		else GlStateManager.shadeModel(GL11.GL_FLAT);

		GlStateManager.pushMatrix();
		GL11.glTranslated(dx+.5F, dy, dz+.5F);
		GL11.glRotatef(-tile.direction.getAzimuth(), 0F, 1F, 0F);
		GL11.glTranslatef(0, 0, -0.5f);

		if(!exState.getValue(BlockTrackBase.mirrored)){
			// straight blade
			GlStateManager.pushMatrix();
			GL11.glTranslatef(-g/2f-1f/16, 0, gap+straightPivot);
			GL11.glRotatef(bladeRotation*(p-1F), 0F, 1F, 0F);
			GlStateManager.pushMatrix();
			GL11.glTranslatef(-1f/16, 0, 0);
			GL11.glRotatef(180f, 0F, 1F, 0F);
			int rails = Math.round(straightLength/(8f/16));
			float scale = straightLength/(rails*8f/16);
			GL11.glScalef(1, 1, scale);
			for(int i = 0; i < rails; i++){
				renderModel(rail750SwitchFiller_r);
				GL11.glTranslatef(0, 0, 8f/16);
			}
			GlStateManager.popMatrix();
			GL11.glTranslatef(0, 0, -straightPivot+height);
			GL11.glScalef(1, 1, bladeScale);
			renderModel(rail750SwitchBlade_sr);
			GlStateManager.popMatrix();
			renderBladeCurvedRight(g, gap, curvePivot, bladeRotation, p, height, bladeScale, angleCurve, lengthCurve, initialAngle, curveRadius);
		}else{
			GlStateManager.pushMatrix();
			GL11.glTranslatef(g/2f+1f/16, 0, gap+straightPivot);
			GL11.glRotatef(bladeRotation*p, 0F, 1F, 0F);
			GlStateManager.pushMatrix();
			GL11.glTranslatef(1f/16, 0, 0);
			GL11.glRotatef(180f, 0F, 1F, 0F);
			int rails = Math.round(straightLength/(8f/16));
			float scale = straightLength/(rails*8f/16);
			GL11.glScalef(1, 1, scale);
			for(int i = 0; i < rails; i++){
				renderModel(rail750SwitchFiller_l);
				GL11.glTranslatef(0, 0, 8f/16);
			}
			GlStateManager.popMatrix();
			GL11.glTranslatef(0, 0, -straightPivot+height);
			GL11.glScalef(1, 1, bladeScale);
			renderModel(rail750SwitchBlade_sl);
			GlStateManager.popMatrix();
			renderBladeCurvedLeft(g, gap, curvePivot, bladeRotation, p, height, bladeScale, angleCurve, lengthCurve, initialAngle, curveRadius);
		}
		GlStateManager.pushMatrix();
		GL11.glTranslated(1f/16-2.0f/16*p, 0, pointerHeight);
		renderModel(pointerLinkBar);
		GlStateManager.popMatrix();
		GlStateManager.popMatrix();
		GlStateManager.enableLighting();
	}

	public static void renderBladeCurvedRight(float g, float gap, float pivot, float bladeRotation, float p, float height, float bladeScale,
											  float angleCurve, float lengthCurve, float initialAngle, float curveRadius){
		GlStateManager.pushMatrix();
		GL11.glTranslatef(-g/2f+3f/16, 0, gap+pivot);
		GL11.glRotatef(bladeRotation*p, 0F, 1F, 0F);
		GL11.glTranslatef(g-3f/16, 0, -pivot+height);
		GlStateManager.pushMatrix();
		GL11.glScalef(1, 1, bladeScale);
		renderModel(rail750SwitchBlade_cr);
		GlStateManager.popMatrix();
		GL11.glTranslatef(-0.057f, 0, 1.436f*bladeScale);
		float transverse, axial, azimuth;
		float deg = (float) Math.toDegrees(angleCurve);
		int rails = Math.round(lengthCurve/(8f/16));
		float scale = lengthCurve/(rails*8f/16);
		GL11.glRotatef(-initialAngle*0.65f, 0F, 1F, 0F);
		for(int i = 0; i < rails; i++){
			transverse = -curveRadius+curveRadius*(float) (Math.cos(i*angleCurve/rails));
			axial = curveRadius*(float) Math.sin(i*angleCurve/rails);
			azimuth = (i+0.5f)*deg/rails;
			GlStateManager.pushMatrix();
			GL11.glTranslatef(transverse, 0, axial);
			GL11.glRotatef(-azimuth, 0F, 1F, 0F);
			GL11.glScalef(1f, 1f, scale);
			renderModel(rail750SwitchFiller_r);
			GlStateManager.popMatrix();
		}
		GlStateManager.popMatrix();
	}

	public static void renderBladeCurvedLeft(float g, float gap, float pivot, float bladeRotation, float p, float height, float bladeScale,
											 float angleCurve, float lengthCurve, float initialAngle, float curveRadius){
		GlStateManager.pushMatrix();
		GL11.glTranslatef(g/2f-3f/16, 0, gap+pivot);
		GL11.glRotatef(bladeRotation*(p-1f), 0F, 1F, 0F);
		GL11.glTranslatef(-g+3f/16, 0, -pivot+height);
		GlStateManager.pushMatrix();
		GL11.glScalef(1, 1, bladeScale);
		renderModel(rail750SwitchBlade_cl);
		GlStateManager.popMatrix();
		GL11.glTranslatef(0.057f, 0, 1.436f*bladeScale);
		float transverse, axial, azimuth;
		float deg = (float) Math.toDegrees(angleCurve);
		int rails = Math.round(lengthCurve/(8f/16));
		float scale = lengthCurve/(rails*8f/16);
		GL11.glRotatef(initialAngle*0.65f, 0F, 1F, 0F);
		for(int i = 0; i < rails; i++){
			transverse = curveRadius-curveRadius*(float) (Math.cos(i*angleCurve/rails));
			axial = curveRadius*(float) Math.sin(i*angleCurve/rails);
			azimuth = (i+0.5f)*deg/rails;
			GlStateManager.pushMatrix();
			GL11.glTranslatef(transverse, 0, axial);
			GL11.glRotatef(azimuth, 0F, 1F, 0F);
			GL11.glScalef(1f, 1f, scale);
			renderModel(rail750SwitchFiller_l);
			GlStateManager.popMatrix();
		}
		GlStateManager.popMatrix();
	}
}