package tfaassist;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import net.runelite.api.Client;
import net.runelite.api.Hitsplat;
import net.runelite.api.HitsplatID;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.party.PartyMember;
import net.runelite.client.party.PartyService;
import net.runelite.client.plugins.dpscounter.DpsUpdate;
import net.runelite.client.plugins.specialcounter.SpecialCounterUpdate;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;

public class TfaDamageTrackerTest
{
	private final Client client = mock(Client.class);
	private final WorldView world = mock(WorldView.class);
	private final Player local = mock(Player.class);
	private final PartyService party = mock(PartyService.class);
	private final NPC boss = mock(NPC.class);
	private final TfaDamageTracker tracker = new TfaDamageTracker();
	private PartyMember me;
	private PartyMember ally;

	private PartyMember member(long id, String name)
	{
		PartyMember member = mock(PartyMember.class);
		when(member.getMemberId()).thenReturn(id);
		when(member.getDisplayName()).thenReturn(name);
		when(member.isLoggedIn()).thenReturn(true);
		when(party.getMemberById(id)).thenReturn(member);
		return member;
	}

	@org.junit.Before
	@SuppressWarnings("unchecked")
	public void setup()
	{
		when(client.getLocalPlayer()).thenReturn(local);
		when(local.getName()).thenReturn("Me");
		when(local.getWorldView()).thenReturn(world);
		when(client.getVarcStrValue(VarClientID.TFA_CLIENT_NAME0)).thenReturn("Me");
		when(client.getVarcStrValue(VarClientID.TFA_CLIENT_NAME1)).thenReturn("My_Ally");
		when(client.getVarcStrValue(VarClientID.TFA_CLIENT_NAME2)).thenReturn("Other");
		when(boss.getId()).thenReturn(NpcID.TFA_GUARDIAN);
		IndexedObjectSet<NPC> npcs = mock(IndexedObjectSet.class);
		when(npcs.iterator()).thenAnswer(call -> Collections.singletonList(boss).iterator());
		doReturn(npcs).when(world).npcs();
		me = member(1L, "ME");
		ally = member(2L, "My\u00a0Ally");
		PartyMember outside = member(3L, "Outside");
		when(party.isInParty()).thenReturn(true);
		when(party.getPartyId()).thenReturn(77L);
		when(party.getLocalMember()).thenReturn(me);
		when(party.getMembers()).thenReturn(Arrays.asList(me, ally, outside));
		tracker.update(client, world, false, party);
	}

	@Test
	public void onlyTheIntersectionCanContributeEvenWhenTheHudIsPartial()
	{
		assertTrue(tracker.visible());
		assertEquals(2, tracker.rows().size());
		assertEquals("my ally", tracker.sender(party, 2));
		assertEquals(null, tracker.sender(party, 3));
		assertEquals(null, tracker.sender(party, 1));
		tracker.addDamage("Other", 99);
		tracker.addDamage("Outside", 99);
		tracker.addDamage("Me", 18);
		tracker.addDamage("MY_ALLY", 42);
		assertEquals("60", tracker.summary(tracker.rows()));
		assertEquals("My Ally", tracker.rows().get(0).getKey());
		when(client.getVarcStrValue(VarClientID.TFA_CLIENT_NAME1)).thenReturn("");
		tracker.update(client, world, false, party);
		assertEquals(1, tracker.rows().size());
		assertEquals("18", tracker.summary(tracker.rows()));
		when(client.getVarcStrValue(VarClientID.TFA_CLIENT_NAME0)).thenReturn("");
		tracker.update(client, world, false, party);
		assertFalse(tracker.visible());
	}

	@Test
	public void spectatingExcludesSelfAndNeverEstimatesUnreportedDamage()
	{
		tracker.update(client, world, true, party);
		assertEquals(1, tracker.rows().size());
		assertEquals(Integer.valueOf(-1), tracker.rows().get(0).getValue());
		assertFalse(tracker.localRaider(local));
		assertEquals("--", tracker.summary(tracker.rows()));
		when(ally.isLoggedIn()).thenReturn(false);
		tracker.update(client, world, true, party);
		assertFalse(tracker.visible());
	}

	@Test
	public void leavingOrChangingPartiesClearsOldDamage()
	{
		tracker.addDamage("Me", 42);
		when(party.getPartyId()).thenReturn(99L);
		assertTrue(tracker.update(client, world, false, party));
		assertEquals("--", tracker.summary(tracker.rows()));
		when(party.isInParty()).thenReturn(false);
		tracker.update(client, world, false, party);
		assertTrue(tracker.rows().isEmpty());
		assertEquals(null, tracker.sender(party, 2));
	}

