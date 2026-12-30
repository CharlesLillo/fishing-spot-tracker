package com.fishingspottracker;

import static org.junit.Assert.assertEquals;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import org.junit.Test;

public class FishIconSizeTest
{
	@Test
	public void iconsStayCenteredBelowTheCircleAtEverySize()
	{
		assertEquals(new Rectangle(32, 30, 36, 32), drawnArea(FishIconSize.LARGE));
		assertEquals(new Rectangle(37, 30, 27, 24), drawnArea(FishIconSize.MEDIUM));
		assertEquals(new Rectangle(41, 30, 18, 16), drawnArea(FishIconSize.SMALL));
	}

	/** Draws a solid 36x32 icon centered on x=50 with its top at y=30, and returns the area it covers. */
	private static Rectangle drawnArea(FishIconSize size)
	{
		BufferedImage icon = new BufferedImage(36, 32, BufferedImage.TYPE_INT_ARGB);
		Graphics2D iconGraphics = icon.createGraphics();
		iconGraphics.setColor(Color.RED);
		iconGraphics.fillRect(0, 0, 36, 32);
		iconGraphics.dispose();

		BufferedImage canvas = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = canvas.createGraphics();
		FishingSpotTrackerOverlay.renderFishIcon(graphics, 50, 30, icon, size);
		graphics.dispose();

		Rectangle area = new Rectangle(-1, -1);
		for (int y = 0; y < 100; y++)
		{
			for (int x = 0; x < 100; x++)
			{
				if (canvas.getRGB(x, y) >>> 24 != 0)
				{
					area.add(new Rectangle(x, y, 1, 1));
				}
			}
		}
		return area;
	}
}
