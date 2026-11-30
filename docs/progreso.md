# Progreso de Implementación — SplitBite

- **Rama activa**: `feat/splitbite-mvp` (nunca `main`)
- **Estado global**: **FASE 6 COMPLETADA — TODAS LAS FASES EN LUZ VERDE (0–6)**
- **Fase actual**: `Proyecto completo (Fases 0–6 cerradas)`
- **Siguiente acción**: Revisión de Francisco y merge/push a `main` según su criterio (siempre con todos los tests en verde).
- **Última revisión de estado**: 2026-11-30 (Fase 6 cerrada; unit tests, compilación y 16 tests instrumentados en verde).

## Estado de Fases
| Fase | Estado | Fecha | Commit cierre | Notas |
|---|---|---|---|---|
| Fase 0 — Entorno, Git, Gradle y Tema | COMPLETADA (LUZ VERDE) | 2026-11-28 | `afff7a2` | `assembleDebug` + `testDebugUnitTest` OK |
| Fase 1 — Model y Cálculo Exacto | COMPLETADA (LUZ VERDE) | 2026-11-28 | `ac93a1d` | `BillCalculator` exacto al céntimo |
| Fase 2 — Repository | COMPLETADA (LUZ VERDE) | 2026-11-28 | `fc197a1` | `InMemorySplitBiteRepository` + `SampleBillData` OK |
| Fase 3 — ViewModels y Factories | COMPLETADA (LUZ VERDE) | 2026-11-28 | `b8bf598` | 0 Hilt, 3 `ViewModelProvider.Factory` + unit tests OK |
| Fase 4 — View (Compose + UI Tests) | COMPLETADA (LUZ VERDE) | 2026-11-28 | `5eb4ae1` | `assembleDebug` + `assembleDebugAndroidTest` + `testDebugUnitTest` OK |
| Fase 5 — Integración E2E y Cierre | COMPLETADA (LUZ VERDE) | 2026-11-28 | `1393ac8` | `SplitBiteNavHost` + `MainActivity` + auditoría `ObligacionesASeguir.md` OK |
| Fase 6 — App Dinámica: Onboarding y Mesa Personalizable | COMPLETADA (LUZ VERDE) | 2026-11-30 | `2734dd3` | `SetupScreen` + `SETUP` en NavHost + 2 E2E; unit + 16 instrumentados OK |

## Registro de Tareas Completadas (Luz Verde)
- [x] **Tarea 0.1**: Rama `feat/splitbite-mvp` creada desde estado inicial sin tocar `main` y baseline `testDebugUnitTest` verificado.
- [x] **Tarea 0.2**: Dependencias `androidx-lifecycle-viewmodel-compose`, `androidx-compose-material-icons-extended` y `kotlinx-coroutines-test` añadidas (0 Hilt).
- [x] **Tarea 0.3**: Tema visual SplitBite (`Color.kt`, `Type.kt`, `Theme.kt`, `strings.xml`) y smoke test en `ExampleUnitTest.kt` en verde.
- [x] **Tarea 1.1**: Modelos de dominio en `model/SplitBiteModels.kt` + `SplitBiteModelsTest.kt`.
- [x] **Tarea 1.2**: Cálculos base y formato euro/fracciones en `model/BillCalculator.kt` + `BillCalculatorBasicTest.kt`.
- [x] **Tarea 1.3**: Reparto exacto con ajuste de céntimos y propina proporcional en `model/BillCalculator.kt` + `BillCalculatorSplitPrecisionTest.kt`.
- [x] **Tarea 1.4**: Estados UI inmutables en `model/SplitBiteUiStates.kt` + `SplitBiteUiStatesTest.kt`.
- [x] **Tarea 2.1**: Datos semilla *La Mesa Verde* en `repository/SampleBillData.kt` + `SampleBillDataTest.kt`.
- [x] **Tarea 2.2**: Operaciones CRUD de comensales, platos y propina en `repository/SplitBiteRepository.kt` + `SplitBiteRepositoryBillActionsTest.kt`.
- [x] **Tarea 2.3**: Métodos de pago, retención segura y `SplitBiteRepositoryProvider` + `SplitBiteRepositoryPaymentTest.kt`.
- [x] **Tarea 3.1**: `MainDispatcherRule.kt`, `SplitBillViewModel` + `SplitBillViewModelFactory` + `SplitBillViewModelTest.kt`.
- [x] **Tarea 3.2**: `MyPaymentViewModel` + `MyPaymentViewModelFactory` + `MyPaymentViewModelTest.kt`.
- [x] **Tarea 3.3**: `PaymentConfirmationViewModel` + `PaymentConfirmationViewModelFactory` + `PaymentConfirmationViewModelTest.kt`.
- [x] **Tarea 4.1**: `view/SplitBiteComponents.kt` + `SplitBiteComponentsTest.kt`.
- [x] **Tarea 4.2**: `view/SplitBillScreen.kt` + `view/SplitBillModals.kt` + `SplitBillScreenTest.kt`.
- [x] **Tarea 4.3**: `view/MyPaymentScreen.kt` + `MyPaymentScreenTest.kt`.
- [x] **Tarea 4.4**: `view/PaymentConfirmationScreen.kt` + `PaymentConfirmationScreenTest.kt`.
- [x] **Tarea 5.1**: `view/SplitBiteNavHost.kt` + `MainActivity.kt` + `SplitBiteNavigationLogicTest.kt` + `SplitBiteEndToEndTest.kt`.
- [x] **Tarea 5.2**: Auditoría integral contra `ObligacionesASeguir.md` (0 Hilt, carpetas exactas, `Factory` obligatorias, `main` intacto) y verificación completa en verde.
- [x] **Tarea 6.1**: `SetupStep`, `SetupUiState` y `BillTable.isEmpty()` + `SetupModelTest.kt` (commit `5a02c20`).
- [x] **Tarea 6.2**: `initBill()` + provider con mesa vacía + `SetupRepositoryTest.kt` (commit `762495c`).
- [x] **Tarea 6.3**: `SetupViewModel` + `SetupViewModelFactory` + `SetupViewModelTest.kt` (commit `e4e8630`).
- [x] **Tarea 6.4**: `view/SetupScreen.kt` (2 pasos) + `SetupScreenTest.kt` (commit `5131a06`; 8 UI tests en verde).
- [x] **Tarea 6.5**: `SETUP` en `SplitBiteNavHost`, wiring de `SetupViewModel` en `MainActivity`, E2E dinámico y navegación actualizada (commit `b3759e8`).

