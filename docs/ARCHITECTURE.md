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

## Pendientes conocidos

- El fallback de luz de la linterna escribe bloques en el `Level` del cliente en
  cada cambio de posicion; fuerza recalculo de iluminacion y rebuild de chunk.
  Ver el TODO en `NightLightsClient` / `NightLightsClientNeoForge`.
- `WallSwitch` y `LightSensor` recorren cubos de 11³ y 17³ posiciones.
- Hay ~19 clases de luz que solo difieren en 6 numeros de `VoxelShape`; el plan
  es reemplazarlas por una clase + una tabla de datos.
