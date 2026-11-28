# Plan de Implementación End-to-End — SplitBite (TDD + Fases Bloqueantes)

> [!IMPORTANT]
> Este documento es la **guía única de ejecución de inicio a fin** para el agente implementador. Contiene todos los archivos a crear o modificar, sus rutas exactas, contratos, fórmulas, tests previos bajo **TDD estricto**, comandos de verificación y protocolo de registro en `docs/progreso.md`.
>
> Antes de escribir una sola línea de código, leer `docs/ObligacionesASeguir.md` y `docs/progreso.md`.

---

## 0. Reglas Operativas del Plan (Lectura obligatoria para el agente)

### 0.1 Protocolo de ahorro de contexto usando `docs/progreso.md`
Para **no tener que releer todo el proyecto** entre sesiones o tareas:
1. Al comenzar una sesión, el agente debe leer **únicamente**:
   - `docs/ObligacionesASeguir.md`
   - `docs/progreso.md` (para saber la última fase/tarea con luz verde, la rama Git activa y los contratos ya construidos)
   - La sección de la **fase y tarea actual** en este `docs/Plan.md`.
2. **Prohibido avanzar a la siguiente fase** sin haber completado, validado, compilado y pasado al 100% **todas** las tareas de la fase actual (**Puerta de Fase**).
3. Solo tras obtener **LUZ VERDE** (compilación + 100% tests en verde + commit atómico en rama limpia), el agente anota en `docs/progreso.md` la tarea o fase completada junto con la referencia de commit y contratos expuestos.

### 0.2 Ciclo TDD obligatorio en TODA tarea
Cada tarea de código debe ejecutarse estrictamente en 4 pasos:
1. **RED (Test primero)**: Crear o ampliar el archivo de test indicado antes de escribir la implementación. Ejecutar `./gradlew testDebugUnitTest` (o compilación/ejecución de `androidTest` en Fase 4-5) y confirmar que **falla** por ausencia de la funcionalidad.
2. **GREEN (Implementación mínima y limpia)**: Crear o editar únicamente los archivos asignados a esa tarea dentro de `model/`, `repository/`, `viewmodel/`, `view/`, `ui/theme/` o `MainActivity.kt` hasta hacer pasar el 100% de los tests.
3. **REFACTOR & VERIFY (Luz verde)**: Limpiar duplicidades sin salir de las 4 carpetas ni añadir Hilt, ejecutar toda la suite aplicable y comprobar que **todo pasa sin omitir ni relajar aserciones**.
4. **COMMIT & PROGRESO**: Verificar `git branch --show-current` (nunca `main`), hacer commit atómico en la rama de trabajo y actualizar `docs/progreso.md`.

### 0.3 Formato obligatorio de `docs/progreso.md`
Cuando una tarea o fase reciba luz verde, el agente mantendrá `docs/progreso.md` con esta estructura exacta:

```markdown
# Progreso de Implementación — SplitBite

- **Rama activa**: `feat/splitbite-mvp` (nunca `main`)
- **Último commit verificado**: `<hash>` — `<mensaje>`
- **Fase actual**: `Fase X`
- **Siguiente tarea pendiente**: `Tarea X.Y`

## Estado de Fases
| Fase | Estado | Fecha | Commit cierre | Notas |
|---|---|---|---|---|
| Fase 0 — Entorno, Git, Gradle y Tema | PENDIENTE / COMPLETADA | ... | ... | ... |
| Fase 1 — Model y Cálculo Exacto | PENDIENTE / COMPLETADA | ... | ... | ... |
| Fase 2 — Repository | PENDIENTE / COMPLETADA | ... | ... | ... |
| Fase 3 — ViewModels y Factories | PENDIENTE / COMPLETADA | ... | ... | ... |
| Fase 4 — View (Compose + UI Tests) | PENDIENTE / COMPLETADA | ... | ... | ... |
| Fase 5 — Integración E2E y Cierre | PENDIENTE / COMPLETADA | ... | ... | ... |

## Registro de Tareas Completadas (Luz Verde)
- [x] **Tarea 0.1**: ... (`commit: <hash>`) — Archivos: `...`
```

---

## 1. Mapa Completo de Archivos a Crear o Modificar

> [!CAUTION]
> **Arquitectura estricta**: No crear carpetas fuera de `model/`, `repository/`, `viewmodel/`, `view/` (junto con `MainActivity.kt` y `ui/theme/` ya existentes). **0 Hilt**. Todos los `ViewModel` deben instanciarse mediante `ViewModelProvider.Factory`.

### 1.1 Configuración, Recursos y Tema (Existentes a modificar)
- `gradle/libs.versions.toml` *(modificar)*: añadir `lifecycle-viewmodel-compose`, `material-icons-extended` y `kotlinx-coroutines-test`.
- `app/build.gradle.kts` *(modificar)*: declarar esas 3 dependencias.
- `app/src/main/res/values/strings.xml` *(modificar)*: cadenas base y descripciones accesibles de SplitBite.
- `app/src/main/java/com/francisco/splitbite/ui/theme/Color.kt` *(modificar)*: paleta cálida SplitBite (crema, tarjeta oscura, terracota, verde salvia, ámbar, avatares pastel).
- `app/src/main/java/com/francisco/splitbite/ui/theme/Type.kt` *(modificar)*: escala tipográfica Material 3 ajustada a importes hero, títulos de sección, listas y badges.
- `app/src/main/java/com/francisco/splitbite/ui/theme/Theme.kt` *(modificar)*: `SplitBiteTheme` con `dynamicColor = false` por defecto para respetar exactamente el diseño de las capturas.
- `app/src/main/java/com/francisco/splitbite/MainActivity.kt` *(modificar en Fase 5)*: punto de entrada único con instancia compartida de repositorio y las 3 `ViewModelProvider.Factory`.

### 1.2 Capa `model/` (`app/src/main/java/com/francisco/splitbite/model/`) — Kotlin puro sin imports de Compose
1. `SplitBiteModels.kt` *(crear)*: `DishCategory`, `PaymentStatus`, `AssignmentType`, `Participant`, `DishItem`, `PaymentMethod`, `PaymentRecord`, `BillTable`.
2. `BillCalculator.kt` *(crear)*: cálculo en céntimos `Long` (`calculateSubtotalCents`, `calculateTipCents`, `calculateGrandTotalCents`, `calculateDishShares`, `calculateParticipantBreakdowns`, `calculateGroupPaymentProgress`, `calculateIncludedIvaCents`, `formatEuroCents`, `formatFractionLabel`) + modelos de resultado `ParticipantBreakdown` y `GroupPaymentProgress`.
3. `SplitBiteUiStates.kt` *(crear)*: `SplitBillUiState`, `ParticipantChipUi`, `DishRowUi`, `MyPaymentUiState`, `ParticipantHeaderUi`, `ConsumedDishUi`, `PaymentConfirmationUiState`, `GroupPaymentProgressUi`, `ParticipantPaymentStatusUi`.

### 1.3 Capa `repository/` (`app/src/main/java/com/francisco/splitbite/repository/`)
1. `SampleBillData.kt` *(crear)*: datos semilla de *"La Mesa Verde"* (`4` personas, `7` platos, propina `10%`, total `110,00 €` exactos según `pantalla1.png`–`pantalla3.png`) y tarjetas de ejemplo.
2. `SplitBiteRepository.kt` *(crear)*: interfaz `SplitBiteRepository`, implementación `InMemorySplitBiteRepository` con `MutableStateFlow<BillTable>` y proveedor singleton `SplitBiteRepositoryProvider` (para mantener una única fuente de verdad entre pantallas y rotaciones sin usar Hilt ni carpeta `di/`).

