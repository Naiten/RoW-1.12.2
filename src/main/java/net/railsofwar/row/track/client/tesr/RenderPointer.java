package net.railsofwar.row.track.client.tesr;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.math.BlockPos;
import net.railsofwar.row.common.client.util.UtilModels;
import net.railsofwar.row.common.math.RotationHelper;
import net.railsofwar.row.track.block.BlockTrackSWNE;
import net.railsofwar.row.track.tileentity.TilePointer;
import net.railsofwar.row.track.tileentity.TileTrackSWNE;
import org.lwjgl.opengl.GL11;

import static net.railsofwar.row.track.client.ModelsTrack.*;

public class RenderPointer extends TileEntitySpecialRenderer<TilePointer>{

	@Override
	public void render(TilePointer tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha){
		BlockPos pos = tile.getPos();
		int[] d = RotationHelper.rotateByDir((int) tile.offset, 2, tile.direction);
		pos = pos.add(d[0], 0, d[1]);
		float progress = 0.5F;
		boolean activated = false;
		float offset = tile.offset-((int) tile.offset);
		boolean inverse = false;
		offset -= 0.5*Math.signum(tile.offset);
		if(tile.attached && tile.getWorld().getBlockState(pos).getBlock() instanceof BlockTrackSWNE){
			TileTrackSWNE track = (TileTrackSWNE) tile.getWorld().getTileEntity(pos);
			if(track != null){
				progress = track.progress/20F;
				activated = track.activated;
				inverse = track.mirrored;
			}
		}
		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		GlStateManager.pushMatrix();
		GL11.glTranslated(x+.5F, y+0.5f/16, z+.5F);
		GL11.glRotatef(-tile.direction.getAzimuth()+90f, 0F, 1F, 0F);
		GL11.glTranslated(0, 0, -offset);
		doRender(tile.mirrored, tile.attached, activated, progress, (tile.right?-1f:1f), inverse);
		GlStateManager.popMatrix();
	}

	private void doRender(boolean mirrored, boolean attached, boolean activated, float progress, float mult, boolean flag){
		float lever = -65F+130*progress;
		float fork = activated ? (lever < 25 ? -20 : -20+(lever-25F)) : (lever > -25 ? 20 : (lever+45F));
		float lamp = -90F*progress +(flag ? 90f : 0f);
		lever *= mult;
		fork *= mult;
		float h = 4.5F*(float) (Math.cos(Math.toRadians(fork))-0.9397F);
		float link = (float) Math.toDegrees(Math.atan2(h, 32F));
		GlStateManager.pushMatrix();
		GL11.glTranslatef(0F, 0, mirrored ? -4f/16 : 4f/16);
		if(attached) UtilModels.renderModel(pointerSleeperLong);
		else UtilModels.renderModel(pointerSleeperShort);
		GlStateManager.popMatrix();
		GlStateManager.pushMatrix();
		GL11.glTranslatef(-2f/16, 0, mirrored ? -4f/16 : 4f/16);
		if(mirrored) GL11.glRotatef(180F, 0F, 1F, 0F);
		UtilModels.renderModel(pointerBase);
		GlStateManager.popMatrix();
		GlStateManager.pushMatrix();
		GL11.glTranslatef(-2f/16, 0, mirrored ? -7f/16 : 7f/16);
		GL11.glRotatef(lamp, 0F, 1F, 0F);
		UtilModels.renderModel(pointerLamp);
		GlStateManager.popMatrix();
		GlStateManager.pushMatrix();
		GL11.glTranslatef(-2f/16, 5f/16, mirrored ? -0.0f/16 : 0.0f/16);
		GlStateManager.pushMatrix();
		GL11.glRotatef(lever, 0F, 0F, 1F);
		UtilModels.renderModel(pointerLever);
		GlStateManager.popMatrix();
		GL11.glRotatef(fork, 0F, 0F, 1F);
		UtilModels.renderModel(pointerFork);
		GL11.glTranslatef(0f/16, -4.5f/16, -0f/16);
		GL11.glRotatef(-fork, 0F, 0F, 1F);
		GL11.glRotatef(link, 0F, 0F, 1F);
		if(attached) UtilModels.renderModel(pointerLink);
		GlStateManager.popMatrix();
	}
}
