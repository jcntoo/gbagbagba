# CraftBoy Devace (Fabric, Minecraft 26.4)

## 1. Compilar el .jar
**Sin instalar nada:** crea un repositorio en GitHub, sube el contenido de esta carpeta
(incluida la carpeta oculta `.github`), abre la pestaña **Actions**, ejecuta "Compilar mod"
y descarga el artefacto `craftboy-devace`.

**En tu PC:** instala el JDK 25, abre una terminal en esta carpeta y ejecuta
`gradlew.bat build` (Windows) o `./gradlew build` (Mac/Linux). El .jar queda en `build/libs`
(usa el que NO termina en `-sources`).

## 2. Instalar
1. Instala Fabric Loader (0.20.1 o superior) para Minecraft 26.4.
2. Copia en `mods` el .jar del mod y Fabric API para 26.4.
3. Arranca el juego una vez: se crean `mods/roms`, `mods/roms/core` y `mods/roms/saves`.

## 3. Añadir el emulador (núcleo mGBA)
Descarga el núcleo libretro de mGBA para tu sistema desde https://buildbot.libretro.com/nightly/
(carpeta de tu sistema y arquitectura, subcarpeta `latest`), descomprímelo y déjalo en `mods/roms/core`:
`mgba_libretro.dll` (Windows), `mgba_libretro.so` (Linux) o `mgba_libretro.dylib` (Mac).
Si ya usas RetroArch, puedes copiarlo de su carpeta `cores`.
Es código nativo: descárgalo solo de la web oficial.

## 4. Jugar
- Pega tus ROMs (`.gba`, `.gbc`, `.gb`, sin comprimir) en `mods/roms`.
- Fabricación (mesa de trabajo), o búscala en la pestaña creativa de Herramientas:

      tinte morado | panel de cristal | tinte morado
      lingote de hierro | redstone    | lingote de hierro
      tinte morado | tinte morado     | tinte morado

- Al tenerla en la mano se enciende. Con la otra mano vacía se sostiene con las dos, como un mapa.
- Clic derecho: modo enfoque. Elige el juego en la propia pantalla (flechas y X).

| Consola | Tecla |
|---|---|
| Cruceta | Flechas |
| A / B | X / Z |
| L / R | A / S |
| Start / Select | Intro / Retroceso |
| Guardar / cargar estado | F5 / F8 |
| Menú de juegos | M |
| Salir del enfoque | I |

La consola sigue encendida mientras la tengas en las manos; al guardarla se apaga y se guarda la partida.
Las teclas se cambian en Opciones > Controles.
Las partidas se guardan en `mods/roms/saves`.