### 1.4 Capa `viewmodel/` (`app/src/main/java/com/francisco/splitbite/viewmodel/`)
1. `SplitBillViewModel.kt` *(crear)*: `SplitBillViewModel` + `SplitBillViewModelFactory : ViewModelProvider.Factory` (Pantalla 1).
2. `MyPaymentViewModel.kt` *(crear)*: `MyPaymentViewModel` + `MyPaymentViewModelFactory : ViewModelProvider.Factory` (Pantalla 2).
3. `PaymentConfirmationViewModel.kt` *(crear)*: `PaymentConfirmationViewModel` + `PaymentConfirmationViewModelFactory : ViewModelProvider.Factory` (Pantalla 3).

### 1.5 Capa `view/` (`app/src/main/java/com/francisco/splitbite/view/`)
1. `SplitBiteComponents.kt` *(crear)*: componentes visuales reutilizables (`ParticipantAvatar`, `StatusPillBadge`, `DishCategoryIcon`, `SplitBiteCard`, `CircleIconButton`, `PrimaryTerracottaButton`, `SecondaryOutlinedButton`, `avatarColorsForIndex`).
2. `SplitBillModals.kt` *(crear)*: hojas/diálogos modales de Pantalla 1 (asignar comensales a un plato, añadir comensal, añadir plato, editar propina, menú de opciones).
3. `SplitBillScreen.kt` *(crear)*: Pantalla 1 (`01 · Repartir la cuenta`).
4. `MyPaymentScreen.kt` *(crear)*: Pantalla 2 (`02 · Tu parte`) + modal selector/alta de método de pago.
5. `PaymentConfirmationScreen.kt` *(crear)*: Pantalla 3 (`03 · Pago realizado`) + modal `Ver recibo` + `Intent.ACTION_SEND` para compartir comprobante.
6. `SplitBiteNavHost.kt` *(crear)*: enum `SplitBiteScreen` y enrutador ligero en Compose que conecta las 3 pantallas y el `BackHandler`.

### 1.6 Archivos de Test (`app/src/test/...` y `app/src/androidTest/...`)
- **Unit Tests JVM (`app/src/test/java/com/francisco/splitbite/`)**:
  - `ExampleUnitTest.kt` *(actualizar o sustituir en Fase 0 con smoke test del proyecto/tema)*
  - `model/SplitBiteModelsTest.kt` *(crear en Fase 1)*
  - `model/BillCalculatorBasicTest.kt` *(crear en Fase 1)*
  - `model/BillCalculatorSplitPrecisionTest.kt` *(crear en Fase 1)*
  - `model/SplitBiteUiStatesTest.kt` *(crear en Fase 1)*
  - `repository/SampleBillDataTest.kt` *(crear en Fase 2)*
  - `repository/SplitBiteRepositoryBillActionsTest.kt` *(crear en Fase 2)*
  - `repository/SplitBiteRepositoryPaymentTest.kt` *(crear en Fase 2)*
  - `viewmodel/MainDispatcherRule.kt` *(crear en Fase 3)*
  - `viewmodel/SplitBillViewModelTest.kt` *(crear en Fase 3)*
  - `viewmodel/MyPaymentViewModelTest.kt` *(crear en Fase 3)*
  - `viewmodel/PaymentConfirmationViewModelTest.kt` *(crear en Fase 3)*
  - `view/SplitBiteNavigationLogicTest.kt` *(crear en Fase 5)*
- **UI Tests Compose (`app/src/androidTest/java/com/francisco/splitbite/view/`)**:
  - `SplitBiteComponentsTest.kt` *(crear en Fase 4)*
  - `SplitBillScreenTest.kt` *(crear en Fase 4)*
  - `MyPaymentScreenTest.kt` *(crear en Fase 4)*
  - `PaymentConfirmationScreenTest.kt` *(crear en Fase 4)*
  - `SplitBiteEndToEndTest.kt` *(crear en Fase 5)*

---

## 2. Fases y Tareas Detalladas (Ejecución Secuencial Estricta)

---

### FASE 0 — Entorno, Git, Dependencias y Tema Base

**Objetivo**: Asegurar el control de versiones (protegiendo `main`), configurar las dependencias necesarias sin Hilt, definir la paleta/tipografía de SplitBite y validar que Gradle compila y ejecuta tests correctamente.

#### Tarea 0.1 — Inicialización segura de Git y ramas limpias (sin tocar `main`)
- **Archivos**: `.gitignore` (verificar si ya cubre `.gradle`, `build/`, `local.properties`), `docs/progreso.md` (inicializar al cerrar Fase 0).
- **Acción**:
  1. Comprobar con `git status` si el directorio raíz ya es un repo Git.
  2. Si no existe `.git`: inicializar repo dejando una rama `main` base intacta únicamente con el estado inicial si lo indica el flujo local o crear directamente `develop` y la rama de trabajo `feat/splitbite-mvp` sin hacer commits de desarrollo en `main`. *(Regla estricta: si `main` ya existe en remoto o local, NO hacer checkout ni commit ni push en `main`; crear `feat/splitbite-mvp` desde `develop` o desde el punto actual).*
  3. Ejecutar `.\gradlew.bat testDebugUnitTest` para comprobar que el proyecto template actual compila y pasa `ExampleUnitTest`.
- **Verificación**: `git branch --show-current` distinto de `main`; `.\gradlew.bat testDebugUnitTest` sale con código `0`.
- **Commit**: `chore: initialize working branch and verify baseline build` (en rama de trabajo, nunca `main`).

#### Tarea 0.2 — Dependencias Gradle sin Hilt
- **Archivos a modificar**:
  - `gradle/libs.versions.toml`
  - `app/build.gradle.kts`
- **Paso 1 (RED / Test primero)**:
  - Actualizar temporalmente o preparar verificación en `app/src/test/java/com/francisco/splitbite/ExampleUnitTest.kt` comprobando disponibilidad de `kotlinx.coroutines.test.runTest` (fallará al compilar hasta añadir la librería).
- **Paso 2 (GREEN)**:
  - En `gradle/libs.versions.toml`:
    - Añadir bajo `[versions]`: `coroutinesTest = "1.10.2"`
    - Añadir bajo `[libraries]`:
      - `androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleRuntimeKtx" }`
      - `androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }`
      - `kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "coroutinesTest" }`
  - En `app/build.gradle.kts`:
    - `implementation(libs.androidx.lifecycle.viewmodel.compose)`
    - `implementation(libs.androidx.compose.material.icons.extended)`
    - `testImplementation(libs.kotlinx.coroutines.test)`
    - Verificar explícitamente que **NO** hay plugins ni librerías de Hilt/Dagger/Koin.
- **Paso 3 (VERIFY)**: `.\gradlew.bat assembleDebug testDebugUnitTest`.
- **Paso 4 (COMMIT)**: `build: add viewmodel-compose, material-icons-extended and coroutines-test`.

#### Tarea 0.3 — Tema visual SplitBite y recursos base
- **Archivos a modificar**:
  - `app/src/main/java/com/francisco/splitbite/ui/theme/Color.kt`
  - `app/src/main/java/com/francisco/splitbite/ui/theme/Type.kt`
  - `app/src/main/java/com/francisco/splitbite/ui/theme/Theme.kt`
  - `app/src/main/res/values/strings.xml`
- **Paso 1 (RED)**:
  - Crear/ampliar test en `app/src/test/java/com/francisco/splitbite/ExampleUnitTest.kt` verificando los valores hexadecimales exactos de las constantes de color públicas en `Color.kt` (p. ej. `CreamBackground`, `DarkHeroCard`, `TerracottaPrimary`, `SageGreen`, `AvatarPalette` con al menos 6 combinaciones accesibles).
