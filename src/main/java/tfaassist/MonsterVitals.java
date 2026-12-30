package tfaassist;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.Hitsplat;
import net.runelite.api.HitsplatID;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.WorldView;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;

final class MonsterVitals
{
	private static final int UNKNOWN = -1;
	final NPC actor;
	final NPC defenceTarget;
	final int baseDefence;
	final int currentDefence;
	final int minimumDefence;
	final int healthPercent;
	private final int actorId;
	private final int healthRatio;
	private final int healthScale;
	private final double observedHealth;

	private MonsterVitals(NPC actor, NPC defenceTarget, int baseDefence, int currentDefence, int minimumDefence,
		double observedHealth, int healthRatio, int healthScale)
	{
		this.actor = actor;
		this.defenceTarget = defenceTarget;
		this.baseDefence = baseDefence;
		this.currentDefence = currentDefence;
		this.minimumDefence = minimumDefence;
		this.observedHealth = observedHealth;
		this.healthPercent = observedHealth >= 100 ? 100 : Math.min(99, (int) Math.ceil(observedHealth));
		this.actorId = actor.getId();
		this.healthRatio = healthRatio;
		this.healthScale = healthScale;
	}

	static List<MonsterVitals> observe(Client client, WorldView world)
	{
		return observe(client, world, Collections.emptyList(), Collections.emptyMap(), null);
	}

	static List<MonsterVitals> observe(Client client, WorldView world, List<MonsterVitals> previous, Map<NPC, Integer> healthChanges, DefenceDrainTracker drains)
	{
		Map<NPC, MonsterVitals> previousByActor = new IdentityHashMap<>();
		for (MonsterVitals vitals : previous)
		{
			previousByActor.put(vitals.actor, vitals);
		}
		List<NPC> monsters = new ArrayList<>();
		Map<Integer, Integer> idCounts = new HashMap<>();
		NPC blade = null;
		for (NPC npc : world.npcs())
		{
			if (npc.getId() == NpcID.TFA_OCELLUS_P2_SWORD_HITBOX)
			{
				blade = npc;
			}
			else if (isMonster(npc))
			{
				monsters.add(npc);
				idCounts.merge(npc.getId(), 1, Integer::sum);
			}
		}

		List<MonsterVitals> result = new ArrayList<>(monsters.size());
		for (NPC monster : monsters)
		{
			NPC defenceTarget = monster.getId() == NpcID.TFA_OCELLUS_P2 && blade != null ? blade : monster;
			int current = UNKNOWN;
			int floor = UNKNOWN;
			if (drains != null && drains.current(defenceTarget) >= 0)
			{
				current = drains.current(defenceTarget);
				floor = DefenceDrainTracker.minimum(defenceTarget);
			}

			int id = monster.getId();
			// The boss HUD identifies an NPC type, not a specific instance.
			// For repeated NPC ids, use each actor's own observed health.
			int hp = idCounts.getOrDefault(id, 0) == 1 ? GuardianStatus.hudPercent(client, monster) : UNKNOWN;
			NPC healthTarget = monster;
			if (hp == UNKNOWN && id == NpcID.TFA_OCELLUS_P2 && blade != null)
			{
				hp = GuardianStatus.hudPercent(client, blade);
				healthTarget = blade;
			}
			int ratio = healthTarget.getHealthRatio();
			int scale = healthTarget.getHealthScale();
			double health = hp;
			if (hp == UNKNOWN)
			{
				MonsterVitals old = previousByActor.get(monster);
				boolean sameActor = old != null && old.actorId == id;
				int observed = GuardianStatus.percent(ratio, scale);
				boolean newReading = observed != UNKNOWN && (!sameActor || ratio != old.healthRatio || scale != old.healthScale);
				if (newReading && observed != 100)
				{
					health = observed;
				}
				else
				{
					health = newReading || !sameActor ? 100 : old.observedHealth;
					int change = healthChanges.getOrDefault(healthTarget, 0);
					int maximum = baseHealth(healthTarget);
					if (maximum > 0 && change != 0 && observed != 0)
					{
						health = Math.max(0, Math.min(100, health + 100.0 * change / maximum));
					}
				}
			}
			result.add(new MonsterVitals(monster, defenceTarget, baseDefence(defenceTarget), current, floor, health, ratio, scale));
		}
		return result;
	}

	static boolean isMonster(NPC npc)
	{
		int id = npc.getId();
		if (!TfaRaidScope.combatNpc(id))
		{
			return false;
		}
		int animation = npc.getAnimation();
		if (animation == AnimationID.NPC_ARCHIVE_GUARDIAN_DEATH01
			|| animation == AnimationID.NPC_ARCHIVE_GUARDIAN_DEATH_POSE01
			|| animation == AnimationID.NPC_OCELLUS_PHASE3_DEATH)
		{
			return false;
		}
		if (id == NpcID.TFA_GUARDIAN || id == NpcID.TFA_GUARDIAN_UNSHIELDED
			|| id == NpcID.TFA_OCELLUS_P1 || id == NpcID.TFA_OCELLUS_P2 || id == NpcID.TFA_OCELLUS_P3)
		{
			return true;
		}
		if (id == NpcID.TFA_OCELLUS_P2_SWORD_HITBOX || npc.isDead())
		{
			return false;
		}
		NPCComposition composition = composition(npc);
		if (composition == null || composition.getActions() == null)
		{
			return false;
		}
		for (String action : composition.getActions())
		{
			if ("Attack".equalsIgnoreCase(action))
			{
				return true;
			}
		}
		return false;
	}

