package tfaassist;

import java.awt.Color;
import net.runelite.api.NPC;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup("tfaqol")
public interface TfaAssistConfig extends Config
{
	@ConfigItem(keyName = "language", name = "Language / Idioma", position = -10,
		description = "Plugin display language / Idioma do plugin / Idioma del complemento")
	default UiLanguage language()
	{
		return UiLanguage.ENGLISH;
	}

	@ConfigSection(name = "General", description = "Raid-wide overlays", position = 0, closedByDefault = false)
	String general = "general";

	@ConfigSection(name = "Personal markers", description = "Only tiles you mark yourself", position = 14, closedByDefault = true)
	String markers = "markers";

	@ConfigItem(keyName = "manualMarks", name = "Manual tile labels", position = 0, section = markers,
		description = "Shift-right-click a tile to label or clear it. Marks last until the scene changes.")
	default boolean manualMarks()
	{
		return false;
	}

	@ConfigItem(keyName = "markText", name = "Label", position = 1, section = markers,
		description = "Pick the label for your next manual mark. Existing marks keep their label.")
	default MarkerLabel markText()
	{
		return MarkerLabel.MIRROR;
	}

	@ConfigItem(keyName = "markColor", name = "Label color", position = 2, section = markers,
		description = "Color for manually placed labels and tile edges.")
	default Color markColor()
	{
		return new Color(113, 206, 192);
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "markOpacity", name = "Fill opacity (%)", position = 3, section = markers,
		description = "Fill opacity on tiles you mark by hand.")
	default int markOpacity()
	{
		return 8;
	}

	@ConfigItem(keyName = "markNames", name = "Show label text", position = 4, section = markers,
		description = "Turn off to keep just the tile outline and fill.")
	default boolean markNames()
	{
		return true;
	}

	@Range(min = 9, max = 22)
	@ConfigItem(keyName = "markSize", name = "Label font size", position = 5, section = markers,
		description = "Text size on manually selected tiles.")
	default int markSize()
	{
		return 12;
	}


	@ConfigSection(name = "Appearance", description = "Overlay styling", position = 1, closedByDefault = true)
	String appearance = "appearance";

	@ConfigSection(name = "Monster indicators", description = "Overhead health, defence, and special attacks", position = 2, closedByDefault = true)
	String monsters = "monsters";

	@ConfigSection(name = "Archive Guardian", description = "Guardian health, defence and specials", position = 3, closedByDefault = true)
	String guardian = "guardian";
	@ConfigSection(name = "Bork and the Smorks", description = "Bork boss and minion stats", position = 4, closedByDefault = true)
	String bork = "bork";
	@ConfigSection(name = "Moia", description = "Moia encounter indicators", position = 6, closedByDefault = true)
	String moia = "moia";

	@ConfigSection(name = "Ocellus", description = "Boss and minion statistics", position = 7, closedByDefault = true)
	String ocellus = "ocellus";
	@ConfigSection(name = "Overlay scale (%)", description = "Adjust each overlay independently", position = 8, closedByDefault = true)
	String scaling = "scaling";

	@ConfigSection(name = "Ezekiel", description = "Ezekiel encounter indicators", position = 9, closedByDefault = true)
	String ezekiel = "ezekiel";

	@ConfigSection(name = "Dagon'hai Trio", description = "Dagon'hai encounter indicators", position = 10, closedByDefault = true)
	String dagonhai = "dagonhai";

	@ConfigSection(name = "Dreadnoth", description = "Dreadnoth and Jelly indicators", position = 11, closedByDefault = true)
	String dreadnoth = "dreadnoth";

	@ConfigSection(name = "Xarth", description = "Xarth and corpse indicators", position = 12, closedByDefault = true)
	String xarth = "xarth";

	enum MarkerLabel
	{
		MIRROR("Mirror skip"),
		BORK("Bork"),
		MOIA("Moia"),
		OCELLUS("Ocellus"),
		GUARDIAN("Guardian"),
		START("Start"),
		TANK("Tank"),
		STACK("Stack"),
		IN("In"),
		OUT("Out");

