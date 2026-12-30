package tfaassist;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ActorSpotAnim;
import net.runelite.api.Hitsplat;
import net.runelite.api.HitsplatID;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.plugins.specialcounter.SpecialWeapon;

@Slf4j
final class DefenceDrainTracker
{
	enum Weapon
	{
		RALOS(SpecialWeapon.TONALZTICS_OF_RALOS),
		MAUL(SpecialWeapon.ELDER_MAUL),
		HAMMER(SpecialWeapon.DRAGON_WARHAMMER),
		BGS(SpecialWeapon.BANDOS_GODSWORD);

		final SpecialWeapon special;
		Weapon(SpecialWeapon special) { this.special = special; }
	}
	private static final int DUPLICATE_WINDOW = 3 * 30;
	private static final int MISS_CYCLES = 3 * 30;
	private final Map<NPC, Integer> levels = new IdentityHashMap<>();
	private final Map<NPC, Integer> ids = new IdentityHashMap<>();
	private final Map<Player, ObservedCast> observedCasts = new IdentityHashMap<>();
	private final Map<NPC, List<Pending>> pending = new IdentityHashMap<>();
	private final Map<NPC, List<Hit>> hits = new IdentityHashMap<>();
	private final Map<Hitsplat, Integer> observedSplats = new IdentityHashMap<>();
	private final Map<Projectile, Integer> projectiles = new IdentityHashMap<>();
	private final Map<NPC, List<Pending>> results = new IdentityHashMap<>();
	private static final int TRANSITION_CYCLES = 18 * 30;
	private final Map<Integer, BossTransition> transitions = new HashMap<>();
	private int lastWorld = -1;
	private int lastBaseX;
	private int lastBaseY;
	private int lastPlane;

	void animation(Player player, Player localPlayer, int cycle)
	{
		if (player == null || player != localPlayer)
		{
			return;
		}
		int id = player.getAnimation();
		if (specialAnimation(id) == null)
		{
			observedCasts.remove(player);
			return;
		}
		ObservedCast cast = observedCasts.get(player);
		if (cast == null || cast.animation != id || cycle - cast.cycle > 30)
		{
			cast = new ObservedCast(id, cycle, player.getAnimationFrame());
			observedCasts.put(player, cast);
		}
		observeCastTarget(player, localPlayer, player.getWorldView(), cast);
	}

	private static Weapon specialAnimation(int id)
	{
		switch (id)
		{
			case AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL:
			case AnimationID.HUMAN_GLAIVE_RALOS01_UNCHARGED_SPECIAL:
				return Weapon.RALOS;
			case AnimationID.DRAGON_WARHAMMER_SA_PLAYER:
				return Weapon.HAMMER;
			case AnimationID.HUMAN_ELDER_MAUL_SPEC:
				return Weapon.MAUL;
			default:
				return null;
		}
	}

	private void observeCastTarget(Player player, Player localPlayer, WorldView world, ObservedCast cast)
	{
		if (cast.queued)
		{
			return;
		}
		Weapon weapon = specialAnimation(cast.animation);
		NPC target = player.getInteracting() instanceof NPC ? (NPC) player.getInteracting() : null;
		if (target == null && player.getInteracting() == null && weapon != Weapon.RALOS && world != null && player.getWorldArea() != null)
		{
			// Spectator updates can omit the interaction. Only infer a melee target when it is unique.
			for (NPC npc : world.npcs())
			{
				if ((isRaidBoss(npc) || MonsterVitals.isMonster(npc)) && !defeated(npc) && npc.getWorldArea() != null
					&& player.getWorldArea().distanceTo(npc.getWorldArea()) <= 1)
				{
					if (target != null)
					{
						return;
					}
					target = npc;
				}
			}
		}
		if (target == null || !TfaRaidScope.combatNpc(target.getId()))
		{
			return;
		}
		cast.queued = true;
		if (weapon == Weapon.RALOS)
		{
			int distance = player.getWorldArea() == null || target.getWorldArea() == null ? 4
				: player.getWorldArea().distanceTo(target.getWorldArea());
			int impact = cast.cycle + SpecialWeapon.TONALZTICS_OF_RALOS.getClientCycleHitDelay().apply(distance);
			queueAnimation(target, weapon, impact, 1, player, localPlayer, cast.cycle);
			if (cast.animation == AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL)
			{
				queueAnimation(target, weapon, impact, 2, player, localPlayer, cast.cycle);
			}
		}
		else
		{
			queueAnimation(target, weapon, cast.cycle + 30, 0, player, localPlayer, cast.cycle);
		}
	}

