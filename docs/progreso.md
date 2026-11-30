# Progreso de Implementación — SplitBite

- **Rama activa**: `feat/splitbite-mvp` (nunca `main`)
- **Estado global**: **FASE 6 EN CURSO** — Fases 0–5 cerradas; Tareas 6.1–6.3 implementadas, testeadas y commiteadas en ramas por tarea e integradas en `develop`. Tareas 6.4–6.5 pendientes.
- **Fase actual**: `Fase 6 — App Dinámica: Onboarding y Mesa Personalizable (3 de 5 tareas)`
- **Siguiente acción**: Tarea 6.4 (`SetupScreen` + `SetupScreenTest`) y Tarea 6.5 (NavHost con `SETUP`, wiring en `MainActivity`, E2E), partiendo de `develop`.
- **Última revisión de estado**: 2026-11-30 (estado documentado + trazabilidad Git de 6.1–6.3 registrada en `develop`).

## Estado de Fases
| Fase | Estado | Fecha | Commit cierre | Notas |
|---|---|---|---|---|
| Fase 0 — Entorno, Git, Gradle y Tema | COMPLETADA (LUZ VERDE) | 2026-11-28 | `afff7a2` | `assembleDebug` + `testDebugUnitTest` OK |
| Fase 1 — Model y Cálculo Exacto | COMPLETADA (LUZ VERDE) | 2026-11-28 | `ac93a1d` | `BillCalculator` exacto al céntimo |
| Fase 2 — Repository | COMPLETADA (LUZ VERDE) | 2026-11-28 | `fc197a1` | `InMemorySplitBiteRepository` + `SampleBillData` OK |
| Fase 3 — ViewModels y Factories | COMPLETADA (LUZ VERDE) | 2026-11-28 | `b8bf598` | 0 Hilt, 3 `ViewModelProvider.Factory` + unit tests OK |
| Fase 4 — View (Compose + UI Tests) | COMPLETADA (LUZ VERDE) | 2026-11-28 | `5eb4ae1` | `assembleDebug` + `assembleDebugAndroidTest` + `testDebugUnitTest` OK |
| Fase 5 — Integración E2E y Cierre | COMPLETADA (LUZ VERDE) | 2026-11-28 | `1393ac8` | `SplitBiteNavHost` + `MainActivity` + auditoría `ObligacionesASeguir.md` OK |
| Fase 6 — App Dinámica: Onboarding y Mesa Personalizable | EN CURSO (3/5 tareas) | 2026-11-30 | `d52ba44` (merge parcial) | 6.1–6.3 en ramas `tarea/fase6-*` + `testDebugUnitTest` verde; 6.4–6.5 pendientes |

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

---

## Fase 6 — Estado detallado (comparado con `docs/Plan_Fase6.md`)

> Revisión hecha leyendo el código actual y ejecutando `.\gradlew.bat testDebugUnitTest` (resultado: **verde**, exit 0).
> **No se ha implementado código nuevo**: esta sección documenta por dónde va la fase y su trazabilidad Git (ramas y commits por tarea).

### Resumen por tarea

| Tarea | Estado | Código | Tests | Commit |
|---|---|---|---|---|
| 6.1 — Modelos: `BillTable.isEmpty()` + `SetupStep` + `SetupUiState` | **IMPLEMENTADA Y COMMITEADA** | Sí | `SetupModelTest` verde | `5a02c20` en `tarea/fase6-1-modelos` |
| 6.2 — Repository: `initBill()` + provider vacío | **IMPLEMENTADA Y COMMITEADA** | Sí | `SetupRepositoryTest` verde | `762495c` en `tarea/fase6-2-repository` |
| 6.3 — ViewModel: `SetupViewModel` + `SetupViewModelFactory` | **IMPLEMENTADA Y COMMITEADA** | Sí | `SetupViewModelTest` verde | `e4e8630` en `tarea/fase6-3-viewmodel` |
| 6.4 — View: `SetupScreen` (2 pasos) + `SetupScreenTest` | **NO INICIADA** | No existe `view/SetupScreen.kt` | No existe `view/SetupScreenTest.kt` | — |
| 6.5 — Integración: `SETUP` en NavHost + MainActivity + E2E | **NO INICIADA** | Parcial (solo provider vacío) | Tests de navegación/E2E sin actualizar | — |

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

### Tarea 6.4 — View: SetupScreen (pendiente)

Falta por completo:

- No existe `view/SetupScreen.kt` ni los composables privados `RestaurantInfoStep` / `AddGuestsStep`.
- No existe `app/src/androidTest/java/com/francisco/splitbite/view/SetupScreenTest.kt`.
- Material reutilizable ya disponible cuando se implemente:
  - `ParticipantAvatar(...)` y `PrimaryTerracottaButton(...)` en `view/SplitBiteComponents.kt`.
  - `AddParticipantDialog(onDismiss, onConfirm)` en `view/SplitBillModals.kt` (reutilizar sin duplicar).
