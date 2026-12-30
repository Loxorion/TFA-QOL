package tfaassist;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;

final class TfaOverheadLayout
{
	private static final int MARGIN = 4;

	static Rectangle viewport(Client client)
	{
		int width = client.getViewportWidth();
		int height = client.getViewportHeight();
		Rectangle area = width > 0 && height > 0
			? new Rectangle(client.getViewportXOffset(), client.getViewportYOffset(), width, height)
			: new Rectangle(0, 0, client.getCanvasWidth(), client.getCanvasHeight());
		area.grow(-MARGIN, -MARGIN);
		return area;
	}

	static Rectangle bossBar(Client client)
	{
		Rectangle bounds = null;
		for (int id : new int[]{InterfaceID.HpbarHud.OUTER_BORDER, InterfaceID.HpbarHud.NAME_BACKING,
			InterfaceID.HpbarHud.HP_BAR, InterfaceID.HpbarHud.HP_BAR_EXTRA})
		{
			Widget widget = client.getWidget(id);
			Rectangle widgetBounds = widget == null || widget.isHidden() ? null : widget.getBounds();
			if (widgetBounds != null && !widgetBounds.isEmpty())
			{
				bounds = bounds == null ? new Rectangle(widgetBounds) : bounds.union(widgetBounds);
			}
		}
		if (bounds != null)
		{
			bounds.grow(MARGIN, MARGIN);
		}
		return bounds;
	}

	static Rectangle place(Rectangle viewport, Rectangle bossBar, Rectangle desired)
	{
		return placeAvoiding(viewport, bossBar == null ? Collections.emptyList() : Collections.singletonList(bossBar), desired);
	}

	static Rectangle placeAvoiding(Rectangle viewport, List<Rectangle> obstacles, Rectangle desired)
	{
		Rectangle placed = clamp(viewport, desired);
		if (obstacles.stream().noneMatch(placed::intersects))
		{
			return placed;
		}
		List<Integer> xs = new ArrayList<>();
		List<Integer> ys = new ArrayList<>();
		xs.add(placed.x);
		ys.add(placed.y);
		for (Rectangle obstacle : obstacles)
		{
			xs.add(obstacle.x - desired.width);
			xs.add(obstacle.x + obstacle.width);
			ys.add(obstacle.y - desired.height);
			ys.add(obstacle.y + obstacle.height);
		}
		Rectangle best = null;
		double nearest = Double.POSITIVE_INFINITY;
		for (int x : xs)
		{
			for (int y : ys)
			{
				Rectangle candidate = clamp(viewport, new Rectangle(x, y, desired.width, desired.height));
				double distance = desired.getLocation().distanceSq(candidate.getLocation());
				if (distance < nearest && obstacles.stream().noneMatch(candidate::intersects))
				{
					best = candidate;
					nearest = distance;
				}
			}
		}
		return best == null ? placed : best;
	}

	private static Rectangle clamp(Rectangle viewport, Rectangle desired)
	{
		int x = Math.max(viewport.x, Math.min(desired.x, viewport.x + viewport.width - desired.width));
		int y = Math.max(viewport.y, Math.min(desired.y, viewport.y + viewport.height - desired.height));
		return new Rectangle(x, y, desired.width, desired.height);
	}
}
