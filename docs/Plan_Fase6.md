# Plan Fase 6 — App Dinámica: Onboarding y Mesa Personalizable

> **Rama**: `feat/splitbite-mvp` (nunca `main`)  
> **Metodología**: TDD — RED → GREEN → REFACTOR → COMMIT → actualizar `docs/progreso.md`  
> **Reglas vigentes**: 0 Hilt · 4 carpetas (`model/`, `repository/`, `viewmodel/`, `view/`) · ViewModelProvider.Factory obligatorio · aritmética en `Long` cents

---

## Contexto: qué hay y qué falta

### Ya existe y funciona

| Elemento | Archivo |
|---|---|
| `addParticipant()`, `addDish()`, `updateTipPercentage()`, `selectActiveParticipant()` | `SplitBiteRepository.kt` |
| `AddParticipantDialog`, `AddDishDialog`, `AssignDishDialog`, `EditTipDialog` | `view/SplitBillModals.kt` |
| `SplitBillViewModel.onAddParticipant()`, `.onAddDish()` | `viewmodel/SplitBillViewModel.kt` |
| `BillTable(restaurantName, occasionLabel, participants, dishes, tipPercentage)` | `model/SplitBiteModels.kt` |

### Qué falta (causa del problema)

1. La app **arranca directamente** en `SplitBillScreen` con `SampleBillData.createDefaultBill()` hardcodeado.
2. No existe pantalla de **setup/onboarding** donde el usuario cree su mesa desde cero.
3. Nunca se pregunta **quién es el usuario** (el `activeParticipantId` se asume como el primero de la demo).
4. `SplitBiteRepositoryProvider` siempre instancia con la mesa de demo, no con una mesa vacía.

### Solución

Añadir una **pantalla de setup en 2 pasos** (`SetupScreen`) antes de `SplitBillScreen`:

```
Pantalla 0 (nueva) → Pantalla 1 → Pantalla 2 → Pantalla 3
   SetupScreen      SplitBillScreen MyPaymentScreen PaymentConfirmationScreen
```

**Paso A — Nombre de mesa**: el usuario escribe el nombre del restaurante y la ocasión (opcional).  
**Paso B — Comensales**: el usuario añade los nombres de los participantes y elige cuál es él.

El repositorio se inicializa con un `BillTable` **vacío** y se rellena durante el setup.

---

## Fase 6 — Mapa de tareas

```
Fase 6
├── Tarea 6.1 — Modelos: BillTable vacío y validaciones de setup
├── Tarea 6.2 — Repository: initBill() y arranque sin demo
├── Tarea 6.3 — ViewModel: SetupViewModel + Factory
├── Tarea 6.4 — View: SetupScreen (2 pasos) + modales auxiliares
└── Tarea 6.5 — Integración: NavHost con SETUP como pantalla inicial + E2E
```

**Puerta de fase**: `assembleDebug` + `testDebugUnitTest` + `assembleDebugAndroidTest` todos en verde → commit → actualizar `docs/progreso.md`.

---

## Tarea 6.1 — Modelos: BillTable vacío y estado de setup

### Objetivo
Añadir a `model/SplitBiteModels.kt` soporte para un `BillTable` vacío/editable en modo setup, y al `model/SplitBiteUiStates.kt` el estado UI del setup.

### Archivos a tocar

| Archivo | Operación |
|---|---|
| `app/src/main/java/com/francisco/splitbite/model/SplitBiteModels.kt` | Añadir `BillTable.isEmpty()`, validación de nombre de restaurante |
| `app/src/main/java/com/francisco/splitbite/model/SplitBiteUiStates.kt` | Añadir `SetupUiState`, `SetupStep` enum |
| `app/src/test/java/com/francisco/splitbite/model/SetupModelTest.kt` | **NUEVO** — test unitario |

### SetupStep (enum) — en `SplitBiteUiStates.kt`

```kotlin
enum class SetupStep { RESTAURANT_INFO, ADD_GUESTS }
```