	@Test
	public void acceptsLocalAndAuthenticatedReportsButNeverCopiesAnAnonymousHit() throws ReflectiveOperationException
	{
		TfaAssistConfig config = mock(TfaAssistConfig.class);
		when(config.raidDamage()).thenReturn(true);
		TfaAssistPlugin plugin = prepare(config);
		TfaDamageTracker damage = plugin.damageTracker();
		damage.update(client, world, false, party);
		plugin.onHitsplatApplied(hit(boss, HitsplatID.DAMAGE_ME, 50));
		verify(party).send(argThat((DpsUpdate msg) -> msg.getHit() == 50 && msg.isBoss()));
		setField(plugin, "nativeDps", true);
		plugin.onHitsplatApplied(hit(boss, HitsplatID.DAMAGE_OTHER, 77));
		plugin.onHitsplatApplied(hit(boss, HitsplatID.DAMAGE_ME, 7));
		verify(party, times(1)).send(any());
		DpsUpdate report = new DpsUpdate(21, true);
		for (long id : new long[]{1, 3, 999, 2, 2})
		{
			report.setMemberId(id);
			plugin.onDpsUpdate(report);
		}
		assertEquals(57, total(damage, "Me"));
		assertEquals(42, total(damage, "My Ally"));
		assertEquals("99", damage.summary(damage.rows()));
	}

	@Test
	public void onlyAnActivePartyAndRaidCanSendDamage()
	{
		when(party.getMembers()).thenReturn(Collections.singletonList(me));
		tracker.update(client, world, false, party);
		assertEquals(null, tracker.sender(party, 2));
		assertEquals(1, tracker.rows().size());
		when(client.getVarcStrValue(VarClientID.TFA_CLIENT_NAME0)).thenReturn("Other");
		tracker.update(client, world, false, party);
		assertFalse(tracker.localRaider(local));
		assertTrue(tracker.rows().isEmpty());
	}

	private TfaAssistPlugin prepare(TfaAssistConfig config) throws ReflectiveOperationException
	{
		TfaAssistPlugin plugin = new TfaAssistPlugin();
		setField(plugin, "client", client);
		setField(plugin, "config", config);
		setField(plugin, "inTfa", true);
		setField(plugin, "partyService", party);
		ClientThread thread = mock(ClientThread.class);
		setField(plugin, "clientThread", thread);
		doAnswer(inv -> {
			((Runnable) inv.getArgument(0)).run();
			return null;
		}).when(thread).invoke(any(Runnable.class));
		return plugin;
	}

	@Test
	@SuppressWarnings("unchecked")
	public void specialReportsRequireBothMembershipsAndNeverCountTheLocalEcho() throws ReflectiveOperationException
	{
		TfaAssistConfig config = mock(TfaAssistConfig.class);
		when(config.specialHits()).thenReturn(true);
		TfaAssistPlugin plugin = prepare(config);
		plugin.damageTracker().update(client, world, false, party);
		Player sender = mock(Player.class);
		when(sender.getName()).thenReturn("My_Ally");
		IndexedObjectSet<Player> players = mock(IndexedObjectSet.class);
		doReturn(players).when(world).players();
		when(players.byIndex(5)).thenReturn(sender);
		when(players.iterator()).thenAnswer(ignored -> Collections.singletonList(sender).iterator());
		when(world.npcs().byIndex(12)).thenReturn(boss);
		when(client.getWorld()).thenReturn(480);
		for (long id : new long[]{1, 3, 99, 2, 2})
		{
			SpecialCounterUpdate report = new SpecialCounterUpdate(12, DefenceDrainTracker.Weapon.RALOS.special, 2, 480, 5);
			report.setMemberId(id);
			plugin.onSpecialCounterUpdate(report);
			int expected = id == 2 ? 2 : 0;
			assertEquals(Integer.valueOf(expected), plugin.defenceDrains().successfulHits(boss).get(DefenceDrainTracker.Weapon.RALOS));
		}
		assertEquals(Integer.valueOf(2), plugin.defenceDrains().successfulHits(boss).get(DefenceDrainTracker.Weapon.RALOS));
		when(client.getGameCycle()).thenReturn(180);
		when(client.getWorld()).thenReturn(481);
		SpecialCounterUpdate stale = new SpecialCounterUpdate(12, DefenceDrainTracker.Weapon.RALOS.special, 2, 480, 5);
		stale.setMemberId(2L);
		plugin.onSpecialCounterUpdate(stale);
		assertEquals(Integer.valueOf(2), plugin.defenceDrains().successfulHits(boss).get(DefenceDrainTracker.Weapon.RALOS));
	}

	private static void setField(TfaAssistPlugin plugin, String name, Object value) throws ReflectiveOperationException
	{
		Field field = TfaAssistPlugin.class.getDeclaredField(name);
		field.setAccessible(true);
		field.set(plugin, value);
	}

	private static HitsplatApplied hit(NPC target, int type, int amount)
	{
		Hitsplat hit = mock(Hitsplat.class, CALLS_REAL_METHODS);
		when(hit.getHitsplatType()).thenReturn(type);
		when(hit.getAmount()).thenReturn(amount);
		HitsplatApplied event = new HitsplatApplied();
		event.setActor(target);
		event.setHitsplat(hit);
		return event;
	}

	private static int total(TfaDamageTracker tracker, String name)
	{
		return tracker.rows().stream().filter(row -> name.equals(row.getKey()))
			.findFirst().orElseThrow().getValue();
	}
}
