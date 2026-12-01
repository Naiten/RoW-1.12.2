package net.railsofwar.row.track.tileentity;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class TileTrackGag extends TileEntity{
	@Override
	public boolean shouldRenderInPass(int pass){
		return pass == 1;
	}

	@SideOnly(Side.CLIENT)
	public double getMaxRenderDistanceSquared(){
		return 65536D;
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag){
		return super.writeToNBT(tag);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag){
		super.readFromNBT(tag);
	}
}