	private static NPCComposition composition(NPC npc)
	{
		NPCComposition transformed = npc.getTransformedComposition();
		return transformed != null ? transformed : npc.getComposition();
	}

	static int baseDefence(NPC npc)
	{
		int wiki = WikiNpcStats.defence(npc.getId());
		return wiki >= 0 ? wiki : cacheStat(npc, NPCComposition.STAT_DEFENCE, 0);
	}

	private static int baseHealth(NPC npc)
	{
		int wiki = WikiNpcStats.health(npc.getId());
		return wiki > 0 ? wiki : cacheStat(npc, NPCComposition.STAT_HITPOINTS, 1);
	}

	static int healthChange(Hitsplat hitsplat)
	{
		switch (hitsplat.getHitsplatType())
		{
			case HitsplatID.HEAL:
				return hitsplat.getAmount();
			case HitsplatID.DAMAGE_ME:
			case HitsplatID.DAMAGE_OTHER:
			case HitsplatID.DAMAGE_ME_CYAN:
			case HitsplatID.DAMAGE_OTHER_CYAN:
			case HitsplatID.DAMAGE_ME_ORANGE:
			case HitsplatID.DAMAGE_OTHER_ORANGE:
			case HitsplatID.DAMAGE_ME_YELLOW:
			case HitsplatID.DAMAGE_OTHER_YELLOW:
			case HitsplatID.DAMAGE_ME_WHITE:
			case HitsplatID.DAMAGE_OTHER_WHITE:
			case HitsplatID.DAMAGE_MAX_ME:
			case HitsplatID.DAMAGE_MAX_ME_CYAN:
			case HitsplatID.DAMAGE_MAX_ME_ORANGE:
			case HitsplatID.DAMAGE_MAX_ME_YELLOW:
			case HitsplatID.DAMAGE_MAX_ME_WHITE:
			case HitsplatID.POISON:
			case HitsplatID.VENOM:
			case HitsplatID.BLEED:
			case HitsplatID.BURN:
				return -hitsplat.getAmount();
			default:
				return 0;
		}
	}

	private static int cacheStat(NPC npc, int stat, int minimum)
	{
		NPCComposition definition = composition(npc);
		int[] stats = definition == null ? null : definition.getStats();
		return stats == null || stats.length <= stat || stats[stat] < minimum ? UNKNOWN : stats[stat];
	}

	static boolean isInertGuardian(NPC npc)
	{
		int id = npc.getId();
		return id == NpcID.TFA_GUARDIAN_BATTERY_INACTIVE || id == NpcID.TFA_GUARDIAN_BATTERY_ACTIVE
			|| id == NpcID.TFA_GUARDIAN_BATTERY_DESTROYED
			|| "Inert Guardian".equalsIgnoreCase(npc.getName());
	}

	String defenceText()
	{
		if (compactLabel(actor))
		{
			return "";
		}
		return availableDefenceText();
	}

	String availableDefenceText()
	{
		if (currentDefence >= 0)
		{
			long percent = baseDefence > 0 ? Math.round(100.0 * currentDefence / baseDefence) : UNKNOWN;
			return "~" + currentDefence + (percent >= 0 ? " (" + percent + "%)" : "");
		}
		return baseDefence >= 0 ? Integer.toString(baseDefence) : "";
	}

	String defenceTooltip()
	{
		if (!DefenceDrainTracker.isRaidBoss(actor) || baseDefence < 0)
		{
			return "";
		}
		int current = currentDefence < 0 ? baseDefence : currentDefence;
		int floor = minimumDefence < 0 ? DefenceDrainTracker.minimum(defenceTarget) : minimumDefence;
		int left = Math.max(0, current - floor);
		String defence = "Defence ~" + current + " / min " + floor;
		if (left == 0)
		{
			return defence + "<br>Minimum reached. No Ralos needed.";
		}
		int drain = DefenceDrainTracker.ralosDrain(defenceTarget);
		if (drain == 0)
		{
			return defence + "<br>" + left + " left. Ralos estimate unavailable.";
		}
		int hits = (left + drain - 1) / drain;
		int specs = (hits + 1) / 2;
		return defence + " (" + left + " left)<br>Ralos: " + hits + (hits == 1 ? " hit" : " hits")
			+ " / " + specs + (specs == 1 ? " charged spec" : " charged specs") + " at best"
			+ "<br>Up to " + drain + " per damaging hit";
	}

	String healthText()
	{
		return healthPercent + "%";
	}

	static boolean compactLabel(NPC npc)
	{
		return isInertGuardian(npc) || npc.getId() == NpcID.TFA_JELLY_MINION || npc.getId() == NpcID.TFA_XARTH_CORPSE
			|| npc.getId() == NpcID.TFA_XARTH_CORPSE_DOUSED || npc.getId() == NpcID.TFA_MOIA_MINION || isVoid(npc);
	}

	private static boolean isVoid(NPC npc)
	{
		int id = npc.getId();
		return id == NpcID.TFA_OCELLUS_P3_VOID_VINE || id == NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BASIC
			|| id == NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BUFF || id == NpcID.TFA_OCELLUS_P3_BOMBPORTAL_HEAL;
	}
}
