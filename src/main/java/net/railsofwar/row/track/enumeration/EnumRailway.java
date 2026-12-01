package net.railsofwar.row.track.enumeration;

import com.google.common.collect.Maps;

import javax.annotation.Nullable;
import java.util.Map;

import static net.railsofwar.row.track.enumeration.EnumGauge.*;

public enum EnumRailway{
	RW750IDEAL1000("750-ideal-1000", 0, G750, EnumRailProfile.RP750REGULAR,
			1f / 16, 1000, 24, 0F, 0F, 0F),
	RW750IDEAL2000("750-ideal-2000", 1, G750, EnumRailProfile.RP750REGULAR,
			1f / 16, 2000, 24, 0F, 0F, 0F),
	RW750REGULAR("750-regular", 2, G750, EnumRailProfile.RP750REGULAR,
			1f / 16, 1840, 24, 0.6f / 16, 0.6f / 16, 2),
	RW750STAGGERED("750-staggered", 3, G750, EnumRailProfile.RP750REGULAR,
			1f / 16, 1440, 24, 1f / 16, 1.5f / 16, 5),
	RW750MINING("750-mining", 4, G750, EnumRailProfile.RP750REGULAR,
			1f / 16, 800, 24, 1.5f / 16, 1.625f / 16, 9),

	RW500REGULAR("500-regular", 5, G500, EnumRailProfile.RP750REGULAR,
			1f / 16, 1440, 20, 0.6f / 16, 0.6f / 16, 2),

	RW1000REGULAR("1000-regular", 6, G1000, EnumRailProfile.RP750REGULAR,
			1f / 16, 1440, 30, 0.6f / 16, 0.6f / 16, 2),

	RW1500REGULAR("1500-regular", 7, G1500, EnumRailProfile.RP750REGULAR,
			1f / 16, 1200, 40, 0.6f / 16, 0.6f / 16, 2),

	RW2000REGULAR("2000-regular", 8, G2000, EnumRailProfile.RP750REGULAR,
			1f / 16, 1200, 48, 0.6f / 16, 0.6f / 16, 2),

	RW3000REGULAR("3000-regular", 9, G3000, EnumRailProfile.RP750REGULAR,
			1f / 16, 1200, 64, 0.6f / 16, 0.6f / 16, 2);

	private final String name;
	private final int index;
	private final EnumGauge gauge;
	private final EnumRailProfile railProfile;
	private final float railFootRaise;
	private final int density;
	private final int sleeperWidth;
	private final float tolAxial;
	private final float tolTransverse;
	private final float tolAngular;

	private static final EnumRailway[] VALUES = new EnumRailway[EnumRailway.values().length];
	private static final Map<String, EnumRailway> NAME_LOOKUP = Maps.newHashMap();

	EnumRailway(String name, int index, EnumGauge gauge, EnumRailProfile railProfile, float railFootRaise, int density, int sleeperWidth,
				float tolAxial, float tolTransverse, float tolAngular){
		this.name = name;
		this.index = index;
		this.gauge = gauge;
		this.railProfile = railProfile;
		this. railFootRaise = railFootRaise;
		this.density = density;
		this.sleeperWidth = sleeperWidth;
		this.tolAxial = tolAxial;
		this.tolTransverse = tolTransverse;
		this.tolAngular = tolAngular;
	}

	public String getName(){
		return name;
	}

	public int getIndex(){
		return index;
	}

	public EnumGauge getGauge(){
		return gauge;
	}

	public EnumRailProfile getRailProfile(){
		return railProfile;
	}

	public int getDensity(){
		return density;
	}

	public float getTolAxial(){
		return tolAxial;
	}

	public float getTolTransverse(){
		return tolTransverse;
	}

	public float getTolAngular(){
		return tolAngular;
	}

	public int getSleeperWidth(){
		return sleeperWidth;
	}

	public float getTopOfRail(){
		return railFootRaise + railProfile.getWorkingHeight();
	}

	public static EnumRailway byIndex(int index){
		return VALUES[index%values().length];
	}

	@Nullable
	public static EnumRailway byName(@Nullable String name){
		return name == null ? null : NAME_LOOKUP.get(name.toLowerCase());
	}

	public static EnumRailway byNameSafely(@Nullable String name){
		return name == null ? RW750REGULAR : NAME_LOOKUP.get(name.toLowerCase());
	}

	static{
		for(EnumRailway railway : values()){
			VALUES[railway.index] = railway;
			NAME_LOOKUP.put(railway.getName().toLowerCase(), railway);
		}
	}
}
