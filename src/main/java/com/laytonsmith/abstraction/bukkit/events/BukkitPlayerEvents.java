package com.laytonsmith.abstraction.bukkit.events;

import com.laytonsmith.PureUtilities.Common.ReflectionUtils;
import com.laytonsmith.PureUtilities.Vector3D;
import com.laytonsmith.abstraction.Implementation;
import com.laytonsmith.abstraction.MCBookMeta;
import com.laytonsmith.abstraction.MCEntity;
import com.laytonsmith.abstraction.MCHumanEntity;
import com.laytonsmith.abstraction.MCItemStack;
import com.laytonsmith.abstraction.MCLocation;
import com.laytonsmith.abstraction.MCMerchant;
import com.laytonsmith.abstraction.MCMerchantRecipe;
import com.laytonsmith.abstraction.MCNamespacedKey;
import com.laytonsmith.abstraction.MCPlayer;
import com.laytonsmith.abstraction.MCWorld;
import com.laytonsmith.abstraction.blocks.MCBlock;
import com.laytonsmith.abstraction.blocks.MCBlockFace;
import com.laytonsmith.abstraction.blocks.MCMaterial;
import com.laytonsmith.abstraction.bukkit.BukkitConvertor;
import com.laytonsmith.abstraction.bukkit.BukkitMCBookMeta;
import com.laytonsmith.abstraction.bukkit.BukkitMCItemStack;
import com.laytonsmith.abstraction.bukkit.BukkitMCLocation;
import com.laytonsmith.abstraction.bukkit.BukkitMCMerchant;
import com.laytonsmith.abstraction.bukkit.BukkitMCMerchantRecipe;
import com.laytonsmith.abstraction.bukkit.BukkitMCNamespacedKey;
import com.laytonsmith.abstraction.bukkit.BukkitMCServer;
import com.laytonsmith.abstraction.bukkit.BukkitMCWorld;
import com.laytonsmith.abstraction.bukkit.BukkitText;
import com.laytonsmith.abstraction.bukkit.blocks.BukkitMCBlock;
import com.laytonsmith.abstraction.bukkit.blocks.BukkitMCMaterial;
import com.laytonsmith.abstraction.bukkit.entities.BukkitMCFishHook;
import com.laytonsmith.abstraction.bukkit.entities.BukkitMCHumanEntity;
import com.laytonsmith.abstraction.bukkit.entities.BukkitMCPlayer;
import com.laytonsmith.abstraction.bukkit.events.BukkitEntityEvents.BukkitMCEntityDeathEvent;
import com.laytonsmith.abstraction.entities.MCFishHook;
import com.laytonsmith.abstraction.enums.MCAction;
import com.laytonsmith.abstraction.enums.MCEnterBedResult;
import com.laytonsmith.abstraction.enums.MCEquipmentSlot;
import com.laytonsmith.abstraction.enums.MCFishingState;
import com.laytonsmith.abstraction.enums.MCGameMode;
import com.laytonsmith.abstraction.enums.MCResourcePackStatus;
import com.laytonsmith.abstraction.enums.MCTeleportCause;
import com.laytonsmith.abstraction.enums.MCVersion;
import com.laytonsmith.abstraction.enums.bukkit.BukkitMCAction;
import com.laytonsmith.abstraction.enums.bukkit.BukkitMCEnterBedResult;
import com.laytonsmith.abstraction.enums.bukkit.BukkitMCFishingState;
import com.laytonsmith.abstraction.enums.bukkit.BukkitMCGameMode;
import com.laytonsmith.abstraction.enums.bukkit.BukkitMCResourcePackStatus;
import com.laytonsmith.abstraction.enums.bukkit.BukkitMCTeleportCause;
import com.laytonsmith.abstraction.events.MCExpChangeEvent;
import com.laytonsmith.abstraction.events.MCFoodLevelChangeEvent;
import com.laytonsmith.abstraction.events.MCGamemodeChangeEvent;
import com.laytonsmith.abstraction.events.MCPlayerAdvancementDoneEvent;
import com.laytonsmith.abstraction.events.MCPlayerBucketEmptyEvent;
import com.laytonsmith.abstraction.events.MCPlayerBucketEvent;
import com.laytonsmith.abstraction.events.MCPlayerBucketFillEvent;
import com.laytonsmith.abstraction.events.MCPlayerEnterBedEvent;
import com.laytonsmith.abstraction.events.MCPlayerLeaveBedEvent;
import com.laytonsmith.abstraction.events.MCPlayerChatEvent;
import com.laytonsmith.abstraction.events.MCPlayerCommandEvent;
import com.laytonsmith.abstraction.events.MCPlayerDeathEvent;
import com.laytonsmith.abstraction.events.MCPlayerEditBookEvent;
import com.laytonsmith.abstraction.events.MCPlayerEvent;
import com.laytonsmith.abstraction.events.MCPlayerFishEvent;
import com.laytonsmith.abstraction.events.MCPlayerInteractEvent;
import com.laytonsmith.abstraction.events.MCPlayerItemConsumeEvent;
import com.laytonsmith.abstraction.events.MCPlayerJoinEvent;
import com.laytonsmith.abstraction.events.MCPlayerKickEvent;
import com.laytonsmith.abstraction.events.MCPlayerLoginEvent;
import com.laytonsmith.abstraction.events.MCPlayerMoveEvent;
import com.laytonsmith.abstraction.events.MCPlayerPortalEvent;
import com.laytonsmith.abstraction.events.MCPlayerQuitEvent;
import com.laytonsmith.abstraction.events.MCPlayerResourcePackEvent;
import com.laytonsmith.abstraction.events.MCPlayerRespawnEvent;
import com.laytonsmith.abstraction.events.MCPlayerStopUsingItemEvent;
import com.laytonsmith.abstraction.events.MCPlayerTeleportEvent;
import com.laytonsmith.abstraction.events.MCPlayerToggleFlightEvent;
import com.laytonsmith.abstraction.events.MCPlayerToggleSneakEvent;
import com.laytonsmith.abstraction.events.MCPlayerToggleSprintEvent;
import com.laytonsmith.abstraction.events.MCPlayerTradeEvent;
import com.laytonsmith.abstraction.events.MCWorldChangedEvent;
import com.laytonsmith.annotations.abstraction;
import com.laytonsmith.core.Static;
import io.papermc.paper.advancement.AdvancementDisplay;
import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import io.papermc.paper.event.player.PlayerStopUsingItemEvent;
import io.papermc.paper.event.player.PlayerTradeEvent;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.chat.SignedMessage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerBedLeaveEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