	private void observeLocalAnimation(WorldView world, Player player, int cycle)
	{
		if (player == null)
		{
			observedCasts.clear();
			return;
		}
		observedCasts.keySet().removeIf(other -> other != player);
		int id = player.getAnimation();
		int frame = player.getAnimationFrame();
		int start = cycle;
		boolean fromGraphic = false;
		if (specialAnimation(id) == null)
		{
			ActorSpotAnim graphic = specialGraphic(player, cycle);
			if (graphic == null)
			{
				observedCasts.remove(player);
				return;
			}
			id = animationForGraphic(graphic.getId());
			start = graphic.getStartCycle();
			frame = graphic.getFrame();
			fromGraphic = true;
		}
		ObservedCast cast = observedCasts.get(player);
		boolean newCast = cast == null || cast.animation != id
			|| (fromGraphic ? start - cast.cycle > 30 : frame < cast.frame && cycle - cast.cycle > 30);
		if (newCast)
		{
			cast = new ObservedCast(id, start, frame);
			observedCasts.put(player, cast);
		}
		cast.frame = frame;
		observeCastTarget(player, player, world, cast);
	}

	private static ActorSpotAnim specialGraphic(Player player, int cycle)
	{
		if (player.getSpotAnims() == null)
		{
			return null;
		}
		ActorSpotAnim latest = null;
		for (ActorSpotAnim graphic : player.getSpotAnims())
		{
			int start = graphic.getStartCycle();
			if (animationForGraphic(graphic.getId()) >= 0 && start <= cycle && start >= cycle - 90
				&& (latest == null || start > latest.getStartCycle()))
			{
				latest = graphic;
			}
		}
		return latest;
	}

	private static int animationForGraphic(int id)
	{
		switch (id)
		{
			case SpotanimID.DRAGON_WARHAMMER_SA_SPOTANIM:
				return AnimationID.DRAGON_WARHAMMER_SA_PLAYER;
			case SpotanimID.SPOTANIM_ELDER_MAUL_SPECIAL:
				return AnimationID.HUMAN_ELDER_MAUL_SPEC;
			case SpotanimID.VFX_GLAIVE_CHARGED_SPECIAL:
				return AnimationID.HUMAN_GLAIVE_RALOS01_CHARGED_SPECIAL;
			case SpotanimID.VFX_GLAIVE_UNCHARGED_SPECIAL:
				return AnimationID.HUMAN_GLAIVE_RALOS01_UNCHARGED_SPECIAL;
			default:
				return -1;
		}
	}

	private void queueAnimation(NPC target, Weapon weapon, int impact, int ordinal, Player attacker, Player localPlayer, int cycle)
	{
		Pending matching = null;
		int bestScore = Integer.MAX_VALUE;
		for (Pending spec : attempts(target))
		{
			if (!compatible(spec, weapon, ordinal, attacker))
			{
				continue;
			}
			if (spec.animationCycle >= 0 && Math.abs(spec.animationCycle - cycle) < DUPLICATE_WINDOW && sameAttacker(spec.attacker, attacker))
			{
				return;
			}
			int distance = Math.abs(spec.impact - impact);
			if (spec.animationCycle < 0 && (distance <= 90 || spec.projectileSeen && Math.abs(spec.projectileStart - cycle) <= 30))
			{
				int score = matchScore(spec, attacker, distance);
				if (score < bestScore)
				{
					matching = spec;
					bestScore = score;
				}
			}
		}
		if (matching == null)
		{
			matching = queue(target, weapon, impact, ordinal, attacker, localPlayer);
		}
		identify(matching, ordinal, attacker, localPlayer);
		matching.animationCycle = cycle;
	}

	void projectile(Projectile projectile, WorldView world, LocalPoint destination, Player localPlayer)
	{
		if (localPlayer == null)
		{
			return;
		}
		int id = projectile.getId();
		if ((id == SpotanimID.PROJANIM_GLAIVE_01_SPECIAL || id == SpotanimID.PROJANIM_GLAIVE_02_SPECIAL)
			&& !projectiles.containsKey(projectile))
		{
			NPC target = CombatTargeting.target(projectile, world, destination);
			if (target != null && TfaRaidScope.combatNpc(target.getId()))
			{
				projectiles.put(projectile, projectile.getEndCycle());
				Player source = CombatTargeting.source(projectile, world);
				if (source != localPlayer)
				{
					return;
				}
				int ordinal = id == SpotanimID.PROJANIM_GLAIVE_01_SPECIAL ? 1 : 2;
				Pending matching = null;
				int bestScore = Integer.MAX_VALUE;
				for (Pending spec : attempts(target))
				{
					if (spec.projectileSeen && spec.weapon == Weapon.RALOS && spec.ordinal == ordinal
						&& sameAttacker(spec.attacker, source) && Math.abs(spec.projectileStart - projectile.getStartCycle()) <= 30)
					{
						return;
					}
					int distance = Math.abs(spec.impact - projectile.getEndCycle());
					boolean sameLaunch = spec.animationCycle >= 0 && Math.abs(spec.animationCycle - projectile.getStartCycle()) <= 30;
					if (!spec.projectileSeen && compatible(spec, Weapon.RALOS, ordinal, source) && (distance <= 90 || sameLaunch))
					{
						int score = matchScore(spec, source, sameLaunch ? Math.abs(spec.animationCycle - projectile.getStartCycle()) : distance);
						if (score < bestScore)
						{
							matching = spec;
							bestScore = score;
						}
					}
				}
				if (matching == null)
				{
					matching = queue(target, Weapon.RALOS, projectile.getEndCycle(), ordinal, source, localPlayer);
				}
				identify(matching, ordinal, source, localPlayer);
				matching.projectileSeen = true;
				matching.projectileStart = projectile.getStartCycle();
				matching.impact = projectile.getEndCycle();
			}
		}
	}

