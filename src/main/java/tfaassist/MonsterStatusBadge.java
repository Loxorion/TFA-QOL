package tfaassist;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.Skill;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;

/** A measured status block, shared by the overhead and screen-panel overlays. */
final class MonsterStatusBadge
{
	private static final Color DEFENCE = new Color(208, 230, 255);
	private static final Color DRAINED = new Color(100, 224, 156);
	private static final Color HEALTH = new Color(237, 244, 239);
	private static final Color INACTIVE = new Color(175, 185, 196);
	private static final Color CRITICAL = new Color(255, 113, 113);

	final MonsterVitals vitals;
	final String anchorLabel;
	final int width;
	final int height;

	private final TfaAssistConfig config;
	private final boolean compact;
	private final boolean showDefence;
	private final boolean showHealth;
	private final String defence;
	private final String health;
	private final Map<DefenceDrainTracker.Weapon, Integer> hits;
	private final Map<DefenceDrainTracker.Weapon, Integer> misses;
	private final Set<DefenceDrainTracker.Weapon> estimatedHits;
	private final Set<DefenceDrainTracker.Weapon> estimatedMisses;
	private final Font font;
	private final Font smallFont;
	private final FontMetrics metrics;
	private final FontMetrics smallMetrics;
	private final int padding;
	private final int iconSize;
	private final int iconWidth;
	private final int gap;
	private final int badgeWidth;
	private final int badgeHeight;
	private final int missHeight;

	MonsterStatusBadge(Graphics2D graphics, Client client, TfaAssistPlugin plugin, TfaAssistConfig config,
		MonsterVitals vitals, boolean compact)
	{
		this.config = config;
		this.vitals = vitals;
		this.compact = compact;
		boolean boss = DefenceDrainTracker.isRaidBoss(vitals.actor);
		TfaEncounterLabels encounter = TfaEncounterLabels.of(vitals.actor);
		defence = vitals.availableDefenceText();
		boolean hasDefence = !defence.isEmpty();
		showDefence = config.monsterVitals() && config.monsterDefence() && encounter.defence(config, boss) && hasDefence;
		showHealth = config.monsterVitals() && config.monsterHp() && encounter.hp(config, boss);
		health = showHealth ? (compact ? "" : config.language().text("HP ")) + vitals.healthText() : "";
		anchorLabel = (showDefence ? defence : "") + (showDefence && showHealth ? "  " : "") + health;
		boolean showSpecials = hasDefence && plugin.hasPartyRaiders() && encounter.specials(config, boss);
		hits = showSpecials && config.specialHits()
			? plugin.defenceDrains().successfulHits(vitals.defenceTarget) : Collections.emptyMap();
		misses = showSpecials && config.specialMisses()
			? plugin.defenceDrains().recentMisses(vitals.defenceTarget, client.getGameCycle()) : Collections.emptyMap();
		// Filter only the fresh display maps. Keep all actual drains in the tracker.
		if (vitals.actor.getId() == NpcID.TFA_MOIA)
		{
			hideHammers(hits);
			hideHammers(misses);
		}
		estimatedHits = hits.isEmpty() ? Collections.emptySet() : plugin.defenceDrains().estimatedSpecials(vitals.defenceTarget, false, client.getGameCycle());
		estimatedMisses = misses.isEmpty() ? Collections.emptySet() : plugin.defenceDrains().estimatedSpecials(vitals.defenceTarget, true, client.getGameCycle());
		font = graphics.getFont();
		smallFont = font.deriveFont(Math.max(9f, font.getSize2D() * 0.8f));
		metrics = graphics.getFontMetrics(font);
		smallMetrics = graphics.getFontMetrics(smallFont);

		padding = compact ? 2 : 4;
		iconSize = Math.max(compact ? 8 : 14, font.getSize());
		iconWidth = iconSize + (compact ? 2 : 3);
		gap = showDefence && showHealth ? 7 : 0;
		boolean showBadge = showDefence || showHealth;
		badgeWidth = showBadge ? 2 * padding + (showDefence ? iconWidth + metrics.stringWidth(defence) : 0)
			+ gap + (showHealth ? iconWidth + metrics.stringWidth(health) : 0) : 0;
		badgeHeight = showBadge ? Math.max(iconSize, metrics.getHeight()) + 2 * padding : 0;
		missHeight = misses.isEmpty() ? 0 : specRowHeight() + 2;
		int hitHeight = hits.isEmpty() ? 0 : specRowHeight() + 2;
		int statsWidth = Math.max(badgeWidth, Math.max(specRowWidth(hits, false), specRowWidth(misses, true)));
		width = statsWidth;
		height = missHeight + badgeHeight + hitHeight;
	}

