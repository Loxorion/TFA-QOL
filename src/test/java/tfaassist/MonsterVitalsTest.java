package tfaassist;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.Hitsplat;
import net.runelite.api.HitsplatID;
import net.runelite.api.GameState;
import net.runelite.api.Menu;
import net.runelite.api.MenuEntry;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.WorldView;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.plugins.specialcounter.SpecialWeapon;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class MonsterVitalsTest
{
	@Test
	public void moiaBadgeHidesHammerResultsButKeepsActualDrainAndRalosIcon()
	{
		Client client = mock(Client.class);
		NPC moia = monster("Moia", NpcID.TFA_MOIA, 195, 30, 30);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.partyHit(moia, SpecialWeapon.DRAGON_WARHAMMER, 0, 100);
		tracker.partyHit(moia, SpecialWeapon.ELDER_MAUL, 12, 100);
		when(client.getGameCycle()).thenReturn(110);
		TfaAssistPlugin plugin = mock(TfaAssistPlugin.class);
		when(plugin.defenceDrains()).thenReturn(tracker);
		when(plugin.hasPartyRaiders()).thenReturn(true);
		ItemManager items = mock(ItemManager.class);
		MonsterVitals vitals = MonsterVitals.observe(client, world(moia),
			Collections.emptyList(), Collections.emptyMap(), tracker).get(0);
		Graphics2D draw = new BufferedImage(400, 180, BufferedImage.TYPE_INT_ARGB).createGraphics();
		try
		{
			new MonsterStatusBadge(draw, client, plugin, new TfaAssistConfig() {}, vitals, false)
				.draw(draw, mock(SkillIconManager.class), items, false);
		}
		finally
		{
			draw.dispose();
		}
		verify(items).getImage(SpecialWeapon.TONALZTICS_OF_RALOS.getItemID()[0]);
		verify(items, never()).getImage(SpecialWeapon.DRAGON_WARHAMMER.getItemID()[0]);
		verify(items, never()).getImage(SpecialWeapon.ELDER_MAUL.getItemID()[0]);
		assertEquals(127, vitals.currentDefence);
		assertEquals(Integer.valueOf(1), tracker.successfulHits(moia).get(DefenceDrainTracker.Weapon.MAUL));
		assertEquals(Integer.valueOf(1), tracker.recentMisses(moia, 110).get(DefenceDrainTracker.Weapon.HAMMER));
	}

	@Test
	public void hoverOnBossWorksEvenWithSidePanelPreset()
	{
		Client client = mock(Client.class);
		NPC moia = monster("Moia", NpcID.TFA_MOIA, 195, 30, 30);
		List<MonsterVitals> stats = MonsterVitals.observe(client, world(moia));
		TfaAssistPlugin plugin = mock(TfaAssistPlugin.class);
		when(plugin.inTfa()).thenReturn(true);
		when(plugin.monsterVitals()).thenReturn(stats);
		when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
		Menu menu = mock(Menu.class);
		MenuEntry entry = mock(MenuEntry.class);
		when(client.getMenu()).thenReturn(menu);
		when(menu.getMenuEntries()).thenReturn(new MenuEntry[]{entry});
		when(entry.getNpc()).thenReturn(moia);
		TfaAssistConfig config = new TfaAssistConfig()
		{
			@Override public OverlayPreset overlayPreset() { return OverlayPreset.SIDE_PANEL; }
		};
		MonsterVitalsOverlay overlay = new MonsterVitalsOverlay(client, plugin, config, null, null);
		overlay.render(null);
		when(client.isMenuOpen()).thenReturn(true);
		overlay.render(null);
		verify(plugin).showDefenceTooltip(stats.get(0));
	}

	@Test
	public void moiaTooltipTracksDamagePerRalosProjectileAndStopsAt117()
	{
		Client client = mock(Client.class);
		NPC moia = monster("Moia", NpcID.TFA_MOIA, 195, 30, 30);
		WorldView world = world(moia);
		String initial = MonsterVitals.observe(client, world).get(0).defenceTooltip();
		assertTrue(initial.contains("~195 / min 117 (78 left)"));
		assertTrue(initial.contains("2 hits / 1 charged spec"));
		assertEquals(43, DefenceDrainTracker.ralosDrain(moia));
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.partyHit(moia, SpecialWeapon.TONALZTICS_OF_RALOS, 20, 100);
		String partial = MonsterVitals.observe(client, world, Collections.emptyList(), Collections.emptyMap(), tracker)
			.get(0).defenceTooltip();
		assertTrue(partial.contains("35 left"));
		assertTrue(partial.contains("1 hit / 1 charged spec"));
		tracker.partyHit(moia, SpecialWeapon.TONALZTICS_OF_RALOS, 20, 200);
		String capped = MonsterVitals.observe(client, world, Collections.emptyList(), Collections.emptyMap(), tracker)
			.get(0).defenceTooltip();
		assertTrue(capped.contains("Minimum reached"));
	}

	@Test
	public void tooltipUsesZeroForUncappedBossAndSkipsMinions()
	{
		NPC boss = monster("Dreadnoth", NpcID.TFA_JELLY_BOSS, 125, 30, 30);
		NPC minion = monster("Jelly", NpcID.TFA_JELLY_MINION, 100, 30, 30);
		List<MonsterVitals> observed = MonsterVitals.observe(mock(Client.class), world(boss, minion));
		assertTrue(observed.get(0).defenceTooltip().contains("min 0"));
		assertTrue(observed.get(0).defenceTooltip().contains("5 hits / 3 charged specs"));
		assertEquals("", observed.get(1).defenceTooltip());
	}

	@Test
	public void keepsDifferentNpcInstancesWithTheSameName()
	{
		NPC first = monster("Dagon'hai Rift", NpcID.TFA_DAGONHAI_RIFT, 15, 15, 30);
		NPC second = monster("Dagon'hai Rift", NpcID.TFA_DAGONHAI_RIFT, 15, 29, 30);
		List<MonsterVitals> stats = MonsterVitals.observe(mock(Client.class), world(first, second));
		assertEquals("15", stats.get(0).defenceText());
		assertEquals("15", stats.get(1).defenceText());
	}

	@Test
	public void onlyIncludesCombatNpcsAndKnownBossForms()
	{
		NPC npc = monster("Dagon'hai Rift", NpcID.TFA_DAGONHAI_RIFT, 15, 20, 30);
		assertTrue(MonsterVitals.isMonster(npc));
		when(npc.isDead()).thenReturn(true);
		assertFalse(MonsterVitals.isMonster(npc));
		NPC shopkeeper = mock(NPC.class);
		assertFalse(MonsterVitals.isMonster(shopkeeper));
		NPC cow = monster("Cow", 2790, 1, 30, 30);
		NPC goblin = monster("Goblin", 123, 15, 30, 30);
		NPC ordinaryBoss = monster("General Graardor", 2215, 250, 30, 30);
		assertFalse(MonsterVitals.isMonster(cow));
		assertFalse(MonsterVitals.isMonster(goblin));
		assertFalse(MonsterVitals.isMonster(ordinaryBoss));
		assertTrue(MonsterVitals.observe(mock(Client.class), world(cow, goblin, ordinaryBoss)).isEmpty());
		NPC guardian = monster("Archive Guardian", NpcID.TFA_GUARDIAN, 260, 30, 30);
		List<MonsterVitals> mixed = MonsterVitals.observe(mock(Client.class), world(cow, guardian, goblin));
		assertEquals(1, mixed.size());
		assertEquals(guardian, mixed.get(0).actor);
	}

	@Test
	public void usesCurrentWikiStatsAndHidesTheInertGuardianDefence()
	{
		NPC inert = monster("Inert Guardian", NpcID.TFA_GUARDIAN_BATTERY_ACTIVE, 0, -1, -1);
		NPC jelly = monster("Jelly", NpcID.TFA_JELLY_MINION, 0, -1, -1);
		List<MonsterVitals> stats = MonsterVitals.observe(mock(Client.class), world(inert, jelly));
		assertEquals("", stats.get(0).defenceText());
		assertEquals("100%", stats.get(0).healthText());
		assertTrue(MonsterVitals.compactLabel(inert));
		assertEquals("", stats.get(1).defenceText());
		assertEquals("100%", stats.get(1).healthText());
	}

	@Test
	public void tracksDamageAndHealingWhileTheNpcHealthRatioIsUnchanged()
	{
		NPC npc = monster("Dagon'hai Rift", NpcID.TFA_DAGONHAI_RIFT, 15, 30, 30);
		Client client = mock(Client.class);
		WorldView world = world(npc);
		List<MonsterVitals> stats = MonsterVitals.observe(client, world);
		Hitsplat hitsplat = mock(Hitsplat.class);
		when(hitsplat.getHitsplatType()).thenReturn(HitsplatID.DAMAGE_OTHER);
		when(hitsplat.getAmount()).thenReturn(15);
		stats = MonsterVitals.observe(client, world, stats, Collections.singletonMap(npc, MonsterVitals.healthChange(hitsplat)), null);
		assertEquals("70%", stats.get(0).healthText());
		when(hitsplat.getHitsplatType()).thenReturn(HitsplatID.HEAL);
		when(hitsplat.getAmount()).thenReturn(5);
		stats = MonsterVitals.observe(client, world, stats, Collections.singletonMap(npc, MonsterVitals.healthChange(hitsplat)), null);
		assertEquals("80%", stats.get(0).healthText());
		when(npc.getHealthRatio()).thenReturn(12);
		stats = MonsterVitals.observe(client, world, stats, Collections.emptyMap(), null);
		assertEquals("40%", stats.get(0).healthText());
		when(npc.getHealthRatio()).thenReturn(-1);
		stats = MonsterVitals.observe(client, world, stats, Collections.emptyMap(), null);
		assertEquals("40%", stats.get(0).healthText());
	}

	@Test
	public void readsBothBorkHealthBarsInsteadOfTheFullActorRatio()
	{
		NPC bork = monster("Bork", NpcID.TFA_BORK, 200, 30, 30);
		NPC smork = monster("Smorks", NpcID.TFA_SMORK, 150, 30, 30);
		Client client = mock(Client.class);
		when(client.getWidget(InterfaceID.HpbarHud.UNIVERSE)).thenReturn(mock(Widget.class));
		when(client.getVarpValue(VarPlayerID.HPBAR_HUD_NPC)).thenReturn(NpcID.TFA_BORK_SMORK_HP_UI_HANDLER);
		when(client.getVarpValue(VarPlayerID.HPBAR_HUD_SHOW_EXTRA_BAR)).thenReturn(1);
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_HP)).thenReturn(750);
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_BASEHP)).thenReturn(1500);
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_EXTRA_CURRENT)).thenReturn(120);
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_EXTRA_BASE)).thenReturn(600);
		List<MonsterVitals> stats = MonsterVitals.observe(client, world(bork, smork));
		assertEquals("50%", stats.get(0).healthText());
		assertEquals("20%", stats.get(1).healthText());
	}

	@Test
	public void corpseUsesACompactHpOnlyLabel()
	{
		NPC corpse = monster("Corpse", NpcID.TFA_XARTH_CORPSE, 10, 15, 30);
		MonsterVitals stats = MonsterVitals.observe(mock(Client.class), world(corpse)).get(0);
		assertEquals("", stats.defenceText());
		assertEquals("50%", stats.healthText());
		assertTrue(MonsterVitals.compactLabel(corpse));
	}

	private static NPC monster(String name, int id, int defence, int ratio, int scale)
	{
		NPC npc = mock(NPC.class);
		NPCComposition definition = mock(NPCComposition.class);
		int[] baseStats = new int[6];
		baseStats[NPCComposition.STAT_DEFENCE] = defence;
		baseStats[NPCComposition.STAT_HITPOINTS] = 50;
		when(npc.getId()).thenReturn(id);
		when(npc.getName()).thenReturn(name);
		when(npc.getComposition()).thenReturn(definition);
		when(definition.getStats()).thenReturn(baseStats);
		when(definition.getActions()).thenReturn(new String[]{"Attack"});
		when(npc.getHealthRatio()).thenReturn(ratio);
		when(npc.getHealthScale()).thenReturn(scale);
		return npc;
	}

	private static WorldView world(NPC... npcs)
	{
		WorldView world = mock(WorldView.class);
		@SuppressWarnings("unchecked")
		IndexedObjectSet<NPC> set = mock(IndexedObjectSet.class);
		when(set.iterator()).thenAnswer(ignored -> Arrays.asList(npcs).iterator());
		doReturn(set).when(world).npcs();
		return world;
	}
}