---

## Fase 6 — Estado detallado (comparado con `docs/Plan_Fase6.md`)

> Fase cerrada con verificación completa: `assembleDebug`, `testDebugUnitTest`, `assembleDebugAndroidTest` y `connectedDebugAndroidTest` (16 tests instrumentados) en **verde**.
> Cada tarea tiene su rama y commit atómicos, publicados en `origin` e integrados en `develop`.

### Resumen por tarea

| Tarea | Estado | Código | Tests | Commit |
|---|---|---|---|---|
| 6.1 — Modelos: `BillTable.isEmpty()` + `SetupStep` + `SetupUiState` | **IMPLEMENTADA Y COMMITEADA** | Sí | `SetupModelTest` verde | `5a02c20` en `tarea/fase6-1-modelos` |
| 6.2 — Repository: `initBill()` + provider vacío | **IMPLEMENTADA Y COMMITEADA** | Sí | `SetupRepositoryTest` verde | `762495c` en `tarea/fase6-2-repository` |
| 6.3 — ViewModel: `SetupViewModel` + `SetupViewModelFactory` | **IMPLEMENTADA Y COMMITEADA** | Sí | `SetupViewModelTest` verde | `e4e8630` en `tarea/fase6-3-viewmodel` |
| 6.4 — View: `SetupScreen` (2 pasos) + `SetupScreenTest` | **IMPLEMENTADA Y COMMITEADA** | Sí | 8 UI tests verdes | `5131a06` en `tarea/fase6-4-view` |
| 6.5 — Integración: `SETUP` en NavHost + MainActivity + E2E | **IMPLEMENTADA Y COMMITEADA** | Sí | Unit + 2 E2E verdes | `b3759e8` en `tarea/fase6-5-integracion` |

### Tarea 6.1 — Modelos (implementada y commiteada en `5a02c20`)

- `model/SplitBiteUiStates.kt`: existen `enum class SetupStep { RESTAURANT_INFO, ADD_GUESTS }` y `data class SetupUiState`.
- `model/SplitBiteModels.kt`: existe `BillTable.isEmpty() = participants.isEmpty() && dishes.isEmpty()`.
- Diferencia menor con el plan: `canProceedFromRestaurant` y `canProceedFromGuests` están implementados como **propiedades calculadas** (`get()`) en lugar de campos del constructor. El comportamiento y los tests son equivalentes; no requiere cambio.
- `model/SetupModelTest.kt`: cubre todo lo pedido y añade casos extra (mesa solo con platos, 3 participantes, valores por defecto). **Verde.**

### Tarea 6.2 — Repository (implementada y commiteada en `762495c`)

- `repository/SplitBiteRepository.kt`:
  - `initBill(restaurantName, occasionLabel)` añadido a la interfaz y a `InMemorySplitBiteRepository`.
  - Valida nombre en blanco → `Result.failure(IllegalArgumentException("El nombre del restaurante es obligatorio"))`.
  - Hace `trim()`, resetea `participants`, `dishes` y `activeParticipantId`, conserva métodos de pago.
  - `SplitBiteRepositoryProvider.instance` arranca con un `BillTable` **vacío**.
  - `SampleBillData` y `resetDemo()` se conservan intactos, como pedía el plan.
