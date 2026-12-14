# MineQuest

**MineQuest** es un juego táctico de lógica y gestión de riesgo en tiempo real
para Android. Combina la deducción numérica del Buscaminas clásico con metas
progresivas, multiplicadores ponderados por probabilidad y una bitácora de
rondas que vive únicamente en memoria.

Aplicación construida con Kotlin, Jetpack Compose, Material 3 y arquitectura
MVVM con flujo unidireccional de datos (UDF) sobre `StateFlow`.

## Funcionalidades

- Tableros de `5×5`, `6×6` y `7×7` seleccionables con `FilterChip`.
- Densidad de minas configurable con `Slider`: de `2` al `50 %` de las casillas.
- Alias de jugador validado en tiempo real por el ViewModel.
- Progresión infinita por niveles con meta calculada dinámicamente.
- Tarjeta de meta y puntaje junto al tablero, con el botón **Asegurar Puntos**
  siempre a la vista.
- Configuración avanzada (tamaño, minas, radar y modo bandera) debajo del
  tablero para priorizar la lectura del tablero.
- Bolsa de ronda con multiplicador acumulado según la probabilidad restante.
- Botón **Asegurar Puntos** para convertir la bolsa en puntaje del nivel.
- Avance de nivel automático al alcanzar la meta y tablero nuevo por nivel.
- Modo **Pistas de Radar** con números de adyacencia y flood fill.
- Modo **Intuición Ciega** sin pistas, con bono de `×1.5` por casilla.
- Modo **Bandera** para marcar o desmarcar peligro.
- Contador `Banderas: X / Y minas`, con límite exacto de banderas.
- Botón **Verificar Banderas** para cerrar el tablero con bono o perder la ronda.
- Indicador semántico de riesgo de detonación en verde, ámbar o rojo.
- Progreso exacto hacia la meta con `LinearProgressIndicator`.
- Récord máximo de la sesión conservado tras un `Game Over`.
- Bitácora en memoria de las rondas aseguradas, superadas, verificadas y perdidas.
- Tema táctico claro/oscuro con paleta propia, sin color dinámico del sistema.

## Restricciones de alcance

El proyecto **no** utiliza cámara, GPS, sensores, permisos ni hardware. Tampoco
usa red, internet, Retrofit, Room, DataStore, SharedPreferences ni ninguna otra
forma de persistencia. Las matrices, minas, adyacencias, flood fill,
probabilidades, multiplicadores, metas, puntajes, validaciones y textos
formateados se generan en memoria dentro de `MineQuestViewModel`.

## Reglas del juego

### Progresión y meta

El jugador comienza en el **Nivel 1**. Cada nivel tiene una meta calculada por
el ViewModel a partir del nivel, el tamaño de la cuadrícula, la cantidad de
minas y el estado de las pistas de radar:

```text
totalCasillas = tamaño × tamaño
minasMáximas  = floor(totalCasillas × 0.50), con mínimo 2

meta = round(
    (300 + 350 × (nivel − 1))
    × (totalCasillas / 25)
    × (1 + minas / totalCasillas)
    × (si radar activo: 1.0, si no: 1.5)
)
```

Ejemplo: un tablero `5×5` con 2 minas y radar activo produce una meta cercana a
324 puntos en el Nivel 1 y 702 puntos en el Nivel 2.

### Puntaje y multiplicador

Antes de destapar una casilla segura se calcula la probabilidad restante:

```text
noDestapadas     = casillas no reveladas
minasRestantes   = minas no reveladas
segurasRestantes = noDestapadas − minasRestantes
paso             = noDestapadas / segurasRestantes

multiplicadorRonda = min(multiplicadorRonda × paso, 50.0)

puntosGanados = casillasSegurasReveladas
                × 10
                × multiplicadorRonda
                × (si radar apagado: 1.5, si no: 1.0)
```

La bolsa de ronda acumula los puntos no asegurados. Si el jugador pisa una mina,
esa bolsa se pierde. El límite de `50x` evita desbordes numéricos y se documenta
como regla de diseño.

### Asegurar puntos

- Si `puntajeDelNivel + bolsaDeRonda >= meta`:
  - la suma se acumula al puntaje de sesión,
  - se actualiza el récord,
  - el jugador avanza al siguiente nivel,
  - se genera un tablero limpio con una meta mayor.
- Si todavía no alcanza la meta:
  - la bolsa se suma al puntaje acumulado del nivel,
  - se genera un tablero nuevo del mismo nivel,
  - la meta permanece igual.

### Mina y Game Over

Si se toca una mina:

- se revela todo el tablero,
- se marca la mina detonada,
- se pierde la bolsa de la ronda,
- se conserva el récord de sesión,
- la partida entra en `GAME_OVER` con opción de reiniciar desde el Nivel 1.

### Primer toque seguro

El primer destape de cada tablero siempre es seguro. Si la casilla elegida
contiene una mina, el ViewModel la reubica en otra casilla antes de recalcular
todas las adyacencias. Así el jugador nunca pierde por el primer clic.

### Pistas, ceguera y banderas

