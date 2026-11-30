# Progreso de Implementación — SplitBite

- **Rama activa**: `feat/splitbite-mvp` (nunca `main`)
- **Estado global**: **COMPLETADO — TODAS LAS FASES EN LUZ VERDE**
- **Fase actual**: `Proyecto completado (Fases 0–5 cerradas)`
- **Siguiente acción**: Revisión de Francisco y merge/push a `Develop` / `main` según su criterio.

## Estado de Fases
| Fase | Estado | Fecha | Commit cierre | Notas |
|---|---|---|---|---|
| Fase 0 — Entorno, Git, Gradle y Tema | COMPLETADA (LUZ VERDE) | 2026-11-28 | `afff7a2` | `assembleDebug` + `testDebugUnitTest` OK |
| Fase 1 — Model y Cálculo Exacto | COMPLETADA (LUZ VERDE) | 2026-11-28 | `ac93a1d` | `BillCalculator` exacto al céntimo |
| Fase 2 — Repository | COMPLETADA (LUZ VERDE) | 2026-11-28 | `fc197a1` | `InMemorySplitBiteRepository` + `SampleBillData` OK |
| Fase 3 — ViewModels y Factories | COMPLETADA (LUZ VERDE) | 2026-11-28 | `b8bf598` | 0 Hilt, 3 `ViewModelProvider.Factory` + unit tests OK |
| Fase 4 — View (Compose + UI Tests) | COMPLETADA (LUZ VERDE) | 2026-11-28 | `5eb4ae1` | `assembleDebug` + `assembleDebugAndroidTest` + `testDebugUnitTest` OK |
| Fase 5 — Integración E2E y Cierre | COMPLETADA (LUZ VERDE) | 2026-11-28 | `feat/splitbite-mvp` | `SplitBiteNavHost` + `MainActivity` + auditoría `ObligacionesASeguir.md` OK |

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
