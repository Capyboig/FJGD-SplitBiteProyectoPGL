# SplitBite

Aplicación Android para dividir la cuenta de una comida o cena de forma justa y transparente, calculando al céntimo lo que debe pagar cada comensal según los platos que ha consumido, tanto individualmente como compartidos.

He de decir que he usado varios modelos (Abajo al final en autor los nombro lógicamente) y explicare como he usado cada uno;

- ** Qwen 3.8 27b; Primera toma de contacto de planificación para trazar el Plan.md
- ** Hydrogen Ultra High; Segunda toma de contacto de la planificación, tras la correcion de ciertas normas y especificaciones que no se aplicaron al plan las re leyo hydrogen, me aviso y trazo el plan
- ** Qwen 3 30b a3b; Agente de programacion para las primeras fases 1-5 (Las cuales no se comitearon ni pushearon por un error de MCP)
- ** DeepSeek 4.1 Flash; Agente de programación de repaso del codigo anterior, arreglando errores que saque o cosas que no siguio y termino de aplicar la ultima fase


> **Estado**: Fase 6 completada (onboarding dinámico y mesa personalizable). Todas las fases 0–6 en luz verde.
>
> **Stack**: Kotlin + Jetpack Compose + Material 3 · MVVM · 0 Hilt · ViewModelProvider.Factory.

---

## Capturas

| Repartir la cuenta | Tu parte / Mi pago | Pago realizado |
|---|---|---|
| ![Pantalla 1](docs/pantalla1.png) | ![Pantalla 2](docs/pantalla2.png) | ![Pantalla 3](docs/pantalla3.png) |

---

## Características

- **Onboarding en 2 pasos**: crea la mesa con nombre de restaurante y ocasión, añade comensales y elige cuál eres tú.
- **Mesa dinámica**: la app arranca vacía y se rellena durante el setup; no depende de datos de demo.
- **Reparto exacto**: todos los importes se calculan en céntimos enteros (`Long`) y los céntimos sobrantes se reparten de forma determinista.
- **Platos individuales o compartidos**: asigna cada plato a una o varias personas y consulta la parte de cada una.
- **Propina proporcional**: se calcula sobre el consumo de cada comensal manteniendo la suma exacta.
- **IVA informativo**: los precios de carta ya incluyen IVA; se muestra desglosado sin sumarlo dos veces.
- **Pago simulado con retención segura**: cada comensal paga su parte y la app muestra el progreso del grupo.
- **Confirmación y recibo**: pantalla final con detalles del pago, estado del grupo y opción de compartir el comprobante.

---

## Flujo de la aplicación

```text
SetupScreen ──▶ SplitBillScreen ──▶ MyPaymentScreen ──▶ PaymentConfirmationScreen
   (2 pasos)       (mesa)             (tu parte)           (pago realizado)
                        ▲                                      │
                        └────────── Volver al grupo ───────────┘
```

1. **Setup**: nombre del restaurante/ocasión y comensales (mínimo 2, eligiendo quién eres tú).
2. **Repartir la cuenta**: resumen, propina, comensales y asignación de platos.
3. **Tu parte**: desglose del consumo, propina proporcional y método de pago.
4. **Pago realizado**: confirmación, progreso del grupo y recibo.

---

## Arquitectura

MVVM básica con flujo unidireccional de datos y cuatro carpetas obligatorias, sin capas extra ni inyección automática de dependencias.

```text
View (Compose) ──evento──▶ ViewModel ──▶ Repository ──▶ StateFlow
      ▲                         │              │
      └──── UiState (StateFlow) ┘◀─────────────┘
```

```text
app/src/main/java/com/francisco/splitbite/
├── MainActivity.kt
├── ui/
│   └── theme/          # Colores, tipografía y tema Material 3
├── model/              # Entidades, UiStates y BillCalculator (céntimos)
├── repository/         # Fuente única de verdad en memoria
├── viewmodel/          # ViewModels + ViewModelProvider.Factory
└── view/               # Pantallas y componentes Compose
```

