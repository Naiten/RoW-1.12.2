package net.railsofwar.row.track.util;

import com.sun.javafx.geom.Vec3f;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.railsofwar.row.common.Config;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.block.BlockTrackBase;
import net.railsofwar.row.track.enumeration.EnumDiagonal;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class UtilTrackGeometry{
	public static List<Pair<PieceProperty, Integer>> getSleepers(EnumRailway railway, EnumTrackShape shape, int scalarA, int scalarB, boolean mirrored, Random generator){
		switch(shape){
			case STRAIGHT: return getSleepersStraight(railway, scalarA, generator);
			case DIAGONAL: return getSleepersDiagonal(railway, scalarA, generator);
			case CIRCULAR: return getSleepersCircular(railway, scalarA, scalarB, mirrored, generator);
			case SLOPE_STRAIGHT: return getSleepersSlopeStraight(railway, scalarA, scalarB, generator);
			case SWITCH_CIRCULAR: return getSleepersSwitchCircular(railway, scalarA, scalarB, mirrored, generator);
			case SWITCH_WYE: return getSleepersSwitchWye(railway, scalarA, scalarB, generator);
		}
		return Collections.emptyList();
	}

	public static Pair<List<PieceProperty>, List<PieceProperty>> getRails(EnumRailway railway, EnumTrackShape shape, int scalarA, int scalarB, boolean mirrored){
		switch(shape){
			case STRAIGHT: return getRailsStraight(railway, scalarA);
			case DIAGONAL: return getRailsDiagonal(railway, scalarA);
			case CIRCULAR: return getRailsCircular(railway, scalarA, scalarB, mirrored);
			case SLOPE_STRAIGHT: return getRailsSlopeStraight(railway, scalarA, scalarB, shape);
			case SWITCH_CIRCULAR: return getRailsSwitchCircular(railway, scalarA, scalarB, mirrored);
			case SWITCH_WYE: return getRailsSwitchWye(railway, scalarA, scalarB);
		}
		return Pair.of(Collections.emptyList(), Collections.emptyList());
	}

    public static List<PieceProperty> generateSpikes(List<Pair<PieceProperty, Integer>> sleepers,
                                                     Pair<List<PieceProperty>, List<PieceProperty>> rails){
		ArrayList<PieceProperty> result = new ArrayList<>();
		if(!Config.generateSpikes) return result;
		ArrayList<PieceProperty> railsUnited = new ArrayList<>();
		railsUnited.addAll(rails.getLeft());
		railsUnited.addAll(rails.getRight());
		for(Pair<PieceProperty, Integer> pair : sleepers){
			PieceProperty sleeper = pair.getLeft();
			Vec3f u = sleeper.getNormal();
			u.mul(3/16f);
			u.add(sleeper.getPos());
            //result.add(PieceProperty.byPosAndAngles(u.x, u.y, u.z, sleeper.getAzimuth()-90f, sleeper.getPitch(), 0));
		}
		for(PieceProperty rail : railsUnited){
			for(Pair<PieceProperty, Integer> pair : sleepers){
				PieceProperty sleeper = pair.getLeft();
				float length = pair.getRight()/16f;

				Vec3f base = sleeper.getPos(), h = new Vec3f(), k = new Vec3f(), nom = new Vec3f(), denom = new Vec3f();
				base.sub(rail.getPos());
				Vec3f e = rail.getNormal();
				Vec3f f = sleeper.getNormal();


				h.cross(f, base);
				k.cross(f, e);
				if(h.length() > 0 && k.length() > 0){
					Vec3f pos = rail.getPos();
					nom.cross(f, base);
					denom.cross(f, e);
					e.mul(nom.length()/denom.length());
					if(!h.equals(k)) e.mul(-1f);
					pos.add(e);
					float distRSsq = (rail.getPX()-pos.x)*(rail.getPX()-pos.x)+(rail.getPY()-pos.y)*(rail.getPY()-pos.y)+(rail.getPZ()-pos.z)*(rail.getPZ()-pos.z);
					float distSSsq = (sleeper.getPX()-pos.x)*(sleeper.getPX()-pos.x)+(sleeper.getPY()-pos.y)*(sleeper.getPY()-pos.y)+(sleeper.getPZ()-pos.z)*(sleeper.getPZ()-pos.z);

					float limRS = (8f/16)*(8f/16)/4f;
					float limSS = length*length/4f;
					if(distRSsq < limRS && distSSsq < limSS)
                        result.add(PieceProperty.byPosAndAngles(pos.x, pos.y, pos.z, rail.getAzimuth(), rail.getPitch(), 0));
				}

/*

				float rk = (float) Math.tan(Math.toRadians(rail.getAzimuth()+90F));
				float rb = rail.getPZ()-rail.getPX()*rk;
				float sk = (float) Math.tan(Math.toRadians(sleeper.getAzimuth()));
				float sb = sleeper.getPZ()-sleeper.getPX()*sk;
				float x = (rb-sb)/(sk-rk);
				float z = sk*x+sb;
				float distRSsq = (rail.getPX()-x)*(rail.getPX()-x)+(rail.getPZ()-z)*(rail.getPZ()-z);
				float distSSsq = (sleeper.getPX()-x)*(sleeper.getPX()-x)+(sleeper.getPZ()-z)*(sleeper.getPZ()-z);
				float limRS = (8f/16)*(8f/16)/4f;
				float limSS = length*length/4f;
				if(distRSsq < limRS && distSSsq < limSS)
					result.add(PieceProperty.byPosAndAngles(x, 0, z, rail.getAzimuth(), 0, 0));*/
			}
		}
		return result;
	}

	/* ----- Straight ----- */
	public static List<Pair<PieceProperty, Integer>> getSleepersStraight(EnumRailway railway, int length, Random generator){
//		int sleepers = Math.round(length*railway.getDensity()/1000F);
//		float gap = ((float) length)/sleepers;
//		List<Pair<PieceProperty, Integer>> result = new ArrayList<>();
//		for(int i = 0; i < sleepers; i++){
//			float sx = railway.getTolTransverse()*(generator.nextFloat()*2F-1);
//			float sz = -0.5F+gap*(i+0.5F)+railway.getTolAxial()*(generator.nextFloat()*2F-1);
//			float sa = 90f+railway.getTolAngular()*(generator.nextFloat()*2F-1);
//			result.add(Pair.of(PieceProperty.byPosAndAngles(sx, 0F, sz, sa, 0F, 0F), 24));
//		}
		return addSleepersFromTo(new ArrayList<>(), railway, 0, length, generator);
	}

	public static Pair<List<PieceProperty>, List<PieceProperty>> getRailsStraight(EnumRailway railway, float length){
		float railLength = 8f/16;
		int rails = Math.round(length/railLength);
		float scale = 1.02F*length/(rails*railLength);
		float g = railway.getGauge().getWidth()/2F+railway.getRailProfile().getHeadWidth()/2F;
		ArrayList<PieceProperty> left = new ArrayList<>();
		ArrayList<PieceProperty> right = new ArrayList<>();
		for(int i = 0; i <= rails; i++){
			float axial = -0.5F+i*railLength;
			left.add(new PieceProperty(+g, 0F, axial, 1f, 1f, scale, 0F, 0F, 0F));
			right.add(new PieceProperty(-g, 0F, axial, 1f, 1f, scale, 0F, 0F, 0F));
		}
		return Pair.of(left, right);
	}

	/* ----- Diagonal ----- */
	public static List<Pair<PieceProperty, Integer>> getSleepersDiagonal(EnumRailway railway, int scalar, Random generator){
		float length = scalar*1.414213f;
		int sleepers = Math.round(length*railway.getDensity()/1000F);
		float gap = length/sleepers;
		List<Pair<PieceProperty, Integer>> result = new ArrayList<>();
		for(int i = 0; i < sleepers; i++){
			float transverse = railway.getTolTransverse()*(generator.nextFloat()*2F-1);
			float axial = -0.707106F+gap*(i+0.5F)+railway.getTolAxial()*(generator.nextFloat()*2F-1);
			float angular = -45f+railway.getTolAngular()*(generator.nextFloat()*2F-1);
			float m = (float) Math.cos(ANGLE45);
			result.add(Pair.of(PieceProperty.byPosAndAngles(-(axial+transverse)*m, 0F, (axial-transverse)*m, angular, 0F, 0F), 24));
		}
		return result;
	}

	public static Pair<List<PieceProperty>, List<PieceProperty>> getRailsDiagonal(EnumRailway railway, int scalar){
		float length = scalar*1.414213f;
		float railLength = 8f/16;
		int rails = Math.round(length/railLength);
		float scale = 1.02F*length/(rails*railLength);
		float transverse = railway.getGauge().getWidth()/2F+railway.getRailProfile().getHeadWidth()/2F;
		float axial;
		float m = (float) Math.cos(ANGLE45);
		ArrayList<PieceProperty> left = new ArrayList<>();
		ArrayList<PieceProperty> right = new ArrayList<>();
		for(int i = 0; i <= rails; i++){
			axial = -0.707106F+i*railLength*scale;
			left.add(new PieceProperty(-(axial-transverse)*m, 0F, (axial+transverse)*m, 1f, 1f, scale, 45f, 0F, 0F));
			right.add(new PieceProperty(-(axial+transverse)*m, 0F, (axial-transverse)*m, 1f, 1f, scale, 45f, 0F, 0F));
		}
		return Pair.of(left, right);
	}

	/* ----- Circular ----- */
	public static List<Pair<PieceProperty, Integer>> getSleepersCircular(EnumRailway railway, float s, int base, boolean mirrored, Random generator){
		float radian = EnumDiagonal.byOrdinal(base).getRadian();
		Pair<Float, Float> params = getCircularParams(s+0.5F, radian);

		float length = radian*params.getLeft();
		int sleepers = (int) Math.ceil(length*railway.getDensity()/1000F);
		float ang = .999999F*radian/sleepers;

		List<Pair<PieceProperty, Integer>> result = new ArrayList<>();
		for(int i = 0; i < sleepers; i++){
			float sx = (float) (params.getLeft()*(Math.cos((i+0.5F)*ang)-1F)*(mirrored ? -1F : 1F))+railway.getTolTransverse()*(generator.nextFloat()*2F-1);
			float sz = -0.5F+params.getRight()+(float) (params.getLeft()*(Math.sin((i+0.5F)*ang)))+railway.getTolAxial()*(generator.nextFloat()*2F-1);
			float sa = (float) Math.toDegrees((i+0.5F)*ang)*(mirrored ? -1F : 1F)+90f+railway.getTolAngular()*(generator.nextFloat()*2F-1);
            result.add(Pair.of(PieceProperty.byPosAndAngles(sx, 0F, sz, sa, 0F, 0F), railway.getSleeperWidth()));
		}
		length = params.getRight();
		sleepers = Math.round(length*railway.getDensity()/1000F);
		float gap = length/sleepers;
		for(int i = 0; i < sleepers; i++){
			float sx = railway.getTolTransverse()*(generator.nextFloat()*2F-1);
			float sz = -0.5F+gap*(i+0.5F)+railway.getTolAxial()*(generator.nextFloat()*2F-1);
			float sa = 90f+railway.getTolAngular()*(generator.nextFloat()*2F-1);
            result.add(Pair.of(PieceProperty.byPosAndAngles(sx, 0F, sz, sa, 0F, 0F), railway.getSleeperWidth()));
		}
		return result;
	}

	public static Pair<List<PieceProperty>, List<PieceProperty>> getRailsCircular(EnumRailway railway, float s, int base, boolean mirrored){
		float radian = EnumDiagonal.byOrdinal(base).getRadian();
		return Pair.of(addArcRailLeft(new ArrayList<>(), railway, s, radian, mirrored), addArcRailRight(new ArrayList<>(), railway, s, radian, mirrored));
	}

	/* ----- Slope straight ----- */
	public static List<Pair<PieceProperty, Integer>> getSleepersSlopeStraight(EnumRailway railway, int length, float raise, Random generator){
		List<Pair<PieceProperty, Integer>> result = new ArrayList<>();
		float span = 0.5f*length;
		//float
		raise *= 0.5f;
		float radius = (span*span+raise*raise)/(2*raise);
		float chord = (float) Math.hypot(span, raise);
		float angle = (float) (2*Math.asin((chord/2f)/radius));
		float arc = angle*radius;
		int sleepers = Math.round(arc*railway.getDensity()/1000F);
		float ang = angle/sleepers;
		float sx, sy, sz, sa;
		float radiusUp = radius+5f/16;
		float radiusDown = radius-5f/16;
		for(int i = 1; i <= sleepers; i++){
			float a = (float) (ang*i+Math.toRadians(0.5f*railway.getTolAxial()*(generator.nextFloat()*2F-1)));
			sx = railway.getTolTransverse()*(generator.nextFloat()*2F-1);
			sy = (float) (radiusUp*(1-Math.cos(a)));
			sz = (float) (-0.5F+radiusUp*Math.sin(a));
			sa = 90f+railway.getTolAngular()*(generator.nextFloat()*2F-1);
			result.add(Pair.of(PieceProperty.byPosAndAngles(sx, sy, sz, sa, 0F, (float) Math.toDegrees(a)), 24));
			if(i < sleepers){
				sx = railway.getTolTransverse()*(generator.nextFloat()*2F-1);
				sy = (float) (radiusDown*(1-Math.cos(a)));
				sz = (float) (-0.5F+radiusDown*Math.sin(a));
				sa = 90f+railway.getTolAngular()*(generator.nextFloat()*2F-1);
				result.add(Pair.of(PieceProperty.byPosAndAngles(sx, 2f*raise-sy, length-sz-1f, sa, 0F, (float) Math.toDegrees(a)), 24));
			}
		}
		return result;
	}

	public static Pair<List<PieceProperty>, List<PieceProperty>> getRailsSlopeStraight(EnumRailway railway, int length, int raise, EnumTrackShape shape){
		if(shape == EnumTrackShape.SLOPE_STRAIGHT){
			Pair<List<PieceProperty>, List<PieceProperty>> before = getRailsSlopeStraightUpward(railway, length/2f, .5f*raise, 0f);
			Pair<List<PieceProperty>, List<PieceProperty>> after = getRailsSlopeStraightDownward(railway, length/2f, .5f*raise, length/2f);
			before.getLeft().remove(before.getLeft().size()-1);
			before.getRight().remove(before.getRight().size()-1);
			before.getLeft().addAll(after.getLeft());
			before.getRight().addAll(after.getRight());
			return before;
		}
		return Pair.of(Collections.emptyList(), Collections.emptyList());
	}

	public static Pair<List<PieceProperty>, List<PieceProperty>> getRailsSlopeStraightUpward(EnumRailway railway, float length, float raise, float pre){
		float r = getSlopeRadius(length, raise);
		float angle = (float) (2f*Math.atan2(raise, length));
		int rails = Math.round(angle*r/(8f/16));
		float g = railway.getGauge().getWidth()/2F+railway.getRailProfile().getHeadWidth()/2F;
		float a = angle/rails;
		float scale = 1.09f*angle*r/(rails*(8f/16));
		ArrayList<PieceProperty> left = new ArrayList<>();
		ArrayList<PieceProperty> right = new ArrayList<>();
		r += 5f/16;
		for(int i = 0; i <= rails; i++){
			left.add(new PieceProperty(+g, (float) (r*(1-Math.cos(a*i))), (float) (pre-0.5F+r*Math.sin(a*i)), 1f, 1f, scale, 0F, -(float) Math.toDegrees(a*(i+0.5F)), 0F));
			right.add(new PieceProperty(-g, (float) (r*(1-Math.cos(a*i))), (float) (pre-0.5F+r*Math.sin(a*i)), 1f, 1f, scale, 0F, -(float) Math.toDegrees(a*(i+0.5F)), 0F));
		}
		return Pair.of(left, right);
	}

	public static Pair<List<PieceProperty>, List<PieceProperty>> getRailsSlopeStraightDownward(EnumRailway railway, float length, float raise, float pre){
		float r = getSlopeRadius(length, raise);
		float angle = (float) (2*Math.asin(Math.hypot(length, raise)/2f/r));
		int rails = Math.round(angle*r/(8f/16));
		float g = railway.getGauge().getWidth()/2F+railway.getRailProfile().getHeadWidth()/2F;
		float a = angle/rails;
		float scale = 1.09f*angle*r/(rails*(8f/16));
		ArrayList<PieceProperty> left = new ArrayList<>();
		ArrayList<PieceProperty> right = new ArrayList<>();
		r -= 5f/16;
		for(int i = rails; i >= 0; i--){
			left.add(new PieceProperty(+g, (float) (2f*raise+r*(Math.cos(a*i)-1)), (float) (pre+length-0.5F-r*Math.sin(a*i)), 1f, 1f, scale, 0F, -(float) Math.toDegrees(a*(i-0.5F)), 0F));
			right.add(new PieceProperty(-g, (float) (2f*raise+r*(Math.cos(a*i)-1)), (float) (pre+length-0.5F-r*Math.sin(a*i)), 1f, 1f, scale, 0F, -(float) Math.toDegrees(a*(i-0.5F)), 0F));
		}
		return Pair.of(left, right);
	}

	/* ----- Switch circular ----- */
	public static List<Pair<PieceProperty, Integer>> getSleepersSwitchCircular(EnumRailway railway, float s, int base, boolean mirrored, Random generator){
		ArrayList<Pair<PieceProperty, Integer>> result = new ArrayList<>();
		float radian = EnumDiagonal.byOrdinal(base).getRadian();
		float pointer = getSwitchPointerSleeper(railway, s+0.5f, radian);
		result.add(Pair.of(PieceProperty.byPosAndAngles(0, 0, -0.5f+pointer, 90f, 0, 0), 24));
		addSleepersFromTo(result, railway, 0, pointer-4f/16, generator);
		float x = getSwitchCrossSleeperHeight(railway, s+0.5f, radian);
		float H = getSwitchCircularHeight(railway, s+0.5f, radian);
		addSleepersFromTo(result, railway, x, H, generator);
		float r = getCircularRadius(s+0.5F, radian);
		float circularGap = getCircularGap(s+0.5F, radian);
		float angx = getSwitchCrossSleeperAngle(railway, s+0.5f, radian);
		addSleepersFromAngle(result, railway, s, base, angx, mirrored, generator);
		float angy = getSwitchCrossSleeperAngle2(railway, s+0.5f, radian);
		float length = (angx-angy)*r;
		int sleepers = Math.round(length*railway.getDensity()/1000F);
		float ang = 0.99F*(angx-angy)/sleepers;
		for(int i = 0; i < sleepers; i++){
			float beta = (i+0.5F)*ang+angy;
			float c = (float) (r*(1-Math.cos(beta)));
			int l = Math.round(c*8)*2+24;
			float sx = (float) ((r*(Math.cos(beta)-1F)+c/2f)*(mirrored ? -1F : 1F))+railway.getTolTransverse()*(generator.nextFloat()*2F-1);
			float sz = -0.5F+circularGap+(float) (r*(Math.sin(beta)))+railway.getTolAxial()*(generator.nextFloat()*2F-1);
			float sa = (float) Math.toDegrees((i+0.5F)*ang/2f+angy)*(mirrored ? -1F : 1F)+90f+railway.getTolAngular()*(generator.nextFloat()*2F-1);
			result.add(Pair.of(PieceProperty.byPosAndAngles(sx, 0F, sz, sa, 0F, 0F), l));
		}
		return result;
	}

	public static Pair<List<PieceProperty>, List<PieceProperty>> getRailsSwitchCircular(EnumRailway railway, float s, int base, boolean mirrored){
		ArrayList<PieceProperty> right = new ArrayList<>();
		ArrayList<PieceProperty> left = new ArrayList<>();
		float radian = EnumDiagonal.byOrdinal(base).getRadian();
		float railLength = 8f/16;
		float h = getCircularGap(s+0.5F, radian);
		if(!mirrored){
			int rails = Math.round(getSwitchCircularHeight(railway, s+0.5F, radian)/railLength);
			float transverse = railway.getGauge().getWidth()/2F+railway.getRailProfile().getHeadWidth()/2F;
			for(int i = 0; i < rails; i++)
				left.add(PieceProperty.byPosAndAngles(+transverse, 0F, -0.5F+i*railLength, 0F, 0F, 0F));
			float H = getSwitchCircularHeight(railway, s+0.5F, radian);
			float x = getSwitchCrossRailHeight(railway, s+0.5f, radian)+h;
			rails = Math.round((H-x)/railLength);
			float sc = (H-x)/(rails*railLength);
			for(int i = 0; i < rails; i++)
				right.add(new PieceProperty(-transverse, 0F, x-0.5f+i*railLength*sc, 1f, 1f, sc, 0F, 0F, 0F));
			addArcRailRight(right, railway, s, radian, false);
			addArcRailLeftFromAngle(left, railway, s, base, getSwitchCrossRailAngle(railway, s+0.5f, radian));
		}else{
			int rails = Math.round(getSwitchCircularHeight(railway, s+0.5F, radian)/railLength);
			float transverse = railway.getGauge().getWidth()/2F+railway.getRailProfile().getHeadWidth()/2F;
			for(int i = 0; i < rails; i++)
				right.add(PieceProperty.byPosAndAngles(-transverse, 0F, -0.5F+i*railLength, 0F, 0F, 0F));
			float H = getSwitchCircularHeight(railway, s+0.5F, radian);
			float x = getSwitchCrossRailHeight(railway, s+0.5f, radian)+h;
			rails = Math.round((H-x)/railLength);
			float sc = (H-x)/(rails*railLength);
			for(int i = 0; i < rails; i++)
				left.add(new PieceProperty(+transverse, 0F, x-0.5f+i*railLength*sc, 1f, 1f, sc, 0F, 0F, 0F));
			addArcRailLeft(left, railway, s, radian, true);
			addArcRailRightFromAngle(right, railway, s, base, getSwitchCrossRailAngle(railway, s+0.5f, radian));
		}
		return Pair.of(left, right);
	}

	/* ----- Switch wye ----- */
	public static List<Pair<PieceProperty, Integer>> getSleepersSwitchWye(EnumRailway railway, float s, int base, Random generator){
		ArrayList<Pair<PieceProperty, Integer>> result = new ArrayList<>();
		float radian = EnumDiagonal.byOrdinal(base).getRadian();
		float pointer = getSwitchPointerSleeper(railway, s+0.5f, radian);
		result.add(Pair.of(PieceProperty.byPosAndAngles(0, 0, -0.5f+pointer, 90f, 0, 0), 24));
		addSleepersFromTo(result, railway, 0, pointer-4f/16, generator);
		float angleSiding = getSwitchWyeCrossSleeperAngle(railway, s+0.5f, radian);
		addSleepersFromAngle(result, railway, s, base, angleSiding*1.05f, false, generator);
		addSleepersFromAngle(result, railway, s, base, angleSiding*1.05f, true, generator);
		float r = getCircularRadius(s+0.5F, radian);
		float rs = r-railway.getSleeperWidth()/2f/16f;
		float circularGap = getCircularGap(s+0.5F, radian);
		float angleTo = getSwitchWyeCrossSleeperAngle2(railway, s+0.5f, radian);
		float length = (r+0f*railway.getSleeperWidth()/2f/16f)*(float) Math.sin(angleTo)-pointer+circularGap;
		int sleepers = Math.round(length*railway.getDensity()/1000F);
		float gap = length/sleepers;
		for(int i = 0; i < sleepers; i++){
			float h = gap*(i+0.5F)+railway.getTolAxial()*(generator.nextFloat()*2F-1);
			float a = (float) Math.asin((pointer-circularGap+h)/rs);
			float b = rs*(float) Math.cos(a);
			float c = rs-b;
			int l = Math.round(c*16f)*2+24;
			float sx = railway.getTolTransverse()*(generator.nextFloat()*2F-1);
			float sz = -0.5F+pointer+4f/16+h;
			float sa = 90f+railway.getTolAngular()*(generator.nextFloat()*2F-1);
			result.add(Pair.of(PieceProperty.byPosAndAngles(sx, 0F, sz, sa, 0F, 0F), l));
		}
		return result;
	}

	public static Pair<List<PieceProperty>, List<PieceProperty>> getRailsSwitchWye(EnumRailway railway, float s, int base){
		float radian = EnumDiagonal.byOrdinal(base).getRadian();
		ArrayList<PieceProperty> left = addArcRailLeft(new ArrayList<>(), railway, s, radian, true);
		ArrayList<PieceProperty> right = addArcRailRight(new ArrayList<>(), railway, s, radian, false);
		left.remove(left.size()-1);
		right.remove(right.size()-1);
		float angle = getSwitchWyeCrossRailAngle(railway, s+0.5f, radian);
		addArcRailLeftFromAngle(left, railway, s, base, angle);
		addArcRailRightFromAngle(right, railway, s, base, angle);
		return Pair.of(left, right);
	}

	/* ----- Math ----- */

	public static ArrayList<Pair<PieceProperty, Integer>> addSleepersFromTo(ArrayList<Pair<PieceProperty, Integer>> list, EnumRailway railway,
																			float from, float to, Random generator){
		if(from >= to) return list;
		float length = to-from;
		int sleepers = Math.round(length*railway.getDensity()/1000F);
		float gap = length/sleepers;
		for(int i = 0; i < sleepers; i++){
			float sx = railway.getTolTransverse()*(generator.nextFloat()*2F-1);
			float sz = -0.5F+from+gap*(i+0.5F)+railway.getTolAxial()*(generator.nextFloat()*2F-1);
			float sa = 90f+railway.getTolAngular()*(generator.nextFloat()*2F-1);
			list.add(Pair.of(PieceProperty.byPosAndAngles(sx, 0F, sz, sa, 0F, 0F), railway.getSleeperWidth()));
		}
		return list;
	}

	public static ArrayList<Pair<PieceProperty, Integer>> addSleepersFromAngle(ArrayList<Pair<PieceProperty, Integer>> list, EnumRailway railway,
																			   float s, int base, float angx, boolean mirrored, Random generator){
		float radian = EnumDiagonal.byOrdinal(base).getRadian();
		float r = getCircularRadius(s+0.5F, radian);
		float circularGap = getCircularGap(s+0.5F, radian);
		//float angx = getSwitchCrossSleeperAngle(railway, s+0.5f, radian);
		float length = (radian-angx)*r;
		int sleepers = Math.round(length*railway.getDensity()/1000F);
		float ang = 0.99F*(radian-angx)/sleepers;
		for(int i = 0; i < sleepers; i++){
			float sx = (float) (r*(Math.cos((i+0.5F)*ang+angx)-1F)*(mirrored ? -1F : 1F))+railway.getTolTransverse()*(generator.nextFloat()*2F-1);
			float sz = -0.5F+circularGap+(float) (r*(Math.sin((i+0.5F)*ang+angx)))+railway.getTolAxial()*(generator.nextFloat()*2F-1);
			float sa = (float) Math.toDegrees((i+0.5F)*ang+angx)*(mirrored ? -1F : 1F)+90f+railway.getTolAngular()*(generator.nextFloat()*2F-1);
            list.add(Pair.of(PieceProperty.byPosAndAngles(sx, 0F, sz, sa, 0F, 0F), railway.getSleeperWidth()));
		}
		return list;
	}

	public static ArrayList<PieceProperty> addArcRailLeftFromAngle(ArrayList<PieceProperty> list, EnumRailway railway, float s, int base, float ang){
		float radian = EnumDiagonal.byOrdinal(base).getRadian();
		float railLength = 8f/16;
		float radiusAxial = getCircularRadius(s+0.5F, radian);
		float h = getCircularGap(s+0.5F, radian);
		float G = railway.getGauge().getWidth()/2F;
		float r = railway.getRailProfile().getHeadWidth()/2F;
		float radius = radiusAxial+G+r*2;
		float length = (radian-ang)*radius;
		int rails = Math.round(length/railLength);
		float angle = (radian-ang)/rails;
		float scale = 1.001F*length/(rails*railLength);
		for(int i = 0; i <= rails; i++){
			float transverse = -radiusAxial+(radius-r)*(float) (Math.cos(ang+i*angle));
			float axial = -0.5F+h+(radius-r)*(float) Math.sin(ang+i*angle);
			float azimuth = (float) Math.toDegrees(ang+(i+0.5F)*angle);
			list.add(new PieceProperty(transverse, 0F, axial, 1F, 1F, scale, azimuth, 0F, 0F));
		}
		return list;
	}

	public static ArrayList<PieceProperty> addArcRailRightFromAngle(ArrayList<PieceProperty> list, EnumRailway railway, float s, int base, float ang){
		float radian = EnumDiagonal.byOrdinal(base).getRadian();
		float railLength = 8f/16;
		float radiusAxial = getCircularRadius(s+0.5F, radian);
		float h = getCircularGap(s+0.5F, radian);
		float G = railway.getGauge().getWidth()/2F;
		float r = railway.getRailProfile().getHeadWidth()/2F;
		float radius = radiusAxial+G+r*2;
		float length = (radian-ang)*radius;
		int rails = Math.round(length/railLength);
		float angle = (radian-ang)/rails;
		float scale = 1.001F*length/(rails*railLength);
		for(int i = 0; i <= rails; i++){
			float transverse = +radiusAxial-(radius-r)*(float) (Math.cos(ang+i*angle));
			float axial = -0.5F+h+(radius-r)*(float) Math.sin(ang+i*angle);
			float azimuth = (float) -Math.toDegrees(ang+(i+0.5F)*angle);
			list.add(new PieceProperty(transverse, 0F, axial, 1F, 1F, scale, azimuth, 0F, 0F));
		}
		return list;
	}

	public static ArrayList<PieceProperty> addArcRailRight(ArrayList<PieceProperty> list, EnumRailway railway, float s, float arc, boolean mirrored){
		float railLength = 8f/16;
		float radiusAxial = getCircularRadius(s+0.5F, arc);
		float h = getCircularGap(s+0.5F, arc);
		float G = railway.getGauge().getWidth()/2F;
		float r = railway.getRailProfile().getHeadWidth()/2F;
		float radius = mirrored ? radiusAxial+G+r*2 : radiusAxial-G;
		float length = arc*radius;
		int rails = Math.round(length/railLength);
		float angle = arc/rails;
		float scale = 1.01F*length/(rails*railLength);
		if(!mirrored){
			for(int i = 0; i <= rails; i++){
				float transverse = -radiusAxial+(radius-r)*(float) (Math.cos(i*angle));
				float axial = -0.5F+h+(radius-r)*(float) Math.sin(i*angle);
				float azimuth = (float) Math.toDegrees((i+0.5F)*angle);
				list.add(new PieceProperty(transverse, 0F, axial, 1F, 1F, scale, azimuth, 0F, 0F));
			}
		}else{
			for(int i = 0; i <= rails; i++){
				float transverse = radiusAxial-(radius-r)*(float) (Math.cos(i*angle));
				float axial = -0.5F+h+(radius-r)*(float) Math.sin(i*angle);
				float azimuth = -(float) Math.toDegrees((i+0.5F)*angle);
				list.add(new PieceProperty(transverse, 0F, axial, 1F, 1F, scale, azimuth, 0F, 0F));
			}
		}
		return list;
	}

	public static ArrayList<PieceProperty> addArcRailLeft(ArrayList<PieceProperty> list, EnumRailway railway, float s, float arc, boolean mirrored){
		float railLength = 8f/16;
		float radiusAxial = getCircularRadius(s+0.5F, arc);
		float h = getCircularGap(s+0.5F, arc);
		float G = railway.getGauge().getWidth()/2F;
		float r = railway.getRailProfile().getHeadWidth()/2F;
		float radius = mirrored ? radiusAxial-G : radiusAxial+G+r*2;
		float length = arc*radius;
		int rails = Math.round(length/railLength);
		float angle = arc/rails;
		float scale = 1.001F*length/(rails*railLength);
		for(int i = 0; i <= rails; i++){
			float transverse = -radiusAxial+(radius-r)*(float) (Math.cos(i*angle));
			float axial = -0.5F+h+(radius-r)*(float) Math.sin(i*angle);
			float azimuth = (mirrored ? -1f : 1f)*(float) Math.toDegrees((i+0.5F)*angle);
			list.add(new PieceProperty((mirrored ? -1f : 1f)*transverse, 0F, axial, 1F, 1F, scale, azimuth, 0F, 0F));
		}
		return list;
	}

	public static float getSwitchWyeCrossSleeperAngle2(EnumRailway railway, float s, float alpha){
		float a = getSwitchWyeCrossSleeperAngle(railway, s, alpha);
		float r = getCircularRadius(s, alpha);
		float h = (r+railway.getSleeperWidth()/2f/16f)*(float) Math.sin(a)-1f/16;
		return (float) Math.atan(h/r);
	}

	public static float getSwitchWyeCrossSleeperAngle(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha);
		float r = a+railway.getSleeperWidth()/2f/16f;
		return (float) Math.acos(a/r);
	}

	public static float getSwitchWyeCrossRailAngle(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha);
		float r = a+railway.getGauge().getWidth()/2f+railway.getRailProfile().getHeadWidth();
		return (float) Math.acos(a/r);
	}

	public static float getSwitchWyeCrossRailHeight(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha);
		float b = a+railway.getGauge().getWidth()/2f;
		return (float) Math.sqrt(b*b-a*a);
	}

	public static float getSwitchWyeCrossRailHeight2(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha);
		float b = a+railway.getGauge().getWidth()/2f+railway.getRailProfile().getHeadWidth();
		return (float) Math.sqrt(b*b-a*a);
	}

	public static float getSwitchWyeFrogWidth(EnumRailway railway, float s, float alpha){
		float h = getSwitchWyeCrossRailHeight2(railway, s, alpha);
		float r = getCircularRadius(s, alpha);
		float rs = r+railway.getGauge().getWidth()/2f;
		float a = (float) Math.asin((h)/rs);
		float b = rs*(float) Math.cos(a);
		return 2f*(r-b);
	}

	public static float getSwitchWyeBladePivot(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha)-0.5f/16;
		float b = a+railway.getGauge().getWidth()/2f-1f/16;
		return (float) Math.sqrt(b*b-a*a);
	}

	public static float getSwitchWyeCounterInAngle(EnumRailway railway, float s, float alpha){
		float a = getSwitchWyeBladePivot(railway, s, alpha);
		float r = getCircularRadius(s, alpha)+railway.getGauge().getWidth()/2f-1f/16;
		return (float) Math.asin(a/r);
	}

	public static float getSwitchWyeCounterAngle(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha)+railway.getGauge().getWidth()/2f-1f/16;
		float h = getSwitchWyeBladePivot(railway, s, alpha)+4f/16;
		return (float) Math.asin(h/a);
	}

	public static float getSwitchWyePlateWidth(EnumRailway railway, float s, float alpha){
		float ang = getSwitchWyeCounterInAngle(railway, s, alpha);
		float h = getSwitchWyeBladePivot(railway, s, alpha)+12.8f/16*(float) Math.cos(ang);
		float r = getCircularRadius(s, alpha);
		float rs = r+railway.getGauge().getWidth()/2f-4.35f/16;
		float a = (float) Math.asin((h)/rs);
		float b = rs*(float) Math.cos(a);
		return 2f*(r-b);
	}

	public static float getSwitchBladeAngleWye(EnumRailway railway, float s, float alpha){
		float r = getCircularRadius(s, alpha);
		float a = r+(railway.getGauge().getWidth())/2f+railway.getRailProfile().getHeadWidth();
		float h = getSwitchWyeBladePivot(railway, s, alpha)-getSwitchBladeHeight(railway, s, alpha)-1.0625f*getSwitchBladeScaleWye(s, ANGLE45);
		float w = railway.getGauge().getWidth()/2f-0.25f/16;
		float b = (float) Math.sqrt(h*h+w*w)/2f;
		return (float) Math.asin(b/a)*2f;
	}

	public static float getSwitchBladeInitialAngleWye(EnumRailway railway, float s, float alpha){
		float h = getSwitchWyeBladePivot(railway, s, alpha)-getSwitchBladeHeight(railway, s, alpha)-1.0625f*getSwitchBladeScaleWye(s, ANGLE45);
		float w = railway.getGauge().getWidth()/2f-0.25f/16;
		float b = (float) Math.sqrt(h*h+w*w);
		return (float) Math.asin(w/b);
	}

	public static float getSwitchBladeScaleWye(float s, float alpha){
		float r = getCircularRadius(s, alpha);
		return 0.7f+0.25f*(r-15.363f)/15.363f;
	}

	public static float getSwitchBladeTwistWye(float s, float alpha){
		float r = getCircularRadius(s, alpha);
		return 1.8f-2.4f*(r-51.213f)/51.213f;
	}

	/* ---------- */

	public static float getSlopeRadius(float length, float raise){
		return Math.abs((length*length+raise*raise)/(2*raise));
	}

	public static EnumRailway getRailway(World world, BlockPos pos){
		IBlockState blockState = world.getBlockState(pos);
		IBlockState tryState = RoWTracks.blockTrackSWNE.getExtendedState(blockState, world, pos);
		if(!(tryState instanceof IExtendedBlockState)) return EnumRailway.RW750REGULAR;
		IExtendedBlockState exState = (IExtendedBlockState) tryState;
		return exState.getValue(BlockTrackBase.railway);
	}

	public static float getSwitchPointerSleeper(EnumRailway railway, float s, float alpha){
		float height = getSwitchPointerHeight(railway, s, alpha);
		float offset = height-((int) height+0.5f);
		return height+4f/16*(offset > 0 ? -1f : 1f);
	}

	public static int getSwitchPointerBlock(EnumRailway railway, float s, float alpha){
		return (int) getSwitchPointerHeight(railway, s, alpha);
	}

	public static float getSwitchPointerHeight(EnumRailway railway, float s, float alpha){
		return getCircularGap(s, alpha)+getSwitchBladeHeight(railway, s, alpha)+1f/16;
	}

	public static float getSwitchBladeInitialAngle(EnumRailway railway, float s, float alpha){
		float h = getSwitchBladeCurvePivot(railway, s, alpha)-getSwitchBladeHeight(railway, s, alpha)-1.436f*getSwitchBladeScale(s, ANGLE45);
		float w = railway.getGauge().getWidth()-3f/16-0.057f;
		float b = (float) Math.sqrt(h*h+w*w);
		return (float) Math.asin(w/b);
	}

	public static float getSwitchBladeAngle(EnumRailway railway, float s, float alpha){
		float r = getCircularRadius(s, alpha);
		float a = r+(railway.getGauge().getWidth())/2f+railway.getRailProfile().getHeadWidth();
		float h = getSwitchBladeCurvePivot(railway, s, alpha)-getSwitchBladeHeight(railway, s, alpha)-1.436f*getSwitchBladeScale(s, ANGLE45);
		float w = railway.getGauge().getWidth()-3f/16-0.057f;
		float b = (float) Math.sqrt(h*h+w*w)/2f;
		return (float) Math.asin(b/a)*2f;
	}

	public static float getSwitchBladeLength(EnumRailway railway, float s, float alpha){
		return getSwitchBladeStraightPivot(railway, s, ANGLE45)-getSwitchBladeHeight(railway, s, ANGLE45)-getSwitchBladeScale(s, ANGLE45)*17f/16;
	}

	public static float getSwitchBladeScale(float s, float alpha){
		float r = getCircularRadius(s, alpha);
		return 1+0.4f*(r-15.363f)/15.363f;
	}

	public static float getSwitchBladeCurvePivot(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha)+railway.getGauge().getWidth()/2f+railway.getRailProfile().getHeadWidth();
		float b = getCircularRadius(s, alpha)-(railway.getGauge().getWidth()/2f-3f/16);
		return (float) Math.sqrt(a*a-b*b);
	}

	public static float getSwitchBladeStraightPivot(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha)+railway.getGauge().getWidth()/2f-1f/16;
		float b = getCircularRadius(s, alpha)-railway.getGauge().getWidth()/2f;
		return (float) Math.sqrt(a*a-b*b);
	}

	public static float getSwitchBladeHeight(EnumRailway railway, float s, float alpha){
		float r = getCircularRadius(s, alpha)-railway.getGauge().getWidth()/2f;
		float w = r-0.45f/16;
		return (float) Math.sqrt(r*r-w*w);
	}

	public static int getSwitchCircularHeight(EnumRailway railway, float s, float alpha){
		return (int) Math.ceil(getSwitchCrossSleeperHeight(railway, s, alpha)+.25f);
	}

	public static float getSwitchCrossSleeperHeight(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha)+railway.getSleeperWidth()/16f/2f+1f/16;
		float b = getCircularRadius(s, alpha)-railway.getSleeperWidth()/16f/2f-1f/16;
		return (float) Math.sqrt(a*a-b*b);
	}

	public static float getSwitchCrossSleeperAngle2(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha)+railway.getSleeperWidth()/16f/2f;
		float h = getSwitchPointerSleeper(railway, s, alpha)-getCircularGap(s, alpha)+4f/16;
		return (float) Math.asin(h/a);
	}

	public static float getSwitchCrossSleeperAngle(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha)+railway.getSleeperWidth()/16f/2f;
		float h = getSwitchCrossSleeperHeight(railway, s, alpha)-getCircularGap(s, alpha);
		return (float) Math.asin(h/a);
	}

	public static float getSwitchCounterAngle(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha)+railway.getGauge().getWidth()/2f-1f/16;
		float h = getSwitchBladeStraightPivot(railway, s, alpha);
		return (float) Math.asin(h/a);
	}

	public static float getSwitchCrossRailAngle(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha)+railway.getGauge().getWidth()/2f;
		float h = getSwitchCrossRailHeight(railway, s, alpha);
		return (float) Math.asin(h/a);
	}

	public static float getSwitchCrossRailHeight(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha)+railway.getGauge().getWidth()/2f;
		float b = getCircularRadius(s, alpha)-railway.getGauge().getWidth()/2f-railway.getRailProfile().getHeadWidth();
		return (float) Math.sqrt(a*a-b*b);
	}

	public static float getSwitchCrossRailHeight2(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha)+railway.getGauge().getWidth()/2f;
		float b = getCircularRadius(s, alpha)-railway.getGauge().getWidth()/2f;
		return (float) Math.sqrt(a*a-b*b);
	}

	public static float getSwitchCrossRailHeight3(EnumRailway railway, float s, float alpha){
		float a = getCircularRadius(s, alpha)+railway.getGauge().getWidth()/2f+railway.getRailProfile().getHeadWidth();
		float b = getCircularRadius(s, alpha)-railway.getGauge().getWidth()/2f-railway.getRailProfile().getHeadWidth();
		return (float) Math.sqrt(a*a-b*b);
	}

	public static int getCircularHeight(float s, float alpha){
		float b = s/(float) Math.sin(alpha);
		float c = s/(float) Math.tan(alpha);
		return (int) Math.ceil(b+c);
	}

	public static Pair<Float, Float> getCircularParams(float s, float alpha){ // alpha in radians
		float b = s/(float) Math.sin(alpha);
		float c = s/(float) Math.tan(alpha);
		float R = b/(float) Math.tan(alpha/2);
		float h = (float) Math.ceil(b+c)-b-c;
		return Pair.of(R, h);
	}

	public static float getCircularArc(float s, float alpha){
		float b = s/(float) Math.sin(alpha);
		float R = b/(float) Math.tan(alpha/2);
		return R*alpha;
	}

	public static float getCircularRadius(float s, float alpha){
		float b = s/(float) Math.sin(alpha);
		float R = b/(float) Math.tan(alpha/2);
		return R;
	}

	public static float getCircularGap(float s, float alpha){
		float b = s/(float) Math.sin(alpha);
		float c = s/(float) Math.tan(alpha);
		float h = (float) Math.ceil(b+c)-b-c;
		return h;
	}

	public static final float ANGLE45 = (float) Math.toRadians(45F);

	/* ----- Random utils ----- */
	public static Random getGenerator(int seed){
		return new Random(seed);
	}

	public static Random getGenerator(BlockPos pos){
		return new Random(getSeed(pos));
	}

	public static int getSeed(BlockPos pos){
		return (pos.getX()%16)*10000+(pos.getY()%16)*100+pos.getZ()%16;
	}
}