- Pendiente en la pantalla: campos “Nombre del restaurante” (máx. 40) y “Ocasión (opcional)” (máx. 60), chip de paso “1 · Restaurante → 2 · Comensales”, lista de avatares con marca “Tú”, botón “+ Añadir”, botón “¡Empezar a dividir!” condicionado a `canProceedFromGuests`, y snackbar/aviso para `errorMessage`.
- Falta también el `contentDescription = "Añadir participante"` y los textos que espera el E2E previsto (“Siguiente”, “¡Empezar a dividir!”).

### Tarea 6.5 — Integración (pendiente)

- `view/SplitBiteNavHost.kt` **no** tiene `SplitBiteScreen.SETUP`; el enum sigue siendo `SPLIT_BILL`, `MY_PAYMENT`, `PAYMENT_CONFIRMATION`, y `previousScreenFor(SPLIT_BILL)` devuelve `null` en lugar de `SETUP`.
- El arranque condicional (`startOnSetup` / `billState.value.isEmpty()`) no existe: `currentScreen` se inicializa siempre en `SPLIT_BILL`.
- `MainActivity.kt` **no** crea ni inyecta `SetupViewModel`/`SetupViewModelFactory`; no pasa `startOnSetup` al NavHost.
- `view/SplitBiteNavigationLogicTest.kt` sigue con los asserts de Fase 5: falta `assertNull(previousScreenFor(SETUP))` y `assertEquals(SETUP, previousScreenFor(SPLIT_BILL))`.
- `SplitBiteEndToEndTest.kt` no tiene `fullDynamicFlow_setupToPayment`; además el test actual de Fase 5 quedará obsoleto/rojo hasta que el NavHost arranque en SETUP con mesa vacía (o hasta que el E2E prepare explícitamente una mesa con datos).

### Checklist de la Puerta de Fase 6

- [x] `.\gradlew.bat testDebugUnitTest` → **verde** (toda la suite unitaria, Fases 0–5 + 6.1–6.3).
- [ ] `.\gradlew.bat assembleDebug` → no re-verificado en esta revisión.
- [ ] `.\gradlew.bat assembleDebugAndroidTest` → no re-verificado y **fallará/queda incompleto** mientras no exista `SetupScreen` ni estén actualizados los tests.
- [ ] App instalada arranca en `SetupScreen` → **no**, sigue arrancando en `SPLIT_BILL` (aunque con mesa vacía).
- [ ] Crear mesa custom + comensales + elegirse + llegar a `SplitBillScreen` → **no implementado**.
- [x] `main` intacto, rama `feat/splitbite-mvp`, 0 Hilt y 4 carpetas respetadas; `SetupViewModel` usa Factory.
- [ ] `docs/progreso.md` con Fase 6 COMPLETADA → **no**, está EN CURSO (este documento).

### Trabajo pendiente, en orden

1. **6.4**: crear `SetupScreenTest.kt` (RED) → `SetupScreen.kt` (GREEN) → `assembleDebugAndroidTest`.
2. **6.5**: actualizar `SplitBiteNavigationLogicTest` (RED) → añadir `SETUP` a `SplitBiteScreen`, `previousScreenFor` y arranque condicional en `SplitBiteNavHost` (GREEN) → wiring de `SetupViewModel` en `MainActivity` → añadir E2E `fullDynamicFlow_setupToPayment` y ajustar/aislar el E2E antiguo de demo.
3. **Verify**: `assembleDebug` + `testDebugUnitTest` + `assembleDebugAndroidTest`.
4. **Commits atómicos** de 6.4 y 6.5 (6.1–6.3 ya están commiteadas; el plan las define separadas).
5. Actualizar esta tabla y marcar **Fase 6 COMPLETADA** solo cuando la puerta esté 100% en verde.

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

- **Merge parcial**: `d52ba44` — `merge: Phase 6 tasks 6.1-6.3 into develop`.
- **Marcadores de fase** (ramas apuntando al commit de cierre de cada fase): `fase/0-entorno`, `fase/1-modelo-calculo`, `fase/2-repository`, `fase/3-viewmodels`, `fase/4-view-compose`, `fase/5-integracion-e2e` (y `fase/6-onboarding` sobre `develop`).
- **Estado del working tree**: limpio en lo relativo al código; quedan fuera de Git `secret.env` (ahora ignorado), `.idea/vcs.xml` y ajustes locales de `.idea/` que no forman parte de la fase.
- **Remoto**: `origin` → `https://github.com/Capyboig/FJGD-SplitBiteProyectoPGL.git` (`develop` y ramas de tarea/fase publicadas; `main` intacto).