	// A launch, its projectile, impact animation and party report all describe one attempt.
	private List<Pending> attempts(NPC npc)
	{
		List<Pending> attempts = new ArrayList<>(pending.getOrDefault(npc, Collections.emptyList()));
		for (Pending spec : results.getOrDefault(npc, Collections.emptyList()))
		{
			if (!attempts.contains(spec))
			{
				attempts.add(spec);
			}
		}
		return attempts;
	}

	private static boolean compatible(Pending spec, Weapon weapon, int ordinal, Player attacker)
	{
		return spec.weapon == weapon && (ordinal == 0 || spec.ordinal == 0 || spec.ordinal == ordinal)
			&& (attacker == null || spec.attacker == null || sameAttacker(spec.attacker, attacker));
	}

	private static boolean sameAttacker(Player first, Player second)
	{
		if (first == second)
		{
			return true;
		}
		if (first == null || second == null)
		{
			return false;
		}
		String name = TfaDamageTracker.nameKey(first.getName());
		return !name.isEmpty() && name.equals(TfaDamageTracker.nameKey(second.getName()));
	}

	private static int matchScore(Pending spec, Player attacker, int distance)
	{
		return distance + (attacker != null && spec.attacker == null ? 120 : 0);
	}

	private static void identify(Pending spec, int ordinal, Player attacker, Player localPlayer)
	{
		if (spec.ordinal == 0)
		{
			spec.ordinal = ordinal;
		}
		if (attacker != null && (spec.attacker == null || sameAttacker(spec.attacker, attacker)))
		{
			spec.attacker = attacker;
			if (localPlayer != null)
			{
				spec.mine = sameAttacker(attacker, localPlayer);
			}
		}
	}

	private Pending queue(NPC npc, Weapon weapon, int impact, int ordinal, Player attacker, Player localPlayer)
	{
		Pending spec = new Pending(weapon, impact, ordinal, attacker, attacker == null || localPlayer == null ? null : attacker == localPlayer);
		pending.computeIfAbsent(npc, ignored -> new ArrayList<>()).add(spec);
		return spec;
	}

	void hit(NPC npc, Hitsplat hitsplat, int cycle)
	{
		if (!TfaRaidScope.combatNpc(npc.getId()))
		{
			return;
		}
		boolean mine = hitsplat.isMine() || hitsplat.getHitsplatType() == HitsplatID.DAMAGE_ME_CYAN
			|| hitsplat.getHitsplatType() == HitsplatID.DAMAGE_ME_WHITE;
		if (mine && observedSplats.putIfAbsent(hitsplat, cycle) == null)
		{
			hits.computeIfAbsent(npc, ignored -> new ArrayList<>()).add(new Hit(cycle, hitsplat.getAmount(), mine));
		}
	}

	// RuneLite sends one SpecialCounterUpdate per Ralos cast. Its hit field
	// counts successful projectiles, whereas the local tracker records each impact.
	void partyReport(NPC npc, SpecialWeapon special, int hit, int cycle, Player attacker)
	{
		if (special == null || attacker == null || hit < 0 || !TfaRaidScope.combatNpc(npc.getId()))
		{
			return;
		}
		// Party updates have no cast ID. The same player cannot use this weapon twice
		// in three ticks. Compare per target and sender, never by damage alone.
		for (Pending previous : results.getOrDefault(npc, Collections.emptyList()))
		{
			if (previous.partyMatched && previous.weapon.special == special && sameAttacker(previous.attacker, attacker)
				&& Math.abs(cycle - previous.partyCycle) < DUPLICATE_WINDOW)
			{
				return;
			}
		}
		if (special != Weapon.RALOS.special)
		{
			partyHit(npc, special, hit, cycle, attacker);
			return;
		}
		if (hit > 2)
		{
			return;
		}
		// RuneLite already combined both projectiles. Never append guessed splats.
		for (int ordinal = 1; ordinal <= 2; ordinal++)
		{
			Pending part = new Pending(Weapon.RALOS, cycle, ordinal, attacker, false);
			confirmPartyHit(npc, part, ordinal <= hit ? 1 : 0, cycle, attacker);
		}
	}

	void partyHit(NPC npc, SpecialWeapon special, int damage, int cycle)
	{
		partyHit(npc, special, damage, cycle, null);
	}