- Con **Pistas de Radar** activas se muestran los números de adyacencia `1..8`
  y se aplica flood fill cuando la casilla tiene `0` minas vecinas.
- Con **Intuición Ciega** no se muestran números ni cascadas, pero cada casilla
  segura vale `×1.5`.
- **Modo Bandera** alterna el toque entre destapar casillas y colocar/quitar
  banderas. Las banderas no alteran la probabilidad real mostrada.
- El tablero muestra `Banderas: X / Y minas` y bloquea cualquier bandera extra
  cuando ya se alcanzó el total de minas.

### Verificación de banderas

El botón **Verificar Banderas** se habilita únicamente cuando el jugador colocó
exactamente todas las banderas del tablero.

```text
casillasSegurasOcultas = casillas seguras aún no reveladas
bonoBanderas = round(
    casillasSegurasOcultas
    × 10
    × multiplicadorRonda
    × (si radar apagado: 1.5, si no: 1.0)
    × 1.5
)
puntosAsegurados = bolsaDeRonda + bonoBanderas
```

- Si todas las banderas coinciden con minas reales:
  - se otorga el bono,
  - el tablero se cierra automáticamente,
  - si el total alcanza la meta se avanza de nivel; si no, se genera otro
    tablero del mismo nivel,
  - la ronda queda en la bitácora como **Banderas verificadas** o **Nivel
    superado**.
- Si al menos una bandera está en una casilla segura:
  - se revela todo el tablero,
  - se pierde la bolsa de la ronda,
  - la partida entra en `GAME_OVER`,
  - la bitácora registra **Banderas incorrectas**.

### Contador de rondas

- La ronda comienza en `1`.
- Solo avanza cuando el jugador cierra una ronda: asegura puntos, verifica
  banderas o detona una mina.
- Cambiar tamaño, minas, radar o modo bandera antes del primer toque no avanza
  la ronda ni registra entradas en la bitácora. El cambio genera un tablero
  nuevo, descarta la bolsa actual y conserva el puntaje ya asegurado del nivel.
- **Reiniciar** vuelve a la ronda `1`, al Nivel `1` y limpia la bitácora. El
  récord de la sesión se conserva.

### Riesgo de detonación

```text
riesgo = minasNoReveladas / casillasNoReveladas × 100
```

- **Verde / Bajo:** menos de `20 %`.
- **Ámbar / Moderado:** entre `20 %` y `40 %`.
- **Rojo / Crítico:** `40 %` o más.

## Arquitectura UDF/MVVM

```text
UI (Compose) → MineQuestEvent → ViewModel → MineQuestUiState → UI
```

El ViewModel mantiene una única fuente de verdad con el patrón backing property:

```kotlin
private val _uiState = MutableStateFlow(MineQuestUiState())
val uiState: StateFlow<MineQuestUiState> = _uiState.asStateFlow()
```

- `MineQuestScreen` recoge el estado con `collectAsStateWithLifecycle()`.
- Todas las acciones del usuario se modelan con `sealed interface MineQuestEvent`.
- `MineQuestUiState`, `CellUiModel` y `RoundHistoryItem` son `data class`
  inmutables.
- Todos los composables de `ui/components` son 100 % stateless: reciben valores
  primitivos o inmutables y lambdas, nunca el `ViewModel` ni el `StateFlow`.
- La UI no contiene fórmulas, condicionales de juego ni `String.format`.
- El ViewModel formatea los valores dinámicos (puntajes, porcentajes,
  multiplicadores y metas). La UI compone esos valores con plantillas de
  `strings.xml` mediante `stringResource(...)`, sin cadenas hardcodeadas.

### Estructura de paquetes

```text
com.example.minequest/
├── MainActivity.kt
├── model/
│   ├── MineQuestUiState.kt
│   ├── MineQuestEvent.kt
│   ├── CellUiModel.kt
│   ├── GridSizeOption.kt
│   ├── RiskLevel.kt
│   └── RoundHistoryItem.kt
├── viewmodel/
│   └── MineQuestViewModel.kt
└── ui/
    ├── components/
    │   ├── LevelGoalCard.kt
    │   ├── MineBoardGrid.kt
    │   ├── TacticalControlsSection.kt
    │   └── RoundHistoryCard.kt
    ├── screens/
    │   └── MineQuestScreen.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

## Compilación

Requisitos: JDK 21 o superior y el wrapper de Gradle incluido. En Windows:

```powershell
.\gradlew.bat assembleDebug
```

Pruebas unitarias del motor:

```powershell
.\gradlew.bat testDebugUnitTest
```

## Historial de commits

1. `chore: clean base project and configure Material 3 theme for MineQuest`
2. `feat: add immutable board models, events and string resources`
3. `feat: implement minefield engine, flood fill and level goal math in ViewModel`
4. `feat: create stateless reusable game UI components with state hoisting`
5. `feat: assemble MineQuestScreen and connect with MainActivity`
6. `docs: update README with MineQuest architecture and game rules`
7. `fix: improve MineQuest board layout, flag verification and round counter`