		private final String text;

		MarkerLabel(String text)
		{
			this.text = text;
		}

		@Override
		public String toString()
		{
			return text;
		}
	}

	enum BossStatusLocation
	{
		ABOVE_BOSS("Overhead"),
		SCREEN_PANEL("Screen panel");

		private final String label;

		BossStatusLocation(String label)
		{
			this.label = label;
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	enum OverlayPreset
	{
		CUSTOM("Custom"),
		ALL_ON_BOSS("All on Boss Overlay"),
		ALL_SCREEN("All Screen Overlay"),
		SIDE_PANEL("Side Panel");

		private final String label;

		OverlayPreset(String label)
		{
			this.label = label;
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	@ConfigItem(keyName = "overlayPreset", name = "Overlay preset",
		description = "Choose overhead labels, movable screen panels, the RuneLite side panel, or individual locations.", position = -1, section = general)
	default OverlayPreset overlayPreset()
	{
		return OverlayPreset.CUSTOM;
	}

	@ConfigItem(keyName = "minionStatusLocation", name = "Minion status location",
		description = "Custom placement for small monster labels.", position = 10, section = monsters)
	default BossStatusLocation minionStatusLocation()
	{
		return BossStatusLocation.ABOVE_BOSS;
	}


	@Range(min = 50, max = 200)
	@ConfigItem(keyName = "minionPanelScale", name = "Minion status panel (%)",
		description = "Scale of the movable minion status panel.", position = 17, section = scaling)
	default int minionPanelScale()
	{
		return 100;
	}

	@Range(min = 50, max = 200)
	@ConfigItem(keyName = "sidebarScale", name = "Side panel text (%)",
		description = "Text and icon size of the RuneLite side panel.", position = 19, section = scaling)
	default int sidebarScale()
	{
		return 100;
	}

	@ConfigItem(keyName = "doorLabels", name = "Boss door names",
		description = "Labels each encounter entrance.", position = 0, section = general)
	default boolean doorLabels()
	{
		return true;
	}

	@ConfigItem(keyName = "raidDamage", name = "Party damage",
		description = "Total damage for RuneLite Party members on the raid roster. Enable DPS Counter or TFA QOL on each client. -- means no data.", position = 1, section = general)
	default boolean raidDamage()
	{
		return true;
	}

	@Range(min = 9, max = 24)
	@ConfigItem(keyName = "damageFontSize", name = "Damage text size",
		description = "Text size of the party damage overlay.", position = 2, section = general)
	default int damageFontSize()
	{
		return 13;
	}
	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "badgeOpacity", name = "Badge background opacity (%)",
		description = "Background opacity for NPC labels and status panels.", position = 5, section = appearance)
	default int badgeOpacity()
	{
		return 74;
	}

	@ConfigItem(keyName = "monsterVitals", name = "Monster status labels",
		description = "Enables HP and Defence labels.", position = 0, section = monsters)
	default boolean monsterVitals()
	{
		return true;
	}

	@ConfigItem(keyName = "bossStatusLocation", name = "Boss status location",
		description = "Choose overhead boss labels or a movable screen panel. Small monsters keep compact overhead labels.", position = 9, section = monsters)
	default BossStatusLocation bossStatusLocation()
	{
		return BossStatusLocation.ABOVE_BOSS;
	}

	@ConfigItem(keyName = "monsterHp", name = "Monster HP",
		description = "Shows the health percentage.", position = 1, section = monsters)
	default boolean monsterHp()
	{
		return true;
	}

	@ConfigItem(keyName = "monsterDefence", name = "Monster Defence",
		description = "Shows current Defence and reductions.", position = 2, section = monsters)
	default boolean monsterDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "specialHits", name = "Successful specials",
		description = "Landed specials from party raiders only. Teammates need Special Attack Counter. Ralos counts each landed projectile.", position = 3, section = monsters)
	default boolean specialHits()
	{
		return true;
	}

	@ConfigItem(keyName = "specialMisses", name = "Missed specials",
		description = "Briefly displays missed party specials in red. Misses never drain Defence.", position = 4, section = monsters)
	default boolean specialMisses()
	{
		return true;
	}

	@Range(min = 14, max = 40)
	@ConfigItem(keyName = "specialIconSize", name = "Special attack icon size",
		description = "Size of the weapon icons in special attack rows.", position = 5, section = monsters)
	default int specialIconSize()
	{
		return 25;
	}

	@Range(min = 10, max = 24)
	@ConfigItem(keyName = "monsterVitalsFontSize", name = "Monster text size",
		description = "Text size above combat NPCs.", position = 6, section = monsters)
	default int monsterVitalsFontSize()
	{
		return 14;
	}

	@Range(min = 40, max = 100)
	@ConfigItem(keyName = "compactScale", name = "Small monster size (%)",
		description = "Relative label size for small monsters and Guardian pillars.", position = 7, section = monsters)
	default int compactScale()
	{
		return 70;
	}

	@Range(min = 20, max = 120)
	@ConfigItem(keyName = "overheadOffset", name = "Overhead height offset",
		description = "Distance above the monster's head.", position = 8, section = monsters)
	default int overheadOffset()
	{
		return 64;
	}
	@Range(min = 50, max = 200)
	@ConfigItem(keyName = "monsterHeadScale", name = "Monster overhead labels (%)",
		description = "HP, Defence and special attack indicators above NPCs.", position = 0, section = scaling)
	default int monsterHeadScale()
	{
		return 100;
	}

	@Range(min = 50, max = 200)
	@ConfigItem(keyName = "bossPanelScale", name = "Boss status panel (%)",
		description = "Movable boss status panel.", position = 1, section = scaling)
	default int bossPanelScale()
	{
		return 100;
	}
	@Range(min = 50, max = 200)
	@ConfigItem(keyName = "damageOverlayScale", name = "Party damage (%)",
		description = "Movable total damage panel.", position = 3, section = scaling)
	default int damageOverlayScale()
	{
		return 100;
	}
	@Range(min = 50, max = 200)
	@ConfigItem(keyName = "doorOverlayScale", name = "Boss door names (%)",
		description = "Labels at encounter entrances.", position = 11, section = scaling)
	default int doorOverlayScale()
	{
		return 100;
	}

	@ConfigItem(keyName = "guardianBossHp", name = "Boss HP",
		description = "Shows health percentage for Guardian boss.", position = 50, section = guardian)
	default boolean guardianBossHp()
	{
		return true;
	}

	@ConfigItem(keyName = "guardianBossDefence", name = "Boss Defence",
		description = "Shows Defence value for Guardian boss.", position = 51, section = guardian)
	default boolean guardianBossDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "guardianBossSpecials", name = "Boss special results",
		description = "Shows special attack results for Guardian boss.", position = 52, section = guardian)
	default boolean guardianBossSpecials()
	{
		return true;
	}