	void partyHit(NPC npc, SpecialWeapon special, int damage, int cycle, Player attacker)
	{
		if (special == null || !TfaRaidScope.combatNpc(npc.getId()))
		{
			return;
		}
		Weapon weapon;
		switch (special)
		{
			case DRAGON_WARHAMMER: weapon = Weapon.HAMMER; break;
			case ELDER_MAUL: weapon = Weapon.MAUL; break;
			case TONALZTICS_OF_RALOS: weapon = Weapon.RALOS; break;
			case BANDOS_GODSWORD: weapon = Weapon.BGS; break;
			default: return;
		}
		Pending matching = null;
		int bestScore = Integer.MAX_VALUE;
		for (Pending spec : attempts(npc))
		{
			int distance = Math.abs(cycle - spec.impact);
			if (!spec.partyMatched && !Boolean.TRUE.equals(spec.mine) && compatible(spec, weapon, 0, attacker) && distance <= (spec.done ? 120 : 60))
			{
				int score = matchScore(spec, attacker, distance) + (spec.done && spec.damage != damage ? 30 : 0);
				if (score < bestScore)
				{
					matching = spec;
					bestScore = score;
				}
			}
		}
		if (matching == null)
		{
			matching = new Pending(weapon, cycle, 0, attacker, null);
		}
		confirmPartyHit(npc, matching, damage, cycle, attacker);
	}

	private void confirmPartyHit(NPC npc, Pending matching, int damage, int cycle, Player attacker)
	{
		identify(matching, 0, attacker, null);
		matching.mine = false;
		matching.partyMatched = true;
		matching.estimatedAttribution = false;
		matching.partyCycle = cycle;
		record(npc, matching, damage, cycle);
	}

	void update(WorldView world, int cycle)
	{
		update(world, cycle, null);
	}

	void update(WorldView world, int cycle, Player localPlayer)
	{
		observeLocalAnimation(world, localPlayer, cycle);
		boolean sameScene = lastWorld == world.getId() && lastBaseX == world.getBaseX()
			&& lastBaseY == world.getBaseY() && lastPlane == world.getPlane();
		lastWorld = world.getId();
		lastBaseX = world.getBaseX();
		lastBaseY = world.getBaseY();
		lastPlane = world.getPlane();
		Set<NPC> present = Collections.newSetFromMap(new IdentityHashMap<>());
		for (NPC npc : world.npcs())
		{
			if (TfaRaidScope.combatNpc(npc.getId()))
			{
				present.add(npc);
			}
		}
		if (!sameScene)
		{
			transitions.clear();
		}
		transitions.values().removeIf(transition -> cycle - transition.cycle > TRANSITION_CYCLES);
		// Preserve confirmed special results across short transformations or actor replacements.
		// Different defence phases of Ocellus have distinct identities (the blade is its own target).
		if (sameScene)
		{
			for (Map.Entry<NPC, Integer> entry : ids.entrySet())
			{
				NPC previous = entry.getKey();
				int oldId = entry.getValue();
				if (!isRaidBossId(oldId))
				{
					continue;
				}
				int identity = phaseIdentity(oldId);
				if (defeated(previous))
				{
					transitions.remove(identity);
				}
				else if ((!present.contains(previous) || identity != phaseIdentity(previous.getId()))
					&& results.containsKey(previous))
				{
					transitions.put(identity, new BossTransition(new ArrayList<>(results.get(previous)), cycle));
				}
			}
		}
		for (NPC npc : present)
		{
			int id = npc.getId();
			int identity = phaseIdentity(id);
			Integer old = ids.put(npc, id);
			if (old != null && phaseIdentity(old) != identity)
			{
				levels.remove(npc);
				pending.remove(npc);
				hits.remove(npc);
				results.remove(npc);
			}
			if (isRaidBossId(id))
			{
				BossTransition transition = transitions.remove(identity);
				if (transition != null && !defeated(npc))
				{
					List<Pending> restored = new ArrayList<>(transition.results);
					for (Pending incoming : results.getOrDefault(npc, Collections.emptyList()))
					{
						mergeTransitionResult(restored, incoming);
					}
					restored.sort(java.util.Comparator.comparingInt(spec -> spec.resultCycle));
					results.put(npc, restored);
					rebuildLevel(npc);
				}
				// A new Ocellus phase starts a separate defence calculation.
				if (id == NpcID.TFA_OCELLUS_P2 || id == NpcID.TFA_OCELLUS_P2_SWORD_HITBOX || id == NpcID.TFA_OCELLUS_P3)
				{
					transitions.remove(NpcID.TFA_OCELLUS_P1);
				}
				if (id == NpcID.TFA_OCELLUS_P3)
				{
					transitions.remove(NpcID.TFA_OCELLUS_P2);
					transitions.remove(NpcID.TFA_OCELLUS_P2_SWORD_HITBOX);
				}
			}
		}
		levels.keySet().retainAll(present);
		ids.keySet().retainAll(present);
		pending.keySet().retainAll(present);
		hits.keySet().retainAll(present);
		results.keySet().retainAll(present);
		for (Map.Entry<NPC, List<Pending>> entry : results.entrySet())
		{
			List<Hit> observed = hits.getOrDefault(entry.getKey(), Collections.emptyList());
			for (Pending spec : entry.getValue())
			{
				if (!spec.partyMatched || spec.hitMatched || cycle - spec.partyCycle > 120)
				{
					continue;
				}
				Hit match = null;
				for (Hit hit : observed)
				{
					if (!hit.used && hit.amount == spec.damage && (spec.mine == null || spec.mine == hit.mine)
						&& Math.abs(hit.cycle - spec.impact) <= 60
						&& (match == null || Math.abs(hit.cycle - spec.impact) < Math.abs(match.cycle - spec.impact)))
					{
						match = hit;
					}
				}
				if (match != null)
				{
					match.used = true;
					spec.hitMatched = true;
					spec.hitCycle = match.cycle;
				}
			}
		}
		for (Map.Entry<NPC, List<Pending>> entry : pending.entrySet())
		{
			NPC npc = entry.getKey();
			List<Hit> observed = hits.getOrDefault(npc, Collections.emptyList());
			resolveConcurrentHits(npc, entry.getValue(), observed, cycle);
			for (Pending spec : entry.getValue())
			{
				if (spec.done || spec.expired || cycle < spec.impact + 15)
				{
					continue;
				}
				Pending partner = ralosPartner(entry.getValue(), spec);
				if (partner != null)
				{
					if (cycle < partner.impact + 15)
					{
						continue;
					}
					resolveRalosPair(npc, spec, partner, observed, cycle);
					continue;
				}
				Hit match = null;
				boolean ambiguous = false;
				for (Hit hit : observed)
				{
					int distance = Math.abs(hit.cycle - spec.impact);
					if (hit.used || distance > 45 || spec.mine != null && spec.mine != hit.mine)
					{
						continue;
					}
					if (match == null || distance < Math.abs(match.cycle - spec.impact))
					{
						match = hit;
						ambiguous = false;
					}
					else if (distance == Math.abs(match.cycle - spec.impact) && (hit.amount > 0) != (match.amount > 0))
					{
						ambiguous = true;
					}
				}
				if (ambiguous)
				{
					continue;
				}
				if (match != null)
				{
					resolveHit(npc, spec, match, cycle);
				}
			}
			entry.getValue().removeIf(spec -> spec.done || spec.expired
				|| cycle > spec.impact + 60 && ralosPartner(entry.getValue(), spec) == null);
		}
		pending.values().removeIf(List::isEmpty);
		hits.values().forEach(list -> list.removeIf(hit -> hit.used || cycle - hit.cycle > 90));
		hits.values().removeIf(List::isEmpty);
		observedSplats.values().removeIf(start -> cycle - start > 150);
		projectiles.values().removeIf(end -> cycle > end + 60);
	}

