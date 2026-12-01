package net.railsofwar.row.track.client.tesr;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.model.IModelState;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.track.client.ModelsTrack;
import net.railsofwar.row.track.enumeration.EnumGauge;
import net.railsofwar.row.track.tileentity.TileTheodolite;
import net.railsofwar.row.track.util.UtilTrackTracer;
import org.lwjgl.opengl.GL11;

import java.util.List;

import static net.railsofwar.row.track.client.util.UtilModelTRSR.stateT;
import static net.railsofwar.row.track.client.util.UtilModelTRSR.tern;

public class RenderTheodoliteBase extends TileEntitySpecialRenderer<TileTheodolite>{

	private IBakedModel getBakedModel(IModelState state){
		return ModelsTrack.trackGag.bake(state, DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
	}

	@Override
	public void render(TileTheodolite tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha){
		GlStateManager.pushAttrib();
		GlStateManager.pushMatrix();
		//GlStateManager.enableBlend();
		//GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_CONSTANT_ALPHA);
		GlStateManager.translate(x, y, z);
		GlStateManager.disableRescaleNormal();
		renderGags(tile);
		//GlStateManager.disableBlend();
		GlStateManager.popMatrix();
		GlStateManager.popAttrib();
	}

	private void renderGags(TileTheodolite tile){
		List<BlockPos> locations = UtilTrackTracer.traceTrack(tile.shape, tile.scalarA, EnumGauge.G750, EnumDirectionSWNE.SOUTH);

		GlStateManager.pushMatrix();

		GlStateManager.translate(.5, 0, .5);

		RenderHelper.disableStandardItemLighting();
		this.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		if(Minecraft.isAmbientOcclusionEnabled()){
			GlStateManager.shadeModel(GL11.GL_SMOOTH);
		}else{
			GlStateManager.shadeModel(GL11.GL_FLAT);
		}

		World world = tile.getWorld();
		GlStateManager.translate(-tile.getPos().getX(), -tile.getPos().getY(), -tile.getPos().getZ());

		Tessellator tessellator = Tessellator.getInstance();
		tessellator.getBuffer().begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);

		for(BlockPos b : locations){
			Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelRenderer().renderModel(
					world,
					getBakedModel(stateT(tern(b.getX(), b.getY(), b.getZ()))),
					world.getBlockState(tile.getPos()),
					tile.getPos(),
					Tessellator.getInstance().getBuffer(), false);
		}
		tessellator.draw();
		RenderHelper.enableStandardItemLighting();
		GlStateManager.popMatrix();
	}
}
