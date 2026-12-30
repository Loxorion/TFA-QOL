package tfaassist;

import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;

final class BossStatusPanel extends MonsterStatusPanel
{
	@Inject
	BossStatusPanel(Client client, TfaAssistPlugin plugin, TfaAssistConfig config, SkillIconManager icons, ItemManager items)
	{
		super(client, plugin, config, icons, items, true);
	}
}
