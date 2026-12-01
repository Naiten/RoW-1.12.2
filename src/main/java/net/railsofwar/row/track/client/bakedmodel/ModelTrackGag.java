package net.railsofwar.row.track.client.bakedmodel;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.MultiModel;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.block.BlockTrackBase;
import net.railsofwar.row.track.block.BlockTrackGag;
import net.railsofwar.row.track.block.BlockTrackSWNE;
import net.railsofwar.row.track.client.ModelsTrack;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.enumeration.EnumTrackState;
import net.railsofwar.row.track.util.PieceProperty;
import net.railsofwar.row.track.util.TrackGeometry;
import net.railsofwar.row.track.util.TrackModelPart;
import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.railsofwar.row.common.math.RotationHelper.rotateByDir;
import static net.railsofwar.row.track.client.util.UtilModelTRSR.*;
import static net.railsofwar.row.track.client.util.UtilModelTRSR.rotY;
import static net.railsofwar.row.track.client.util.UtilTrackRender.*;
import static net.railsofwar.row.track.client.util.UtilTrackRender.spacerRailLeft;

@SideOnly(Side.CLIENT)
public class ModelTrackGag implements IBakedModel {

    public static final ModelResourceLocation modelResourceLocation = new ModelResourceLocation("row:blockTrackGag");

    @Override
    public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
        if (state == null) return Collections.emptyList();
        if (false || side != null) return Collections.emptyList();
//        System.out.println("WOLOLO");
//        assert IExtendedBlockState.class.isAssignableFrom(state.getClass());
        IExtendedBlockState extendedState = (IExtendedBlockState) state;
        TrackModelPart part = extendedState.getValue(BlockTrackGag.part);
        if (part != null) {
            EnumDirectionSWNE direction = part.direction;
            Map<String, Pair<IModel, IModelState>> map = new HashMap<>();
//            if(part.spacer != 0){
//                spacerRailLeft(map, EnumRailway.RW500REGULAR, part.spacer);
//                spacerRailRight(map, EnumRailway.RW500REGULAR, part.spacer);
//            }
            for (Pair<PieceProperty, Integer> p : part.getSleepers())
                sleeper(map, stateTSR(
                        tern(p.getLeft().getPX(), p.getLeft().getPY(), p.getLeft().getPZ()),
                        tern(p.getLeft().getSX(), p.getLeft().getSY(), p.getLeft().getSZ()),
                        rotAPR(p.getLeft().getAzimuth(), p.getLeft().getPitch(), p.getLeft().getRoll())), p.getRight());
/*            for(int i = 0; i < part.getRailsLeft().size(); i++){
                PieceProperty r = part.getRailsLeft().get(i);
                if(i < part.getRailsLeft().size())
                    rail8vxLeft(map,
                            stateTRS(tern(r.getPX(), r.getPY(), r.getPZ()),
                                    rotAPR(r.getAzimuth(), r.getPitch(), r.getRoll()),
                                    tern(r.getSX(), r.getSY(), r.getSZ())));
//                if(i == 0 || i == part.getRailsLeft().size())
//                    railButt(map,
//                            stateTR(tern(r.getPX(), r.getPY(), r.getPZ()),
//                                    rotAPR(r.getAzimuth(), r.getPitch(), r.getRoll())));
            }*/
            for(int i = 0; i < part.getRailsRight().size(); i++){
                PieceProperty r = part.getRailsRight().get(i);
                if(i < part.getRailsRight().size())
                    rail8vxRight(map,
                            stateTRS(tern(r.getPX(), r.getPY(), r.getPZ()),
                                    rotAPR(r.getAzimuth(), r.getPitch(), r.getRoll()),
                                    tern(r.getSX(), r.getSY(), r.getSZ())));
//                if(i == 0 || i == part.getRailsRight().size())
//                    railButt(map,
//                            stateTR(tern(r.getPX(), r.getPY(), r.getPZ()),
//                                    rotAPR(r.getAzimuth(), r.getPitch(), r.getRoll())));
            }
            if (!map.isEmpty()) {
                IModelState modelStateBase = stateT(tern(0.5F, .001f, 0.5F));
                IBakedModel modelBaked = (new MultiModel(null, null, null, map)).bake(modelStateBase, DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
                return modelBaked.getQuads(null, null, rand);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public boolean isAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return false;
    }

    @Override
    public boolean isBuiltInRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleTexture() {
        return Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(ModelsTrack.TLTrackDamageSprite);
    }

    @Override
    public ItemOverrideList getOverrides() {
        return null;
    }
}
