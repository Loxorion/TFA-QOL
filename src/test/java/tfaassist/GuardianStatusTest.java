package tfaassist;

import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GuardianStatusTest
{
	private Client client;
	private NPC npc;
	private Widget hud;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		npc = mock(NPC.class);
		hud = mock(Widget.class);
		when(client.getWidget(InterfaceID.HpbarHud.UNIVERSE)).thenReturn(hud);
		when(npc.getId()).thenReturn(NpcID.TFA_GUARDIAN);
		when(client.getVarpValue(VarPlayerID.HPBAR_HUD_NPC)).thenReturn(NpcID.TFA_GUARDIAN);
	}

	@Test
	public void usesExactShieldValuesForTheFlyingGuardian()
	{
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_HP)).thenReturn(42);
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_BASEHP)).thenReturn(550);
		GuardianStatus status = GuardianStatus.read(client, npc);
		assertEquals(8, status.shield);
		assertEquals(GuardianStatus.UNKNOWN, status.health);
	}

	@Test
	public void detectsZeroBeforeTheNpcChangesForm()
	{
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_HP)).thenReturn(0);
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_BASEHP)).thenReturn(550);
		assertEquals(0, GuardianStatus.read(client, npc).shield);
	}

	@Test
	public void showsZeroShieldAndSeparateLifeAfterTheTransformation()
	{
		when(npc.getId()).thenReturn(NpcID.TFA_GUARDIAN_UNSHIELDED);
		when(client.getVarpValue(VarPlayerID.HPBAR_HUD_NPC)).thenReturn(NpcID.TFA_GUARDIAN_UNSHIELDED);
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_HP)).thenReturn(660);
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_BASEHP)).thenReturn(1100);
		GuardianStatus status = GuardianStatus.read(client, npc);
		assertEquals(0, status.shield);
		assertEquals(60, status.health);
	}

	@Test
	public void fallsBackToTheNpcHealthBarWhenTheHudIsHiddenOrForAnotherBoss()
	{
		when(npc.getHealthRatio()).thenReturn(3);
		when(npc.getHealthScale()).thenReturn(30);
		when(hud.isHidden()).thenReturn(true);
		assertEquals(10, GuardianStatus.read(client, npc).shield);
		when(hud.isHidden()).thenReturn(false);
		when(client.getVarpValue(VarPlayerID.HPBAR_HUD_NPC)).thenReturn(NpcID.TFA_OCELLUS_P2);
		assertEquals(10, GuardianStatus.read(client, npc).shield);
	}

	@Test
	public void clearsShieldUnknownWhenNeitherBarHasValidData()
	{
		when(npc.getHealthRatio()).thenReturn(-1);
		when(npc.getHealthScale()).thenReturn(-1);
		assertEquals(GuardianStatus.UNKNOWN, GuardianStatus.read(client, npc).shield);
	}

	@Test
	public void skipsInertGuardiansAndDefeatedBosses()
	{
		when(npc.getId()).thenReturn(NpcID.TFA_GUARDIAN_BATTERY_ACTIVE);
		assertNull(GuardianStatus.read(client, npc));
		when(npc.getId()).thenReturn(NpcID.TFA_GUARDIAN_DEAD);
		assertNull(GuardianStatus.read(client, npc));
		when(npc.getId()).thenReturn(NpcID.TFA_GUARDIAN_UNSHIELDED);
		when(npc.getAnimation()).thenReturn(AnimationID.NPC_ARCHIVE_GUARDIAN_DEATH01);
		assertNull(GuardianStatus.read(client, npc));
	}

	@Test
	public void percentageRoundsUpUntilTheShieldActuallyReachesZero()
	{
		assertEquals(1, GuardianStatus.percent(1, 550));
		assertEquals(0, GuardianStatus.percent(0, 550));
		assertEquals(100, GuardianStatus.percent(550, 550));
		assertEquals(99, GuardianStatus.percent(549, 550));
		assertEquals(100, GuardianStatus.percent(551, 550));
		assertEquals(GuardianStatus.UNKNOWN, GuardianStatus.percent(-1, 550));
		assertEquals(GuardianStatus.UNKNOWN, GuardianStatus.percent(1, 0));
	}
}
