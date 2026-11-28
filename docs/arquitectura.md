# Arquitectura a aplicar

**MVVM Básica (`Model` · `Repository` · `ViewModel` · `View`)**

## Estructura de carpetas

Dentro del paquete principal `com.francisco.splitbite` se mantiene la estructura base del proyecto (`MainActivity.kt` y `ui/theme/` del template de Android Studio) junto a las **4 carpetas obligatorias** de la arquitectura:

```text
app/src/main/java/com/francisco/splitbite/
├── MainActivity.kt
├── ui/
│   └── theme/                  # Paleta de color, tipografía y tema Material 3
├── model/                      # Modelos de dominio, estados UI y utilidades de cálculo
├── repository/                 # Fuente única de verdad y gestión de datos en memoria
├── viewmodel/                  # ViewModels + ViewModelProvider.Factory (sin Hilt)
└── view/                       # Pantallas Compose y componentes visuales reutilizables
```

### Responsabilidad de cada capa

1. **`model/` (Model)**
   - Define las entidades del dominio de SplitBite: mesa/cuenta, comensales, platos o bebidas, asignaciones de reparto, métodos de pago y comprobante/recibo de pago.
   - Contiene los `UiState` inmutables y enums de estado (p. ej. estado de pago `PENDIENTE` / `PAGADO`, tipo de reparto `COMPARTIDO` / `TUYO`, categorías de plato).
   - Puede incluir lógica pura de cálculo (reparto en céntimos enteros, ajuste de céntimos sobrantes, cálculo proporcional de propina y desglose informativo de IVA) sin introducir carpetas extra de `usecase/` o `domain/`.

2. **`repository/` (Repository)**
   - Actúa como fuente única de verdad (*Single Source of Truth*) para los datos de la mesa activa y el historial de pagos del grupo.
   - Expone el estado reactivo mediante `StateFlow` y provee operaciones síncronas/asíncronas claras: inicializar cuenta de ejemplo, añadir comensal, cambiar comensal activo, añadir/asignar o modificar reparto de platos, ajustar porcentaje de propina, cambiar método de pago y confirmar/retener el pago de un comensal.
   - Mantiene los datos en memoria (sin complejidad innecesaria de red o base de datos si no se solicita en el plan), listo para pruebas unitarias deterministas.

3. **`viewmodel/` (ViewModel)**
   - Extiende `androidx.lifecycle.ViewModel` y recibe el `Repository` por constructor.
   - **Inyección manual obligatoria mediante `ViewModelProvider.Factory`** (prohibido el uso de Hilt o librerías de DI).
   - Transforma los datos del `Repository` en estados observables (`StateFlow<UiState>`) y expone funciones de intención/evento para las acciones de usuario de cada pantalla, sin referencias a `Context` ni componentes de UI.

4. **`view/` (View)**
   - Contiene exclusivamente UI declarativa con Jetpack Compose + Material 3 para las 3 pantallas principales y sus diálogos/hojas modales auxiliares (asignación de platos, añadir comensal, selector de propina, cambio de tarjeta, ver recibo).
   - Observa el estado del `ViewModel` y delega cualquier acción del usuario al `ViewModel`; no contiene lógica de negocio ni cálculos financieros directos.
   - Gestiona la navegación ligera entre las 3 pantallas principales desde la capa de vista / `MainActivity`.

## Flujo de datos (Unidirectional Data Flow)

```text
View (Compose) ──(evento de usuario)──▶ ViewModel ──▶ Repository
      ▲                                     │             │
      └────────(StateFlow<UiState>)─────────┴◀────────────┘
```

- **De la vista al modelo**: el usuario pulsa un plato, añade a una persona, cambia la propina o pulsa pagar -> la `View` invoca un método del `ViewModel` -> el `ViewModel` actualiza el `Repository`.
- **Del modelo a la vista**: el `Repository` emite el nuevo estado -> el `ViewModel` recalcula/expone el `UiState` -> la `View` se recompone automáticamente.

## Stack técnico del proyecto

- **Lenguaje**: Kotlin (`2.2.10`)
- **UI**: Jetpack Compose + Material 3 (Compose BOM `2026.02.01`)
- **SDK**: `minSdk 27`, `compileSdk 37`, `targetSdk 37`, Java `11`
- **Testing**: JUnit 4 (`app/src/test`) para modelos, cálculos, repositorio y ViewModels; Compose UI Test / Espresso (`app/src/androidTest`) para verificación de interfaz.

## Explicación

El porqué de usar `Model`, `View`, `ViewModel` y `Repository` a secas, sin dividirlo más, es por el simple hecho de mantener una estructura de carpetas sencilla y básica, ya que este proyecto no requiere dividirlo en carpetas por `feature` ni en `usecase & ports`, lo cual solo añadiría *boilerplate* o burocracia innecesaria en el código para una aplicación de 3–4 pantallas.
