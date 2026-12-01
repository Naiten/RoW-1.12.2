package net.railsofwar.row;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class ProxyServer{

	public void preInit(FMLPreInitializationEvent e){
	}

	public void init(FMLInitializationEvent event){
	}

	public void postInit(FMLPostInitializationEvent event){
	}

	public World getWorldFromPacketCtx(MessageContext ctx){
		return ctx.getServerHandler().player.getServerWorld();
	}

	public void playSound(MovingSound sound){
	}

	public void stopSound(MovingSound sound){
	}

	public void doWarn(){}


//	Map<Integer, Map<Integer, RollingStock>> getStockDimensionalMap(){
//		return stockDimensionalMapServer;
//	}
}