	// When one batch contains only the observed special attempts, count each actual
	// hitsplat once even if successes and misses land on the same tick.
	private void resolveConcurrentHits(NPC npc, List<Pending> specs, List<Hit> observed, int cycle)
	{
		for (Hit anchor : observed)
		{
			if (anchor.used)
			{
				continue;
			}
			List<Hit> batch = new ArrayList<>();
			for (Hit hit : observed)
			{
				if (!hit.used && hit.cycle == anchor.cycle && hit.mine == anchor.mine)
				{
					batch.add(hit);
				}
			}
			if (batch.size() < 2)
			{
				continue;
			}
			List<Pending> matching = new ArrayList<>();
			for (Pending spec : specs)
			{
				if (spec.done || spec.expired || cycle < spec.impact + 15 || Math.abs(spec.impact - anchor.cycle) > 45
					|| spec.mine != null && spec.mine != anchor.mine)
				{
					continue;
				}
				Pending partner = ralosPartner(specs, spec);
				if (partner != null && cycle < partner.impact + 15)
				{
					continue;
				}
				boolean closer = observed.stream().anyMatch(hit -> !hit.used && (spec.mine == null || spec.mine == hit.mine)
					&& Math.abs(hit.cycle - spec.impact) < Math.abs(anchor.cycle - spec.impact));
				if (!closer)
				{
					matching.add(spec);
				}
			}
			if (matching.size() != batch.size())
			{
				continue;
			}
			// Identical-weapon attacks can be counted exactly in aggregate. When different
			// weapons land in a mixed hit/miss batch, the client provides no individual sender.
			boolean mixedWeapons = matching.stream().map(spec -> spec.weapon).distinct().count() > 1;
			boolean mixedOutcomes = batch.stream().anyMatch(hit -> hit.amount == 0)
				&& batch.stream().anyMatch(hit -> hit.amount > 0);
			matching.sort(java.util.Comparator.comparingInt(spec -> spec.impact));
			for (int i = 0; i < batch.size(); i++)
			{
				Hit hit = batch.get(i);
				Pending spec = matching.get(i);
				spec.estimatedAttribution = mixedWeapons && mixedOutcomes;
				resolveHit(npc, spec, hit, cycle);
			}
		}
	}

