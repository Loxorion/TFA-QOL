package tfaassist;

import com.google.inject.Provides;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.events.ConfigChanged;
import javax.swing.SwingUtilities;
import java.util.IdentityHashMap;
import java.util.Map;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.Font;
import java.awt.Color;
import java.awt.Rectangle;
import java.util.Collections;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.CameraFocusableEntity;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.PluginChanged;
import net.runelite.client.party.PartyService;
import net.runelite.client.party.WSClient;
import net.runelite.client.plugins.dpscounter.DpsCounterPlugin;
import net.runelite.client.plugins.dpscounter.DpsUpdate;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.plugins.specialcounter.SpecialCounterPlugin;
import net.runelite.client.plugins.specialcounter.SpecialCounterUpdate;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "TFA QOL",
	configName = "tfaqol",
	description = "Raid HUDs, party damage, boss defence, personal tile labels and raid layouts for TFA",
	tags = {"raid", "tfa", "damage", "defence", "party"}
)
public class TfaAssistPlugin extends Plugin
{
	@Inject private RaidReferenceOverlay references;
	private final SettingsLanguage settingsLanguage = new SettingsLanguage();

	@Inject private Client client;
	@Inject private TfaAssistConfig config;
	@Inject private OverlayManager overlays;
	@Inject private ClientThread clientThread;
	@Inject private PartyService partyService;
	@Inject private WSClient partyMessages;
	@Inject private PluginManager pluginManager;
	@Inject private TfaDamageOverlay damageOverlay;
	@Inject private TooltipManager tooltips;
	@Inject private MonsterVitalsOverlay monsterVitalsOverlay;
	@Inject private BossStatusPanel bossStatusPanel;
	@Inject private MinionStatusPanel minionStatusPanel;
	@Inject private ClientToolbar clientToolbar;
	@Inject private TfaSidebarPanel sidebarPanel;
	private NavigationButton sidebarButton;
	private List<MonsterVitals> monsterVitals = Collections.emptyList();
	private final Map<NPC, Integer> healthChanges = new IdentityHashMap<>();
	@Inject private DoorOverlay doorOverlay;
	@Inject private RaidMarks marks;
	private final TfaDamageTracker damageTracker = new TfaDamageTracker();
	private final DefenceDrainTracker defenceDrains = new DefenceDrainTracker();
	private boolean inTfa;
	private volatile boolean nativeDps;
	private List<TfaDoorLabels> doors = Collections.emptyList();

	@Provides
	TfaAssistConfig provideConfig(ConfigManager manager)
	{
		return manager.getConfig(TfaAssistConfig.class);
	}

	@Override
	protected void startUp()
	{
		settingsLanguage.start(client.getCanvas());
		reset();
		nativeDps = pluginManager.getPlugins().stream().anyMatch(p -> p instanceof DpsCounterPlugin && pluginManager.isPluginActive(p));
		partyMessages.registerMessage(DpsUpdate.class);
		partyMessages.registerMessage(SpecialCounterUpdate.class);
		overlays.add(damageOverlay);
		overlays.add(monsterVitalsOverlay);
		overlays.add(bossStatusPanel);
		overlays.add(minionStatusPanel);
		overlays.add(doorOverlay);
		overlays.add(marks);
		overlays.add(references);
		BufferedImage icon = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
		Graphics2D drawing = icon.createGraphics();
		try
		{
			drawing.setColor(new Color(229, 181, 91));
			drawing.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
			drawing.drawString("Q", 3, 20);
		}
		finally
		{
			drawing.dispose();
		}
		sidebarButton = NavigationButton.builder().id("tfa-qol").tooltip("TFA QOL").icon(icon).priority(7).panel(sidebarPanel).build();
		clientToolbar.addNavigation(sidebarButton);
		if (TfaAssistConfig.sidebarOnly(config))
		{
			openSidebar();
		}
	}

	@Override
	protected void shutDown()
	{
		settingsLanguage.stop();
		overlays.remove(damageOverlay);
		overlays.remove(monsterVitalsOverlay);
		overlays.remove(bossStatusPanel);
		overlays.remove(minionStatusPanel);
		if (sidebarButton != null)
		{
			clientToolbar.removeNavigation(sidebarButton);
			sidebarButton = null;
		}
		overlays.remove(doorOverlay);
		overlays.remove(marks);
		overlays.remove(references);
		clientThread.invoke(references::clear);
		if (pluginManager.getPlugins().stream().noneMatch(plugin -> plugin instanceof DpsCounterPlugin && pluginManager.isPluginActive(plugin)))
		{
			partyMessages.unregisterMessage(DpsUpdate.class);
		}
		if (pluginManager.getPlugins().stream().noneMatch(plugin -> plugin instanceof SpecialCounterPlugin && pluginManager.isPluginActive(plugin)))
		{
			partyMessages.unregisterMessage(SpecialCounterUpdate.class);
		}
		reset();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if ("tfaqol".equals(event.getGroup()) && "language".equals(event.getKey()))
		{
			clientThread.invokeLater(sidebarPanel::refresh);
			return;
		}

		if (!"tfaqol".equals(event.getGroup()))
		{
			return;
		}
		if ("manualMarks".equals(event.getKey()) && !config.manualMarks())
		{
			clientThread.invoke(marks::clear);
		}
		if ("overlayPreset".equals(event.getKey()) && TfaAssistConfig.sidebarOnly(config))
		{
			openSidebar();
		}
	}