### Decisiones técnicas

- **0 Hilt / 0 Dagger / 0 Koin**: todos los `ViewModel` se crean con `ViewModelProvider.Factory` explícitas.
- **Aritmética financiera en `Long` céntimos**: nunca `Double`/`Float` para evitar errores de redondeo.
- **Repositorio en memoria**: estado reactivo con `StateFlow`, determinista y fácil de testear.
- **Sin lógica de negocio en `view/`**: las pantallas solo renderizan estado y delegan eventos al ViewModel.
- **Tests primero (TDD)**: unit tests para modelos, repositorio, cálculo y ViewModels; Compose UI tests y E2E para la interfaz.

---

## Stack técnico

| Elemento | Versión / detalle |
|---|---|
| Lenguaje | Kotlin `2.2.10` |
| UI | Jetpack Compose + Material 3 (BOM `2026.02.01`) |
| SDK | `minSdk 27` · `compileSdk 37` · `targetSdk 37` |
| Java | 11 |
| Android Gradle Plugin | `9.4.1` |
| Testing | JUnit 4, Compose UI Test, Espresso |
| Inyección | Manual con `ViewModelProvider.Factory` |

---

## Requisitos

- Android Studio reciente con soporte para AGP 9.x.
- JDK 11.
- Android SDK 37.
- Emulador o dispositivo con API 27 o superior (para tests instrumentados).

---

## Compilar y ejecutar

```bash
# Windows
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug

# macOS / Linux
./gradlew assembleDebug
./gradlew installDebug
```

También puedes abrir el proyecto en Android Studio y ejecutar la configuración `app`.

---

## Tests

```bash
# Tests unitarios (modelo, cálculo, repositorio y ViewModels)
.\gradlew.bat testDebugUnitTest

# Compilación de los tests de UI
.\gradlew.bat assembleDebugAndroidTest

# Tests instrumentados (requiere emulador/dispositivo)
.\gradlew.bat connectedDebugAndroidTest
```

Estado verificado en la última fase:

- `assembleDebug` ✅
- `testDebugUnitTest` ✅
- `assembleDebugAndroidTest` ✅
- `connectedDebugAndroidTest` ✅ — 16 tests instrumentados en emulador (`Pixel_9a`), incluyendo el flujo dinámico de onboarding y el flujo demo completo de pago.

---

## Estructura de tests

```text
app/src/test/java/com/francisco/splitbite/
├── model/          # Modelos, cálculo exacto y estados UI
├── repository/     # Datos semilla, operaciones y setup
├── viewmodel/      # ViewModels + Factory + MainDispatcherRule
└── view/           # Lógica de navegación

app/src/androidTest/java/com/francisco/splitbite/
└── view/           # Componentes, pantallas y E2E
```

---

## Documentación

- [Funcionamiento de la app](docs/FuncionamientoApp.md)
- [Arquitectura](docs/arquitectura.md)
- [Obligaciones y reglas del proyecto](docs/ObligacionesASeguir.md)
- [Plan de fases](docs/Plan.md)
- [Plan Fase 6 — Onboarding](docs/Plan_Fase6.md)
- [Progreso de implementación](docs/progreso.md)

---

## Ramas y flujo de trabajo

- `develop`: rama de integración con el código funcional y los tests en verde.
- `tarea/faseX-Y-*`: una rama y un commit atómico por tarea completada.
- `fase/X-*`: marcadores del commit de cierre de cada fase.
- `main`: gestionada exclusivamente por Francisco; el agente no hace checkout, commit, merge ni push sobre ella.

---

## Autor

Proyecto académico **FJGD-SplitBiteProyectoPGL** — Francisco y mis panitas Qwen3 30b a3b / Qwen3.8 27b q4 / DeepSeekv4.1 flash / Hydrogen Ultra High.
