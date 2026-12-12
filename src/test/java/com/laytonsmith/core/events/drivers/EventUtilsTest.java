package com.laytonsmith.core.events.drivers;

import com.laytonsmith.abstraction.enums.MCEquipmentSlot;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class EventUtilsTest {

	@Test
	public void playerNameIgnoresCase() {
		assertTrue(EventUtils.playerNameMatches("steve", "Steve"));
		assertTrue(EventUtils.playerNameMatches("STEVE", "Steve"));
		assertTrue(EventUtils.playerNameMatches("Steve", "Steve"));
		assertFalse(EventUtils.playerNameMatches("Alex", "Steve"));
		assertFalse(EventUtils.playerNameMatches("", "Steve"));
	}

	@Test
	public void playerNameRegexAsGiven() {
		assertTrue(EventUtils.playerNameMatches("/St.*/", "Steve"));
		assertFalse(EventUtils.playerNameMatches("/st.*/", "Steve"));
		assertTrue(EventUtils.playerNameMatches("/(?i)st.*/", "Steve"));
	}

	@Test
	public void playerNameNull() {
		assertTrue(EventUtils.playerNameMatches(null, null));
		assertFalse(EventUtils.playerNameMatches("Steve", null));
		assertFalse(EventUtils.playerNameMatches(null, "Steve"));
	}

	@Test
	public void handSlot() {
		assertEquals(Integer.valueOf(3), EventUtils.handSlot(MCEquipmentSlot.WEAPON, 3));
		assertEquals(Integer.valueOf(-106), EventUtils.handSlot(MCEquipmentSlot.OFF_HAND, 3));
		assertNull(EventUtils.handSlot(null, 3));
		assertNull(EventUtils.handSlot(MCEquipmentSlot.HELMET, 3));
		assertNull(EventUtils.handSlot(MCEquipmentSlot.WEAPON, null));
	}

	@Test
	public void swapSlot() {
		assertEquals(Integer.valueOf(0), EventUtils.swapSlot("NUMBER_KEY", 0));
		assertEquals(Integer.valueOf(8), EventUtils.swapSlot("NUMBER_KEY", 8));
		assertNull(EventUtils.swapSlot("NUMBER_KEY", -1));
		assertNull(EventUtils.swapSlot("NUMBER_KEY", 9));
		assertEquals(Integer.valueOf(-106), EventUtils.swapSlot("SWAP_OFFHAND", -1));
		assertNull(EventUtils.swapSlot("LEFT", -1));
		assertNull(EventUtils.swapSlot("LEFT", 2));
	}

	@Test
	public void clickedInventory() {
		assertEquals("TOP", EventUtils.clickedInventory(0, 27));
		assertEquals("TOP", EventUtils.clickedInventory(26, 27));
		assertEquals("BOTTOM", EventUtils.clickedInventory(27, 27));
		assertEquals("BOTTOM", EventUtils.clickedInventory(62, 27));
		assertNull(EventUtils.clickedInventory(-999, 27));
		assertNull(EventUtils.clickedInventory(-1, 27));
	}
}
