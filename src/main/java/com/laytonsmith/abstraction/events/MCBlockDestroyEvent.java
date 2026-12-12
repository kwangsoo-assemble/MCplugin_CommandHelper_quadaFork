package com.laytonsmith.abstraction.events;

/**
 * The server is about to destroy a block through Level.destroyBlock (Paper BlockDestroyEvent).
 */
public interface MCBlockDestroyEvent extends MCBlockEvent {

	/**
	 * @return The block data string before destruction, e.g. minecraft:sweet_berry_bush[age=2]
	 */
	String getBlockData();

	/**
	 * @return The block data string that would replace it, usually minecraft:air
	 */
	String getNewData();

	/**
	 * @return Whether the block would drop items
	 */
	boolean willDrop();
}
