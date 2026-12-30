package tfaassist;

import java.awt.Polygon;
import java.awt.geom.Area;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RaidReferenceTest
{
	@Test
	public void layoutDefaults()
	{
		TfaAssistConfig config = new TfaAssistConfig() {};
		assertFalse(config.mirrorPack());
		assertTrue(config.tankPack());
		assertTrue(config.voidCorners());
		assertTrue(config.ocellusRadius());
		assertEquals(3, config.radiusTiles());
		assertEquals(0, RaidReferenceOverlay.alpha(0));
		assertEquals(128, RaidReferenceOverlay.alpha(50));
		assertEquals(255, RaidReferenceOverlay.alpha(100));
	}

	@Test
	public void layoutsKeepTheirOriginalRegionAndPlane()
	{
		check(RaidLayouts.MIRROR, 16472, 1, 60);
		check(RaidLayouts.TANK, 16214, 0, 29);
		check(RaidLayouts.VOID, 16472, 1, 12);
		assertEquals(12, RaidLayouts.MIRROR.stream().filter(t -> "1".equals(t.text)).count());
		assertTrue(RaidLayouts.TANK.stream().anyMatch(t -> "tank".equals(t.text) && t.point.equals(new WorldPoint(4062, 5534, 0))));
	}


	@Test
	public void mirrorEndsOnPhaseChangeEvenIfTheOldActorIsStillVisible()
	{
		TfaAssistConfig enabled = new TfaAssistConfig()
		{
			@Override public boolean mirrorPack() { return true; }
			@Override public boolean voidCorners() { return true; }
		};
		assertEquals(2, RaidReferenceOverlay.layouts(enabled, false, false));
		assertEquals(3, RaidReferenceOverlay.layouts(enabled, true, false));
		assertEquals(14, RaidReferenceOverlay.layouts(enabled, true, true));
		assertEquals(14, RaidReferenceOverlay.layouts(enabled, false, true));
		TfaAssistConfig persistent = new TfaAssistConfig()
		{
			@Override public boolean mirrorPack() { return true; }
			@Override public boolean mirrorOnlyP2() { return false; }
		};
		assertEquals(15, RaidReferenceOverlay.layouts(persistent, false, true));
	}

	@Test
	public void tankAndVoidAreDifferentReferences()
	{
		check(RaidLayouts.OCELLUS_TANK, 16472, 1, 4);
		for (RaidLayouts.TileRef tile : RaidLayouts.OCELLUS_TANK)
		{
			assertEquals(6, Math.abs(tile.point.getX() - 4127));
			assertEquals(4, Math.abs(tile.point.getY() - 5673));
		}
		assertEquals("HP 78%", UiLanguage.PORTUGUESE.text("HP 78%"));
		assertEquals("HP ", UiLanguage.SPANISH.text("HP "));
	}

	@Test
	public void voidRequiresVisibleWalkableGround()
	{
		net.runelite.api.Tile tile = org.mockito.Mockito.mock(net.runelite.api.Tile.class);
		assertFalse(RaidReferenceOverlay.hasFloor(null, 0));
		assertFalse(RaidReferenceOverlay.hasFloor(tile, 0));
		net.runelite.api.SceneTilePaint paint = org.mockito.Mockito.mock(net.runelite.api.SceneTilePaint.class);
		org.mockito.Mockito.when(tile.getSceneTilePaint()).thenReturn(paint);
		org.mockito.Mockito.when(paint.getNeColor()).thenReturn(12345678);
		assertFalse(RaidReferenceOverlay.hasFloor(tile, 0));
		org.mockito.Mockito.when(paint.getNeColor()).thenReturn(123);
		assertFalse(RaidReferenceOverlay.hasFloor(tile, net.runelite.api.CollisionDataFlag.BLOCK_MOVEMENT_FULL));
		assertTrue(RaidReferenceOverlay.hasFloor(tile, 0));
		net.runelite.api.GameObject hole = org.mockito.Mockito.mock(net.runelite.api.GameObject.class);
		org.mockito.Mockito.when(tile.getGameObjects()).thenReturn(new net.runelite.api.GameObject[]{hole});
		org.mockito.Mockito.when(hole.getId()).thenReturn(net.runelite.api.gameval.ObjectID.TFA_OCELLUS_PLATFORM_VOID_NOBLOCKRANGE);
		assertFalse(RaidReferenceOverlay.hasFloor(tile, 0));
		org.mockito.Mockito.when(hole.getId()).thenReturn(net.runelite.api.gameval.ObjectID.TFA_OCELLUS_PLATFORM_VOID_NOBLOCKRANGE_LIGHT);
		assertFalse(RaidReferenceOverlay.hasFloor(tile, 0));
		org.mockito.Mockito.when(tile.getGameObjects()).thenReturn(new net.runelite.api.GameObject[0]);
		assertTrue(RaidReferenceOverlay.hasFloor(tile, 0));
	}

	@Test
	public void censerLabelsOnlyTrackActiveObjects()
	{
		net.runelite.api.GameObject active = org.mockito.Mockito.mock(net.runelite.api.GameObject.class);
		net.runelite.api.GameObject used = org.mockito.Mockito.mock(net.runelite.api.GameObject.class);
		org.mockito.Mockito.when(active.getId()).thenReturn(net.runelite.api.gameval.ObjectID.TFA_OCELLUS_ARTIFACT_HEAL);
		org.mockito.Mockito.when(used.getId()).thenReturn(net.runelite.api.gameval.ObjectID.TFA_OCELLUS_ARTIFACT_HEAL_INACTIVE);
		assertEquals("Saradomin", OcellusCensers.fromObject(active).name);
		assertTrue(OcellusCensers.fromObject(active).available);
		assertFalse(OcellusCensers.fromObject(used).available);
	}

	private void check(List<RaidLayouts.TileRef> list, int region, int plane, int count)
	{
		Set<WorldPoint> unique = new HashSet<>();
		for (RaidLayouts.TileRef tile : list)
		{
			assertEquals(region, tile.point.getRegionID());
			assertEquals(plane, tile.point.getPlane());
			assertTrue(unique.add(tile.point));
		}
		assertEquals(count, unique.size());
	}

	@Test
	public void radiusExcludesCentralFootprint()
	{
		Area ring = RaidReferenceOverlay.ring(square(0, 7), square(2, 5));
		assertFalse(ring.contains(3.5, 3.5));
		assertTrue(ring.contains(6.5, 6.5));
		assertFalse(ring.contains(7.5, 3.5));
	}

	private Polygon square(int a, int b)
	{
		return new Polygon(new int[]{a, a, b, b}, new int[]{a, b, b, a}, 4);
	}
}
