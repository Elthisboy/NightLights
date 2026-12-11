# Plan del port a Minecraft 26.x

Rama: `port/26.x`. La version estable de 1.21.1 queda en `refactor/mojang-mappings`,
etiquetada como `v1.4.0`.

Este documento se escribio **antes** de empezar el port, mirando el jar de
vanilla 26.2. Lo que dice sobre 1.21.1 esta verificado; lo que dice sobre 26.x
esta marcado como comprobado o como suposicion.

## Lo que ya se verifico

Comparando `minecraft_26.2_client.jar` contra lo que usa el mod hoy:

| | estado |
|---|---|
| Modelos de bloque (`elements`/`faces`/`uv`/`tintindex`) | **igual**, no se tocan |
| Blockstates (`variants`, `multipart`) | **igual** |
| Texturas | **igual** |
| Modelos de item | **cambian**: 26.x suma `assets/<ns>/items/*.json` |

Los ~104 modelos de bloque y los 41 blockstates son el grueso del trabajo
artistico del mod y sobreviven tal cual. Eso es lo que hace viable el port.

## Lo que hay que rehacer

### Definiciones de item (45 archivos, mecanico)

26.x separa "que item es" de "que modelo tiene". Ahora hace falta un archivo
por item en `assets/nightlights/items/`, ademas del modelo de siempre:

```json
{ "model": { "type": "minecraft:model", "model": "nightlights:item/modern_light_0" } }
```

Se pueden generar con un script desde la lista de items, igual que se hizo con
las marcas de emissive. No se escriben a mano.

### El pegamento en Java (67 clases, tedioso pero acotado)

- `common` 41 clases, `fabric` 17, `neoforge` 9.
- Solo dos clases de `common` tocan `net.minecraft.client`: `BlockInfoOverlay` y
  `WallSwitchScreen`. Todo el resto es logica de juego pura.
- El metodo es leer errores del compilador, no repensar el mod.

### El emissive de Fabric (lo unico con riesgo real)

`fabric/client/EmissiveModel` envuelve el modelo horneado y vuelve a emitir sus
caras con un material emissive. Dos cosas cambiaron:

- La API de renderizado de Fabric se renombro entera:
  `net.fabricmc.fabric.api.renderer.v1` pasa a `net.fabricmc.fabric.api.client.renderer.v1`.
- El sistema de modelos horneados de vanilla cambio, asi que `ForwardingBakedModel`
  y `emitBlockQuads` ya no son lo que eran.

Hay que reescribirlo. Lo que **no** hay que rehacer es decidir que cara brilla:
eso vive en el JSON (`tintindex` 1 y 2, ver `client/TintIndex`) y no depende de
la version.

El lado de NeoForge deberia aguantar, porque el brillo sale de `neoforge_data`
en el propio modelo. **Suposicion, hay que confirmarla**: verificar que NeoForge
para 26.x siga leyendo `neoforge_data` con `block_light` / `sky_light`.

## Correcciones al plan, salidas de hacer el paso 1

Esta seccion se escribio **despues** de subir las versiones. Todo lo de aca esta
verificado contra el manifest de Mojang, los maven de cada loader o el jar.

### 26.x viene sin ofuscar

Es el cambio de fondo, y no estaba en el plan. Tres comprobaciones que coinciden:

- El manifest de 26.2 ya no trae `client_mappings` ni `server_mappings`. 1.21.1 si.
- El `config.json` de NeoForm `26.2-2` perdio los pasos `downloadMappings`,
  `mergeMappings` y `rename`: va de descargar a decompilar y parchear.
- En el jar de 26.2 hay 10888 entradas bajo `net/minecraft/` con nombres reales
  (`AbstractBannerBlock.class`) y ninguna clase suelta en la raiz.

Para el mod es buena noticia: lo que ARCHITECTURE.md explica como una decision
del proyecto ("los dos loaders usan Mojang mappings") ahora es simplemente como
es Minecraft. Pero rompe el build de Fabric, porque `officialMojangMappings()`
falla con `Failed to find official mojang mappings for 26.2`.

La forma correcta salio del `fabric-example-mod` oficial, que ya esta en 26.2:
sin bloque `mappings`, y `implementation` en vez de `modImplementation`. Si no
hay ofuscacion, no hay nada que remapear. El plugin tambien cambio de id, de
`fabric-loom` a `net.fabricmc.fabric-loom`.

