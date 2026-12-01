package net.railsofwar.row.track.util;

import net.minecraft.block.Block;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.common.math.RotationHelper;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.client.ParticleTrackPlace;
import net.railsofwar.row.track.enumeration.EnumDiagonal;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import org.apache.commons.lang3.tuple.Triple;

import java.util.ArrayList;
import java.util.Random;

import static net.railsofwar.row.track.util.UtilTrackGeometry.getSwitchCircularHeight;

public class UtilTrackStructure{
	private final static float R45 = (float) Math.toRadians(45F);

	public static boolean checkStructure(ArrayList<Triple<BlockPos, Block, Boolean>> structure, World world, BlockPos anchor, EnumDirectionSWNE dir){
		for(Triple<BlockPos, Block, Boolean> triple : structure){
			BlockPos pos = RotationHelper.rotateByDir(triple.getLeft(), anchor, dir);
			if(!(world.isAirBlock(pos) || world.getBlockState(pos).getBlock().isReplaceable(world, pos)))
				return false;
			BlockPos posBase = pos.down();
			if(triple.getRight() && !world.getBlockState(pos.down()).getBlock().isSideSolid(world.getBlockState(posBase), world, pos.down(), EnumFacing.UP))
				return false;
		}
		return true;
	}

	@SideOnly(Side.CLIENT)
	public static boolean checkStructureAndMark(ArrayList<Triple<BlockPos, Block, Boolean>> structure, World world, BlockPos anchor, EnumDirectionSWNE dir){
		boolean ret = true;
		Random random = new Random();
		for(Triple<BlockPos, Block, Boolean> triple : structure){
			BlockPos pos = RotationHelper.rotateByDir(triple.getLeft(), anchor, dir);
			if(!(world.isAirBlock(pos) || world.getBlockState(pos).getBlock().isReplaceable(world, pos))){
				ret = false;
				float radius = 9f/16;
				for(int i = 0; i < 32; i++){
					ParticleTrackPlace fx = new ParticleTrackPlace(world,
							pos.getX()+0.5f+2f*(random.nextFloat()-.5f)*radius,
							pos.getY()+0.5f+2f*(random.nextFloat()-.5f)*radius,
							pos.getZ()+0.5f+2f*(random.nextFloat()-.5f)*radius,
							1.0F, 30F, ParticleTrackPlace.EnumParticleTrackColour.RED);
					FMLClientHandler.instance().getClient().effectRenderer.addEffect(fx);
				}
			}
			BlockPos posBase = pos.down();
			if(triple.getRight() && !world.getBlockState(pos.down()).getBlock().isSideSolid(world.getBlockState(posBase), world, pos.down(), EnumFacing.UP)){
				ret = false;
				float radius = 6f/16;
				for(int i = 0; i < 32; i++){
					ParticleTrackPlace fx = new ParticleTrackPlace(world,
							posBase.getX()+0.5f+2f*(random.nextFloat()-.5f)*radius,
							posBase.getY()+0.5f+2f*(random.nextFloat()-.5f)*radius,
							posBase.getZ()+0.5f+2f*(random.nextFloat()-.5f)*radius,
							1.0F, 30F, ParticleTrackPlace.EnumParticleTrackColour.ORANGE);
					FMLClientHandler.instance().getClient().effectRenderer.addEffect(fx);
				}
			}
		}
		return ret;
	}

