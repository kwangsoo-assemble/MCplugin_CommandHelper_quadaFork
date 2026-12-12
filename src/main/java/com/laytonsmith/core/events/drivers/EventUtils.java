package com.laytonsmith.core.events.drivers;

import com.laytonsmith.abstraction.MCEntity;
import com.laytonsmith.abstraction.MCHumanEntity;
import com.laytonsmith.abstraction.MCInventory;
import com.laytonsmith.abstraction.MCItemStack;
import com.laytonsmith.abstraction.MCLocation;
import com.laytonsmith.abstraction.MCMerchant;
import com.laytonsmith.abstraction.MCMerchantRecipe;
import com.laytonsmith.abstraction.MCPlayer;
import com.laytonsmith.abstraction.MCProjectileSource;
import com.laytonsmith.abstraction.blocks.MCBlockProjectileSource;
import com.laytonsmith.abstraction.enums.MCEquipmentSlot;
import com.laytonsmith.core.ObjectGenerator;
import com.laytonsmith.core.constructs.CArray;
import com.laytonsmith.core.constructs.CBoolean;
import com.laytonsmith.core.constructs.CInt;
import com.laytonsmith.core.constructs.CNull;
import com.laytonsmith.core.constructs.CString;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.exceptions.PrefilterNonMatchException;
import com.laytonsmith.core.natives.interfaces.Mixed;

import java.util.Map;

/**
 * Shared helpers for event data and prefilters, so that the same key means the same thing in every event.
 * Only abstraction types are used here (no Bukkit references), so json-api keeps loading this class.
 * Not to be confused with {@link com.laytonsmith.core.events.EventUtils}, which manages bound events.
 */
public final class EventUtils {

	/**
	 * The slot number for the off hand, as pinv() and set_pinv() take it.
	 */
	public static final int OFF_HAND_SLOT = -106;

	private EventUtils() {
	}

	// ---- player · uuid -------------------------------------------------------------------------------------------

	/**
	 * Puts "player" (the name) and "uuid", or null for both when there is no player.
	 */
	public static void putPlayer(Map<String, Mixed> map, MCHumanEntity player) {
		Target t = Target.UNKNOWN;
		if(player == null) {
			map.put("player", CNull.NULL);
			map.put("uuid", CNull.NULL);
		} else {
			map.put("player", new CString(player.getName(), t));
			map.put("uuid", new CString(player.getUniqueId().toString(), t));
		}
	}

	/**
	 * Puts only "uuid" for the given player (null when there is none). For events that already put "player"
	 * themselves in a special way.
	 */
	public static void putUuid(Map<String, Mixed> map, MCEntity player) {
		map.put("uuid", player == null ? CNull.NULL : new CString(player.getUniqueId().toString(), Target.UNKNOWN));
	}

	// ---- location ------------------------------------------------------------------------------------------------

	/**
	 * Puts "location" (with yaw and pitch) and "world" of the entity, but only when the event did not put those keys
	 * itself. Never call this from an asynchronous event.
	 */
	public static void putLocation(Map<String, Mixed> map, MCEntity entity) {
		if(entity == null) {
			return;
		}
		MCLocation loc = entity.getLocation();
		if(loc == null) {
			return;
		}
		if(!map.containsKey("location")) {
			map.put("location", ObjectGenerator.GetGenerator().location(loc));
		}
		if(!map.containsKey("world") && loc.getWorld() != null) {
			map.put("world", new CString(loc.getWorld().getName(), Target.UNKNOWN));
		}
	}

	// ---- hand ----------------------------------------------------------------------------------------------------

	/**
	 * The slot of the hand, as pinv() takes it: the held hotbar slot (0-8) for the main hand, -106 for the off hand,
	 * null for no hand.
	 */
	public static Integer handSlot(MCEquipmentSlot hand, Integer heldSlot) {
		if(hand == null) {
			return null;
		}
		if(hand == MCEquipmentSlot.WEAPON) {
			return heldSlot;
		}
		if(hand == MCEquipmentSlot.OFF_HAND) {
			return OFF_HAND_SLOT;
		}
		return null;
	}

