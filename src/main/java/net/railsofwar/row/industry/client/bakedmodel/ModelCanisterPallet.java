package net.railsofwar.row.industry.client.bakedmodel;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.model.IModelState;
import net.railsofwar.row.industry.client.ModelsIndustry;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

import static net.railsofwar.row.common.client.util.UtilModels.bakeModel;
import static net.railsofwar.row.track.client.util.UtilModelTRSR.stateT;
import static net.railsofwar.row.track.client.util.UtilModelTRSR.tern;

public class ModelCanisterPallet implements IBakedModel{

	public static final ModelResourceLocation modelResourceLocation = new ModelResourceLocation("row:blockCanister");

	public ModelCanisterPallet(){
		super();
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable IBlockState blockState, @Nullable EnumFacing side, long random){
		if(side != null) return Collections.emptyList();
		IModelState modelStateBase = stateT(tern(0.5F, 0F, 0.5F));
		IBakedModel modelBaked = bakeModel(ModelsIndustry.canister, modelStateBase);
		return modelBaked.getQuads(null, null, random);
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