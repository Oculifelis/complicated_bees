---
title: Bee Sorter
chapter: machines
icon: complicated_bees:bee_sorter
order: 0
items: complicated_bees:bee_sorter
unlock: complicated_bees:guide/complicated_bees/recipes/misc/bee_sorter
---
# Bee Sorter

{{item complicated_bees:bee_sorter}}

The Bee Sorter is able to classify and sort bees that get piped into it.

It can accept items from any side, taking them into its single-slot buffer, and will automatically output that item to any sides that have filters configured to match the item, following a few rules explained on the next pages:

Brain in a box

### Bee Sorter

{{item complicated_bees:bee_sorter}}

Crafting grid, from the top down.

- Honeyed Planks · Hopper · Honeyed Planks
- Propolis · Comparator · Propolis
- Honeyed Planks · Diamond · Honeyed Planks

Each side of the block has a color on it - interact with the block to open the GUI.

On the left, you have type filters - click these to swap between drone, princess, queen, any bee, non-bee, and no items allowed.

The remaining six slots on each row are species filters, where 0 is the primary and 1 is the secondary. You can set these by left/right clicking the slot with a bee or dragging from a recipe browser.

## Bee Nests

{{image complicated_bees:textures/gui/patchouli/machines/bee_sorter.png 128x128}}

A side is selected based on how specific the filter is...

...for example, the bee sorter configured on the last page will output any Forest-Plains drones to the white side, other drones with Forest as the primary species to the black side, and any other drones will be split randomly between the red and blue sides.

By default, the sorter auto-exports - you can disable this with redstone.
