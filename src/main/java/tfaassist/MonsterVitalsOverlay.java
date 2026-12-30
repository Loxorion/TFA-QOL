package tfaassist;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.MenuEntry;
import net.runelite.api.NPC;
import net.runelite.api.Point;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

final class MonsterVitalsOverlay extends Overlay
{
	private final Client client;
	private final TfaAssistPlugin plugin;
	private final TfaAssistConfig config;
	private final SkillIconManager icons;
	private final ItemManager items;

	@Inject
	MonsterVitalsOverlay(Client client, TfaAssistPlugin plugin, TfaAssistConfig config, SkillIconManager icons, ItemManager items)
	{
		super(plugin);
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		this.icons = icons;
		this.items = items;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!plugin.inTfa())
		{
			return null;
		}
		if (!TfaAssistConfig.monsterLabels(config) || client.getGameState() != GameState.LOGGED_IN)
		{
			return null;
		}
		if (TfaAssistConfig.sidebarOnly(config))
		{
			hoverNpc();
			return null;
		}
		Graphics2D draw = (Graphics2D) graphics.create();
		try
		{
			int size = Math.max(10, Math.min(24, config.monsterVitalsFontSize()));
			Font font = draw.getFont().deriveFont(Font.BOLD, (float) size);
			double scale = TfaAssistConfig.scale(config.monsterHeadScale());
			draw.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			Rectangle viewport = TfaOverheadLayout.viewport(client);
			Rectangle bossBar = TfaOverheadLayout.bossBar(client);
			Rectangle damage = plugin.damageOverlayBounds();
			List<Rectangle> obstacles = new ArrayList<>();
			if (bossBar != null)
			{
				obstacles.add(bossBar);
			}
			if (damage != null)
			{
				obstacles.add(damage);
			}
			boolean hovered = false;
			for (MonsterVitals vitals : plugin.monsterVitals())
			{
				if (TfaAssistConfig.statusPanel(config, vitals.actor))
				{
					continue;
				}
				boolean compact = MonsterVitals.compactLabel(vitals.actor);
				draw.setFont(compact ? font.deriveFont(Math.max(8f, size * config.compactScale() / 100f)) : font);
				MonsterStatusBadge badge = new MonsterStatusBadge(draw, client, plugin, config, vitals, compact);
				if (badge.height > 0)
				{
					hovered |= drawBadge(draw, badge, compact, viewport, obstacles, scale);
				}
			}
			if (!hovered)
			{
				hoverNpc();
			}
		}
		finally
		{
			draw.dispose();
		}
		return null;
	}

	private void hoverNpc()
	{
		if (client.isMenuOpen() || plugin.monsterVitals().isEmpty() || !TfaAssistConfig.trackDefence(config)
			|| plugin.overBossPanel())
		{
			return;
		}
		MenuEntry[] entries = client.getMenu().getMenuEntries();
		for (int i = entries.length - 1; i >= 0; i--)
		{
			NPC target = entries[i].getNpc();
			if (target != null)
			{
				for (MonsterVitals vitals : plugin.monsterVitals())
				{
					if (target == vitals.actor || target == vitals.defenceTarget)
					{
						plugin.showDefenceTooltip(vitals);
						return;
					}
				}
				return;
			}
		}
	}

	private boolean drawBadge(Graphics2D graphics, MonsterStatusBadge badge, boolean compact, Rectangle viewport, List<Rectangle> obstacles, double scale)
	{
		NPC npc = badge.vitals.actor;
		String label = badge.anchorLabel;
		Point anchor = npc.getCanvasTextLocation(graphics, label, npc.getLogicalHeight() + labelOffset(compact, config));
		if (anchor == null)
		{
			anchor = npc.getCanvasTextLocation(graphics, label, npc.getLogicalHeight());
		}
		if (anchor == null)
		{
			anchor = npc.getCanvasTextLocation(graphics, label, 0);
		}
		if (anchor == null)
		{
			return false;
		}
		int width = (int) Math.ceil(badge.width * scale);
		int height = (int) Math.ceil(badge.height * scale);
		int center = anchor.getX() + graphics.getFontMetrics().stringWidth(label) / 2;
		int padding = nativeIconPadding(npc);
		List<Rectangle> blocked = new ArrayList<>(obstacles);
		if (padding > 0)
		{
			blocked.add(new Rectangle(center - 27, anchor.getY() - padding, 54, padding + 8));
		}
		Rectangle place = TfaOverheadLayout.placeAvoiding(viewport, blocked,
			new Rectangle(center - width / 2, anchor.getY() - height - padding - 2, width, height));
		Graphics2D draw = (Graphics2D) graphics.create();
		try
		{
			draw.translate(place.x, place.y);
			draw.scale(scale, scale);
			badge.draw(draw, icons, items, true);
		}
		finally
		{
			draw.dispose();
		}
		Point mouse = client.getMouseCanvasPosition();
		if (mouse != null && place.contains(mouse.getX(), mouse.getY()))
		{
			plugin.showDefenceTooltip(badge.vitals);
			return true;
		}
		return false;
	}

	static int nativeIconPadding(NPC npc)
	{
		int icons = 0;
		short[] sprites = npc.getOverheadSpriteIds();
		if (sprites != null)
		{
			for (short sprite : sprites)
			{
				if (sprite >= 0)
				{
					icons++;
				}
			}
		}
		if (npc.getId() == NpcID.TFA_OCELLUS_P1 || npc.getId() == NpcID.TFA_OCELLUS_P3)
		{
			icons = Math.max(1, icons);
		}
		return icons == 0 ? 0 : 30 * icons + 10;
	}

	static int labelOffset(boolean compact, TfaAssistConfig config)
	{
		return compact ? Math.round(config.overheadOffset() * 0.625f) : config.overheadOffset();
	}
}