### Java 25 y el daemon de Gradle

El manifest de 26.2 pide Java 25 (`javaVersion.majorVersion`), contra 21 en
1.21.1. Loom exige ademas que el **daemon** de Gradle corra en 25, no solo el
toolchain de compilacion, asi que hace falta `gradle/gradle-daemon-jvm.properties`
y el wrapper en Gradle 9.6.1 (8.11.1 no maneja toolchains de 25).

### Dos integraciones opcionales no sobreviven igual

- **The One Probe no tiene build para 26.x.** Lo ultimo publicado es
  `1.21_neo-12.0.8`, para 1.21.1. No hay forma de compilar contra el. Queda
  fuera del port: `neoforge/compat/TopPlugin.java` y sus usos en
  `NightLightsClientNeoForge.java`. Es una perdida real de funcionalidad
  respecto de la lista de "Estado de partida"; Jade si sobrevive, asi que el
  tooltip no queda en cero.
- **Jade dejo de publicar igual por loader**: para 26.2, fabric va por `26.2.10`
  y neoforge se quedo en `26.2.8`. Por eso ahora son dos propiedades.

### Lo demas

- **Parchment no publico nada para 26.x** (el maven se corta en
  `parchment-1.21.11`). Se saco de los tres modulos. Se pierden nombres de
  parametros en el entorno de desarrollo, nada del mod.
- **NeoForge para 26.2 esta en beta**: `26.2.0.41-beta`. Su pom confirma
  FancyModLoader 11.x, asi que `neoforge_loader_version_range` pasa de `[4,)`
  a `[11,)`.
- Loom 1.17 arrastra `net.fabricmc.unpick`, que es un **subgrupo**: el filtro
  `includeGroup('net.fabricmc')` de `settings.gradle` no lo cubria y habia que
  pasarlo a `includeGroupAndSubgroups`.

## Orden sugerido

1. **Que compile el andamio.** Subir `minecraft_version`, `neo_form_version`,
   `neoforge_version`, `fabric_version`, `fabric_loader_version`, parchment y
   los plugins de Gradle. Sin tocar codigo todavia. Objetivo: que Gradle
   resuelva dependencias, aunque el codigo no compile.
2. **`common` compila.** Es el 60% de las clases y no depende de ningun loader,
   asi que es el mejor lugar para empezar. `./gradlew :common:compileJava` y
   avanzar por la lista de errores.
3. **Los dos loaders compilan.** Registros, entrypoints, creative tab.
   Ojo con `ModSounds`, los `TYPE` de los BlockEntity y los serializers de
   receta: son campos estaticos que cada loader completa (ver ARCHITECTURE.md).
4. **Datagen.** Correr `:fabric:runDatagen` y comparar la salida contra la de
   1.21.1. Los diffs esperados son de formato, no de contenido.
5. **Definiciones de item.** Generar los 45 archivos con script.
6. **Arrancar el cliente y leer el log.** El indicador que sirve es
   `missing model`: hoy son 0 y tiene que volver a 0.
7. **Reescribir el emissive de Fabric.**
8. **Probar los dos loaders en el juego.** Lo de hoy demostro que compilar no
   alcanza: los dos bugs de Jade y el del emissive solo aparecieron jugando.

## Cosas que no hay que perder de vista

- **Verificar antes de escribir.** Los dos aciertos de hoy salieron de mirar las
  fuentes parcheadas de NeoForge y el jar de Jade antes de escribir codigo, en
  vez de suponer.
- **El log dice mas que la pantalla.** `missing model`, `AssertionError` de Jade
  y el aviso de renderer no se ven jugando, pero rompen cosas.
- **Un warning por modelo faltante es un blockstate incompleto.** Minecraft
  valida todos los estados posibles al cargar recursos, no solo los que existen
  en el mundo.
- **No hace falta paridad con 1.21.1.** Esa version ya esta terminada.

## Estado de partida

Todo esto anda y esta probado en 1.21.1, en los dos loaders:

luces teñibles con los 16 tintes · emissive en la parte encendida · Smart Wall
Switch con secuencia y horario · sonidos propios · soporte de bloques · cable
con click normal · recetas por tags · Jade y The One Probe · pantalla de
configuracion del switch · canales · Control · sensor de luz · luz de
emergencia · luz regulable.
