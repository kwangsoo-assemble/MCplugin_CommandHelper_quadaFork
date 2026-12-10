package com.laytonsmith.abstraction.bukkit.entityspec;

import com.laytonsmith.core.constructs.CArray;
import com.laytonsmith.core.constructs.CNull;
import com.laytonsmith.core.constructs.CString;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.exceptions.CRE.CREFormatException;
import com.laytonsmith.core.exceptions.CRE.CREIndexOverflowException;
import com.laytonsmith.core.natives.interfaces.Mixed;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.world.WeatheringCopperState;
import org.bukkit.DyeColor;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Allay;
import org.bukkit.entity.Armadillo;
import org.bukkit.entity.Axolotl;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Bogged;
import org.bukkit.entity.Camel;
import org.bukkit.entity.Cat;
import org.bukkit.entity.ChestedHorse;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.CopperGolem;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Creaking;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Dolphin;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Endermite;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fox;
import org.bukkit.entity.Frog;
import org.bukkit.entity.Ghast;
import org.bukkit.entity.GlowSquid;
import org.bukkit.entity.Goat;
import org.bukkit.entity.Hoglin;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Llama;
import org.bukkit.entity.Mob;
import org.bukkit.entity.MushroomCow;
import org.bukkit.entity.Ocelot;
import org.bukkit.entity.Painting;
import org.bukkit.entity.Parrot;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.PiglinAbstract;
import org.bukkit.entity.PolarBear;
import org.bukkit.entity.Rabbit;
import org.bukkit.entity.Raider;
import org.bukkit.entity.Ravager;
import org.bukkit.entity.Salmon;
import org.bukkit.entity.Shulker;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.Sniffer;
import org.bukkit.entity.Snowman;
import org.bukkit.entity.Spellcaster;
import org.bukkit.entity.Strider;
import org.bukkit.entity.Tadpole;
import org.bukkit.entity.TropicalFish;
import org.bukkit.entity.Turtle;
import org.bukkit.entity.Villager;
import org.bukkit.entity.Vindicator;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.entity.Warden;
import org.bukkit.entity.Wither;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.ZombieNautilus;
import org.bukkit.entity.ZombieVillager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The table of {@link EntitySpecCodec}s: the vanilla-name (snake_case) keys that {@code entity_spec} adds next to
 * its old keys, and that {@code set_entity_spec} applies after the old keys (so a vanilla key wins over an old key
 * with the same meaning).
 *
 * <p>Every codec whose Paper interface the entity implements is used, in table order (general before specific).
 * Within a codec, old keys come before vanilla keys.</p>
 */
public final class EntitySpecCodecs {

	private static final List<EntitySpecCodec<?>> CODECS = new ArrayList<>();

	private EntitySpecCodecs() {
	}

	private static <E extends Entity> EntitySpecCodec<E> add(Class<E> type) {
		EntitySpecCodec<E> codec = EntitySpecCodec.of(type);
		CODECS.add(codec);
		return codec;
	}