	@ConfigItem(keyName = "guardianMinionHp", name = "Minion HP",
		description = "Shows health percentage for Guardian minions.", position = 53, section = guardian)
	default boolean guardianMinionHp()
	{
		return true;
	}

	@ConfigItem(keyName = "guardianMinionDefence", name = "Minion Defence",
		description = "Shows Defence value for Guardian minions.", position = 54, section = guardian)
	default boolean guardianMinionDefence()
	{
		return false;
	}

	@ConfigItem(keyName = "guardianMinionSpecials", name = "Minion special results",
		description = "Shows special attack results for Guardian minions.", position = 55, section = guardian)
	default boolean guardianMinionSpecials()
	{
		return false;
	}

	@ConfigItem(keyName = "borkBossHp", name = "Boss HP",
		description = "Shows health percentage for Bork boss.", position = 50, section = bork)
	default boolean borkBossHp()
	{
		return true;
	}

	@ConfigItem(keyName = "borkBossDefence", name = "Boss Defence",
		description = "Shows Defence value for Bork boss.", position = 51, section = bork)
	default boolean borkBossDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "borkBossSpecials", name = "Boss special results",
		description = "Shows special attack results for Bork boss.", position = 52, section = bork)
	default boolean borkBossSpecials()
	{
		return true;
	}

