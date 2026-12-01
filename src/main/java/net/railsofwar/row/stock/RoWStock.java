package net.railsofwar.row.stock;

import net.minecraft.item.Item;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.IForgeRegistry;
import net.railsofwar.row.RoW;
import net.railsofwar.row.stock.client.renderfleet.*;
import net.railsofwar.row.stock.core.EntityDismount;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.fleet.car.*;
import net.railsofwar.row.stock.fleet.loco.*;
import net.railsofwar.row.stock.item.ItemButtonSync;
import net.railsofwar.row.stock.item.ItemPrybar;
import net.railsofwar.row.stock.item.ItemStock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RoWStock{
	public static SimpleNetworkWrapper network;
	public static List<Item> itemsStock;

	private enum StockPiece{
		LocoKof("Kof", Collections.singletonList("md DAYdiecast"), LocoKof.class),
		LocoShay("Shay", Arrays.asList("md Naiten", "tx DAYdiecast", "sp LÖÖPS"), LocoShay.class),
		LocoFowler("Fowler", Arrays.asList("md Naiten", "tx DAYdiecast"), LocoFowler.class),
		LocoMinelok("Minelok", Arrays.asList("md FrozeRain", "tx FrozeRain, DAYdiecast"), LocoMinelok.class),
		LocoUpnor("Upnor", Collections.singletonList("md Qweeqkk"), LocoUpnor.class),
		LocoBrigadelok("Brigadelok", Arrays.asList("md Moru_93", "sp LÖÖPS"), LocoBrigadelok.class),
		CarGuterwagen("Guterwagen", Arrays.asList("md DAYdiecast", "sp LÖÖPS"), CarGuterwagen.class),
		CarGuterwagenBrems("GuterwagenBrems", Arrays.asList("md DAYdiecast", "sp LÖÖPS"), CarGuterwagenBrems.class),
		CarGuterwagenBremserhaus("GuterwagenBremserhaus", Arrays.asList("md DAYdiecast", "sp LÖÖPS"), CarGuterwagenBremserhaus.class),
		CarBoxcar("Boxcar", Collections.singletonList("md FrozeRain"), CarBoxcar.class),
		CarIII2L8("III2L8", Collections.singletonList("md DAYdiecast"), CarIII2L8.class),
		CarSpinecar("Spinecar", Arrays.asList("md Naiten", "tx DAYdiecast"), CarSpinecar.class),
		CarFlatbed("Flatbed", Collections.singletonList("md DAYdiecast"), CarFlatbed.class),
		CarMinecart("Minecart", Collections.singletonList("md DAYdiecast"), CarMinecart.class),
		CarBrigadetender("Brigadetender", Arrays.asList("md Moru_93", "sp LÖÖPS"), CarBrigadetender.class),
		CarPersonenwagen("Personenwagen", Arrays.asList("md Moru_93", "sp LÖÖPS"), CarPersonenwagen.class),
		CarFeldbahnwagen("Feldbahnwagen", Arrays.asList("md Moru_93", "sp LÖÖPS"), CarFeldbahnwagen.class),
		CarPlatformwagen("Platformwagen", Arrays.asList("md Moru_93", "sp LÖÖPS"), CarPlatformwagen.class);

		private final String name;
		private final List<String> tips;
		private final Class<? extends RollingStock> classStock;

		<T extends RollingStock> StockPiece(String name, List<String> tips, Class<T> classStock){
			this.name = name;
			this.tips = tips;
			this.classStock = classStock;
		}
	}

	public static final ItemPrybar prybar = new ItemPrybar();
	public static final ItemButtonSync buttonSyncStock = new ItemButtonSync();

	static{
		itemsStock = new ArrayList<>();
		for(StockPiece piece : StockPiece.values())
			itemsStock.add(new ItemStock(RoW.getEntityName(piece.classStock), piece.tips, piece.classStock));
	}

	@SideOnly(Side.CLIENT)
	public static void preInitClient(){
		register(LocoKof.class, RenderKof::new);
		register(LocoMinelok.class, RenderMinelok::new);
		register(LocoFowler.class, RenderFowler::new);
		register(LocoShay.class, RenderShay::new);
		register(LocoUpnor.class, RenderUpnor::new);
		register(LocoBrigadelok.class, RenderBrigadelok::new);
		register(CarFlatbed.class, RenderFlatbed::new);
		register(CarGuterwagen.class, RenderGuterwagen::new);
		register(CarGuterwagenBrems.class, RenderGuterwagen::new);
		register(CarGuterwagenBremserhaus.class, RenderGuterwagen::new);
		register(CarIII2L8.class, RenderIII2L8::new);
		register(CarSpinecar.class, RenderSpinecar::new);
		register(CarMinecart.class, RenderMinecart::new);
		register(CarPersonenwagen.class, RenderPersonenwagen::new);
		register(CarFeldbahnwagen.class, RenderFeldbahnwagen::new);
		register(CarPlatformwagen.class, RenderPlatformwagen::new);
		register(CarBrigadetender.class, RenderBrigadetender::new);
		register(CarBoxcar.class, RenderBoxcar::new);
	}

	private static <T extends RollingStock> void register(Class<T> classStock, IRenderFactory<? super T> factory){
		RenderingRegistry.registerEntityRenderingHandler(classStock, factory);
	}

	public static void init(){
		network = NetworkRegistry.INSTANCE.newSimpleChannel("rowStock");
		for(StockPiece piece : StockPiece.values()) RoW.instance.registerEntity(piece.classStock, 180, 1, true);
		RoW.instance.registerEntity(EntityDismount.class, 16, 1, false);
	}

	public static void registerItems(IForgeRegistry<Item> registry){
		for(Item itemStock : itemsStock) registry.register(itemStock);
		registry.register(prybar);
		registry.register(buttonSyncStock);
	}
}