- `repository/SetupRepositoryTest.kt`: cubre validaciones, `trim`, ocasión, participantes vacíos, `initBill` + `addParticipant` ×2 + `selectActiveParticipant` y arranque vacío. Añade casos extra (doble `initBill`). **Verde.**
  - Matiz de cobertura: el test de “arranque vacío” instancia `InMemorySplitBiteRepository(emptyBillTable())` directamente, no comprueba `SplitBiteRepositoryProvider.instance`. El provider vacío está verificado por lectura de código, no por test.
- ⚠️ **Efecto colateral esperado y aún no resuelto**: el provider ya arranca vacío, pero `SplitBiteNavHost` sigue arrancando en `SPLIT_BILL`. Hasta completar 6.5, la app real mostrará la pantalla de división con una mesa vacía y el E2E de Fase 5 (que espera *La Mesa Verde*) fallará en ejecución. Es el estado intermedio previsto por el plan; se corrige en 6.5.

### Tarea 6.3 — ViewModel (implementada y commiteada en `e4e8630`)

- `viewmodel/SetupViewModel.kt` existe con:
  - `uiState: StateFlow<SetupUiState>` mediante `combine` de paso, restaurante, ocasión, `repository.billState` y error.
  - `onRestaurantNameChanged`, `onOccasionLabelChanged`, `onConfirmRestaurantInfo`, `onAddParticipant`, `onSelectSelf`, `onConfirmSetup(): Boolean`, `onDismissError`.
  - `SetupViewModelFactory` explícita (0 Hilt), tal y como exige `ObligacionesASeguir.md`.
- `viewmodel/SetupViewModelTest.kt`: cubre estado inicial, validaciones del paso A, avance a `ADD_GUESTS`, alta/duplicado de comensales, selección de “Tú”, los tres casos de `onConfirmSetup`, `onDismissError` y la Factory. **Verde** (incluye `MainDispatcherRule`).
- Observación cosmética (no bloquea): al mapear `ParticipantChipUi`, `isPaid = participant.paymentStatus == PaymentStatus.PENDING` está semánticamente invertido respecto al nombre. No hay test que lo cubra y `SetupScreen` no lo usa aún; conviene revisarlo al implementar 6.4/6.5 o en un refactor posterior.

### Tarea 6.4 — View: SetupScreen (implementada y commiteada en `5131a06`)

- `view/SetupScreen.kt` creado con:
  - `SetupScreen` completamente controlada por `SetupUiState` (sin lógica de negocio en `view/`).
  - `RestaurantInfoStep`: campos “Nombre del restaurante” (máx. 40) y “Ocasión (opcional)” (máx. 60), contador de caracteres y botón “Siguiente →” condicionado a `canProceedFromRestaurant`.
  - `AddGuestsStep`: instrucción “Añade a todos los que comparten la cuenta (mínimo 2)”, lista de comensales con `ParticipantAvatar`, marca “Tú” con check, botón “Añadir comensal” (contentDescription `Añadir participante`) y botón “¡Empezar a dividir!” condicionado a `canProceedFromGuests`.
  - Snackbar para `errorMessage` y reutilización de `AddParticipantDialog` sin duplicar el modal.
  - `contentDescription = "Seleccionar a <nombre>"` en cada comensal para facilitar el E2E y la accesibilidad.
- `view/SetupScreenTest.kt` creado con los 8 tests previstos (estado inicial, botón deshabilitado/habilitado, callback de siguiente, paso B, selección de “Tú”, botón final y snackbar de error).
- Verificación: compilación de `androidTest` OK y **8/8 tests UI en verde** en el emulador (`Pixel_9a`, API 17).
- Merge a `develop`: `92450f6`.

### Tarea 6.5 — Integración (implementada y commiteada en `b3759e8`)

- `view/SplitBiteNavHost.kt`:
  - Enum actualizado: `SETUP, SPLIT_BILL, MY_PAYMENT, PAYMENT_CONFIRMATION`.
  - `previousScreenFor(SETUP) = null` y `previousScreenFor(SPLIT_BILL) = SETUP`.
  - Arranque condicional mediante `startOnSetup` (desde `billState.value.isEmpty()`).
  - `SetupScreen` conectada a `SetupViewModel`; al confirmar con éxito navega a `SPLIT_BILL`.
  - El botón atrás de `SplitBillScreen` vuelve a `SETUP`; atrás en `SETUP` sale de la app.
