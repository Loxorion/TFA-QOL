package tfaassist;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.KeyCode;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.Tile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.MenuOpened;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

// Store only tiles the user explicitly picked. Scene changes invalidate instance coordinates.
final class RaidMarks extends Overlay
{
	private final Client client;
	private final TfaAssistConfig config;
	private final Map<WorldPoint, String> marks = new LinkedHashMap<>();
	private WorldView scene;

	@Inject
	RaidMarks(TfaAssistPlugin plugin, Client client, TfaAssistConfig config)
	{
		super(plugin);
		this.client = client;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	boolean isEmpty()
	{
		return marks.isEmpty();
	}

	void clear()
	{
		scene = null;
		marks.clear();
	}

	void addMenuOption(MenuOpened event)
	{
		if (!client.isKeyPressed(KeyCode.KC_SHIFT)) return;
		WorldView world = client.getTopLevelWorldView();
		if (world == null || !TfaRaidScope.active(client, world)) return;
		for (MenuEntry entry : event.getMenuEntries())
		{
			if (entry.getType() != MenuAction.WALK || entry.getWorldViewId() != world.getId()) continue;
			Tile tile = world.getSelectedSceneTile();
			if (tile == null) return;
			if (world != scene)
			{
				clear();
				scene = world;
			}
			WorldPoint point = tile.getWorldLocation();
			boolean remove = marks.containsKey(point);
			String label = remove ? marks.get(point) : config.markText().toString();
			client.getMenu().createMenuEntry(-1)
				.setOption(config.language().text(remove ? "Clear TFA mark" : "Mark TFA tile"))
				.setTarget(config.language().text(label))
				.setType(MenuAction.RUNELITE)
				.onClick(clicked -> {
					if (scene != world || !config.manualMarks()) return;
					if (remove) marks.remove(point);
					else marks.put(point, label);
				});
			return;
		}
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.manualMarks() || marks.isEmpty() || scene != client.getTopLevelWorldView()) return null;
		Color color = config.markColor();
		Color fill = new Color(color.getRed(), color.getGreen(), color.getBlue(), config.markOpacity() * 255 / 100);
		Graphics2D draw = (Graphics2D) graphics.create();
		try
		{
			draw.setFont(draw.getFont().deriveFont(Font.BOLD, (float) config.markSize()));
			for (Map.Entry<WorldPoint, String> mark : marks.entrySet())
			{
				if (mark.getKey().getPlane() != scene.getPlane()) continue;
				LocalPoint point = LocalPoint.fromWorld(scene, mark.getKey());
				if (point == null) continue;
				Polygon tile = Perspective.getCanvasTilePoly(client, point);
				if (tile == null) continue;
				OverlayUtil.renderPolygon(draw, tile, color, fill, new BasicStroke(1f));
				if (config.markNames())
				{
					String name = config.language().text(mark.getValue());
					Point text = Perspective.getCanvasTextLocation(client, draw, point, name, 0);
					if (text != null) OverlayUtil.renderTextLocation(draw, text, name, color);
				}
			}
		}
		finally
		{
			draw.dispose();
		}
		return null;
	}
}
