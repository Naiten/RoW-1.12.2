package net.railsofwar.row.stock.core;

import com.google.common.collect.Maps;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.ForgeChunkManager.LoadingCallback;
import net.minecraftforge.common.ForgeChunkManager.Ticket;
import net.minecraftforge.common.ForgeChunkManager.Type;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.railsofwar.row.RoW;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ChunkLoader implements LoadingCallback{
//	private String stockName;
	private Map<Entity, Ticket> stockTickets = Maps.newHashMap();
	private static Map<Block, Ticket> blockTickets = Maps.newHashMap();
	private static List<RollingStock> stockList = new ArrayList<>();

	public void ticketsLoaded(List<Ticket> tickets, World world){
		for(Ticket modTicket : tickets){
			if(modTicket.getModId().equals(RoW.modID)){
				modTicket.setChunkListDepth(1);
				if(modTicket.getType().equals(Type.ENTITY)){
					stockTickets.put(modTicket.getEntity(), modTicket);
				}//else{
//					int[] blockPos = modTicket.getModData().getIntArray("blockPos");
//					if(blockPos.length != 0){
//						ForgeChunkManager.forceChunk(modTicket, world.getChunkFromBlockCoords(blockPos[0], blockPos[2]).getChunkCoordIntPair());//
//						blockTickets.put(world.getBlock(blockPos[0], blockPos[1], blockPos[2]), modTicket);
//					}else{
//						ForgeChunkManager.releaseTicket(modTicket);
//					}
				//}
			}
		}
	}

	private void setStockTicket(Entity stock, World world){
		Ticket ticket = ForgeChunkManager.requestTicket(RoW.instance, world, Type.ENTITY);
		ticket.setChunkListDepth(1);
		ticket.bindEntity(stock);
		stockTickets.put(stock, ticket);
	}

//	public static void addBlockTicket(Block block, World world, int x, int y, int z){
//		Ticket blockTicket = ForgeChunkManager.requestTicket(RoW.instance, world, Type.NORMAL);
//		blockTicket.setChunkListDepth(1);
//		ForgeChunkManager.forceChunk(blockTicket, world.getChunkFromBlockCoords(x, z).getChunkCoordIntPair());
//		blockTicket.getModData().setIntArray("blockPos", new int[]{x, y, z});
//		blockTickets.put(block, blockTicket);
//	}
//
//	public static void removeBlockTicket(Block block){
//		if(blockTickets.containsKey(block)){
//			ForgeChunkManager.releaseTicket(blockTickets.get(block));
//			blockTickets.remove(block);
//		}
//	}

	@SubscribeEvent
	public void on(WorldEvent.Unload event){
		stockTickets.clear();
//		RoW.clearStockMap();
	}

	@SubscribeEvent
	public void on(TickEvent.WorldTickEvent event){
		stockList.clear();
		for(int i = 0; i < event.world.loadedEntityList.size(); ++i){
			Entity stock = event.world.loadedEntityList.get(i);
			if(stock instanceof RollingStock){
				stockList.add((RollingStock) stock);
				if(!event.world.isRemote){
					if(!stockTickets.containsKey(stock)){
						setStockTicket(stock, event.world);
					}else if(stock.isDead){
						ForgeChunkManager.releaseTicket(stockTickets.get(stock));
						stockTickets.remove(stock);
					}else{
						Ticket stockTicket = stockTickets.get(stock);
//						ForgeChunkManager.forceChunk(stockTicket, new ChunkCoordIntPair(stockTicket.getEntity().chunkCoordX, stockTicket.getEntity().chunkCoordZ));
						ForgeChunkManager.forceChunk(stockTicket, new ChunkPos(stockTicket.getEntity().chunkCoordX, stockTicket.getEntity().chunkCoordZ));
						stockTickets.put(stock, stockTicket);
					}
				}
			}
		}
	}
}


