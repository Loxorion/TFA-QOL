package tfaassist;

import net.runelite.api.gameval.NpcID;

// TFA base levels from the Old School RuneScape Wiki monster infoboxes.
// Unlisted or variant-dependent values use the NPC composition instead.
final class WikiNpcStats
{
	private WikiNpcStats()
	{
	}

	static int defence(int id)
	{
		switch (id)
		{
			case NpcID.TFA_BORK:
				return 300;
			case NpcID.TFA_SMORK:
				return 220;
			case NpcID.TFA_DAGONHAI_LEADER:
			case NpcID.TFA_DAGONHAI_LEADER_UNSHIELDED:
			case NpcID.TFA_DAGONHAI_MINION_1:
			case NpcID.TFA_DAGONHAI_MINION_1_UNSHIELDED:
			case NpcID.TFA_DAGONHAI_MINION_2:
			case NpcID.TFA_DAGONHAI_MINION_2_UNSHIELDED:
			case NpcID.TFA_JELLY_MINION:
			case NpcID.TFA_XARTH_CORPSE:
			case NpcID.TFA_XARTH_CORPSE_DOUSED:
				return 100;
			case NpcID.TFA_DAGONHAI_DEMON:
			case NpcID.TFA_GUARDIAN_BATTERY_ACTIVE:
				return 50;
			case NpcID.TFA_EZEKIEL:
				return 200;
			case NpcID.TFA_EZEKIEL_SWORD:
				return 115;
			case NpcID.TFA_GUARDIAN:
			case NpcID.TFA_GUARDIAN_UNSHIELDED:
				return 260;
			case NpcID.TFA_JELLY_BOSS:
				return 125;
			case NpcID.TFA_MOIA:
				return 195;
			case NpcID.TFA_MOIA_MINION:
				return 225;
			case NpcID.TFA_OCELLUS_INTRO_MET:
			case NpcID.TFA_OCELLUS_P1:
				return 215;
			case NpcID.TFA_OCELLUS_P2:
			case NpcID.TFA_OCELLUS_P2_SWORD_HITBOX:
			case NpcID.TFA_OCELLUS_P3:
				return 250;
			case NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BASIC:
			case NpcID.TFA_OCELLUS_P3_BOMBPORTAL_HEAL:
			case NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BUFF:
				return 175;
			case NpcID.TFA_XARTH:
				return 170;
			default:
				return -1;
		}
	}

	static int magic(int id)
	{
		switch (id)
		{
			case NpcID.TFA_BORK:
				return 90;
			case NpcID.TFA_SMORK:
				return 185;
			case NpcID.TFA_DAGONHAI_LEADER:
			case NpcID.TFA_DAGONHAI_LEADER_UNSHIELDED:
			case NpcID.TFA_DAGONHAI_MINION_1:
			case NpcID.TFA_DAGONHAI_MINION_1_UNSHIELDED:
			case NpcID.TFA_DAGONHAI_MINION_2:
			case NpcID.TFA_DAGONHAI_MINION_2_UNSHIELDED:
				return 290;
			case NpcID.TFA_EZEKIEL:
				return 200;
			case NpcID.TFA_GUARDIAN:
			case NpcID.TFA_GUARDIAN_UNSHIELDED:
				return 250;
			case NpcID.TFA_JELLY_BOSS:
			case NpcID.TFA_OCELLUS_P2:
			case NpcID.TFA_OCELLUS_P2_SWORD_HITBOX:
				return 220;
			case NpcID.TFA_JELLY_MINION:
			case NpcID.TFA_XARTH_CORPSE:
			case NpcID.TFA_XARTH_CORPSE_DOUSED:
				return 100;
			case NpcID.TFA_MOIA:
			case NpcID.TFA_OCELLUS_INTRO_MET:
			case NpcID.TFA_OCELLUS_P1:
			case NpcID.TFA_XARTH:
				return 350;
			case NpcID.TFA_MOIA_MINION:
				return 50;
			case NpcID.TFA_OCELLUS_P3:
			case NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BASIC:
			case NpcID.TFA_OCELLUS_P3_BOMBPORTAL_HEAL:
			case NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BUFF:
				return 300;
			case NpcID.TFA_OCELLUS_P3_VOID_VINE:
				return 0;
			default:
				return -1;
		}
	}

	static int health(int id)
	{
		switch (id)
		{
			case NpcID.TFA_BORK:
				return 1650;
			case NpcID.TFA_SMORK:
				return 650;
			case NpcID.TFA_DAGONHAI_LEADER:
			case NpcID.TFA_DAGONHAI_LEADER_UNSHIELDED:
			case NpcID.TFA_DAGONHAI_MINION_1:
			case NpcID.TFA_DAGONHAI_MINION_1_UNSHIELDED:
			case NpcID.TFA_DAGONHAI_MINION_2:
			case NpcID.TFA_DAGONHAI_MINION_2_UNSHIELDED:
				return 640;
			case NpcID.TFA_DAGONHAI_DEMON:
			case NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BASIC:
			case NpcID.TFA_OCELLUS_P3_BOMBPORTAL_HEAL:
			case NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BUFF:
			case NpcID.TFA_OCELLUS_P3_VOID_VINE:
				return 44;
			case NpcID.TFA_EZEKIEL:
				return 3000;
			case NpcID.TFA_EZEKIEL_SWORD:
				return 120;
			case NpcID.TFA_GUARDIAN:
				return 550;
			case NpcID.TFA_GUARDIAN_UNSHIELDED:
				return 1100;
			case NpcID.TFA_GUARDIAN_BATTERY_ACTIVE:
				return 150;
			case NpcID.TFA_JELLY_BOSS:
				return 2100;
			case NpcID.TFA_JELLY_MINION:
				return 61;
			case NpcID.TFA_MOIA:
				return 1900;
			case NpcID.TFA_MOIA_MINION:
				return 95;
			case NpcID.TFA_OCELLUS_INTRO_MET:
			case NpcID.TFA_OCELLUS_P1:
				return 2500;
			case NpcID.TFA_OCELLUS_P2:
			case NpcID.TFA_OCELLUS_P2_SWORD_HITBOX:
				return 1000;
			case NpcID.TFA_OCELLUS_P3:
				return 5250;
			case NpcID.TFA_XARTH:
				return 2450;
			case NpcID.TFA_XARTH_CORPSE:
			case NpcID.TFA_XARTH_CORPSE_DOUSED:
				return 62;
			default:
				return -1;
		}
	}
}