	private static Pending ralosPartner(List<Pending> specs, Pending current)
	{
		if (current.weapon != Weapon.RALOS || current.ordinal == 0)
		{
			return null;
		}
		Pending nearest = null;
		for (Pending candidate : specs)
		{
			if (!candidate.done && !candidate.expired && candidate.weapon == Weapon.RALOS && candidate.ordinal != 0 && candidate.ordinal != current.ordinal
				&& sameAttacker(candidate.attacker, current.attacker) && java.util.Objects.equals(candidate.mine, current.mine)
				&& Math.abs(candidate.impact - current.impact) <= 60
				&& (candidate.animationCycle < 0 || current.animationCycle < 0
					|| Math.abs(candidate.animationCycle - current.animationCycle) <= 30)
				&& (!candidate.projectileSeen || !current.projectileSeen
					|| Math.abs(candidate.projectileStart - current.projectileStart) <= 30)
				&& (nearest == null || Math.abs(candidate.impact - current.impact) < Math.abs(nearest.impact - current.impact)))
			{
				nearest = candidate;
			}
		}
		return nearest;
	}

	// The two Ralos projectiles are separate attacks. Resolve their observed hits jointly,
	// without treating an unrelated block on the same target as a second Ralos miss.
	private void resolveRalosPair(NPC npc, Pending first, Pending second, List<Hit> observed, int cycle)
	{
		Hit firstHit = null;
		Hit secondHit = null;
		int bestDistance = Integer.MAX_VALUE;
		int bestSuccesses = -1;
		boolean ambiguous = false;
		for (Hit a : observed)
		{
			if (!matchesImpact(a, first))
			{
				continue;
			}
			for (Hit b : observed)
			{
				if (a == b || !matchesImpact(b, second))
				{
					continue;
				}
				int distance = Math.abs(a.cycle - first.impact) + Math.abs(b.cycle - second.impact);
				int successes = (a.amount > 0 ? 1 : 0) + (b.amount > 0 ? 1 : 0);
				if (distance < bestDistance)
				{
					bestDistance = distance;
					bestSuccesses = successes;
					firstHit = a;
					secondHit = b;
					ambiguous = false;
				}
				else if (distance == bestDistance && successes != bestSuccesses)
				{
					ambiguous = true;
				}
			}
		}
		if (firstHit != null && !ambiguous)
		{
			resolveHit(npc, first, firstHit, cycle);
			resolveHit(npc, second, secondHit, cycle);
			return;
		}
		// Give both projectiles a chance to arrive. If the outcome remains ambiguous,
		// do not invent additional hits or misses. A later party report can still supply it.
		if (cycle < Math.max(first.impact, second.impact) + 45)
		{
			return;
		}
		if (firstHit == null)
		{
			Hit only = null;
			for (Hit hit : observed)
			{
				if (matchesImpact(hit, first) || matchesImpact(hit, second))
				{
					if (only != null)
					{
						only = null;
						break;
					}
					only = hit;
				}
			}
			if (only != null)
			{
				boolean firstMatches = matchesImpact(only, first);
				boolean secondMatches = matchesImpact(only, second);
				Pending matching = firstMatches && (!secondMatches
					|| Math.abs(only.cycle - first.impact) <= Math.abs(only.cycle - second.impact)) ? first : second;
				resolveHit(npc, matching, only, cycle);
			}
		}
		first.expired = !first.done;
		second.expired = !second.done;
		if (ambiguous)
		{
			log.debug("TFA Ralos impact unresolved: npcId={}, impacts={}, {}", npc.getId(), first.impact, second.impact);
		}
	}

	private static boolean matchesImpact(Hit hit, Pending spec)
	{
		return !hit.used && Math.abs(hit.cycle - spec.impact) <= 45
			&& (spec.mine == null || spec.mine == hit.mine);
	}

	private void resolveHit(NPC npc, Pending spec, Hit hit, int cycle)
	{
		hit.used = true;
		spec.hitMatched = true;
		spec.hitCycle = hit.cycle;
		record(npc, spec, hit.amount, cycle);
	}

	// Actor replacement at the Guardian's shield transition can replay the same launch.
	// Only merge records when the attacker and the individual weapon impact are known.
	private static void mergeTransitionResult(List<Pending> restored, Pending incoming)
	{
		for (int i = 0; i < restored.size(); i++)
		{
			Pending previous = restored.get(i);
			if (previous == incoming)
			{
				return;
			}
			if (previous.weapon != incoming.weapon || previous.ordinal != incoming.ordinal
				|| previous.attacker == null || incoming.attacker == null || !sameAttacker(previous.attacker, incoming.attacker))
			{
				continue;
			}
			boolean sameAnimation = previous.animationCycle >= 0 && incoming.animationCycle >= 0
				&& Math.abs(previous.animationCycle - incoming.animationCycle) <= 30;
			boolean sameProjectile = previous.projectileSeen && incoming.projectileSeen
				&& previous.projectileStart == incoming.projectileStart && Math.abs(previous.impact - incoming.impact) <= 30;
			boolean sameReport = previous.partyMatched && incoming.partyMatched
				&& Math.abs(previous.partyCycle - incoming.partyCycle) < DUPLICATE_WINDOW;
			if (!sameAnimation && !sameProjectile && !sameReport)
			{
				continue;
			}
			if (incoming.partyMatched && !previous.partyMatched
				|| !previous.partyMatched && !incoming.partyMatched && incoming.hitMatched
					&& (!previous.hitMatched || Math.abs(incoming.hitCycle - incoming.impact) < Math.abs(previous.hitCycle - previous.impact)))
			{
				restored.set(i, incoming);
			}
			return;
		}
		restored.add(incoming);
	}

