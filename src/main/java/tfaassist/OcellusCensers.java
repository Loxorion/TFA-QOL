package tfaassist;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.runelite.api.GameObject;
import net.runelite.api.Tile;
import net.runelite.api.WorldView;
import net.runelite.api.gameval.ObjectID;

final class OcellusCensers
{
	final GameObject object;
	final String name;
	final Color color;
	final boolean available;

	private OcellusCensers(GameObject object, String name, Color color, boolean available)
	{
		this.object = object;
		this.name = name;
		this.color = color;
		this.available = available;
	}

	static List<OcellusCensers> observe(WorldView world)
	{
		List<OcellusCensers> result = new ArrayList<>(4);
		for (Tile[] row : world.getScene().getTiles()[world.getPlane()])
		{
			for (Tile tile : row)
			{
				if (tile == null)
				{
					continue;
				}
				for (GameObject object : tile.getGameObjects())
				{
					if (object != null && object.getSceneMinLocation().equals(tile.getSceneLocation()))
					{
						OcellusCensers censer = fromObject(object);
						if (censer != null && censer.available)
						{
							result.add(censer);
						}
					}
				}
			}
		}
		return result;
	}

	static OcellusCensers fromObject(GameObject object)
	{
		switch (object.getId())
		{
			case ObjectID.TFA_OCELLUS_ARTIFACT_DAMAGE_MELEE:
			case ObjectID.TFA_OCELLUS_ARTIFACT_DAMAGE_MELEE_INACTIVE:
				return new OcellusCensers(object, "Bandos", new Color(0xA4DB62), object.getId() == ObjectID.TFA_OCELLUS_ARTIFACT_DAMAGE_MELEE);
			case ObjectID.TFA_OCELLUS_ARTIFACT_DAMAGE_RANGED:
			case ObjectID.TFA_OCELLUS_ARTIFACT_DAMAGE_RANGED_INACTIVE:
				return new OcellusCensers(object, "Armadyl", new Color(0xFFE3A0), object.getId() == ObjectID.TFA_OCELLUS_ARTIFACT_DAMAGE_RANGED);
			case ObjectID.TFA_OCELLUS_ARTIFACT_SPEC:
			case ObjectID.TFA_OCELLUS_ARTIFACT_SPEC_INACTIVE:
				return new OcellusCensers(object, "Zaros", new Color(0xD699FF), object.getId() == ObjectID.TFA_OCELLUS_ARTIFACT_SPEC);
			case ObjectID.TFA_OCELLUS_ARTIFACT_HEAL:
			case ObjectID.TFA_OCELLUS_ARTIFACT_HEAL_INACTIVE:
				return new OcellusCensers(object, "Saradomin", new Color(0x57B8FF), object.getId() == ObjectID.TFA_OCELLUS_ARTIFACT_HEAL);
			default:
				return null;
		}
	}
}
