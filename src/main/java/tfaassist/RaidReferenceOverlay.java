package tfaassist;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.Area;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.CollisionData;
import net.runelite.api.CollisionDataFlag;
import net.runelite.api.GameObject;
import net.runelite.api.Tile;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

final class RaidReferenceOverlay extends Overlay
{
	private final Client client;
	private final ModelOutlineRenderer outlines;
	final List<OcellusCensers> censers = new ArrayList<>(4);
	private boolean trackingCensers;
	private final TfaAssistConfig config;
	private final List<Mark> marks = new ArrayList<>();
	private final List<NPC> bosses = new ArrayList<>();
	private WorldView scene;
	private int plane;
	private static final int MIRROR = 1;
	private static final int TANK = 2;
	private static final int VOID = 4;
	private static final int OCELLUS_TANK = 8;
	private int selection = -1;
	private int fixedMarks;

	@Inject
	RaidReferenceOverlay(TfaAssistPlugin plugin, Client client, TfaAssistConfig config, ModelOutlineRenderer outlines)
	{
		super(plugin);
		this.client = client;
		this.outlines = outlines;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	void clear()
	{
		marks.clear();
		fixedMarks = 0;
		bosses.clear();
		scene = null;
		censers.clear();
		trackingCensers = false;
		selection = -1;
	}

	static int layouts(TfaAssistConfig config, boolean mirror, boolean third)
	{
		int flags = 0;
		if (config.mirrorPack() && (!config.mirrorOnlyP2() || (mirror && !third))) flags |= MIRROR;
		if (config.tankPack()) flags |= TANK;
		if (third && config.voidCorners()) flags |= VOID;
		if (third && config.ocellusTankFloors()) flags |= OCELLUS_TANK;
		return flags;
	}

	void update(WorldView world)
	{
		bosses.clear();
		boolean mirror = false;
		boolean third = false;
		boolean radius = config.ocellusRadius();
		boolean encounter = false;
		boolean checkPhase = config.mirrorPack() && config.mirrorOnlyP2()
			|| config.voidCorners() || config.ocellusTankFloors();
		if ((radius || checkPhase || config.ocellusCensers()) && world.npcs() != null)
		{
			for (NPC npc : world.npcs())
			{
				if (npc.isDead()) continue;
				int id = npc.getId();
				if (id == NpcID.TFA_OCELLUS_P1 || id == NpcID.TFA_OCELLUS_P2 || id == NpcID.TFA_OCELLUS_P3) encounter = true;
				if (id == NpcID.TFA_OCELLUS_P2) mirror = true;
				if (id == NpcID.TFA_OCELLUS_P3) third = true;
				if (radius && id == NpcID.TFA_OCELLUS_P1) bosses.add(npc);
			}
		}
		boolean track = config.ocellusCensers() && encounter;
		if (trackingCensers != track || scene != world || plane != world.getPlane())
		{
			censers.clear();
			trackingCensers = track;
			if (track) censers.addAll(OcellusCensers.observe(world));
		}
		int flags = layouts(config, mirror, third);
		// A platform can disappear without a change of plane, world or phase.
		if (flags != selection || scene != world || plane != world.getPlane())
		{
			marks.clear();
			scene = world;
			plane = world.getPlane();
			selection = flags;
			if ((flags & MIRROR) != 0) load(RaidLayouts.MIRROR);
			if ((flags & TANK) != 0) load(RaidLayouts.TANK);
			if ((flags & OCELLUS_TANK) != 0) load(RaidLayouts.OCELLUS_TANK);
			fixedMarks = marks.size();
		}
		if ((flags & VOID) != 0)
		{
			marks.subList(fixedMarks, marks.size()).clear();
			load(RaidLayouts.VOID);
		}
	}

	void spawn(GameObject object)
	{
		if (!trackingCensers || object.getWorldView() != scene || object.getPlane() != plane) return;
		OcellusCensers censer = OcellusCensers.fromObject(object);
		if (censer == null) return;
		censers.removeIf(old -> old.object.getLocalLocation().equals(object.getLocalLocation()));
		if (censer.available) censers.add(censer);
	}

	void despawn(GameObject object)
	{
		if (trackingCensers) censers.removeIf(censer -> censer.object == object);
	}

	private void drawCensers(Graphics2D draw)
	{
		int scale = config.censerOverlayScale();
		draw.setFont(draw.getFont().deriveFont(Font.BOLD, (float) (14 * TfaAssistConfig.scale(scale))));
		for (OcellusCensers censer : censers)
		{
			if (censer.object.getWorldView() != scene || censer.object.getPlane() != plane) continue;
			outlines.drawOutline(censer.object, Math.max(1, Math.round(scale / 50f)), censer.color, 0);
			Point text = censer.object.getCanvasTextLocation(draw, censer.name, 90);
			if (text != null) OverlayUtil.renderTextLocation(draw, text, censer.name, censer.color);
		}
	}

	private void load(List<RaidLayouts.TileRef> layout)
	{
		for (RaidLayouts.TileRef tile : layout)
		{
			for (WorldPoint location : WorldPoint.toLocalInstance(scene, tile.point))
			{
				if (location.getPlane() != plane) continue;
				LocalPoint point = LocalPoint.fromWorld(scene, location);
				if (point == null) continue;
				if (layout == RaidLayouts.VOID)
				{
					int dx = Integer.compare(tile.point.getX(), 4127);
					int dy = Integer.compare(tile.point.getY(), 5673);
					// Search towards the interior in template coordinates, even for rotated chunks.
					WorldPoint floor = floorNear(tile.point, dx, dy, location);
					if (floor == null) continue;
					point = LocalPoint.fromWorld(scene, floor);
				}
				if (point != null) marks.add(new Mark(point, tile, layout == RaidLayouts.OCELLUS_TANK || layout == RaidLayouts.VOID));
			}
		}
	}

	private WorldPoint floorNear(WorldPoint anchor, int dx, int dy, WorldPoint original)
	{
		int sx = Math.abs(anchor.getX() - 4127) > 1 ? -dx : dx;
		int sy = Math.abs(anchor.getY() - 5673) > 1 ? -dy : dy;
		int maxX = sx == dx ? 2 : 4;
		int maxY = sy == dy ? 2 : 4;
		for (int step = 0; step <= maxX + maxY; step++)
		{
			for (int x = Math.max(0, step - maxY); x <= Math.min(step, maxX); x++)
			{
				WorldPoint template = anchor.dx(sx * x).dy(sy * (step - x));
				for (WorldPoint mapped : WorldPoint.toLocalInstance(scene, template))
				{
					if (mapped.distanceTo(original) > 4) continue;
					LocalPoint pos = LocalPoint.fromWorld(scene, mapped);
					if (pos != null && visibleFloor(pos.getSceneX(), pos.getSceneY())
						&& !hasPool(scene.getScene().getTiles()[plane][pos.getSceneX()][pos.getSceneY()])) return mapped;
				}
			}
		}
		return null;
	}

	private boolean visibleFloor(int x, int y)
	{
		return visibleFloor(scene, plane, x, y);
	}

	static boolean visibleFloor(WorldView scene, int plane, int x, int y)
	{
		CollisionData[] maps = scene.getCollisionMaps();
		if (maps == null || plane >= maps.length || maps[plane] == null || scene.getScene() == null) return false;
		if (x < 0 || x >= scene.getSizeX() || y < 0 || y >= scene.getSizeY()) return false;
		Tile tile = scene.getScene().getTiles()[plane][x][y];
		return hasFloor(tile, maps[plane].getFlags()[x][y]);
	}

	static boolean hasFloor(Tile tile, int flags)
	{
		if (tile == null || (flags & CollisionDataFlag.BLOCK_MOVEMENT_FULL) != 0) return false;
		if (tile.getGroundObject() != null && collapsed(tile.getGroundObject().getId())) return false;
		GameObject[] objects = tile.getGameObjects();
		if (objects != null)
		{
			for (GameObject object : objects)
			{
				if (object != null && collapsed(object.getId())) return false;
			}
		}
		// 12345678 is the scene renderer's invisible paint sentinel.
		if (tile.getSceneTilePaint() != null && tile.getSceneTilePaint().getNeColor() != 12345678) return true;
		if (tile.getSceneTileModel() == null || tile.getSceneTileModel().getTriangleColorA() == null) return false;
		for (int color : tile.getSceneTileModel().getTriangleColorA())
		{
			if (color != 12345678) return true;
		}
		return false;
	}

	private static boolean hasPool(Tile tile)
	{
		if (tile.getGroundObject() != null && tile.getGroundObject().getId() == ObjectID.TFA_OCELLUS_VOID_DEGEN_BOMB) return true;
		if (tile.getGameObjects() == null) return false;
		for (GameObject object : tile.getGameObjects())
		{
			if (object != null && object.getId() == ObjectID.TFA_OCELLUS_VOID_DEGEN_BOMB) return true;
		}
		return false;
	}

	private static boolean collapsed(int id)
	{
		return id == ObjectID.TFA_OCELLUS_PLATFORM_VOID_NOBLOCKRANGE
			|| id == ObjectID.TFA_OCELLUS_PLATFORM_VOID_NOBLOCKRANGE_LIGHT;
	}

	static int alpha(int percent)
	{
		return (Math.max(0, Math.min(100, percent)) * 255 + 50) / 100;
	}

	static Area ring(Polygon outside, Polygon footprint)
	{
		Area region = new Area(outside);
		region.subtract(new Area(footprint));
		return region;
	}

	private void drawRadius(Graphics2D draw, NPC boss)
	{
		if (boss.getWorldView() != scene || boss.isDead()) return;
		LocalPoint center = boss.getLocalLocation();
		if (center == null) return;
		int radius = Math.max(2, Math.min(8, config.radiusTiles()));
		Polygon outside = Perspective.getCanvasTileAreaPoly(client, center, 2 * radius + 1);
		Polygon footprint = Perspective.getCanvasTileAreaPoly(client, center, 3);
		if (outside == null || footprint == null) return;
		Area region = ring(outside, footprint);
		Color color = config.radiusTint();
		draw.setColor(tint(color, config.radiusFill()));
		draw.fill(region);
		draw.setColor(tint(color, config.radiusEdge()));
		draw.setStroke(new BasicStroke(Math.max(1, Math.min(4, config.radiusWidth()))));
		draw.draw(region);
	}

	private static Color tint(Color color, int opacity)
	{
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha(opacity));
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (scene == null || scene != client.getTopLevelWorldView() || plane != scene.getPlane()
			|| (marks.isEmpty() && bosses.isEmpty() && censers.isEmpty())) return null;
		Graphics2D draw = (Graphics2D) graphics.create();
		try
		{
			for (NPC boss : bosses) drawRadius(draw, boss);
			if (config.ocellusCensers() && !censers.isEmpty()) drawCensers(draw);
			draw.setFont(draw.getFont().deriveFont(Font.BOLD, (float) config.packSize()));
			BasicStroke stroke = new BasicStroke(1f);
			for (Mark mark : marks)
			{
				// Reject both the outline and its text immediately, even between game ticks.
				if (mark.needsFloor
					&& !visibleFloor(mark.point.getSceneX(), mark.point.getSceneY())) continue;
				Polygon polygon = Perspective.getCanvasTilePoly(client, mark.point);
				if (polygon == null) continue;
				Color color = mark.source.color == null ? config.cornerTint() : mark.source.color;
				OverlayUtil.renderPolygon(draw, polygon, tint(color, config.packEdge()), tint(color, config.packFill()), stroke);
				if (config.packLabels() && !mark.source.text.isEmpty())
				{
					String label = config.language().text(mark.source.text);
					Point text = Perspective.getCanvasTextLocation(client, draw, mark.point, label, 0);
					if (text != null) OverlayUtil.renderTextLocation(draw, text, label, color);
				}
			}
		}
		finally
		{
			draw.dispose();
		}
		return null;
	}

	private static final class Mark
	{
		private final LocalPoint point;
		private final RaidLayouts.TileRef source;
		private final boolean needsFloor;

		private Mark(LocalPoint point, RaidLayouts.TileRef source, boolean needsFloor)
		{
			this.point = point;
			this.source = source;
			this.needsFloor = needsFloor;
		}
	}
}
