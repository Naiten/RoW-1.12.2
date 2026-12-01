package net.railsofwar.row.stock.core.roller;

import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockLiquid;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.common.math.RotationHelper;
import net.railsofwar.row.common.math.rota.IRotaAngles;
import net.railsofwar.row.common.math.rota.IRotaOrigin;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.block.BlockTrackBase;
import net.railsofwar.row.track.block.BlockTrackGag;
import net.railsofwar.row.track.enumeration.EnumDiagonal;
import net.railsofwar.row.track.enumeration.EnumRailContact;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.tileentity.TileTrackSWNE;
import net.railsofwar.row.track.tileentity.TileTurntable;
import net.railsofwar.row.track.util.UtilTrackGeometry;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;

import javax.vecmath.Vector3f;

import static java.lang.Math.abs;
import static net.railsofwar.row.common.math.UtilMath.*;
import static net.railsofwar.row.track.util.UtilTrackGeometry.ANGLE45;
import static net.railsofwar.row.track.util.UtilTrackGeometry.getRailway;

public class RollerAxle implements IRotaOrigin, IRotaAngles{
	public World world;
	public float posX;
	public float posY;
	public float posZ;
	public float azimuth;
	public float zenith;
	public float posXPrev;
	public float posYPrev;
	public float posZPrev;
	public float azimuthPrev;
	public float zenithPrev;
	public final float radius;
	public final float flangeRadius;
	private BlockPos pos;
	private BlockPos posPrev;
	private EnumTrackShape shape = EnumTrackShape.STRAIGHT;
	private EnumRailway railway = EnumRailway.RW750STAGGERED;
	private int scalarA = 8;
	private int scalarB = 0;
	private boolean mirrored = false;
	private EnumDirectionSWNE direction = EnumDirectionSWNE.SOUTH;
	private boolean isOnMainline = false;
	private boolean wasOverBlades = false;
	private boolean isOnTrack = false;
	private boolean directlyOnTrack = false;

	public RollerAxle(World world, float posX, float posY, float posZ, float radius, float flangeRadius, float azimuth, float zenith){
		this.world = world;
		this.posX = posX;
		this.posY = posY;
		this.posZ = posZ;
		this.azimuth = azimuth;
		this.zenith = zenith;
		this.posXPrev = posX;
		this.posYPrev = posY;
		this.posZPrev = posZ;
		this.azimuthPrev = azimuth;
		this.zenithPrev = zenith;
		this.zenith = zenith;
		this.radius = radius;
		this.flangeRadius = flangeRadius;
//		this.pos = new BlockPos(posX, posY, posZ);
	}

	public RollerAxle(World world, RotaVec pos, float radius, float flangeRadius, float azimuth, float zenith){
		this(world, pos.getX(), pos.getY(), pos.getZ(), radius, flangeRadius, azimuth, zenith);
	}

	public void onUpdate(){
		BlockPos b = new BlockPos(posX, posY, posZ);
		directlyOnTrack = true;
		if(world.getBlockState(b).getBlock() instanceof BlockAir || world.getBlockState(b).getBlock() instanceof BlockLiquid){
			directlyOnTrack = false;
			while(b.getY() > 0){
				b = new BlockPos(b.getX(), b.getY()-1, b.getZ());
				if(world.getBlockState(b).getBlock() instanceof BlockTrackBase || world.getBlockState(b).getBlock() instanceof BlockTrackGag)
					break;
			}
		}
		if(!(world.getBlockState(b).getBlock() instanceof BlockTrackBase || world.getBlockState(b).getBlock() instanceof BlockTrackGag))
			b = new BlockPos(posX, posY, posZ);
		if(world.getBlockState(b).getBlock() instanceof BlockTrackBase || world.getBlockState(b).getBlock() instanceof BlockTrackGag){
			posPrev = pos;
			pos = b;
			boolean isStale = posX == posXPrev && posY == posYPrev && posZ == posZPrev;
			Triple<Vector3f, Pair<Float, Float>, Boolean> triple = castToTrack(new Vector3f(posX, posY, posZ), azimuth, zenith, pos, posPrev, isOnMainline, isStale);
			setPosition(triple.getLeft());
			float angle = triple.getMiddle().getLeft();
			float deltaAngle = MathHelper.wrapDegrees(angle-azimuth);
			azimuth = (abs(deltaAngle) > 90F) ? MathHelper.wrapDegrees(angle-180F) : angle;
			zenith = triple.getMiddle().getRight();
			isOnMainline = triple.getRight();
			isOnTrack = true;
		}else isOnTrack = false;
	}

