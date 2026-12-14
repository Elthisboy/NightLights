# Changelog

Todas las versiones para Minecraft 1.21.1, en Fabric y NeoForge.

## 1.6.1

- Las luces de piso y de techo vuelven a ir sobre postes de cerca, muros y cadenas, y a colgar debajo de ellos (como el farol vanilla: basta con que el centro del bloque sea firme). Las luces de pared siguen pidiendo una cara entera, como las antorchas.

## 1.6.0

### Luz de colores con shaders

Las luces teñidas ahora pueden dar luz de su propio color con shaders que
soportan luz de colores. En `compat/shaders/` (y en la página del mod) hay un
parche para Complementary Reimagined / Unbound con instrucciones: activar
"Advanced Color Tracing" y "Colored Candle Lighting".

### Compatibilidad para modpacks (todo opcional)

- **Tintes de otros mods:** cualquier item de los tags comunes `c:dyes/<color>`
  tiñe las luces, con clic o en la mesa de crafteo.
- **Pantalla de ajustes en el juego:** desde Mod Menu en Fabric o el botón
  Config de la lista de mods en NeoForge.
- **Energía opcional:** con `requireEnergy` en la config, los interruptores
  necesitan FE (NeoForge) o Team Reborn Energy (Fabric) para mantener sus luces
  prendidas. Viene apagado.
- **Tags:** `nightlights:lights` y `nightlights:dyeable_lights` (bloques e
  items) para datapacks, KubeJS y otros mods.
- **CC:Tweaked:** los interruptores son periféricos (`nightlights_switch`):
  prender, apagar, canal y alcance desde una computadora.
- **Libro guía (Patchouli):** libro + polvo de glowstone da la guía del mod, en
  inglés y español.
- **Create (NeoForge):** la llave levanta las luces y las máquinas no mueven el
  bloque de luz de la linterna. Escenas de Ponder para el interruptor y los
  tintes.

Guía para armadores de modpacks: `compat/MODPACKS.md`.

## 1.5.0

### Linterna portátil con modelo propio

La Portable Lantern ya no usa una textura prestada: ahora es una linterna de
camping en 3D, con base de metal, vidrio que brilla, postes en las esquinas y
asa. Se ve en la mano, en el inventario y tirada en el suelo.

### Tres luces modernas nuevas

- **Modern Light 11, tira LED:** larga y fina, para bordes, escalones y
  muebles. Al teñirla cambia el color de la luz entera, no solo la carcasa.
- **Modern Light 12, foco:** una lata chica con la lente arriba.
- **Modern Light 13, aro:** un cuadrado de luz para techos y pisos.

Las tres se tiñen como las demás modernas y tienen su variante oscura.
Recetas: la tira sale de 3 polvos de glowstone sobre 3 cuarzos (6 tiras), el
foco de pepitas de hierro con un polvo de glowstone (2 focos) y el aro de 4
Modern Light 0 en rombo (2 aros).

### JEI, EMI y REI

Con JEI, EMI o REI instalado ahora se ven las recetas de teñido (cada luz con
cada tinte) y la copia del mando, que antes no aparecían porque no tienen
ingredientes fijos. Los interruptores, el cable, el mando, el sensor y las
luces especiales tienen además una página de información.

### Las medievales se apagan de verdad

La lámpara medieval de vidrio (medieval 4) y los candelabros altos (medieval 11
y 12) seguían brillando aunque estuvieran apagados. Ahora tienen su modelo
apagado, como las demás.

### Arreglos

- La vela, la lámpara de madera y el interruptor aparecían con agua cuando se
  colocaban con comandos o venían en estructuras. Ya no.

## 1.4.0

### Luces de color

Las luces Modern se tiñen con cualquiera de los **16 tintes de vanilla**. Se
puede hacer de dos formas: click derecho sobre la luz ya colocada, o poniendo
la luz y el tinte juntos en la mesa de trabajo, que sirve para pintar un lote
entero sin ir colocando una por una.

Se tiñe la carcasa, no el panel encendido, así el color se ve sin apagar el
brillo. Los tubos de neón son la excepción y se tiñen enteros, porque son luz
de punta a punta.

El color viaja con el item: si rompés la luz y la volvés a poner, sigue del
mismo color. Y no llena el menú creativo: sigue habiendo un solo item por luz.

### Las luces encendidas brillan

La parte encendida ahora se dibuja a brillo pleno. Antes una luz daba luz pero
se dibujaba con la sombra del lugar donde estaba, así que de noche se veía
gris; ahora se ve encendida.

Las velas de cera no cambian: su luz siempre fue la llama.

### Smart Wall Switch

Un interruptor nuevo que hace todo lo que hace el común y suma dos cosas:

- **Encendido en secuencia.** Sus luces se prenden de a una en vez de todas
  juntas, con el retardo que le pongas. Con luces cableadas sigue el orden en
  que las cableaste; sin cable, la onda sale desde el interruptor hacia afuera.
- **Temporizador.** Se acciona solo al amanecer, mediodía, atardecer, noche o
  medianoche. Se elige por separado a qué hora enciende y a qué hora apaga.

Se craftea con un Wall Switch, un reloj arriba y redstone a los lados. También
se tiñe, y ahí solo se pinta la placa.

### Sonidos propios

Las luces y los interruptores dejaron de usar el click de palanca de vanilla y
tienen sonido propio, con subtítulos para quien juega con subtítulos activados.

### Las luces ya no flotan

Ahora piden una cara firme del lado donde se apoyan, igual que una antorcha de
pared. Si después sacás ese bloque, la luz se cae y se dropea como item.

Los neones quedan fuera: el tubo va de piso a techo y las tiras van al ras del
borde, así que se sostienen solos.

> **Ojo con los mundos que ya existen:** una luz que hoy esté flotando se va a
> caer la próxima vez que se actualice un bloque vecino.

### Cable más directo

Con el cable en la mano alcanza **click normal** para entrar en modo cableado y
para conectar cada luz. **Shift+click** sale del modo. Antes hacía falta shift
para todo, que es al revés de como se siente.

Mientras tengas el cable en la mano principal las luces no se encienden al
tocarlas: se entiende que estás cableando. Guardado en la mano secundaria, todo
vuelve a funcionar normal.

### Compatibilidad con otros mods

- **Recetas por tag de material.** Las recetas piden `#c:ingots/iron`,
  `#c:gems/quartz` y demás en vez del item de vanilla, así que el hierro o el
  cobre de otro mod también sirven para craftear.
- **Jade y The One Probe.** Al apuntar una luz o un interruptor se ve su
  estado, circuito, alcance y, en el Smart Switch, el horario y la secuencia.

### Correcciones

- Jade no mostraba nada en Fabric. El plugin estaba escrito pero le faltaba el
  entrypoint, así que nadie lo llamaba.
- Jade mostraba la información duplicada al apuntar un Wall Switch.
- Con Jade instalado el juego se quedaba sin resource packs por una traducción
  faltante.
- El brillo no se activaba nunca en Fabric por pedir el renderer demasiado
  temprano.

---

## 1.3.0

Primera versión del monorepo: Fabric y NeoForge salen del mismo código.