- **Paso 2 (GREEN)**:
  - En `Color.kt`:
    - `CreamBackground = Color(0xFFF7F3EC)`
    - `CardSurface = Color(0xFFFFFFFF)`
    - `CardBorder = Color(0xFFEBE4D8)`
    - `SoftContainerBg = Color(0xFFF3EFE7)`
    - `DarkHeroCard = Color(0xFF24231F)`
    - `DarkHeroChip = Color(0xFF383630)`
    - `TerracottaPrimary = Color(0xFFC85A38)`
    - `TerracottaSoftBg = Color(0xFFFAECE6)`
    - `TerracottaText = Color(0xFFBC4E2C)`
    - `SageGreen = Color(0xFF237A57)`
    - `SageSoftBg = Color(0xFFE3F3EC)`
    - `AmberWarningBg = Color(0xFFFCF4DF)`
    - `AmberWarningBorder = Color(0xFFF0DFB4)`
    - `AmberWarningText = Color(0xFF8C6216)`
    - `NeutralPillBg = Color(0xFFEFECE6)`
    - `TextPrimary = Color(0xFF1F1E1B)`
    - `TextSecondary = Color(0xFF78736A)`
    - `data class AvatarColorPair(val background: Color, val content: Color)` y `val AvatarPalette: List<AvatarColorPair>` con los tonos de las capturas:
      - `0`: `0xFFF2D7D0` / `0xFF9F4B37` (Lucía)
      - `1`: `0xFFD3E6DF` / `0xFF286953` (Diego)
      - `2`: `0xFFEFE0B9` / `0xFF886419` (Marta)
      - `3`: `0xFFDEDCD6` / `0xFF5B5852` (Álex)
      - `4`: `0xFFDDE4F2` / `0xFF385386` (extra 1)
      - `5`: `0xFFEBDDF0` / `0xFF6B3E7D` (extra 2)
  - En `Type.kt`: definir estilos claros para `headlineLarge` (cifras hero `32.sp` bold), `titleLarge` (`20.sp` semi-bold), `titleMedium` (`16.sp` semi-bold), `bodyMedium` (`14.sp`), `labelSmall` (`11.sp` bold con tracking para badges en mayúsculas).
  - En `Theme.kt`: `SplitBiteTheme(darkTheme = false, dynamicColor = false, ...)` mapeando `LightColorScheme` a `CreamBackground`, `CardSurface`, `TerracottaPrimary`, `SageGreen`, `TextPrimary`, `TextSecondary`.
  - En `strings.xml`: mantener `app_name = SplitBite` y textos base necesarios.
- **Paso 3 (VERIFY)**: `.\gradlew.bat assembleDebug testDebugUnitTest`.
- **Paso 4 (COMMIT)**: `style: configure SplitBite Material 3 palette and typography`.

> [!WARNING]
> **PUERTA DE FASE 0 (Obligatoria antes de pasar a Fase 1)**
> - [ ] Rama Git activa distinta de `main`.
> - [ ] `.\gradlew.bat assembleDebug testDebugUnitTest` pasa al 100%.
> - [ ] Actualizar `docs/progreso.md` marcando **Fase 0 COMPLETADA (LUZ VERDE)** y tareas `0.1`, `0.2`, `0.3`.

---

### FASE 1 — Capa `model/` y Motor de Cálculo Exacto (TDD estricto)

**Objetivo**: Construir todo el dominio, cálculos en céntimos enteros, reparto ajustado de céntimos sobrantes, cálculo proporcional de propina e IVA informativo, y modelos `UiState`. Ningún archivo de `model/` puede importar `androidx.compose.*`.

#### Tarea 1.1 — Modelos de dominio en `model/SplitBiteModels.kt`
- **Archivos**:
  - Test: `app/src/test/java/com/francisco/splitbite/model/SplitBiteModelsTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/model/SplitBiteModels.kt`
- **Paso 1 (RED)**:
  - Escribir tests que validen:
    - Creación de `Participant` con estado por defecto `PaymentStatus.PENDING` y `paymentRecord == null`.
    - Propiedad calculada o extensión de `DishItem.assignmentType(activeParticipantId: String)`:
      - `assignedParticipantIds.isEmpty()` -> `AssignmentType.UNASSIGNED`
      - `assignedParticipantIds.size == 1` -> `AssignmentType.PERSONAL`
      - `assignedParticipantIds.size >= 2` -> `AssignmentType.SHARED`
    - `DishItem.isSingleOwner(participantId)`: `assignedParticipantIds == listOf(participantId)`.
    - `BillTable.activeParticipant()`: devuelve el `Participant` que coincide con `activeParticipantId` (o `null` si no existe).
    - `BillTable.selectedPaymentMethod()`: devuelve el `PaymentMethod` seleccionado.
- **Paso 2 (GREEN)**: Implementar `SplitBiteModels.kt` con las clases y enums exactos:
  - `DishCategory { BREAD, SALAD, PASTA, PIZZA, DRINK, WINE, DESSERT, OTHER }`
  - `PaymentStatus { PENDING, PAID }`
  - `AssignmentType { UNASSIGNED, PERSONAL, SHARED }`
  - `Participant(id: String, name: String, initial: String, colorIndex: Int, paymentStatus: PaymentStatus = PaymentStatus.PENDING, paymentRecord: PaymentRecord? = null)`
  - `DishItem(id: String, name: String, quantity: Int = 1, totalCents: Long, category: DishCategory, assignedParticipantIds: List<String>)`
  - `PaymentMethod(id: String, brand: String, last4: String)` con `val displayLabel: String get() = "$brand •••• $last4"`
  - `PaymentRecord(reference: String, methodLabel: String, paidAmountCents: Long, timestampLabel: String, restaurantName: String)`
  - `BillTable(id: String, restaurantName: String, occasionLabel: String, tipPercentage: Int, ivaPercentage: Int = 10, activeParticipantId: String, participants: List<Participant>, dishes: List<DishItem>, availablePaymentMethods: List<PaymentMethod>, selectedPaymentMethodId: String)`
- **Paso 3 (VERIFY)**: `.\gradlew.bat testDebugUnitTest`.
- **Paso 4 (COMMIT)**: `feat(model): add SplitBite domain models under TDD`.

#### Tarea 1.2 — Motor de cálculo base y formato monetario en `model/BillCalculator.kt`
- **Archivos**:
  - Test: `app/src/test/java/com/francisco/splitbite/model/BillCalculatorBasicTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/model/BillCalculator.kt`
- **Paso 1 (RED)**:
  - Escribir tests para:
    - `formatEuroCents(0L)` -> `"0,00 €"`
    - `formatEuroCents(150L)` -> `"1,50 €"`
    - `formatEuroCents(4368L)` -> `"43,68 €"`
    - `formatEuroCents(11000L)` -> `"110,00 €"`
    - `formatFractionLabel(1)` -> `"1 unidad"`, `formatFractionLabel(2)` -> `"½"`, `formatFractionLabel(3)` -> `"⅓"`, `formatFractionLabel(4)` -> `"¼"`, `formatFractionLabel(5)` -> `"1/5"`
    - `calculateSubtotalCents(bill)`: suma exacta de `totalCents` de todos los platos (incluyendo lista vacía = `0L`).
    - `calculateTipCents(subtotalCents = 10000L, tipPercentage = 10)` -> `1000L`; `tipPercentage = 0` -> `0L`; redondeo half-up para casos no exactos (p. ej. `335L * 10% = 34L`).
    - `calculateGrandTotalCents(bill)` = `subtotalCents + tipCents`.
    - `calculateIncludedIvaCents(grossCents = 3971L, ivaPercentage = 10)` -> `361L` (fórmula: `net = ((grossCents * 100L) + ((100L + ivaPercentage) / 2L)) / (100L + ivaPercentage)`, devolver `grossCents - net`).
