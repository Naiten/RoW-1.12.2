package net.railsofwar.row.track.util;

import com.sun.javafx.geom.Vec3f;

public class PieceProperty{
	// pos x, y, z
	private final float pX;
	private final float pY;
	private final float pZ;
	// scale x, y, z
	private final float sX;
	private final float sY;
	private final float sZ;
	// rotations in degrees
	private final float azimuth;
    private final float pitch;
	private final float roll;

	public PieceProperty(float pX, float pY, float pZ,
						 float sX, float sY, float sZ,
						 float azimuth, float pitch, float roll){
		this.pX = pX;
		this.pY = pY;
		this.pZ = pZ;
		this.sX = sX;
		this.sY = sY;
		this.sZ = sZ;
		this.azimuth = azimuth;
        this.pitch = pitch;
		this.roll = roll;
	}

	public static PieceProperty byPos(float pX, float pY, float pZ){
		return new PieceProperty(pX, pY, pZ, 1F, 1F, 1F, 0F, 0F, 0F);
	}

	public static PieceProperty byPosAndScales(float pX, float pY, float pZ, float sX, float sY, float sZ){
		return new PieceProperty(pX, pY, pZ, sX, sY, sZ, 0F, 0F, 0F);
	}

	public static PieceProperty byPosAndAngles(float pX, float pY, float pZ,
											   float azimuth, float altitude, float roll){
		return new PieceProperty(pX, pY, pZ, 1F, 1F, 1F, azimuth, altitude, roll);
	}

	public Vec3f getPos(){
		return new Vec3f(pX, pY, pZ);
	}

	public Vec3f getNormal(){
		return new Vec3f(
                (float) (Math.sin(-Math.toRadians(azimuth)) * Math.cos(Math.toRadians(pitch))),
                (float) Math.sin(Math.toRadians(pitch)),
                (float) (Math.cos(-Math.toRadians(azimuth)) * Math.cos(Math.toRadians(pitch)))
		);
	}

	public float getPX(){
		return pX;
	}

	public float getPY(){
		return pY;
	}

	public float getPZ(){
		return pZ;
	}

	public float getSX(){
		return sX;
	}

	public float getSY(){
		return sY;
	}

	public float getSZ(){
		return sZ;
	}

	public float getAzimuth(){
		return azimuth;
	}

    public float getPitch() {
        return pitch;
	}

	public float getRoll(){
		return roll;
	}
}
