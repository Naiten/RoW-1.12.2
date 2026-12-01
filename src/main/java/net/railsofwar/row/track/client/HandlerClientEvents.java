package net.railsofwar.row.track.client;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.obj.OBJLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.client.EmptyBakedModel;
import net.railsofwar.row.industry.RoWIndustry;
import net.railsofwar.row.industry.block.BlockCanisterPallet;
import net.railsofwar.row.industry.client.ModelsIndustry;
import net.railsofwar.row.industry.client.bakedmodel.ModelCanisterPallet;
import net.railsofwar.row.stock.client.ModelsStock;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.block.BlockPointer;
import net.railsofwar.row.track.block.BlockTrackBase;
import net.railsofwar.row.track.block.BlockTrackGag;
import net.railsofwar.row.track.client.bakedmodel.ModelTheodolite;
import net.railsofwar.row.track.client.bakedmodel.ModelTrack;
import net.railsofwar.row.track.client.bakedmodel.ModelTrackGag;
import net.railsofwar.row.track.client.tesr.RenderPointer;
import net.railsofwar.row.track.client.tesr.RenderTheodoliteBase;
import net.railsofwar.row.track.client.tesr.RenderTrack;
import net.railsofwar.row.track.client.tesr.RenderTrackGag;
import net.railsofwar.row.track.tileentity.TilePointer;
import net.railsofwar.row.track.tileentity.TileTheodolite;
import net.railsofwar.row.track.tileentity.TileTrackBase;
import net.railsofwar.row.track.tileentity.TileTrackGag;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(Side.CLIENT)
public class HandlerClientEvents{
	private static StateMapperBase mapper = new StateMapperBase(){
		@Override
		protected ModelResourceLocation getModelResourceLocation(IBlockState iBlockState){
			if(iBlockState.getBlock() instanceof BlockTrackBase)
				return ModelTrack.modelResourceLocation;
			else if(iBlockState.getBlock() instanceof BlockTrackGag)
				return ModelTrackGag.modelResourceLocation;
			else if(iBlockState.getBlock() instanceof BlockCanisterPallet)
				return ModelCanisterPallet.modelResourceLocation;
			else if(iBlockState.getBlock() instanceof BlockPointer)
				return ModelCanisterPallet.modelResourceLocation;
			return null;
		}
	};

	@SubscribeEvent
	public static void on(ModelRegistryEvent e){
		OBJLoader.INSTANCE.addDomain(RoW.modID);
		ModelLoader.setCustomStateMapper(RoWTracks.blockTrackSWNE, mapper);
		ModelLoader.setCustomStateMapper(RoWTracks.blockPointer, mapper);
		ModelLoader.setCustomStateMapper(RoWTracks.blockTurntable, mapper);
		ModelLoader.setCustomStateMapper(RoWIndustry.blockCanister, mapper);
		ModelLoader.setCustomModelResourceLocation(RoWIndustry.itemCanister, 0, new ModelResourceLocation(new ResourceLocation(RoW.modID, "item"+RoWIndustry.blockCanister.getName()), "inventory"));
		ClientRegistry.bindTileEntitySpecialRenderer(TileTheodolite.class, new RenderTheodoliteBase());
		ClientRegistry.bindTileEntitySpecialRenderer(TilePointer.class, new RenderPointer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileTrackBase.class, new RenderTrack());
		ClientRegistry.bindTileEntitySpecialRenderer(TileTrackGag.class, new RenderTrackGag());
	}

	@SubscribeEvent
	public static void on(ModelBakeEvent e){
		e.getModelRegistry().putObject(ModelTrack.modelResourceLocation, new ModelTrack());
		e.getModelRegistry().putObject(ModelTrackGag.modelResourceLocation, new ModelTrackGag());
		e.getModelRegistry().putObject(ModelTheodolite.modelResourceLocation, new ModelTheodolite());
		e.getModelRegistry().putObject(ModelCanisterPallet.modelResourceLocation, new ModelCanisterPallet());
		e.getModelRegistry().putObject(EmptyBakedModel.mrl, new EmptyBakedModel());
		ModelsTrack.init();
		ModelsTrack.onBake();
		ModelsStock.onBake();
	}

	@SubscribeEvent
	public static void on(TextureStitchEvent.Pre e){
		e.getMap().registerSprite(new ResourceLocation(ModelsTrack.TLTrack));
		e.getMap().registerSprite(new ResourceLocation(ModelsTrack.TLTurntable));
		e.getMap().registerSprite(new ResourceLocation(ModelsTrack.TLTrackDamageSprite));
		e.getMap().registerSprite(new ResourceLocation(ModelsTrack.TLPointer));
		e.getMap().registerSprite(new ResourceLocation(ModelsTrack.TLPixelOpacity50));
		e.getMap().registerSprite(new ResourceLocation(ModelsTrack.TLPixelOpacity100));
		e.getMap().registerSprite(new ResourceLocation(ModelsTrack.TLDummy));
		e.getMap().registerSprite(new ResourceLocation(ModelsIndustry.TLCanister));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txOv));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txOvWheelset));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txKof));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txFowler));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txUpnor));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txShay));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txMinelok));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txLights));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txCoupler));
        e.getMap().registerSprite(new ResourceLocation(ModelsStock.txCouplerLNP));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txWheelset12));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txWheelset10));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txBogie));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txFlatbed));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txGuterwagen));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txIII2L8));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txSpinecar));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txSpinecarLogs));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txMinecart));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txMinecartWheelset));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txPersonenwagen));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txFeldbahnwagen));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txPlatformwagen));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txBrigadetender));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txBrigadelok));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txUnterwagen));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txBoxcar1));
		e.getMap().registerSprite(new ResourceLocation(ModelsStock.txBoxcar2));
	}
}