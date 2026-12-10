package com.laytonsmith.abstraction.bukkit.entityspec;

import org.bukkit.entity.Allay;
import org.bukkit.entity.Cat;
import org.bukkit.entity.CopperGolem;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Frostbite;
import org.bukkit.entity.Sniffer;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class EntitySpecCodecsTest {

	private static Set<String> keysOf(Class<? extends Entity> type) {
		Set<String> ret = new LinkedHashSet<>();
		for(EntitySpecCodec<?> codec : EntitySpecCodecs.all()) {
			if(codec.type().isAssignableFrom(type)) {
				for(EntitySpecCodec.Field<?> f : codec.fields()) {
					ret.add(f.key());
				}
			}
		}
		return ret;
	}

	@Test
	public void keysAreSnakeCase() {
		for(EntitySpecCodec<?> codec : EntitySpecCodecs.all()) {
			assertTrue(codec.type().getName(), codec.type().isInterface());
			assertTrue(codec.type().getName(), Entity.class.isAssignableFrom(codec.type()));
			for(EntitySpecCodec.Field<?> f : codec.fields()) {
				assertTrue(f.key(), f.key().matches("[a-z][a-z0-9_]*"));
				assertTrue(f.key(), f.reader() != null);
			}
		}
	}

	/**
	 * Two codecs that can apply to the same entity must not both have a key, or one would silently overwrite the
	 * other.
	 */
	@Test
	public void noKeyTwiceForOneEntity() {
		List<EntitySpecCodec<?>> all = EntitySpecCodecs.all();
		for(int i = 0; i < all.size(); i++) {
			for(int j = i + 1; j < all.size(); j++) {
				Class<?> a = all.get(i).type();
				Class<?> b = all.get(j).type();
				if(!a.isAssignableFrom(b) && !b.isAssignableFrom(a)) {
					continue;
				}
				Map<String, String> seen = new HashMap<>();
				for(EntitySpecCodec.Field<?> f : all.get(i).fields()) {
					seen.put(f.key(), a.getSimpleName());
				}
				for(EntitySpecCodec.Field<?> f : all.get(j).fields()) {
					assertTrue(f.key() + " in " + a.getSimpleName() + " and " + b.getSimpleName(),
							!seen.containsKey(f.key()));
				}
			}
		}
	}

	@Test
	public void tableCoversNewMobsAndVariants() {
		Set<String> cat = keysOf(Cat.class);
		assertTrue(cat.toString(), cat.containsAll(Set.of("type", "variant", "sound_variant", "collar_color",
				"lying_down", "head_up", "left_handed")));
		assertTrue(keysOf(Allay.class).containsAll(Set.of("can_duplicate", "duplication_cooldown", "dancing")));
		assertTrue(keysOf(CopperGolem.class).containsAll(Set.of("weather_state", "golem_state",
				"next_weather_age")));
		assertTrue(keysOf(Sniffer.class).contains("state"));
		// frostbite (26.4) is a zombie
		assertTrue(keysOf(Frostbite.class).containsAll(Set.of("is_baby", "can_break_doors", "arms_raised")));
	}

	@Test
	public void oldKeyComesBeforeVanillaKey() {
		for(EntitySpecCodec<?> codec : EntitySpecCodecs.all()) {
			if(codec.type() != Cat.class) {
				continue;
			}
			assertEquals("type", codec.fields().get(0).key());
			assertEquals("variant", codec.fields().get(1).key());
		}
	}
}
