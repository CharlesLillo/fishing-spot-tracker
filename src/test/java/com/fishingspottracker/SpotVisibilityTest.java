package com.fishingspottracker;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class SpotVisibilityTest
{
	private static boolean visible(FishingSpotData spot, boolean showStatic, String ignored)
	{
		FishingSpotTrackerConfig config = new FishingSpotTrackerConfig()
		{
			@Override
			public boolean showStaticSpots()
			{
				return showStatic;
			}
		};
		return FishingSpotTrackerOverlay.isVisible(spot, config,
			FishingSpotTrackerOverlay.parseIgnoredFish(ignored));
	}

	@Test
	public void unknownNpcsAreHidden()
	{
		assertFalse(visible(FishingSpotData.findSpot(-1), true, ""));
	}

	@Test
	public void staticSpotsNeedTheSetting()
	{
		assertFalse(visible(FishingSpotData.STRANGLEWOOD, false, ""));
		assertTrue(visible(FishingSpotData.STRANGLEWOOD, true, ""));
		assertTrue(visible(FishingSpotData.SHARK, false, ""));
	}

	@Test
	public void spotsAreHiddenOnlyWhenAllTheirFishAreIgnored()
	{
		assertTrue(visible(FishingSpotData.SHRIMP, false, "shrimp"));
		assertFalse(visible(FishingSpotData.SHRIMP, false, " Shrimp, ANCHOVIES "));
	}
}
