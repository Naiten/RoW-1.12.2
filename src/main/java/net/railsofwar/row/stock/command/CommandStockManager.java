package net.railsofwar.row.stock.command;

import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.util.UtilText;
import net.railsofwar.row.stock.RoWStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.packets.command.PacketCommandStockCount;
import net.railsofwar.row.stock.packets.command.PacketCommandStockReload;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static net.minecraft.command.CommandBase.getListOfStringsMatchingLastWord;
import static net.minecraft.util.text.TextFormatting.RESET;

public class CommandStockManager implements ICommand{
	@Override
	public String getName(){
		return "stock";
	}

	@Override
	public String getUsage(ICommandSender sender){
		return "stock [[[count|reload][server|client]]|sync|stop]";
	}

	@Override
	public List<String> getAliases(){
		return Collections.emptyList();
	}

	@Override
	public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException{
		if(args.length < 1 || args.length > 2) throw new WrongUsageException(getUsage(sender));
		World world = sender.getEntityWorld();
		if(!world.isRemote){
			if(args[0].equalsIgnoreCase("count") && args.length == 2){
				if(args[1].equalsIgnoreCase("server")) doCount(world, sender);
				else if(args[1].equalsIgnoreCase("client")){
					if(sender instanceof EntityPlayerMP) RoWStock.network.sendTo(new PacketCommandStockCount(), (EntityPlayerMP)sender);
					else throw new WrongUsageException("What are you expecting?");
				}else throw new WrongUsageException("stock count [server|client]");
			}else if(args[0].equalsIgnoreCase("reload") && args.length == 2){
				if(args[1].equalsIgnoreCase("server")) doReload(world, sender);
				else if(args[1].equalsIgnoreCase("client")){
					if(sender instanceof EntityPlayerMP) RoWStock.network.sendTo(new PacketCommandStockReload(), (EntityPlayerMP)sender);
					else throw new WrongUsageException("What are you expecting?");
				}else throw new WrongUsageException("stock reload [server|client]");
			}else if(args[0].equalsIgnoreCase("stop") && args.length == 1){
				RoW.getRespectiveStockMap(world).values().iterator().forEachRemaining(s->{
					s.zeroControls(); s.sendUpdateToClient();
				});
				sender.sendMessage(UtilText.format(RESET, "Stopped stock via the manager"));
			}else if(args[0].equalsIgnoreCase("sync") && args.length == 1){
				RoW.getRespectiveStockMap(world).values().iterator().forEachRemaining(RollingStock::sendUpdateToClient);
				sender.sendMessage(UtilText.format(RESET, "Synced stock via the manager"));
			}else throw new WrongUsageException(getUsage(sender));
		}
	}

	public static void doReload(World world, ICommandSender sender){
		Map<Integer, RollingStock> map = RoW.getRespectiveStockMap(world);
		long countPre = map.size();
		map.clear();
		world.loadedEntityList.stream().filter(e->e instanceof RollingStock).
				map(e->(RollingStock)e).iterator().forEachRemaining(RollingStock::addToMap);
		String str = String.format("Reloaded stock manager at %s (pre/post): %d/%d", world.isRemote?"client":"server", countPre, map.size());
		sender.sendMessage(UtilText.format(RESET, str));
	}

	public static void doCount(World world, ICommandSender sender){
		long countWorld = world.loadedEntityList.stream().filter(e->e instanceof RollingStock).count();
		long countManager = RoW.getRespectiveStockMap(world).size();
		String str = String.format("%s stock count (world/manager): %d/%d", world.isRemote?"Client":"Server", countWorld, countManager);
		sender.sendMessage(UtilText.format(RESET, str));
	}

	@Override
	public boolean checkPermission(MinecraftServer server, ICommandSender sender){
		return sender.canUseCommand(this.getRequiredPermissionLevel(), this.getName());
	}

	@Override
	public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos){
		if(args.length == 1)
			return getListOfStringsMatchingLastWord(args, "count", "reload", "sync", "stop");
		else if(args.length == 2 && args[0].equalsIgnoreCase("count") || args[0].equalsIgnoreCase("reload"))
			return getListOfStringsMatchingLastWord(args, "server", "client");
		return Collections.emptyList();
	}

	@Override
	public boolean isUsernameIndex(String[] args, int index){
		return false;
	}

	@Override
	public int compareTo(ICommand o){
		return 0;
	}

	/*
	1 - Ops can bypass spawn protection.
	2 - Ops can use all singleplayer cheats commands (except /publish, as it is not on servers; along with /debug) and use command blocks. Command blocks, along with Realms owners/operators, have the same permissions as this level.
	3 - Ops can use most multiplayer-exclusive commands, including /debug, and commands that manage players (/ban, /op, etc).
	4 - Ops can use all commands including /stop, /save-all, /save-on, and /save-off.
	by MC wiki
	*/

	private int getRequiredPermissionLevel(){
		return 1;
	}
}