### SetupUiState (data class) — en `SplitBiteUiStates.kt`

```kotlin
data class SetupUiState(
    val step: SetupStep = SetupStep.RESTAURANT_INFO,
    val restaurantName: String = "",
    val occasionLabel: String = "",
    val participants: List<ParticipantChipUi> = emptyList(),
    val activeParticipantId: String? = null,
    val canProceedFromRestaurant: Boolean = false,   // restaurantName.isNotBlank()
    val canProceedFromGuests: Boolean = false,         // participants.size >= 2 && activeParticipantId != null
    val errorMessage: String? = null
)
```

### BillTable.isEmpty() — en `SplitBiteModels.kt`

```kotlin
fun isEmpty(): Boolean = participants.isEmpty() && dishes.isEmpty()
```

### Tests en `SetupModelTest.kt`

```
✓ BillTable vacío → isEmpty() = true
✓ BillTable con participantes → isEmpty() = false
✓ SetupUiState canProceedFromRestaurant = false cuando restaurantName está vacío
✓ SetupUiState canProceedFromRestaurant = true cuando restaurantName.isNotBlank()
✓ SetupUiState canProceedFromGuests = false con 1 participante
✓ SetupUiState canProceedFromGuests = false con 2 participantes pero activeParticipantId = null
✓ SetupUiState canProceedFromGuests = true con 2+ participantes y activeParticipantId != null
```

### TDD

1. **RED**: Crear `SetupModelTest.kt` → falla porque `SetupUiState`, `SetupStep`, `isEmpty()` no existen.
2. **GREEN**: Añadir `SetupStep`, `SetupUiState` a `SplitBiteUiStates.kt` y `isEmpty()` a `SplitBiteModels.kt`.
3. **VERIFY**: `.\gradlew.bat testDebugUnitTest` → verde.
4. **COMMIT**: `feat(model): add SetupUiState, SetupStep and BillTable.isEmpty`

---

## Tarea 6.2 — Repository: initBill() y arranque sin demo

### Objetivo
Añadir `initBill()` a la interfaz del repositorio para que el `SetupViewModel` pueda crear la mesa con el nombre y el primer participante, y cambiar `SplitBiteRepositoryProvider` para arrancar con un `BillTable` vacío.

### Archivos a tocar

| Archivo | Operación |
|---|---|
| `app/src/main/java/com/francisco/splitbite/repository/SplitBiteRepository.kt` | Añadir `initBill(restaurantName, occasionLabel)` a interfaz + impl |
| `app/src/test/java/com/francisco/splitbite/repository/SetupRepositoryTest.kt` | **NUEVO** — test unitario |

### initBill() — firma

```kotlin
fun initBill(restaurantName: String, occasionLabel: String = ""): Result<Unit>
```

**Lógica**:
- `restaurantName.isBlank()` → `Result.failure(IllegalArgumentException("El nombre del restaurante es obligatorio"))`
- Actualiza `_billState` con `BillTable(restaurantName = trimmed, occasionLabel = trimmed2, participants = emptyList(), dishes = emptyList(), ...)`
- Mantiene los métodos de pago existentes intactos (si ya había alguno).

### SplitBiteRepositoryProvider — cambio crítico

```kotlin
object SplitBiteRepositoryProvider {
    val instance: SplitBiteRepository by lazy {
        InMemorySplitBiteRepository(
            initialBill = BillTable(
                restaurantName = "",
                occasionLabel = "",
                participants = emptyList(),
                dishes = emptyList(),
                tipPercentage = 10
            )
        )
    }
}
```

> **IMPORTANTE**: `SampleBillData` y `resetDemo()` se conservan intactos (útiles para tests y desarrollo).

### Tests en `SetupRepositoryTest.kt`

```
✓ initBill con nombre vacío → Result.failure con mensaje
✓ initBill con nombre válido → billState.restaurantName = nombre dado
✓ initBill con nombre válido → billState.participants vacío
✓ initBill seguido de addParticipant → participant añadido correctamente
✓ initBill y addParticipant × 2 → selectActiveParticipant funciona
✓ Repositorio arranca con billState.isEmpty() = true (sin SampleBillData)
```

