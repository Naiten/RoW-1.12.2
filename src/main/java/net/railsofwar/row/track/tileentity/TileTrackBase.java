package net.railsofwar.row.track.tileentity;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.enumeration.EnumTrackState;

import javax.annotation.Nullable;

public abstract class TileTrackBase extends TileEntity{
	public EnumTrackShape shape = EnumTrackShape.STRAIGHT;
	public int scalarA = 4;
	public int scalarB = 0;
	public boolean mirrored = false;
	public EnumRailway railway = EnumRailway.RW750REGULAR;
	public EnumTrackState trackState = EnumTrackState.MARKUP;

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag){
		tag.setString("shape", this.shape.getName());
		tag.setInteger("scalarA", this.scalarA);
		tag.setInteger("scalarB", this.scalarB);
		tag.setBoolean("mirrored", this.mirrored);
		if (this.railway != null) tag.setString("railway", this.railway.getName());
		tag.setString("trackState", this.trackState.getName());
		return super.writeToNBT(tag);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag){
		this.shape = EnumTrackShape.byName(tag.getString("shape"));
		this.scalarA = tag.getInteger("scalarA");
		this.scalarB = tag.getInteger("scalarB");
		this.mirrored = tag.getBoolean("mirrored");
		this.railway = EnumRailway.byNameSafely(tag.getString("railway"));
		this.trackState = EnumTrackState.byNameSafely(tag.getString("trackState"));
		//this.geometry = new TrackGeometry(railway, shape, scalarA, mirrored, pos);
		super.readFromNBT(tag);
	}

	@Override
	public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox(){
		return INFINITE_EXTENT_AABB;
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