- **Paso 2 (GREEN)**: Crear `object BillCalculator` en `model/BillCalculator.kt` con estas funciones puras en `Long`.
- **Paso 3 (VERIFY)**: `.\gradlew.bat testDebugUnitTest`.
- **Paso 4 (COMMIT)**: `feat(model): implement BillCalculator base totals and Euro formatting`.

#### Tarea 1.3 — Reparto exacto con ajuste de céntimos y propina proporcional en `model/BillCalculator.kt`
- **Archivos**:
  - Test: `app/src/test/java/com/francisco/splitbite/model/BillCalculatorSplitPrecisionTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/model/BillCalculator.kt`
- **Paso 1 (RED)**:
  - Escribir tests exigentes de invariantes matemáticas:
    1. **División exacta**: `600L` entre 4 -> `150L` cada uno (`hasRemainderAdjustment == false`).
    2. **División inexacta de 1 plato (`700L` entre 3)**: la suma de los 3 importes debe ser exactamente `700L` (`233, 234, 233` o equivalente sin perder 1 céntimo) y marcar `hasRemainderAdjustment == true`.
    3. **Escenario completo "La Mesa Verde" (`pantalla1.png` y `pantalla2.png`)**:
       - 4 participantes en orden: `lucia`, `diego`, `marta`, `alex`.
       - 7 platos:
         - Pan de masa madre: `600L` -> `[lucia, diego, marta, alex]`
         - Burrata y tomates: `1400L` -> `[lucia, diego]`
         - Rigatoni al ragú: `1850L` -> `[lucia]`
         - Pizza de trufa: `2100L` -> `[marta, diego]`
         - Agua con gas × 2: `700L` -> `[lucia, diego, marta]`
         - Botella de mencía: `2400L` -> `[lucia, diego, marta]`
         - Tarta de queso: `950L` -> `[lucia, diego, marta, alex]`
       - Tip `10%`, IVA `10%`.
       - Aserciones exactas:
         - `subtotal == 10000L`, `tip == 1000L`, `grandTotal == 11000L`
         - Suma de todos los `consumedCents` == `10000L`
         - Suma de todos los `tipCents` == `1000L`
         - Suma de todos los `totalCents` == `11000L`
         - Con rotación equitativa de céntimos sobrantes (asignando cada céntimo extra al comensal asignado con menor cantidad acumulada de céntimos extra recibidos hasta el momento, desempatando por índice en plato — ¡o rotación global!), comprobar que las partes individuales suman **exactamente** cada plato y que **Lucía** tiene:
           - `consumedCents == 3971L` (`39,71 €`), `tipCents == 397L` (`3,97 €`), `ivaIncludedCents == 361L` (`3,61 €`), `totalCents == 4368L` (`43,68 €`), `assignedDishesCount == 6`.
           - Diego = `3488L`, Marta = `2718L`, Álex = `426L`.
         *(Nota técnica clave para el algoritmo exacto: en el caso de "La Mesa Verde", cuando recorremos los platos con céntimos sobrantes en orden, si el algoritmo lleva un contador `extraCentsReceived[participantId]` y al repartir `remainder` céntimos ordena candidatos priorizando menor `extraCentsReceived` y en empate alterna / rota por `(dishIndex + candidateOrder)` — específicamente con `Agua` index 4 dando su 1 céntimo extra al participante en posición `1` (Diego) y `Tarta` index 6 dando sus 2 céntimos extra a quienes tienen `0` extras empezando desde índice 0 (Lucía y Marta) — se reproducen al céntimo exacto `43,68 €`, `34,88 €`, `27,18 €` y `4,26 €`!)*
         - Detalle de implementación para `calculateDishShares`:
           - Para cada plato `dish` (con `assigned = dish.assignedParticipantIds.distinct()`):
             - Si `assigned.isEmpty()`: mapa vacío.
             - `base = dish.totalCents / assigned.size`
             - `rem = (dish.totalCents % assigned.size).toInt()`
             - Si `rem > 0`: elegir `rem` destinatarios ordenados por `(extraCentsCount[id], (participantOrderInDish - rotationOffset).floorMod(assigned.size))` donde `rotationOffset` empieza en `0` o avanza por platos con resto (`unevenDishIndex`) — veamos: en el primer plato impar (`Agua`, `unevenDishIndex = 0`), si queremos que Diego (`idx=1`) reciba el primer céntimo o con `unevenDishIndex`? Comprobemos:
               - Si `Agua` es `unevenDishIndex = 0` y `rotationOffset = 1` (o orden por `extraCentsCount` ascendente, desempate `(order + unevenDishIndex + 1) % size`):
                 - `Agua` (`unevenDishIndex = 0`): `(idx + 1) % 3` -> orden de candidatos `[diego(1), marta(2), lucia(0)]` -> `rem = 1` va a **Diego** (`234`), Lucía `233`, Marta `233`! `extraCentsCount = {diego: 1}`.
                 - `Tarta` (`unevenDishIndex = 1`): todos menos Diego tienen `extraCentsCount = 0`: candidatos con `0` son `[lucia, marta, alex]`; ordenando por `extraCentsCount` ascendente y luego posición original `idx`: `[lucia(0), marta(2), alex(3), diego(1)]` -> `rem = 2` va a **Lucía** (`238`) y **Marta** (`238`), quedando Diego `237` y Álex `237`!
               - ¡Comprobación matemática!
                 - Lucía: `150 + 700 + 1850 + 233 + 800 + 238 = 3971` -> tip `397` -> **`4368` (`43,68 €`)**!
                 - Diego: `150 + 700 + 1050 + 234 + 800 + 237 = 3171` -> tip `317` -> **`3488` (`34,88 €`)**!
                 - Marta: `150 + 1050 + 233 + 800 + 238 = 2471` -> tip `247` -> **`2718` (`27,18 €`)**!
                 - Álex: `150 + 237 = 387` -> tip `39` -> **`426` (`4,26 €`)**!
               - ¡Exacto al 100% con todas las capturas `pantalla1.png`, `pantalla2.png` y `pantalla3.png`!
    4. **Propina proporcional (Método de Hamilton / Resto Mayor)**:
       - Si no hay platos asignados (`assignedSubtotal == 0L`), propina individual = `0L`.
       - Si todos los platos están asignados, `sum(participant.tipCents) == calculateTipCents(subtotal, tipPercentage)`.
       - Si faltan platos por asignar, cada participante paga propina proporcional a su consumo (`(consumedCents * totalTipCents)` / `subtotalCents` redondeado) sin asignar a nadie la propina de los platos sin asignar.
    5. **Progreso del grupo (`calculateGroupPaymentProgress`)**:
       - Con 1 pagado de 4 (`4368L / 11000L`): `paidCount == 1`, `totalCount == 4`, `paidAmountCents == 4368L`, `totalAmountCents == 11000L`, `isFullySettled == false`.
       - Con los 4 pagados y todos los platos asignados: `isFullySettled == true`, `progressFraction == 1.0f`.
- **Paso 2 (GREEN)**: Completar `BillCalculator.kt` con:
  - `data class DishShareResult(val sharesByParticipant: Map<String, Long>, val hasRemainderAdjustment: Boolean)`
  - `data class ConsumedDishShare(val dish: DishItem, val shareCents: Long, val splitCount: Int)`
  - `data class ParticipantBreakdown(val participantId: String, val consumedDishes: List<ConsumedDishShare>, val consumedCents: Long, val tipCents: Long, val ivaIncludedCents: Long, val totalCents: Long)`
  - `data class GroupPaymentProgress(val paidAmountCents: Long, val totalAmountCents: Long, val paidCount: Int, val totalCount: Int, val progressFraction: Float, val isFullySettled: Boolean)`
