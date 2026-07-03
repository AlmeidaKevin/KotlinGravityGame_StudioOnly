# Kotlin Gravity Ball Game

Proyecto Android Studio en Kotlin para una clase taller de sensores.

## Qué hace

- Usa el acelerómetro del celular.
- Mueve una bolita (púrpura claro, 50% más grande que la original) con la inclinación del dispositivo.
- Pantalla de inicio con el nombre del juego, instrucciones y 3 botones: **Niveles**, **Continuar/Jugar** y **Salir**.
- 10 niveles con obstáculos generados aleatoriamente y dificultad creciente: barras fijas, barras que se mueven en patrón lineal, obstáculos que orbitan y medios círculos de púas pegados a los bordes.
- Pantalla de niveles: muestra los niveles ya superados para volver a jugarlos (sin que sume puntaje) y un botón para volver a inicio.
- Botón de pausa dentro del juego que regresa a inicio dejando la partida exactamente en el mismo instante; "Continuar" la retoma tal cual, incluida la pantalla de "ganaste" si no habías avanzado de nivel.
- Puntaje (+100 por cada punto verde atrapado, empieza en 0 en cada nivel), vidas (3 por nivel), coordenadas X/Y de la bolita junto a "Vidas:", y penalización de 10 puntos (sin bajar de 0) al chocar con un obstáculo, lo que además reinicia el nivel.
- Pantalla de "¡Felicidades, ganaste!" con botones para repetir el nivel o pasar al siguiente.
- La bolita nunca sale de los bordes de la pantalla.
- Progreso guardado con SharedPreferences (persiste aunque cierres la app).
- No usa dependencias externas para facilitar la compilación (todas las pantallas se construyen con vistas nativas de Android, sin XML de layout).

## Cómo abrirlo en Android Studio

1. Descomprime el ZIP.
2. Abre Android Studio.
3. Selecciona **File > Open**.
4. Elige la carpeta `KotlinGravityGame`.
5. Espera a que Android Studio sincronice Gradle.
6. Conecta un celular Android con depuración USB activada.
7. Presiona **Run**.

## Cómo generar APK

En Android Studio:

```bash
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

El APK debug se genera normalmente en:

```bash
app/build/outputs/apk/debug/app-debug.apk
```

## Configuración técnica

- Kotlin
- Android Gradle Plugin 8.7.3
- Kotlin Plugin 2.0.21
- compileSdk 35
- targetSdk 35
- minSdk 24
- Java 17

## Archivos principales

```text
app/src/main/java/com/epn/gravitygame/
├── MainActivity.kt         # Navegación entre pantallas, sensores, overlay de victoria
├── GameView.kt             # Lógica y dibujo del juego (niveles, vidas, puntaje, pausa)
├── Ball.kt                 # La bolita (color púrpura claro, tamaño 1.5x)
├── Target.kt                # Punto verde a atrapar
├── GameObstacle.kt         # Barras fijas, obstáculos con patrón de movimiento, orbitales y púas
├── LevelFactory.kt         # Generación aleatoria de obstáculos por nivel (dificultad creciente)
├── GameProgress.kt         # Progreso persistente con SharedPreferences
├── Collision.kt            # Detección de colisiones círculo-círculo y círculo-rectángulo
├── HomeScreen.kt           # Pantalla de inicio
├── LevelSelectScreen.kt    # Pantalla de niveles superados
├── UiHelpers.kt            # Botones y textos reutilizables
├── GameViewListener.kt     # Interfaz GameView -> MainActivity
└── Vector2.kt
```

## Cómo se juega

- Inclina el celular para mover la bolita.
- Atrapa el punto verde las veces que pida la meta del nivel (aumenta con la dificultad) para ganar.
- Evita las barras rojas, los obstáculos que se mueven y las púas de los bordes: si tocas alguno, pierdes una vida, el nivel se reinicia y se te restan 10 puntos (sin bajar de 0).
- Si te quedas sin vidas, se reinician a 3 y el nivel vuelve a empezar.
- El botón de pausa (⏸, dentro del juego) te regresa a inicio sin perder tu progreso del instante actual.

## Ideas para extender en clase

- Agregar sonidos.
- Agregar cuenta regresiva.
- Guardar puntaje máximo histórico.
- Agregar más patrones de obstáculos (zigzag, aceleración).
