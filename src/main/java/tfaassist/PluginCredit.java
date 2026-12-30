package tfaassist;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import net.runelite.client.util.LinkBrowser;

final class PluginCredit
{
	private PluginCredit()
	{
	}

	static JButton create()
	{
		JButton link = new JButton(TfaAssistConfig.CREDIT);
		link.setHorizontalAlignment(SwingConstants.CENTER);
		link.setFont(link.getFont().deriveFont(Font.PLAIN, 10f));
		link.setForeground(new Color(160, 165, 172));
		link.setBorder(BorderFactory.createEmptyBorder(24, 0, 8, 0));
		link.setContentAreaFilled(false);
		link.setBorderPainted(false);
		link.setOpaque(false);
		link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		link.setToolTipText("View source on GitHub: " + TfaAssistConfig.REPOSITORY);
		link.addActionListener(event -> LinkBrowser.browse(TfaAssistConfig.REPOSITORY));
		return link;
	}
}
