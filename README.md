# Fishing Spot Tracker

A [RuneLite](https://runelite.net/) plugin that draws a **pie-timer circle** over fishing spots in Old School RuneScape. The circle empties and changes color as a spot ages, so you can see which spots are close to moving.

[Install it from the RuneLite Plugin Hub](https://runelite.net/plugin-hub/show/fishing-spot-tracker), or search for "Fishing Spot Tracker" in the Plugin Hub inside RuneLite.

![icon](icon.png)

## Features

- **Pie-timer circle** empties as the spot approaches the longest time it can stay in place; a spot can move before the circle is empty
- **Color gradient** shifts from cyan on a new spot to red on an old one; you can change both colors
- **Active fishing color** turns the circle green on the spot you are fishing
- **Newest spot badge** puts a gold star on the spot that appeared most recently
- **Timer text** shows how long ago you first saw each spot, or how long ago it moved if you were there to see it
- **Timer memory** restores a spot's timer when you walk away and come back, as long as the spot is still within its longest possible time; that is about 5 minutes for most spots
- **Separate timers per spot type** cover standard spots, aerial fishing, minnows, sacred eels, infernal eels and anglerfish
- **Sailing support** covers lantern harpooning spots and the spots you fish from a boat; boat spots never move, so turn on Show Static Spots to see them
- **Fish icons and names** can be shown on each spot; the icons come in three sizes
- **Tile highlight** outlines the tile under each spot in the same color as its circle
- **Ignored fish list** hides the fish you don't want to see
- **Minimap dots** mark tracked spots and use the same fresh and expiring colors as the circles
- **Idle notification** alerts you when you stop fishing

## Configuration

### Colors
| Option | Default | Description |
|--------|---------|-------------|
| Fresh Color | Cyan | Circle color when a spot has just appeared |
| Expiring Color | Red | Circle color when a spot is about to move |
| Active Fishing Color | Green | Circle color when you are fishing at a spot |
| Circle Opacity | 128 | Circle opacity, where 0 is transparent and 255 is solid |

### Display
| Option | Default | Description |
|--------|---------|-------------|
| Show Circle | On | Draw the pie-timer circle |
| Circle Radius | 18 | Size of the circle in pixels |
| Stroke Width | 2 | Outline thickness of the circle and tile |
| Fill Circle | On | Fill the circle with a translucent color |
| Show Timer Text | On | Elapsed time above each spot |
| Show Spot Name | Off | Fish name below each spot |
| Show Fish Icon | Off | Fish icon on each spot |
| Fish Icon Size | Large | Small, Medium or Large |
| Show Newest Spot Badge | On | Gold star on the newest spot |
| Highlight Spot Tile | Off | Outline the tile under each spot in the same color as its circle |

### Filtering
| Option | Default | Description |
|--------|---------|-------------|
| Show Static Spots | Off | Show spots that never move, such as karambwan, Tempoross, Resource Area dark crabs, Civitas illa Fortis, The Stranglewood and boat fishing spots |
| Ignored Fish | Empty | Comma-separated fish names to hide, such as `Shrimp, Tuna`; a spot is hidden when all of its fish are ignored |

### Notifications
| Option | Default | Description |
|--------|---------|-------------|
| Idle Notification | Off | Notify you when you stop fishing |

### Minimap
| Option | Default | Description |
|--------|---------|-------------|
| Show Minimap Dots | Off | Show colored dots on the minimap for tracked spots |

## License

BSD 2-Clause. See [LICENSE](LICENSE).
