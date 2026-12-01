package net.railsofwar.row.track.tileentity;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.railsofwar.row.track.enumeration.EnumTrackShape;

import javax.annotation.Nullable;

public class TileTheodolite extends TileEntity{

	public EnumTrackShape shape = EnumTrackShape.STRAIGHT;
	public int scalarA = 4;
	public boolean mirrored = false;

	public TileTheodolite(){
	}

	@Override
	public boolean shouldRenderInPass(int pass){
		return pass == 1;
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag){
		tag.setString("shape", this.shape.getName());
		tag.setInteger("scalarA", this.scalarA);
		tag.setBoolean("mirrored", this.mirrored);
		return super.writeToNBT(tag);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag){
		this.shape = EnumTrackShape.byName(tag.getString("shape"));
		this.scalarA = tag.getInteger("scalarA");
		this.mirrored = tag.getBoolean("mirrored");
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
