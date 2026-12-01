package net.railsofwar.row.track.tileentity;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.MathHelper;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;

import static net.railsofwar.row.common.math.UtilMath.inp;

public class TileTurntable extends TileTrackSWNE implements ITickable{
	public float azimuth = 0f;
	public float azimuthPrev = 0f;
	public EnumDirectionSWNE target = EnumDirectionSWNE.SOUTH;
	public byte cooldown;

	public TileTurntable(){
	}

	public void step(boolean clockwise){
		if(cooldown == 0){
			target = clockwise ? target.getCW() : target.getCCW();
			cooldown = getCooldownMax();
		}
	}

	public byte getCooldownMax(){
		return (byte)(2 * getLockSteps() + getTurnSteps());
	}

	public byte getLockSteps(){
		return 10;
	}

	public byte getTurnSteps(){
		return 80;
	}

	public float getAzimuthIncrement(){
		return 90f / getTurnSteps();
	}

	public float getLockAngle(float partial){
		if(cooldown == 0) return 0f;
		if(cooldown > getLockSteps()+getTurnSteps()){
			float i = inp(cooldown, cooldown+1, partial);
			return getLockAngleMax() * (1f - (i - getLockSteps() - getTurnSteps()) / getLockSteps());
		}else if(cooldown > getLockSteps()){
			return getLockAngleMax();
		}else if(cooldown > 0){
			float i = inp(cooldown-1, cooldown, partial);
			return getLockAngleMax() * i / getLockSteps();

		}
		return 0f;
//		float i = inp(cooldown, cooldown+1, partial);
//		return cooldown >= getTurnSteps() ? getLockAngleMax() * (1f - (i - getTurnSteps()) / getLockSteps()) : getLockAngleMax();
	}

	public float getLockAngleMax(){
		return 180f;
	}

	@Override
	public void update(){
		if(cooldown >= 1){
			cooldown--;
			azimuthPrev = azimuth;
			float azTarget = target.getAzimuth();
			if(cooldown > getLockSteps() && cooldown <= getLockSteps()+getTurnSteps()){
				float d = MathHelper.wrapDegrees(azTarget-azimuth);
				if(d > 0){
					azimuth += getAzimuthIncrement();
				}else{
					azimuth += -getAzimuthIncrement();
				}
			}
//			if(world.isRemote){
//				System.out.println("c "+cooldown);
//			}
		}else{
			cooldown = 0;
			azimuthPrev = azimuth = target.getAzimuth();
		}
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag){
		tag.setByte("target", (byte) target.ordinal());
		tag.setByte("cooldown", cooldown);
		tag.setFloat("azimuth", azimuth);
		tag.setFloat("azimuthPrev", azimuthPrev);
		return super.writeToNBT(tag);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag){
		target = EnumDirectionSWNE.getFront(tag.getByte("target"));
		cooldown = tag.getByte("cooldown");
		azimuth = tag.getFloat("azimuth");
		azimuthPrev = tag.getFloat("azimuthPrev");
		super.readFromNBT(tag);
	}
}
