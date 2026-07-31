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
- `EmergencyLight` busca mobs con `getEntitiesOfClass` sobre una AABB de radio
  configurable; corre en `randomTick`, o sea ~1 vez por minuto por bloque.
- Los ~130 modelos de bloque e item son geometria de Blockbench y se escriben a
  mano a proposito. Solo los blockstates que siguen una regla salen por datagen.