	private void openSidebar()
	{
		SwingUtilities.invokeLater(() ->
		{
			if (sidebarButton != null)
			{
				clientToolbar.openPanel(sidebarButton);
			}
		});
	}

	@Subscribe
	public void onPluginChanged(PluginChanged event)
	{
		if (event.getPlugin() instanceof DpsCounterPlugin)
		{
			nativeDps = event.isLoaded();
		}
		if (event.getPlugin() instanceof DpsCounterPlugin && !event.isLoaded())
		{
			partyMessages.registerMessage(DpsUpdate.class);
		}
		if (event.getPlugin() instanceof SpecialCounterPlugin && !event.isLoaded())
		{
			partyMessages.registerMessage(SpecialCounterUpdate.class);
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() != GameState.LOGGED_IN)
		{
			leaveScene();
			sidebarPanel.refresh();
			if (event.getGameState() != GameState.LOADING)
			{
				damageTracker.clear();
			}
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (!inTfa || !(event.getActor() instanceof Player))
		{
			return;
		}
		Player caster = (Player) event.getActor();
		if (TfaAssistConfig.trackDefence(config))
		{
			defenceDrains.animation(caster, partyPlayer(), client.getGameCycle());
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (!inTfa)
		{
			return;
		}
		if (config.raidDamage() && event.getActor() instanceof NPC)
		{
			NPC npc = (NPC) event.getActor();
			if (event.getHitsplat().isMine() && !spectating())
			{
				Player local = client.getLocalPlayer();
				if (local != null && local == partyPlayer() && TfaDamageTracker.isCombatNpc(npc))
				{
					int amount = -MonsterVitals.healthChange(event.getHitsplat());
					damageTracker.addDamage(local.getName(), amount);
					// DPS Counter already broadcasts this hitsplat when enabled.
					if (amount > 0 && !nativeDps)
					{
						partyService.send(new DpsUpdate(amount, DefenceDrainTracker.isRaidBoss(npc)));
					}
				}
			}
		}
		if (TfaAssistConfig.monsterLabels(config) && event.getActor() instanceof NPC
			&& TfaRaidScope.combatNpc(((NPC) event.getActor()).getId()))
		{
			if (TfaAssistConfig.trackDefence(config) && partyPlayer() != null)
			{
				defenceDrains.hit((NPC) event.getActor(), event.getHitsplat(), client.getGameCycle());
			}
			int change = MonsterVitals.healthChange(event.getHitsplat());
			if (change != 0)
			{
				healthChanges.merge((NPC) event.getActor(), change, Integer::sum);
			}
		}
	}

	@Subscribe
	public void onDpsUpdate(DpsUpdate event)
	{
		clientThread.invoke(() ->
		{
			if (!inTfa || !config.raidDamage() || event.getHit() <= 0 || event.getHit() > 65535)
			{
				return;
			}
			String sender = damageTracker.sender(partyService, event.getMemberId());
			if (sender != null)
			{
				damageTracker.addDamage(sender, event.getHit());
			}
		});
	}

	private Player partyPlayer()
	{
		Player player = client.getLocalPlayer();
		return !spectating() && damageTracker.sameParty(partyService)
			&& damageTracker.localRaider(player) ? player : null;
	}

	@Subscribe
	public void onSpecialCounterUpdate(SpecialCounterUpdate event)
	{
		clientThread.invoke(() ->
		{
			if (!inTfa || !TfaAssistConfig.trackDefence(config) || event.getWorld() != client.getWorld()
				|| event.getHit() < 0 || event.getHit() > 65535 || event.getWeapon() == null
				|| event.getNpcIndex() < 0 || event.getNpcIndex() >= 65536)
			{
				return;
			}
			String senderName = damageTracker.sender(partyService, event.getMemberId());
			if (senderName == null)
			{
				return;
			}
			Player player = viewedPlayer();
			if (player != null && player.getWorldView() != null)
			{
				WorldView world = player.getWorldView();
				Player attacker = event.getPlayerId() < 0 || event.getPlayerId() >= 2048 ? null
					: world.players().byIndex(event.getPlayerId());
				if (attacker == null || !senderName.equals(TfaDamageTracker.nameKey(attacker.getName())))
				{
					attacker = null;
					for (Player candidate : world.players())
					{
						if (!senderName.isEmpty() && senderName.equals(TfaDamageTracker.nameKey(candidate.getName())))
						{
							attacker = candidate;
							break;
						}
					}
				}
				NPC npc = world.npcs().byIndex(event.getNpcIndex());
				if (npc != null && attacker != null && TfaRaidScope.combatNpc(npc.getId()))
				{
					defenceDrains.partyReport(npc, event.getWeapon(), event.getHit(), client.getGameCycle(), attacker);
				}
			}
		});
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		if (!inTfa)
		{
			return;
		}
		Player player = viewedPlayer();
		if (TfaAssistConfig.trackDefence(config) && player != null)
		{
			defenceDrains.projectile(event.getProjectile(), player.getWorldView(), event.getPosition(), partyPlayer());
		}
	}

	@Subscribe
	public void onMenuOpened(MenuOpened event)
	{
		if (inTfa && config.manualMarks() && !spectating())
		{
			marks.addMenuOption(event);
		}
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		references.spawn(event.getGameObject());
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		references.despawn(event.getGameObject());
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		Player player = viewedPlayer();
		if (client.getGameState() != GameState.LOGGED_IN || player == null
			|| !TfaRaidScope.active(client, player.getWorldView()))
		{
			if (inTfa)
			{
				reset();
				sidebarPanel.refresh();
			}
			return;
		}
		inTfa = true;
		WorldView world = player.getWorldView();
		references.update(world);
		doors = config.doorLabels() ? TfaDoorLabels.observe(world) : Collections.emptyList();
		if (damageTracker.update(client, world, spectating(), partyService))
		{
			defenceDrains.clear();
		}
		defenceDrains.retainRaiders(damageTracker.members());
		if (TfaAssistConfig.trackDefence(config))
		{
			defenceDrains.update(world, client.getGameCycle(), partyPlayer());
		}
		else
		{
			defenceDrains.clear();
		}
		monsterVitals = TfaAssistConfig.monsterLabels(config)
			? MonsterVitals.observe(client, world, monsterVitals, healthChanges, defenceDrains)
			: Collections.emptyList();
		healthChanges.clear();
		sidebarPanel.refresh();
	}

	private void leaveScene()
	{
		inTfa = false;
		references.clear();
		marks.clear();
		doors = Collections.emptyList();
		monsterVitals = Collections.emptyList();
		healthChanges.clear();
		defenceDrains.clear();
	}

	private void reset()
	{
		leaveScene();
		damageTracker.clear();
	}

	void refreshSidebar()
	{
		clientThread.invokeLater(sidebarPanel::refresh);
	}

	List<TfaDoorLabels> doors()
	{
		return doors;
	}

	boolean inTfa()
	{
		return inTfa;
	}

	boolean overBossPanel()
	{
		net.runelite.api.Point mouse = client.getMouseCanvasPosition();
		return mouse != null && TfaAssistConfig.screenBoss(config)
			&& bossStatusPanel.getBounds().contains(mouse.getX(), mouse.getY());
	}

	void showDefenceTooltip(MonsterVitals vitals)
	{
		if (client.isMenuOpen() || !TfaAssistConfig.trackDefence(config))
		{
			return;
		}
		String text = vitals.defenceTooltip();
		if (!text.isEmpty())
		{
			tooltips.add(new Tooltip(text));
		}
	}

	List<MonsterVitals> monsterVitals()
	{
		return monsterVitals;
	}

	Rectangle damageOverlayBounds()
	{
		if (!config.raidDamage() || !damageTracker.visible())
		{
			return null;
		}
		Rectangle bounds = damageOverlay.getBounds();
		if (bounds == null || bounds.isEmpty())
		{
			return null;
		}
		Rectangle padded = new Rectangle(bounds);
		padded.grow(4, 4);
		return padded;
	}

	boolean hasPartyRaiders()
	{
		return !damageTracker.members().isEmpty();
	}

	DefenceDrainTracker defenceDrains()
	{
		return defenceDrains;
	}

	TfaDamageTracker damageTracker()
	{
		return damageTracker;
	}

	boolean spectating()
	{
		return client.getVarbitValue(VarbitID.TFA_CLIENT_SPECTATE_MODE) != 0;
	}

	Player viewedPlayer()
	{
		CameraFocusableEntity focus = client.getCameraFocusEntity();
		return spectating() && focus instanceof Player ? (Player) focus : client.getLocalPlayer();
	}
}
