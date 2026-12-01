package net.railsofwar.row.track.tileentity;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;

import javax.annotation.Nullable;

public class TilePointer extends TileEntity implements ITickable{
	public EnumDirectionSWNE direction = EnumDirectionSWNE.SOUTH;
	public boolean mirrored = false;
	public boolean attached = false;
	public boolean right = false;
	public float offset = 0;

	public TilePointer(){
	}

	@Override
	public void update(){
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag){
		tag.setByte("direction", (byte) direction.ordinal());
		tag.setBoolean("mirrored", mirrored);
		tag.setBoolean("attached", attached);
		tag.setBoolean("right", right);
		tag.setFloat("offset", offset);
		return super.writeToNBT(tag);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag){
		direction = EnumDirectionSWNE.getFront(tag.getByte("direction"));
		this.mirrored = tag.getBoolean("mirrored");
		this.attached = tag.getBoolean("attached");
		this.right = tag.getBoolean("right");
		this.offset = tag.getFloat("offset");
		super.readFromNBT(tag);
	}

	@Override
	public NBTTagCompound getUpdateTag(){
		return this.writeToNBT(new NBTTagCompound());
	}

	@Nullable
	public SPacketUpdateTileEntity getUpdatePacket(){
		return new SPacketUpdateTileEntity(this.pos, 0, this.getUpdateTag());
	}

	@Override
	public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt){
		readFromNBT(pkt.getNbtCompound());
		world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
	}
}
