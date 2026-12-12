package com.laytonsmith.abstraction;

import com.laytonsmith.abstraction.blocks.MCMaterial;
import com.laytonsmith.abstraction.enums.MCGameMode;

public interface MCHumanEntity extends MCInventoryHolder, MCLivingEntity, MCAnimalTamer {

	void closeInventory();

	MCGameMode getGameMode();

	MCItemStack getItemInHand();

	MCItemStack getItemOnCursor();

	@Override
	String getName();

	int getSleepTicks();

	boolean isBlocking();

	MCInventoryView openEnchanting(MCLocation location, boolean force);

	MCInventoryView openInventory(MCInventory inventory);

	MCInventoryView getOpenInventory();

	MCInventory getEnderChest();

	MCInventoryView openWorkbench(MCLocation loc, boolean force);

	MCInventoryView openMerchant(MCMerchant merchant, boolean force);

	void setGameMode(MCGameMode mode);

	void setItemInHand(MCItemStack item);

	void setItemOnCursor(MCItemStack item);

	int getCooldown(MCMaterial material);

	/**
	 * @param key a cooldown group key in "namespace:key" form
	 * @throws IllegalArgumentException if the key is not valid
	 */
	int getCooldown(String key);

	void setCooldown(MCMaterial material, int ticks);

	/**
	 * @param key a cooldown group key in "namespace:key" form
	 * @throws IllegalArgumentException if the key is not valid
	 */
	void setCooldown(String key, int ticks);

	/**
	 * @return the merchant inventory the entity is trading in, or null if it is not trading
	 */
	MCMerchantInventory getOpenMerchantInventory();
	//boolean setWindowProperty(MCInventoryView.Property prop, int value);

	float getAttackCooldown();

	boolean discoverRecipe(MCNamespacedKey recipe);

	boolean hasDiscoveredRecipe(MCNamespacedKey recipe);
}
