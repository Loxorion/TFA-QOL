package tfaassist;

import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.WorldView;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;

final class GuardianStatus
{
	static final int UNKNOWN = -1;

	final NPC guardian;
	final int shield;
	final int health;

	private GuardianStatus(NPC guardian, int shield, int health)
	{
		this.guardian = guardian;
		this.shield = shield;
		this.health = health;
	}

	static GuardianStatus observe(Client client, WorldView world)
	{
		for (NPC npc : world.npcs())
		{
			GuardianStatus status = read(client, npc);
			if (status != null)
			{
				return status;
			}
		}
		return null;
	}

	static GuardianStatus read(Client client, NPC npc)
	{
		int id = npc.getId();
		if (id != NpcID.TFA_GUARDIAN && id != NpcID.TFA_GUARDIAN_UNSHIELDED)
		{
			return null;
		}
		if (npc.getAnimation() == AnimationID.NPC_ARCHIVE_GUARDIAN_DEATH01
			|| npc.getAnimation() == AnimationID.NPC_ARCHIVE_GUARDIAN_DEATH_POSE01)
		{
			return null;
		}

		int percent = activeBarPercent(client, npc);
		// The same boss HP bar displays shield while airborne and real health
		// in the unshielded form. The NPC transformation confirms shield = 0.
		return id == NpcID.TFA_GUARDIAN_UNSHIELDED
			? new GuardianStatus(npc, 0, percent)
			: new GuardianStatus(npc, percent, UNKNOWN);
	}

	static int activeBarPercent(Client client, NPC npc)
	{
		int value = hudPercent(client, npc);
		return value != UNKNOWN ? value : percent(npc.getHealthRatio(), npc.getHealthScale());
	}

	static int hudPercent(Client client, NPC npc)
	{
		Widget hud = client.getWidget(InterfaceID.HpbarHud.UNIVERSE);
		if (hud == null || hud.isHidden())
		{
			return UNKNOWN;
		}
		int id = npc.getId();
		int hudId = client.getVarpValue(VarPlayerID.HPBAR_HUD_NPC);
		if (hudId == id || (isOcellus(hudId) && isOcellus(id))
			|| (isGuardian(hudId) && isGuardian(id))
			|| (hudId == NpcID.TFA_BORK_SMORK_HP_UI_HANDLER && id == NpcID.TFA_BORK))
		{
			return percent(client.getVarbitValue(VarbitID.HPBAR_HUD_HP),
				client.getVarbitValue(VarbitID.HPBAR_HUD_BASEHP));
		}
		if (hudId == NpcID.TFA_BORK_SMORK_HP_UI_HANDLER && id == NpcID.TFA_SMORK
			&& client.getVarpValue(VarPlayerID.HPBAR_HUD_SHOW_EXTRA_BAR) != 0)
		{
			return percent(client.getVarbitValue(VarbitID.HPBAR_HUD_EXTRA_CURRENT),
				client.getVarbitValue(VarbitID.HPBAR_HUD_EXTRA_BASE));
		}
		return UNKNOWN;
	}

	private static boolean isOcellus(int id)
	{
		return id == NpcID.TFA_OCELLUS_P1 || id == NpcID.TFA_OCELLUS_P2
			|| id == NpcID.TFA_OCELLUS_P2_SWORD_HITBOX || id == NpcID.TFA_OCELLUS_P3;
	}

	private static boolean isGuardian(int id)
	{
		return id == NpcID.TFA_GUARDIAN || id == NpcID.TFA_GUARDIAN_UNSHIELDED;
	}

	static int percent(int current, int maximum)
	{
		if (current < 0 || maximum <= 0)
		{
			return UNKNOWN;
		}
		// A positive amount must never be labelled 0%, even when under 1%.
		return current >= maximum ? 100 : Math.min(99, (int) Math.ceil(100.0 * current / maximum));
	}
}
