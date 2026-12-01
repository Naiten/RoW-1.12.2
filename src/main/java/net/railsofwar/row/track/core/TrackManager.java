package net.railsofwar.row.track.core;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.packets.PacketSendTrackData;

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class TrackManager extends WorldSavedData{
	public static final String nameBase = "row_tracks";
	// Mapping that contains master track with list of children.
	// Master track is included in this list and is always the first element.
	// piece = List<BlockPos>, piece[0] = origin BlockPos (master track)
	private CopyOnWriteArrayList<CopyOnWriteArrayList<BlockPos>> pieces = new CopyOnWriteArrayList<>();

	public TrackManager(String name){
		this();
	}

	public TrackManager(){
		super(nameBase);
	}

	/* ********** Add / Remove ********** */

	// Add part at @pos to the piece starting at @origin
	public void addPart(World world, BlockPos origin, BlockPos posIn){
		for(List<BlockPos> piece : pieces)
			for(BlockPos pos : piece)
				if(pos.equals(posIn))
					return;

		//Next, check if master track entry is present.
		//If not present add in new entries.
		int id = getPieceID(origin);
		if(id == -1){
			id = pieces.size();
			pieces.add(id, new CopyOnWriteArrayList<>());
			pieces.get(id).add(origin);
		}
		//Finally, register track.
		if(!posIn.equals(origin))
			pieces.get(id).add(posIn);
		sendPartAdded(world, origin, posIn);
	}

	public void removePiece(World world, BlockPos partPos){
		int pieceID = getPieceID(partPos);
		if(pieceID == -1 || pieceID >= pieces.size())
			return;
		List<BlockPos> piece = pieces.get(pieceID);
		if(piece != null)
			for(BlockPos pos : piece)
				if(pos != null){
					world.setBlockToAir(pos);
					world.removeTileEntity(pos);
				}
		//Finally, update mappings.
		pieces.remove(pieceID);
		sendPartDeleted(world, partPos);
	}

//	public void hardRegenAll(World world){
//		if(world.isRemote) return;
//		ArrayList<TrackDescriptor> descriptors = new ArrayList<>();
//		Iterator<ArrayList<BlockPos>> iterator = pieces.iterator();
//
//		while(iterator.hasNext()){
//			ArrayList<BlockPos> piece = iterator.next();
//			BlockPos origin = piece.get(0);
//			if(origin != null && world.getBlockState(origin).getBlock() instanceof BlockTrackSWNE){
//				TileTrackSWNE track = (TileTrackSWNE) world.getTileEntity(origin);
//				if(track != null){
//					TrackDescriptor descriptor = new TrackDescriptor(origin, track.railway, track.shape, track.scalarA, track.scalarB,
//							track.mirrored, track.trackState, track.direction);
//					descriptors.add(descriptor);
//				}
//			}
//			{
//				for(BlockPos pos : piece)
//					if(pos != null){
//						world.setBlockToAir(pos);
//						world.removeTileEntity(pos);
//					}
//				iterator.remove();
//				sendPartDeleted(world, origin);
//			}
//		}
//		sendAllPieces(world);
//		pieces = new ArrayList<>();
//		for(TrackDescriptor descriptor : descriptors)
//			descriptor.place(world);
//		sendAllPieces(world);
//	}

//	public void regen(World world, BlockPos pos){
//		if(world.isRemote) return;
//		if(pos != null && world.getBlockState(pos).getBlock() instanceof BlockTrackSWNE){
//			TileTrackSWNE track = (TileTrackSWNE) world.getTileEntity(pos);
//			if(track != null){
//				TrackDescriptor descriptor = new TrackDescriptor(pos, track.railway, track.shape, track.scalarA, track.scalarB,
//						track.mirrored, track.trackState, track.direction);
//				removePiece(world, pos);
//				descriptor.place(world);
//			}
//		}
//	}

	/* ********** Networking ********** */

	public void sendAllPieces(World world){
		this.markDirty();
		if(!world.isRemote){
			for(List<BlockPos> piece : pieces){
				for(int j = 0; j < piece.size(); ++j){
					RoWTracks.network.sendToAll(new PacketSendTrackData(piece.get(0), piece.get(j)));
				}
			}
		}

	}

	private void sendPartAdded(World world, BlockPos origin, BlockPos part){
		this.markDirty();
		if(!world.isRemote){
			RoWTracks.network.sendToAll(new PacketSendTrackData(origin, part));
		}
	}

	private void sendPartDeleted(World world, BlockPos origin){
		this.markDirty();
		if(!world.isRemote){
			RoWTracks.network.sendToAll(new PacketSendTrackData(origin));
		}
	}

	public void notifyPiece(World world, BlockPos partPos){
		int pieceID = getPieceID(partPos);
		if(pieceID == -1)
			return;
		List<BlockPos> piece = pieces.get(pieceID);
		for(BlockPos pos : piece)
			world.notifyNeighborsOfStateChange(pos, world.getBlockState(pos).getBlock(), true);
	}

	/* ********** Relations logic ********** */

	// a way with getter and iterator
	/*
	public int getPieceID(BlockPos partPos){
		for(int i = 0; i < pieces.size(); i++){
			if(pieces.get(i).indexOf(partPos) != -1)
				return i;
		}
		return -1;
	}
	*/

	// a way using just the iterators
	public int getPieceID(BlockPos partPos){
		int i = 0;
		for(CopyOnWriteArrayList<BlockPos> piece : pieces)
			if(piece.indexOf(partPos) != -1) return i;
			else i++;
		return -1;
	}

	// old way
/*	public int getPieceID(BlockPos partPos){
		for(int i = 0; i < pieces.size(); i++)
			for(BlockPos pos : pieces.get(i))
				if(partPos.equals(pos))
					return i;
		return -1;
	}*/

	@Nullable
	public BlockPos getPieceOrigin(BlockPos partPos){
		int pieceID = getPieceID(partPos);
		if(pieceID != -1)
			return pieces.get(pieceID).get(0);
		return null;
	}

	public List<BlockPos> getAllParts(){
		List<BlockPos> allParts = new CopyOnWriteArrayList<>();
		for(List<BlockPos> piece : pieces)
			allParts.addAll(piece);
		return allParts;
	}

	public static String getDimensionalName(int id){
		return nameBase+id;
	}

	/* ********** Save / Load ********** */

	public static final String piece_name = "piece_";
	public static final String pieces_count = "pieces_count";

	@Override
	public void readFromNBT(NBTTagCompound tag){
		int piecesCount = tag.getInteger(pieces_count);
		pieces = new CopyOnWriteArrayList<>();
		for(int i = 0; i < piecesCount; i++){
			int[] pieceCoords = tag.getIntArray(piece_name+i);
			CopyOnWriteArrayList<BlockPos> piece = new CopyOnWriteArrayList<>();
			for(int j = 0; j < pieceCoords.length/3; ++j){
				BlockPos partPos = new BlockPos(pieceCoords[3*j], pieceCoords[3*j+1], pieceCoords[3*j+2]);
				piece.add(partPos);
			}
			pieces.add(piece);
		}
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag){
		tag.setInteger(pieces_count, pieces.size());
		for(int i = 0; i < pieces.size(); ++i){
			List<BlockPos> piece = pieces.get(i);
			int[] coordinates = new int[3*piece.size()];
			for(int j = 0; j < piece.size(); ++j){
				coordinates[3*j] = piece.get(j).getX();
				coordinates[3*j+1] = piece.get(j).getY();
				coordinates[3*j+2] = piece.get(j).getZ();
			}
			tag.setIntArray(piece_name+i, coordinates);
		}
		return tag;
	}
}
