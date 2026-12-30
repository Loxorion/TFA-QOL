package tfaassist;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.runelite.api.Client;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.KeyCode;
import net.runelite.api.Menu;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.NPC;
import net.runelite.api.Tile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.gameval.NpcID;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RaidMarksTest
{
	private final Client client = mock(Client.class);
	private final WorldView world = mock(WorldView.class);
	private final MenuOpened opened = new MenuOpened();
	private final MenuEntry walk = mock(MenuEntry.class);
	private final MenuEntry mark = mock(MenuEntry.class, RETURNS_SELF);
	private final AtomicReference<Consumer<MenuEntry>> handler = new AtomicReference<>();
	private RaidMarks marks;

	@Before
	@SuppressWarnings("unchecked")
	public void setup()
	{
		TfaAssistConfig settings = new TfaAssistConfig()
		{
			@Override public boolean manualMarks() { return true; }
		};
		marks = new RaidMarks(mock(TfaAssistPlugin.class), client, settings);
		when(client.getTopLevelWorldView()).thenReturn(world);
		NPC boss = mock(NPC.class);
		when(boss.getId()).thenReturn(NpcID.TFA_GUARDIAN);
		IndexedObjectSet<NPC> npcs = mock(IndexedObjectSet.class);
		when(npcs.iterator()).thenAnswer(i -> Collections.singletonList(boss).iterator());
		doReturn(npcs).when(world).npcs();
		Menu menu = mock(Menu.class);
		when(client.getMenu()).thenReturn(menu);
		when(menu.createMenuEntry(-1)).thenReturn(mark);
		when(walk.getType()).thenReturn(MenuAction.WALK);
		opened.setMenuEntries(new MenuEntry[]{walk});
		Tile tile = mock(Tile.class);
		when(world.getSelectedSceneTile()).thenReturn(tile);
		when(tile.getWorldLocation()).thenReturn(new WorldPoint(4113, 5584, 0));
		doAnswer(call -> {
			handler.set(call.getArgument(0));
			return mark;
		}).when(mark).onClick(any());
	}

	@Test
	public void onlyExplicitClicksChangeTheSelectedTile()
	{
		marks.addMenuOption(opened);
		assertNull(handler.get());
		when(client.isKeyPressed(KeyCode.KC_SHIFT)).thenReturn(true);
		marks.addMenuOption(opened);
		verify(mark, never()).setOption("Clear TFA mark");
		verify(mark).setTarget("Mirror skip");
		handler.get().accept(mark);
		marks.addMenuOption(opened);
		verify(mark).setOption("Clear TFA mark");
		handler.get().accept(mark);
		assertTrue(marks.isEmpty());
	}

	@Test
	public void staleClickCannotMarkANewScene()
	{
		when(client.isKeyPressed(KeyCode.KC_SHIFT)).thenReturn(true);
		marks.addMenuOption(opened);
		handler.get().accept(mark);
		marks.clear();
		handler.get().accept(mark);
		assertTrue(marks.isEmpty());
	}

	@Test
	public void noMenuOutsideTheRaidOrOnAnotherView()
	{
		when(client.isKeyPressed(KeyCode.KC_SHIFT)).thenReturn(true);
		when(walk.getWorldViewId()).thenReturn(42);
		marks.addMenuOption(opened);
		assertNull(handler.get());
		when(walk.getWorldViewId()).thenReturn(0);
		when(client.getTopLevelWorldView()).thenReturn(mock(WorldView.class));
		marks.addMenuOption(opened);
		assertNull(handler.get());
	}
}
