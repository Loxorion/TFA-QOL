package tfaassist;

import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.WorldView;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.widgets.Widget;

final class TfaRaidScope
{
	// The mapped raid atrium contains the boss doors even between encounters.
	private static final int ATRIUM_REGION = (4127 >> 6) << 8 | (5599 >> 6);

	static boolean active(Client client, WorldView world)
	{
		if (world == null)
		{
			return false;
		}
		if (world.npcs() != null)
		{
			for (NPC npc : world.npcs())
			{
				if (raidSceneNpc(npc.getId()))
				{
					return true;
				}
			}
		}
		if (world.isInstance())
		{
			Widget hud = client.getWidget(InterfaceID.TfaHud.UNIVERSE);
			if (hud != null && !hud.isHidden())
			{
				return true;
			}
			int[] regions = world.getMapRegions();
			if (regions != null)
			{
				for (int region : regions)
				{
					if (region == ATRIUM_REGION)
					{
						return true;
					}
				}
			}
		}
		return false;
	}

	private static boolean raidSceneNpc(int id)
	{
		return id >= NpcID.TFA_BORK && id <= NpcID.TFA_XARTH_CORPSE_DOUSED
			|| id == NpcID.TFA_SMORK_BASE || id == NpcID.TFA_LOBBY_BANKER || id == NpcID.TFA_ROOM_NAVIGATOR
			|| id == NpcID.TFA_RECORD_KEEPER || id == NpcID.TFA_VAULT_EXIT_SMALL
			|| id == NpcID.TFA_MIDRAID_SUPPLIES_NPC || id == NpcID.TFA_MIDRAID_SUPPLIES_NPC_INACTIVE
			|| id >= NpcID.TFA_UNIQUE_CHEST_VAULT_CLOSED && id <= NpcID.TFA_REWARDS_CHEST_VAULT_8_OPEN;
	}

	static boolean combatNpc(int id)
	{
		return id == NpcID.TFA_BORK || id == NpcID.TFA_SMORK || id == NpcID.TFA_SMORK_BASE
			|| id >= NpcID.TFA_DAGONHAI_LEADER && id <= NpcID.TFA_DAGONHAI_RIFT
			|| id == NpcID.TFA_EZEKIEL || id == NpcID.TFA_EZEKIEL_SWORD
			|| id >= NpcID.TFA_GUARDIAN && id <= NpcID.TFA_GUARDIAN_BATTERY_DESTROYED
			|| id == NpcID.TFA_JELLY_BOSS || id == NpcID.TFA_JELLY_MINION
			|| id == NpcID.TFA_MOIA || id == NpcID.TFA_MOIA_MINION
			|| id >= NpcID.TFA_OCELLUS_P1 && id <= NpcID.TFA_OCELLUS_P3_VOID_VINE
			|| id >= NpcID.TFA_XARTH && id <= NpcID.TFA_XARTH_CORPSE_DOUSED;
	}
}