	public static ArrayList<Triple<BlockPos, Block, Boolean>> getStructure(EnumTrackShape shape, EnumRailway railway, int scalarA, int scalarB, boolean mirrored){
		ArrayList<Triple<BlockPos, Block, Boolean>> list = new ArrayList<>();
		if(shape != EnumTrackShape.TURNTABLE)
			list.add(Triple.of(new BlockPos(0, 0, 0), RoWTracks.blockTrackSWNE, true));
		if(shape == EnumTrackShape.STRAIGHT){
			for(int i = 1; i < scalarA; i++) list.add(Triple.of(new BlockPos(0, 0, i), RoWTracks.blockTrackGag, true));
		}else if(shape == EnumTrackShape.DIAGONAL){
			for(int i = 0; i < scalarA; i++){
				list.add(Triple.of(new BlockPos(-i+1, 0, i), RoWTracks.blockTrackGag, true));
				if(i != 0) list.add(Triple.of(new BlockPos(-i, 0, i), RoWTracks.blockTrackGag, true));
				list.add(Triple.of(new BlockPos(-i-1, 0, i), RoWTracks.blockTrackGag, true));
			}
		}else if(shape == EnumTrackShape.SLOPE_STRAIGHT){
			float radius = UtilTrackGeometry.getSlopeRadius(scalarA/2f, scalarB/2f);
			for(int i = 1; i < scalarA; i++){
				float forward = i+.5f;
				float raise = radius-(float) Math.sqrt(radius*radius-forward*forward);
				if(forward > scalarA/2f){
					forward = scalarA-forward;
					raise = Math.abs(scalarB)-radius+(float) Math.sqrt(radius*radius-forward*forward);
				}
				list.add(Triple.of(new BlockPos(0, (int) (Math.signum(scalarB)*Math.floor(raise)), i), RoWTracks.blockTrackGag, true));
			}
		}else if(shape == EnumTrackShape.CIRCULAR || shape == EnumTrackShape.SWITCH_CIRCULAR){
			addArc(list, railway, scalarA, scalarB, mirrored);
			if(shape == EnumTrackShape.SWITCH_CIRCULAR){
				for(int i = 1; i < getSwitchCircularHeight(railway, scalarA+0.5f, EnumDiagonal.byOrdinal(scalarB).getRadian()); i++)
					list.add(Triple.of(new BlockPos(0, 0, i), RoWTracks.blockTrackGag, true));
			}
		}else if(shape == EnumTrackShape.SWITCH_WYE){
			addArc(list, railway, scalarA, scalarB, false);
			addArc(list, railway, scalarA, scalarB, true);
		}else if(shape == EnumTrackShape.DIAMOND_STRAIGHT || shape == EnumTrackShape.DIAMOND_DIAGONAL || shape == EnumTrackShape.DIAMOND_SHARP){
			list.add(Triple.of(new BlockPos(0, 0, 1), RoWTracks.blockTrackGag, true));
			list.add(Triple.of(new BlockPos(0, 0, -1), RoWTracks.blockTrackGag, true));
			list.add(Triple.of(new BlockPos(1, 0, 0), RoWTracks.blockTrackGag, true));
			list.add(Triple.of(new BlockPos(-1, 0, 0), RoWTracks.blockTrackGag, true));
			if(shape == EnumTrackShape.DIAMOND_DIAGONAL){
				list.add(Triple.of(new BlockPos(-1, 0, 1), RoWTracks.blockTrackGag, true));
				list.add(Triple.of(new BlockPos(1, 0, -1), RoWTracks.blockTrackGag, true));
				list.add(Triple.of(new BlockPos(-2, 0, 1), RoWTracks.blockTrackGag, true));
				list.add(Triple.of(new BlockPos(2, 0, -1), RoWTracks.blockTrackGag, true));
				list.add(Triple.of(new BlockPos(1, 0, 1), RoWTracks.blockTrackGag, true));
				list.add(Triple.of(new BlockPos(1, 0, 2), RoWTracks.blockTrackGag, true));
				list.add(Triple.of(new BlockPos(-1, 0, -1), RoWTracks.blockTrackGag, true));
				list.add(Triple.of(new BlockPos(-1, 0, -2), RoWTracks.blockTrackGag, true));
				list.add(Triple.of(new BlockPos(-1, 0, 1), RoWTracks.blockTrackGag, true));
				list.add(Triple.of(new BlockPos(1, 0, -1), RoWTracks.blockTrackGag, true));
			}else if(shape == EnumTrackShape.DIAMOND_SHARP){
				list.add(Triple.of(new BlockPos(0, 0, 2), RoWTracks.blockTrackGag, true));
				list.add(Triple.of(new BlockPos(0, 0, -2), RoWTracks.blockTrackGag, true));
				int i = mirrored ? 1 : -1;
				list.add(Triple.of(new BlockPos(i, 0, 1), RoWTracks.blockTrackGag, true));
				list.add(Triple.of(new BlockPos(-i, 0, -1), RoWTracks.blockTrackGag, true));
				if(!mirrored){
					list.add(Triple.of(new BlockPos(2*i, 0, 1), RoWTracks.blockTrackGag, true));
					list.add(Triple.of(new BlockPos(-2*i, 0, -1), RoWTracks.blockTrackGag, true));
				}else{
					list.add(Triple.of(new BlockPos(i, 0, 2), RoWTracks.blockTrackGag, true));
					list.add(Triple.of(new BlockPos(-i, 0, -2), RoWTracks.blockTrackGag, true));
				}
			}
		}else if(shape == EnumTrackShape.TURNTABLE){
			list.add(Triple.of(new BlockPos(0, 0, 0), RoWTracks.blockTurntable, true));
			for(int i = -1; i <= 1; i++){
				for(int j = -1; j <= 1; j++){
					if(!(i == 0 && j == 0))
						list.add(Triple.of(new BlockPos(i, 0, j), RoWTracks.blockTrackGag, true));
				}
			}

		}
		return list;
	}

