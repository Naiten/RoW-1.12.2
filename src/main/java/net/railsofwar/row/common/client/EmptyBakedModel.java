package net.railsofwar.row.common.client;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class EmptyBakedModel implements IBakedModel{
	public static final ModelResourceLocation mrl = new ModelResourceLocation("row:empty");

	public EmptyBakedModel(){
		super();
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable IBlockState blockState, @Nullable EnumFacing side, long random){
		return Collections.emptyList();
	}

	@Override
	public TextureAtlasSprite getParticleTexture(){
		return null;
	}

	@Override
	public boolean isAmbientOcclusion(){
		return false;
	}

	@Override
	public boolean isGui3d(){
		return false;
	}

	@Override
	public boolean isBuiltInRenderer(){
		return false;
	}

	@Override
	public ItemCameraTransforms getItemCameraTransforms(){
		return null;
	}

	@Override
	public ItemOverrideList getOverrides(){
		return null;
	}
}