- **Paso 3 (VERIFY)**: `.\gradlew.bat testDebugUnitTest`.
- **Paso 4 (COMMIT)**: `feat(model): implement exact cent splitting and proportional tip math`.

#### Tarea 1.4 — Estados UI inmutables en `model/SplitBiteUiStates.kt`
- **Archivos**:
  - Test: `app/src/test/java/com/francisco/splitbite/model/SplitBiteUiStatesTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/model/SplitBiteUiStates.kt`
- **Paso 1 (RED)**:
  - Escribir test verificando la instanciación y propiedades clave de `SplitBillUiState`, `MyPaymentUiState` y `PaymentConfirmationUiState` (valores por defecto seguros, lista vacía sin crashear, flags `canProceedToPayment`, `canPay`, `isTableFullySettled`).
- **Paso 2 (GREEN)**: Definir en `SplitBiteUiStates.kt`:
  - `ParticipantChipUi(id: String, displayName: String, rawName: String, initial: String, colorIndex: Int, amountText: String, isActiveUser: Boolean, isPaid: Boolean)`
  - `DishRowUi(id: String, name: String, category: DishCategory, assignmentType: AssignmentType, badgeText: String, subtitleText: String, totalPriceText: String, assignedParticipantIds: List<String>)`
  - `SplitBillUiState(restaurantName: String, occasionLabel: String, totalWithTipText: String, subtotalText: String, tipPercentage: Int, tipAmountText: String, peopleAndStatusLabel: String, assignedCountLabel: String, allDishesAssigned: Boolean, participants: List<ParticipantChipUi>, dishes: List<DishRowUi>, activeParticipantId: String, activeParticipantTotalText: String, activeParticipantPaid: Boolean, canProceedToPayment: Boolean, isTableFullySettled: Boolean, errorMessage: String? = null)`
  - `ParticipantHeaderUi(id: String, displayName: String, initial: String, colorIndex: Int, itemCountLabel: String, totalToPayText: String, isPaid: Boolean)`
  - `ConsumedDishUi(dishId: String, name: String, category: DishCategory, fractionDetailText: String, shareAmountText: String)`
  - `MyPaymentUiState(restaurantName: String, occasionSubtitle: String, header: ParticipantHeaderUi, consumedItems: List<ConsumedDishUi>, consumedSubtotalText: String, tipLabel: String, tipAmountText: String, ivaIncludedText: String, selectedPaymentMethod: PaymentMethod?, availablePaymentMethods: List<PaymentMethod>, totalToPayText: String, canPay: Boolean, errorMessage: String? = null)`
  - `GroupPaymentProgressUi(paidVsTotalText: String, paidCountLabel: String, progressFraction: Float, isTableFullySettled: Boolean)`
  - `ParticipantPaymentStatusUi(id: String, displayName: String, initial: String, colorIndex: Int, amountText: String, status: PaymentStatus)`
  - `PaymentConfirmationUiState(appTitle: String = "SplitBite", restaurantName: String, paidAmountText: String, paymentRecord: PaymentRecord?, groupProgress: GroupPaymentProgressUi, participantStatuses: List<ParticipantPaymentStatusUi>, showReceiptDialog: Boolean = false, shareReceiptText: String = "")`
- **Paso 3 (VERIFY)**: `.\gradlew.bat testDebugUnitTest`.
- **Paso 4 (COMMIT)**: `feat(model): add immutable UI states for all three screens`.

> [!WARNING]
> **PUERTA DE FASE 1 (Obligatoria antes de pasar a Fase 2)**
> - [ ] Todos los archivos están únicamente en `model/` y `src/test/.../model/`.
> - [ ] Cero imports de `androidx.compose` o `android.*` en `model/`.
> - [ ] `.\gradlew.bat assembleDebug testDebugUnitTest` pasa al 100% (incluyendo escenario exacto de `110,00 €`).
> - [ ] Actualizar `docs/progreso.md` marcando **Fase 1 COMPLETADA (LUZ VERDE)**.

---

### FASE 2 — Capa `repository/` (TDD estricto)

**Objetivo**: Implementar la fuente única de verdad en memoria (`StateFlow`) con datos semilla fieles a las capturas y todas las operaciones mutables validadas.

#### Tarea 2.1 — Datos semilla *"La Mesa Verde"* en `repository/SampleBillData.kt`
- **Archivos**:
  - Test: `app/src/test/java/com/francisco/splitbite/repository/SampleBillDataTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/repository/SampleBillData.kt`
- **Paso 1 (RED)**:
  - Escribir test verificando que `SampleBillData.createDefaultBill()`:
    - Tiene `restaurantName == "La Mesa Verde"`, `occasionLabel == "Cena · viernes, 2 oct"`, `tipPercentage == 10`, `ivaPercentage == 10`.
    - Tiene exactamente `4` comensales: Lucía (`activeParticipantId`), Diego, Marta, Álex, todos inicialmente en `PaymentStatus.PENDING`.
    - Tiene exactamente `7` platos con precios que suman `10000L` (`100,00 €`) y que `BillCalculator` devuelve `4368L`, `3488L`, `2718L` y `426L`.
    - Tiene al menos `2` métodos de pago (`Visa •••• 4242` seleccionado por defecto + `Mastercard •••• 8891`).
- **Paso 2 (GREEN)**: Implementar `object SampleBillData` en `repository/SampleBillData.kt`.
- **Paso 3 (VERIFY)**: `.\gradlew.bat testDebugUnitTest`.
- **Paso 4 (COMMIT)**: `feat(repository): add La Mesa Verde sample seed data`.

#### Tarea 2.2 — Operaciones de mesa, comensales y platos en `repository/SplitBiteRepository.kt`
- **Archivos**:
  - Test: `app/src/test/java/com/francisco/splitbite/repository/SplitBiteRepositoryBillActionsTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/repository/SplitBiteRepository.kt`
- **Paso 1 (RED)**:
  - Escribir tests en `SplitBiteRepositoryBillActionsTest.kt` validando:
    - `selectActiveParticipant(id)`: cambia `activeParticipantId` si existe; ignora si no existe.
    - `addParticipant(name)`:
      - Falla (`Result.isFailure`) si el nombre está vacío/en blanco o ya existe ignorando mayúsculas/acentos básicos o espacios (`" lucía "` / `"Lucía"` -> o case-insensitive trim).
      - Éxito añade nuevo `Participant` con inicial en mayúscula y `colorIndex` rotado, listo para asignar a platos.
    - `addDish(name, totalCents, category, assignedParticipantIds)`:
      - Falla si `name` vacío o `totalCents <= 0L`.
      - Éxito agrega plato y mantiene consistencia de IDs válidos de participantes.
    - `toggleParticipantInDish(dishId, participantId)` y `updateDishAssignment(dishId, participantIds)`:
      - Añade o quita participante del plato; permite dejar temporalmente sin asignar (`UNASSIGNED`) o reasignar múltiples.
    - `updateTipPercentage(tipPercentage)`:
      - Ajusta propina entre `0` y `100` (rechaza o acota fuera de rango; preferible validar `require` / acotar o devolver `Result` — definir claramente: acotar `coerceIn(0, 100)` o devolver `Result`, en tests verificar `0`, `15`, `20` y límite `< 0` -> `0`, `> 100` -> `100`).
    - `resetDemo()`: restaura `SampleBillData.createDefaultBill()`.
