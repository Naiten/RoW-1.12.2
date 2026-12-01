package net.railsofwar.row.stock.client.gui;

import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class CommandWarn implements ICommand{
	@Override
	public String getName(){
		return "warn";
	}

	@Override
	public String getUsage(ICommandSender sender){
		return "warn";
	}

	@Override
	public List<String> getAliases(){
		return new ArrayList<>();
	}

	@Override
	public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException{
	}

	@Override
	public boolean checkPermission(MinecraftServer server, ICommandSender sender){
		return true;
	}

	@Override
	public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos){
		return null;
	}

	@Override
	public boolean isUsernameIndex(String[] args, int index){
		return false;
	}

	@Override
	public int compareTo(ICommand o){
		return 0;
	}
}