	void draw(Graphics2D graphics, SkillIconManager icons, ItemManager items, boolean separateBackgrounds)
	{
		int center = width / 2;
		int y = 0;
		graphics.setFont(smallFont);
		drawSpecs(graphics, misses, items, center, y, true, separateBackgrounds);
		y += missHeight;
		graphics.setFont(font);
		if (badgeHeight > 0)
		{
			drawVitals(graphics, icons, center, y, separateBackgrounds);
		}
		graphics.setFont(smallFont);
		drawSpecs(graphics, hits, items, center, y + badgeHeight + 2, false, separateBackgrounds);
		graphics.setFont(font);
	}

	private void drawVitals(Graphics2D graphics, SkillIconManager icons, int center, int y, boolean background)
	{
		int x = center - badgeWidth / 2;
		int radius = compact ? 5 : 7;
		if (background)
		{
			graphics.setColor(TfaAssistConfig.badgeBackground(config));
			graphics.fillRoundRect(x, y, badgeWidth, badgeHeight, radius, radius);
		}
		int iconY = y + (badgeHeight - iconSize) / 2;
		int baseline = y + (badgeHeight - metrics.getHeight()) / 2 + metrics.getAscent();
		int cursor = x + padding;
		if (showDefence)
		{
			drawIcon(graphics, icons.getSkillImage(Skill.DEFENCE, true), cursor, iconY, iconSize);
			cursor += iconWidth;
			graphics.setColor(vitals.currentDefence >= 0 && vitals.currentDefence == vitals.minimumDefence ? DRAINED : DEFENCE);
			graphics.drawString(defence, cursor, baseline);
			cursor += metrics.stringWidth(defence) + gap;
		}
		if (showHealth)
		{
			drawIcon(graphics, icons.getSkillImage(Skill.HITPOINTS, true), cursor, iconY, iconSize);
			cursor += iconWidth;
			graphics.setColor(vitals.healthPercent <= 10 ? CRITICAL : HEALTH);
			graphics.drawString(health, cursor, baseline);
		}
	}

	private int specRowHeight()
	{
		return Math.max(smallMetrics.getHeight(), config.specialIconSize()) + 4;
	}

	private static void hideHammers(Map<DefenceDrainTracker.Weapon, Integer> counts)
	{
		if (!counts.isEmpty())
		{
			counts.remove(DefenceDrainTracker.Weapon.HAMMER);
			counts.remove(DefenceDrainTracker.Weapon.MAUL);
		}
	}

	private int specRowWidth(Map<DefenceDrainTracker.Weapon, Integer> counts, boolean miss)
	{
		if (counts.isEmpty())
		{
			return 0;
		}
		int rowWidth = 0;
		for (Map.Entry<DefenceDrainTracker.Weapon, Integer> entry : counts.entrySet())
		{
			rowWidth += specWidth(entry, miss) + 3;
		}
		return rowWidth - 3;
	}

	private int specWidth(Map.Entry<DefenceDrainTracker.Weapon, Integer> entry, boolean miss)
	{
		return 10 + config.specialIconSize() + smallMetrics.stringWidth(specText(entry.getKey(), entry.getValue(), miss));
	}

	private void drawSpecs(Graphics2D graphics, Map<DefenceDrainTracker.Weapon, Integer> counts, ItemManager items,
		int center, int y, boolean miss, boolean background)
	{
		if (counts.isEmpty())
		{
			return;
		}
		int icon = config.specialIconSize();
		int rowWidth = specRowWidth(counts, miss);
		int rowHeight = specRowHeight();
		int x = center - rowWidth / 2;
		int baseline = y + (rowHeight - smallMetrics.getHeight()) / 2 + smallMetrics.getAscent();
		for (Map.Entry<DefenceDrainTracker.Weapon, Integer> entry : counts.entrySet())
		{
			int cell = specWidth(entry, miss);
			Color accent = miss ? CRITICAL : entry.getValue() > 0 ? DRAINED : INACTIVE;
			if (background)
			{
				graphics.setColor(TfaAssistConfig.badgeBackground(config));
				graphics.fillRoundRect(x, y, cell, rowHeight, 6, 6);
			}
			graphics.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 36));
			graphics.fillRoundRect(x, y, cell, rowHeight, 6, 6);
			drawIcon(graphics, items.getImage(entry.getKey().special.getItemID()[0]), x + 4, y + (rowHeight - icon) / 2, icon);
			graphics.setColor(accent);
			graphics.drawString(specText(entry.getKey(), entry.getValue(), miss), x + icon + 6, baseline);
			x += cell + 3;
		}
	}

	private static void drawIcon(Graphics2D graphics, BufferedImage icon, int x, int y, int size)
	{
		if (icon != null)
		{
			graphics.drawImage(icon, x, y, size, size, null);
		}
	}

	private String specText(DefenceDrainTracker.Weapon weapon, int count, boolean miss)
	{
		String label = miss ? config.language().text(count > 1 ? "MISS x" + count : "MISS") : "x" + count;
		return (miss ? estimatedMisses : estimatedHits).contains(weapon) ? "~" + label : label;
	}
}
