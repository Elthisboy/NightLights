"""Genera el libro guia de Patchouli (opcional) de Night Lights, en ingles y español.

Uso: python make_book.py <raiz del proyecto night_lights_1.21>
"""
import json
import sys
from pathlib import Path

ROOT = Path(sys.argv[1])
RES = ROOT / "common/src/main/resources"
BOOK = "guide"
NL = "nightlights:"

CATEGORIES = [
    # id, icon, sortnum, (en name, en desc), (es name, es desc)
    ("lights", NL + "modern_light_0", 0,
     ("Lights", "Every light in the mod and how to colour it."),
     ("Luces", "Todas las luces del mod y cómo teñirlas.")),
    ("control", NL + "wall_switch", 1,
     ("Switches and control", "Turn many lights on and off at once."),
     ("Interruptores y control", "Encender y apagar muchas luces a la vez.")),
    ("automation", NL + "light_sensor", 2,
     ("Automatic lights", "Lights that switch themselves."),
     ("Luces automáticas", "Luces que se encienden solas.")),
    ("compat", "minecraft:book", 3,
     ("Other mods", "Shaders, modpacks and optional mods."),
     ("Otros mods", "Shaders, modpacks y mods opcionales.")),
]


def text(t):
    return {"type": "patchouli:text", "text": t}


def spot(item, t, title=None):
    p = {"type": "patchouli:spotlight", "item": item, "text": t}
    if title:
        p["title"] = title
    return p


# --no-recipes: desde 1.21.2 el cliente no recibe las recetas y Patchouli no puede
# dibujarlas; la pagina muestra el objeto (la receta sigue en el libro de recetas y JEI/EMI)
NO_RECIPES = "--no-recipes" in sys.argv


def craft(recipe, t=None):
    if NO_RECIPES:
        p = {"type": "patchouli:spotlight", "item": NL + recipe}
        if t:
            p["text"] = t
        return p
    p = {"type": "patchouli:crafting", "recipe": NL + recipe}
    if t:
        p["text"] = t
    return p