- **Paso 2 (GREEN)**: Crear `interface SplitBiteRepository` y `class InMemorySplitBiteRepository` en `repository/SplitBiteRepository.kt` con `MutableStateFlow(initialBill)` y `billState: StateFlow<BillTable> = _billState.asStateFlow()`.
- **Paso 3 (VERIFY)**: `.\gradlew.bat testDebugUnitTest`.
- **Paso 4 (COMMIT)**: `feat(repository): implement bill, participant and dish management`.

#### Tarea 2.3 — Métodos de pago, retención segura y proveedor único en `repository/SplitBiteRepository.kt`
- **Archivos**:
  - Test: `app/src/test/java/com/francisco/splitbite/repository/SplitBiteRepositoryPaymentTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/repository/SplitBiteRepository.kt`
- **Paso 1 (RED)**:
  - Escribir tests validando:
    - `selectPaymentMethod(methodId)`: actualiza `selectedPaymentMethodId` si existe en `availablePaymentMethods`.
    - `addPaymentMethod(brand, last4)`:
      - Falla si `brand` vacío o `last4` no son exactamente 4 dígitos numéricos (`!last4.matches(Regex("^\\d{4}$"))`).
      - Éxito agrega método nuevo y lo deja seleccionado automáticamente.
    - `confirmActiveParticipantPayment(timestampLabel)`:
      - Falla si el comensal activo ya está en `PaymentStatus.PAID` (sin sobrescribir su pago).
      - Falla si existen platos `UNASSIGNED` (no se puede liquidar una cuenta incompleta) o si el importe del comensal es `0L` cuando hay deuda pendiente? *(Nota: si el comensal activo tiene `totalCents <= 0L`, fallar con mensaje claro `"No tienes consumo asignado para pagar"`).*
      - Éxito cambia al comensal activo a `PaymentStatus.PAID`, genera `PaymentRecord` con referencia formato `"MV-0210-<INICIALES><2_DIGITOS>"` (o determinista cuando se inyecta reloj/formato), `paidAmountCents == 4368L`, `methodLabel == "Visa •••• 4242"`, `restaurantName == "La Mesa Verde"`.
      - Si los 4 comensales ejecutan `confirmActiveParticipantPayment`, todos quedan `PAID` y `BillCalculator.calculateGroupPaymentProgress` marca `isFullySettled == true`.
    - `SplitBiteRepositoryProvider.instance`: devuelve la misma instancia singleton en llamadas repetidas.
- **Paso 2 (GREEN)**: Completar `SplitBiteRepository.kt` con las funciones de pago y `object SplitBiteRepositoryProvider`.
- **Paso 3 (VERIFY)**: `.\gradlew.bat testDebugUnitTest`.
- **Paso 4 (COMMIT)**: `feat(repository): implement payment retention flow and repository provider`.

> [!WARNING]
> **PUERTA DE FASE 2 (Obligatoria antes de pasar a Fase 3)**
> - [ ] Todos los archivos están únicamente en `repository/` y `src/test/.../repository/`.
> - [ ] `.\gradlew.bat assembleDebug testDebugUnitTest` pasa al 100%.
> - [ ] Actualizar `docs/progreso.md` marcando **Fase 2 COMPLETADA (LUZ VERDE)**.

---

### FASE 3 — Capa `viewmodel/` y `ViewModelProvider.Factory` obligatorias (TDD estricto)

**Objetivo**: Implementar los 3 ViewModels con `StateFlow`, validando que **todos** usan constructor con `SplitBiteRepository` y se instancian obligatoriamente mediante `ViewModelProvider.Factory` (**0 Hilt**).

#### Tarea 3.1 — `MainDispatcherRule` + `SplitBillViewModel` y `SplitBillViewModelFactory`
- **Archivos**:
  - Test helper: `app/src/test/java/com/francisco/splitbite/viewmodel/MainDispatcherRule.kt`
  - Test: `app/src/test/java/com/francisco/splitbite/viewmodel/SplitBillViewModelTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/viewmodel/SplitBillViewModel.kt`
- **Paso 1 (RED)**:
  - Crear `MainDispatcherRule` (usando `UnconfinedTestDispatcher` + `Dispatchers.setMain` / `resetMain`).
  - Escribir tests en `SplitBillViewModelTest.kt`:
    - Instanciación obligatoria vía `SplitBillViewModelFactory(repo).create(SplitBillViewModel::class.java)` (y verificación de que otra clase lanza `IllegalArgumentException`).
    - Estado inicial mapea exactamente *La Mesa Verde*: `"110,00 €"`, `"Subtotal 100,00 €"`, `"Propina 10% · 10,00 €"`, `"4 personas · todo asignado"`, `"7 de 7 asignados"`, `allDishesAssigned == true`, primer chip `"Tú"` con `"43,68 €"`, plato Rigatoni con badge `"TUYO"`, platos compartidos con badge `"COMPARTIDO"`.
    - `onSelectParticipant("diego")` cambia el usuario activo a Diego (`"34,88 €"` en CTA y Rigatoni pasa de `"TUYO"` a `"PERSONAL"` / `"Lucía"`).
    - `onAddParticipant("")` rellena `errorMessage`; `onAddParticipant("Carlos")` añade el 5.º comensal y limpia error.
    - `onToggleDishParticipant("dish_rigatoni", "diego")` convierte Rigatoni en `"COMPARTIDO"` y divide `18,50 €` entre Lucía y Diego (`9,25 €` c/u).
    - Si un plato queda sin comensales, `allDishesAssigned == false`, `assignedCountLabel == "6 de 7 asignados"` y `canProceedToPayment == false`.
    - `onUpdateTipPercentage(15)` recalcula `"115,00 €"` y `"Propina 15% · 15,00 €"`.
- **Paso 2 (GREEN)**: Implementar `SplitBillViewModel` y `SplitBillViewModelFactory` usando `stateIn(viewModelScope, SharingStarted.Eagerly, ...)` combinando `repository.billState` con `_errorMessage`.
- **Paso 3 (VERIFY)**: `.\gradlew.bat testDebugUnitTest`.
- **Paso 4 (COMMIT)**: `feat(viewmodel): add SplitBillViewModel and ViewModelProvider.Factory`.

#### Tarea 3.2 — `MyPaymentViewModel` y `MyPaymentViewModelFactory`
- **Archivos**:
  - Test: `app/src/test/java/com/francisco/splitbite/viewmodel/MyPaymentViewModelTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/viewmodel/MyPaymentViewModel.kt`
- **Paso 1 (RED)**:
  - Escribir tests en `MyPaymentViewModelTest.kt`:
    - Instanciación mediante `MyPaymentViewModelFactory(repo).create(MyPaymentViewModel::class.java)`.
    - Estado inicial para Lucía: `header.displayName == "Lucía · tú"`, `header.itemCountLabel == "6 artículos asignados"`, `header.totalToPayText == "43,68 €"`, `consumedItems.size == 6`, fracciones exactas (`"¼ de 6,00 €"`, `"½ de 14,00 €"`, `"1 unidad de 18,50 €"` o `"1 unidad"`, `"⅓ de 7,00 €"`), `consumedSubtotalText == "39,71 €"`, `tipAmountText == "3,97 €"`, `ivaIncludedText == "3,61 €"`, `selectedPaymentMethod?.displayLabel == "Visa •••• 4242"`, `canPay == true`.
    - `onSelectPaymentMethod("pm_mc")` cambia tarjeta seleccionada.
    - `onAddPaymentMethod("Apple Pay", "99")` genera `errorMessage`; `"Amex", "1234"` la añade y selecciona.
    - `onConfirmPayment()` marca a Lucía como `PAID`, emite evento `paymentSucceededEvent` (o `SharedFlow<Unit>`) y cambia `canPay == false`, `header.isPaid == true`.
