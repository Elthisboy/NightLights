# Arquitectura

Monorepo multiloader basado en el
[MultiLoader-Template](https://github.com/jaredlll08/MultiLoader-Template) de Jared.

```
common/     Todo el codigo de juego. No conoce ningun loader.
fabric/     Entrypoint + registro + creative tab + datagen de Fabric.
neoforge/   Entrypoint + registro + creative tab de NeoForge.
buildSrc/   Convenciones de Gradle compartidas por los tres modulos.
```

## Por que funciona

Los dos loaders usan **Mojang mappings**, asi que una clase de bloque es
literalmente el mismo texto en ambos. Antes Fabric usaba yarn (`World`,
`BlockState.get()`) y NeoForge mojmap (`Level`, `BlockState.getValue()`), y esa
traduccion era el 100% de la duplicacion.

`common` compila contra Minecraft vanilla puro usando ModDevGradle en modo
NeoForm (`neoFormVersion`), sin NeoForge encima. Cada modulo de loader compila
las fuentes de `common` dentro de su propio jar via las configuraciones
`commonJava` / `commonResources`; `common` no se publica como dependencia
aparte, asi que el usuario final instala un solo jar.

## Que va en cada modulo

| | common | fabric | neoforge |
|---|---|---|---|
| Clases de bloques e items | si | no | no |
| Assets y data | si | no | no |
| Registro | no | `init/` | `blocks/`, `items/` |
| Creative tab | no | `ItemGroupInit` | `ModCreativeModeTab` |
| Entrypoint | no | `NightLightsFabric` | `NightLightsNeoForge` |
| Cliente (linterna) | no | `NightLightsClient` | `NightLightsClientNeoForge` |
| Datagen | no | `data/provider/` | no |

## Lo que cada loader hace distinto

`common` no puede conocer ningun loader, asi que hay cosas que se resuelven de
un lado y se guardan en un campo estatico que `common` lee. Los tres casos:

**Registros que `common` necesita usar.** `ModSounds`, `WallSwitchBlockEntity.TYPE`,
`SmartWallSwitchBlockEntity.TYPE` y los serializers de receta son campos que cada
loader completa al registrar: Fabric en un bloque `static`, NeoForge en
`FMLCommonSetupEvent`. `common` los usa sin saber quien los lleno.

**El plugin de Jade se descubre distinto.** En NeoForge alcanza la anotacion
`@WailaPlugin`, que se escanea. En Fabric hay que declararlo ademas como
entrypoint `"jade"` en `fabric.mod.json`, o la clase queda escrita sin que nadie
la llame. Hacen falta las dos cosas, una por lado.

Jade tambien exige una traduccion por cada cosa que el plugin registre
(`config.jade.plugin_nightlights.*`); si falta, tira un `AssertionError` y el
juego se queda sin resource packs.

**El brillo (emissive) son dos implementaciones.** NeoForge lo lee del propio
JSON del modelo, por cara, con `neoforge_data: {block_light: 15, sky_light: 15}`.
Fabric no tiene equivalente: `EmissiveModel` envuelve el modelo ya horneado y
vuelve a emitir sus caras con un material emissive de la API de renderizado.

Para que el lado de Fabric sepa que cara brilla se usa el `tintindex`, el unico
dato por cara que sobrevive al horneado. Por eso significa dos cosas a la vez
(ver `client/TintIndex`):

| tintindex | significa |
|---|---|
| 0 | se tiñe |
| 1 | brilla |
| 2 | se tiñe y brilla |

Los providers de color devuelven blanco en el indice 1, o el tinte de la
carcasa se le subiria encima al panel encendido.

Que caras llevan que marca no se escribe a mano: sale de medir el brillo de la
textura que muestra cada cara. El panel encendido esta casi en blanco y la
carcasa es gris.

## Recursos

- `common/src/main/resources/` — escritos a mano: blockstates, modelos,
  texturas, traducciones (menos `en_us`), `icon.png`.
- `common/src/generated/resources/` — salida del datagen: recetas, loot tables,
  advancements, tags y `en_us.json`. **No editar a mano.**

Los dos directorios se exponen por la configuracion `commonResources` y entran
al jar de los dos loaders.

## Comandos

```bash
./gradlew build              # compila los dos jars
./gradlew :fabric:runClient  # Minecraft con Fabric
./gradlew :neoforge:runClient
./gradlew :fabric:runDatagen # regenera common/src/generated/resources
```

El datagen corre **solo desde Fabric** y escribe en `common`, para que los dos
loaders consuman exactamente los mismos datos. No hay datagen de NeoForge.

## Config

`common/config/NightLightsConfig.java` — un JSON plano leido con el Gson que ya
trae vanilla. Fabric y NeoForge tienen sistemas de config incompatibles, asi que
el mod usa el suyo; lo unico especifico de cada loader es de donde sale la
carpeta (`FabricLoader.getConfigDir()` / `FMLPaths.CONFIGDIR`).

Se escribe en `config/nightlights.json` la primera vez que arranca. Los valores
se acotan a rangos sanos al cargar, asi que un numero absurdo en el archivo no
hace escanear medio mundo.

La opcion que mas importa es `lanternBlockFallback`. Cuando LambDynamicLights no
esta instalado, la linterna ilumina colocando un bloque de luz invisible a los
pies del jugador y moviendolo con el. Funciona, pero escribe bloques en el mundo
del cliente cada vez que el jugador cambia de bloque, y cada escritura fuerza
recalculo de iluminacion y rebuild del chunk. Viene en `true` para no cambiar el
comportamiento de siempre; si se notan tirones al caminar con la linterna,
ponerlo en `false` deja la linterna decorativa.

## Pendientes conocidos

- Siete luces medievales no tienen modelo apagado, asi que se ven encendidas
  aunque esten apagadas. Se arregla con arte (`_off`), no con codigo.
- El Smart Switch comparte modelo y textura con el Wall Switch a proposito: se
  distinguen por el color, no por el arte.
- `EmergencyLight` busca mobs con `getEntitiesOfClass` sobre una AABB de radio
  configurable; corre en `randomTick`, o sea ~1 vez por minuto por bloque.
- Los ~130 modelos de bloque e item son geometria de Blockbench y se escriben a
  mano a proposito. Solo los blockstates que siguen una regla salen por datagen.
