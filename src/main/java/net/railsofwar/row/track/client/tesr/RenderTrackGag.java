package net.railsofwar.row.track.client.tesr;

import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.railsofwar.row.common.Config;
import net.railsofwar.row.track.tileentity.TileTrackGag;

public class RenderTrackGag extends TileEntitySpecialRenderer<TileTrackGag>{
	@Override
	public void render(TileTrackGag tile, double dx, double dy, double dz, float partialTicks, int destroyStage, float alpha){
		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		if(Config.renderTrackBoxes)
			RenderTrack.renderTrackBox(dx, dy, dz, 0xFFFFFFFF);
	}
}