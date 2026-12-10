package com.laytonsmith.abstraction.bukkit;

import com.laytonsmith.abstraction.MCBossBar;
import com.laytonsmith.abstraction.MCPlayer;
import com.laytonsmith.abstraction.bukkit.entities.BukkitMCPlayer;
import com.laytonsmith.abstraction.enums.MCBarColor;
import com.laytonsmith.abstraction.enums.MCBarStyle;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * A boss bar backed by an Adventure boss bar, so the title can carry any component (Bukkit boss bars only take
 * section-code strings). Adventure bars have no viewer list or visibility of their own, so this class keeps both:
 * the players added to the bar, and whether the bar is currently shown to them.
 */
public class BukkitMCBossBar implements MCBossBar {

	/**
	 * Every live bar, so players who leave can be dropped from them. Weak, so bars the scripts let go of are
	 * collected.
	 */
	private static final Set<BukkitMCBossBar> BARS = Collections.newSetFromMap(new WeakHashMap<>());

	private final BossBar bb;
	private final Set<UUID> players = new LinkedHashSet<>();
	private boolean visible = true;

	public BukkitMCBossBar(BossBar bb) {
		this.bb = bb;
		synchronized(BARS) {
			BARS.add(this);
		}
	}

	/**
	 * Creates a bar with the given MethodScript title, full progress and no flags.
	 */
	public static BukkitMCBossBar create(String title, MCBarColor color, MCBarStyle style) {
		Component name = BukkitText.in(title);
		return new BukkitMCBossBar(BossBar.bossBar(name == null ? Component.empty() : name, BossBar.MAX_PROGRESS,
				toAdventure(color), toAdventure(style)));
	}

	/**
	 * Removes a player who left the server from every bar. Without this the player stays in the bar's list and
	 * does not see the bar again after rejoining.
	 */
	public static void playerQuit(Player player) {
		UUID id = player.getUniqueId();
		List<BukkitMCBossBar> bars;
		synchronized(BARS) {
			bars = new ArrayList<>(BARS);
		}
		for(BukkitMCBossBar bar : bars) {
			synchronized(bar) {
				if(bar.players.remove(id)) {
					player.hideBossBar(bar.bb);
				}
			}
		}
	}

	private static BossBar.Color toAdventure(MCBarColor color) {
		return switch(color) {
			case PINK -> BossBar.Color.PINK;
			case BLUE -> BossBar.Color.BLUE;
			case RED -> BossBar.Color.RED;
			case GREEN -> BossBar.Color.GREEN;
			case YELLOW -> BossBar.Color.YELLOW;
			case PURPLE -> BossBar.Color.PURPLE;
			case WHITE -> BossBar.Color.WHITE;
		};
	}

	private static BossBar.Overlay toAdventure(MCBarStyle style) {
		return switch(style) {
			case SOLID -> BossBar.Overlay.PROGRESS;
			case SEGMENTED_6 -> BossBar.Overlay.NOTCHED_6;
			case SEGMENTED_10 -> BossBar.Overlay.NOTCHED_10;
			case SEGMENTED_12 -> BossBar.Overlay.NOTCHED_12;
			case SEGMENTED_20 -> BossBar.Overlay.NOTCHED_20;
		};
	}

	@Override
	public Object getHandle() {
		return bb;
	}

	@Override
	public String getTitle() {
		return BukkitText.out(bb.name());
	}

	@Override
	public void setTitle(String title) {
		Component name = BukkitText.in(title);
		bb.name(name == null ? Component.empty() : name);
	}

	@Override
	public MCBarColor getColor() {
		return switch(bb.color()) {
			case PINK -> MCBarColor.PINK;
			case BLUE -> MCBarColor.BLUE;
			case RED -> MCBarColor.RED;
			case GREEN -> MCBarColor.GREEN;
			case YELLOW -> MCBarColor.YELLOW;
			case PURPLE -> MCBarColor.PURPLE;
			case WHITE -> MCBarColor.WHITE;
		};
	}

	@Override
	public void setColor(MCBarColor color) {
		bb.color(toAdventure(color));
	}

	@Override
	public MCBarStyle getStyle() {
		return switch(bb.overlay()) {
			case PROGRESS -> MCBarStyle.SOLID;
			case NOTCHED_6 -> MCBarStyle.SEGMENTED_6;
			case NOTCHED_10 -> MCBarStyle.SEGMENTED_10;
			case NOTCHED_12 -> MCBarStyle.SEGMENTED_12;
			case NOTCHED_20 -> MCBarStyle.SEGMENTED_20;
		};
	}

	@Override
	public void setStyle(MCBarStyle style) {
		bb.overlay(toAdventure(style));
	}

	@Override
	public double getProgress() {
		return bb.progress();
	}

	@Override
	public void setProgress(double progress) {
		// same range check as the Bukkit bar did, before narrowing to float
		if(!(progress >= 0.0 && progress <= 1.0)) {
			throw new IllegalArgumentException("Progress must be between 0.0 and 1.0 (" + progress + ")");
		}
		bb.progress((float) progress);
	}

	@Override
	public synchronized void addPlayer(MCPlayer player) {
		Player p = (Player) player.getHandle();
		if(players.add(p.getUniqueId()) && visible) {
			p.showBossBar(bb);
		}
	}

	@Override
	public synchronized void removePlayer(MCPlayer player) {
		Player p = (Player) player.getHandle();
		if(players.remove(p.getUniqueId())) {
			p.hideBossBar(bb);
		}
	}

	@Override
	public synchronized void removeAllPlayers() {
		for(UUID id : players) {
			Player p = Bukkit.getPlayer(id);
			if(p != null) {
				p.hideBossBar(bb);
			}
		}
		players.clear();
	}

	@Override
	public synchronized List<MCPlayer> getPlayers() {
		List<MCPlayer> ret = new ArrayList<>();
		for(UUID id : players) {
			Player p = Bukkit.getPlayer(id);
			if(p != null) {
				ret.add(new BukkitMCPlayer(p));
			}
		}
		return ret;
	}

	@Override
	public synchronized boolean isVisible() {
		return visible;
	}

	@Override
	public synchronized void setVisible(boolean visible) {
		if(this.visible == visible) {
			return;
		}
		this.visible = visible;
		for(UUID id : players) {
			Player p = Bukkit.getPlayer(id);
			if(p == null) {
				continue;
			}
			if(visible) {
				p.showBossBar(bb);
			} else {
				p.hideBossBar(bb);
			}
		}
	}

	@Override
	public String toString() {
		return bb.toString();
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof BukkitMCBossBar && bb == ((BukkitMCBossBar) obj).bb;
	}

	@Override
	public int hashCode() {
		return System.identityHashCode(bb);
	}
}