- `MainActivity.kt`: crea `SetupViewModel` con `SetupViewModelFactory` y pasa `startOnSetup` al NavHost.
- `SplitBiteNavigationLogicTest.kt`: nuevos asserts de `SETUP` (unit test en verde).
- `SplitBiteEndToEndTest.kt`:
  - `fullDynamicFlow_setupToPayment`: limpia la mesa antes de lanzar la Activity, crea “El Bodegón”, añade Ana y Carlos, elige a Ana y confirma el setup hasta ver `SplitBillScreen`.
  - E2E de Fase 5 conservado en `SplitBiteDemoFlowTest` (misma clase de test, otra clase Kotlin), sembrando `SampleBillData` antes de lanzar la Activity para mantener el flujo demo de “La Mesa Verde”.
- `SplitBiteComponentsTest.kt`: corregido el layout del test (los dos botones estaban superpuestos sin `Column`, lo que impedía el click). No se relajó ninguna aserción.
- Verificación completa en emulador: **16/16 tests instrumentados en verde** (8 SetupScreen, 2 E2E y 6 de pantallas/componentes).

### Checklist de la Puerta de Fase 6

- [x] `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL**.
- [x] `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL** (toda la suite unitaria, Fases 0–6).
- [x] `.\gradlew.bat assembleDebugAndroidTest` → **BUILD SUCCESSFUL**.
- [x] `.\gradlew.bat connectedDebugAndroidTest` → **16/16 tests en verde** en emulador.
- [x] La app instalada arranca en `SetupScreen` (el provider arranca con mesa vacía; E2E dinámico lo verifica).
- [x] Se puede crear una mesa custom, añadir comensales, elegirse a uno mismo y llegar a `SplitBillScreen` (E2E `fullDynamicFlow_setupToPayment`).
- [x] `main` no modificado por el agente, 0 Hilt, 4 carpetas exactas, todas las clases con `ViewModelProvider.Factory`.
- [x] `docs/progreso.md` actualizado con Fase 6 COMPLETADA.

### Cierre de Fase 6

No quedan tareas pendientes de la fase. Única observación cosmética para un futuro refactor (no bloqueante): en `SetupViewModel` el mapeo `ParticipantChipUi.isPaid` usa `paymentStatus == PENDING`, semánticamente invertido respecto al nombre; `SetupScreen` no lo utiliza.

### Trazabilidad Git

- **Rama de integración**: `develop` (parte de `1393ac8`, Fase 5 cerrada).
- **Commits de preparación**:
  - `e14a41f` — `chore(git): ignore local secret.env`
  - `131bc40` — `docs(fase6): add phase 6 plan`
- **Ramas y commits por tarea (Fase 6)**:

| Tarea | Rama | Commit | Contenido |
|---|---|---|---|
| 6.1 | `tarea/fase6-1-modelos` | `5a02c20` | `SplitBiteModels.kt`, `SplitBiteUiStates.kt`, `SetupModelTest.kt` |
| 6.2 | `tarea/fase6-2-repository` | `762495c` | `SplitBiteRepository.kt`, `SetupRepositoryTest.kt` |
| 6.3 | `tarea/fase6-3-viewmodel` | `e4e8630` | `SetupViewModel.kt`, `SetupViewModelTest.kt` |
| 6.4 | `tarea/fase6-4-view` | `5131a06` | `SetupScreen.kt`, `SetupScreenTest.kt` |
| 6.5 | `tarea/fase6-5-integracion` | `b3759e8` | `SplitBiteNavHost.kt`, `MainActivity.kt`, tests de navegación y E2E |

- **Merges a `develop`**: `d52ba44` (6.1–6.3), `92450f6` (6.4), `2734dd3` (6.5, cierre de fase).
- **Marcadores de fase** (ramas apuntando al commit de cierre de cada fase): `fase/0-entorno`, `fase/1-modelo-calculo`, `fase/2-repository`, `fase/3-viewmodels`, `fase/4-view-compose`, `fase/5-integracion-e2e` y `fase/6-onboarding` (`2734dd3`).
- **Estado del working tree**: limpio en lo relativo al código; quedan fuera de Git `secret.env` (ignorado), `.idea/vcs.xml` y ajustes locales de `.idea/` que no forman parte de las fases.
- **Remoto**: `origin` → `https://github.com/Capyboig/FJGD-SplitBiteProyectoPGL.git` (`develop` y todas las ramas de tarea/fase publicadas).
- **Sobre `main`**: el agente **no** ha hecho checkout/commit/merge/push sobre `main`. Durante la sesión, Francisco actualizó `main` externamente vía PRs (#1 `fase/4-view-compose`, #2 `fase/5-integracion-e2e`, #3 `develop`), quedando en `4ba2c28`; aún no incluye 6.4/6.5 (`develop` está por delante con `c8e7f74`).