	private void record(NPC npc, Pending spec, int damage, int cycle)
	{
		if (damage <= 0 && (!spec.done || spec.landed))
		{
			spec.missCycle = cycle;
		}
		spec.damage = damage;
		spec.landed = damage > 0;
		if (!spec.done)
		{
			spec.done = true;
			spec.owner = spec.attacker == null ? "" : TfaDamageTracker.nameKey(spec.attacker.getName());
			spec.resultCycle = cycle;
			results.computeIfAbsent(npc, ignored -> new ArrayList<>()).add(spec);
		}
		rebuildLevel(npc);
		log.debug("TFA special: npcId={}, weapon={}, ordinal={}, impact={}, hitsplatCycle={}, damage={}, teamConfirmed={}",
			npc.getId(), spec.weapon, spec.ordinal, spec.impact, spec.hitCycle, damage, spec.partyMatched);
	}

	private void rebuildLevel(NPC npc)
	{
		levels.remove(npc);
		for (Pending spec : results.getOrDefault(npc, Collections.emptyList()))
		{
			if (spec.landed)
			{
				apply(npc, spec.weapon, spec.damage);
			}
		}
	}

	private void apply(NPC npc, Weapon weapon, int damage)
	{
		int base = MonsterVitals.baseDefence(npc);
		if (base < 0)
		{
			return;
		}
		int current = levels.getOrDefault(npc, base);
		int drain;
		switch (weapon)
		{
			case HAMMER:
				drain = current * 30 / 100;
				break;
			case MAUL:
				drain = current * 35 / 100;
				break;
			case BGS:
				drain = damage;
				break;
			default:
				drain = ralosDrain(npc);
		}
		levels.put(npc, Math.max(minimum(npc), current - drain));
	}

	// Division drains one eighth of Magic per damaging projectile, not per cast.
	static int ralosDrain(NPC npc)
	{
		int magic = WikiNpcStats.magic(npc.getId());
		if (magic < 0)
		{
			NPCComposition definition = npc.getTransformedComposition();
			if (definition == null)
			{
				definition = npc.getComposition();
			}
			int[] stats = definition == null ? null : definition.getStats();
			magic = stats == null || stats.length <= NPCComposition.STAT_MAGIC ? 0 : stats[NPCComposition.STAT_MAGIC];
		}
		return Math.max(0, magic) / 8;
	}

	int current(NPC npc)
	{
		return levels.getOrDefault(npc, -1);
	}

	Map<Weapon, Integer> successfulHits(NPC npc)
	{
		Map<Weapon, Integer> counts = new EnumMap<>(Weapon.class);
		if (isRaidBoss(npc))
		{
			counts.put(Weapon.RALOS, 0);
			counts.put(Weapon.MAUL, 0);
			counts.put(Weapon.HAMMER, 0);
		}
		for (Pending spec : results.getOrDefault(npc, Collections.emptyList()))
		{
			counts.merge(spec.weapon, spec.landed ? 1 : 0, Integer::sum);
		}
		return counts;
	}

	Map<Weapon, Integer> recentMisses(NPC npc, int cycle)
	{
		Map<Weapon, Integer> counts = new EnumMap<>(Weapon.class);
		for (Pending spec : results.getOrDefault(npc, Collections.emptyList()))
		{
			if (!spec.landed && cycle - spec.missCycle < MISS_CYCLES)
			{
				counts.merge(spec.weapon, 1, Integer::sum);
			}
		}
		return counts;
	}

	Set<Weapon> estimatedSpecials(NPC npc, boolean misses, int cycle)
	{
		Set<Weapon> weapons = EnumSet.noneOf(Weapon.class);
		for (Pending spec : results.getOrDefault(npc, Collections.emptyList()))
		{
			if (spec.estimatedAttribution && (misses ? !spec.landed && cycle - spec.missCycle < MISS_CYCLES : spec.landed))
			{
				weapons.add(spec.weapon);
			}
		}
		return weapons;
	}

	static boolean isRaidBoss(NPC npc)
	{
		return isRaidBossId(npc.getId());
	}

	private static boolean isRaidBossId(int id)
	{
		return id == NpcID.TFA_BORK || id == NpcID.TFA_SMORK || id == NpcID.TFA_EZEKIEL
			|| id == NpcID.TFA_GUARDIAN || id == NpcID.TFA_GUARDIAN_UNSHIELDED
			|| id == NpcID.TFA_JELLY_BOSS || id == NpcID.TFA_MOIA || id == NpcID.TFA_XARTH
			|| id >= NpcID.TFA_DAGONHAI_LEADER && id <= NpcID.TFA_DAGONHAI_MINION_2_UNSHIELDED
			|| id >= NpcID.TFA_OCELLUS_P1 && id <= NpcID.TFA_OCELLUS_P3;
	}

