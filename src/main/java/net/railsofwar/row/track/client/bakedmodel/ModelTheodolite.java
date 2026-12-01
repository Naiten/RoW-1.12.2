package net.railsofwar.row.track.client.bakedmodel;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.model.IModelState;
import net.railsofwar.row.track.client.ModelsTrack;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

import static net.railsofwar.row.track.client.util.UtilModelTRSR.stateT;
import static net.railsofwar.row.track.client.util.UtilModelTRSR.tern;

public class ModelTheodolite implements IBakedModel{

	public static final ModelResourceLocation modelResourceLocation = new ModelResourceLocation("row:blockTheodoliteTop");

	public ModelTheodolite(){
		super();
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable IBlockState blockState, @Nullable EnumFacing side, long random){
		if(side != null) return Collections.emptyList();
		IModelState modelStateBase = stateT(tern(0.5F, -1F, 0.5F));
		IBakedModel modelBaked = ModelsTrack.theodolite.bake(modelStateBase, DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
		return modelBaked.getQuads(null, null, random);
	}

	@Override
	public TextureAtlasSprite getParticleTexture(){
		return null; //defaultModel.getParticleTexture();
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