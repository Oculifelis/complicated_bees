# Complicated Bees data

Most of what Complicated Bees does comes from datapack files. A datapack can change any of them with no code:
add a species, change what a comb gives in the centrifuge, add a mutation, move nests to other biomes, or
retune frames and machine upgrades. The files in the jar are the defaults. A file in a datapack at the same path
replaces the shipped one, and a new file adds to the set.

## What packs can change

| Path | What it controls |
|---|---|
| `data/complicated_bees/complicated_bees/species/<id>.json` | Each species: colour, its default genome (every gene's value and dominance, such as temperature, humidity, lifespan, productivity, fertility, territory, effect and flower), and its products and specialty products. |
| `data/complicated_bees/complicated_bees/comb/<id>.json` | Combs and their colours. |
| `data/complicated_bees/complicated_bees/flower/<id>.json` | Flower types: the blocks or tags a bee accepts as its flower. |
| `data/complicated_bees/recipe/mutation/*.json` | Mutations: two parent species, the result, the chance, and conditions. |
| `data/complicated_bees/recipe/centrifuge/*.json` | Centrifuge outputs for combs and other inputs. |
| `data/complicated_bees/recipe/honey_generator/`, `hydroregulator/`, `mutator/`, `temp_unit/` | Fuels and the climate and mutation changes each Mellarium part gives per item. |
| `data/complicated_bees/data_maps/item/frame_modifier.json` | Frame stats: `productivity`, `lifespan`, `territory`, `mutation` (multipliers, 1 is no change), `temperature` and `humidity` shifts (`up_1`, `down_2`, ...), and `sky_override`, `rain_override`, `sleep_override`. Any item listed here works as its frame value when the item is a frame. |
| `data/complicated_bees/data_maps/item/upgrade_modifier.json` | Machine upgrade stats: `speed`, `efficiency`, `output` (multipliers) and `processing` (extra items per operation). |
| `data/complicated_bees/neoforge/biome_modifier/*.json`, `worldgen/` | Where wild nests spawn and the trees and features that carry them. |
| `data/complicated_bees/loot_table/` | Block drops. |
| `data/complicated_bees/tags/item/*.json`, `tags/block/*.json` | Frames, combs, scoop tools, analyzer fuel, flowers and the blocks a Mellarium accepts. |

Data map files merge across packs, so a pack only needs the entries it changes:

```json
{ "values": { "complicated_bees:waxed_frame": { "productivity": 2.0 } } }
```

## Fixed at startup

Genes, bee effects and items are registered in code and cannot be added by a pack. A species can use any
registered effect and gene value.

## Tested

The Career Bees server self test loads this jar with a small mod that overrides the plain frame's productivity in
`frame_modifier`, and requires the frame to use the new value, besides checking that the shipped frame and upgrade
maps load.
