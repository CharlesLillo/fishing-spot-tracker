package com.fishingspottracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class FishingSpotDataTest
{
	@Test
	public void npcIdsAreUnique()
	{
		Set<Integer> seen = new HashSet<>();
		for (FishingSpotData spot : FishingSpotData.values())
		{
			for (int id : spot.getNpcIds())
			{
				assertTrue("Duplicate NPC ID " + id + " in " + spot, seen.add(id));
			}
		}
	}

	@Test
	public void wyrmscraigSpotsMapToExistingTypes()
	{
		assertEquals(FishingSpotData.SHARK, FishingSpotData.findSpot(16335));
		assertEquals(FishingSpotData.LOBSTER, FishingSpotData.findSpot(16336));
		assertEquals(FishingSpotData.LAVA_EEL, FishingSpotData.findSpot(16337));
	}

	@Test
	public void boatSpotsAreStatic()
	{
		for (int id = 16338; id <= 16343; id++)
		{
			FishingSpotData spot = FishingSpotData.findSpot(id);
			assertTrue("Boat spot " + id + " should be static", spot != null && spot.isStatic());
		}
	}

	@Test
	public void frenziedAerialSpotUsesItsOwnTimer()
	{
		FishingSpotData spot = FishingSpotData.findSpot(16346);
		assertEquals(FishingSpotData.FRENZIED_AERIAL, spot);
		assertEquals(28, spot.getMaxTicks());
		assertFalse(spot.isStatic());
	}

	@Test
	public void fishAreOrderedByLevelHighestFirst()
	{
		for (FishingSpotData spot : FishingSpotData.values())
		{
			FishingSpotData.Fish[] fish = spot.getFish();
			for (int i = 1; i < fish.length; i++)
			{
				assertTrue(fish[i].getName() + " is out of order in " + spot,
					fish[i - 1].getLevel() > fish[i].getLevel());
			}
		}
	}

	@Test
	public void fishUseTheRightItemIcon()
	{
		Map<String, Integer> expected = new HashMap<>();
		expected.put("Swordfish", ItemID.RAW_SWORDFISH);
		expected.put("Leaping Sturgeon", ItemID.BRUT_STURGEON);
		expected.put("Leaping Salmon", ItemID.BRUT_SPAWNING_SALMON);
		expected.put("Leaping Trout", ItemID.BRUT_SPAWNING_TROUT);
		expected.put("Greater Siren", ItemID.AERIAL_FISHING_GREATER_SIREN);
		expected.put("Mottled Eel", ItemID.AERIAL_FISHING_MOTTLED_EEL);
		expected.put("Common Tench", ItemID.AERIAL_FISHING_COMMON_TENCH);
		expected.put("Bluegill", ItemID.AERIAL_FISHING_BLUEGILL);
		expected.put("Catfish", ItemID.RAW_CATFISH);
		expected.put("Tetra", ItemID.RAW_TETRA);
		expected.put("Cavefish", ItemID.RAW_CAVEFISH);
		expected.put("Guppy", ItemID.RAW_GUPPY);
		expected.put("House Keys", ItemID.VARLAMORE_THIEVING_HOUSE_KEY);
		expected.put("Pike", ItemID.RAW_PIKE);

		Set<String> found = new HashSet<>();
		for (FishingSpotData spot : FishingSpotData.values())
		{
			for (FishingSpotData.Fish fish : spot.getFish())
			{
				if (expected.containsKey(fish.getName()))
				{
					found.add(fish.getName());
					assertEquals(fish.getName() + " in " + spot,
						(int) expected.get(fish.getName()), fish.getItemId());
				}
			}
		}
		assertEquals(expected.keySet(), found);
	}

	@Test
	public void onlyTheResourceAreaDarkCrabSpotIsStatic()
	{
		assertFalse(FishingSpotData.findSpot(1535).isStatic());
		assertTrue(FishingSpotData.findSpot(1536).isStatic());
	}

	@Test
	public void civitasAndStranglewoodSpotsAreStatic()
	{
		assertTrue(FishingSpotData.findSpot(13329).isStatic());
		assertTrue(FishingSpotData.findSpot(12267).isStatic());
	}
}
