package net.railsofwar.row.track.enumeration;

public enum EnumGauge{
	G500("500mm", 8f / 16), // Decauville
	G750("750mm", 12f / 16), // 750 mm, Bosnian, 2'6"
	G1000("1000mm", 16f / 16), // Cape (3'6")
	G1250("1250mm", 20f / 16), // Scotch (4'6")
	G1500("1500mm", 24f / 16), // Standard
	G1750("1750mm", 28f / 16), // Iberian, Indian (5'6")
	G2000("2000mm", 32f / 16), // Brunel (7')
	G2250("2250mm", 36f / 16), // ???
	G2500("2500mm", 40f / 16), // ???
	G2750("2750mm", 44f / 16), // ???
	G3000("3000mm", 48f / 16); // Breitspurbahn

	private final String name;
	private final float gauge;

	EnumGauge(String name, float gauge){
		this.name = name;
		this.gauge = gauge;
	}

	public String getName(){
		return name;
	}

	public float getWidth(){
		return gauge;
	}
}
