package tfaassist;

import java.awt.Rectangle;
import java.util.Arrays;
import net.runelite.api.NPC;
import net.runelite.api.gameval.NpcID;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TfaOverheadLayoutTest
{
	@Test
	public void movesTheEntireBadgeAwayFromBossHealthBarAndViewportEdges()
	{
		Rectangle viewport = new Rectangle(4, 4, 1272, 712);
		Rectangle bossBar = new Rectangle(450, 16, 380, 40);
		Rectangle desired = new Rectangle(550, -20, 160, 90);
		Rectangle place = TfaOverheadLayout.place(viewport, bossBar, desired);
		assertTrue(viewport.contains(place));
		assertFalse(place.intersects(bossBar));
		assertEquals(desired.getSize(), place.getSize());
		assertEquals(new Rectangle(4, 626, 160, 90),
			TfaOverheadLayout.place(viewport, bossBar, new Rectangle(-20, 690, 160, 90)));
	}
	@Test
	public void reservesSpaceForOcellusProtectionAndDamageOverlay()
	{
		NPC npc = mock(NPC.class);
		when(npc.getId()).thenReturn(NpcID.TFA_OCELLUS_P3);
		when(npc.getOverheadSpriteIds()).thenReturn(new short[]{1, -1});
		assertEquals(40, MonsterVitalsOverlay.nativeIconPadding(npc));
		when(npc.getOverheadSpriteIds()).thenReturn(new short[]{-1});
		assertEquals(40, MonsterVitalsOverlay.nativeIconPadding(npc));
		when(npc.getId()).thenReturn(NpcID.TFA_OCELLUS_P1);
		assertEquals(40, MonsterVitalsOverlay.nativeIconPadding(npc));
		Rectangle viewport = new Rectangle(0, 0, 800, 600);
		Rectangle protect = new Rectangle(500, 250, 54, 48);
		Rectangle damage = new Rectangle(590, 90, 200, 160);
		Rectangle place = TfaOverheadLayout.placeAvoiding(viewport, Arrays.asList(protect, damage),
			new Rectangle(465, 212, 160, 54));
		assertFalse(place.intersects(protect));
		assertFalse(place.intersects(damage));
		assertTrue(viewport.contains(place));
	}
}
