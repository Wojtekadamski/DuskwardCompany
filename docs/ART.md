# Original art direction – Duskward Company
The new graphical edition uses original AI-generated bitmap assets prepared specifically for this project and optimized for Android. It is not a copy of existing game artwork. Gameplay, stats, and campaign saves remain unchanged.

| Android asset | Source concept | Layout |
|---|---|---|
| `city_night.webp` | Medieval city at eternal twilight, archive, guard hall, market | 1200×720 |
| `battle_bell.webp` | Moonlit ruins of a clock tower, open cobblestone arena | 1200×720 |
| `hero_atlas.webp` | 24 full-body idle hero sprites, original pixel-art silhouettes | 6×4, 192px cells; hero ID order |
| `enemy_atlas.webp` | Fog stalker, guard, ash whisperer, golem, clockwork guardian, lantern wraith | 3×2, 256px cells |

The generated artwork was composed with the built-in ImageGen tool and prepared as WebP for asset packaging. Transparent atlas cells are bottom aligned. Source prompts describe original dark-fantasy 32-bit pixel-art assets with muted indigo, rust, teal, amber, and gold colors; no lettering, UI, watermarks or imported game art. The city has a cyan archive, crimson guard hall and gold market; the arena is empty so sprites and combat overlays can be drawn together. The hero atlas is ordered by the 24 catalog entries, with weapons and clothing appropriate to each class. Enemy sprites use six distinct types.

The game places unambiguous tappable building areas over the city scene. Character silhouettes, health and stress gauges, target outlines, treasure iconography and hit effects are drawn over the combat arena. Text remains for story, accessibility, stats and action labels. Hero and enemy images are drawn from atlases using shared bitmaps; no full-size bitmap is allocated every frame.