public class BukkitPlayerEvents {

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCFoodLevelChangeEvent implements MCFoodLevelChangeEvent {

		FoodLevelChangeEvent event;

		public BukkitMCFoodLevelChangeEvent(FoodLevelChangeEvent event) {
			this.event = event;
		}

		@Override
		public MCHumanEntity getEntity() {
			return new BukkitMCHumanEntity(event.getEntity());
		}

		@Override
		public int getDifference() {
			return event.getEntity().getFoodLevel() - getFoodLevel();
		}

		@Override
		public int getFoodLevel() {
			return event.getFoodLevel();
		}

		@Override
		public void setFoodLevel(int level) {
			event.setFoodLevel(level);
		}

		@Override
		public MCItemStack getItem() {
			if(event.getItem() == null) {
				return null;
			}
			return new BukkitMCItemStack(event.getItem());
		}

		@Override
		public boolean isCancelled() {
			return event.isCancelled();
		}

		@Override
		public void setCancelled(boolean cancel) {
			event.setCancelled(cancel);
		}

		@Override
		public Object _GetObject() {
			return event;
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public abstract static class BukkitMCPlayerEvent implements MCPlayerEvent {

		PlayerEvent pe;

		public BukkitMCPlayerEvent(PlayerEvent event) {
			this.pe = event;
		}

		@Override
		public Object _GetObject() {
			return pe;
		}

		@Override
		public MCPlayer getPlayer() {
			return new BukkitMCPlayer(pe.getPlayer());
		}
	}

	public static class BukkitMCPlayerItemConsumeEvent extends BukkitMCPlayerEvent implements MCPlayerItemConsumeEvent {

		PlayerItemConsumeEvent pic;

		public BukkitMCPlayerItemConsumeEvent(PlayerItemConsumeEvent event) {
			super(event);
			pic = event;
		}

		@Override
		public MCItemStack getItem() {
			return new BukkitMCItemStack(pic.getItem());
		}

		@Override
		public void setItem(MCItemStack item) {
			pic.setItem(((BukkitMCItemStack) item).asItemStack());
		}

		@Override
		public MCEquipmentSlot getHand() {
			if(pic.getHand() == EquipmentSlot.HAND) {
				return MCEquipmentSlot.WEAPON;
			}
			return MCEquipmentSlot.OFF_HAND;
		}

		@Override
		public MCItemStack getReplacement() {
			ItemStack r = pic.getReplacement();
			return r == null ? null : new BukkitMCItemStack(r);
		}

		@Override
		public void setReplacement(MCItemStack item) {
			pic.setReplacement(item == null ? null : ((BukkitMCItemStack) item).asItemStack());
		}

		public static BukkitMCPlayerItemConsumeEvent _instantiate(MCPlayer player, MCItemStack item) {
			return new BukkitMCPlayerItemConsumeEvent(
					new PlayerItemConsumeEvent(((BukkitMCPlayer) player)._Player(), ((BukkitMCItemStack) item).asItemStack()));
		}
	}

	public static class BukkitMCPlayerEnterBedEvent extends BukkitMCPlayerEvent implements MCPlayerEnterBedEvent {

		PlayerBedEnterEvent event;

		public BukkitMCPlayerEnterBedEvent(PlayerBedEnterEvent event) {
			super(event);
			this.event = event;
		}

		@Override
		public MCBlock getBed() {
			return new BukkitMCBlock(event.getBed());
		}

		@Override
		public MCEnterBedResult getResult() {
			return BukkitMCEnterBedResult.getConvertor().getAbstractedEnum(event.getBedEnterResult());
		}
	}

	public static class BukkitMCPlayerLeaveBedEvent extends BukkitMCPlayerEvent implements MCPlayerLeaveBedEvent {

		PlayerBedLeaveEvent event;

		public BukkitMCPlayerLeaveBedEvent(PlayerBedLeaveEvent event) {
			super(event);
			this.event = event;
		}

		@Override
		public MCBlock getBed() {
			return new BukkitMCBlock(event.getBed());
		}
	}

	public static class BukkitMCPlayerKickEvent extends BukkitMCPlayerEvent implements MCPlayerKickEvent {

		PlayerKickEvent e;

		public BukkitMCPlayerKickEvent(PlayerKickEvent e) {
			super(e);
			this.e = e;
		}

		@Override
		public String getMessage() {
			return BukkitText.out(e.leaveMessage());
		}

		@Override
		public void setMessage(String message) {
			e.leaveMessage(BukkitText.in(message));
		}

		@Override
		public String getReason() {
			return BukkitText.out(e.reason());
		}

		@Override
		public void setReason(String message) {
			e.reason(BukkitText.in(message));
		}

		@Override
		public boolean isCancelled() {
			return e.isCancelled();
		}

		@Override
		public void setCancelled(boolean cancelled) {
			e.setCancelled(cancelled);
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerTeleportEvent extends BukkitMCPlayerEvent implements MCPlayerTeleportEvent {

		PlayerTeleportEvent e;

		public BukkitMCPlayerTeleportEvent(PlayerTeleportEvent e) {
			super(e);
			this.e = e;
		}

		@Override
		public MCLocation getFrom() {
			return new BukkitMCLocation(e.getFrom());
		}

		@Override
		public MCLocation getTo() {
			return new BukkitMCLocation(e.getTo());
		}

		@Override
		public MCTeleportCause getCause() {
			return BukkitMCTeleportCause.getConvertor().getAbstractedEnum(e.getCause());
		}

		@Override
		public void setFrom(MCLocation oldloc) {
			e.setFrom(((BukkitMCLocation) oldloc)._Location());
		}

		@Override
		public void setTo(MCLocation newloc) {
			World w = ((BukkitMCWorld) newloc.getWorld()).__World();
			Location loc = new Location(
					w,
					newloc.getX(),
					newloc.getY(),
					newloc.getZ(),
					newloc.getYaw(),
					newloc.getPitch()
			);
			e.setTo(loc);
		}

		@Override
		public void setCancelled(boolean state) {
			e.setCancelled(state);
		}

		@Override
		public boolean isCancelled() {
			return e.isCancelled();
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerPortalEvent extends BukkitMCPlayerTeleportEvent implements MCPlayerPortalEvent {

		PlayerPortalEvent p;

		public BukkitMCPlayerPortalEvent(PlayerPortalEvent event) {
			super(event);
			p = event;
		}

		@Override
		public MCLocation getTo() {
			if(e.getTo() == null) {
				return null;
			}
			return new BukkitMCLocation(e.getTo());
		}

		@Override
		public void setTo(MCLocation newloc) {
			super.setTo(newloc);
		}

		@Override
		public int getSearchRadius() {
			return p.getSearchRadius();
		}

		@Override
		public void setSearchRadius(int radius) {
			p.setSearchRadius(radius);
		}

		@Override
		public int getCreationRadius() {
			return p.getCreationRadius();
		}

		@Override
		public void setCreationRadius(int radius) {
			p.setCreationRadius(radius);
		}

		@Override
		public boolean canCreatePortal() {
			return p.getCanCreatePortal();
		}

		@Override
		public void setCanCreatePortal(boolean canCreate) {
			p.setCanCreatePortal(canCreate);
		}
	}

	public static class BukkitMCPlayerLoginEvent extends BukkitMCPlayerEvent implements MCPlayerLoginEvent {

		PlayerLoginEvent event;

		public BukkitMCPlayerLoginEvent(PlayerLoginEvent e) {
			super(e);
			event = e;
		}

		@Override
		public String getName() {
			return event.getPlayer().getName();
		}

		@Override
		public String getUniqueId() {
			return event.getPlayer().getUniqueId().toString();
		}

		@Override
		public String getKickMessage() {
			return BukkitText.out(event.kickMessage());
		}

		@Override
		public void setKickMessage(String msg) {
			event.kickMessage(BukkitText.in(msg));
		}

		@Override
		public String getResult() {
			return event.getResult().toString();
		}

		@Override
		public void setResult(String rst) {
			event.setResult(PlayerLoginEvent.Result.valueOf(rst.toUpperCase()));
		}

		@Override
		public String getIP() {
			return event.getAddress().getHostAddress();
		}

		@Override
		public String getHostname() {
			return event.getHostname();
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerChatEvent extends BukkitMCPlayerEvent implements MCPlayerChatEvent {

		/**
		 * What {@link #getFormat()} returns while no script has set a format: the vanilla chat look, with the
		 * leading {@code <} escaped so the string reads as literal text when it is set back.
		 */
		public static final String DEFAULT_FORMAT = "\\<%1$s> %2$s";

		AsyncChatEvent pce;

		public BukkitMCPlayerChatEvent(AsyncChatEvent event) {
			super(event);
			pce = event;
		}

		public BukkitMCPlayerChatEvent(BukkitMCPlayerChatEvent event) {
			super(event.pce);
			pce = event.pce;
		}

		public static BukkitMCPlayerChatEvent _instantiate(MCPlayer player, String message, String format) {
			Component msg = message == null ? Component.empty() : BukkitText.in(message);
			Set<Audience> viewers = new HashSet<>(Bukkit.getServer().getOnlinePlayers());
			AsyncChatEvent ace = new AsyncChatEvent(false, ((BukkitMCPlayer) player)._Player(), viewers,
					ChatRenderer.defaultRenderer(), msg, msg, SignedMessage.system(BukkitText.plain(msg), msg));
			BukkitMCPlayerChatEvent ret = new BukkitMCPlayerChatEvent(ace);
			ret.setFormat(format);
			return ret;
		}

		@Override
		public String getMessage() {
			return BukkitText.out(pce.message());
		}

		@Override
		public void setMessage(String message) {
			pce.message(BukkitText.in(message));
		}

		@Override
		public List<MCPlayer> getRecipients() {
			List<MCPlayer> players = new ArrayList<>();
			for(Audience a : pce.viewers()) {
				if(a instanceof Player p) {
					players.add(new BukkitMCPlayer(p));
				}
			}
			return players;
		}

		@Override
		public void setRecipients(List<MCPlayer> list) {
			// only players are replaced; the console and other non-player viewers keep receiving the message
			pce.viewers().removeIf(a -> a instanceof Player);
			for(MCPlayer p : list) {
				pce.viewers().add(((BukkitMCPlayer) p)._Player());
			}
		}

		@Override
		public String getFormat() {
			if(pce.renderer() instanceof FormatRenderer fr) {
				return fr.format;
			}
			return DEFAULT_FORMAT;
		}

		/**
		 * Replaces the chat renderer with one built from a printf-style format: {@code %1$s} is the sender's
		 * display name and {@code %2$s} the message (plain {@code %s} counts up from 1, {@code %%} is a percent
		 * sign and {@code %n} a line break). Anything else throws, like the Bukkit setter did.
		 */
		@Override
		public void setFormat(String format) {
			pce.renderer(new FormatRenderer(format));
		}

		/**
		 * Renders chat from a format string. The format is parsed once as MethodScript text with markers where the
		 * name and message go, so tags may span them (e.g. {@code <gray>[%1$s]</gray> %2$s}); the markers are then
		 * swapped for the components on each render.
		 */
		static final class FormatRenderer implements ChatRenderer {

			private static final String NAME = "\u00001\u0000";
			private static final String MESSAGE = "\u00002\u0000";
			private static final Pattern MARKER = Pattern.compile("\u0000([12])\u0000");

			private final String format;
			private final Component template;

			FormatRenderer(String format) {
				Objects.requireNonNull(format, "format");
				StringBuilder b = new StringBuilder(format.length());
				int next = 1;
				int len = format.length();
				for(int i = 0; i < len; i++) {
					char c = format.charAt(i);
					if(c != '%') {
						b.append(c);
						continue;
					}
					char k = i + 1 < len ? format.charAt(i + 1) : 0;
					int arg;
					if(k == '%') {
						b.append('%');
						i++;
						continue;
					} else if(k == 'n') {
						b.append('\n');
						i++;
						continue;
					} else if(k == 's') {
						arg = next++;
						i++;
					} else if((k == '1' || k == '2') && i + 3 < len && format.charAt(i + 2) == '$'
							&& format.charAt(i + 3) == 's') {
						arg = k - '0';
						i += 3;
					} else {
						throw new IllegalArgumentException("Unsupported format specifier at index " + i + " in: "
								+ format);
					}
					if(arg > 2) {
						throw new IllegalArgumentException("Too many %s in: " + format);
					}
					b.append(arg == 1 ? NAME : MESSAGE);
				}
				this.format = format;
				this.template = BukkitText.in(b.toString());
			}

			@Override
			public Component render(Player source, Component sourceDisplayName, Component message, Audience viewer) {
				return template.replaceText(TextReplacementConfig.builder()
						.match(MARKER)
						.replacement((match, builder) -> "1".equals(match.group(1)) ? sourceDisplayName : message)
						.build());
			}
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerQuitEvent extends BukkitMCPlayerEvent implements MCPlayerQuitEvent {

		PlayerQuitEvent pce;

		public BukkitMCPlayerQuitEvent(PlayerQuitEvent event) {
			super(event);
			pce = event;
		}

		public static BukkitMCPlayerQuitEvent _instantiate(MCPlayer player, String message) {
			return new BukkitMCPlayerQuitEvent(new PlayerQuitEvent(((BukkitMCPlayer) player)._Player(),
					BukkitText.in(message)));
		}

		@Override
		public String getMessage() {
			return BukkitText.out(pce.quitMessage());
		}

		@Override
		public void setMessage(String message) {
			pce.quitMessage(BukkitText.in(message));
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerJoinEvent extends BukkitMCPlayerEvent implements MCPlayerJoinEvent {

		PlayerJoinEvent pje;

		public BukkitMCPlayerJoinEvent(PlayerJoinEvent e) {
			super(e);
			pje = e;
		}

		@Override
		public String getJoinMessage() {
			return BukkitText.out(pje.joinMessage());
		}

		@Override
		public void setJoinMessage(String message) {
			pje.joinMessage(BukkitText.in(message));
		}

		public static PlayerJoinEvent _instantiate(MCPlayer player, String message) {
			return new PlayerJoinEvent(((BukkitMCPlayer) player)._Player(), BukkitText.in(message));
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerInteractEvent extends BukkitMCPlayerEvent implements MCPlayerInteractEvent {

		PlayerInteractEvent pie;

		public BukkitMCPlayerInteractEvent(PlayerInteractEvent e) {
			super(e);
			pie = e;
		}

		public static BukkitMCPlayerInteractEvent _instantiate(MCPlayer player, MCAction action, MCItemStack itemstack,
				MCBlock clickedBlock, MCBlockFace clickedFace) {
			return new BukkitMCPlayerInteractEvent(new PlayerInteractEvent(((BukkitMCPlayer) player)._Player(),
					BukkitMCAction.getConvertor().getConcreteEnum(action), ((BukkitMCItemStack) itemstack).__ItemStack(),
					((BukkitMCBlock) clickedBlock).__Block(), BlockFace.valueOf(clickedFace.name())));
		}

		@Override
		public MCAction getAction() {
			return BukkitMCAction.getConvertor().getAbstractedEnum(pie.getAction());
		}

		@Override
		public MCBlock getClickedBlock() {
			return new BukkitMCBlock(pie.getClickedBlock());
		}

		@Override
		public MCBlockFace getBlockFace() {
			return MCBlockFace.valueOf(pie.getBlockFace().name());
		}

		@Override
		public MCItemStack getItem() {
			return new BukkitMCItemStack(pie.getItem());
		}

		@Override
		public MCEquipmentSlot getHand() {
			if(pie.getHand() == EquipmentSlot.HAND) {
				return MCEquipmentSlot.WEAPON;
			}
			return MCEquipmentSlot.OFF_HAND;
		}

		@Override
		public Vector3D getClickedPosition() {
			Vector v = pie.getClickedPosition();
			if(v == null) {
				return Vector3D.ZERO;
			}
			return new Vector3D(v.getX(), v.getY(), v.getZ());
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerRespawnEvent extends BukkitMCPlayerEvent implements MCPlayerRespawnEvent {

		PlayerRespawnEvent pre;

		public BukkitMCPlayerRespawnEvent(PlayerRespawnEvent event) {
			super(event);
			pre = event;
		}

		public static BukkitMCPlayerRespawnEvent _instantiate(MCPlayer player, MCLocation location, boolean isBedSpawn) {
			return new BukkitMCPlayerRespawnEvent(new PlayerRespawnEvent(((BukkitMCPlayer) player)._Player(),
					((BukkitMCLocation) location)._Location(), isBedSpawn));
		}

		@Override
		public void setRespawnLocation(MCLocation location) {
			pre.setRespawnLocation(((BukkitMCLocation) location)._Location());
		}

		@Override
		public MCLocation getRespawnLocation() {
			return new BukkitMCLocation(pre.getRespawnLocation());
		}

		@Override
		public Boolean isBedSpawn() {
			return pre.isBedSpawn();
		}

		@Override
		public boolean isAnchorSpawn() {
			return pre.isAnchorSpawn();
		}

		@Override
		public Reason getReason() {
			return Reason.valueOf(pre.getRespawnReason().name());
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerDeathEvent extends BukkitMCEntityDeathEvent implements MCPlayerDeathEvent {

		PlayerDeathEvent pde;

		public BukkitMCPlayerDeathEvent(Event event) {
			super(event);
			pde = (PlayerDeathEvent) event;
		}

		public static BukkitMCPlayerDeathEvent _instantiate(MCPlayer entity, List<MCItemStack> listOfDrops,
				int droppedExp, String deathMessage) {
			List<ItemStack> drops = new ArrayList<>();

			PlayerDeathEvent pde = new PlayerDeathEvent(((BukkitMCPlayer) entity)._Player(),
					DamageSource.builder(DamageType.GENERIC).build(), drops, droppedExp, (String) null);
			pde.deathMessage(BukkitText.in(deathMessage));
			return new BukkitMCPlayerDeathEvent(pde);
		}

		@Override
		public MCPlayer getEntity() {
			return new BukkitMCPlayer(pde.getEntity());
		}

		@Override
		public MCEntity getKiller() {
			return BukkitConvertor.BukkitGetCorrectEntity(pde.getEntity().getKiller());
		}

		@Override
		public String getDeathMessage() {
			return BukkitText.out(pde.deathMessage());
		}

		@Override
		public void setDeathMessage(String nval) {
			pde.deathMessage(BukkitText.in(nval));
		}

		@Override
		public boolean getKeepInventory() {
			return pde.getKeepInventory();
		}

		@Override
		public void setKeepInventory(boolean keepInventory) {
			pde.setKeepInventory(keepInventory);
		}

		@Override
		public boolean getKeepLevel() {
			return pde.getKeepLevel();
		}

		@Override
		public void setKeepLevel(boolean keepLevel) {
			pde.setKeepLevel(keepLevel);
		}

		@Override
		public int getNewExp() {
			return pde.getNewExp();
		}

		@Override
		public void setNewExp(int exp) {
			pde.setNewExp(exp);
		}

		@Override
		public int getNewLevel() {
			return pde.getNewLevel();
		}

		@Override
		public void setNewLevel(int level) {
			pde.setNewLevel(level);
		}

		@Override
		public int getNewTotalExp() {
			return pde.getNewTotalExp();
		}

		@Override
		public void setNewTotalExp(int totalExp) {
			pde.setNewTotalExp(totalExp);
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerCommandEvent extends BukkitMCPlayerEvent implements MCPlayerCommandEvent {

		PlayerCommandPreprocessEvent pcpe;
		boolean isCancelled = false;

		public BukkitMCPlayerCommandEvent(PlayerCommandPreprocessEvent pcpe) {
			super(pcpe);
			this.pcpe = pcpe;
		}

		@Override
		public String getCommand() {
			return pcpe.getMessage();
		}

		@Override
		public void cancel() {
			pcpe.setMessage("/commandhelper null");
			pcpe.setCancelled(true);
			isCancelled = true;
		}

		public static BukkitMCPlayerCommandEvent _instantiate(MCPlayer entity, String command) {
			return new BukkitMCPlayerCommandEvent(new PlayerCommandPreprocessEvent(((BukkitMCPlayer) entity)._Player(), command));
		}

		@Override
		public void setCommand(String val) {
			pcpe.setMessage(val);
		}

		@Override
		public boolean isCancelled() {
			return isCancelled;
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCWorldChangedEvent extends BukkitMCPlayerEvent implements MCWorldChangedEvent {

		PlayerChangedWorldEvent pcwe;

		public BukkitMCWorldChangedEvent(PlayerChangedWorldEvent e) {
			super(e);
			pcwe = e;
		}

		@Override
		public MCWorld getFrom() {
			return new BukkitMCWorld(pcwe.getFrom());
		}

		@Override
		public MCWorld getTo() {
			return new BukkitMCWorld(pcwe.getPlayer().getWorld());
		}

		public static BukkitMCWorldChangedEvent _instantiate(MCPlayer entity, MCWorld from) {
			return new BukkitMCWorldChangedEvent(new PlayerChangedWorldEvent(((BukkitMCPlayer) entity)._Player(), ((BukkitMCWorld) from).__World()));
		}
	}

	public static class BukkitMCPlayerFishEvent extends BukkitMCPlayerEvent implements MCPlayerFishEvent {

		PlayerFishEvent e;

		public BukkitMCPlayerFishEvent(PlayerFishEvent event) {
			super(event);
			e = event;
		}

		@Override
		public MCEntity getCaught() {
			if(e.getCaught() == null) {
				return null;
			}
			return BukkitConvertor.BukkitGetCorrectEntity(e.getCaught());
		}

		@Override
		public int getExpToDrop() {
			return e.getExpToDrop();
		}

		@Override
		public MCFishHook getHook() {
			return new BukkitMCFishHook(e.getHook());
		}

		@Override
		public MCFishingState getState() {
			return BukkitMCFishingState.getConvertor().getAbstractedEnum(e.getState());
		}

		@Override
		public void setExpToDrop(int exp) {
			e.setExpToDrop(exp);
		}

		@Override
		public MCEquipmentSlot getHand() {
			if(e.getHand() == null) {
				return null;
			} else if(e.getHand() == EquipmentSlot.HAND) {
				return MCEquipmentSlot.WEAPON;
			}
			return MCEquipmentSlot.OFF_HAND;
		}
	}

	public static class BukkitMCGamemodeChangeEvent extends BukkitMCPlayerEvent implements MCGamemodeChangeEvent {

		PlayerGameModeChangeEvent gmc;

		public BukkitMCGamemodeChangeEvent(PlayerGameModeChangeEvent event) {
			super(event);
			gmc = event;
		}

		@Override
		public MCGameMode getNewGameMode() {
			return BukkitMCGameMode.getConvertor().getAbstractedEnum(gmc.getNewGameMode());
		}
	}

	public static class BukkitMCExpChangeEvent extends BukkitMCPlayerEvent implements MCExpChangeEvent {

		PlayerExpChangeEvent ec;

		public BukkitMCExpChangeEvent(PlayerExpChangeEvent event) {
			super(event);
			ec = event;
		}

		@Override
		public int getAmount() {
			return ec.getAmount();
		}

		@Override
		public void setAmount(int amount) {
			ec.setAmount(amount);
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerEditBookEvent extends BukkitMCPlayerEvent implements MCPlayerEditBookEvent {

		PlayerEditBookEvent pebe;

		public BukkitMCPlayerEditBookEvent(PlayerEditBookEvent event) {
			super(event);
			pebe = event;
		}

		@Override
		public MCBookMeta getNewBookMeta() {
			return new BukkitMCBookMeta(pebe.getNewBookMeta());
		}

		@Override
		public MCBookMeta getPreviousBookMeta() {
			return new BukkitMCBookMeta(pebe.getPreviousBookMeta());
		}

		@Override
		public void setNewBookMeta(MCBookMeta bookMeta) {
			pebe.setNewBookMeta(((BukkitMCBookMeta) bookMeta).getBookMeta());
		}

		@SuppressWarnings("deprecation")
		@Override
		public int getSlot() {
			int slot = pebe.getSlot();
			if(slot == -1) { // bukkit offhand slot
				return -106; // vanilla offhand slot
			}
			return slot;
		}

		@Override
		public boolean isSigning() {
			return pebe.isSigning();
		}

		@Override
		public void setSigning(boolean isSigning) {
			pebe.setSigning(isSigning);
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerToggleFlightEvent extends BukkitMCPlayerEvent implements MCPlayerToggleFlightEvent {

		PlayerToggleFlightEvent ptfe;

		public BukkitMCPlayerToggleFlightEvent(PlayerToggleFlightEvent event) {
			super(event);
			this.ptfe = event;
		}

		@Override
		public boolean isFlying() {
			return ptfe.isFlying();
		}

		@Override
		public boolean isCancelled() {
			return ptfe.isCancelled();
		}

		@Override
		public void setCancelled(boolean bln) {
			ptfe.setCancelled(bln);
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerToggleSneakEvent extends BukkitMCPlayerEvent implements MCPlayerToggleSneakEvent {

		PlayerToggleSneakEvent ptse;

		public BukkitMCPlayerToggleSneakEvent(PlayerToggleSneakEvent event) {
			super(event);
			this.ptse = event;
		}

		@Override
		public boolean isSneaking() {
			return ptse.isSneaking();
		}

		@Override
		public boolean isCancelled() {
			return ptse.isCancelled();
		}

		@Override
		public void setCancelled(boolean bln) {
			ptse.setCancelled(bln);
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerToggleSprintEvent extends BukkitMCPlayerEvent implements MCPlayerToggleSprintEvent {

		PlayerToggleSprintEvent ptse;

		public BukkitMCPlayerToggleSprintEvent(PlayerToggleSprintEvent event) {
			super(event);
			this.ptse = event;
		}

		@Override
		public boolean isSprinting() {
			return ptse.isSprinting();
		}

		@Override
		public boolean isCancelled() {
			return ptse.isCancelled();
		}

		@Override
		public void setCancelled(boolean bln) {
			ptse.setCancelled(bln);
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerResourcePackEvent extends BukkitMCPlayerEvent implements MCPlayerResourcePackEvent {

		PlayerResourcePackStatusEvent e;

		public BukkitMCPlayerResourcePackEvent(PlayerResourcePackStatusEvent event) {
			super(event);
			this.e = event;
		}

		@Override
		public MCResourcePackStatus getStatus() {
			return BukkitMCResourcePackStatus.getConvertor().getAbstractedEnum(this.e.getStatus());
		}

		@Override
		public UUID getId() {
			return this.e.getID();
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerMoveEvent extends BukkitMCPlayerEvent implements MCPlayerMoveEvent {

		PlayerMoveEvent pme;
		int threshold;
		MCLocation from;

		public BukkitMCPlayerMoveEvent(PlayerMoveEvent event, int threshold, MCLocation from) {
			super(event);
			this.pme = event;
			this.threshold = threshold;
			this.from = from;
		}

		@Override
		public int getThreshold() {
			return threshold;
		}

		@Override
		public MCLocation getFrom() {
			return new BukkitMCLocation(from);
		}

		@Override
		public MCLocation getTo() {
			return new BukkitMCLocation(pme.getTo());
		}

		@Override
		public boolean isCancelled() {
			return pme.isCancelled();
		}

		@Override
		public void setCancelled(boolean bln) {
			pme.setCancelled(bln);
		}
	}


	@abstraction(type = Implementation.Type.BUKKIT)
	public abstract static class BukkitMCPlayerBucketEvent extends BukkitMCPlayerEvent implements MCPlayerBucketEvent {

		PlayerBucketEvent pbe;

		public BukkitMCPlayerBucketEvent(PlayerBucketEvent event) {
			super(event);
			this.pbe = event;
		}

		@Override
		public MCBlock getBlock() {
			return new BukkitMCBlock(pbe.getBlock());
		}

		@Override
		public MCBlock getBlockClicked() {
			return new BukkitMCBlock(pbe.getBlockClicked());
		}

		@Override
		public MCBlockFace getBlockFace() {
			return MCBlockFace.valueOf(pbe.getBlockFace().name());
		}

		@Override
		public MCMaterial getBucket() {
			return new BukkitMCMaterial(pbe.getBucket());
		}

		@Override
		public MCEquipmentSlot getHand() {
			if(pbe.getHand() == EquipmentSlot.HAND) {
				return MCEquipmentSlot.WEAPON;
			}
			return MCEquipmentSlot.OFF_HAND;
		}

		@Override
		public MCItemStack getItemStack() {
			return new BukkitMCItemStack(pbe.getItemStack());
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerBucketFillEvent extends BukkitMCPlayerBucketEvent implements MCPlayerBucketFillEvent {

		PlayerBucketFillEvent pbfe;

		public BukkitMCPlayerBucketFillEvent(PlayerBucketFillEvent event) {
			super(event);
			this.pbfe = event;
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerBucketEmptyEvent extends BukkitMCPlayerBucketEvent implements MCPlayerBucketEmptyEvent {

		PlayerBucketEmptyEvent pbee;

		public BukkitMCPlayerBucketEmptyEvent(PlayerBucketEmptyEvent event) {
			super(event);
			this.pbee = event;
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerAdvancementDoneEvent extends BukkitMCPlayerEvent implements MCPlayerAdvancementDoneEvent {

		PlayerAdvancementDoneEvent e;

		public BukkitMCPlayerAdvancementDoneEvent(PlayerAdvancementDoneEvent event) {
			super(event);
			this.e = event;
		}

		@Override
		public MCNamespacedKey getAdvancementKey() {
			return new BukkitMCNamespacedKey(e.getAdvancement().getKey());
		}

		@Override
		public String getTitle() {
			if(((BukkitMCServer) Static.getServer()).isPaper()) {
				if(Static.getServer().getMinecraftVersion().gte(MCVersion.MC1_17_X)) {
					AdvancementDisplay display = e.getAdvancement().getDisplay();
					if(display != null) {
						return PlainTextComponentSerializer.plainText().serialize(display.title());
					}
				}
			} else if(Static.getServer().getMinecraftVersion().gte(MCVersion.MC1_18_X)) {
				org.bukkit.advancement.AdvancementDisplay display = ReflectionUtils.invokeMethod(e.getAdvancement(),
						"getDisplay");
				if(display != null) {
					return display.getTitle();
				}
			}
			return null;
		}
	}

	@abstraction(type = Implementation.Type.BUKKIT)
	public static class BukkitMCPlayerStopUsingItemEvent extends BukkitMCPlayerEvent implements MCPlayerStopUsingItemEvent {

		PlayerStopUsingItemEvent e;

		public BukkitMCPlayerStopUsingItemEvent(PlayerStopUsingItemEvent event) {
			super(event);
			this.e = event;
		}

		@Override
		public MCItemStack getItem() {
			return new BukkitMCItemStack(this.e.getItem());
		}

		@Override
		public int getTicksHeldFor() {
			return this.e.getTicksHeldFor();
		}

	}

	public static class BukkitMCPlayerTradeEvent extends BukkitMCPlayerEvent implements MCPlayerTradeEvent {

		PlayerTradeEvent e;

		public BukkitMCPlayerTradeEvent(PlayerTradeEvent event) {
			super(event);
			this.e = event;
		}

		@Override
		public MCMerchant getMerchant() {
			return new BukkitMCMerchant(e.getMerchant(), null);
		}

		@Override
		public MCEntity getMerchantEntity() {
			return BukkitConvertor.BukkitGetCorrectEntity(e.getMerchant());
		}

		@Override
		public MCMerchantRecipe getTrade() {
			return e.getTrade() == null ? null : new BukkitMCMerchantRecipe(e.getTrade());
		}

		@Override
		public boolean isRewardingExp() {
			return e.isRewardingExp();
		}

		@Override
		public void setRewardExp(boolean rewardExp) {
			e.setRewardExp(rewardExp);
		}
	}
}