	/**
	 * Puts "hand" ('main_hand' or 'off_hand') and "hand_slot" (see {@link #handSlot}).
	 *
	 * @param nullAsOffHand Keeps the old "hand" value of events that have always reported 'off_hand' when there was
	 * no hand. "hand_slot" is still null then.
	 */
	public static void putHand(Map<String, Mixed> map, MCEquipmentSlot hand, MCHumanEntity player, boolean nullAsOffHand) {
		Target t = Target.UNKNOWN;
		if(hand == MCEquipmentSlot.WEAPON) {
			map.put("hand", new CString("main_hand", t));
		} else if(hand != null || nullAsOffHand) {
			map.put("hand", new CString("off_hand", t));
		} else {
			map.put("hand", CNull.NULL);
		}
		Integer held = null;
		if(hand == MCEquipmentSlot.WEAPON && player instanceof MCPlayer p) {
			held = p.getInventory().getHeldItemSlot();
		}
		Integer slot = handSlot(hand, held);
		map.put("hand_slot", slot == null ? CNull.NULL : new CInt(slot, t));
	}

	// ---- player prefilter ----------------------------------------------------------------------------------------

	/**
	 * Whether a "player" prefilter value matches the player name. A /regex/ is matched as it is, anything else is
	 * compared ignoring case. A null expression (the prefilter was null) only matches no player.
	 */
	public static boolean playerNameMatches(String expression, String name) {
		if(name == null) {
			return expression == null;
		}
		if(expression == null || expression.isEmpty()) {
			return false;
		}
		if(expression.length() > 1 && expression.charAt(0) == '/' && expression.charAt(expression.length() - 1) == '/') {
			return name.matches(expression.substring(1, expression.length() - 1));
		}
		return expression.equalsIgnoreCase(name);
	}

	/**
	 * Checks the "player" prefilter, if given, against the player name, ignoring case.
	 *
	 * @throws PrefilterNonMatchException if it does not match
	 */
	public static void matchPlayer(Map<String, Mixed> prefilter, String name) throws PrefilterNonMatchException {
		if(prefilter == null || !prefilter.containsKey("player")) {
			return;
		}
		Mixed value = prefilter.get("player");
		String expression = value instanceof CNull ? null : value.val();
		if(!playerNameMatches(expression, name)) {
			throw new PrefilterNonMatchException();
		}
	}

	// ---- damager · shooter ---------------------------------------------------------------------------------------

	/**
	 * Puts "damager_uuid" and "damager_type" (both null when there is no damager).
	 */
	public static void putDamager(Map<String, Mixed> map, MCEntity damager) {
		Target t = Target.UNKNOWN;
		if(damager == null) {
			map.put("damager_uuid", CNull.NULL);
			map.put("damager_type", CNull.NULL);
		} else {
			map.put("damager_uuid", new CString(damager.getUniqueId().toString(), t));
			map.put("damager_type", new CString(damager.getType().name(), t));
		}
	}

	/**
	 * Puts "shooter_uuid", "shooter_type" and "shooter_location". An entity gives its uuid and type (location null),
	 * a block (dispenser) gives uuid null, type 'BLOCK' and its location, and no shooter gives null for all three.
	 */
	public static void putShooter(Map<String, Mixed> map, MCProjectileSource shooter) {
		Target t = Target.UNKNOWN;
		if(shooter instanceof MCEntity entity) {
			map.put("shooter_uuid", new CString(entity.getUniqueId().toString(), t));
			map.put("shooter_type", new CString(entity.getType().name(), t));
			map.put("shooter_location", CNull.NULL);
		} else if(shooter instanceof MCBlockProjectileSource block) {
			map.put("shooter_uuid", CNull.NULL);
			map.put("shooter_type", new CString("BLOCK", t));
			map.put("shooter_location", ObjectGenerator.GetGenerator().location(block.getBlock().getLocation(), false));
		} else {
			map.put("shooter_uuid", CNull.NULL);
			map.put("shooter_type", CNull.NULL);
			map.put("shooter_location", CNull.NULL);
		}
	}

