package tfaassist;

import java.util.HashSet;
import java.util.Set;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import net.runelite.client.config.ConfigManager;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RaidNotebookTest
{
	@Test
	public void manualEditsSaveToTheirOwnPageBeforeSwitch() throws Exception
	{
		ConfigManager manager = mock(ConfigManager.class);
		when(manager.getConfiguration("tfaqol", RaidNotebook.Page.BORK.key())).thenReturn("Team A");
		SwingUtilities.invokeAndWait(() -> {
			RaidNotebook notebook = new RaidNotebook(manager);
			JScrollPane scroll = (JScrollPane) ((java.awt.BorderLayout) notebook.getLayout())
				.getLayoutComponent(java.awt.BorderLayout.CENTER);
			JTextArea edit = (JTextArea) scroll.getViewport().getView();
			edit.setText("West group");
			notebook.select(RaidNotebook.Page.BORK);
			assertEquals("Team A", edit.getText());
			verify(manager).setConfiguration("tfaqol", RaidNotebook.Page.MIRROR.key(), "West group");
			edit.setText("Team B");
			notebook.save();
			verify(manager).setConfiguration("tfaqol", RaidNotebook.Page.BORK.key(), "Team B");
		});
	}

	@Test
	public void allPagesHaveDistinctStableKeys()
	{
		Set<String> keys = new HashSet<>();
		for (RaidNotebook.Page page : RaidNotebook.Page.values())
		{
			assertTrue(keys.add(page.key()));
		}
	}
}
