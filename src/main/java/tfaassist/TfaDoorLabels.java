package tfaassist;

import java.util.ArrayList;
import java.util.List;
import net.runelite.api.GameObject;
import net.runelite.api.Tile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ObjectID;

final class TfaDoorLabels
{
	private static final String[] NAMES = {"Ezekiel", "Bork & Smorks", "Moia", "Dreadnoth", "Dagon'hai", "Xarth", "Ocellus"};
	private static final int[][] POSITIONS = {{4113, 5584}, {4141, 5584}, {4113, 5597}, {4141, 5597},
		{4113, 5610}, {4141, 5610}, {4124, 5621}};

	final GameObject object;
	final String name;

	private TfaDoorLabels(GameObject object, String name)
	{
		this.object = object;
		this.name = name;
	}

	static List<TfaDoorLabels> observe(WorldView world)
	{
		List<TfaDoorLabels> labels = new ArrayList<>(7);
		if (!world.isInstance())
		{
			LocalPoint entry = LocalPoint.fromWorld(world, new WorldPoint(4123, 5562, 0));
			if (entry != null)
			{
				Tile tile = world.getScene().getTiles()[world.getPlane()][entry.getSceneX()][entry.getSceneY()];
				if (tile != null)
				{
					for (GameObject object : tile.getGameObjects())
					{
						if (object != null && object.getId() == ObjectID.TFA_LOBBY_RAID_ENTRY)
						{
							labels.add(new TfaDoorLabels(object, "Archive Guardian"));
							break;
						}
					}
				}
			}
			return labels;
		}
		Tile[][] tiles = world.getScene().getTiles()[world.getPlane()];
		for (int i = 0; i < POSITIONS.length; i++)
		{
			for (int plane : new int[]{0, 2})
			{
				WorldPoint template = new WorldPoint(POSITIONS[i][0], POSITIONS[i][1], plane);
				for (WorldPoint instance : WorldPoint.toLocalInstance(world, template))
				{
					LocalPoint local = LocalPoint.fromWorld(world, instance);
					if (local == null || instance.getPlane() != world.getPlane())
					{
						continue;
					}
					Tile tile = tiles[local.getSceneX()][local.getSceneY()];
					if (tile == null)
					{
						continue;
					}
					for (GameObject object : tile.getGameObjects())
					{
						if (object != null && object.getId() >= ObjectID.TFA_NEXUS_SECTION1_DOOR_WEST
							&& object.getId() <= ObjectID.TFA_NEXUS_OCELLUS_DOOR_OPEN)
						{
							labels.add(new TfaDoorLabels(object, NAMES[i]));
							break;
						}
					}
				}
			}
		}
		return labels;
	}
}
