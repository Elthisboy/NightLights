# Coloured light with shaders

Minecraft's own light has no colour, so the glow of a dyed light is white.
Shader packs with coloured lighting can tint it, if they know which block is
which colour. Tested with Complementary Unbound r5.10.1 (Iris 1.8.8, Fabric 1.21.1).

## Complementary Reimagined / Unbound (r5)

The patch, `complementary-block.properties`, is copied to
`.minecraft/config/nightlights/` the first time you start the game with Night
Lights.

1. Unzip the shader pack into your `shaderpacks` folder (keep the zip if you like).
2. Open `shaders/block.properties` in the unzipped folder and paste the whole
   content of `complementary-block.properties` at the end. Each line replaces
   the pack's line for the candle of that colour and keeps the candles in it,
   so coloured candles still work.
3. In game: Options > Video Settings > Shader Packs, pick the unzipped folder,
   then Shader Pack Settings:
   - Performance > Advanced Color Tracing (Colored Lighting): any value but Off.
   - Features > Colored Candle Lighting: On.

Red, orange, yellow, lime, green, cyan, light blue, blue, purple, magenta and
pink lights cast their own colour. White, grey, black and brown keep the normal
light. The patch only maps blocks of Night Lights; it changes nothing else in
the pack. Do not share the modified pack: share this patch instead.