# id, category, icon, sortnum, en (name, pages), es (name, pages)
ENTRIES = [
    ("modern_lights", "lights", NL + "modern_light_13", 0,
     ("Modern lights", [
         text("Modern lights are flat panels, strips and spots for walls, floors and ceilings. "
              "$(br2)Right-click a light to turn it on or off. Most can be wired to a $(l:control/wall_switch)Wall Switch$()."),
         craft("modern_light_0"),
         spot(NL + "modern_light_0_dark", "Every modern light also comes in a $(bold)dark$() frame for darker builds."),
     ]),
     ("Luces modernas", [
         text("Las luces modernas son paneles, tiras y focos para paredes, pisos y techos. "
              "$(br2)Clic derecho sobre una luz para encenderla o apagarla. Casi todas se pueden manejar con un $(l:control/wall_switch)Interruptor$()."),
         craft("modern_light_0"),
         spot(NL + "modern_light_0_dark", "Cada luz moderna tiene también un marco $(bold)oscuro$() para construcciones oscuras."),
     ])),
    ("dyeing", "lights", "minecraft:red_dye", 1,
     ("Colours", [
         text("Modern lights can be dyed. Click a placed light with any dye, or craft the light with a dye. "
              "$(br2)Dyes from other mods work too, as long as they are in the common dye tags."),
         spot(NL + "modern_light_13", "The light itself stays white in vanilla. With a shader pack that supports coloured light, "
              "the glow takes the colour too: see $(l:compat/shaders)Coloured light$()."),
     ]),
     ("Colores", [
         text("Las luces modernas se pueden teñir. Hacé clic sobre la luz colocada con cualquier tinte, o crafteala junto a un tinte. "
              "$(br2)También sirven los tintes de otros mods, si están en los tags comunes de tintes."),
         spot(NL + "modern_light_13", "En vanilla la luz que emite sigue siendo blanca. Con un shader que soporte luz de colores, "
              "el brillo también toma el color: mirá $(l:compat/shaders)Luz de colores$()."),
     ])),
    ("medieval_lights", "lights", NL + "medieval_light_1", 2,
     ("Medieval lights", [
         text("Lanterns, chandeliers and candles for older builds. "
              "$(br2)Candle lights are lit with flint and steel, and switches don't affect them."),
         craft("medieval_light_1"),
         spot(NL + "wooden_lamp_green", "Wooden lamps come in green, red and blue."),
     ]),
     ("Luces medievales", [
         text("Faroles, candelabros y velas para construcciones antiguas. "
              "$(br2)Las velas se encienden con mechero y los interruptores no las afectan."),
         craft("medieval_light_1"),
         spot(NL + "wooden_lamp_green", "Las lámparas de madera vienen en verde, rojo y azul."),
     ])),
    ("dimmable", "lights", NL + "dimmable_light", 3,
     ("Dimmable light", [
         spot(NL + "dimmable_light", "Right-click to step through 4 brightness levels. Sneak-click to turn it off."),
         craft("dimmable_light"),
     ]),
     ("Luz regulable", [
         spot(NL + "dimmable_light", "Clic derecho para pasar por 4 niveles de brillo. Agachado y clic para apagarla."),
         craft("dimmable_light"),
     ])),
    ("lantern", "lights", NL + "lantern", 4,
     ("Portable lantern", [
         spot(NL + "lantern", "Hold it to light your way. With LambDynamicLights the light follows you smoothly; "
              "without it, the lantern places an invisible light block at your feet."),
     ]),
     ("Linterna portátil", [
         spot(NL + "lantern", "Llevala en la mano para alumbrar el camino. Con LambDynamicLights la luz te sigue suave; "
              "sin él, la linterna pone un bloque de luz invisible a tus pies."),
     ])),
    ("wall_switch", "control", NL + "wall_switch", 0,
     ("Wall switch", [
         text("Right-click a wall switch to toggle every light around it. "
              "$(br2)Sneak-click to open its settings: range, channel, redstone and a delay to light them one by one."),
         craft("wall_switch"),
         text("$(bold)Channels$(): give a light a channel by sneak-clicking it, then set the same channel on the switch. "
              "The switch only controls lights on that channel."),
     ]),
     ("Interruptor", [
         text("Clic derecho sobre el interruptor para prender o apagar todas las luces cercanas. "
              "$(br2)Agachado y clic abre sus ajustes: alcance, canal, redstone y una demora para encenderlas una por una."),
         craft("wall_switch"),
         text("$(bold)Canales$(): agachado y clic sobre una luz le cambia el canal; poné el mismo canal en el interruptor "
              "y solo manejará las luces de ese canal."),
     ])),
    ("smart_switch", "control", NL + "smart_wall_switch", 1,
     ("Smart wall switch", [
         spot(NL + "smart_wall_switch", "Works like a wall switch, and you can give it a time of day to turn its lights on and off by itself."),
         craft("smart_wall_switch"),
     ]),
     ("Interruptor inteligente", [
         spot(NL + "smart_wall_switch", "Funciona como un interruptor, y además le podés poner una hora para prender y apagar sus luces solo."),
         craft("smart_wall_switch"),
     ])),
    ("cable", "control", NL + "cable", 2,
     ("Wiring cable", [
         text("Pick exactly which lights a switch controls. Right-click a switch with the cable, then click each light. "
              "Sneak-click to stop wiring. $(br2)Wired switches ignore channel and range."),
         craft("cable"),
     ]),
     ("Cable", [
         text("Elegí exactamente qué luces maneja un interruptor. Clic derecho al interruptor con el cable y después a cada luz. "
              "Agachado y clic para terminar. $(br2)Un interruptor cableado ignora el canal y el alcance."),
         craft("cable"),
     ])),
    ("control_item", "control", NL + "control", 3,
     ("Control", [
         text("A remote for your lights. Sneak-click a light to add or remove it, then right-click anywhere to turn them all on or off. "
              "Sneak-click the air to empty it."),
         craft("control"),
     ]),
     ("Control", [
         text("Un control remoto para tus luces. Agachado y clic sobre una luz la agrega o la quita; después clic derecho en cualquier lado "
              "para prenderlas o apagarlas. Agachado y clic al aire lo vacía."),
         craft("control"),
     ])),
    ("light_sensor", "automation", NL + "light_sensor", 0,
     ("Light sensor", [
         text("Turns nearby lights on by itself. Sneak-click to switch between $(bold)night$() (sky light) and $(bold)darkness$() "
              "(any dark place, like caves)."),
         craft("light_sensor"),
     ]),
     ("Sensor de luz", [
         text("Prende solo las luces cercanas. Agachado y clic cambia entre $(bold)noche$() (luz del cielo) y $(bold)oscuridad$() "
              "(cualquier lugar oscuro, como cuevas)."),
         craft("light_sensor"),
     ])),
    ("emergency_light", "automation", NL + "emergency_light", 1,
     ("Emergency light", [
         text("Turns itself on when hostile mobs come near. Sneak-click to switch to manual."),
         craft("emergency_light"),
     ]),
     ("Luz de emergencia", [
         text("Se enciende sola cuando se acercan mobs hostiles. Agachado y clic la pasa a modo manual."),
         craft("emergency_light"),
     ])),
    ("shaders", "compat", "minecraft:glowstone", 0,
     ("Coloured light", [
         text("Minecraft light has no colour. Shader packs with coloured lighting can tint the glow of dyed lights. "
              "$(br2)For Complementary, the mod's download page has a small patch for the pack's block list, with instructions."),
     ]),
     ("Luz de colores", [
         text("La luz de Minecraft no tiene color. Los shaders con luz de colores pueden teñir el brillo de las luces teñidas. "
              "$(br2)Para Complementary, la página del mod tiene un pequeño parche para la lista de bloques del pack, con instrucciones."),
     ])),
    ("other_mods", "compat", "minecraft:book", 1,
     ("Optional mods", [
         text("Everything here is optional. $(li)$(bold)Mod Menu$(): settings screen on Fabric. "
              "$(li)$(bold)Jade / The One Probe$(): light state when you look at it. "
              "$(li)$(bold)JEI, EMI, REI$(): dye recipes. $(li)$(bold)Create$(): the wrench picks up lights, and Ponder scenes explain switches and dyes. "
              "$(li)$(bold)LambDynamicLights$(): smooth lantern light. $(li)$(bold)CC:Tweaked$(): computers control wall switches."),
         text("Tech packs can turn on $(bold)Switches need energy$() in the settings: switches then take FE and turn off when empty."),
     ]),
     ("Mods opcionales", [
         text("Todo esto es opcional. $(li)$(bold)Mod Menu$(): pantalla de ajustes en Fabric. "
              "$(li)$(bold)Jade / The One Probe$(): estado de la luz al mirarla. "
              "$(li)$(bold)JEI, EMI, REI$(): recetas de tintes. $(li)$(bold)Create$(): la llave levanta las luces, y las escenas de Ponder explican interruptores y tintes. "
              "$(li)$(bold)LambDynamicLights$(): luz de linterna suave. $(li)$(bold)CC:Tweaked$(): las computadoras manejan los interruptores."),
         text("Los packs técnicos pueden activar $(bold)Interruptores con energía$() en los ajustes: los interruptores toman FE y se apagan sin energía."),
     ])),
]


def write(path: Path, data) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


write(RES / f"data/nightlights/patchouli_books/{BOOK}/book.json", {
    "name": "book.nightlights.guide.name",
    "landing_text": "book.nightlights.guide.landing",
    "subtitle": "book.nightlights.guide.subtitle",
    "use_resource_pack": True,
    "i18n": True,
    "book_texture": "patchouli:textures/gui/book_brown.png",
    "model": "patchouli:book_brown",
    "show_progress": False,
})

assets = RES / f"assets/nightlights/patchouli_books/{BOOK}"
for lang, li in (("en_us", 0), ("es_es", 1)):
    for cid, icon, sort, en, es in CATEGORIES:
        name, desc = (en, es)[li]
        write(assets / lang / "categories" / f"{cid}.json",
              {"name": name, "description": desc, "icon": icon, "sortnum": sort})
    for eid, cat, icon, sort, en, es in ENTRIES:
        name, pages = (en, es)[li]
        write(assets / lang / "entries" / cat / f"{eid}.json",
              {"name": name, "icon": icon, "category": NL + cat, "sortnum": sort, "pages": pages})
print("book written:", len(CATEGORIES), "categories,", len(ENTRIES), "entries")
