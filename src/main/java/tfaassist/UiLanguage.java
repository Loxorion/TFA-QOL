package tfaassist;

public enum UiLanguage
{
	ENGLISH("English"),
	PORTUGUESE("Portugu\u00eas"),
	SPANISH("Espa\u00f1ol");

	private final String label;

	UiLanguage(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}

	String tooltip(String value)
	{
		if (this == ENGLISH || value == null) return value;
		return value.replace("Defence ~", this == PORTUGUESE ? "Defesa ~" : "Defensa ~")
			.replace("Minimum reached. No Ralos needed.", this == PORTUGUESE ? "Defesa no limite." : "Defensa al l\u00edmite.")
			.replace(" left. Ralos estimate unavailable.", this == PORTUGUESE ? " restantes. Sem estimativa de Ralos." : " restantes. Sin estimaci\u00f3n de Ralos.")
			.replace(" left)", " restantes)").replace(" per damaging hit", this == PORTUGUESE ? " por acerto com dano" : " por impacto con da\u00f1o")
			.replace(" hit", this == PORTUGUESE ? " acerto" : " impacto")
			.replace(" charged specs", this == PORTUGUESE ? " especiais carregados" : " especiales cargados")
			.replace(" charged spec", this == PORTUGUESE ? " especial carregado" : " especial cargado")
			.replace(" at best", this == PORTUGUESE ? " no melhor caso" : " en el mejor caso")
			.replace("Up to ", this == PORTUGUESE ? "At\u00e9 " : "Hasta ");
	}

	String text(String value)
	{
		if (this == ENGLISH || value == null)
		{
			return value;
		}

		switch (value)
		{
			case "dodge": return this == PORTUGUESE ? "desvio" : "esquiva";
			case "before drag": return this == PORTUGUESE ? "antes de puxar" : "antes de atraer";
			case "tank": return this == PORTUGUESE ? "tank" : "tanque";
			case "walk": return this == PORTUGUESE ? "andar" : "caminar";
			case "RESET": return this == PORTUGUESE ? "VOLTAR" : "VOLVER";

			case "Boss": return this == PORTUGUESE ? "Chefe" : "Jefe";
			case "Start": return this == PORTUGUESE ? "In\u00edcio" : "Inicio";
			case "Stack": return this == PORTUGUESE ? "Agrupar" : "Agruparse";
			case "In": return "Entrar";
			case "Out": return this == PORTUGUESE ? "Sair" : "Salir";
			case "Enter the Fractured Archive.": return this == PORTUGUESE ? "Entre na raid TFA." : "Entra en la raid TFA.";
			case "Bosses": return this == PORTUGUESE ? "Chefes" : "Jefes";
			case "Raid": return this == PORTUGUESE ? "Raid" : "Banda";
			case "Notes": return "Notas";
			case "Raid doors": return this == PORTUGUESE ? "Portas da raid" : "Puertas de la raid";
			case "Manual tile labels": return this == PORTUGUESE ? "Marcas manuais" : "Marcas manuales";
			case "Shift + right-click a tile": return this == PORTUGUESE ? "Shift + bot\u00e3o direito" : "Shift + clic derecho";
			case "to mark or clear it.": return this == PORTUGUESE ? "para marcar ou limpar." : "para marcar o borrar.";
			case "Clear TFA mark": return this == PORTUGUESE ? "Remover marca TFA" : "Quitar marca TFA";
			case "Mark TFA tile": return this == PORTUGUESE ? "Marcar piso TFA" : "Marcar casilla TFA";
			case "Mirror skip": return this == PORTUGUESE ? "Pular espelho" : "Saltar espejo";
			case "Team roles": return this == PORTUGUESE ? "Fun\u00e7\u00f5es da equipe" : "Roles del grupo";
			case "Personal notes": return this == PORTUGUESE ? "Notas pessoais" : "Notas personales";
			case "Editing...": return "Editando...";
			case "Saved": return this == PORTUGUESE ? "Salvo" : "Guardado";
			default: break;
		}
		if (value.startsWith("Party damage  "))
		{
			return (this == PORTUGUESE ? "Dano do grupo  " : "Da\u00f1o del grupo  ") + value.substring("Party damage  ".length());
		}
		if (value.startsWith("MISS"))
		{
			return (this == PORTUGUESE ? "ERRO" : "FALLO") + value.substring("MISS".length());
		}
		if (value.startsWith("Label: "))
		{
			return "Texto: " + value.substring("Label: ".length());
		}
		return value;
	}
}