### TDD

1. **RED**: Crear `SetupRepositoryTest.kt` → `initBill` no existe en interfaz.
2. **GREEN**: Añadir `initBill` a interfaz e implementación.
3. **VERIFY**: `.\gradlew.bat testDebugUnitTest` → verde.
4. **COMMIT**: `feat(repository): add initBill and empty-start provider`

---

## Tarea 6.3 — ViewModel: SetupViewModel + Factory

### Objetivo
Crear `viewmodel/SetupViewModel.kt` con `SetupViewModelFactory`. Gestiona el flujo de 2 pasos: nombre de restaurante → comensales → elige quién eres tú.

### Archivo a crear

`app/src/main/java/com/francisco/splitbite/viewmodel/SetupViewModel.kt`

### SetupViewModel — API pública

```kotlin
class SetupViewModel(private val repository: SplitBiteRepository) : ViewModel() {

    val uiState: StateFlow<SetupUiState>

    // Paso A: nombre restaurante
    fun onRestaurantNameChanged(name: String)
    fun onOccasionLabelChanged(label: String)
    fun onConfirmRestaurantInfo()          // → llama initBill(), avanza a paso B

    // Paso B: comensales
    fun onAddParticipant(name: String)     // → repository.addParticipant()
    fun onSelectSelf(participantId: String) // → repository.selectActiveParticipant() + guarda activeParticipantId
    fun onConfirmSetup(): Boolean           // → true si todo OK, false si validación falla
    fun onDismissError()
}

class SetupViewModelFactory(private val repository: SplitBiteRepository) : ViewModelProvider.Factory
```

### Lógica de uiState

El `uiState` se construye combinando:
- Un `MutableStateFlow<SetupStep>` interno (paso actual)
- Un `MutableStateFlow<String>` para restaurantName (antes de llamar `initBill`)
- Un `MutableStateFlow<String?>` para errorMessage
- `repository.billState` (participants, activeParticipantId)

```kotlin
uiState = combine(
    _currentStep,
    _restaurantName,
    _occasionLabel,
    repository.billState,
    _errorMessage
) { step, restName, occasion, bill, error ->
    SetupUiState(
        step = step,
        restaurantName = restName,
        occasionLabel = occasion,
        participants = bill.participants.map { ... },
        activeParticipantId = bill.activeParticipantId,
        canProceedFromRestaurant = restName.isNotBlank(),
        canProceedFromGuests = bill.participants.size >= 2 && bill.activeParticipantId != null,
        errorMessage = error
    )
}.stateIn(...)
```

### Test en `SetupViewModelTest.kt`

```
✓ Estado inicial: step = RESTAURANT_INFO, canProceedFromRestaurant = false
✓ onRestaurantNameChanged("La Taberna") → canProceedFromRestaurant = true
✓ onRestaurantNameChanged("") → canProceedFromRestaurant = false
✓ onConfirmRestaurantInfo con nombre vacío → errorMessage != null, step sigue en RESTAURANT_INFO
✓ onConfirmRestaurantInfo con nombre válido → step = ADD_GUESTS
✓ onAddParticipant en paso B → participants.size aumenta
✓ onAddParticipant duplicado → errorMessage = "Ese comensal ya está en la mesa"
✓ onSelectSelf → activeParticipantId actualizado
✓ onConfirmSetup con 1 participante → false + errorMessage
✓ onConfirmSetup con 2+ participantes y sin activeParticipantId → false + errorMessage
✓ onConfirmSetup con 2+ participantes y activeParticipantId → true
```

### TDD

1. **RED**: Crear `SetupViewModelTest.kt` → `SetupViewModel` no existe.
2. **GREEN**: Crear `SetupViewModel.kt` con `SetupViewModelFactory`.
3. **VERIFY**: `.\gradlew.bat testDebugUnitTest` → verde.
4. **COMMIT**: `feat(viewmodel): add SetupViewModel and Factory`

