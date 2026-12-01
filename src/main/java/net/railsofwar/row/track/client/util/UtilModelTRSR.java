package net.railsofwar.row.track.client.util;

import com.google.common.collect.Lists;
import net.minecraftforge.client.model.obj.OBJModel;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.common.model.TRSRTransformation;

import javax.vecmath.Quat4f;
import javax.vecmath.Vector3f;

public class UtilModelTRSR{

	public static IModelState st(){
		return new OBJModel.OBJState(Lists.newArrayList(OBJModel.Group.ALL), true,
				new TRSRTransformation(null, null, null, null));
	}

	public static IModelState stateT(Vector3f t){
		return new OBJModel.OBJState(Lists.newArrayList(OBJModel.Group.ALL), true,
				new TRSRTransformation(t, null, null, null));
	}

	public static IModelState stateTR(Vector3f t, Quat4f rot){
		return new OBJModel.OBJState(Lists.newArrayList(OBJModel.Group.ALL), true,
				new TRSRTransformation(t, rot, null, null));
	}

	public static IModelState stateTRS(Vector3f t, Quat4f rot, Vector3f s){
		return new OBJModel.OBJState(Lists.newArrayList(OBJModel.Group.ALL), true,
				new TRSRTransformation(t, rot, s, null));
	}

	public static IModelState stateTRSR(Vector3f t, Quat4f rotA, Vector3f s, Quat4f rotB){
		return new OBJModel.OBJState(Lists.newArrayList(OBJModel.Group.ALL), true,
				new TRSRTransformation(t, rotA, t, rotB));
	}

	public static IModelState stateTS(Vector3f t, Vector3f s){
		return new OBJModel.OBJState(Lists.newArrayList(OBJModel.Group.ALL), true,
				new TRSRTransformation(t, null, s, null));
	}

	public static IModelState stateTSR(Vector3f t, Vector3f s, Quat4f rotB){
		return new OBJModel.OBJState(Lists.newArrayList(OBJModel.Group.ALL), true,
				new TRSRTransformation(t, null, s, rotB));
	}

	public static IModelState stateR(Quat4f rot){
		return new OBJModel.OBJState(Lists.newArrayList(OBJModel.Group.ALL), true,
				new TRSRTransformation(null, rot, null, null));
	}

	public static Vector3f tern(float tx, float ty, float tz){
		return new Vector3f(tx, ty, tz);
	}

	public static Quat4f rotAPR(float azimuth, float pitch, float roll){
		Quat4f rotAzimuth = new Quat4f(0, (float) -Math.sin(Math.toRadians(azimuth)/2.0F), 0, (float) Math.cos(Math.toRadians(azimuth)/2.0F));
		Quat4f rotPitch = new Quat4f((float) Math.sin(Math.toRadians(pitch)/2.0F), 0, 0, (float) Math.cos(Math.toRadians(pitch)/2.0F));
		Quat4f rotRoll = new Quat4f(0, 0, (float) Math.sin(Math.toRadians(roll)/2.0F), (float) Math.cos(Math.toRadians(roll)/2.0F));
		rotAzimuth.mul(rotPitch);
		rotAzimuth.mul(rotRoll);
		return rotAzimuth;
	}

	public static Quat4f rot(float x, float y, float z, float degrees){
		float a = (float) Math.sin(Math.toRadians(degrees)/2.0F);
		return new Quat4f(x*a, y*a, z*a, (float) Math.cos(Math.toRadians(degrees)/2.0F));
	}

	public static Quat4f rotX(float degrees){
		return new Quat4f(-1F*(float) Math.sin(Math.toRadians(degrees)/2.0F), 0F, 0F, (float) Math.cos(Math.toRadians(degrees)/2.0F));
	}

	public static Quat4f rotY(float degrees){
		return new Quat4f(0F, -1F*(float) Math.sin(Math.toRadians(degrees)/2.0F), 0F, (float) Math.cos(Math.toRadians(degrees)/2.0F));
	}

	public static Quat4f rotZ(float degrees){
		return new Quat4f(0F, 0F, -1F*(float) Math.sin(Math.toRadians(degrees)/2.0F), (float) Math.cos(Math.toRadians(degrees)/2.0F));
	}
}
