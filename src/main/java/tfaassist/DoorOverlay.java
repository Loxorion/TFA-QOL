package tfaassist;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Font;
import javax.inject.Inject;
import net.runelite.api.Point;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

final class DoorOverlay extends Overlay
{
	private final TfaAssistPlugin plugin;
	private final TfaAssistConfig config;

	@Inject
	DoorOverlay(TfaAssistPlugin plugin, TfaAssistConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (plugin.doors().isEmpty() || TfaAssistConfig.sidebarOnly(config)) return null;
		Font original = graphics.getFont();
		try
		{
			graphics.setFont(original.deriveFont((float) (original.getSize2D() * TfaAssistConfig.scale(config.doorOverlayScale()))));
			for (TfaDoorLabels door : plugin.doors())
			{
				Point pos = door.object.getCanvasTextLocation(graphics, door.name, 140);
				if (pos != null)
				{
					OverlayUtil.renderTextLocation(graphics, pos, door.name, new Color(255, 220, 146));
				}
			}
		}
		finally
		{
			graphics.setFont(original);
		}
		return null;
	}
}
