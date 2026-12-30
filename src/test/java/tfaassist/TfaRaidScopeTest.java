package tfaassist;

import java.util.Arrays;
import net.runelite.api.Client;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.NPC;
import net.runelite.api.WorldView;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.widgets.Widget;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class TfaRaidScopeTest
{
	@Test
	public void ordinaryWorldAndOtherInstancesDoNotActivateTfa()
	{
		Client client = mock(Client.class);
		WorldView world = world(2790, 123, 2215);
		assertFalse(TfaRaidScope.active(client, world));
		when(world.isInstance()).thenReturn(true);
		assertFalse(TfaRaidScope.active(client, world));
		Widget hiddenHud = mock(Widget.class);
		when(hiddenHud.isHidden()).thenReturn(true);
		when(client.getWidget(InterfaceID.TfaHud.UNIVERSE)).thenReturn(hiddenHud);
		assertFalse(TfaRaidScope.active(client, world));
	}

	@Test
	public void raidBossesLobbyAndEmptyInstanceWithRaidHudActivateTfa()
	{
		Client client = mock(Client.class);
		assertTrue(TfaRaidScope.active(client, world(NpcID.TFA_GUARDIAN)));
		assertTrue(TfaRaidScope.active(client, world(NpcID.TFA_LOBBY_BANKER)));
		assertTrue(TfaRaidScope.active(client, world(NpcID.TFA_UNIQUE_CHEST_VAULT_CLOSED)));
		WorldView empty = world();
		when(empty.isInstance()).thenReturn(true);
		when(client.getWidget(InterfaceID.TfaHud.UNIVERSE)).thenReturn(mock(Widget.class));
		assertTrue(TfaRaidScope.active(client, empty));
	}

	private static WorldView world(int... ids)
	{
		WorldView world = mock(WorldView.class);
		NPC[] npcs = Arrays.stream(ids).mapToObj(id ->
		{
			NPC npc = mock(NPC.class);
			when(npc.getId()).thenReturn(id);
			return npc;
		}).toArray(NPC[]::new);
		@SuppressWarnings("unchecked")
		IndexedObjectSet<NPC> set = mock(IndexedObjectSet.class);
		when(set.iterator()).thenAnswer(ignored -> Arrays.asList(npcs).iterator());
		doReturn(set).when(world).npcs();
		return world;
	}
}
