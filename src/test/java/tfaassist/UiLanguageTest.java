package tfaassist;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class UiLanguageTest
{
	@Test
	public void translatesDisplayTextAndKeepsNames()
	{
		String message = "Party damage  320";
		assertEquals(UiLanguage.ENGLISH, new TfaAssistConfig() {}.language());
		assertEquals(message, UiLanguage.ENGLISH.text(message));
		assertEquals("Dano do grupo  320", UiLanguage.PORTUGUESE.text(message));
		assertEquals("Da\u00f1o del grupo  320", UiLanguage.SPANISH.text(message));
		assertEquals("ERRO x2", UiLanguage.PORTUGUESE.text("MISS x2"));
		assertEquals("FALLO", UiLanguage.SPANISH.text("MISS"));
		assertEquals("Defesa ~150 / min 100 (50 restantes)<br>Ralos: 2 acertos / 1 especial carregado no melhor caso",
			UiLanguage.PORTUGUESE.tooltip("Defence ~150 / min 100 (50 left)<br>Ralos: 2 hits / 1 charged spec at best"));
		for (UiLanguage language : UiLanguage.values())
		{
			assertEquals("Player 123", language.text("Player 123"));
		}
	}
}
