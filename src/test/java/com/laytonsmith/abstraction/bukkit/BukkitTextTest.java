package com.laytonsmith.abstraction.bukkit;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class BukkitTextTest {

	private static final GsonComponentSerializer GSON = GsonComponentSerializer.gson();
	private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

	@After
	public void reset() {
		BukkitText.setLegacyOutput(null);
	}

	private static String json(Component c) {
		return GSON.serialize(c);
	}

	@Test
	public void legacyOnlyMatchesLegacySerializer() {
		String[] cases = {"§a초록 §l굵게§r 보통", "§x§f§f§8§8§0§0헥스",
			"§l굵게 §a초록은 굵기가 꺼진다", "앞 §7회색 뒤"};
		for(String s : cases) {
			assertEquals(s, LEGACY.serialize(LEGACY.deserialize(s)), LEGACY.serialize(BukkitText.in(s)));
		}
	}

	@Test
	public void legacyMixedWithTagsDoesNotThrow() {
		Component c = BukkitText.in("§c빨강 <red>이미 태그 <sprite:block/stone>");
		assertTrue(json(c).contains("\"sprite\":\"minecraft:block/stone\""));
		assertFalse(json(c).contains("§"));
	}

	@Test
	public void spriteHeadLangRoundTrip() {
		String[] cases = {"<sprite:items:item/diamond> 다이아", "<head:Notch> 노치", "<lang:item.minecraft.diamond>",
			"<lang_or:mypack.name:기본 이름>", "<#ff8800>주황"};
		for(String s : cases) {
			Component c = BukkitText.in(s);
			assertEquals(s, json(c), json(BukkitText.in(BukkitText.out(c))));
		}
	}

	@Test
	public void unknownTagStaysText() {
		assertEquals("/fly <speed> 로 속도", BukkitText.plain(BukkitText.in("/fly <speed> 로 속도")));
	}

	@Test
	public void playerTextIsEscapedOnTheWayOut() {
		Component typed = Component.text("<click:run_command:'/op me'>눌러</click>");
		String out = BukkitText.out(typed);
		Component again = BukkitText.in(out);
		assertFalse(json(again).contains("click_event"));
		assertEquals("<click:run_command:'/op me'>눌러</click>", BukkitText.plain(again));
	}

	@Test
	public void escapeAndPlain() {
		assertFalse(json(BukkitText.in(BukkitText.escape("<red>글"))).contains("\"color\""));
		assertEquals("빨강 굵게", BukkitText.plain("<red>빨강 §l굵게"));
	}

	@Test
	public void legacyOutputSwitch() {
		BukkitText.setLegacyOutput(true);
		assertEquals("§6헥스", BukkitText.out(BukkitText.in("<#ff8800>헥스")));
		assertEquals("§a초록", BukkitText.out(BukkitText.in("<green>초록")));
	}

	@Test
	public void legacyColorTurnsItalicOff() {
		// item names and lore default to italic; the old Bukkit string methods turned it off on every color code
		assertTrue(json(BukkitText.in("\u00a7a이름")).contains("\"italic\":false"));
		assertTrue(json(BukkitText.in("\u00a7r이름")).contains("\"italic\":false"));
		assertFalse(json(BukkitText.in("<green>이름")).contains("italic"));
	}

	@Test
	public void qatTagsWithoutServerStayText() {
		// no server, so no QuadaAdvancedText service: its tags are unknown and stay literal, like any unknown tag
		assertEquals("<effect:wave>물결</effect>", BukkitText.plain(BukkitText.in("<effect:wave>물결</effect>")));
		// a qat insertion written with the standard tag survives the round trip
		Component c = BukkitText.in("<insert:'qat:effect=wave'>물결</insert>");
		assertTrue(json(c).contains("\"insertion\":\"qat:effect=wave\""));
		assertEquals(json(c), json(BukkitText.in(BukkitText.out(c))));
	}

	@Test
	public void nullAndEmpty() {
		assertNull(BukkitText.in((String) null));
		assertNull(BukkitText.out((Component) null));
		assertEquals("", BukkitText.out(BukkitText.in("")));
		assertEquals("끝", BukkitText.plain("끝§"));
		assertEquals("ab", BukkitText.plain("a§zb"));
	}
}
