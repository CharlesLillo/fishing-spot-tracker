/*
 * Copyright (c) 2026, SpockNinja
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.fishingspottracker;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.inject.Inject;
import net.runelite.api.Actor;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;
import net.runelite.client.ui.overlay.OverlayUtil;

public class FishingSpotTrackerOverlay extends Overlay
{
	/** Pixels between the bottom of the circle and the fish icon. */
	private static final int ICON_GAP = 4;

	private final FishingSpotTrackerPlugin plugin;
	private final FishingSpotTrackerConfig config;
	private final ItemManager itemManager;

	@Inject
	FishingSpotTrackerOverlay(
		FishingSpotTrackerPlugin plugin,
		FishingSpotTrackerConfig config,
		ItemManager itemManager)
	{
		this.plugin = plugin;
		this.config = config;
		this.itemManager = itemManager;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
		setPriority(OverlayPriority.LOW);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		// Figure out which NPC the local player is interacting with (if any)
		NPC activeSpot = null;
		Player localPlayer = plugin.getClient().getLocalPlayer();
		if (localPlayer != null)
		{
			Actor interacting = localPlayer.getInteracting();
			if (interacting instanceof NPC)
			{
				NPC target = (NPC) interacting;
				if (FishingSpotData.findSpot(target.getId()) != null)
				{
					activeSpot = target;
				}
			}
		}

		NPC newestSpot = config.showNewestBadge() ? plugin.getNewestSpot() : null;

		// Parse ignored fish list once per frame
		Set<String> ignoredFish = parseIgnoredFish(config.ignoredFish());

		// Deduplication: skip rendering multiple NPCs on the same tile
		Set<WorldPoint> renderedTiles = new HashSet<>();
		List<NPC> visibleSpots = new ArrayList<>();

		for (NPC npc : plugin.getTrackedSpots().keySet())
		{
			if (isVisible(FishingSpotData.findSpot(npc.getId()), config, ignoredFish)
				&& renderedTiles.add(npc.getWorldLocation()))
			{
				visibleSpots.add(npc);
			}
		}

		// Draw every tile before anything else, so a spot's tile can't cover
		// the circle, text or icon of the spot next to it
		if (config.showSpotTile())
		{
			for (NPC npc : visibleSpots)
			{
				Polygon tile = npc.getCanvasTilePoly();
				if (tile != null)
				{
					Color color = withAlpha(getSpotColor(npc, npc.equals(activeSpot)), getAlpha());
					OverlayUtil.renderPolygon(graphics, tile, color, new BasicStroke(config.strokeWidth()));
				}
			}
		}

		for (NPC npc : visibleSpots)
		{
			renderSpotOverlay(graphics, npc, FishingSpotData.findSpot(npc.getId()),
				npc.equals(activeSpot), npc.equals(newestSpot), ignoredFish);
		}

		return null;
	}

	/**
	 * Whether the filter settings allow a spot to be shown. Used by both the
	 * main overlay and the minimap so they always show the same spots.
	 */
	static boolean isVisible(FishingSpotData spotData, FishingSpotTrackerConfig config, Set<String> ignoredFish)
	{
		return spotData != null
			&& (config.showStaticSpots() || !spotData.isStatic())
			&& spotData.getDisplayFish(ignoredFish) != null;
	}

	private Color getSpotColor(NPC npc, boolean isActive)
	{
		return isActive
			? config.activeColor()
			: blendColors(config.freshColor(), config.expiredColor(), plugin.getSpotProgress(npc));
	}

	private int getAlpha()
	{
		return Math.max(0, Math.min(255, config.circleOpacity()));
	}

	private static Color withAlpha(Color color, int alpha)
	{
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
	}

	private void renderSpotOverlay(Graphics2D graphics, NPC npc, FishingSpotData spotData,
		boolean isActive, boolean isNewest, Set<String> ignoredFish)
	{
		double progress = plugin.getSpotProgress(npc);
		Color baseColor = getSpotColor(npc, isActive);
		int alpha = getAlpha();
		Color strokeColor = withAlpha(baseColor, alpha);

		// Render pie-timer circle
		if (config.showCircle())
		{
			renderCircleHighlight(graphics, npc, strokeColor, alpha, baseColor, progress);
		}

		// The circle, text and icon are all placed from this one point, so they
		// keep the same spacing at every zoom level and camera angle
		Point canvasPoint = npc.getCanvasTextLocation(graphics, "", npc.getLogicalHeight() + 40);
		if (canvasPoint == null)
		{
			return;
		}

		int centerX = canvasPoint.getX();
		int radius = config.circleRadius();
		int timerY = canvasPoint.getY() - radius - 8;

		// Timer text (with optional star prefix for newest spot)
		String timerText = getTimerText(npc, spotData, isNewest);
		if (timerText != null)
		{
			Color timerColor = isNewest ? new Color(255, 215, 0, alpha) : strokeColor;
			renderCenteredText(graphics, centerX, timerY, timerText, timerColor);
		}

		// Resolve which fish to display based on ignore filter
		FishingSpotData.Fish displayFish = spotData.getDisplayFish(ignoredFish);
		boolean showIcon = config.showFishIcon() && displayFish != null;

		// Spot name (shows highest-level unfiltered fish name)
		if (config.showSpotName())
		{
			String displayName = (displayFish != null) ? displayFish.getName() : spotData.getName();
			int nameY;
			if (!showIcon)
			{
				nameY = canvasPoint.getY() + radius + 16;
			}
			else if (timerText != null)
			{
				// The icon takes the space below the circle, so stack the name on the timer
				nameY = timerY - graphics.getFontMetrics().getHeight();
			}
			else
			{
				nameY = timerY;
			}
			renderCenteredText(graphics, centerX, nameY, displayName, strokeColor);
		}

		// Fish icon (hidden if all fish at this spot are ignored)
		if (showIcon)
		{
			BufferedImage icon = itemManager.getImage(displayFish.getItemId());
			if (icon != null)
			{
				int iconTop = canvasPoint.getY() + radius + ICON_GAP;
				renderFishIcon(graphics, centerX, iconTop, icon, config.fishIconSize());
			}
		}
	}

	/**
	 * Returns the text to show above the circle, or null if there is none.
	 */
	private String getTimerText(NPC npc, FishingSpotData spotData, boolean isNewest)
	{
		if (!config.showTimer())
		{
			// Timer is off but badge is on: show just the star
			return isNewest ? "\u2605" : null;
		}

		Integer spawnTick = plugin.getSpawnTick(npc);
		if (spawnTick == null)
		{
			return null;
		}

		int elapsedTicks = plugin.getClient().getTickCount() - spawnTick;
		int elapsedSeconds = elapsedTicks * 600 / 1000;
		String text = String.format("%d:%02d", elapsedSeconds / 60, elapsedSeconds % 60);
		if (spotData.isUnpredictable())
		{
			text += " (?)";
		}
		return isNewest ? "\u2605 " + text : text;
	}

	static void renderCenteredText(Graphics2D graphics, int centerX, int baselineY, String text, Color color)
	{
		int x = centerX - graphics.getFontMetrics().stringWidth(text) / 2;
		OverlayUtil.renderTextLocation(graphics, new Point(x, baselineY), text, color);
	}

	/**
	 * Draws the icon at the chosen size, centered on centerX with its top edge at topY.
	 * Scales while drawing instead of keeping a resized copy, because ItemManager
	 * returns a blank image that it fills in later.
	 */
	static void renderFishIcon(Graphics2D graphics, int centerX, int topY, BufferedImage icon, FishIconSize size)
	{
		Dimension scaled = size.scaled(icon.getWidth(), icon.getHeight());

		Graphics2D g = (Graphics2D) graphics.create();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.drawImage(icon, centerX - scaled.width / 2, topY, scaled.width, scaled.height, null);
		g.dispose();
	}

	private void renderCircleHighlight(Graphics2D graphics, NPC npc, Color strokeColor,
		int alpha, Color baseColor, double progress)
	{
		Point canvasPoint = npc.getCanvasTextLocation(graphics, "", npc.getLogicalHeight() + 40);
		if (canvasPoint == null)
		{
			return;
		}

		int radius = config.circleRadius();
		double x = canvasPoint.getX() - radius;
		double y = canvasPoint.getY() - radius;
		double diameter = radius * 2;

		// Remaining sweep: full circle at 0% progress, empty at 100%
		double sweepAngle = 360.0 * (1.0 - progress);

		// Draw filled pie slice showing remaining time
		if (config.fillCircle() && sweepAngle > 0)
		{
			int fillAlpha = Math.max(0, alpha / 3);
			Color fillColor = new Color(baseColor.getRed(), baseColor.getGreen(),
				baseColor.getBlue(), fillAlpha);
			Arc2D.Double pieSlice = new Arc2D.Double(x, y, diameter, diameter,
				90, sweepAngle, Arc2D.PIE);
			graphics.setColor(fillColor);
			graphics.fill(pieSlice);
		}

		// Draw the full circle outline as a reference ring
		Ellipse2D.Double outline = new Ellipse2D.Double(x, y, diameter, diameter);
		graphics.setColor(strokeColor);
		graphics.setStroke(new BasicStroke(config.strokeWidth()));
		graphics.draw(outline);

		// Draw the arc edge on top of the outline for emphasis
		if (sweepAngle > 0 && sweepAngle < 360)
		{
			Arc2D.Double arc = new Arc2D.Double(x, y, diameter, diameter,
				90, sweepAngle, Arc2D.PIE);
			graphics.setColor(strokeColor);
			graphics.draw(arc);
		}
	}

	static Set<String> parseIgnoredFish(String configValue)
	{
		if (configValue == null || configValue.trim().isEmpty())
		{
			return Collections.emptySet();
		}

		return Arrays.stream(configValue.split(","))
			.map(String::trim)
			.filter(s -> !s.isEmpty())
			.map(String::toLowerCase)
			.collect(Collectors.toSet());
	}

	static Color blendColors(Color from, Color to, double progress)
	{
		float t = (float) Math.max(0.0, Math.min(1.0, progress));
		int r = Math.round(from.getRed() + t * (to.getRed() - from.getRed()));
		int g = Math.round(from.getGreen() + t * (to.getGreen() - from.getGreen()));
		int b = Math.round(from.getBlue() + t * (to.getBlue() - from.getBlue()));
		return new Color(r, g, b);
	}
}