---

## Tarea 6.4 — View: SetupScreen (2 pasos)

### Objetivo
Crear la pantalla de setup visual con 2 pasos encadenados. Sin lógica de negocio en la `view/`.

### Archivo a crear

`app/src/main/java/com/francisco/splitbite/view/SetupScreen.kt`

### SetupScreen — estructura Composable

```kotlin
@Composable
fun SetupScreen(
    uiState: SetupUiState,
    onRestaurantNameChanged: (String) -> Unit,
    onOccasionLabelChanged: (String) -> Unit,
    onConfirmRestaurantInfo: () -> Unit,
    onAddParticipant: (String) -> Unit,
    onSelectSelf: (String) -> Unit,
    onConfirmSetup: () -> Unit,
    onDismissError: () -> Unit
)
```

**Paso A — `RestaurantInfoStep`** (composable privado):
- Campo de texto: "Nombre del restaurante" (obligatorio, max 40 chars)
- Campo de texto: "Ocasión (opcional)" — ej. "Cena de cumpleaños" (max 60 chars)
- Botón `PrimaryTerracottaButton("Siguiente →")` habilitado solo si `canProceedFromRestaurant`
- Pulsarlo llama `onConfirmRestaurantInfo()`

**Paso B — `AddGuestsStep`** (composable privado):
- Instrucción: "Añade a todos los que comparten la cuenta (mínimo 2)"
- Lista de avatares ya añadidos (reutilizar `ParticipantAvatar` de `SplitBiteComponents.kt`)
  - Tap en un avatar → `onSelectSelf(id)` → lo marca como "Tú" con un icono de check
- Botón `+` / `AddParticipantDialog` para añadir (reutilizar el modal existente de `SplitBillModals.kt`)
- Botón `PrimaryTerracottaButton("¡Empezar a dividir!")` habilitado solo si `canProceedFromGuests`
- Pulsarlo llama `onConfirmSetup()`

**Indicador de paso**: chip superior "1 · Restaurante → 2 · Comensales" (texto simple, sin librerías externas).

### Modales reutilizados (sin duplicar código)

- `AddParticipantDialog` — ya existe en `SplitBillModals.kt` ✓

### Test en `SetupScreenTest.kt` (androidTest)

```
✓ SetupScreen arranca en paso A: campo restaurante visible
✓ Botón "Siguiente" deshabilitado con campo vacío
✓ Escribir nombre → botón habilitado
✓ Pulsar "Siguiente" llama onConfirmRestaurantInfo
✓ En paso B: botón "Empezar" deshabilitado con 1 participante
✓ En paso B: tap en avatar llama onSelectSelf con el id correcto
✓ En paso B con 2+ participantes y self seleccionado: botón habilitado
✓ Error snackbar visible cuando errorMessage != null
```

### TDD

1. **RED**: Crear `SetupScreenTest.kt` → `SetupScreen` no existe.
2. **GREEN**: Crear `SetupScreen.kt`.
3. **VERIFY**: `.\gradlew.bat assembleDebugAndroidTest` → verde (compilación de tests de UI).
4. **COMMIT**: `feat(view): add SetupScreen two-step onboarding`

---

## Tarea 6.5 — Integración: NavHost con SETUP como pantalla inicial + E2E

### Objetivo
- Añadir `SETUP` al enum `SplitBiteScreen`.
- El `NavHost` arranca en `SETUP` si `repository.billState.value.isEmpty()`, o en `SPLIT_BILL` si ya hay datos (preserva el comportamiento actual para tests).
- `MainActivity` crea e inyecta `SetupViewModel`.
- Test E2E completo del flujo setup → split → pago.

### Cambios de archivos

