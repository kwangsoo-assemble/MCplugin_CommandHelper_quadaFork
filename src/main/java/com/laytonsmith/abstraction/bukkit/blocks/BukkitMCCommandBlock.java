package com.laytonsmith.abstraction.bukkit.blocks;

import com.laytonsmith.abstraction.blocks.MCCommandBlock;
import com.laytonsmith.abstraction.bukkit.BukkitText;
import org.bukkit.block.CommandBlock;

public class BukkitMCCommandBlock extends BukkitMCBlockState implements MCCommandBlock {

	CommandBlock cb;

	public BukkitMCCommandBlock(CommandBlock block) {
		super(block);
		cb = block;
	}

	@Override
	public String getCommand() {
		return cb.getCommand();
	}

	@Override
	public String getName() {
		return BukkitText.out(cb.name());
	}

	@Override
	public void setCommand(String command) {
		cb.setCommand(command);
		cb.update();
	}

	@Override
	public void setName(String name) {
		cb.name(BukkitText.in(name));
		cb.update();
	}
}
