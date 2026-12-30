package tfaassist;

import java.util.Collections;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.runelite.api.Hitsplat;
import net.runelite.api.ActorSpotAnim;
import net.runelite.api.IterableHashTable;
import net.runelite.api.Player;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Projectile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.plugins.specialcounter.SpecialWeapon;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DefenceDrainTrackerTest
{
	@Test
	public void reducesCurrentDefenceForHammerAndMaulWithoutPassingTheBossCap()
	{
		NPC boss = mock(NPC.class);
		when(boss.getId()).thenReturn(NpcID.TFA_BORK);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.partyHit(boss, SpecialWeapon.DRAGON_WARHAMMER, 25, 100);
		assertEquals(210, tracker.current(boss));
		tracker.partyHit(boss, SpecialWeapon.ELDER_MAUL, 30, 130);
		assertEquals(180, tracker.current(boss));
	}

	@Test
	public void ralosDrainsPerSuccessfulHitUsingMagicLevelAndDoesNotCountMisses()
	{
		NPC npc = mock(NPC.class);
		NPCComposition definition = mock(NPCComposition.class);
		int[] stats = new int[6];
		stats[NPCComposition.STAT_DEFENCE] = 100;
		stats[NPCComposition.STAT_MAGIC] = 200;
		when(npc.getId()).thenReturn(NpcID.TFA_DAGONHAI_RIFT);
		when(npc.getComposition()).thenReturn(definition);
		when(definition.getStats()).thenReturn(stats);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.partyHit(npc, SpecialWeapon.TONALZTICS_OF_RALOS, 10, 100);
		assertEquals(75, tracker.current(npc));
		tracker.partyHit(npc, SpecialWeapon.TONALZTICS_OF_RALOS, 0, 130);
		assertEquals(75, tracker.current(npc));
		tracker.partyHit(npc, SpecialWeapon.TONALZTICS_OF_RALOS, 20, 130);
		assertEquals(50, tracker.current(npc));
	}

	@Test
	public void guardianUsesWikiMagicAndKeepsTheCountAtTheDefenceCap()
	{
		NPC guardian = mock(NPC.class);
		when(guardian.getId()).thenReturn(NpcID.TFA_GUARDIAN);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.partyHit(guardian, SpecialWeapon.TONALZTICS_OF_RALOS, 18, 100);
		assertEquals(229, tracker.current(guardian));
		tracker.partyHit(guardian, SpecialWeapon.TONALZTICS_OF_RALOS, 0, 130);
		assertEquals(Integer.valueOf(1), tracker.successfulHits(guardian).get(DefenceDrainTracker.Weapon.RALOS));
		assertEquals(Integer.valueOf(1), tracker.recentMisses(guardian, 130).get(DefenceDrainTracker.Weapon.RALOS));
		assertTrue(tracker.recentMisses(guardian, 280).isEmpty());
		for (int i = 0; i < 4; i++)
		{
			tracker.partyHit(guardian, SpecialWeapon.TONALZTICS_OF_RALOS, 10, 160 + i * 30);
		}
		assertEquals(156, tracker.current(guardian));
		assertEquals(Integer.valueOf(5), tracker.successfulHits(guardian).get(DefenceDrainTracker.Weapon.RALOS));
	}

	@Test
	public void anonymousRalosProjectilesNeverClaimDamageFromTheTargetTile()
	{
		NPC guardian = mock(NPC.class);
		when(guardian.getId()).thenReturn(NpcID.TFA_GUARDIAN_UNSHIELDED);
		WorldPoint tile = new WorldPoint(4000, 4000, 0);
		when(guardian.getWorldArea()).thenReturn(new WorldArea(tile, 5, 5));
		WorldView world = mock(WorldView.class);
		@SuppressWarnings("unchecked")
		IndexedObjectSet<NPC> npcs = mock(IndexedObjectSet.class);
		when(npcs.iterator()).thenAnswer(ignored -> Collections.singletonList(guardian).iterator());
		doReturn(npcs).when(world).npcs();
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		Hitsplat hit = mock(Hitsplat.class);
		when(hit.isOthers()).thenReturn(true);
		when(hit.getAmount()).thenReturn(16);
		tracker.hit(guardian, hit, 100);
		Hitsplat miss = mock(Hitsplat.class);
		when(miss.isOthers()).thenReturn(true);
		tracker.hit(guardian, miss, 100);
		for (int id : new int[]{SpotanimID.PROJANIM_GLAIVE_01_SPECIAL, SpotanimID.PROJANIM_GLAIVE_02_SPECIAL})
		{
			Projectile projectile = mock(Projectile.class);
			when(projectile.getId()).thenReturn(id);
			when(projectile.getTargetPoint()).thenReturn(tile);
			when(projectile.getEndCycle()).thenReturn(100);
			tracker.projectile(projectile, world, null, null);
		}
		tracker.update(world, 130);
		assertEquals(-1, tracker.current(guardian));
		assertEquals(Integer.valueOf(0), tracker.successfulHits(guardian).get(DefenceDrainTracker.Weapon.RALOS));
		assertTrue(tracker.recentMisses(guardian, 130).isEmpty());
	}

	@Test
	public void chargedRalosDoubleMissOnSmorksDoesNotConsumeOtherPlayersDamage()
	{
		NPC tower = mock(NPC.class);
		when(tower.getId()).thenReturn(NpcID.TFA_SMORK);
		WorldView world = mock(WorldView.class);
		@SuppressWarnings("unchecked")
		IndexedObjectSet<NPC> npcs = mock(IndexedObjectSet.class);
		when(npcs.iterator()).thenAnswer(ignored -> Collections.singletonList(tower).iterator());
		doReturn(npcs).when(world).npcs();
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		Player local = attacker(tower, AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL);
		int cycle = 100;
		for (int id : new int[]{SpotanimID.PROJANIM_GLAIVE_01_SPECIAL, SpotanimID.PROJANIM_GLAIVE_02_SPECIAL})
		{
			Projectile projectile = specialProjectile(tower, local, id, 60, cycle);
			tracker.projectile(projectile, world, null, local);
			Hitsplat otherHit = mock(Hitsplat.class);
			when(otherHit.isOthers()).thenReturn(true);
			when(otherHit.getAmount()).thenReturn(25);
			tracker.hit(tower, otherHit, cycle);
			Hitsplat miss = mock(Hitsplat.class);
			when(miss.isMine()).thenReturn(true);
			tracker.hit(tower, miss, cycle + 10);
			cycle += 30;
		}
		tracker.update(world, 160);
		assertEquals(Integer.valueOf(0), tracker.successfulHits(tower).get(DefenceDrainTracker.Weapon.RALOS));
		assertEquals(Integer.valueOf(2), tracker.recentMisses(tower, 160).get(DefenceDrainTracker.Weapon.RALOS));
		assertEquals(-1, tracker.current(tower));
	}
	@Test
	public void moiaRetainsDrainDuringBriefDisappearanceWithBinders()
	{
		NPC moia = mock(NPC.class);
		NPC returned = mock(NPC.class);
		NPC binder = mock(NPC.class);
		when(moia.getId()).thenReturn(NpcID.TFA_MOIA);
		when(returned.getId()).thenReturn(NpcID.TFA_MOIA);
		when(returned.getIndex()).thenReturn(8);
		when(binder.getId()).thenReturn(NpcID.TFA_MOIA_MINION);
		WorldView world = mock(WorldView.class);
		@SuppressWarnings("unchecked")
		IndexedObjectSet<NPC> npcs = mock(IndexedObjectSet.class);
		when(npcs.iterator()).thenAnswer(ignored -> Arrays.asList(moia, binder).iterator());
		doReturn(npcs).when(world).npcs();
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.update(world, 100);
		tracker.partyHit(moia, SpecialWeapon.ELDER_MAUL, 25, 100);
		int reduced = tracker.current(moia);
		when(npcs.iterator()).thenAnswer(ignored -> Collections.singletonList(binder).iterator());
		tracker.update(world, 130);
		when(npcs.iterator()).thenAnswer(ignored -> Arrays.asList(returned, binder).iterator());
		tracker.update(world, 430);
		assertEquals(reduced, tracker.current(returned));
		assertEquals(Integer.valueOf(1), tracker.successfulHits(returned).get(DefenceDrainTracker.Weapon.MAUL));
	}
	@Test
	public void retainsEachBossDrainOnActorReplacementAndKeepsNewEncountersSeparate()
	{
		int[] bosses = {NpcID.TFA_GUARDIAN, NpcID.TFA_BORK, NpcID.TFA_SMORK, NpcID.TFA_EZEKIEL,
			NpcID.TFA_JELLY_BOSS, NpcID.TFA_MOIA, NpcID.TFA_XARTH, NpcID.TFA_DAGONHAI_LEADER,
			NpcID.TFA_DAGONHAI_MINION_1, NpcID.TFA_DAGONHAI_MINION_2, NpcID.TFA_OCELLUS_P3};
		for (int id : bosses)
		{
			NPC original = mock(NPC.class);
			when(original.getId()).thenReturn(id);
			NPC replacement = mock(NPC.class);
			when(replacement.getId()).thenReturn(id);
			when(replacement.getIndex()).thenReturn(11);
			AtomicReference<List<NPC>> actors = new AtomicReference<>(Collections.singletonList(original));
			WorldView world = changingWorld(actors);
			DefenceDrainTracker tracker = new DefenceDrainTracker();
			tracker.update(world, 100);
			tracker.partyHit(original, SpecialWeapon.ELDER_MAUL, 10, 100);
			int reduced = tracker.current(original);
			actors.set(Collections.emptyList());
			tracker.update(world, 130);
			actors.set(Collections.singletonList(replacement));
			tracker.update(world, 250);
			assertEquals("boss " + id, reduced, tracker.current(replacement));
			assertEquals(Integer.valueOf(1), tracker.successfulHits(replacement).get(DefenceDrainTracker.Weapon.MAUL));
			when(replacement.isDead()).thenReturn(true);
			if (id == NpcID.TFA_GUARDIAN)
			{
				when(replacement.getAnimation()).thenReturn(net.runelite.api.gameval.AnimationID.NPC_ARCHIVE_GUARDIAN_DEATH01);
			}
			actors.set(Collections.emptyList());
			tracker.update(world, 280);
			NPC newFight = mock(NPC.class);
			when(newFight.getId()).thenReturn(id);
			actors.set(Collections.singletonList(newFight));
			tracker.update(world, 310);
			assertEquals(-1, tracker.current(newFight));
		}
	}

	@Test
	public void ocellusBladeAndFirstPhaseAreSeparateFromFinalQuadrants()
	{
		NPC boss = mock(NPC.class);
		when(boss.getId()).thenReturn(NpcID.TFA_OCELLUS_P1);
		AtomicReference<List<NPC>> actors = new AtomicReference<>(Collections.singletonList(boss));
		WorldView world = changingWorld(actors);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.update(world, 100);
		tracker.partyHit(boss, SpecialWeapon.ELDER_MAUL, 10, 100);
		assertEquals(140, tracker.current(boss));
		when(boss.getId()).thenReturn(NpcID.TFA_OCELLUS_P2_SWORD_HITBOX);
		tracker.update(world, 130);
		assertEquals(-1, tracker.current(boss));
		tracker.partyHit(boss, SpecialWeapon.ELDER_MAUL, 10, 130);
		when(boss.getId()).thenReturn(NpcID.TFA_OCELLUS_P3);
		tracker.update(world, 160);
		assertEquals(-1, tracker.current(boss));
		tracker.partyHit(boss, SpecialWeapon.ELDER_MAUL, 10, 160);
		assertEquals(163, tracker.current(boss));
		NPC finalQuadrant = mock(NPC.class);
		when(finalQuadrant.getId()).thenReturn(NpcID.TFA_OCELLUS_P3);
		actors.set(Collections.singletonList(finalQuadrant));
		tracker.update(world, 190);
		assertEquals(163, tracker.current(finalQuadrant));
	}

	@Test
	public void dagonHaiShieldTransformPreservesEachIndividualBoss()
	{
		NPC elder = mock(NPC.class);
		when(elder.getId()).thenReturn(NpcID.TFA_DAGONHAI_LEADER);
		AtomicReference<List<NPC>> actors = new AtomicReference<>(Collections.singletonList(elder));
		WorldView world = changingWorld(actors);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.update(world, 100);
		tracker.partyHit(elder, SpecialWeapon.ELDER_MAUL, 10, 100);
		when(elder.getId()).thenReturn(NpcID.TFA_DAGONHAI_LEADER_UNSHIELDED);
		tracker.update(world, 130);
		assertEquals(65, tracker.current(elder));
	}

	@Test
	public void twoChargedRalosSpecialsWithOverlappingGraphicsCountFourHitsOnly()
	{
		NPC guardian = mock(NPC.class);
		when(guardian.getId()).thenReturn(NpcID.TFA_GUARDIAN);
		WorldView world = changingWorld(new AtomicReference<>(Collections.singletonList(guardian)));
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		Player first = attacker(guardian, AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL);
		Player second = attacker(guardian, AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL);
		tracker.partyReport(guardian, DefenceDrainTracker.Weapon.RALOS.special, 2, 130, first);
		tracker.partyReport(guardian, DefenceDrainTracker.Weapon.RALOS.special, 2, 130, second);
		tracker.partyReport(guardian, DefenceDrainTracker.Weapon.RALOS.special, 2, 160, first);
		tracker.animation(first, null, 70);
		tracker.animation(second, null, 71);

		for (Player player : Arrays.asList(first, second))
		{
			for (int id : new int[]{SpotanimID.PROJANIM_GLAIVE_01_SPECIAL, SpotanimID.PROJANIM_GLAIVE_02_SPECIAL})
			{
				Projectile projectile = specialProjectile(guardian, player, id, 70, 130);
				tracker.projectile(projectile, world, null, null);
				tracker.projectile(projectile, world, null, null);
				tracker.projectile(specialProjectile(guardian, player, id, 70, 130), world, null, null);
				tracker.hit(guardian, damage(17), 130);
			}
		}

		ActorSpotAnim a = graphic(SpotanimID.VFX_GLAIVE_01_IMPACT_SPECIAL_01, 130);
		ActorSpotAnim b = graphic(SpotanimID.VFX_GLAIVE_01_IMPACT_SPECIAL_01, 131);
		ActorSpotAnim c = graphic(SpotanimID.VFX_GLAIVE_02_IMPACT_SPECIAL_01, 130);
		ActorSpotAnim d = graphic(SpotanimID.VFX_GLAIVE_02_IMPACT_SPECIAL_01, 131);
		@SuppressWarnings("unchecked")
		IterableHashTable<ActorSpotAnim> graphics = mock(IterableHashTable.class);
		when(graphics.iterator()).thenAnswer(ignored -> Arrays.asList(a, b, c, d).iterator());
		doReturn(graphics).when(guardian).getSpotAnims();

		tracker.update(world, 160);
		assertEquals(Integer.valueOf(4), tracker.successfulHits(guardian).get(DefenceDrainTracker.Weapon.RALOS));
		// Normal damage arrives while both animations remain attached to the target.
		tracker.hit(guardian, damage(19), 160);
		tracker.hit(guardian, damage(22), 160);
		tracker.update(world, 190);
		assertEquals(Integer.valueOf(4), tracker.successfulHits(guardian).get(DefenceDrainTracker.Weapon.RALOS));
	}

	@Test
	public void onePartyRalosMessageCountsBothProjectilesAndRespectsTheFloor()
	{
		NPC boss = mock(NPC.class);
		when(boss.getId()).thenReturn(NpcID.TFA_GUARDIAN);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		Player player = attacker(boss, AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL);
		tracker.animation(player, null, 70);
		tracker.partyReport(boss, DefenceDrainTracker.Weapon.RALOS.special, 2, 130, player);
		assertEquals(Integer.valueOf(2), tracker.successfulHits(boss).get(DefenceDrainTracker.Weapon.RALOS));
		assertEquals(198, tracker.current(boss));
		tracker.partyReport(boss, DefenceDrainTracker.Weapon.RALOS.special, 1, 310, player);
		assertEquals(Integer.valueOf(3), tracker.successfulHits(boss).get(DefenceDrainTracker.Weapon.RALOS));
		int level = tracker.current(boss);
		tracker.partyReport(boss, DefenceDrainTracker.Weapon.RALOS.special, 0, 490, player);
		assertEquals(level, tracker.current(boss));
		assertEquals(Integer.valueOf(3), tracker.successfulHits(boss).get(DefenceDrainTracker.Weapon.RALOS));
		tracker.partyReport(boss, SpecialWeapon.DRAGON_WARHAMMER, 0, 610, player);
		assertEquals(level, tracker.current(boss));
		tracker.partyReport(boss, SpecialWeapon.DRAGON_WARHAMMER, 1, 790, player);
		assertEquals(156, tracker.current(boss));
		assertEquals(Integer.valueOf(1), tracker.successfulHits(boss).get(DefenceDrainTracker.Weapon.HAMMER));
	}

	@Test
	public void partyResultsAndLateAnimationOrProjectileAreTheSameSpecialHits()
	{
		NPC target = mock(NPC.class);
		when(target.getId()).thenReturn(NpcID.TFA_SMORK);
		WorldView world = changingWorld(new AtomicReference<>(Collections.singletonList(target)));
		Player player = attacker(target, AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.partyHit(target, SpecialWeapon.TONALZTICS_OF_RALOS, 17, 130, player);
		tracker.partyHit(target, SpecialWeapon.TONALZTICS_OF_RALOS, 20, 130, player);
		tracker.animation(player, null, 70);
		tracker.projectile(specialProjectile(target, player, SpotanimID.PROJANIM_GLAIVE_01_SPECIAL, 70, 130), world, null, null);
		tracker.projectile(specialProjectile(target, player, SpotanimID.PROJANIM_GLAIVE_02_SPECIAL, 70, 130), world, null, null);
		tracker.hit(target, damage(17), 130);
		tracker.hit(target, damage(20), 130);
		tracker.update(world, 160);
		assertEquals(Integer.valueOf(2), tracker.successfulHits(target).get(DefenceDrainTracker.Weapon.RALOS));
	}

	@Test
	public void repeatedMeleeAnimationAndPartyReportCountEachActualSpecialOnce()
	{
		NPC boss = mock(NPC.class);
		when(boss.getId()).thenReturn(NpcID.TFA_JELLY_BOSS);
		WorldView world = changingWorld(new AtomicReference<>(Collections.singletonList(boss)));
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		Player hammer = attacker(boss, AnimationID.DRAGON_WARHAMMER_SA_PLAYER);
		Player maul = attacker(boss, AnimationID.HUMAN_ELDER_MAUL_SPEC);
		for (int cycle : new int[]{100, 250})
		{
			tracker.animation(hammer, null, cycle);
			tracker.animation(hammer, null, cycle + 1);
			tracker.animation(maul, null, cycle);
			tracker.animation(maul, null, cycle + 1);
			tracker.partyHit(boss, SpecialWeapon.DRAGON_WARHAMMER, 18, cycle + 30, hammer);
			tracker.partyHit(boss, SpecialWeapon.ELDER_MAUL, 22, cycle + 30, maul);
			tracker.hit(boss, damage(18), cycle + 30);
			tracker.hit(boss, damage(22), cycle + 30);
			tracker.update(world, cycle + 60);
			tracker.hit(boss, damage(25), cycle + 60);
			tracker.hit(boss, damage(26), cycle + 60);
			tracker.update(world, cycle + 90);
		}
		assertEquals(Integer.valueOf(2), tracker.successfulHits(boss).get(DefenceDrainTracker.Weapon.HAMMER));
		assertEquals(Integer.valueOf(2), tracker.successfulHits(boss).get(DefenceDrainTracker.Weapon.MAUL));
	}

	@Test
	public void damageAndMissFromSeparateChargedSpecialsRemainDistinctEvenAtSameTick()
	{
		NPC target = mock(NPC.class);
		when(target.getId()).thenReturn(NpcID.TFA_SMORK);
		WorldView world = changingWorld(new AtomicReference<>(Collections.singletonList(target)));
		Player first = attacker(target, AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL);
		Player second = attacker(target, AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		for (Player player : Arrays.asList(first, second))
		{
			tracker.animation(player, null, 70);
			tracker.projectile(specialProjectile(target, player, SpotanimID.PROJANIM_GLAIVE_01_SPECIAL, 70, 130), world, null, null);
			tracker.projectile(specialProjectile(target, player, SpotanimID.PROJANIM_GLAIVE_02_SPECIAL, 70, 130), world, null, null);
		}
		tracker.partyReport(target, DefenceDrainTracker.Weapon.RALOS.special, 2, 130, first);
		tracker.partyReport(target, DefenceDrainTracker.Weapon.RALOS.special, 0, 130, second);
		for (int amount : new int[]{16, 0, 16, 0})
		{
			tracker.hit(target, damage(amount), 130);
		}
		tracker.update(world, 160);
		assertEquals(Integer.valueOf(2), tracker.successfulHits(target).get(DefenceDrainTracker.Weapon.RALOS));
		assertEquals(Integer.valueOf(2), tracker.recentMisses(target, 160).get(DefenceDrainTracker.Weapon.RALOS));
	}

	@Test
	public void simultaneousTeamHammersCountOnlyTheSuccessfulHit()
	{
		NPC boss = mock(NPC.class);
		when(boss.getId()).thenReturn(NpcID.TFA_BORK);
		WorldView world = changingWorld(new AtomicReference<>(Collections.singletonList(boss)));
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		Player first = attacker(boss, AnimationID.DRAGON_WARHAMMER_SA_PLAYER);
		Player second = attacker(boss, AnimationID.DRAGON_WARHAMMER_SA_PLAYER);
		tracker.partyReport(boss, DefenceDrainTracker.Weapon.HAMMER.special, 1, 130, first);
		tracker.partyReport(boss, DefenceDrainTracker.Weapon.HAMMER.special, 0, 130, second);
		tracker.hit(boss, damage(0), 130);
		tracker.hit(boss, damage(25), 130);
		tracker.update(world, 160);
		assertEquals(Integer.valueOf(1), tracker.successfulHits(boss).get(DefenceDrainTracker.Weapon.HAMMER));
		assertEquals(Integer.valueOf(1), tracker.recentMisses(boss, 160).get(DefenceDrainTracker.Weapon.HAMMER));
		assertEquals(210, tracker.current(boss));
		assertTrue(tracker.recentMisses(boss, 250).isEmpty());
	}

	@Test
	public void localAnimationObservedBeforeInteractionIsAvailableStillCountsHit()
	{
		NPC boss = mock(NPC.class);
		when(boss.getId()).thenReturn(NpcID.TFA_BORK);
		Player player = attacker(boss, AnimationID.DRAGON_WARHAMMER_SA_PLAYER);
		when(player.getInteracting()).thenReturn(null);
		WorldView world = changingWorld(new AtomicReference<>(Collections.singletonList(boss)));
		@SuppressWarnings("unchecked")
		IndexedObjectSet<Player> players = mock(IndexedObjectSet.class);
		when(players.iterator()).thenAnswer(ignored -> Collections.singletonList(player).iterator());
		doReturn(players).when(world).players();
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.animation(player, player, 100);
		when(player.getInteracting()).thenReturn(boss);
		tracker.hit(boss, damage(20), 130);
		tracker.update(world, 130, player);
		tracker.update(world, 160, player);
		assertEquals(Integer.valueOf(1), tracker.successfulHits(boss).get(DefenceDrainTracker.Weapon.HAMMER));
		// A still-running attack animation must not be counted again on every game tick.
		tracker.hit(boss, damage(20), 190);
		tracker.update(world, 220, player);
		assertEquals(Integer.valueOf(1), tracker.successfulHits(boss).get(DefenceDrainTracker.Weapon.HAMMER));
	}

	@Test
	public void mixedRemoteHitsRequirePartyConfirmation()
	{
		NPC boss = mock(NPC.class);
		when(boss.getId()).thenReturn(NpcID.TFA_BORK);
		WorldView world = changingWorld(new AtomicReference<>(Collections.singletonList(boss)));
		Player hammer = attacker(boss, AnimationID.DRAGON_WARHAMMER_SA_PLAYER);
		Player maul = attacker(boss, AnimationID.HUMAN_ELDER_MAUL_SPEC);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.animation(hammer, null, 100);
		tracker.animation(maul, null, 100);
		tracker.hit(boss, damage(0), 130);
		tracker.hit(boss, damage(25), 130);
		tracker.update(world, 160);
		assertTrue(tracker.estimatedSpecials(boss, false, 160).isEmpty());
		assertTrue(tracker.estimatedSpecials(boss, true, 160).isEmpty());
		tracker.partyHit(boss, SpecialWeapon.DRAGON_WARHAMMER, 25, 160, hammer);
		tracker.partyHit(boss, SpecialWeapon.ELDER_MAUL, 0, 160, maul);
		assertEquals(Integer.valueOf(1), tracker.successfulHits(boss).get(DefenceDrainTracker.Weapon.HAMMER));
		assertEquals(Integer.valueOf(0), tracker.successfulHits(boss).get(DefenceDrainTracker.Weapon.MAUL));
		assertEquals(210, tracker.current(boss));
		assertTrue(tracker.estimatedSpecials(boss, false, 160).isEmpty());
		assertTrue(tracker.estimatedSpecials(boss, true, 160).isEmpty());
	}

	@Test
	public void spectatorIgnoresUnreportedHammerGraphics()
	{
		NPC boss = mock(NPC.class);
		when(boss.getId()).thenReturn(NpcID.TFA_BORK);
		Player player = attacker(boss, -1);
		WorldView world = changingWorld(new AtomicReference<>(Collections.singletonList(boss)));
		@SuppressWarnings("unchecked")
		IndexedObjectSet<Player> players = mock(IndexedObjectSet.class);
		when(players.iterator()).thenAnswer(ignored -> Collections.singletonList(player).iterator());
		doReturn(players).when(world).players();
		@SuppressWarnings("unchecked")
		IterableHashTable<ActorSpotAnim> graphics = mock(IterableHashTable.class);
		ActorSpotAnim impact = graphic(SpotanimID.DRAGON_WARHAMMER_SA_SPOTANIM, 100);
		when(graphics.iterator()).thenAnswer(ignored -> Collections.singletonList(impact).iterator());
		doReturn(graphics).when(player).getSpotAnims();
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.hit(boss, damage(25), 130);
		tracker.update(world, 160);
		tracker.hit(boss, damage(28), 160);
		tracker.update(world, 190);
		assertEquals(Integer.valueOf(0), tracker.successfulHits(boss).get(DefenceDrainTracker.Weapon.HAMMER));
		assertEquals(-1, tracker.current(boss));
	}

	@Test
	public void guardianRalosOneHitAndOneMissDoNotBecomeTwoMissesFromAnAdjacentBlock()
	{
		NPC guardian = mock(NPC.class);
		when(guardian.getId()).thenReturn(NpcID.TFA_GUARDIAN);
		WorldView world = changingWorld(new AtomicReference<>(Collections.singletonList(guardian)));
		Player player = attacker(guardian, AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.projectile(specialProjectile(guardian, player, SpotanimID.PROJANIM_GLAIVE_01_SPECIAL, 60, 100), world, null, player);
		tracker.projectile(specialProjectile(guardian, player, SpotanimID.PROJANIM_GLAIVE_02_SPECIAL, 60, 130), world, null, player);
		tracker.hit(guardian, damage(20), 100);
		tracker.hit(guardian, damage(0), 130);
		Hitsplat other = mock(Hitsplat.class);
		when(other.isOthers()).thenReturn(true);
		tracker.hit(guardian, other, 140); // unrelated attack from the team
		tracker.update(world, 160);
		assertEquals(Integer.valueOf(1), tracker.successfulHits(guardian).get(DefenceDrainTracker.Weapon.RALOS));
		assertEquals(Integer.valueOf(1), tracker.recentMisses(guardian, 160).get(DefenceDrainTracker.Weapon.RALOS));
		assertEquals(229, tracker.current(guardian));
	}

	@Test
	public void repeatedDeliveryOfOneGuardianMissDoesNotCountAsAnotherHitsplat()
	{
		NPC guardian = mock(NPC.class);
		when(guardian.getId()).thenReturn(NpcID.TFA_GUARDIAN);
		WorldView world = changingWorld(new AtomicReference<>(Collections.singletonList(guardian)));
		Player player = attacker(guardian, AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.projectile(specialProjectile(guardian, player, SpotanimID.PROJANIM_GLAIVE_01_SPECIAL, 60, 100), world, null, player);
		tracker.projectile(specialProjectile(guardian, player, SpotanimID.PROJANIM_GLAIVE_02_SPECIAL, 60, 100), world, null, player);
		Hitsplat miss = damage(0);
		tracker.hit(guardian, miss, 100);
		tracker.hit(guardian, miss, 100);
		tracker.hit(guardian, damage(18), 100);
		tracker.update(world, 130);
		assertEquals(Integer.valueOf(1), tracker.successfulHits(guardian).get(DefenceDrainTracker.Weapon.RALOS));
		assertEquals(Integer.valueOf(1), tracker.recentMisses(guardian, 130).get(DefenceDrainTracker.Weapon.RALOS));
	}

	@Test
	public void ambiguousGuardianHitsDoNotReportTwoMissesWhileAwaitingTeamConfirmation()
	{
		NPC guardian = mock(NPC.class);
		when(guardian.getId()).thenReturn(NpcID.TFA_GUARDIAN);
		WorldView world = changingWorld(new AtomicReference<>(Collections.singletonList(guardian)));
		Player player = attacker(guardian, AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.projectile(specialProjectile(guardian, player, SpotanimID.PROJANIM_GLAIVE_01_SPECIAL, 60, 100), world, null, player);
		tracker.projectile(specialProjectile(guardian, player, SpotanimID.PROJANIM_GLAIVE_02_SPECIAL, 60, 130), world, null, player);
		tracker.hit(guardian, damage(20), 100);
		tracker.hit(guardian, damage(0), 100);
		tracker.hit(guardian, damage(0), 130);
		tracker.update(world, 160);
		assertTrue(tracker.recentMisses(guardian, 160).isEmpty());
		tracker.partyReport(guardian, DefenceDrainTracker.Weapon.RALOS.special, 1, 160, player);
		assertEquals(Integer.valueOf(1), tracker.successfulHits(guardian).get(DefenceDrainTracker.Weapon.RALOS));
		assertEquals(Integer.valueOf(1), tracker.recentMisses(guardian, 160).get(DefenceDrainTracker.Weapon.RALOS));
		assertEquals(229, tracker.current(guardian));
	}

	@Test
	public void guardianShieldTransitionDoesNotDuplicateTheSameRalosImpact()
	{
		NPC guardian = mock(NPC.class);
		when(guardian.getId()).thenReturn(NpcID.TFA_GUARDIAN);
		NPC grounded = mock(NPC.class);
		when(grounded.getId()).thenReturn(NpcID.TFA_GUARDIAN_UNSHIELDED);
		AtomicReference<List<NPC>> actors = new AtomicReference<>(Collections.singletonList(guardian));
		WorldView world = changingWorld(actors);
		Player player = attacker(guardian, AnimationID.HUMAN_GLAIVE_RALOS01_UNCHARGED_SPECIAL);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.update(world, 70);
		tracker.projectile(specialProjectile(guardian, player, SpotanimID.PROJANIM_GLAIVE_01_SPECIAL, 70, 100), world, null, player);
		tracker.hit(guardian, damage(0), 100);
		tracker.update(world, 130);
		assertEquals(Integer.valueOf(1), tracker.recentMisses(guardian, 130).get(DefenceDrainTracker.Weapon.RALOS));
		actors.set(Collections.singletonList(grounded));
		tracker.projectile(specialProjectile(grounded, player, SpotanimID.PROJANIM_GLAIVE_01_SPECIAL, 70, 100), world, null, player);

		tracker.update(world, 160);
		assertEquals(Integer.valueOf(1), tracker.recentMisses(grounded, 160).get(DefenceDrainTracker.Weapon.RALOS));
		assertEquals(Integer.valueOf(0), tracker.successfulHits(grounded).get(DefenceDrainTracker.Weapon.RALOS));
		assertEquals(-1, tracker.current(grounded));
	}

	@Test
	public void specialAttackTrackingIgnoresOrdinaryMonsters()
	{
		NPC ordinary = mock(NPC.class);
		when(ordinary.getId()).thenReturn(2215);
		WorldView world = changingWorld(new AtomicReference<>(Collections.singletonList(ordinary)));
		Player player = attacker(ordinary, AnimationID.DRAGON_WARHAMMER_SA_PLAYER);
		DefenceDrainTracker tracker = new DefenceDrainTracker();
		tracker.animation(player, null, 100);
		tracker.hit(ordinary, damage(25), 130);
		tracker.partyHit(ordinary, SpecialWeapon.DRAGON_WARHAMMER, 25, 130, player);
		tracker.update(world, 160);
		assertTrue(tracker.successfulHits(ordinary).isEmpty());
		assertEquals(-1, tracker.current(ordinary));
	}

	@Test
	public void duplicateReportsStaySeparateByAttackerWeaponBossAndLaunch()
	{
		for (int id : new int[]{NpcID.TFA_GUARDIAN, NpcID.TFA_BORK, NpcID.TFA_MOIA,
			NpcID.TFA_JELLY_BOSS, NpcID.TFA_OCELLUS_P1, NpcID.TFA_OCELLUS_P3, NpcID.TFA_SMORK})
		{
			NPC npc = mock(NPC.class);
			when(npc.getId()).thenReturn(id);
			Player a = mock(Player.class);
			Player b = mock(Player.class);
			when(a.getName()).thenReturn("A");
			when(b.getName()).thenReturn("B");
			DefenceDrainTracker tracker = new DefenceDrainTracker();
			for (DefenceDrainTracker.Weapon weapon : DefenceDrainTracker.Weapon.values())
			{
				int hits = weapon == DefenceDrainTracker.Weapon.RALOS ? 2 : 1;
				tracker.partyReport(npc, weapon.special, hits, 100, a);
				tracker.partyReport(npc, weapon.special, hits, 130, a);
				tracker.partyReport(npc, weapon.special, hits, 100, b);
				assertEquals(Integer.valueOf(hits * 2), tracker.successfulHits(npc).get(weapon));
				tracker.partyReport(npc, weapon.special, 0, 280, a);
				tracker.partyReport(npc, weapon.special, 0, 310, a);
				assertEquals(Integer.valueOf(hits), tracker.recentMisses(npc, 310).get(weapon));
				tracker.partyReport(npc, weapon.special, hits, 460, a);
				assertEquals(Integer.valueOf(hits * 3), tracker.successfulHits(npc).get(weapon));
			}
			tracker.retainRaiders(Collections.singleton("b"));
			assertEquals(Integer.valueOf(2), tracker.successfulHits(npc).get(DefenceDrainTracker.Weapon.RALOS));
			tracker.retainRaiders(Collections.emptySet());
			assertEquals(-1, tracker.current(npc));
		}
	}

	private static Player attacker(NPC target, int animation)
	{
		Player player = mock(Player.class);
		when(player.getAnimation()).thenReturn(animation);
		when(player.getInteracting()).thenReturn(target);
		return player;
	}

	private static Projectile specialProjectile(NPC target, Player player, int id, int start, int end)
	{
		Projectile projectile = mock(Projectile.class);
		when(projectile.getId()).thenReturn(id);
		when(projectile.getSourceActor()).thenReturn(player);
		when(projectile.getTargetActor()).thenReturn(target);
		when(projectile.getStartCycle()).thenReturn(start);
		when(projectile.getEndCycle()).thenReturn(end);
		return projectile;
	}

	private static ActorSpotAnim graphic(int id, int cycle)
	{
		ActorSpotAnim graphic = mock(ActorSpotAnim.class);
		when(graphic.getId()).thenReturn(id);
		when(graphic.getStartCycle()).thenReturn(cycle);
		return graphic;
	}

	private static Hitsplat damage(int amount)
	{
		Hitsplat hit = mock(Hitsplat.class);
		when(hit.isMine()).thenReturn(true);
		when(hit.getAmount()).thenReturn(amount);
		return hit;
	}

	private static WorldView changingWorld(AtomicReference<List<NPC>> actors)
	{
		WorldView world = mock(WorldView.class);
		@SuppressWarnings("unchecked")
		IndexedObjectSet<NPC> npcs = mock(IndexedObjectSet.class);
		when(npcs.iterator()).thenAnswer(ignored -> actors.get().iterator());
		doReturn(npcs).when(world).npcs();
		return world;
	}
}