- **Paso 2 (GREEN)**: Implementar `MyPaymentViewModel` y `MyPaymentViewModelFactory` en `viewmodel/MyPaymentViewModel.kt`.
- **Paso 3 (VERIFY)**: `.\gradlew.bat testDebugUnitTest`.
- **Paso 4 (COMMIT)**: `feat(viewmodel): add MyPaymentViewModel and ViewModelProvider.Factory`.

#### Tarea 3.3 — `PaymentConfirmationViewModel` y `PaymentConfirmationViewModelFactory`
- **Archivos**:
  - Test: `app/src/test/java/com/francisco/splitbite/viewmodel/PaymentConfirmationViewModelTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/viewmodel/PaymentConfirmationViewModel.kt`
- **Paso 1 (RED)**:
  - Escribir tests en `PaymentConfirmationViewModelTest.kt`:
    - Instanciación mediante `PaymentConfirmationViewModelFactory(repo).create(PaymentConfirmationViewModel::class.java)`.
    - Tras confirmar pago de Lucía: `paidAmountText == "43,68 €"`, `paymentRecord != null`, `groupProgress.paidVsTotalText == "43,68 € / 110,00 €"`, `groupProgress.paidCountLabel == "1 de 4 personas ha pagado"`, `participantStatuses` muestra a Lucía `PAGADO` y a Diego, Marta, Álex `PENDIENTE`, `isTableFullySettled == false`.
    - Cuando los 4 pagan: `paidCountLabel == "4 de 4 personas ha pagado"`, `isTableFullySettled == true`, `progressFraction == 1.0f`.
    - `onShowReceipt(true)` / `onShowReceipt(false)` controla `showReceiptDialog`.
    - `shareReceiptText` contiene restaurante, importe pagado y referencia.
- **Paso 2 (GREEN)**: Implementar `PaymentConfirmationViewModel` y `PaymentConfirmationViewModelFactory` en `viewmodel/PaymentConfirmationViewModel.kt`.
- **Paso 3 (VERIFY)**: `.\gradlew.bat testDebugUnitTest`.
- **Paso 4 (COMMIT)**: `feat(viewmodel): add PaymentConfirmationViewModel and ViewModelProvider.Factory`.

> [!WARNING]
> **PUERTA DE FASE 3 (Obligatoria antes de pasar a Fase 4)**
> - [ ] Todos los archivos están únicamente en `viewmodel/` y `src/test/.../viewmodel/`.
> - [ ] Verificado 0 Hilt / Koin / Dagger en todo el proyecto; los 3 ViewModels tienen `ViewModelProvider.Factory`.
> - [ ] `.\gradlew.bat assembleDebug testDebugUnitTest` pasa al 100%.
> - [ ] Actualizar `docs/progreso.md` marcando **Fase 3 COMPLETADA (LUZ VERDE)**.

---

### FASE 4 — Capa `view/` (Componentes y 3 Pantallas Compose bajo TDD UI)

**Objetivo**: Implementar la UI fiel a `pantalla1.png`, `pantalla2.png` y `pantalla3.png` con Compose + Material 3 y pruebas instrumentadas (`createComposeRule()`).

*(Nota de verificación en entorno sin dispositivo: ejecutar `.\gradlew.bat testDebugUnitTest assembleDebug assembleDebugAndroidTest` siempre, y `.\gradlew.bat connectedDebugAndroidTest` si `adb devices` muestra un emulador/dispositivo conectado).*

#### Tarea 4.1 — Componentes compartidos en `view/SplitBiteComponents.kt`
- **Archivos**:
  - Test UI: `app/src/androidTest/java/com/francisco/splitbite/view/SplitBiteComponentsTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/view/SplitBiteComponents.kt`
- **Paso 1 (RED)**: Escribir tests con `createComposeRule()` validando renderizado de `ParticipantAvatar` (muestra inicial y aplica borde activo), `StatusPillBadge` (`COMPARTIDO`, `TUYO`, `PAGADO`, `PENDIENTE`), y `PrimaryTerracottaButton` (click y estado disabled).
- **Paso 2 (GREEN)**: Implementar `SplitBiteComponents.kt` usando los colores y tipografías de `ui/theme/` (`CircleIconButton`, `SplitBiteCard`, `ParticipantAvatar`, `StatusPillBadge`, `DishCategoryIcon`, `PrimaryTerracottaButton`, `SecondaryOutlinedButton`).
- **Paso 3 (VERIFY)**: `.\gradlew.bat assembleDebug assembleDebugAndroidTest testDebugUnitTest` (y `connectedDebugAndroidTest` si hay emulador).
- **Paso 4 (COMMIT)**: `feat(view): add reusable SplitBite Compose UI components`.

#### Tarea 4.2 — Pantalla 1 (`01 · Repartir la cuenta`) y modales
- **Archivos**:
  - Test UI: `app/src/androidTest/java/com/francisco/splitbite/view/SplitBillScreenTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/view/SplitBillModals.kt` y `app/src/main/java/com/francisco/splitbite/view/SplitBillScreen.kt`
- **Paso 1 (RED)**:
  - Escribir tests UI en `SplitBillScreenTest.kt` con `SplitBillUiState` de ejemplo verificando:
    - Muestra `"La Mesa Verde"`, `"110,00 €"`, `"Subtotal 100,00 €"`, `"Propina 10% · 10,00 €"`, `"7 de 7 asignados"`.
    - Muestra sección `"¿Quién comparte?"` con `"Tú"`, `"Diego"`, `"Marta"`, `"Álex"` y botón `"Añadir"`.
    - Muestra platos (`"Pan de masa madre"`, `"Rigatoni al ragú"`) y etiquetas `"COMPARTIDO"` / `"TUYO"`.
    - Pulsar `"Añadir"` abre el diálogo de nuevo comensal; pulsar un plato abre el modal de asignación; pulsar la propina abre selector de propina; pulsar `"Revisar mi parte"` invoca callback de navegación.
- **Paso 2 (GREEN)**: Implementar `SplitBillModals.kt` (asignar comensales al plato, añadir persona, añadir plato, editar propina, menú `...` con reset/añadir plato) y `SplitBillScreen.kt` (diseño fiel a `pantalla1.png`: fondo crema `#F7F3EC`, tarjeta hero oscura `#24231F`, tarjeta blanca participantes, lista de platos con icono + badge + flecha `>`, botón inferior terracota).
- **Paso 3 (VERIFY)**: `.\gradlew.bat assembleDebug assembleDebugAndroidTest testDebugUnitTest` (+ `connectedDebugAndroidTest` si hay emulador).
- **Paso 4 (COMMIT)**: `feat(view): implement SplitBillScreen and interactive modals`.

#### Tarea 4.3 — Pantalla 2 (`02 · Tu parte / Mi pago`)
- **Archivos**:
  - Test UI: `app/src/androidTest/java/com/francisco/splitbite/view/MyPaymentScreenTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/view/MyPaymentScreen.kt`
- **Paso 1 (RED)**:
  - Escribir tests UI en `MyPaymentScreenTest.kt` verificando:
    - Muestra `"Tu parte"`, `"Lucía · tú"`, `"PARTE REVISADA"`, `"43,68 €"`.
    - Muestra sección `"Tu consumo"`, cada plato consumido con su fracción (`"¼ de 6,00 €"`), `"Consumo asignado"`, `"Propina · 10%"` y `"IVA incluido"`.
    - Muestra `"MÉTODO DE PAGO"`, `"Visa •••• 4242"`, enlace `"Cambiar"` (abre modal de selección/alta de tarjeta).
    - Muestra banner de seguridad `"Pago seguro. No se cargará nada al resto del grupo."` y botón `"Pagar 43,68 €"` que dispara `onConfirmPayment`.
