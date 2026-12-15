"""Page pictures for the CurseForge page: the mod's real textures, flat and front-on, at one whole-number scale on the
banner's dark comb-brown (texkit's `texsheet.page`). Combs and bees are tinted the way the game tints them: a comb's
outer layer by its comb's outer colour and its inner layer by its inner colour; a drone's outline by its species colour
(the base layer stays as drawn). Colours come from the data files, never typed in. Run from the repo root:
    python branding/make_sheets.py   -> branding/sheet_*.png
"""
import glob
import json
import os
import sys
import tempfile

from PIL import Image

sys.path.insert(0, "../_toolkit/texkit")
from texsheet import page  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "branding")
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "complicated_bees", "textures")
GEN = os.path.join(ROOT, "src", "generated", "resources")
DATA = os.path.join(GEN, "data", "complicated_bees", "complicated_bees")
BG = "#241008"
TMP = tempfile.mkdtemp(prefix="cb_sheets_")


def tex(name):
    return os.path.join(TEX, name + ".png")


def rgb(v):
    v = str(v).lstrip("#").zfill(6)
    return tuple(int(v[i:i + 2], 16) for i in (0, 2, 4))


def frame(path):
    im = Image.open(path).convert("RGBA")
    return im.crop((0, 0, im.width, im.width))


def tint(im, c):
    px = [(r * c[0] // 255, g * c[1] // 255, b * c[2] // 255, a) for r, g, b, a in im.getdata()]
    out = Image.new("RGBA", im.size)
    out.putdata(px)
    return out


def layered(name, layers):
    """layers: (texture path, colour or None) bottom first; saved to a temp PNG for the sheet."""
    out = None
    for path, c in layers:
        im = frame(path)
        im = tint(im, c) if c else im
        out = im if out is None else Image.alpha_composite(out, im)
    p = os.path.join(TMP, name + ".png")
    out.save(p)
    return p


def combs():
    files = []
    for f in sorted(glob.glob(os.path.join(DATA, "comb", "*.json"))):
        d = json.load(open(f))
        files.append(layered("comb_" + os.path.basename(f)[:-5], [(tex("item/comb_outer"), rgb(d["outer_color"])),
                                                                  (tex("item/comb_inner"), rgb(d["inner_color"]))]))
    return files


def drones():
    files = []
    for f in sorted(glob.glob(os.path.join(DATA, "species", "*.json"))):
        d = json.load(open(f))
        model = d.get("models", ["complicated_bees:bee/base_drone"])[0].split(":")[1]
        m = json.load(open(os.path.join(GEN, "assets", "complicated_bees", "models", model + ".json")))["textures"]
        l0, l1 = (tex(m[k].split(":")[1]) for k in ("layer0", "layer1"))
        files.append(layered("bee_" + os.path.basename(f)[:-5], [(l0, None), (l1, rgb(d["color"]))]))
    return files


def sheet(name, files, cols, scale):
    page(os.path.join(OUT, "sheet_" + name + ".png"), files, cols, scale, BG)
    print("sheet_" + name, len(files))


if __name__ == "__main__":
    sheet("combs", combs(), 8, 6)
    sheet("bees", drones(), 10, 5)
    sheet("machines", [tex("block/" + n) for n in (
        "bee_nest_side", "apiary_side", "centrifuge_front_on", "generator_front", "honey_generator_front",
        "apid_library_side", "microscope", "bee_sorter_north", "autolyzer_front")], 9, 6)
    mel = ["mellarium_base", "mellarium_temp_unit", "mellarium_frame_housing_1", "mellarium_frame_housing_2",
           "mellarium_frame_housing_3", "mellarium_rain_shield", "mellarium_mutator", "mellarium_hydroregulator",
           "mellarium_energy_cell", "mellarium_skybox", "mellarium_temporal_simulator", "mellarium_output_hatch"]
    gyr = ["gyrofuge_base", "gyrofuge_energy_cell", "gyrofuge_processing_unit", "gyrofuge_speed_unit",
           "gyrofuge_efficiency_unit", "gyrofuge_extraction_unit", "gyrofuge_basic_processing_unit",
           "gyrofuge_advanced_processing_unit", "gyrofuge_basic_speed_unit", "gyrofuge_advanced_speed_unit",
           "gyrofuge_input_hatch", "gyrofuge_output_hatch"]
    sheet("multiblocks", [tex("block/mellarium/" + n) for n in mel] + [tex("block/gyrofuge/" + n) for n in gyr], 12, 5)
    sheet("tools", [tex("item/" + n) for n in (
        "scoop", "meter", "analyzer", "bee_staff", "apiarist_helmet", "apiarist_chestplate", "apiarist_leggings",
        "apiarist_boots", "frame", "waxed_frame", "honeyed_frame", "twisting_frame", "soothing_frame", "cold_frame",
        "hot_frame", "dry_frame", "wet_frame", "deadly_frame", "restrictive_frame", "basic_upgrade", "waxed_upgrade",
        "honeyed_upgrade", "twisted_upgrade", "silky_upgrade", "royal_upgrade", "endenic_upgrade", "withered_upgrade")],
        9, 6)
    sheet("products", [tex("item/" + n) for n in (
        "honey_droplet", "beeswax", "pollen", "propolis", "royal_jelly", "pearl_shard", "exp_drop", "silk_wisp",
        "woven_mesh", "honey_bread", "honey_porkchop", "ambrosia")], 12, 6)
    sheet("building", [tex("block/" + n) for n in (
        "wax_block", "wax_bricks", "smooth_wax", "chiseled_wax", "honeyed_planks", "honeyed_trapdoor")]
        + [tex("item/honeyed_door")], 7, 6)