	@ConfigItem(keyName = "borkMinionHp", name = "Minion HP",
		description = "Shows health percentage for Bork minions.", position = 53, section = bork)
	default boolean borkMinionHp()
	{
		return true;
	}

	@ConfigItem(keyName = "borkMinionDefence", name = "Minion Defence",
		description = "Shows Defence value for Bork minions.", position = 54, section = bork)
	default boolean borkMinionDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "borkMinionSpecials", name = "Minion special results",
		description = "Shows special attack results for Bork minions.", position = 55, section = bork)
	default boolean borkMinionSpecials()
	{
		return true;
	}

	@ConfigItem(keyName = "dreadnothBossHp", name = "Boss HP",
		description = "Shows health percentage for Dreadnoth boss.", position = 50, section = dreadnoth)
	default boolean dreadnothBossHp()
	{
		return true;
	}

	@ConfigItem(keyName = "dreadnothBossDefence", name = "Boss Defence",
		description = "Shows Defence value for Dreadnoth boss.", position = 51, section = dreadnoth)
	default boolean dreadnothBossDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "dreadnothBossSpecials", name = "Boss special results",
		description = "Shows special attack results for Dreadnoth boss.", position = 52, section = dreadnoth)
	default boolean dreadnothBossSpecials()
	{
		return true;
	}

	@ConfigItem(keyName = "dreadnothMinionHp", name = "Minion HP",
		description = "Shows health percentage for Dreadnoth minions.", position = 53, section = dreadnoth)
	default boolean dreadnothMinionHp()
	{
		return true;
	}

	@ConfigItem(keyName = "dreadnothMinionDefence", name = "Minion Defence",
		description = "Shows Defence value for Dreadnoth minions.", position = 54, section = dreadnoth)
	default boolean dreadnothMinionDefence()
	{
		return false;
	}

	@ConfigItem(keyName = "dreadnothMinionSpecials", name = "Minion special results",
		description = "Shows special attack results for Dreadnoth minions.", position = 55, section = dreadnoth)
	default boolean dreadnothMinionSpecials()
	{
		return false;
	}

	@ConfigItem(keyName = "moiaBossHp", name = "Boss HP",
		description = "Shows health percentage for Moia boss.", position = 50, section = moia)
	default boolean moiaBossHp()
	{
		return true;
	}

	@ConfigItem(keyName = "moiaBossDefence", name = "Boss Defence",
		description = "Shows Defence value for Moia boss.", position = 51, section = moia)
	default boolean moiaBossDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "moiaBossSpecials", name = "Boss special results",
		description = "Shows special attack results for Moia boss.", position = 52, section = moia)
	default boolean moiaBossSpecials()
	{
		return true;
	}

	@ConfigItem(keyName = "moiaMinionHp", name = "Minion HP",
		description = "Shows health percentage for Moia minions.", position = 53, section = moia)
	default boolean moiaMinionHp()
	{
		return true;
	}

	@ConfigItem(keyName = "moiaMinionDefence", name = "Minion Defence",
		description = "Shows Defence value for Moia minions.", position = 54, section = moia)
	default boolean moiaMinionDefence()
	{
		return false;
	}

	@ConfigItem(keyName = "moiaMinionSpecials", name = "Minion special results",
		description = "Shows special attack results for Moia minions.", position = 55, section = moia)
	default boolean moiaMinionSpecials()
	{
		return false;
	}

	@ConfigItem(keyName = "ezekielBossHp", name = "Boss HP",
		description = "Shows health percentage for Ezekiel boss.", position = 50, section = ezekiel)
	default boolean ezekielBossHp()
	{
		return true;
	}

	@ConfigItem(keyName = "ezekielBossDefence", name = "Boss Defence",
		description = "Shows Defence value for Ezekiel boss.", position = 51, section = ezekiel)
	default boolean ezekielBossDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "ezekielBossSpecials", name = "Boss special results",
		description = "Shows special attack results for Ezekiel boss.", position = 52, section = ezekiel)
	default boolean ezekielBossSpecials()
	{
		return true;
	}

	@ConfigItem(keyName = "ezekielMinionHp", name = "Minion HP",
		description = "Shows health percentage for Ezekiel minions.", position = 53, section = ezekiel)
	default boolean ezekielMinionHp()
	{
		return true;
	}

	@ConfigItem(keyName = "ezekielMinionDefence", name = "Minion Defence",
		description = "Shows Defence value for Ezekiel minions.", position = 54, section = ezekiel)
	default boolean ezekielMinionDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "ezekielMinionSpecials", name = "Minion special results",
		description = "Shows special attack results for Ezekiel minions.", position = 55, section = ezekiel)
	default boolean ezekielMinionSpecials()
	{
		return true;
	}

	@ConfigItem(keyName = "dagonhaiBossHp", name = "Boss HP",
		description = "Shows health percentage for Dagon'hai boss.", position = 50, section = dagonhai)
	default boolean dagonhaiBossHp()
	{
		return true;
	}

	@ConfigItem(keyName = "dagonhaiBossDefence", name = "Boss Defence",
		description = "Shows Defence value for Dagon'hai boss.", position = 51, section = dagonhai)
	default boolean dagonhaiBossDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "dagonhaiBossSpecials", name = "Boss special results",
		description = "Shows special attack results for Dagon'hai boss.", position = 52, section = dagonhai)
	default boolean dagonhaiBossSpecials()
	{
		return true;
	}

	@ConfigItem(keyName = "dagonhaiMinionHp", name = "Minion HP",
		description = "Shows health percentage for Dagon'hai minions.", position = 53, section = dagonhai)
	default boolean dagonhaiMinionHp()
	{
		return true;
	}

	@ConfigItem(keyName = "dagonhaiMinionDefence", name = "Minion Defence",
		description = "Shows Defence value for Dagon'hai minions.", position = 54, section = dagonhai)
	default boolean dagonhaiMinionDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "dagonhaiMinionSpecials", name = "Minion special results",
		description = "Shows special attack results for Dagon'hai minions.", position = 55, section = dagonhai)
	default boolean dagonhaiMinionSpecials()
	{
		return true;
	}

	@ConfigItem(keyName = "xarthBossHp", name = "Boss HP",
		description = "Shows health percentage for Xarth boss.", position = 50, section = xarth)
	default boolean xarthBossHp()
	{
		return true;
	}

	@ConfigItem(keyName = "xarthBossDefence", name = "Boss Defence",
		description = "Shows Defence value for Xarth boss.", position = 51, section = xarth)
	default boolean xarthBossDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "xarthBossSpecials", name = "Boss special results",
		description = "Shows special attack results for Xarth boss.", position = 52, section = xarth)
	default boolean xarthBossSpecials()
	{
		return true;
	}

	@ConfigItem(keyName = "xarthMinionHp", name = "Minion HP",
		description = "Shows health percentage for Xarth minions.", position = 53, section = xarth)
	default boolean xarthMinionHp()
	{
		return true;
	}

	@ConfigItem(keyName = "xarthMinionDefence", name = "Minion Defence",
		description = "Shows Defence value for Xarth minions.", position = 54, section = xarth)
	default boolean xarthMinionDefence()
	{
		return false;
	}

	@ConfigItem(keyName = "xarthMinionSpecials", name = "Minion special results",
		description = "Shows special attack results for Xarth minions.", position = 55, section = xarth)
	default boolean xarthMinionSpecials()
	{
		return false;
	}

	@ConfigItem(keyName = "ocellusBossHp", name = "Boss HP",
		description = "Shows health percentage for Ocellus boss.", position = 50, section = ocellus)
	default boolean ocellusBossHp()
	{
		return true;
	}

	@ConfigItem(keyName = "ocellusBossDefence", name = "Boss Defence",
		description = "Shows Defence value for Ocellus boss.", position = 51, section = ocellus)
	default boolean ocellusBossDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "ocellusBossSpecials", name = "Boss special results",
		description = "Shows special attack results for Ocellus boss.", position = 52, section = ocellus)
	default boolean ocellusBossSpecials()
	{
		return true;
	}

	@ConfigItem(keyName = "ocellusMinionHp", name = "Minion HP",
		description = "Shows health percentage for Ocellus minions.", position = 53, section = ocellus)
	default boolean ocellusMinionHp()
	{
		return true;
	}

	@ConfigItem(keyName = "ocellusMinionDefence", name = "Minion Defence",
		description = "Shows Defence value for Ocellus minions.", position = 54, section = ocellus)
	default boolean ocellusMinionDefence()
	{
		return false;
	}

	@ConfigItem(keyName = "ocellusMinionSpecials", name = "Minion special results",
		description = "Shows special attack results for Ocellus minions.", position = 55, section = ocellus)
	default boolean ocellusMinionSpecials()
	{
		return false;
	}

	@ConfigItem(keyName = "smorkHp", name = "Tower HP",
		description = "Shows the Smorks' health percentage.", position = 56, section = bork)
	default boolean smorkHp()
	{
		return true;
	}

	@ConfigItem(keyName = "smorkDefence", name = "Tower Defence",
		description = "Shows the Smorks' Defence value.", position = 57, section = bork)
	default boolean smorkDefence()
	{
		return true;
	}

	@ConfigItem(keyName = "smorkSpecials", name = "Tower special results",
		description = "Shows the Smorks' special attack results.", position = 58, section = bork)
	default boolean smorkSpecials()
	{
		return true;
	}

	static boolean monsterLabels(TfaAssistConfig config)
	{
		return config.monsterVitals() || config.specialHits() || config.specialMisses();
	}

	static double scale(int percentage)
	{
		return Math.max(50, Math.min(200, percentage)) / 100.0;
	}

	static boolean sidebarOnly(TfaAssistConfig config)
	{
		return config.overlayPreset() == OverlayPreset.SIDE_PANEL;
	}

	static boolean screenBoss(TfaAssistConfig config)
	{
		return config.overlayPreset() == OverlayPreset.ALL_SCREEN
			|| config.overlayPreset() == OverlayPreset.CUSTOM && config.bossStatusLocation() == BossStatusLocation.SCREEN_PANEL;
	}

	static boolean screenMinion(TfaAssistConfig config)
	{
		return config.overlayPreset() == OverlayPreset.ALL_SCREEN
			|| config.overlayPreset() == OverlayPreset.CUSTOM && config.minionStatusLocation() == BossStatusLocation.SCREEN_PANEL;
	}

	static boolean statusPanel(TfaAssistConfig config, NPC npc)
	{
		int id = npc.getId();
		if (MonsterVitals.isInertGuardian(npc) || id == NpcID.TFA_MOIA_MINION || id == NpcID.TFA_XARTH_CORPSE
			|| id == NpcID.TFA_XARTH_CORPSE_DOUSED)
		{
			return false;
		}
		return DefenceDrainTracker.isRaidBoss(npc) ? screenBoss(config) : screenMinion(config);
	}

	static boolean trackDefence(TfaAssistConfig config)
	{
		return config.monsterVitals() && config.monsterDefence() || config.specialHits() || config.specialMisses();
	}

	static Color badgeBackground(TfaAssistConfig config)
	{
		return new Color(12, 16, 20, Math.max(0, Math.min(255, Math.round(config.badgeOpacity() * 2.55f))));
	}

	@ConfigSection(name = "Raid layouts", description = "Reference tiles and range styling", position = 15, closedByDefault = true)
	String references = "references";

	@ConfigItem(keyName = "ocellusRadius", name = "Ocellus P1 radius", position = 0, section = references,
		description = "Continuous range around Ocellus P1, excluding its 3x3 footprint. The radius stays constant between attacks.")
	default boolean ocellusRadius()
	{
		return true;
	}

	@Range(min = 2, max = 8)
	@ConfigItem(keyName = "radiusTiles", name = "Radius (tiles)", position = 1, section = references,
		description = "Distance in tiles from the centre. 3 gives a 7x7 square with the central 3x3 cut out.")
	default int radiusTiles()
	{
		return 3;
	}

	@ConfigItem(keyName = "radiusTint", name = "Radius color", position = 2, section = references,
		description = "Choose a color for both the fill and the edge.")
	default Color radiusTint()
	{
		return new Color(255, 132, 107);
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "radiusFill", name = "Radius fill (%)", position = 3, section = references,
		description = "Set to zero for an outline only.")
	default int radiusFill()
	{
		return 8;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "radiusEdge", name = "Radius border (%)", position = 4, section = references,
		description = "Set the opacity of the inner and outer outlines.")
	default int radiusEdge()
	{
		return 42;
	}

	@Range(min = 1, max = 4)
	@ConfigItem(keyName = "radiusWidth", name = "Border width (px)", position = 5, section = references,
		description = "Change the thickness of both radius outlines.")
	default int radiusWidth()
	{
		return 1;
	}

	@ConfigItem(keyName = "mirrorPack", name = "TFA Ocellus P2 Solve", position = 6, section = references,
		description = "Show all 60 fixed numbered tiles in the P2 Solve layout.")
	default boolean mirrorPack()
	{
		return false;
	}

	@ConfigItem(keyName = "mirrorOnlyP2", name = "Hide mirrors after P2", position = 7, section = references,
		description = "Only show the mirror layout while the P2 boss is present. Disable to keep it visible for the whole room.")
	default boolean mirrorOnlyP2()
	{
		return true;
	}

	@ConfigItem(keyName = "tankPack", name = "TFA Ezekiel Tank", position = 8, section = references,
		description = "Show the 29 fixed Ezekiel Tank tiles in their own room.")
	default boolean tankPack()
	{
		return true;
	}

	@ConfigItem(keyName = "ocellusTankFloors", name = "Ocellus tank tiles", position = 9, section = references,
		description = "Mark the tank line on each remaining P3 platform. Independent of Ezekiel Tank.")
	default boolean ocellusTankFloors()
	{
		return true;
	}

	@ConfigItem(keyName = "voidCorners", name = "Ocellus Void corners", position = 10, section = references,
		description = "Show up to three floor marks per quadrant in P3. Hidden or blocked wall tiles are excluded.")
	default boolean voidCorners()
	{
		return true;
	}

	@ConfigItem(keyName = "cornerTint", name = "Void tile color", position = 11, section = references,
		description = "Choose the wall marker color.")
	default Color cornerTint()
	{
		return new Color(123, 212, 177);
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "packFill", name = "Pack fill (%)", position = 12, section = references,
		description = "Fill opacity for all three layouts.")
	default int packFill()
	{
		return 7;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "packEdge", name = "Pack border (%)", position = 13, section = references,
		description = "Outline opacity for all three layouts.")
	default int packEdge()
	{
		return 55;
	}

	@ConfigItem(keyName = "packLabels", name = "Pack labels", position = 14, section = references,
		description = "Show original numbers and tile names where available.")
	default boolean packLabels()
	{
		return true;
	}

	@Range(min = 9, max = 22)
	@ConfigItem(keyName = "packSize", name = "Pack font size", position = 15, section = references,
		description = "Text size in pixels on the ground.")
	default int packSize()
	{
		return 12;
	}

	@ConfigItem(keyName = "ocellusCensers", name = "Censers",
		description = "Labels available censers and marks their locations.", position = 16, section = references)
	default boolean ocellusCensers()
	{
		return true;
	}

	@Range(min = 50, max = 200)
	@ConfigItem(keyName = "censerOverlayScale", name = "Censer indicators (%)",
		description = "Censer text and outline.", position = 17, section = references)
	default int censerOverlayScale()
	{
		return 100;
	}

	String CREDIT = "Developed by Loxorion";
	String REPOSITORY = "https://github.com/Loxorion/TFA-QOL";

	// RuneLite displays a void item as a label without an editor or section toggle.
	@ConfigItem(keyName = "developerCredit", name = CREDIT, description = "Source code: " + REPOSITORY, position = 1000)
	default void developerCredit()
	{
	}
}