	static int minimum(NPC npc)
	{
		int base = MonsterVitals.baseDefence(npc);
		switch (npc.getId())
		{
			case NpcID.TFA_GUARDIAN:
			case NpcID.TFA_GUARDIAN_UNSHIELDED:
			case NpcID.TFA_BORK:
			case NpcID.TFA_EZEKIEL:
			case NpcID.TFA_MOIA:
			case NpcID.TFA_XARTH:
			case NpcID.TFA_OCELLUS_P1:
			case NpcID.TFA_OCELLUS_P3:
				return (int) Math.ceil(base * 0.6);
			default:
				return 0;
		}
	}

	private static int phaseIdentity(int id)
	{
		switch (id)
		{
			case NpcID.TFA_GUARDIAN_UNSHIELDED:
				return NpcID.TFA_GUARDIAN;
			case NpcID.TFA_DAGONHAI_LEADER_UNSHIELDED:
				return NpcID.TFA_DAGONHAI_LEADER;
			case NpcID.TFA_DAGONHAI_MINION_1_UNSHIELDED:
				return NpcID.TFA_DAGONHAI_MINION_1;
			case NpcID.TFA_DAGONHAI_MINION_2_UNSHIELDED:
				return NpcID.TFA_DAGONHAI_MINION_2;
			default:
				return id;
		}
	}

	private static boolean defeated(NPC npc)
	{
		switch (npc.getAnimation())
		{
			case AnimationID.NPC_ARCHIVE_GUARDIAN_DEATH01:
			case AnimationID.NPC_ARCHIVE_GUARDIAN_DEATH_POSE01:
			case AnimationID.NPC_BORK_DEATH01:
			case AnimationID.NPC_DAGONHAI_DEATH_01:
			case AnimationID.NPC_DAGONHAI_DEATH_02:
			case AnimationID.NPC_DAGONHAI_DEATH_03:
			case AnimationID.NPC_EZEKIEL_DEATH01:
			case AnimationID.DREADNOTH_DEATH01:
			case AnimationID.MOIA_DEATH01:
			case AnimationID.NPC_OCELLUS_PHASE3_DEATH:
			case AnimationID.XARTH_DEATH_01:
				return true;
			default:
				// The first Guardian form can reach zero shield HP before becoming grounded.
				return npc.isDead() && npc.getId() != NpcID.TFA_GUARDIAN;
		}
	}

	private static final class BossTransition
	{
		final List<Pending> results;
		final int cycle;

		BossTransition(List<Pending> results, int cycle)
		{
			this.results = results;
			this.cycle = cycle;
		}
	}

	void retainRaiders(Set<String> members)
	{
		for (Map.Entry<NPC, List<Pending>> entry : results.entrySet())
		{
			if (entry.getValue().removeIf(spec -> !members.contains(spec.owner)))
			{
				rebuildLevel(entry.getKey());
			}
		}
		transitions.values().forEach(phase -> phase.results.removeIf(spec -> !members.contains(spec.owner)));
		pending.values().forEach(list -> list.removeIf(spec -> spec.attacker == null
			|| !members.contains(TfaDamageTracker.nameKey(spec.attacker.getName()))));
		if (members.isEmpty())
		{
			clear();
		}
	}

	void clear()
	{
		levels.clear();
		ids.clear();
		pending.clear();
		observedCasts.clear();
		hits.clear();
		observedSplats.clear();
		projectiles.clear();
		results.clear();
		transitions.clear();
		lastWorld = -1;
	}

	private static final class ObservedCast
	{
		final int animation;
		final int cycle;
		int frame;
		boolean queued;

		ObservedCast(int animation, int cycle, int frame)
		{
			this.animation = animation;
			this.cycle = cycle;
			this.frame = frame;
		}
	}

	private static final class Pending
	{
		final Weapon weapon;
		String owner;
		int impact;
		int ordinal;
		Player attacker;
		Boolean mine;
		boolean done;
		boolean expired;
		int animationCycle = -1;
		int projectileStart = -1;
		int partyCycle = -1;
		boolean projectileSeen;
		boolean partyMatched;
		boolean hitMatched;
		int hitCycle = -1;
		boolean estimatedAttribution;
		boolean landed;
		int damage;
		int resultCycle;
		int missCycle;
		Pending(Weapon weapon, int impact, int ordinal, Player attacker, Boolean mine)
		{
			this.weapon = weapon;
			this.impact = impact;
			this.ordinal = ordinal;
			this.attacker = attacker;
			this.mine = mine;
		}
	}

	private static final class Hit
	{
		final int cycle;
		final int amount;
		final boolean mine;
		boolean used;
		Hit(int cycle, int amount, boolean mine) { this.cycle = cycle; this.amount = amount; this.mine = mine; }
	}
}
