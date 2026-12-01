package net.railsofwar.row.track.tileentity;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ITickable;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;

// todo separate switch TE into another class, remove tickable from this one
// also, a separate block for switches
// also, replace instanceof SWNE with Base
public class TileTrackSWNE extends TileTrackBase implements ITickable{
	public EnumDirectionSWNE direction = EnumDirectionSWNE.SOUTH;
	public boolean activated = false;
	public boolean fast = false;
	public byte progress = 0;

	@Override
	public boolean shouldRenderInPass(int pass){
		return pass == 0;
	}

	@SideOnly(Side.CLIENT)
	public double getMaxRenderDistanceSquared(){
		return 65536D;
	}

	@Override
	public void update(){
		if(activated) if(progress < 20) progress += fast ? 6 : 1;
		else progress = 20;
		else if(progress > 0) progress -= fast ? 6 : 1;
		else progress = 0;
		if(progress <= 0 || progress >= 20) fast = false;
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag){
		tag.setString("direction", direction.getName());
		tag.setBoolean("activated", activated);
		tag.setByte("progress", progress);
		return super.writeToNBT(tag);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag){
		this.direction = EnumDirectionSWNE.byNameSafely(tag.getString("direction"));
		this.activated = tag.getBoolean("activated");
		this.progress = tag.getByte("progress");
		super.readFromNBT(tag);
	}
}