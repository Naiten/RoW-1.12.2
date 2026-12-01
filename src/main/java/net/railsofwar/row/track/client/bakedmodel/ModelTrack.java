package net.railsofwar.row.track.client.bakedmodel;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.MultiModel;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.track.block.BlockTrackBase;
import net.railsofwar.row.track.block.BlockTrackGag;
import net.railsofwar.row.track.block.BlockTrackSWNE;
import net.railsofwar.row.track.client.ModelsTrack;
import net.railsofwar.row.track.enumeration.EnumDiagonal;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.enumeration.EnumTrackState;
import net.railsofwar.row.track.util.PieceProperty;
import net.railsofwar.row.track.util.TrackGeometry;
import net.railsofwar.row.track.util.TrackModelPart;
import net.railsofwar.row.track.util.UtilTrackGeometry;
import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nullable;
import java.util.*;

import static net.railsofwar.row.track.client.util.UtilModelTRSR.*;
import static net.railsofwar.row.track.client.util.UtilTrackRender.*;
import static net.railsofwar.row.track.util.UtilTrackGeometry.*;

public class ModelTrack implements IBakedModel{

	public static final ModelResourceLocation modelResourceLocation = new ModelResourceLocation("row:blockTrack");

	public ModelTrack(){
		super();
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable IBlockState blockState, @Nullable EnumFacing side, long rand){

//		if(true) return Collections.emptyList();
		if(blockState == null) return Collections.emptyList();
		if(side != null) return Collections.emptyList();
		assert IExtendedBlockState.class.isAssignableFrom(blockState.getClass());
		IExtendedBlockState extendedBlockState = (IExtendedBlockState) blockState;
		EnumTrackShape shape = extendedBlockState.getValue(BlockTrackBase.shape);
		int scalarA = extendedBlockState.getValue(BlockTrackBase.scalarA);
		int scalarB = extendedBlockState.getValue(BlockTrackBase.scalarB);
		boolean mirrored = extendedBlockState.getValue(BlockTrackBase.mirrored);
		EnumRailway railway = extendedBlockState.getValue(BlockTrackBase.railway);
		EnumTrackState trackState = extendedBlockState.getValue(BlockTrackBase.trackState);
		int seed = extendedBlockState.getValue(BlockTrackBase.seed);
		EnumDirectionSWNE direction = EnumDirectionSWNE.SOUTH;
		if(extendedBlockState.getBlock() instanceof BlockTrackSWNE)
			direction = extendedBlockState.getValue(BlockTrackSWNE.direction);
		TrackGeometry geometry = new TrackGeometry(railway, shape, scalarA, scalarB, mirrored, seed);

		TrackModelPart part = extendedBlockState.getValue(BlockTrackBase.part);
		if (part != null) {
			Map<String, Pair<IModel, IModelState>> map = new HashMap<>();

			for (Pair<PieceProperty, Integer> p : part.getSleepers())
				sleeper(map, stateTSR(
						tern(p.getLeft().getPX(), p.getLeft().getPY(), p.getLeft().getPZ()),
						tern(p.getLeft().getSX(), p.getLeft().getSY(), p.getLeft().getSZ()),
						rotAPR(p.getLeft().getAzimuth(), p.getLeft().getPitch(), p.getLeft().getRoll())), p.getRight());
//			for(int i = 0; i < part.getRailsLeft().size(); i++){
//				PieceProperty r = part.getRailsLeft().get(i);
//				if(i < part.getRailsLeft().size())
//					rail8vxLeft(map,
//							stateTRS(tern(r.getPX(), r.getPY(), r.getPZ()),
//									rotAPR(r.getAzimuth(), r.getPitch(), r.getRoll()),
//									tern(r.getSX(), r.getSY(), r.getSZ())));
//				if(i == 0 || i == part.getRailsLeft().size())
//					railButt(map,
//							stateTR(tern(r.getPX(), r.getPY(), r.getPZ()),
//									rotAPR(r.getAzimuth(), r.getPitch(), r.getRoll())));
//			}
			//spacerRailLeft(map, geometry.getRailway(), geometry.getSpacer());
			for(int i = 0; i < part.getRailsRight().size(); i++){
				PieceProperty r = part.getRailsRight().get(i);
				if(i < part.getRailsRight().size())
					rail8vxRight(map,
							stateTRS(tern(r.getPX(), r.getPY(), r.getPZ()),
									rotAPR(r.getAzimuth(), r.getPitch(), r.getRoll()),
									tern(r.getSX(), r.getSY(), r.getSZ())));
				if(i == 0 || i == part.getRailsRight().size())
					railButt(map,
							stateTR(tern(r.getPX(), r.getPY(), r.getPZ()),
									rotAPR(r.getAzimuth(), r.getPitch(), r.getRoll())));
			}
			spacerRailRight(map, geometry.getRailway(), geometry.getSpacer());
			if (!map.isEmpty()) {
				IModelState modelStateBase = stateT(tern(0.5F, .001f, 0.5F));
				IBakedModel modelBaked = (new MultiModel(null, null, null, map)).bake(modelStateBase, DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
				return modelBaked.getQuads(null, null, rand);
			}
		}
		if(true || trackState == null) return Collections.emptyList();
		switch(trackState){
			case MARKUP:
				return processGeometry(geometry, direction, rand, seed, true, false, false, false, false);
			case SLEEPERS:
				return processGeometry(geometry, direction, rand, seed, false, true, false, false, false);
			case RAILS:
				return processGeometry(geometry, direction, rand, seed, false, true, true, true, false);
			case WORKING:
				return processGeometry(geometry, direction, rand, seed, false, true, true, true, true);
			default:
				return Collections.emptyList();
		}
	}

	private List<BakedQuad> processGeometry(TrackGeometry geometry, EnumDirectionSWNE direction,
											long random, int seed, boolean drawMarkup, boolean drawSleepers,
											boolean drawRailLeft, boolean drawRailRight, boolean drawSpikes){
		Map<String, Pair<IModel, IModelState>> map = new HashMap<>();
		if(drawMarkup){
			//marker(map, stateR(rotY(0F)));
			//marker(map, stateTR(tern(0F, 0F, 8F), rotY(180F))); //TODO pass marker positions with geometry
		}
		if(drawSleepers)
			for(Pair<PieceProperty, Integer> p : geometry.getSleepers())
				sleeper(map, stateTSR(
						tern(p.getLeft().getPX(), p.getLeft().getPY(), p.getLeft().getPZ()),
						tern(p.getLeft().getSX(), p.getLeft().getSY(), p.getLeft().getSZ()),
						rotAPR(p.getLeft().getAzimuth(), p.getLeft().getPitch(), p.getLeft().getRoll())), p.getRight());
		if(drawRailLeft){
			for(int i = 0; i < geometry.getRails().getLeft().size(); i++){
				PieceProperty r = geometry.getRails().getLeft().get(i);
				if(i < geometry.getRails().getLeft().size()-1)
					rail8vxLeft(map,
							stateTRS(tern(r.getPX(), r.getPY(), r.getPZ()),
									rotAPR(r.getAzimuth(), r.getPitch(), r.getRoll()),
									tern(r.getSX(), r.getSY(), r.getSZ())));
				if(i == 0 || i == geometry.getRails().getLeft().size()-1)
					railButt(map,
							stateTR(tern(r.getPX(), r.getPY(), r.getPZ()),
									rotAPR(r.getAzimuth(), r.getPitch(), r.getRoll())));
			}
			spacerRailLeft(map, geometry.getRailway(), geometry.getSpacer());
		}
		if(drawRailRight){
			for(int i = 0; i < geometry.getRails().getRight().size(); i++){
				PieceProperty r = geometry.getRails().getRight().get(i);
				if(i < geometry.getRails().getRight().size()-1)
					rail8vxRight(map,
							stateTRS(tern(r.getPX(), r.getPY(), r.getPZ()),
									rotAPR(r.getAzimuth(), r.getPitch(), r.getRoll()),
									tern(r.getSX(), r.getSY(), r.getSZ())));
				if(i == 0 || i == geometry.getRails().getRight().size()-1)
					railButt(map,
							stateTR(tern(r.getPX(), r.getPY(), r.getPZ()),
									rotAPR(r.getAzimuth(), r.getPitch(), r.getRoll())));
			}
			spacerRailRight(map, geometry.getRailway(), geometry.getSpacer());
		}
		if(drawSpikes){
			for(PieceProperty l : geometry.getSpikes())
				spikesPair(map, stateTR(
						tern(l.getPX(), l.getPY(), l.getPZ()),
						rotAPR(l.getAzimuth(), l.getPitch(), l.getRoll())));
		}
		if(geometry.getShape() == EnumTrackShape.SWITCH_CIRCULAR){
			float radian = EnumDiagonal.byOrdinal(geometry.getScalarB()).getRadian();
			float H = getSwitchCircularHeight(geometry.getRailway(), geometry.getScalarA()+0.5f, radian);
			float h = getSwitchCrossRailHeight2(geometry.getRailway(), geometry.getScalarA()+0.5f, radian);
			float a = getSwitchCrossRailAngle(geometry.getRailway(), geometry.getScalarA()+0.5f, radian);
			float a2 = getSwitchCounterAngle(geometry.getRailway(), geometry.getScalarA()+0.5f, radian);
			float h2 = getSwitchBladeStraightPivot(geometry.getRailway(), geometry.getScalarA()+0.5f, radian);
			float h3 = getSwitchBladeCurvePivot(geometry.getRailway(), geometry.getScalarA()+0.5f, radian);
			float h4 = getSwitchCrossRailHeight3(geometry.getRailway(), geometry.getScalarA()+0.5f, radian);
			float g = (geometry.getRailway().getGauge().getWidth())/2f;
			float s = getCircularGap(geometry.getScalarA()+0.5f, radian);
			float r = getCircularRadius(geometry.getScalarA()+0.5f, radian);
			float f = (h4-h)/0.75f;
			float p = 1-0.105f*(r-15.363f)/15.363f;
			if(!geometry.isMirrored()){
				counterInLeft(map, stateT(tern(-g+1f/16, 0f, -0.5F+s+h3)));
				counterInRight(map, stateTR(tern(-g, 0f, -0.5F+s+h2), rotY((float) Math.toDegrees(a))));
				counterLeft(map, stateT(tern(g-2f/16, 0f, -0.5F+s+h3+1f/16)));
				counterRight(map, stateTR(tern((float) (-r+(r-g+2f/16)*Math.cos(a2)), 0f, (float) (-0.5F+s+(r-g+2f/16)*Math.sin(a2))),
						rotAPR((float) Math.toDegrees(a2), 0f, 0f)));
				frogRight(map, stateTS(tern(-g, 0.0001f, -0.5f+h+s), tern(0.75f, 1f, f)));
				plateRight(map, stateTS(tern(-g+3.5f/16, 0, h+s-2f/16), tern(p, 1, 1)));
			}else{
				counterInRight(map, stateT(tern(g-1f/16, 0f, -0.5F+s+h3)));
				counterInLeft(map, stateTR(tern(g, 0f, -0.5F+s+h2), rotY((float) -Math.toDegrees(a))));
				counterRight(map, stateT(tern(-g+2f/16, 0f, -0.5F+s+h3+1f/16)));
				counterLeft(map, stateTR(tern((float) (r-(r-g+2f/16)*Math.cos(a2)), 0f, (float) (-0.5F+s+(r-g+2f/16)*Math.sin(a2))),
						rotAPR((float) -Math.toDegrees(a2), 0f, 0f)));
				frogLeft(map, stateTS(tern(g, 0.0001f, -0.5f+h+s), tern(0.75f, 1f, f)));
				plateLeft(map, stateTS(tern(g-3.5f/16, 0, h+s-2f/16), tern(p, 1, 1)));
			}
			railButt(map, stateT(tern(g+1f/16, 0, -0.5f+H)));
			railButt(map, stateT(tern(-g-1f/16, 0, -0.5f+H)));
		}else if(geometry.getShape() == EnumTrackShape.SWITCH_WYE){
			float radian = EnumDiagonal.byOrdinal(geometry.getScalarB()).getRadian();
			float s = getCircularGap(geometry.getScalarA()+0.5f, ANGLE45);
			float r = getCircularRadius(geometry.getScalarA()+0.5f, ANGLE45);
			float g = (geometry.getRailway().getGauge().getWidth())/2f;
			float h1 = getSwitchWyeCrossRailHeight(geometry.getRailway(), geometry.getScalarA()+0.5f, ANGLE45);
			float h2 = getSwitchWyeCrossRailHeight2(geometry.getRailway(), geometry.getScalarA()+0.5f, ANGLE45);
			float h3 = getSwitchWyeBladePivot(geometry.getRailway(), geometry.getScalarA()+0.5f, ANGLE45);
			float a = getSwitchWyeCounterInAngle(geometry.getRailway(), geometry.getScalarA()+0.5f, ANGLE45);
			float a2 = getSwitchWyeCounterAngle(geometry.getRailway(), geometry.getScalarA()+0.5f, ANGLE45);
			float frogLength = h2 - h1;
			float frogWidth = getSwitchWyeFrogWidth(geometry.getRailway(), geometry.getScalarA()+0.5f, ANGLE45);
			float rc = (r-g+2.5f/16);
			float hp = getSwitchWyeBladePivot(geometry.getRailway(), geometry.getScalarA()+0.5f, ANGLE45)+12.8f/16*(float) Math.cos(a);
			float pw = getSwitchWyePlateWidth(geometry.getRailway(), geometry.getScalarA()+0.5f, ANGLE45);
			frogWye(map, stateTS(tern(0, 0.0001f, -0.5f+s+h1), tern(frogWidth/7.235f*16, 1f, frogLength/8f*16)));
			counterInRight(map, stateTR(tern(-0.5f/16, 0f, -0.5F+s+h3), rotY((float) Math.toDegrees(a)+2f)));
			counterInLeft(map, stateTR(tern(0.5f/16, 0f, -0.5F+s+h3), rotY(-(float) Math.toDegrees(a)-2f)));
			counterRight(map, stateTR(tern((float) (-r+rc*Math.cos(a2)), 0f, (float) (-0.5F+s+rc*Math.sin(a2))),
					rotAPR((float) Math.toDegrees(a2), 0f, 0f)));
			counterLeft(map, stateTR(tern((float) (r-rc*Math.cos(a2)), 0f, (float) (-0.5F+s+rc*Math.sin(a2))),
					rotAPR(-(float) Math.toDegrees(a2), 0f, 0f)));
			plateWye(map, stateTS(tern(0, 0, -0.5f+s+hp-0f/16), tern(pw, 1, 1)));
		}else if(geometry.getShape() == EnumTrackShape.DIAMOND_STRAIGHT){
			Random generator = UtilTrackGeometry.getGenerator(seed);
			put(map, ModelsTrack.diamondStraight, st());
			int sleepers = Math.round(3f*geometry.getRailway().getDensity()/1000F);
			float gap = 3f/sleepers;
			for(int i = 0; i < sleepers; i++){
				float sx = geometry.getRailway().getTolTransverse()*(generator.nextFloat()*2F-1);
				float sz = -1.5F+gap*(i+0.5F)+geometry.getRailway().getTolAxial()*(generator.nextFloat()*2F-1);
				float sa = 90f+geometry.getRailway().getTolAngular()*(generator.nextFloat()*2F-1);
				put(map, ModelsTrack.sleeper24vx, stateTR(tern(sx, 0f, sz), rotY(sa)));
			}
			sleepers = Math.round(12f/16*geometry.getRailway().getDensity()/1000F);
			gap = 12f/16f/sleepers;
			for(int i = 0; i < sleepers; i++){
				float sz = geometry.getRailway().getTolTransverse()*(generator.nextFloat()*2F-1);
				float sx = -1.5F+gap*(i+0.5F)+geometry.getRailway().getTolAxial()*(generator.nextFloat()*2F-1);
				float sa = geometry.getRailway().getTolAngular()*(generator.nextFloat()*2F-1);
				put(map, ModelsTrack.sleeper24vx, stateTR(tern(sx, 0f, sz), rotY(sa)));
			}
			for(int i = 0; i < sleepers; i++){
				float sz = geometry.getRailway().getTolTransverse()*(generator.nextFloat()*2F-1);
				float sx = -1.5F+gap*(i+0.5F)+geometry.getRailway().getTolAxial()*(generator.nextFloat()*2F-1);
				float sa = geometry.getRailway().getTolAngular()*(generator.nextFloat()*2F-1);
				put(map, ModelsTrack.sleeper24vx, stateTR(tern(-sx, 0f, sz), rotY(sa)));
			}
		}else if(geometry.getShape() == EnumTrackShape.DIAMOND_DIAGONAL){
			Random generator = UtilTrackGeometry.getGenerator(seed);
			put(map, ModelsTrack.diamondDiagonal, st());
			float length = 1.4142135f*3f;
			int sleepers = Math.round(length*geometry.getRailway().getDensity()/1000F);
			float gap = length/sleepers;
			float cosg = (float) Math.cos(Math.toRadians(45f));
			float sing = (float) Math.sin(Math.toRadians(45f));
			for(int i = 0; i < sleepers; i++){
				float trans = geometry.getRailway().getTolTransverse()*(generator.nextFloat()*2F-1);
				float axial = -1.4142135f*1.5f+gap*(i+0.5F)+geometry.getRailway().getTolAxial()*(generator.nextFloat()*2F-1);
				float sa = -45f+geometry.getRailway().getTolAngular()*(generator.nextFloat()*2F-1);
				put(map, ModelsTrack.sleeper24vx, stateTR(tern(trans*cosg-axial*sing, 0f, trans*sing+axial*cosg), rotY(sa)));
			}
			length = 1.4142135f*12f/16;
			sleepers = Math.round(length*geometry.getRailway().getDensity()/1000F);
			gap = length/sleepers;
			cosg = (float) Math.cos(Math.toRadians(135f));
			sing = (float) Math.sin(Math.toRadians(135f));
			for(int i = 0; i < sleepers; i++){
				float trans = geometry.getRailway().getTolTransverse()*(generator.nextFloat()*2F-1);
				float axial = -1.4142135f*1.5f+gap*(i+0.5F)+geometry.getRailway().getTolAxial()*(generator.nextFloat()*2F-1);
				float sa = 45f+geometry.getRailway().getTolAngular()*(generator.nextFloat()*2F-1);
				put(map, ModelsTrack.sleeper24vx, stateTR(tern(trans*cosg-axial*sing, 0f, trans*sing+axial*cosg), rotY(sa)));
			}
			for(int i = 0; i < sleepers; i++){
				float trans = geometry.getRailway().getTolTransverse()*(generator.nextFloat()*2F-1);
				float axial = 1.4142135f*1.5f-gap*(i+0.5F)+geometry.getRailway().getTolAxial()*(generator.nextFloat()*2F-1);
				float sa = 45f+geometry.getRailway().getTolAngular()*(generator.nextFloat()*2F-1);
				put(map, ModelsTrack.sleeper24vx, stateTR(tern(trans*cosg-axial*sing, 0f, trans*sing+axial*cosg), rotY(sa)));
			}
		}else if(geometry.getShape() == EnumTrackShape.DIAMOND_SHARP){
			Random generator = UtilTrackGeometry.getGenerator(seed);
			boolean m = geometry.isMirrored();
			float length = 2*28f/16;
			int sleepers = Math.round(length*geometry.getRailway().getDensity()/1000F);
			float gap = length/sleepers;
			float cosg = (float) Math.cos(Math.toRadians(22.5f*(m ? -1f : 1f)));
			float sing = (float) Math.sin(Math.toRadians(22.5f*(m ? -1f : 1f)));
			if(m) put(map, ModelsTrack.diamondSharpLeft, st());
			else put(map, ModelsTrack.diamondSharpRight, st());
			for(int i = 0; i < sleepers; i++){
				float trans = geometry.getRailway().getTolTransverse()*(generator.nextFloat()*2F-1);
				float axial = -0.5f*length+gap*(i+0.5F)+geometry.getRailway().getTolAxial()*(generator.nextFloat()*2F-1);
				float sa = (m ? -1f : 1f)*-67.5f+geometry.getRailway().getTolAngular()*(generator.nextFloat()*2F-1);
				int w = 26+4*Math.round(12f*Math.abs(axial)/length);
				sleeper(map, stateTR(tern(trans*cosg-axial*sing, 0f, trans*sing+axial*cosg), rotY(sa)), w);
			}
			put(map, ModelsTrack.sleeper24vx, stateTR(tern(geometry.getRailway().getTolTransverse()*(generator.nextFloat()*2F-1), 0f,
					37f/16+geometry.getRailway().getTolAxial()*(generator.nextFloat()*2F-1)),
					rotY(90f+geometry.getRailway().getTolAngular()*(generator.nextFloat()*2F-1))));
			put(map, ModelsTrack.sleeper24vx, stateTR(tern(geometry.getRailway().getTolTransverse()*(generator.nextFloat()*2F-1), 0f,
					-37f/16+geometry.getRailway().getTolAxial()*(generator.nextFloat()*2F-1)),
					rotY(90f+geometry.getRailway().getTolAngular()*(generator.nextFloat()*2F-1))));
		}else if(geometry.getShape() == EnumTrackShape.TURNTABLE){
			put(map, ModelsTrack.ttBase, st());
			put(map, ModelsTrack.ttRailsFixed, st());
		}
		if(!map.isEmpty()){
			IModelState modelStateBase = stateTR(tern(0.5F, .001f, 0.5F), rotY(direction.getAzimuth()));
			IBakedModel modelBaked = (new MultiModel(null, null, null, map)).bake(modelStateBase, DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
			return modelBaked.getQuads(null, null, random);
		}
		return Collections.EMPTY_LIST;
	}

	@Override
	public TextureAtlasSprite getParticleTexture(){
		return Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(ModelsTrack.TLTrackDamageSprite);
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