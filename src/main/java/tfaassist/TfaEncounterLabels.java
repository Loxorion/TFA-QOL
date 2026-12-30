package tfaassist;

import java.util.function.Predicate;
import net.runelite.api.NPC;
import net.runelite.api.gameval.NpcID;

enum TfaEncounterLabels
{
	GUARDIAN(TfaAssistConfig::guardianBossHp, TfaAssistConfig::guardianBossDefence, TfaAssistConfig::guardianBossSpecials,
		TfaAssistConfig::guardianMinionHp, TfaAssistConfig::guardianMinionDefence, TfaAssistConfig::guardianMinionSpecials),
	BORK(TfaAssistConfig::borkBossHp, TfaAssistConfig::borkBossDefence, TfaAssistConfig::borkBossSpecials,
		TfaAssistConfig::borkMinionHp, TfaAssistConfig::borkMinionDefence, TfaAssistConfig::borkMinionSpecials),
	DREADNOTH(TfaAssistConfig::dreadnothBossHp, TfaAssistConfig::dreadnothBossDefence, TfaAssistConfig::dreadnothBossSpecials,
		TfaAssistConfig::dreadnothMinionHp, TfaAssistConfig::dreadnothMinionDefence, TfaAssistConfig::dreadnothMinionSpecials),
	MOIA(TfaAssistConfig::moiaBossHp, TfaAssistConfig::moiaBossDefence, TfaAssistConfig::moiaBossSpecials,
		TfaAssistConfig::moiaMinionHp, TfaAssistConfig::moiaMinionDefence, TfaAssistConfig::moiaMinionSpecials),
	EZEKIEL(TfaAssistConfig::ezekielBossHp, TfaAssistConfig::ezekielBossDefence, TfaAssistConfig::ezekielBossSpecials,
		TfaAssistConfig::ezekielMinionHp, TfaAssistConfig::ezekielMinionDefence, TfaAssistConfig::ezekielMinionSpecials),
	DAGONHAI(TfaAssistConfig::dagonhaiBossHp, TfaAssistConfig::dagonhaiBossDefence, TfaAssistConfig::dagonhaiBossSpecials,
		TfaAssistConfig::dagonhaiMinionHp, TfaAssistConfig::dagonhaiMinionDefence, TfaAssistConfig::dagonhaiMinionSpecials),
	XARTH(TfaAssistConfig::xarthBossHp, TfaAssistConfig::xarthBossDefence, TfaAssistConfig::xarthBossSpecials,
		TfaAssistConfig::xarthMinionHp, TfaAssistConfig::xarthMinionDefence, TfaAssistConfig::xarthMinionSpecials),
	OCELLUS(TfaAssistConfig::ocellusBossHp, TfaAssistConfig::ocellusBossDefence, TfaAssistConfig::ocellusBossSpecials,
		TfaAssistConfig::ocellusMinionHp, TfaAssistConfig::ocellusMinionDefence, TfaAssistConfig::ocellusMinionSpecials),
	SMORK(TfaAssistConfig::smorkHp, TfaAssistConfig::smorkDefence, TfaAssistConfig::smorkSpecials,
		TfaAssistConfig::borkMinionHp, TfaAssistConfig::borkMinionDefence, TfaAssistConfig::borkMinionSpecials),
	OTHER(config -> true, config -> true, config -> true, config -> true, config -> true, config -> true);

	private final Predicate<TfaAssistConfig> bossHp;
	private final Predicate<TfaAssistConfig> bossDefence;
	private final Predicate<TfaAssistConfig> bossSpecials;
	private final Predicate<TfaAssistConfig> minionHp;
	private final Predicate<TfaAssistConfig> minionDefence;
	private final Predicate<TfaAssistConfig> minionSpecials;

	TfaEncounterLabels(Predicate<TfaAssistConfig> bossHp, Predicate<TfaAssistConfig> bossDefence,
		Predicate<TfaAssistConfig> bossSpecials, Predicate<TfaAssistConfig> minionHp,
		Predicate<TfaAssistConfig> minionDefence, Predicate<TfaAssistConfig> minionSpecials)
	{
		this.bossHp = bossHp;
		this.bossDefence = bossDefence;
		this.bossSpecials = bossSpecials;
		this.minionHp = minionHp;
		this.minionDefence = minionDefence;
		this.minionSpecials = minionSpecials;
	}

	boolean hp(TfaAssistConfig config, boolean boss)
	{
		return (boss ? bossHp : minionHp).test(config);
	}

	boolean defence(TfaAssistConfig config, boolean boss)
	{
		return (boss ? bossDefence : minionDefence).test(config);
	}

	boolean specials(TfaAssistConfig config, boolean boss)
	{
		return (boss ? bossSpecials : minionSpecials).test(config);
	}

	static TfaEncounterLabels of(NPC npc)
	{
		int id = npc.getId();
		if (id == NpcID.TFA_SMORK || id == NpcID.TFA_SMORK_BASE)
		{
			return SMORK;
		}
		if (id == NpcID.TFA_BORK)
		{
			return BORK;
		}
		if (id >= NpcID.TFA_DAGONHAI_LEADER && id <= NpcID.TFA_DAGONHAI_RIFT)
		{
			return DAGONHAI;
		}
		if (id >= NpcID.TFA_EZEKIEL && id <= NpcID.TFA_EZEKIEL_DEATH_SWORD)
		{
			return EZEKIEL;
		}
		if (id >= NpcID.TFA_GUARDIAN_START && id <= NpcID.ARCHIVE_GUARDIAN_TENTACLE)
		{
			return GUARDIAN;
		}
		if (id == NpcID.TFA_JELLY_BOSS || id == NpcID.TFA_JELLY_MINION)
		{
			return DREADNOTH;
		}
		if (id >= NpcID.TFA_MOIA && id <= NpcID.TFA_MOIA_MINION)
		{
			return MOIA;
		}
		if (id >= NpcID.TFA_OCELLUS_INTRO && id <= NpcID.TFA_OCELLUS_P3_ANIM_DEBUG)
		{
			return OCELLUS;
		}
		if (id >= NpcID.TFA_XARTH && id <= NpcID.TFA_XARTH_CORPSE_DOUSED)
		{
			return XARTH;
		}
		return OTHER;
	}
}