	private Triple<Vector3f, Pair<Float, Float>, Boolean> castToTrack(Vector3f pos, float az, float zn, BlockPos trackPos, BlockPos prevPos, boolean mainline, boolean stale){
		if(trackPos == null) return Triple.of(pos, Pair.of(az, zn), mainline);
		boolean forceInit = prevPos == null;
		if(world.getBlockState(trackPos).getBlock() instanceof BlockTrackGag){
			if(RoWTracks.getTrackManager(world).getPieceID(trackPos) == -1)
				return Triple.of(pos, Pair.of(az, zn), mainline);
			BlockPos origin = RoWTracks.getTrackManager(world).getPieceOrigin(trackPos);
			if(world.getBlockState(origin).getBlock() instanceof BlockTrackBase) trackPos = origin;
			else return Triple.of(pos, Pair.of(az, zn), mainline);
		}
		if(prevPos != null && world.getBlockState(prevPos).getBlock() instanceof BlockTrackGag){
			if(RoWTracks.getTrackManager(world).getPieceID(prevPos) == -1)
				return Triple.of(pos, Pair.of(az, zn), mainline);
			BlockPos origin2 = RoWTracks.getTrackManager(world).getPieceOrigin(prevPos);
			if(world.getBlockState(origin2).getBlock() instanceof BlockTrackBase) prevPos = origin2;
			else return Triple.of(pos, Pair.of(az, zn), mainline);
		}
		TileTrackSWNE track = (TileTrackSWNE) world.getTileEntity(trackPos);
		if(track != null){
			if(track.shape != null) shape = track.shape;
			if(track.railway != null) railway = track.railway;
			scalarA = track.scalarA;
			scalarB = track.scalarB;
			mirrored = track.mirrored;
			direction = track.direction;
//			if(!directlyOnTrack && shape != EnumTrackShape.SLOPE_STRAIGHT)
//				return Triple.of(pos, Pair.of(az, zn), mainline);
			if(shape == EnumTrackShape.STRAIGHT){
				return castPointStraight(pos, trackPos, false);
			}else if(shape == EnumTrackShape.DIAGONAL){
				return castPointDiagonal(pos, trackPos, false);
			}else if(shape == EnumTrackShape.CIRCULAR){
				return castPointCircular(pos, trackPos, scalarB, mirrored);
			}else if(shape == EnumTrackShape.SLOPE_STRAIGHT){
				return castPointSlopeStraight(pos, trackPos);
			}else if(shape == EnumTrackShape.SWITCH_CIRCULAR){
				EnumRailway railway = getRailway(world, trackPos);
				float radian = EnumDiagonal.byOrdinal(4).getRadian();
				float bladeHeight = UtilTrackGeometry.getSwitchPointerHeight(railway, scalarA+0.5f, radian)+1f/16;
				float[] d = new float[]{pos.x-(trackPos.getX()+0.5f), pos.z-(trackPos.getZ()+0.5f)};
				d = RotationHelper.rotateByDir(d[0], d[1], direction);
				float height = d[1]+0.5f;
				if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST) height = -d[1]+0.5f;
				boolean overBlade = height > bladeHeight;
				if(!trackPos.equals(prevPos)){
					wasOverBlades = overBlade;
					if(overBlade){
						float ds = abs(pos.z-(trackPos.getZ()+0.5F));
						if(direction == EnumDirectionSWNE.SOUTH || direction == EnumDirectionSWNE.NORTH)
							ds = abs(pos.x-(trackPos.getX()+0.5F));
						Triple<Vector3f, Pair<Float, Float>, Boolean> triple = castPointCircular(pos, trackPos, scalarB, mirrored);
						Vector3f v = triple.getLeft();
						float dc = (float) Math.sqrt((v.getX()-pos.x)*(v.getX()-pos.x)+(v.getZ()-pos.z)*(v.getZ()-pos.z));
						if(ds <= dc) return castPointStraight(pos, trackPos, false);
						return Triple.of(triple.getLeft(), triple.getMiddle(), false);
					}else return castPointStraight(pos, trackPos, false);
				}else{
					if(wasOverBlades != overBlade && overBlade){
						mainline = track.activated^track.mirrored;
					}else if(wasOverBlades != overBlade && !overBlade){
						track.activated = (!mainline)^(!track.mirrored);
						track.fast = true;
					}
					wasOverBlades = overBlade;
					if(mainline) return castPointStraight(pos, trackPos, false);
					else return castPointCircular(pos, trackPos, scalarB, mirrored);
				}
			}else if(shape == EnumTrackShape.SWITCH_WYE){
				EnumRailway railway = getRailway(world, trackPos);
				float bladeHeight = UtilTrackGeometry.getSwitchPointerHeight(railway, scalarA+0.5f, ANGLE45)+1f/16;
				float[] d = new float[]{pos.x-(trackPos.getX()+0.5f), pos.z-(trackPos.getZ()+0.5f)};
				d = RotationHelper.rotateByDir(d[0], d[1], direction);
				float height = d[1]+0.5f;
				float width = d[0]+0.5f;
				if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST){
					height = -d[1]+0.5f;
					width = -d[0]+0.5f;
				}
				boolean overBlade = height > bladeHeight;
				if(!trackPos.equals(prevPos)){
					wasOverBlades = overBlade;
					if(overBlade) mainline = width > 0f;
					else return castPointStraight(pos, trackPos, false);
				}else{
					if(wasOverBlades != overBlade && overBlade){
						mainline = track.activated;
					}else if(wasOverBlades != overBlade && !overBlade){
						track.activated = mainline;
						track.fast = true;
					}
					wasOverBlades = overBlade;
					if(!overBlade) return castPointStraight(pos, trackPos, false);
				}
				Triple<Vector3f, Pair<Float, Float>, Boolean> triple = castPointCircular(pos, trackPos, 4, mainline);
				return Triple.of(triple.getLeft(), triple.getMiddle(), mainline);
			}else if(shape == EnumTrackShape.DIAMOND_STRAIGHT){
				if(prevPos == null){
					EnumDirectionSWNE axleDir = EnumDirectionSWNE.fromAngle(az);
					mainline = axleDir == direction || axleDir == direction.getOpposite();
				}else if(!trackPos.equals(prevPos)){
					float d1 = abs(pos.z-(trackPos.getZ()+0.5F));
					float d2 = abs(pos.x-(trackPos.getX()+0.5F));
					if(direction == EnumDirectionSWNE.SOUTH || direction == EnumDirectionSWNE.NORTH)
						mainline = d2 < d1;
					else mainline = d2 > d1;
				}
				return castPointStraight(pos, trackPos, !mainline);
			}else if(shape == EnumTrackShape.DIAMOND_DIAGONAL){
				if(prevPos == null){
					EnumDirectionSWNE axleDir = EnumDirectionSWNE.fromAngle(az-45f);
					mainline = axleDir == direction || axleDir == direction.getOpposite();
				}else if(!trackPos.equals(prevPos)){
					float dx = (pos.x-(trackPos.getX()+0.5F));
					float dz = (pos.z-(trackPos.getZ()+0.5F));
					if(direction == EnumDirectionSWNE.SOUTH || direction == EnumDirectionSWNE.NORTH)
						mainline = dx*dz < 0;
					else mainline = dx*dz > 0;
				}
				return castPointDiagonal(pos, trackPos, !mainline);
			}else if(shape == EnumTrackShape.DIAMOND_SHARP){
				if(prevPos == null){
					EnumDirectionSWNE axleDir = EnumDirectionSWNE.fromAngle(az);
					mainline = axleDir == direction || axleDir == direction.getOpposite();
				}else if(!trackPos.equals(prevPos)){
					float dx = (pos.x-(trackPos.getX()+0.5F));
					float dz = (pos.z-(trackPos.getZ()+0.5F));
					float d = abs(dx/dz);
					mainline = d < 0.5f || d > 1.5f;
				}
				if(mainline) return castPointStraight(pos, trackPos, false);
				else{
					Triple<Vector3f, Pair<Float, Float>, Boolean> triple = castPointDiagonal(pos, trackPos, mirrored);
					return Triple.of(triple.getLeft(), triple.getMiddle(), false);
				}
			}else if(shape == EnumTrackShape.TURNTABLE){
				TileTurntable turntable = (TileTurntable)world.getTileEntity(trackPos);
				if(turntable != null){
					if(!trackPos.equals(prevPos)){
						if(turntable.cooldown > 0){
							isOnTrack = false;
							return Triple.of(pos, Pair.of(az, zn), mainline);
						}
						float da = MathHelper.wrapDegrees(turntable.azimuth - az);
						mainline = abs(da) < 45f || abs(da) > 135f;
					}
				}
				return castPointTurntable(pos, trackPos, turntable.azimuth, mainline, turntable.cooldown == 0);
			}
		}
		return Triple.of(pos, Pair.of(az, zn), mainline);
	}

	private Triple<Vector3f, Pair<Float, Float>, Boolean> castPointSlopeStraight(Vector3f pos, BlockPos trackPos){
		float radius = UtilTrackGeometry.getSlopeRadius(scalarA/2f, scalarB/2f);
		float[] d = new float[]{pos.x-(trackPos.getX()+0.5f), pos.z-(trackPos.getZ()+0.5f)};
		d = RotationHelper.rotateByDir(d[0], d[1], direction);
		float forward = d[1]+0.5f;
		if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST) forward = -d[1]+0.5f;
		boolean upward = forward <= scalarA/2f;
		if(upward){
			Triple<Vector3f, Pair<Float, Float>, Boolean> triple = castPointSlopeStraightUpward(pos, trackPos);
			if(triple.getLeft().getY() > trackPos.getY()+railway.getTopOfRail()+radius)
				return castPointSlopeStraightDownward(pos, trackPos);
			else return triple;
		}else{
			Triple<Vector3f, Pair<Float, Float>, Boolean> triple = castPointSlopeStraightDownward(pos, trackPos);
			if(triple.getLeft().getY() < trackPos.getY()+railway.getTopOfRail()+scalarB-radius)
				return castPointSlopeStraightUpward(pos, trackPos);
			else return triple;
		}
	}

	private Triple<Vector3f, Pair<Float, Float>, Boolean> castPointSlopeStraightUpward(Vector3f pos, BlockPos trackPos){
		float radius = UtilTrackGeometry.getSlopeRadius(scalarA/2f, scalarB/2f);
		Vector3f centre = new Vector3f(0f, railway.getTopOfRail()+radius, -.5f);
		centre = RotationHelper.rotateByDir(centre, direction);
		centre.add(new Vector3f(trackPos.getX()+.5f, trackPos.getY(), trackPos.getZ()+.5f));
		if(direction == EnumDirectionSWNE.SOUTH || direction == EnumDirectionSWNE.NORTH) pos.setX(trackPos.getX()+0.5F);
		else pos.setZ(trackPos.getZ()+0.5F);
		pos.sub(centre);
		float dist = pos.length();
		pos.scale(abs(radius-getWorkingRadius())/dist);
		pos.add(centre);
		float yaw = direction == EnumDirectionSWNE.SOUTH || direction == EnumDirectionSWNE.NORTH ? 0f : 90f;
		return Triple.of(pos, Pair.of(yaw, 0f), true);
	}

	private Triple<Vector3f, Pair<Float, Float>, Boolean> castPointSlopeStraightDownward(Vector3f pos, BlockPos trackPos){
		float radius = UtilTrackGeometry.getSlopeRadius(scalarA/2f, scalarB/2f);
		Vector3f centre = new Vector3f(0f, scalarB+railway.getTopOfRail()-radius, scalarA-.5f);
		centre = RotationHelper.rotateByDir(centre, direction);
		centre.add(new Vector3f(trackPos.getX()+.5f, trackPos.getY(), trackPos.getZ()+.5f));
		if(direction == EnumDirectionSWNE.SOUTH || direction == EnumDirectionSWNE.NORTH) pos.setX(trackPos.getX()+0.5F);
		else pos.setZ(trackPos.getZ()+0.5F);
		pos.sub(centre);
		float dist = pos.length();
		pos.scale(abs(radius+getWorkingRadius())/dist);
		pos.add(centre);
		float yaw = direction == EnumDirectionSWNE.SOUTH || direction == EnumDirectionSWNE.NORTH ? 0f : 90f;
		return Triple.of(pos, Pair.of(yaw, 0f), true);
	}

	private Triple<Vector3f, Pair<Float, Float>, Boolean> castPointCircular(Vector3f pos, BlockPos trackPos, int base, boolean mirrored){
		float radian = EnumDiagonal.byOrdinal(base).getRadian();
		float radius = UtilTrackGeometry.getCircularRadius(scalarA+0.5F, radian)*(mirrored ? -1F : 1F);
		float gap = UtilTrackGeometry.getCircularGap(scalarA+0.5F, radian);
		float[] d = new float[]{pos.x-(trackPos.getX()+0.5f), pos.z-(trackPos.getZ()+0.5f)};
		d = RotationHelper.rotateByDir(d[0], d[1], direction);
		float height = d[1]+0.5f;
		if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST) height = -d[1]+0.5f;
		if(height <= gap) return castPointStraight(pos, trackPos, false);
		float[] rot = RotationHelper.rotateByDir(-radius, -0.5f+gap, direction);
		Vector3f centre = new Vector3f(trackPos.getX()+0.5F+rot[0], trackPos.getY(), trackPos.getZ()+0.5f+rot[1]);
		Vector3f loc = new Vector3f(pos.x, pos.y, pos.z);
		loc.sub(centre);
		float yaw = (float) Math.toDegrees(Math.atan2(loc.getZ(), loc.getX()));
		float dist = (float) Math.sqrt(loc.getX()*loc.getX()+loc.getZ()*loc.getZ());
		loc.scale(abs(radius)/dist);
		loc.add(centre);
		loc.setY(trackPos.getY()+railway.getTopOfRail()+getWorkingRadius());
		return Triple.of(loc, Pair.of(yaw, 0f), false);
	}

	private Triple<Vector3f, Pair<Float, Float>, Boolean> castPointDiagonal(Vector3f pos, BlockPos trackPos, boolean trans){
		if(trans) direction = direction.getCW();
		float k1 = (direction == EnumDirectionSWNE.SOUTH || direction == EnumDirectionSWNE.NORTH) ? -1f : 1f;
		float k2 = (direction == EnumDirectionSWNE.SOUTH || direction == EnumDirectionSWNE.NORTH) ? 1f : -1f;
		float yaw = (direction == EnumDirectionSWNE.SOUTH || direction == EnumDirectionSWNE.NORTH) ? 45f : -45f;
		float b1 = (trackPos.getZ()+0.5f)-(trackPos.getX()+0.5f)*k1;
		float b2 = pos.z-pos.x*k2;
		float x = (b1-b2)/(k2-k1);
		return Triple.of(new Vector3f(x, trackPos.getY()+railway.getTopOfRail()+getWorkingRadius(), k2*x+b2), Pair.of(yaw, 0f), !trans);
	}

	private Triple<Vector3f, Pair<Float, Float>, Boolean> castPointStraight(Vector3f pos, BlockPos trackPos, boolean trans){
		pos.setY(trackPos.getY()+railway.getTopOfRail()+getWorkingRadius());
		if(trans) direction = direction.getCW();
		if(direction == EnumDirectionSWNE.SOUTH || direction == EnumDirectionSWNE.NORTH){
			pos.setX(trackPos.getX()+0.5F);
			return Triple.of(pos, Pair.of(0f, 0f), !trans);
		}else{
			pos.setZ(trackPos.getZ()+0.5F);
			return Triple.of(pos, Pair.of(90f, 0f), !trans);
		}
	}

	private Triple<Vector3f, Pair<Float, Float>, Boolean> castPointTurntable(Vector3f pos, BlockPos trackPos, float azimuth, boolean mainline, boolean stable){
		pos.setY(trackPos.getY()+railway.getTopOfRail()+getWorkingRadius());
		float dx = pos.x - (trackPos.getX()+ 0.5f);
		float dz = pos.z - (trackPos.getZ()+ 0.5f);
		float radius = sqrt(dx*dx + dz*dz);
		if(radius <= 20f/16){
			azimuth = MathHelper.wrapDegrees(azimuth+(mainline ? 0f : 90f));
			float a = abs(azimuth);
			if(a <= 0.001f || a >= 179.999f){
				pos.setX(trackPos.getX()+0.5F);
				return Triple.of(pos, Pair.of(0f, 0f), mainline);
			}
			if(a >= 89.999f && a <= 90.001f){
				pos.setZ(trackPos.getZ()+0.5F);
				return Triple.of(pos, Pair.of(90f, 0f), mainline);
			}
			float k1 = tand(azimuth+90f);
			float k2 = tand(azimuth);
			float b1 = (trackPos.getZ()+0.5f)-(trackPos.getX()+0.5f)*k1;
			float b2 = pos.z-pos.x*k2;
			float x = (b1-b2)/(k2-k1);
			return Triple.of(new Vector3f(x, trackPos.getY()+railway.getTopOfRail()+getWorkingRadius(), k2*x+b2), Pair.of(azimuth, 0f), mainline);
		}else{
			if(abs(dz) > abs(dx)){
				pos.setX(trackPos.getX()+0.5F);
				return Triple.of(pos, Pair.of(0f, 0f), mainline);
			}else{
				pos.setZ(trackPos.getZ()+0.5F);
				return Triple.of(pos, Pair.of(90f, 0f), mainline);
			}
		}
	}

	private float getWorkingRadius(){
		return (railway.getRailProfile().getContact() == EnumRailContact.RC_EXTENDED) ? radius : flangeRadius;
	}

	public void setPosition(float x, float y, float z){
		posX = x;
		posY = y;
		posZ = z;
	}

	public void setPosition(Vector3f pos){
		posX = pos.x;
		posY = pos.y;
		posZ = pos.z;
	}

	public void setPosition(RotaVec pos){
		posX = pos.getX();
		posY = pos.getY();
		posZ = pos.getZ();
	}

	public void setPosition(float x, float y, float z, float az, float zn){
		this.setPosition(x, y, z);
		azimuth = az;
		zenith = zn;
	}

	public void setPosition(Vector3f pos, float az, float zn){
		this.setPosition(pos);
		azimuth = az;
		zenith = zn;
	}

	public void setPosition(RotaVec pos, float az, float zn){
		this.setPosition(pos);
		azimuth = az;
		zenith = zn;
	}

	public void forceRotations(float azimuth, float zenith){
		this.azimuth = this.azimuthPrev = azimuth;
		this.zenith = this.zenithPrev = zenith;
	}

	public void forceRotations(Entity entity){
		forceRotations(entity.rotationYaw, entity.rotationPitch);
	}

	/* Getters */

	public float getX(){
		return posX;
	}

	public float getY(){
		return posY;
	}

	public float getZ(){
		return posZ;
	}

	@Override
	public float getRotaAzimuth(){
		return azimuth;
	}

	@Override
	public float getRotaZenith(){
		return zenith;
	}

	public float getXInp(float partial){
		return inp(posX, posXPrev, partial);
	}

	public float getYInp(float partial){
		return inp(posY, posYPrev, partial);
	}

	public float getZInp(float partial){
		return inp(posZ, posZPrev, partial);
	}

	boolean isOnSlope(){
		return shape == EnumTrackShape.SLOPE_STRAIGHT;
	}

	boolean isOnTrack(){
		return isOnTrack;
	}
}
