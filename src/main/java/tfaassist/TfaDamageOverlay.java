package tfaassist;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;

final class TfaDamageOverlay extends Overlay
{
	private final TfaAssistPlugin plugin;
	private final TfaAssistConfig config;

	@Inject
	TfaDamageOverlay(TfaAssistPlugin plugin, TfaAssistConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_RIGHT);
		setPriority(OverlayPriority.LOW);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setMovable(true);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!plugin.inTfa())
		{
			return null;
		}
		TfaDamageTracker tracker = plugin.damageTracker();
		if (TfaAssistConfig.sidebarOnly(config) || !config.raidDamage() || !tracker.visible())
		{
			return null;
		}
		Graphics2D draw = (Graphics2D) graphics.create();
		try
		{
			double scale = TfaAssistConfig.scale(config.damageOverlayScale());
			draw.scale(scale, scale);
			draw.setFont(draw.getFont().deriveFont(Font.BOLD, (float) config.damageFontSize()));
			FontMetrics metrics = draw.getFontMetrics();
			List<Map.Entry<String, Integer>> rows = tracker.rows();
			List<String> values = new ArrayList<>();
			int nameWidth = 0;
			String heading = config.language().text("Party damage  ") + tracker.summary(rows);
			int valueWidth = Math.max(0, metrics.stringWidth(heading) - 12);
			for (Map.Entry<String, Integer> row : rows)
			{
				int amount = row.getValue();
				String value = amount < 0 ? "--" : String.format(Locale.US, "%,d", amount);
				values.add(value);
				nameWidth = Math.max(nameWidth, metrics.stringWidth(row.getKey()));
				valueWidth = Math.max(valueWidth, metrics.stringWidth(value));
			}
			int width = nameWidth + valueWidth + 24;
			int height = (rows.size() + 1) * (metrics.getHeight() + 2) + 10;
			int y = metrics.getAscent() + 5;
			text(draw, heading, width - 6 - metrics.stringWidth(heading), y, new Color(255, 220, 146));
			for (int i = 0; i < rows.size(); i++)
			{
				y += metrics.getHeight() + 2;
				text(draw, rows.get(i).getKey(), 6, y, Color.WHITE);
				text(draw, values.get(i), width - 6 - metrics.stringWidth(values.get(i)), y, Color.WHITE);
			}
			return new Dimension((int) Math.ceil(width * scale), (int) Math.ceil(height * scale));
		}
		finally
		{
			draw.dispose();
		}
	}

	private static void text(Graphics2D draw, String value, int x, int y, Color color)
	{
		draw.setColor(Color.BLACK);
		draw.drawString(value, x + 1, y + 1);
		draw.drawString(value, x - 1, y + 1);
		draw.setColor(color);
		draw.drawString(value, x, y);
	}
}
