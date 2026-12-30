package tfaassist;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Point;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;

abstract class MonsterStatusPanel extends Overlay
{
	private final Client client;
	private final TfaAssistPlugin plugin;
	private final TfaAssistConfig config;
	private final SkillIconManager icons;
	private final ItemManager items;
	private final boolean bosses;

	MonsterStatusPanel(Client client, TfaAssistPlugin plugin, TfaAssistConfig config, SkillIconManager icons, ItemManager items, boolean bosses)
	{
		super(plugin);
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		this.icons = icons;
		this.items = items;
		this.bosses = bosses;
		setPosition(bosses ? OverlayPosition.TOP_LEFT : OverlayPosition.TOP_RIGHT);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(bosses ? OverlayPriority.HIGH : OverlayPriority.LOW);
		setMovable(true);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!plugin.inTfa())
		{
			return null;
		}
		if (TfaAssistConfig.sidebarOnly(config) || !(bosses ? TfaAssistConfig.screenBoss(config) : TfaAssistConfig.screenMinion(config)) || client.getGameState() != GameState.LOGGED_IN)
		{
			return null;
		}

		Graphics2D draw = (Graphics2D) graphics.create();
		try
		{
			Font titleFont = draw.getFont().deriveFont(Font.BOLD, (float) config.monsterVitalsFontSize());
			draw.setFont(titleFont);
			draw.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			FontMetrics metrics = draw.getFontMetrics();

			List<MonsterStatusBadge> badges = new ArrayList<>();
			int width = 0;
			for (MonsterVitals vitals : plugin.monsterVitals())
			{
				if (DefenceDrainTracker.isRaidBoss(vitals.actor) != bosses || !TfaAssistConfig.statusPanel(config, vitals.actor))
				{
					continue;
				}
				boolean compact = !bosses && MonsterVitals.compactLabel(vitals.actor);
				draw.setFont(compact ? titleFont.deriveFont(Math.max(8f, titleFont.getSize2D() * config.compactScale() / 100f)) : titleFont);
				MonsterStatusBadge badge = new MonsterStatusBadge(draw, client, plugin, config, vitals, compact);
				if (badge.height == 0)
				{
					continue;
				}
				badges.add(badge);
				width = Math.max(width, Math.max(metrics.stringWidth(bossName(vitals.actor)), badge.width));
			}
			if (badges.isEmpty())
			{
				return null;
			}

			double scale = TfaAssistConfig.scale(bosses ? config.bossPanelScale() : config.minionPanelScale());
			draw.scale(scale, scale);
			int panelWidth = width + 12;
			int maxColumnHeight = Math.max(120, (int) (client.getViewportHeight() / scale) - 32);
			int height = 0;
			int x = 0;
			int y = 0;
			Point mouse = bosses ? client.getMouseCanvasPosition() : null;
			double mouseX = mouse == null ? -1 : (mouse.getX() - getBounds().x) / scale;
			double mouseY = mouse == null ? -1 : (mouse.getY() - getBounds().y) / scale;
			for (MonsterStatusBadge badge : badges)
			{
				String name = bossName(badge.vitals.actor);
				int titleHeight = name.isEmpty() ? 0 : metrics.getHeight();
				int rowHeight = titleHeight + badge.height + 10;
				if (y > 0 && y + rowHeight > maxColumnHeight)
				{
					x += panelWidth + 3;
					y = 0;
				}
				draw.setFont(titleFont);
				draw.setColor(TfaAssistConfig.badgeBackground(config));
				draw.fillRoundRect(x, y, panelWidth, rowHeight, 8, 8);
				if (mouseX >= x && mouseX < x + panelWidth && mouseY >= y && mouseY < y + rowHeight)
				{
					plugin.showDefenceTooltip(badge.vitals);
				}
				if (!name.isEmpty())
				{
					int titleX = x + (panelWidth - metrics.stringWidth(name)) / 2;
					draw.setColor(new Color(255, 220, 150));
					draw.drawString(name, titleX, y + 4 + metrics.getAscent());
				}
				Graphics2D row = (Graphics2D) draw.create();
				try
				{
					row.translate(x + (panelWidth - badge.width) / 2, y + 6 + titleHeight);
					badge.draw(row, icons, items, false);
				}
				finally
				{
					row.dispose();
				}
				y += rowHeight + 2;
				height = Math.max(height, y);
			}
			return new Dimension((int) Math.ceil((x + panelWidth) * scale), (int) Math.ceil(height * scale));
		}
		finally
		{
			draw.dispose();
		}
	}

	private String bossName(NPC npc)
	{
		if (npc.getId() == NpcID.TFA_OCELLUS_P3_BOMBPORTAL_BUFF)
		{
			return "";
		}
		String name = TfaDamageTracker.displayName(npc.getName());
		return name.isEmpty() ? config.language().text("Boss") : name;
	}
}
