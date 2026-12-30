package tfaassist;

import net.runelite.api.Actor;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.NpcID;

final class CombatTargeting
{
	static NPC target(Projectile projectile, WorldView world, LocalPoint destination)
	{
		Actor target = projectile.getTargetActor();
		if (target instanceof NPC)
		{
			return (NPC) target;
		}
		if (target != null || world == null)
		{
			return null;
		}
		WorldPoint point = projectile.getTargetPoint();
		if (point == null && destination != null && destination.getWorldView() == world.getId())
		{
			point = WorldPoint.fromLocal(world, destination.getX(), destination.getY(), world.getPlane());
		}
		if (point == null)
		{
			return null;
		}
		Player source = source(projectile, world);
		if (source != null && source.getInteracting() instanceof NPC)
		{
			NPC npc = (NPC) source.getInteracting();
			if (npc.getWorldArea() != null && npc.getWorldArea().contains(point))
			{
				return npc;
			}
		}
		NPC candidate = null;
		for (NPC npc : world.npcs())
		{
			if (npc.getWorldArea() == null || !npc.getWorldArea().contains(point)
				|| npc.getId() != NpcID.TFA_OCELLUS_P2_SWORD_HITBOX && !MonsterVitals.isMonster(npc))
			{
				continue;
			}
			if (npc.getId() == NpcID.TFA_OCELLUS_P2_SWORD_HITBOX)
			{
				return npc;
			}
			if (candidate != null)
			{
				return null;
			}
			candidate = npc;
		}
		return candidate;
	}

	static Player source(Projectile projectile, WorldView world)
	{
		Actor source = projectile.getSourceActor();
		if (source instanceof Player)
		{
			return (Player) source;
		}
		if (source != null || world == null || projectile.getSourcePoint() == null)
		{
			return null;
		}
		Player candidate = null;
		for (Player player : world.players())
		{
			if (projectile.getSourcePoint().equals(player.getWorldLocation()))
			{
				if (candidate != null)
				{
					return null;
				}
				candidate = player;
			}
		}
		return candidate;
	}
}
