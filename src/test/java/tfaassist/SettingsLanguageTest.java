package tfaassist;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SettingsLanguageTest
{
	@Test
	public void creditHasItsOwnClickTargetAboveReset() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			JPanel row = new JPanel(new BorderLayout());
			row.add(new JLabel(TfaAssistConfig.CREDIT), BorderLayout.WEST);
			SettingsLanguage.apply(row, UiLanguage.ENGLISH);
			SettingsLanguage.apply(row, UiLanguage.PORTUGUESE);
			row.setSize(270, row.getPreferredSize().height);
			row.doLayout();
			JPanel footer = (JPanel) row.getComponent(0);
			footer.doLayout();
			JButton link = (JButton) footer.getComponent(0);
			assertEquals(TfaAssistConfig.CREDIT, link.getText());
			assertEquals(1, link.getActionListeners().length);
			assertTrue(link.getToolTipText().contains(TfaAssistConfig.REPOSITORY));
			assertEquals(link, SwingUtilities.getDeepestComponentAt(row, 135, row.getHeight() / 2));
			assertEquals(footer, SwingUtilities.getDeepestComponentAt(row, 135, row.getHeight() - 1));
		});
	}

	@Test
	public void switchLanguageInPlaceAndRestoreEnglish() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			JPanel form = new JPanel(new BorderLayout());
			JLabel name = new JLabel("Manual tile labels");
			name.setToolTipText("Original help");
			JCheckBox option = new JCheckBox();
			option.setSelected(true);
			form.add(name, BorderLayout.WEST);
			form.add(option, BorderLayout.EAST);
			SettingsLanguage.apply(form, UiLanguage.PORTUGUESE);
			assertEquals("Marcar pisos \u00e0 m\u00e3o", name.getText());
			assertTrue(name.getToolTipText().contains("Use Shift e bot\u00e3o direito para marcar ou apagar. As marcas duram at\u00e9 a cena mudar."));
			SettingsLanguage.apply(form, UiLanguage.SPANISH);
			assertEquals("Marcar casillas a mano", name.getText());
			assertTrue(name.getToolTipText().contains("Usa Shift y clic derecho para marcar o borrar. Las marcas duran hasta cambiar de escena."));
			SettingsLanguage.apply(form, UiLanguage.ENGLISH);
			assertEquals("Manual tile labels", name.getText());
			assertEquals("Original help", name.getToolTipText());
			assertTrue(option.isSelected());
		});
	}
}