| Archivo | Cambio |
|---|---|
| `view/SplitBiteNavHost.kt` | Añadir `SplitBiteScreen.SETUP`, lógica de inicio condicional, `SetupScreen` wired |
| `MainActivity.kt` | Añadir `SetupViewModel` con `SetupViewModelFactory` |
| `app/src/androidTest/java/com/francisco/splitbite/SplitBiteEndToEndTest.kt` | Añadir test E2E del flujo completo setup → split → pay |
| `app/src/test/java/com/francisco/splitbite/view/SplitBiteNavigationLogicTest.kt` | Añadir asserts: `previousScreenFor(SETUP) = null`, `previousScreenFor(SPLIT_BILL) = SETUP` |

### SplitBiteScreen actualizado

```kotlin
enum class SplitBiteScreen { SETUP, SPLIT_BILL, MY_PAYMENT, PAYMENT_CONFIRMATION }

fun previousScreenFor(current: SplitBiteScreen): SplitBiteScreen? = when (current) {
    SplitBiteScreen.SETUP               -> null
    SplitBiteScreen.SPLIT_BILL          -> SplitBiteScreen.SETUP
    SplitBiteScreen.MY_PAYMENT          -> SplitBiteScreen.SPLIT_BILL
    SplitBiteScreen.PAYMENT_CONFIRMATION -> SplitBiteScreen.SPLIT_BILL
}
```

### SplitBiteNavHost — arranque condicional

```kotlin
val startScreen = if (repository.billState.value.isEmpty()) {
    SplitBiteScreen.SETUP
} else {
    SplitBiteScreen.SPLIT_BILL
}
var currentScreen by rememberSaveable { mutableStateOf(startScreen) }
```

> Para que `SplitBiteNavHost` reciba el repositorio (solo para leer `.isEmpty()`), se pasa como parámetro adicional o se añade un flag `startOnSetup: Boolean` para desacoplar.

### MainActivity — wiring

```kotlin
val setupViewModel: SetupViewModel = viewModel(factory = SetupViewModelFactory(repository))
```

Y pasar a `SplitBiteNavHost`:

```kotlin
SplitBiteNavHost(
    setupViewModel = setupViewModel,
    splitBillViewModel = splitBillViewModel,
    myPaymentViewModel = myPaymentViewModel,
    paymentConfirmationViewModel = paymentConfirmationViewModel,
    startOnSetup = repository.billState.value.isEmpty(),
    onExitApp = { finish() }
)
```

### Test E2E del flujo completo

```kotlin
// SplitBiteEndToEndTest.kt — nuevo test
@Test
fun fullDynamicFlow_setupToPayment() {
    // 1. Pantalla setup visible
    composeRule.onNodeWithText("Nombre del restaurante").assertIsDisplayed()

    // 2. Escribir restaurante
    composeRule.onNodeWithText("Nombre del restaurante").performTextInput("El Bodegón")
    composeRule.onNodeWithText("Siguiente").performClick()

    // 3. Paso B: añadir 2 comensales
    composeRule.onNodeWithContentDescription("Añadir participante").performClick()
    composeRule.onNodeWithText("Nombre").performTextInput("Ana")
    composeRule.onNodeWithText("Añadir").performClick()

    composeRule.onNodeWithContentDescription("Añadir participante").performClick()
    composeRule.onNodeWithText("Nombre").performTextInput("Carlos")
    composeRule.onNodeWithText("Añadir").performClick()

    // 4. Elegir "quién soy yo"
    composeRule.onNodeWithText("Ana").performClick()

    // 5. Confirmar setup
    composeRule.onNodeWithText("¡Empezar a dividir!").performClick()

    // 6. SplitBillScreen visible con "El Bodegón"
    composeRule.onNodeWithText("El Bodegón").assertIsDisplayed()
}
```

### TDD

