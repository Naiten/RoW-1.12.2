package net.railsofwar.row.track.enumeration;

public enum EnumRailProfile{
	RP750REGULAR(EnumRailContact.RC_EXTENDED, 3f/16, 1f/16, 1f/16, 2f/16, 2f/16, 1f/16);
	private final EnumRailContact contact;
	private final float footWidth;
	private final float footHeight;
	private final float webWidth;
	private final float webHeight;
	private final float headWidth;
	private final float headHeight;

	EnumRailProfile(EnumRailContact contact, float footWidth, float footHeight, float webWidth, float webHeight, float headWidth, float headHeight){
		this.contact = contact;
		this.footWidth = footWidth;
		this.footHeight = footHeight;
		this.webWidth = webWidth;
		this.webHeight = webHeight;
		this.headWidth = headWidth;
		this.headHeight = headHeight;
	}

	public EnumRailContact getContact(){
		return contact;
	}

	public float getFootWidth(){
		return footWidth;
	}

	public float getFootHeight(){
		return footHeight;
	}

	public float getWebWidth(){
		return webWidth;
	}

	public float getWebHeight(){
		return webHeight;
	}

	public float getHeadWidth(){
		return headWidth;
	}

	public float getHeadHeight(){
		return headHeight;
	}

	public float getWorkingHeight(){
		return footHeight+(contact == EnumRailContact.RC_EXTENDED ? webHeight+headHeight : 0);
	}
}
