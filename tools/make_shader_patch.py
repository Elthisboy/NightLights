"""Genera el parche de block.properties de Complementary para Night Lights.

Cada luz Modern teñida y encendida usa el ID de la vela encendida de su color,
que Complementary ya pinta con "Colored Candle Lighting". Los tintes neutros
(blanco, grises, negro, marron) no se mapean: siguen con la luz normal.
"""
import sys
from pathlib import Path

LIGHTS = [f"modern_light_{i}" for i in range(14)]
CANDLE_ID = {
    "red": 10902, "orange": 10904, "yellow": 10906, "lime": 10908, "green": 10910,
    "cyan": 10912, "light_blue": 10914, "blue": 10916, "purple": 10918,
    "magenta": 10920, "pink": 10922,
}

lines = [
    "# Night Lights: dyed lights cast coloured light (Complementary Reimagined/Unbound r5).",
    "# Paste at the END of shaders/block.properties. Each line replaces the pack's line for the",
    "# candle of that colour and keeps the candles in it. Then enable Colored Lighting + Colored Candle Lighting.",
]
for color, block_id in CANDLE_ID.items():
    candles = f"{color}_candle:lit=true {color}_candle_cake:lit=true"
    states = candles + " " + " ".join(f"nightlights:{b}:activated=true:color={color}" for b in LIGHTS)
    lines.append(f"block.{block_id}={states}")
out = Path(sys.argv[1])
out.parent.mkdir(parents=True, exist_ok=True)
out.write_text("\n".join(lines) + "\n", encoding="utf-8")
print(out, len(lines) - 2, "ids")