1. **RED**: Actualizar `SplitBiteNavigationLogicTest` con nuevos asserts de `SETUP` → falla porque `SplitBiteScreen.SETUP` no existe.
2. **GREEN**: Actualizar `SplitBiteNavHost.kt`, `MainActivity.kt` y el enum.
3. **RED** (E2E): Añadir `fullDynamicFlow_setupToPayment` al test E2E → puede fallar si SetupScreen no renderiza correctamente.
4. **GREEN**: Ajustar cualquier tag/contentDescription que falte en `SetupScreen.kt`.
5. **VERIFY**: `.\gradlew.bat assembleDebug testDebugUnitTest assembleDebugAndroidTest` → todo verde.
6. **COMMIT**: `feat(app): Phase 6 dynamic onboarding - SETUP screen, full NavHost integration`
7. **ACTUALIZAR** `docs/progreso.md`.

---

## Puerta de Fase 6

Antes de declarar COMPLETADA:

- [ ] `.\gradlew.bat assembleDebug` → BUILD SUCCESSFUL
- [ ] `.\gradlew.bat testDebugUnitTest` → BUILD SUCCESSFUL (todos los unit tests verdes)
- [ ] `.\gradlew.bat assembleDebugAndroidTest` → BUILD SUCCESSFUL (UI tests compilan)
- [ ] La app instalada arranca en `SetupScreen` (no en la demo de La Mesa Verde)
- [ ] Se puede crear una mesa con nombre custom, añadir comensales, elegirse a uno mismo, llegar a `SplitBillScreen` con la mesa vacía y luego añadir platos desde los modales existentes
- [ ] `main` intacto, 0 Hilt, 4 carpetas exactas, todas las clases con Factory
- [ ] `docs/progreso.md` actualizado con Fase 6 COMPLETADA

---

## Resumen de archivos nuevos / modificados

### Nuevos

| Archivo | Contenido |
|---|---|
| `model/` — `SplitBiteUiStates.kt` (ampliado) | `SetupStep` enum + `SetupUiState` data class |
| `model/` — `SplitBiteModels.kt` (ampliado) | `BillTable.isEmpty()` |
| `repository/` — `SplitBiteRepository.kt` (ampliado) | `initBill()` en interfaz + impl + provider sin demo |
| `viewmodel/` — `SetupViewModel.kt` (nuevo) | `SetupViewModel` + `SetupViewModelFactory` |
| `view/` — `SetupScreen.kt` (nuevo) | `SetupScreen`, `RestaurantInfoStep`, `AddGuestsStep` |
| `view/` — `SplitBiteNavHost.kt` (ampliado) | `SplitBiteScreen.SETUP`, arranque condicional |
| `MainActivity.kt` (ampliado) | Instancia `SetupViewModel` + pasa `startOnSetup` |

### Tests nuevos

| Archivo | Tipo |
|---|---|
| `model/SetupModelTest.kt` | Unit test |
| `repository/SetupRepositoryTest.kt` | Unit test |
| `viewmodel/SetupViewModelTest.kt` | Unit test |
| `view/SetupScreenTest.kt` | androidTest (UI) |
| `SplitBiteEndToEndTest.kt` (ampliado) | androidTest E2E flujo dinámico |

### Modificados (sin romper tests existentes)

| Archivo | Cambio |
|---|---|
| `view/SplitBiteNavigationLogicTest.kt` | Nuevos asserts para `SETUP` |
| `docs/progreso.md` | Añadir Fase 6 tras completarla |

---

## Notas de implementación importantes

1. **`SampleBillData` NO se elimina** — se conserva para los tests de repo existentes y `resetDemo()`.
2. **Los tests de las Fases 0–5 NO se tocan** — solo se amplían los archivos de test existentes donde sea necesario.
3. **`SplitBiteRepositoryProvider` cambia el `initialBill`** — esto hace que en la app real arranque vacío, pero los tests que crean `InMemorySplitBiteRepository(SampleBillData.createDefaultBill())` siguen pasando porque pasan el `initialBill` explícitamente.
4. **`previousScreenFor(SPLIT_BILL) = SETUP`** — el usuario puede volver al setup desde la pantalla de división (back button) para cambiar el nombre o añadir más comensales.
5. **Sin navegación a pantallas anteriores una vez pagado** — el comportamiento existente se conserva.
