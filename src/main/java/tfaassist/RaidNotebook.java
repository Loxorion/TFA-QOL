package tfaassist;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.ColorScheme;

// A private notebook. Selecting a page never reads game state or changes an overlay.
final class RaidNotebook extends JPanel
{
	enum Page
	{
		MIRROR("Mirror skip"),
		GUARDIAN("Archive Guardian"),
		BORK("Bork"),
		MOIA("Moia"),
		OCELLUS_ONE("Ocellus P1"),
		OCELLUS_TWO("Ocellus P2"),
		OCELLUS_THREE("Ocellus P3"),
		OCELLUS_FOUR("Ocellus P4"),
		TEAM("Team roles");

		final String label;

		Page(String label)
		{
			this.label = label;
		}

		String key()
		{
			return "notes_" + name().toLowerCase(Locale.ROOT);
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	private final ConfigManager manager;
	private final JTextArea text = new JTextArea(8, 12);
	private final JLabel status = new JLabel("Personal notes");
	private final JComboBox<Page> pages = new JComboBox<>(Page.values());
	private Page current;
	private UiLanguage language = UiLanguage.ENGLISH;
	private String message = "Personal notes";

	void setLanguage(UiLanguage next)
	{
		language = next;
		status.setText(language.text(message));
		pages.repaint();
	}
	private final Timer saveTimer = new Timer(600, event -> save());
	private boolean loading;
	private boolean dirty;

	RaidNotebook(ConfigManager manager)
	{
		super(new BorderLayout(0, 8));
		this.manager = manager;
		setBorder(BorderFactory.createEmptyBorder(9, 6, 9, 6));
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		pages.setRenderer(new javax.swing.DefaultListCellRenderer()
		{
			@Override
			public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
				int index, boolean selected, boolean focus)
			{
				return super.getListCellRendererComponent(list, language.text(String.valueOf(value)), index, selected, focus);
			}
		});
		add(pages, BorderLayout.NORTH);
		text.setLineWrap(true);
		text.setWrapStyleWord(true);
		text.setBackground(new Color(40, 43, 48));
		text.setForeground(new Color(235, 239, 243));
		text.setCaretColor(Color.WHITE);
		text.setBorder(BorderFactory.createEmptyBorder(8, 7, 8, 7));
		JScrollPane scroll = new JScrollPane(text);
		scroll.setPreferredSize(new Dimension(160, 190));
		add(scroll, BorderLayout.CENTER);
		status.setForeground(new Color(92, 205, 186));
		add(status, BorderLayout.SOUTH);
		saveTimer.setRepeats(false);
		text.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent event)
			{
				changed();
			}

			@Override
			public void removeUpdate(DocumentEvent event)
			{
				changed();
			}

			@Override
			public void changedUpdate(DocumentEvent event)
			{
				changed();
			}
		});
		pages.addActionListener(e -> select((Page) pages.getSelectedItem()));
		select(Page.MIRROR);
	}

	private void changed()
	{
		if (loading) return;
		dirty = true;
		message = "Editing...";
		status.setText(language.text(message));
		saveTimer.restart();
	}

	void select(Page next)
	{
		save();
		current = next;
		loading = true;
		text.setText(manager.getConfiguration("tfaqol", current.key()));
		text.setCaretPosition(0);
		loading = false;
		message = "Personal notes";
		status.setText(language.text(message));
	}

	void save()
	{
		if (!dirty) return;
		saveTimer.stop();
		manager.setConfiguration("tfaqol", current.key(), text.getText());
		dirty = false;
		message = "Saved";
		status.setText(language.text(message));
	}
}
