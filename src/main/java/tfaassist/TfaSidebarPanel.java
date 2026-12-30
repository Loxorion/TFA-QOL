package tfaassist;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.SwingConstants;
import javax.swing.BorderFactory;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

final class TfaSidebarPanel extends PluginPanel
{
	private final Client client;
	private final TfaAssistPlugin plugin;
	private final TfaAssistConfig config;
	private final SkillIconManager icons;
	private final ItemManager items;
	private static final Color CARD = new Color(45, 48, 52);
	private static final Color CARD_EDGE = new Color(61, 65, 70);
	private static final Color TEXT = new Color(235, 239, 243);
	private static final Color MUTED = new Color(176, 185, 195);
	private static final Color GOLD = new Color(235, 188, 105);
	private static final Color TEAL = new Color(86, 192, 174);
	private final JPanel encounter = new JPanel();
	private volatile boolean active;
	private List<Line> displayed = java.util.Collections.emptyList();
	private double displayedScale;
	private UiLanguage language;

	@Inject
	TfaSidebarPanel(Client client, TfaAssistPlugin plugin, TfaAssistConfig config, SkillIconManager icons, ItemManager items)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		this.icons = icons;
		this.items = items;
		setLayout(new BorderLayout());
		encounter.setLayout(new BoxLayout(encounter, BoxLayout.Y_AXIS));
		encounter.setOpaque(false);
		add(encounter, BorderLayout.NORTH);
		add(PluginCredit.create(), BorderLayout.SOUTH);
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setBorder(new EmptyBorder(10, 6, 10, 6));
		applyRows(java.util.Collections.singletonList(new Line("Enter the Fractured Archive.", null, false)), 1.0);
	}

	@Override
	public void onActivate()
	{
		active = true;
		plugin.refreshSidebar();
	}

	@Override
	public void onDeactivate()
	{
		active = false;
	}

	void refresh()
	{
		if (!active)
		{
			return;
		}
		double scale = TfaAssistConfig.scale(config.sidebarScale());
		List<Line> rows = new ArrayList<>();
		if (plugin.inTfa() && client.getGameState() == GameState.LOGGED_IN)
		{
			readEncounter(rows, scale);
		}
		if (rows.isEmpty())
		{
			rows.add(new Line("Enter the Fractured Archive.", null, false));
		}
		SwingUtilities.invokeLater(() ->
		{
			if (active)
			{
				applyRows(rows, scale);
			}
		});
	}

	private void readEncounter(List<Line> rows, double scale)
	{
		if (config.raidDamage() && plugin.damageTracker().visible())
		{
			List<Map.Entry<String, Integer>> damageRows = plugin.damageTracker().rows();
			heading(rows, "Party damage  " + plugin.damageTracker().summary(damageRows));
			int highest = damageRows.stream().mapToInt(Map.Entry::getValue).max().orElse(0);
			for (Map.Entry<String, Integer> entry : damageRows)
			{
				int damage = entry.getValue();
				String amount = damage < 0 ? "--" : String.format(java.util.Locale.US, "%,d", damage);
				rows.add(Line.damage(entry.getKey(), amount, highest > 0 ? Math.max(0, damage) * 100 / highest : 0));
			}
		}
		readMonsters(rows, scale);
		if (config.doorLabels() && !plugin.doors().isEmpty())
		{
			heading(rows, "Raid doors");
			for (TfaDoorLabels door : plugin.doors())
			{
				rows.add(new Line(door.name, null, false));
			}
		}
		if (config.manualMarks())
		{
			heading(rows, "Manual tile labels");
			rows.add(new Line("Label: " + config.language().text(config.markText().toString()), null, false));
			rows.add(new Line("Shift + right-click a tile", null, false));
			rows.add(new Line("to mark or clear it.", null, false));
		}
	}

	private void readMonsters(List<Line> rows, double scale)
	{
		Graphics2D measure = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
		try
		{
			boolean bossHeading = false;
			for (MonsterVitals vitals : plugin.monsterVitals())
			{
				if (!DefenceDrainTracker.isRaidBoss(vitals.actor))
				{
					continue;
				}
				measure.setFont(FontManager.getDefaultBoldFont().deriveFont(Math.max(8f, config.monsterVitalsFontSize())));
				MonsterStatusBadge badge = new MonsterStatusBadge(measure, client, plugin, config, vitals, false);
				if (badge.height == 0)
				{
					continue;
				}
				if (!bossHeading)
				{
					heading(rows, "Bosses");
					bossHeading = true;
				}
				String name = TfaDamageTracker.displayName(vitals.actor.getName());
				double imageScale = Math.min(scale, 185.0 / Math.max(1, badge.width));
				BufferedImage image = new BufferedImage(Math.max(1, (int) Math.ceil(badge.width * imageScale)),
					Math.max(1, (int) Math.ceil(badge.height * imageScale)), BufferedImage.TYPE_INT_ARGB);
				Graphics2D draw = image.createGraphics();
				try
				{
					draw.scale(imageScale, imageScale);
					badge.draw(draw, icons, items, false);
				}
				finally
				{
					draw.dispose();
				}
				rows.add(Line.monster(name, image, vitals.defenceTooltip()));
			}
		}
		finally
		{
			measure.dispose();
		}
	}

	private void applyRows(List<Line> rows, double scale)
	{
		UiLanguage next = config.language();
		if (language == next && displayedScale == scale && displayed.equals(rows))
		{
			return;
		}
		language = next;
		displayed = rows;
		displayedScale = scale;
		JScrollBar scroll = getScrollPane().getVerticalScrollBar();
		int scrollPosition = scroll.getValue();
		encounter.removeAll();
		Font normal = FontManager.getDefaultFont().deriveFont((float) (13 * scale));
		Font bold = FontManager.getDefaultBoldFont().deriveFont((float) (13 * scale));
		Font title = FontManager.getDefaultBoldFont().deriveFont((float) (14 * scale));

		JPanel card = null;
		for (Line row : rows)
		{
			if (row.kind == Kind.HEADING || card == null)
			{
				card = new JPanel();
				card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
				card.setBackground(CARD);
				card.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(CARD_EDGE), new EmptyBorder(9, 9, 8, 9)));
				card.setAlignmentX(LEFT_ALIGNMENT);
				encounter.add(card);
				encounter.add(Box.createVerticalStrut(8));
			}
			JComponent component;
			switch (row.kind)
			{
				case HEADING:
					component = label(language.text(row.text), title, GOLD);
					break;
				case DAMAGE:
					component = damageRow(row, normal, bold);
					break;
				case MONSTER:
					JPanel monster = new JPanel();
					monster.setOpaque(false);
					monster.setLayout(new BoxLayout(monster, BoxLayout.Y_AXIS));
					if (!row.value.isEmpty())
					{
						monster.setToolTipText("<html>" + language.tooltip(row.value) + "</html>");
					}
					if (!row.text.isEmpty())
					{
						monster.add(label(row.text, bold, TEXT));
						monster.add(Box.createVerticalStrut(3));
					}
					JLabel badge = new JLabel(new ImageIcon(row.icon));
					badge.setAlignmentX(LEFT_ALIGNMENT);
					monster.add(badge);
					component = monster;
					break;
				default:
					component = label(language.text(row.text), normal, MUTED);
					break;
			}
			component.setAlignmentX(LEFT_ALIGNMENT);
			card.add(component);
			card.add(Box.createVerticalStrut(row.kind == Kind.HEADING || row.kind == Kind.MONSTER ? 7 : 4));
		}
		for (Component component : encounter.getComponents())
		{
			if (component instanceof JPanel)
			{
				component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
			}
		}
		revalidate();
		repaint();
		SwingUtilities.invokeLater(() -> scroll.setValue(scrollPosition));
	}

	private static JLabel label(String text, Font font, Color color)
	{
		JLabel label = new JLabel(text);
		label.setFont(font);
		label.setForeground(color);
		label.setAlignmentX(LEFT_ALIGNMENT);
		return label;
	}

	private static JPanel damageRow(Line row, Font normal, Font bold)
	{
		JPanel result = new JPanel();
		result.setLayout(new BoxLayout(result, BoxLayout.Y_AXIS));
		result.setOpaque(false);
		JPanel numbers = new JPanel(new BorderLayout(6, 0));
		numbers.setOpaque(false);
		numbers.add(label(row.text, normal, TEXT), BorderLayout.CENTER);
		JLabel value = label(row.value, bold, TEXT);
		value.setHorizontalAlignment(SwingConstants.RIGHT);
		numbers.add(value, BorderLayout.EAST);
		numbers.setAlignmentX(LEFT_ALIGNMENT);
		result.add(numbers);
		result.add(Box.createVerticalStrut(4));
		JPanel track = new JPanel(new BorderLayout());
		track.setBackground(new Color(30, 33, 36));
		track.setAlignmentX(LEFT_ALIGNMENT);
		track.setPreferredSize(new Dimension(160, 4));
		track.setMaximumSize(new Dimension(Integer.MAX_VALUE, 4));
		JProgressBar progress = new JProgressBar(0, 100);
		progress.setBorderPainted(false);
		progress.setBackground(track.getBackground());
		progress.setForeground(TEAL);
		progress.setValue(row.percent);
		track.add(progress);
		result.add(track);
		return result;
	}

	private static void heading(List<Line> rows, String label)
	{
		rows.add(new Line(label, null, true));
	}

	private enum Kind
	{
		HEADING, TEXT, MONSTER, DAMAGE
	}

	private static final class Line
	{
		final String text;
		final BufferedImage icon;
		final Kind kind;
		final String value;
		final int percent;
		final int iconHash;

		Line(String text, BufferedImage icon, boolean heading)
		{
			this(text, icon, heading ? Kind.HEADING : Kind.TEXT, "", 0);
		}

		private Line(String text, BufferedImage icon, Kind kind, String value, int percent)
		{
			this.text = text;
			this.icon = icon;
			this.kind = kind;
			this.value = value;
			this.percent = percent;
			this.iconHash = icon == null ? 0 : Arrays.hashCode(icon.getRGB(0, 0, icon.getWidth(), icon.getHeight(), null, 0, icon.getWidth()));
		}

		static Line monster(String name, BufferedImage icon, String tooltip)
		{
			return new Line(name, icon, Kind.MONSTER, tooltip, 0);
		}

		static Line damage(String player, String amount, int percent)
		{
			return new Line(player, null, Kind.DAMAGE, amount, percent);
		}

		@Override
		public boolean equals(Object other)
		{
			if (!(other instanceof Line))
			{
				return false;
			}
			Line row = (Line) other;
			return kind == row.kind && text.equals(row.text) && value.equals(row.value)
				&& percent == row.percent && iconHash == row.iconHash;
		}

		@Override
		public int hashCode()
		{
			return Objects.hash(kind, text, value, percent, iconHash);
		}
	}
}
