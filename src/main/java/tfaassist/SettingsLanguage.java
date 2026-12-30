package tfaassist;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.AWTEvent;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.ActionListener;
import java.awt.event.HierarchyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.PluginPanel;

// RuneLite builds a fresh settings form from static annotations on each visit.
// Only the form with our own enum model is eligible. Keep the original controls and keys.
final class SettingsLanguage
{
	private static final Object ORIGINAL = new Object();
	private static final Object ORIGINAL_TIP = new Object();
	private final AWTEventListener visibility = event ->
	{
		HierarchyEvent change = (HierarchyEvent) event;
		if ((change.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0
			&& change.getComponent() instanceof JComboBox
			&& ((JComboBox<?>) change.getComponent()).getSelectedItem() instanceof UiLanguage)
		{
			// Finish building the form before Swing paints the new panel.
			SwingUtilities.invokeLater(this::refresh);
		}
	};
	private final ActionListener changed = event -> SwingUtilities.invokeLater(this::refresh);
	private Component canvas;
	private JComboBox<?> selector;
	private UiLanguage displayed;

	void start(Component canvas)
	{
		this.canvas = canvas;
		Toolkit.getDefaultToolkit().addAWTEventListener(visibility, AWTEvent.HIERARCHY_EVENT_MASK);
		SwingUtilities.invokeLater(this::refresh);
	}

	void stop()
	{
		Toolkit.getDefaultToolkit().removeAWTEventListener(visibility);
		detach();
		canvas = null;
	}

	private void detach()
	{
		if (selector != null)
		{
			selector.removeActionListener(changed);
			selector = null;
			displayed = null;
		}
	}

	private void refresh()
	{
		if (canvas == null || !canvas.isShowing()) return;
		if (selector == null || !selector.isShowing())
		{
			detach();
			Container root = SwingUtilities.getRootPane(canvas);
			if (root == null) return;
			selector = findSelector(root);
			if (selector == null) return;
			selector.addActionListener(changed);
		}
		UiLanguage language = (UiLanguage) selector.getSelectedItem();
		if (language == null || displayed == language) return;
		Container panel = SwingUtilities.getAncestorOfClass(PluginPanel.class, selector);
		if (panel != null)
		{
			apply(panel, language);
			displayed = language;
		}
	}

	private static JComboBox<?> findSelector(Container container)
	{
		for (Component child : container.getComponents())
		{
			if (!child.isShowing()) continue;
			if (child instanceof JComboBox)
			{
				JComboBox<?> combo = (JComboBox<?>) child;
				if (combo.getSelectedItem() instanceof UiLanguage) return combo;
			}
			else if (child instanceof Container)
			{
				JComboBox<?> found = findSelector((Container) child);
				if (found != null) return found;
			}
		}
		return null;
	}

	static void apply(Container panel, UiLanguage language)
	{
		translate(panel, language);
		panel.revalidate();
		panel.repaint();
	}

	private static void translate(Container container, UiLanguage language)
	{
		for (Component child : container.getComponents())
		{
			if (child instanceof JButton)
			{
				JButton button = (JButton) child;
				String key = (String) button.getClientProperty(ORIGINAL);
				if (key == null) key = button.getText();
				if ("Back".equals(key) || "Reset".equals(key))
				{
					button.putClientProperty(ORIGINAL, key);
					button.setText(language == UiLanguage.ENGLISH ? key
						: SettingsText.LABELS.get(key)[language == UiLanguage.PORTUGUESE ? 0 : 1]);
				}
			}
			else if (child instanceof JLabel)
			{
				JLabel label = (JLabel) child;
				String original = (String) label.getClientProperty(ORIGINAL);
				if (original == null) original = label.getText();
				if (original == null) continue;
				if (original.equals(TfaAssistConfig.CREDIT))
				{
					installCreditButton(label);
					continue;
				}
				String[] words = SettingsText.LABELS.get(original);
				if (words == null) continue;
				if (label.getClientProperty(ORIGINAL) == null)
				{
					label.putClientProperty(ORIGINAL, original);
					label.putClientProperty(ORIGINAL_TIP, label.getToolTipText());
				}
				int column = language == UiLanguage.PORTUGUESE ? 0 : 1;
				String title = language == UiLanguage.ENGLISH ? original : words[column];
				label.setText(title);
				String tip = (String) label.getClientProperty(ORIGINAL_TIP);
				if (language == UiLanguage.ENGLISH)
				{
					label.setToolTipText(tip);
				}
				else
				{
					String help = words.length == 4 ? words[column + 2] : title;
					label.setToolTipText(words.length == 4 ? "<html>" + title + ":<br>" + help + "</html>" : title);
				}
				for (Component control : label.getParent().getComponents())
				{
					if (control instanceof JCheckBox)
					{
						JComponent button = (JComponent) control;
						if (button.getClientProperty(ORIGINAL) == null)
						{
							button.putClientProperty(ORIGINAL, Boolean.TRUE);
							button.putClientProperty(ORIGINAL_TIP, button.getToolTipText());
						}
						button.setToolTipText(language == UiLanguage.ENGLISH
							? (String) button.getClientProperty(ORIGINAL_TIP) : label.getToolTipText());
					}
				}
			}
			else if (child instanceof JComboBox)
			{
				translateOptions((JComboBox<?>) child, language);
			}
			else if (child instanceof Container)
			{
				translate((Container) child, language);
			}
		}
	}

	private static void installCreditButton(JLabel label)
	{
		Container row = label.getParent();
		JButton link = PluginCredit.create();
		JPanel footer = new JPanel(new BorderLayout());
		footer.setOpaque(false);
		footer.setBorder(BorderFactory.createEmptyBorder(20, 0, 4, 0));
		footer.add(link, BorderLayout.CENTER);
		row.remove(label);
		row.add(footer, BorderLayout.CENTER);
	}

	private static <T> void translateOptions(JComboBox<T> box, UiLanguage language)
	{
		if (!(box.getSelectedItem() instanceof Enum) || box.getSelectedItem() instanceof UiLanguage) return;
		if (box.getClientProperty(ORIGINAL) == null)
		{
			box.putClientProperty(ORIGINAL, box.getRenderer());
		}
		@SuppressWarnings("unchecked")
		ListCellRenderer<? super T> renderer = (ListCellRenderer<? super T>) box.getClientProperty(ORIGINAL);
		if (renderer == null || language == UiLanguage.ENGLISH)
		{
			box.setRenderer(renderer);
			return;
		}
		box.setRenderer((list, value, index, selected, focus) -> {
			Component cell = renderer.getListCellRendererComponent(list, value, index, selected, focus);
			if (cell instanceof JLabel)
			{
				JLabel label = (JLabel) cell;
				String[] labels = label.getText() == null ? null : SettingsText.LABELS.get(label.getText());
				if (labels != null) label.setText(labels[language == UiLanguage.PORTUGUESE ? 0 : 1]);
			}
			return cell;
		});
	}
}