	static {
		// ---- every mob ----
		add(Mob.class)
				.bool("left_handed", Mob::isLeftHanded, Mob::setLeftHanded)
				.bool("aggressive", Mob::isAggressive, Mob::setAggressive);

		// ---- shared parents ----
		add(AbstractHorse.class)
				.integer("temper", AbstractHorse::getDomestication, AbstractHorse::setDomestication)
				.bool("rearing", AbstractHorse::isRearing, AbstractHorse::setRearing)
				.bool("eating_grass", AbstractHorse::isEatingGrass, AbstractHorse::setEatingGrass);
		add(ChestedHorse.class)
				.bool("chested_horse", ChestedHorse::isCarryingChest, ChestedHorse::setCarryingChest);
		add(Zombie.class)
				.bool("is_baby", Zombie::isBaby, Zombie::setBaby)
				.bool("can_break_doors", Zombie::canBreakDoors, Zombie::setCanBreakDoors)
				.bool("arms_raised", Zombie::isArmsRaised, Zombie::setArmsRaised);
		add(PiglinAbstract.class)
				.bool("is_baby", PiglinAbstract::isBaby, PiglinAbstract::setBaby)
				.bool("immune_to_zombification", PiglinAbstract::isImmuneToZombification,
						PiglinAbstract::setImmuneToZombification);
		add(Raider.class)
				.bool("celebrating", Raider::isCelebrating, Raider::setCelebrating)
				.bool("patrol_leader", Raider::isPatrolLeader, Raider::setPatrolLeader);
		add(Spellcaster.class)
				.constant("spell", Spellcaster.Spell.class, Spellcaster::getSpell, Spellcaster::setSpell);

		// ---- data driven variants (lowercase keys) ----
		add(Cat.class)
				.legacyRegistry("type", RegistryKey.CAT_VARIANT, Cat::getCatType, Cat::setCatType)
				.registry("variant", RegistryKey.CAT_VARIANT, Cat::getCatType, Cat::setCatType)
				.registry("sound_variant", RegistryKey.CAT_SOUND_VARIANT, Cat::getSoundVariant, Cat::setSoundVariant)
				.constant("collar_color", DyeColor.class, Cat::getCollarColor, Cat::setCollarColor)
				.bool("lying_down", Cat::isLyingDown, Cat::setLyingDown)
				.bool("head_up", Cat::isHeadUp, Cat::setHeadUp);
		add(Wolf.class)
				.legacyRegistry("type", RegistryKey.WOLF_VARIANT, Wolf::getVariant, Wolf::setVariant)
				.registry("variant", RegistryKey.WOLF_VARIANT, Wolf::getVariant, Wolf::setVariant)
				.registry("sound_variant", RegistryKey.WOLF_SOUND_VARIANT, Wolf::getSoundVariant,
						Wolf::setSoundVariant)
				.constant("collar_color", DyeColor.class, Wolf::getCollarColor, Wolf::setCollarColor);
		add(Pig.class)
				.registry("variant", RegistryKey.PIG_VARIANT, Pig::getVariant, Pig::setVariant)
				.registry("sound_variant", RegistryKey.PIG_SOUND_VARIANT, Pig::getSoundVariant, Pig::setSoundVariant);
		add(Cow.class)
				.registry("variant", RegistryKey.COW_VARIANT, Cow::getVariant, Cow::setVariant)
				.registry("sound_variant", RegistryKey.COW_SOUND_VARIANT, Cow::getSoundVariant, Cow::setSoundVariant);
		add(Chicken.class)
				.registry("variant", RegistryKey.CHICKEN_VARIANT, Chicken::getVariant, Chicken::setVariant)
				.registry("sound_variant", RegistryKey.CHICKEN_SOUND_VARIANT, Chicken::getSoundVariant,
						Chicken::setSoundVariant)
				.integer("egg_lay_time", Chicken::getEggLayTime, Chicken::setEggLayTime)
				.bool("is_chicken_jockey", Chicken::isChickenJockey, Chicken::setIsChickenJockey);
		add(Frog.class)
				.legacyRegistry("type", RegistryKey.FROG_VARIANT, Frog::getVariant, Frog::setVariant)
				.registry("variant", RegistryKey.FROG_VARIANT, Frog::getVariant, Frog::setVariant);
		add(ZombieNautilus.class)
				.registry("variant", RegistryKey.ZOMBIE_NAUTILUS_VARIANT, ZombieNautilus::getVariant,
						ZombieNautilus::setVariant);
		add(Painting.class)
				.legacyRegistry("type", RegistryKey.PAINTING_VARIANT, Painting::getArt, Painting::setArt)
				.registry("variant", RegistryKey.PAINTING_VARIANT, Painting::getArt, (p, art) -> p.setArt(art, true));

		// ---- fixed variants (uppercase) under their vanilla name ----
		add(Axolotl.class)
				.constant("variant", Axolotl.Variant.class, Axolotl::getVariant, Axolotl::setVariant)
				.bool("playing_dead", Axolotl::isPlayingDead, Axolotl::setPlayingDead);
		add(Fox.class)
				.constant("variant", Fox.Type.class, Fox::getFoxType, Fox::setFoxType)
				.bool("sleeping", Fox::isSleeping, Fox::setSleeping)
				.bool("interested", Fox::isInterested, Fox::setInterested)
				.bool("faceplanted", Fox::isFaceplanted, Fox::setFaceplanted)
				.bool("leaping", Fox::isLeaping, Fox::setLeaping)
				.bool("defending", Fox::isDefending, Fox::setDefending);
		add(Horse.class)
				.constant("variant", Horse.Color.class, Horse::getColor, Horse::setColor)
				.constant("markings", Horse.Style.class, Horse::getStyle, Horse::setStyle);
		add(Llama.class)
				.constant("variant", Llama.Color.class, Llama::getColor, Llama::setColor)
				.integer("strength", Llama::getStrength, Llama::setStrength);
		add(MushroomCow.class)
				.constant("variant", MushroomCow.Variant.class, MushroomCow::getVariant, MushroomCow::setVariant);
		add(Parrot.class)
				.constant("variant", Parrot.Variant.class, Parrot::getVariant, Parrot::setVariant);
		add(Rabbit.class)
				.constant("variant", Rabbit.Type.class, Rabbit::getRabbitType, Rabbit::setRabbitType);
		add(Salmon.class)
				.constant("variant", Salmon.Variant.class, Salmon::getVariant, Salmon::setVariant);
		add(TropicalFish.class)
				.constant("base_color", DyeColor.class, TropicalFish::getBodyColor, TropicalFish::setBodyColor)
				.constant("pattern_color", DyeColor.class, TropicalFish::getPatternColor,
						TropicalFish::setPatternColor);
		add(Villager.class)
				.legacyRegistry("villager_type", RegistryKey.VILLAGER_TYPE, Villager::getVillagerType,
						Villager::setVillagerType);
		add(ZombieVillager.class)
				.legacyRegistry("villager_type", RegistryKey.VILLAGER_TYPE, ZombieVillager::getVillagerType,
						ZombieVillager::setVillagerType);

		// ---- old keys under their vanilla name ----
		add(Bee.class)
				.bool("has_nectar", Bee::hasNectar, Bee::setHasNectar)
				.bool("has_stung", Bee::hasStung, Bee::setHasStung);
		add(Snowman.class)
				.bool("pumpkin", s -> !s.isDerp(), (s, pumpkin) -> s.setDerp(!pumpkin));

		// ---- keys that were missing ----
		add(Creeper.class)
				.bool("ignited", Creeper::isIgnited, Creeper::setIgnited);
		add(Enderman.class)
				.bool("screaming", Enderman::isScreaming, Enderman::setScreaming);
		add(Goat.class)
				.bool("has_left_horn", Goat::hasLeftHorn, Goat::setLeftHorn)
				.bool("has_right_horn", Goat::hasRightHorn, Goat::setRightHorn);
		add(Piglin.class)
				.bool("dancing", Piglin::isDancing, Piglin::setDancing)
				.bool("charging_crossbow", Piglin::isChargingCrossbow, Piglin::setChargingCrossbow)
				.bool("cannot_hunt", p -> !p.isAbleToHunt(), (p, v) -> p.setIsAbleToHunt(!v));
		add(Shulker.class)
				.decimal("peek", Shulker::getPeek, (s, v) -> s.setPeek((float) v))
				.constant("attach_face", BlockFace.class, Shulker::getAttachedFace, Shulker::setAttachedFace);
		add(Strider.class)
				.bool("shivering", Strider::isShivering, Strider::setShivering);

		// ---- mobs that entity_spec did not handle ----
		add(Allay.class)
				.bool("can_duplicate", Allay::canDuplicate, Allay::setCanDuplicate)
				.longInt("duplication_cooldown", Allay::getDuplicationCooldown, Allay::setDuplicationCooldown)
				.bool("dancing", Allay::isDancing, (a, dancing) -> {
					if(dancing) {
						a.startDancing();
					} else {
						a.stopDancing();
					}
				});
		add(Armadillo.class)
				.field("state", (a, t) -> new CString(a.getState().name(), t), (a, v, t) -> {
					Armadillo.State s = EntitySpecCodec.parseConstant("state", Armadillo.State.class, v, t);
					if(s == Armadillo.State.ROLLING || s == Armadillo.State.SCARED) {
						a.rollUp();
					} else {
						a.rollOut();
					}
				});
		add(Bat.class)
				.bool("awake", Bat::isAwake, Bat::setAwake);
		add(Bogged.class)
				.bool("sheared", Bogged::isSheared, Bogged::setSheared);
		add(Camel.class)
				.bool("dashing", Camel::isDashing, Camel::setDashing)
				.bool("sitting", Camel::isSitting, Camel::setSitting);
		add(CopperGolem.class)
				.constant("weather_state", WeatheringCopperState.class, CopperGolem::getWeatheringState,
						CopperGolem::setWeatheringState)
				.constant("golem_state", CopperGolem.State.class, CopperGolem::getGolemState,
						CopperGolem::setGolemState)
				.longInt("next_weather_age", EntitySpecCodecs::nextWeatherAge, (g, age) -> {
					if(age == -2) {
						g.setOxidizing(CopperGolem.Oxidizing.waxed());
					} else if(age < 0) {
						g.setOxidizing(CopperGolem.Oxidizing.unset());
					} else {
						g.setOxidizing(CopperGolem.Oxidizing.atTime(age));
					}
				});
		add(Creaking.class)
				.bool("active", Creaking::isActive, null);
		add(Dolphin.class)
				.bool("got_fish", Dolphin::hasFish, Dolphin::setHasFish)
				.integer("moistness", Dolphin::getMoistness, Dolphin::setMoistness);
		add(Endermite.class)
				.integer("lifetime", Endermite::getLifetimeTicks, Endermite::setLifetimeTicks)
				.bool("player_spawned", Endermite::isPlayerSpawned, Endermite::setPlayerSpawned);
		add(Ghast.class)
				.bool("charging", Ghast::isCharging, Ghast::setCharging)
				.integer("explosion_power", Ghast::getExplosionPower, Ghast::setExplosionPower);
		add(GlowSquid.class)
				.integer("dark_ticks_remaining", GlowSquid::getDarkTicksRemaining, GlowSquid::setDarkTicksRemaining);
		add(Hoglin.class)
				.bool("immune_to_zombification", Hoglin::isImmuneToZombification, Hoglin::setImmuneToZombification)
				.bool("cannot_be_hunted", h -> !h.isAbleToBeHunted(), (h, v) -> h.setIsAbleToBeHunted(!v));
		add(Ocelot.class)
				.bool("trusting", Ocelot::isTrusting, Ocelot::setTrusting);
		add(PolarBear.class)
				.bool("standing", PolarBear::isStanding, PolarBear::setStanding);
		add(Ravager.class)
				.integer("attack_tick", Ravager::getAttackTicks, Ravager::setAttackTicks)
				.integer("stun_tick", Ravager::getStunnedTicks, Ravager::setStunnedTicks)
				.integer("roar_tick", Ravager::getRoarTicks, Ravager::setRoarTicks);
		add(Skeleton.class)
				.integer("stray_conversion_time", Skeleton::getConversionTime, Skeleton::setConversionTime);
		add(Sniffer.class)
				.constant("state", Sniffer.State.class, Sniffer::getState, Sniffer::setState);
		add(Tadpole.class)
				.integer("age", Tadpole::getAge, Tadpole::setAge)
				.bool("age_lock", Tadpole::getAgeLock, Tadpole::setAgeLock);
		add(Turtle.class)
				.bool("has_egg", Turtle::hasEgg, Turtle::setHasEgg)
				.location("home_pos", Turtle::getHome, Turtle::setHome);
		add(Vindicator.class)
				.bool("johnny", Vindicator::isJohnny, Vindicator::setJohnny);
		add(WanderingTrader.class)
				.integer("despawn_delay", WanderingTrader::getDespawnDelay, WanderingTrader::setDespawnDelay)
				.bool("can_drink_potion", WanderingTrader::canDrinkPotion, WanderingTrader::setCanDrinkPotion)
				.bool("can_drink_milk", WanderingTrader::canDrinkMilk, WanderingTrader::setCanDrinkMilk);
		add(Warden.class)
				.integer("anger", Warden::getAnger, null)
				.constant("anger_level", Warden.AngerLevel.class, Warden::getAngerLevel, null);
		add(Wither.class)
				.integer("invul", Wither::getInvulnerableTicks, Wither::setInvulnerableTicks);
	}

