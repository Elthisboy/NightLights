"""Escribe los esquemas (.nbt) de las escenas de Ponder de Night Lights.

Ponder (el de Create) muestra cada escena sobre una estructura guardada en
assets/nightlights/ponder/<escena>.nbt. Este script la arma sin abrir el juego.

Uso: python tools/make_ponder_schematics.py
"""
import gzip
import io
import struct
from pathlib import Path

OUT = Path(__file__).resolve().parent.parent / "common/src/main/resources/assets/nightlights/ponder"
DATA_VERSION = 3955  # Minecraft 1.21.1

END, INT, STRING, LIST, COMPOUND = 0, 3, 8, 9, 10


def _str(buf: io.BytesIO, s: str) -> None:
    b = s.encode("utf-8")
    buf.write(struct.pack(">H", len(b)) + b)


def _payload(buf: io.BytesIO, tag: int, value) -> None:
    if tag == INT:
        buf.write(struct.pack(">i", value))
    elif tag == STRING:
        _str(buf, value)
    elif tag == LIST:
        item_tag, items = value
        buf.write(struct.pack(">bi", item_tag if items else END, len(items)))
        for it in items:
            _payload(buf, item_tag, it)
    elif tag == COMPOUND:
        for name, (t, v) in value.items():
            buf.write(struct.pack(">b", t))
            _str(buf, name)
            _payload(buf, t, v)
        buf.write(b"\x00")


def structure(size: tuple[int, int, int], blocks: dict[tuple[int, int, int], tuple[str, dict]]) -> bytes:
    palette: list[tuple[str, dict]] = []
    entries = []
    for pos, state in sorted(blocks.items(), key=lambda kv: (kv[0][1], kv[0][2], kv[0][0])):
        key = (state[0], tuple(sorted(state[1].items())))
        keys = [(p[0], tuple(sorted(p[1].items()))) for p in palette]
        if key not in keys:
            palette.append(state)
            keys.append(key)
        entries.append({"pos": (LIST, (INT, list(pos))), "state": (INT, keys.index(key))})
    pal = []
    for name, props in palette:
        c = {"Name": (STRING, name)}
        if props:
            c["Properties"] = (COMPOUND, {k: (STRING, v) for k, v in props.items()})
        pal.append(c)
    root = {
        "DataVersion": (INT, DATA_VERSION),
        "size": (LIST, (INT, list(size))),
        "palette": (LIST, (COMPOUND, pal)),
        "blocks": (LIST, (COMPOUND, entries)),
        "entities": (LIST, (COMPOUND, [])),
    }
    buf = io.BytesIO()
    buf.write(struct.pack(">b", COMPOUND))
    _str(buf, "")
    _payload(buf, COMPOUND, root)
    return gzip.compress(buf.getvalue(), mtime=0)


def plate(size: int) -> dict:
    return {(x, 0, z): ("minecraft:smooth_stone", {}) for x in range(size) for z in range(size)}


def light(color: str = "white") -> tuple[str, dict]:
    return ("nightlights:modern_light_0", {"activated": "false", "channel": "0", "color": color,
                                           "facing": "up", "waterlogged": "false"})


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)

    # Escena 1: un interruptor en el medio y cuatro luces alrededor
    blocks = plate(5)
    for p in [(0, 1, 0), (4, 1, 0), (0, 1, 4), (4, 1, 4)]:
        blocks[p] = light()
    blocks[(2, 1, 2)] = ("nightlights:wall_switch", {"activated": "false", "channel": "0", "facing": "up",
                                                     "powered": "false", "waterlogged": "false"})
    (OUT / "wall_switch.nbt").write_bytes(structure((5, 2, 5), blocks))

    # Escena 2: tres luces para teñir
    blocks = plate(5)
    for x in (1, 2, 3):
        blocks[(x, 1, 2)] = ("nightlights:modern_light_0", {**light()[1], "activated": "true"})
    (OUT / "dyeing.nbt").write_bytes(structure((5, 2, 5), blocks))
    print("ponder schematics written to", OUT)


if __name__ == "__main__":
    main()
