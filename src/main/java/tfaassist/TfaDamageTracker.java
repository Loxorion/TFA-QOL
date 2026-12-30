package tfaassist;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.party.PartyMember;
import net.runelite.client.party.PartyService;

// The raid HUD identifies participants. Party IDs identify who may supply a result.
// Anonymous hitsplats cannot distinguish a teammate from an unrelated raider.
final class TfaDamageTracker
{
	private final Map<String, String> participants = new LinkedHashMap<>();
	private final Map<String, Integer> damage = new LinkedHashMap<>();
	private final Map<Long, String> senders = new LinkedHashMap<>();
	private long partyId;
	private long localId;
	private String localName = "";
	private boolean visible;

	boolean update(Client client, WorldView world, boolean spectating, PartyService party)
	{
		Widget hud = client.getWidget(InterfaceID.TfaHud.UNIVERSE);
		boolean hudVisible = hud != null && !hud.isHidden();
		boolean combat = false;
		for (NPC npc : world.npcs())
		{
			if (npc.getId() == NpcID.TFA_LOBBY_BANKER)
			{
				clear();
				return true;
			}
			combat |= isCombatNpc(npc) && !npc.isDead();
		}
		PartyMember local = party != null && party.isInParty() ? party.getLocalMember() : null;
		if (local == null || (!hudVisible && !combat))
		{
			clear();
			return true;
		}
		boolean changed = partyId != party.getPartyId() || localId != local.getMemberId();
		if (changed)
		{
			clear();
			partyId = party.getPartyId();
			localId = local.getMemberId();
		}

		visible = true;
		Map<String, String> roster = new LinkedHashMap<>();
		for (String name : raidNames(client))
		{
			String key = nameKey(name);
			if (!key.isEmpty())
			{
				roster.putIfAbsent(key, displayName(name));
			}
		}
		participants.clear();
		senders.clear();
		localName = "";
		Player player = client.getLocalPlayer();
		String self = player == null ? "" : nameKey(player.getName());
		if (!spectating && !self.isEmpty() && roster.containsKey(self) && self.equals(nameKey(local.getDisplayName())))
		{
			localName = self;
			participants.put(self, roster.get(self));
		}
		for (PartyMember member : party.getMembers())
		{
			String key = nameKey(member.getDisplayName());
			if (member.getMemberId() != localId && member.isLoggedIn() && !self.equals(key) && roster.containsKey(key))
			{
				participants.put(key, roster.get(key));
				senders.put(member.getMemberId(), key);
			}
		}
		damage.keySet().retainAll(participants.keySet());
		return changed;
	}

	boolean sameParty(PartyService party)
	{
		return party != null && party.isInParty() && party.getPartyId() == partyId
			&& party.getLocalMember() != null && party.getLocalMember().getMemberId() == localId;
	}

	boolean localRaider(Player player)
	{
		return player != null && !localName.isEmpty() && localName.equals(nameKey(player.getName()));
	}

	String sender(PartyService party, long id)
	{
		if (!sameParty(party) || id == localId)
		{
			return null;
		}
		PartyMember member = party.getMemberById(id);
		String key = senders.get(id);
		return member != null && member.getMemberId() == id && member.isLoggedIn()
			&& key != null && key.equals(nameKey(member.getDisplayName())) ? key : null;
	}

	Set<String> members()
	{
		return participants.keySet();
	}

	static String displayName(String name)
	{
		return (name == null ? "" : net.runelite.client.util.Text.removeTags(name)).replace('\u00a0', ' ').replace('_', ' ').trim();
	}

	static String nameKey(String name)
	{
		return displayName(name).toLowerCase(Locale.ROOT);
	}

	static List<String> raidNames(Client client)
	{
		List<String> names = new ArrayList<>(8);
		for (int varc = VarClientID.TFA_CLIENT_NAME0; varc <= VarClientID.TFA_CLIENT_NAME7; varc++)
		{
			String name = client.getVarcStrValue(varc);
			if (name != null && !name.isEmpty())
			{
				names.add(name);
			}
		}
		return names;
	}

	static boolean isCombatNpc(NPC npc)
	{
		int id = npc.getId();
		return id == NpcID.TFA_OCELLUS_P2_SWORD_HITBOX
			|| TfaRaidScope.combatNpc(id) && (npc.isDead() || MonsterVitals.isMonster(npc));
	}

	void addDamage(String name, int amount)
	{
		String key = nameKey(name);
		if (amount > 0 && participants.containsKey(key))
		{
			damage.merge(key, amount, Integer::sum);
		}
	}

	String summary(List<Map.Entry<String, Integer>> rows)
	{
		if (rows.stream().noneMatch(row -> row.getValue() >= 0))
		{
			return "--";
		}
		long total = rows.stream().mapToLong(Map.Entry::getValue).filter(value -> value > 0).sum();
		return String.format(Locale.US, "%,d", total);
	}

	List<Map.Entry<String, Integer>> rows()
	{
		Map<String, Integer> totals = new LinkedHashMap<>();
		participants.forEach((key, name) -> totals.put(name, damage.getOrDefault(key, -1)));
		List<Map.Entry<String, Integer>> rows = new ArrayList<>(totals.entrySet());
		rows.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
		return rows;
	}

	boolean visible()
	{
		return visible && !participants.isEmpty();
	}

	void clear()
	{
		participants.clear();
		senders.clear();
		damage.clear();
		localName = "";
		visible = false;
	}
}