	private static long nextWeatherAge(CopperGolem g) {
		CopperGolem.Oxidizing o = g.getOxidizing();
		if(o instanceof CopperGolem.Oxidizing.AtTime at) {
			return at.time();
		}
		if(o instanceof CopperGolem.Oxidizing.Waxed) {
			return -2;
		}
		return -1;
	}

	/**
	 * @return Every codec, in table order
	 */
	public static List<EntitySpecCodec<?>> all() {
		return Collections.unmodifiableList(CODECS);
	}

	/**
	 * @return The codecs that apply to this entity, in table order
	 */
	public static List<EntitySpecCodec<?>> forEntity(Entity entity) {
		List<EntitySpecCodec<?>> ret = new ArrayList<>();
		for(EntitySpecCodec<?> codec : CODECS) {
			if(codec.appliesTo(entity)) {
				ret.add(codec);
			}
		}
		return ret;
	}

	/**
	 * @return The vanilla-name keys this entity has (lowercase)
	 */
	public static Set<String> keys(Entity entity) {
		Set<String> ret = new LinkedHashSet<>();
		for(EntitySpecCodec<?> codec : forEntity(entity)) {
			for(EntitySpecCodec.Field<?> f : codec.fields()) {
				ret.add(f.key());
			}
		}
		return ret;
	}