	public static void addArc(ArrayList<Triple<BlockPos, Block, Boolean>> list, EnumRailway railway, int scalarA, int scalarB, boolean mirrored){
		float radian = EnumDiagonal.byOrdinal(scalarB).getRadian();
		float r = UtilTrackGeometry.getCircularRadius(scalarA+0.5F, radian);
		int H = UtilTrackGeometry.getCircularHeight(scalarA+0.5F, radian);
		float h = UtilTrackGeometry.getCircularGap(scalarA+0.5F, radian);
		list.add(Triple.of(new BlockPos(scalarA*(mirrored ? 1 : -1), 0, H-1), RoWTracks.blockTrackGag, true));
		float l = UtilTrackGeometry.getCircularArc(scalarA+0.5F, radian);
		float n = 5*(int) Math.ceil(l);
		float g = railway.getGauge().getWidth()/2F+2f/16;
		float g2 = railway.getGauge().getWidth()/4F+2f/16;
//		float g = railway.getSleeperWidth()/16f/2f;
		BlockPos prevPos1 = new BlockPos(0, 0, 0);
		BlockPos prevPos2 = new BlockPos(0, 0, 0);
        BlockPos prevPos3 = new BlockPos(0, 0, 0);
        BlockPos prevPos4 = new BlockPos(0, 0, 0);
        BlockPos prevPos5 = new BlockPos(0, 0, 0);
		BlockPos fitting = new BlockPos((scalarA+(mirrored ? 1 : 0))*(mirrored ? 1 : -1), 0, H-1+(mirrored ? 0 : 1));
		for(int i = 1; i < n; i++){
			float a = radian*i/n;
			int x1 = (int) Math.floor(0.5F+r-(r+g)*Math.cos(a))*(mirrored ? 1 : -1);
			int z1 = (int) Math.floor(h+(r+g)*Math.sin(a));
			int x2 = (int) Math.floor(0.5F+r-(r-g)*Math.cos(a))*(mirrored ? 1 : -1);
			int z2 = (int) Math.floor(h+(r-g)*Math.sin(a));
            int x3 = (int) Math.floor(0.5F + r - r * Math.cos(a)) * (mirrored ? 1 : -1);
            int z3 = (int) Math.floor(h + r * Math.sin(a));
			int x4 = (int) Math.floor(0.5F+r-(r+g2)*Math.cos(a))*(mirrored ? 1 : -1);
			int z4 = (int) Math.floor(h+(r+g2)*Math.sin(a));
			int x5 = (int) Math.floor(0.5F+r-(r-g2)*Math.cos(a))*(mirrored ? 1 : -1);
			int z5 = (int) Math.floor(h+(r-g2)*Math.sin(a));
			BlockPos pos1 = new BlockPos(x1, 0, z1);
			BlockPos pos2 = new BlockPos(x2, 0, z2);
            BlockPos pos3 = new BlockPos(x3, 0, z3);
            BlockPos pos4 = new BlockPos(x4, 0, z4);
            BlockPos pos5 = new BlockPos(x5, 0, z5);
			if(!pos1.equals(prevPos1) && !pos1.equals(fitting)){
				list.add(Triple.of(pos1, RoWTracks.blockTrackGag, true));
				prevPos1 = pos1;
			}
			if(!pos2.equals(prevPos2) && !pos2.equals(fitting)){
				list.add(Triple.of(pos2, RoWTracks.blockTrackGag, true));
				prevPos2 = pos2;
			}
            if (!pos3.equals(prevPos3) && !pos3.equals(fitting)) {
                list.add(Triple.of(pos3, RoWTracks.blockTrackGag, true));
                prevPos3 = pos3;
            }
            if (!pos4.equals(prevPos4) && !pos4.equals(fitting)) {
                list.add(Triple.of(pos4, RoWTracks.blockTrackGag, true));
                prevPos4 = pos4;
            }
            if (!pos5.equals(prevPos5) && !pos5.equals(fitting)) {
                list.add(Triple.of(pos5, RoWTracks.blockTrackGag, true));
                prevPos5 = pos5;
            }
		}
	}
}
