package tfaassist;

import java.awt.Color;
import java.util.List;
import net.runelite.api.coords.WorldPoint;

// Static coordinates and labels from Tile Packs. See tile-packs-license.txt.
// https://github.com/TrevorMDev/tile-packs/blob/88e8839038fa007a6163975c6ee7e40caaa33971/src/main/resources/com/tilepacks/tilePacks.jsonc
final class RaidLayouts
{
	private RaidLayouts()
	{
	}

	// TFA Ocellus P2 Solve
	static final List<TileRef> MIRROR = List.of(
		new TileRef(4116, 5676, 1, 0x00FF00, "3"),
		new TileRef(4117, 5676, 1, 0xFF0000, "3"),
		new TileRef(4119, 5676, 1, 0xFFA500, "3"),
		new TileRef(4120, 5676, 1, 0x00FF00, "2"),
		new TileRef(4123, 5676, 1, 0xFFA500, "4"),
		new TileRef(4124, 5676, 1, 0xFFA500, "1"),
		new TileRef(4125, 5676, 1, 0x00FF00, "1"),
		new TileRef(4119, 5678, 1, 0xFF0000, "2"),
		new TileRef(4121, 5678, 1, 0xFFA500, "5"),
		new TileRef(4122, 5678, 1, 0x00FF00, "5"),
		new TileRef(4118, 5679, 1, 0xFF0000, "5"),
		new TileRef(4121, 5679, 1, 0xFF0000, "1"),
		new TileRef(4122, 5679, 1, 0xFF0000, "4"),
		new TileRef(4120, 5680, 1, 0x00FF00, "4"),
		new TileRef(4124, 5680, 1, 0xFFA500, "2"),
		new TileRef(4138, 5676, 1, 0x00FF00, "3"),
		new TileRef(4137, 5676, 1, 0xFF0000, "3"),
		new TileRef(4135, 5676, 1, 0xFFA500, "3"),
		new TileRef(4134, 5676, 1, 0x00FF00, "2"),
		new TileRef(4131, 5676, 1, 0xFFA500, "4"),
		new TileRef(4130, 5676, 1, 0xFFA500, "1"),
		new TileRef(4129, 5676, 1, 0x00FF00, "1"),
		new TileRef(4135, 5678, 1, 0xFF0000, "2"),
		new TileRef(4133, 5678, 1, 0xFFA500, "5"),
		new TileRef(4132, 5678, 1, 0x00FF00, "5"),
		new TileRef(4136, 5679, 1, 0xFF0000, "5"),
		new TileRef(4133, 5679, 1, 0xFF0000, "1"),
		new TileRef(4132, 5679, 1, 0xFF0000, "4"),
		new TileRef(4134, 5680, 1, 0x00FF00, "4"),
		new TileRef(4130, 5680, 1, 0xFFA500, "2"),
		new TileRef(4116, 5670, 1, 0x00FF00, "3"),
		new TileRef(4117, 5670, 1, 0xFF0000, "3"),
		new TileRef(4119, 5670, 1, 0xFFA500, "3"),
		new TileRef(4120, 5670, 1, 0x00FF00, "2"),
		new TileRef(4123, 5670, 1, 0xFFA500, "4"),
		new TileRef(4124, 5670, 1, 0xFFA500, "1"),
		new TileRef(4125, 5670, 1, 0x00FF00, "1"),
		new TileRef(4119, 5668, 1, 0xFF0000, "2"),
		new TileRef(4121, 5668, 1, 0xFFA500, "5"),
		new TileRef(4122, 5668, 1, 0x00FF00, "5"),
		new TileRef(4118, 5667, 1, 0xFF0000, "5"),
		new TileRef(4121, 5667, 1, 0xFF0000, "1"),
		new TileRef(4122, 5667, 1, 0xFF0000, "4"),
		new TileRef(4120, 5666, 1, 0x00FF00, "4"),
		new TileRef(4124, 5666, 1, 0xFFA500, "2"),
		new TileRef(4138, 5670, 1, 0x00FF00, "3"),
		new TileRef(4137, 5670, 1, 0xFF0000, "3"),
		new TileRef(4135, 5670, 1, 0xFFA500, "3"),
		new TileRef(4134, 5670, 1, 0x00FF00, "2"),
		new TileRef(4131, 5670, 1, 0xFFA500, "4"),
		new TileRef(4130, 5670, 1, 0xFFA500, "1"),
		new TileRef(4129, 5670, 1, 0x00FF00, "1"),
		new TileRef(4135, 5668, 1, 0xFF0000, "2"),
		new TileRef(4133, 5668, 1, 0xFFA500, "5"),
		new TileRef(4132, 5668, 1, 0x00FF00, "5"),
		new TileRef(4136, 5667, 1, 0xFF0000, "5"),
		new TileRef(4133, 5667, 1, 0xFF0000, "1"),
		new TileRef(4132, 5667, 1, 0xFF0000, "4"),
		new TileRef(4134, 5666, 1, 0x00FF00, "4"),
		new TileRef(4130, 5666, 1, 0xFFA500, "2"));