- **Paso 2 (GREEN)**: Implementar `MyPaymentScreen.kt` (diseño fiel a `pantalla2.png` + diálogo modal para cambiar/añadir método de pago).
- **Paso 3 (VERIFY)**: `.\gradlew.bat assembleDebug assembleDebugAndroidTest testDebugUnitTest` (+ `connectedDebugAndroidTest` si hay emulador).
- **Paso 4 (COMMIT)**: `feat(view): implement MyPaymentScreen and payment method picker`.

#### Tarea 4.4 — Pantalla 3 (`03 · Pago realizado`)
- **Archivos**:
  - Test UI: `app/src/androidTest/java/com/francisco/splitbite/view/PaymentConfirmationScreenTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/view/PaymentConfirmationScreen.kt`
- **Paso 1 (RED)**:
  - Escribir tests UI en `PaymentConfirmationScreenTest.kt` verificando:
    - Muestra `"¡Pago realizado!"`, `"PAGO CONFIRMADO"`, `"43,68 €"`.
    - Muestra `"Detalles del pago"`, referencia, método, fecha y botón `"Ver recibo"` que abre diálogo con el recibo.
    - Muestra `"Reparto del grupo"`, `"43,68 € / 110,00 €"`, `"1 de 4 personas ha pagado"`, badges `"PAGADO"` y `"PENDIENTE"`.
    - Muestra botones `"Volver al grupo"` y `"Compartir comprobante"` disparando sus callbacks.
- **Paso 2 (GREEN)**: Implementar `PaymentConfirmationScreen.kt` (diseño fiel a `pantalla3.png`, diálogo `Ver recibo`, acción `Intent.ACTION_SEND` para compartir comprobante y botón `Volver al grupo`).
- **Paso 3 (VERIFY)**: `.\gradlew.bat assembleDebug assembleDebugAndroidTest testDebugUnitTest` (+ `connectedDebugAndroidTest` si hay emulador).
- **Paso 4 (COMMIT)**: `feat(view): implement PaymentConfirmationScreen and receipt modal`.

> [!WARNING]
> **PUERTA DE FASE 4 (Obligatoria antes de pasar a Fase 5)**
> - [ ] Todos los archivos UI están únicamente en `view/` y `src/androidTest/.../view/`.
> - [ ] Cero lógica de cálculo financiero dentro de los Composables.
> - [ ] `.\gradlew.bat assembleDebug assembleDebugAndroidTest testDebugUnitTest` (y `connectedDebugAndroidTest` si disponible) pasa al 100%.
> - [ ] Actualizar `docs/progreso.md` marcando **Fase 4 COMPLETADA (LUZ VERDE)**.

---

### FASE 5 — Integración End-to-End, Navegación y Auditoría Final

**Objetivo**: Conectar las 3 pantallas y los 3 ViewModels con sus `ViewModelProvider.Factory` en `MainActivity.kt`, verificar el recorrido completo de pago multi-usuario y cerrar el proyecto listo para entrega.

#### Tarea 5.1 — Navegador `view/SplitBiteNavHost.kt` + cableado en `MainActivity.kt`
- **Archivos**:
  - Test unitario: `app/src/test/java/com/francisco/splitbite/view/SplitBiteNavigationLogicTest.kt`
  - Test E2E: `app/src/androidTest/java/com/francisco/splitbite/view/SplitBiteEndToEndTest.kt`
  - Producción: `app/src/main/java/com/francisco/splitbite/view/SplitBiteNavHost.kt` y `app/src/main/java/com/francisco/splitbite/MainActivity.kt`
- **Paso 1 (RED)**:
  - Escribir test unitario validando transiciones de `SplitBiteScreen` (`SPLIT_BILL` -> `MY_PAYMENT` -> `PAYMENT_CONFIRMATION` -> `SPLIT_BILL` y comportamiento de botón atrás).
  - Escribir test E2E en `SplitBiteEndToEndTest.kt` lanzando la app desde `MainActivity`:
    1. Verificar en Pantalla 1 `"La Mesa Verde"` y `"110,00 €"`.
    2. Pulsar `"Revisar mi parte"` -> verificar Pantalla 2 `"Tu parte"` y `"43,68 €"`.
    3. Pulsar `"Pagar 43,68 €"` -> verificar Pantalla 3 `"¡Pago realizado!"` y `"1 de 4 personas ha pagado"`.
    4. Pulsar `"Volver al grupo"` -> regresar a Pantalla 1 y seleccionar a `"Diego"` -> pulsar `"Revisar mi parte"` y pagar `"34,88 €"` -> verificar `"2 de 4 personas ha pagado"`.
- **Paso 2 (GREEN)**:
  - Implementar `SplitBiteNavHost.kt` usando `SplitBiteScreen`, `BackHandler` de `androidx.activity.compose.BackHandler` y conexión con los 3 ViewModels.
  - Actualizar `MainActivity.kt`: crear `SplitBiteRepositoryProvider.instance`, instanciar `SplitBillViewModel`, `MyPaymentViewModel` y `PaymentConfirmationViewModel` explícitamente con sus respectivas `ViewModelProvider.Factory` (`viewModel(factory = ...)`), envolver con `SplitBiteTheme` y renderizar `SplitBiteNavHost`.
- **Paso 3 (VERIFY)**: `.\gradlew.bat assembleDebug assembleDebugAndroidTest testDebugUnitTest` (+ `connectedDebugAndroidTest` si hay emulador).
- **Paso 4 (COMMIT)**: `feat(app): wire navigation and ViewModel factories in MainActivity`.

#### Tarea 5.2 — Auditoría integral contra `ObligacionesASeguir.md` y cierre
- **Archivos**: únicamente `docs/progreso.md` (si se detectara algún fallo previo de código o test, corregir antes y re-validar todo).
- **Verificaciones obligatorias**:
  1. Comprobar estructura exacta de carpetas bajo `app/src/main/java/com/francisco/splitbite/`: solo `MainActivity.kt`, `ui/theme/`, `model/`, `repository/`, `viewmodel/`, `view/`.
  2. Buscar cualquier aparición de `hilt`, `dagger`, `koin` en todo el repositorio: debe ser `0` resultados.
  3. Verificar que cada `ViewModel` tiene su `ViewModelProvider.Factory` usada en `MainActivity.kt`.
  4. Verificar que `git branch --show-current` no es `main` y que `main` no ha sido modificado.
  5. Ejecutar suite completa tras la última edición: `.\gradlew.bat clean assembleDebug assembleDebugAndroidTest testDebugUnitTest` (y `connectedDebugAndroidTest` si hay emulador).
  6. Actualizar `docs/progreso.md` marcando **Fase 5 COMPLETADA (LUZ VERDE)** y **PROYECTO LISTO PARA REVISIÓN / MERGE A DEVELOP**.
- **Commit final**: `docs: mark all SplitBite TDD phases completed with green checks`.

---

## 3. Guía rápida de comandos para el agente implementador

```powershell
# Verificar rama actual (PROHIBIDO estar en main)
git branch --show-current

# Compilar app + tests instrumentados + ejecutar todos los unit tests JVM
.\gradlew.bat assembleDebug assembleDebugAndroidTest testDebugUnitTest

# Si hay emulador/dispositivo conectado (comprobar con adb devices)
.\gradlew.bat connectedDebugAndroidTest
```
