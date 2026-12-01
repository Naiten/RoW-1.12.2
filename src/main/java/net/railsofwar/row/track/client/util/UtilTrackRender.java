package net.railsofwar.row.track.client.util;

import net.minecraftforge.client.model.IModel;
import net.minecraftforge.common.model.IModelState;
import net.railsofwar.row.track.client.ModelsTrack;
import net.railsofwar.row.track.enumeration.EnumRailway;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Map;

import static net.railsofwar.row.track.client.util.UtilModelTRSR.*;

public class UtilTrackRender{

	public static void put(Map<String, Pair<IModel, IModelState>> map, IModel model, IModelState state){
		map.put("p"+(map.size()+1), Pair.of(model, state));
	}

	/* ----- Meta----- */
	public static void gag(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.trackGag, state);
	}

	public static void marker(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.trackMarker, state);
	}

	public static void sleeper24(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.sleeper24vx, state);
	}

	public static void sleeper(Map<String, Pair<IModel, IModelState>> map, IModelState state, int l){
		switch(l){
			case 20: put(map, ModelsTrack.sleeper20vx, state); break;
			case 22: put(map, ModelsTrack.sleeper22vx, state); break;
			case 24: put(map, ModelsTrack.sleeper24vx, state); break;
			case 26: put(map, ModelsTrack.sleeper26vx, state); break;
			case 28: put(map, ModelsTrack.sleeper28vx, state); break;
			case 30: put(map, ModelsTrack.sleeper30vx, state); break;
			case 32: put(map, ModelsTrack.sleeper32vx, state); break;
			case 34: put(map, ModelsTrack.sleeper34vx, state); break;
			case 36: put(map, ModelsTrack.sleeper36vx, state); break;
			case 38: put(map, ModelsTrack.sleeper38vx, state); break;
			case 40: put(map, ModelsTrack.sleeper40vx, state); break;
			case 42: put(map, ModelsTrack.sleeper42vx, state); break;
			case 44: put(map, ModelsTrack.sleeper44vx, state); break;
			case 46: put(map, ModelsTrack.sleeper46vx, state); break;
			case 48: put(map, ModelsTrack.sleeper48vx, state); break;
			case 64: put(map, ModelsTrack.sleeper64vx, state); break;
			default: put(map, ModelsTrack.sleeper24vx, state); break;
		}
	}

	public static void spike(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.spike, state);
	}

	public static void spikesPair(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.spikes, state);
	}

	public static void counterLeft(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.rail750SwitchCounterLeft, state);
	}

	public static void counterRight(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.rail750SwitchCounterRight, state);
	}

	public static void counterInLeft(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.rail750SwitchCounterInLeft, state);
	}

	public static void counterInRight(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.rail750SwitchCounterInRight, state);
	}

	public static void frogLeft(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.rail750SwitchFrogLeft, state);
	}

	public static void frogRight(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.rail750SwitchFrogRight, state);
	}

	public static void frogWye(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.rail750SwitchFrogWye, state);
	}

	public static void plateLeft(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.rail750SwitchPlateLeft, state);
	}

	public static void plateRight(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.rail750SwitchPlateRight, state);
	}

	public static void plateWye(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.rail750SwitchPlateWye, state);
	}

	/* ----- Rails ----- */
	public static void rail8vxLeft(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.rail8vxLeft, state);
	}

	public static void rail8vxRight(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.rail8vxRight, state);
	}

	public static void railButt(Map<String, Pair<IModel, IModelState>> map, IModelState state){
		put(map, ModelsTrack.railButt, state);
	}

	public static void spacerRailRight(Map<String, Pair<IModel, IModelState>> map, EnumRailway railway, float lengthF){
		if(lengthF == 0.0f) return;
		float Gr = (railway.getGauge().getWidth()+railway.getRailProfile().getHeadWidth())/2F;
		railButt(map, stateT(tern(-Gr, 0, -0.5F)));
		if(lengthF == 0F) return;
		lengthF = lengthF%1;
		int lengthI = Math.round(lengthF*16);
		float scale = 1.01F*(lengthF*16)/lengthI;
		lengthF = -0.5F;
		if((lengthI&1) == 1){
			map.put("p"+(map.size()+1), Pair.of(ModelsTrack.rail1vxRight,
					stateTS(tern(-Gr, 0, lengthF), tern(1, 1, scale))));
			lengthF += scale*1f/16;
		}
		if((lengthI&2) == 2){
			map.put("p"+(map.size()+1), Pair.of(ModelsTrack.rail2vxRight,
					stateTS(tern(-Gr, 0, lengthF), tern(1, 1, scale))));
			lengthF += scale*2f/16;
		}
		if((lengthI&4) == 4){
			map.put("p"+(map.size()+1), Pair.of(ModelsTrack.rail4vxRight,
					stateTS(tern(-Gr, 0, lengthF), tern(1, 1, scale))));
			lengthF += scale*4f/16;
		}
		if((lengthI&8) == 8){
			map.put("p"+(map.size()+1), Pair.of(ModelsTrack.rail8vxRight,
					stateTS(tern(-Gr, 0, lengthF), tern(1, 1, scale))));
			lengthF += scale*8f/16;
		}
		if((lengthI&16) == 16){
			map.put("p"+(map.size()+1), Pair.of(ModelsTrack.rail16vxRight,
					stateTS(tern(-Gr, 0, lengthF), tern(1, 1, scale))));
		}
	}

	public static void spacerRailLeft(Map<String, Pair<IModel, IModelState>> map, EnumRailway railway, float lengthF){
		if(lengthF == 0.0f) return;
		float Gr = (railway.getGauge().getWidth()+railway.getRailProfile().getHeadWidth())/2F;
		railButt(map, stateT(tern(Gr, 0, -0.5F)));
		if(lengthF == 0F) return;
		lengthF = lengthF%1;
		int lengthI = Math.round(lengthF*16);
		float scale = 1.01F*(lengthF*16)/lengthI;
		lengthF = -0.5F;
		if((lengthI&1) == 1){
			map.put("p"+(map.size()+1), Pair.of(ModelsTrack.rail1vxLeft,
					stateTS(tern(Gr, 0, lengthF), tern(1, 1, scale))));
			lengthF += scale*1f/16;
		}
		if((lengthI&2) == 2){
			map.put("p"+(map.size()+1), Pair.of(ModelsTrack.rail2vxLeft,
					stateTS(tern(Gr, 0, lengthF), tern(1, 1, scale))));
			lengthF += scale*2f/16;
		}
		if((lengthI&4) == 4){
			map.put("p"+(map.size()+1), Pair.of(ModelsTrack.rail4vxLeft,
					stateTS(tern(Gr, 0, lengthF), tern(1, 1, scale))));
			lengthF += scale*4f/16;
		}
		if((lengthI&8) == 8){
			map.put("p"+(map.size()+1), Pair.of(ModelsTrack.rail8vxLeft,
					stateTS(tern(Gr, 0, lengthF), tern(1, 1, scale))));
			lengthF += scale*8f/16;
		}
		if((lengthI&16) == 16){
			map.put("p"+(map.size()+1), Pair.of(ModelsTrack.rail16vxLeft,
					stateTS(tern(Gr, 0, lengthF), tern(1, 1, scale))));
		}
	}
}