	// ---- inventory click -----------------------------------------------------------------------------------------

	/**
	 * The slot that a number key or the off hand key swaps with, as pinv() takes it: 0-8 for a number key, -106 for
	 * the off hand key, otherwise null.
	 */
	public static Integer swapSlot(String clickType, int hotbarButton) {
		if("SWAP_OFFHAND".equals(clickType)) {
			return OFF_HAND_SLOT;
		}
		if("NUMBER_KEY".equals(clickType) && hotbarButton >= 0 && hotbarButton <= 8) {
			return hotbarButton;
		}
		return null;
	}

	/**
	 * Which inventory of the window was clicked: 'TOP' for the open inventory, 'BOTTOM' for the player inventory below
	 * it, null for outside of the window.
	 */
	public static String clickedInventory(int rawSlot, int topSize) {
		if(rawSlot < 0) {
			return null;
		}
		return rawSlot < topSize ? "TOP" : "BOTTOM";
	}

	/**
	 * Puts "swap_item" and "swap_slot" for a click in an inventory window.
	 */
	public static void putSwap(Map<String, Mixed> map, String clickType, int hotbarButton, MCHumanEntity player) {
		Target t = Target.UNKNOWN;
		Integer slot = swapSlot(clickType, hotbarButton);
		MCItemStack item = null;
		if(slot != null && player != null) {
			MCInventory inv = player.getInventory();
			if(inv != null) {
				// The player inventory keeps the off hand in slot 40.
				item = inv.getItem(slot == OFF_HAND_SLOT ? 40 : slot);
			}
		}
		map.put("swap_slot", slot == null ? CNull.NULL : new CInt(slot, t));
		map.put("swap_item", slot == null ? CNull.NULL : ObjectGenerator.GetGenerator().item(item, t));
	}

	// ---- trade ---------------------------------------------------------------------------------------------------

	/**
	 * A trade in the same array format as one element of get_merchant_trades().
	 */
	public static Mixed trade(MCMerchantRecipe r, Target t) {
		if(r == null) {
			return CNull.NULL;
		}
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("result", ObjectGenerator.GetGenerator().item(r.getResult(), t), t);
		CArray il = new CArray(t);
		for(MCItemStack i : r.getIngredients()) {
			il.push(ObjectGenerator.GetGenerator().item(i, t), t);
		}
		ret.set("ingredients", il, t);
		ret.set("maxuses", new CInt(r.getMaxUses(), t), t);
		ret.set("uses", new CInt(r.getUses(), t), t);
		ret.set("hasxpreward", CBoolean.get(r.hasExperienceReward()), t);
		return ret;
	}

	/**
	 * The merchant specifier that the trade functions take: the entity UUID for a villager or wandering trader, the
	 * id given to create_virtual_merchant() for a virtual merchant, otherwise null.
	 */
	public static Mixed merchant(MCEntity merchantEntity, MCMerchant merchant, Target t) {
		if(merchantEntity != null) {
			return new CString(merchantEntity.getUniqueId().toString(), t);
		}
		String id = virtualMerchantId(merchant);
		return id == null ? CNull.NULL : new CString(id, t);
	}

	/**
	 * Finds the id of a virtual merchant. The registry is private to the Trades functions class, so it is read
	 * reflectively here; this returns null if that ever changes.
	 */
	@SuppressWarnings("unchecked")
	private static String virtualMerchantId(MCMerchant merchant) {
		if(merchant == null || merchant.getHandle() == null) {
			return null;
		}
		try {
			java.lang.reflect.Field f = com.laytonsmith.core.functions.Trades.class.getDeclaredField("VIRTUAL_MERCHANTS");
			f.setAccessible(true);
			Map<String, MCMerchant> merchants = (Map<String, MCMerchant>) f.get(null);
			for(Map.Entry<String, MCMerchant> entry : merchants.entrySet()) {
				MCMerchant m = entry.getValue();
				if(m != null && merchant.getHandle().equals(m.getHandle())) {
					return entry.getKey();
				}
			}
		} catch (ReflectiveOperationException | RuntimeException ex) {
			// fall through
		}
		return null;
	}
}
