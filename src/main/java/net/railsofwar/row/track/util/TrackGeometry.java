package net.railsofwar.row.track.util;

import net.minecraft.util.math.BlockPos;
import net.railsofwar.row.track.enumeration.EnumDiagonal;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;

public class TrackGeometry{
	private final EnumRailway railway;
	private final EnumTrackShape shape;
	private final int scalarA;
	private final int scalarB;
	private final boolean mirrored;
	private final List<Pair<PieceProperty, Integer>> sleepers;
	private final Pair<List<PieceProperty>, List<PieceProperty>> rails;
	private final float spacer;
	private final List<PieceProperty> spikes;

	public TrackGeometry(EnumRailway railway, EnumTrackShape shape, int scalarA, int scalarB, boolean mirrored, BlockPos pos){
		this(railway, shape, scalarA, scalarB, mirrored, UtilTrackGeometry.getSeed(pos));
	}

	public TrackGeometry(EnumRailway railway, EnumTrackShape shape, int scalarA, int scalarB, boolean mirrored, int seed){
		this.railway = railway;
		this.shape = shape;
		this.scalarA = scalarA;
		this.scalarB = scalarB;
		this.mirrored = mirrored;
		sleepers = UtilTrackGeometry.getSleepers(railway, shape, scalarA, scalarB, mirrored, UtilTrackGeometry.getGenerator(seed));
		rails = UtilTrackGeometry.getRails(railway, shape, scalarA, scalarB, mirrored);
		if(shape == EnumTrackShape.CIRCULAR || shape == EnumTrackShape.SWITCH_CIRCULAR || shape == EnumTrackShape.SWITCH_WYE)
			spacer = UtilTrackGeometry.getCircularGap(scalarA+0.5F, EnumDiagonal.byOrdinal(scalarB).getRadian());
		else spacer = 0F;
        spikes = new ArrayList<>();
//		spikes = UtilTrackGeometry.generateSpikes(sleepers, rails);
	}

	public List<Pair<PieceProperty, Integer>> getSleepers(){
		return sleepers;
	}

	public Pair<List<PieceProperty>, List<PieceProperty>> getRails(){
		return rails;
	}

	public float getSpacer(){
		return spacer;
	}

	public EnumRailway getRailway(){
		return railway;
	}

	public EnumTrackShape getShape(){
		return shape;
	}

	public int getScalarA(){
		return scalarA;
	}

	public int getScalarB(){
		return scalarB;
	}

	public boolean isMirrored(){
		return mirrored;
	}

	public List<PieceProperty> getSpikes(){
		return spikes;
	}
}