	// TFA Ezekiel Tank
	static final List<TileRef> TANK = List.of(
		new TileRef(4062, 5538, 0, 0x3E3A36, "RESET"),
		new TileRef(4062, 5534, 0, 0xF59020, "tank"),
		new TileRef(4064, 5538, 0, 0xF59020, "dps"),
		new TileRef(4059, 5535, 0, 0xD70505, "1"),
		new TileRef(4059, 5537, 0, 0xD70505, "2"),
		new TileRef(4061, 5539, 0, 0xD70505, "3"),
		new TileRef(4063, 5539, 0, 0xD70505, "4"),
		new TileRef(4065, 5537, 0, 0xD70505, "5"),
		new TileRef(4063, 5533, 0, 0xF3F81A, "1"),
		new TileRef(4067, 5533, 0, 0xF3F81A, "walk"),
		new TileRef(4060, 5531, 0, 0x67A87F, "1"),
		new TileRef(4059, 5538, 0, 0x570C63, "before drag"),
		new TileRef(4059, 5533, 0, 0x0000EF, "walk"),
		new TileRef(4061, 5535, 0, 0x3E3A36, "RESET"),
		new TileRef(4062, 5537, 0, 0xF5F3F1, ""),
		new TileRef(4062, 5536, 0, 0xF5F3F1, ""),
		new TileRef(4062, 5535, 0, 0xF5F3F1, ""),
		new TileRef(4063, 5535, 0, 0xF5F3F1, ""),
		new TileRef(4064, 5535, 0, 0xF5F3F1, ""),
		new TileRef(4064, 5536, 0, 0xF5F3F1, ""),
		new TileRef(4064, 5537, 0, 0xF5F3F1, ""),
		new TileRef(4063, 5537, 0, 0xF5F3F1, ""),
		new TileRef(4063, 5536, 0, 0xF5F3F1, ""),
		new TileRef(4061, 5533, 0, 0x3E3A36, "dodge"),
		new TileRef(4065, 5539, 0, 0x3E3A36, "dodge"),
		new TileRef(4065, 5535, 0, 0x3E3A36, "RESET"),
		new TileRef(4063, 5531, 0, 0xF47070, "1"),
		new TileRef(4061, 5531, 0, 0xF47070, "2"),
		new TileRef(4062, 5532, 0, 0x000000, ""));

	// Wall anchors only. The renderer resolves visible floor inside the quadrant.
	static final List<TileRef> VOID = corners();

	// Stand straight in front of the inner edge of each 3x3 spawn.
	static WorldPoint tankPoint(int dx, int dy)
	{
		return new WorldPoint(4127 + dx * 6, 5673 + dy * 4, 1);
	}

	static final List<TileRef> OCELLUS_TANK = List.of(
		new TileRef(tankPoint(-1, -1)), new TileRef(tankPoint(1, -1)),
		new TileRef(tankPoint(-1, 1)), new TileRef(tankPoint(1, 1)));

	private static List<TileRef> corners()
	{
		java.util.ArrayList<TileRef> points = new java.util.ArrayList<>(12);
		for (int dx : new int[]{-1, 1})
		{
			for (int dy : new int[]{-1, 1})
			{
				points.add(new TileRef(4127 + dx * 12, 5673 + dy * 12, 1, -1, "Void"));
				points.add(new TileRef(4127 + dx * 12, 5673 + dy, 1, -1, "Void"));
				points.add(new TileRef(4127 + dx, 5673 + dy * 12, 1, -1, "Void"));
			}
		}
		return List.copyOf(points);
	}

	static final class TileRef
	{
		final WorldPoint point;
		final Color color;
		final String text;

		private TileRef(WorldPoint tank)
		{
			this(tank.getX(), tank.getY(), tank.getPlane(), 0xFFB347, "Tank");
		}

		private TileRef(int x, int y, int plane, int rgb, String text)
		{
			point = new WorldPoint(x, y, plane);
			color = rgb == -1 ? null : new Color(rgb);
			this.text = text;
		}
	}
}