	/**
	 * Reads every vanilla-name key of this entity.
	 */
	public static CArray read(Entity entity, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		for(EntitySpecCodec<?> codec : forEntity(entity)) {
			readCodec(codec, entity, ret, t);
		}
		return ret;
	}

	private static <E extends Entity> void readCodec(EntitySpecCodec<E> codec, Entity entity, CArray ret, Target t) {
		E e = codec.cast(entity);
		for(EntitySpecCodec.Field<E> f : codec.fields()) {
			Mixed value;
			try {
				value = f.reader().read(e, t);
			} catch (UnsupportedOperationException | IllegalStateException ex) {
				continue;
			}
			ret.set(f.key(), value == null ? CNull.NULL : value, t);
		}
	}

	/**
	 * Writes the vanilla-name keys in the spec array (other keys are ignored). Keys are applied in table order, so
	 * an old key under the same codec is applied before its vanilla key.
	 */
	public static void write(Entity entity, CArray spec, Target t) {
		Map<String, String> given = new HashMap<>();
		for(String k : spec.stringKeySet()) {
			given.put(k.toLowerCase(Locale.ROOT), k);
		}
		for(EntitySpecCodec<?> codec : forEntity(entity)) {
			writeCodec(codec, entity, spec, given, t);
		}
	}

	private static <E extends Entity> void writeCodec(EntitySpecCodec<E> codec, Entity entity, CArray spec,
			Map<String, String> given, Target t) {
		E e = codec.cast(entity);
		for(EntitySpecCodec.Field<E> f : codec.fields()) {
			String k = given.get(f.key());
			if(k == null) {
				continue;
			}
			if(f.writer() == null) {
				throw new CREIndexOverflowException("Unknown or uneditable specification: " + k, t);
			}
			try {
				f.writer().write(e, spec.get(k, t), t);
			} catch (IllegalArgumentException | UnsupportedOperationException | IllegalStateException ex) {
				throw new CREFormatException("Could not set " + k + ": " + ex.getMessage(), t);
			}
		}
	}
}
