package net.railsofwar.row.industry.client;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModel;

import static net.railsofwar.row.common.client.util.UtilModels.loadModel;

public class ModelsIndustry{
	public static IModel canister = null;

	private static final ResourceLocation RLCanister = new ResourceLocation("row:block/canister.obj");

	public static final String TLCanister = "row:block/canister";

	public static void init(){
		canister = loadModel(RLCanister, TLCanister);
	}
}
