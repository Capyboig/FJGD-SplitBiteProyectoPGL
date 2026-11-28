# Obligaciones a seguir (Reglas Inquebrantables)

> [!CAUTION]
> Este documento es exclusivamente para el agente o modelo de IA que vaya a trabajar, editar o implementar este proyecto. Contiene **reglas intocables** que no deben ser traspasadas bajo ningún concepto. Incumplir cualquiera de estas reglas **invalida automáticamente el proyecto**.

---

## 1. Estructura de carpetas obligatoria (Sin excepciones)
- **No salirse de la estructura de carpetas planteada en `docs/arquitectura.md`**: `model/`, `repository/`, `viewmodel/` y `view/` (respetando `MainActivity.kt` y `ui/theme/` del proyecto base).
- Es **obligatorio** mantenerla tal cual por petición expresa del profesor, aunque pueda parecer menos escalable o menos sofisticada que una arquitectura modularizada por *features*.
- **Prohibido** crear carpetas o capas adicionales como `domain/`, `usecase/`, `ports/`, `di/`, `feature/`, `data/` o `network/`.
- **Prohibido** colocar lógica de negocio o cálculos financieros en `view/`.

## 2. Cero Hilt (`0 Hilt`) y uso obligatorio de `Factory`
- **Está terminantemente prohibido usar Hilt** (ni Dagger, Koin u otro contenedor de inyección automática de dependencias). No añadir dependencias ni anotaciones de DI al proyecto.
- Aunque el uso manual de `Factory` genere más código repetitivo en proyectos grandes, en este proyecto el uso de **`ViewModelProvider.Factory` explícito es OBLIGATORIO** para instanciar todos los `ViewModel` e inyectarles el `Repository`.

## 3. Seguimiento estricto de `docs/Plan.md` (TDD + Puertas de Fase + `docs/progreso.md`)
- Antes de escribir código, leer `docs/ObligacionesASeguir.md`, `docs/progreso.md` y la fase/tarea correspondiente de `docs/Plan.md`.
- Se debe seguir **ESTRICTAMENTE** el orden de fases, tareas bajo **TDD (tests primero -> implementación -> verificación)**, rutas de archivos y responsabilidades especificadas en `docs/Plan.md`.
- **Prohibido pasar de fase** sin haber completado, validado, compilado y pasado el 100% de los tests de todas las tareas de la fase anterior.
- Solo tras obtener **luz verde** (compilación + 100% tests en verde + commit en rama limpia), anotar las fases y tareas completadas en `docs/progreso.md` para que el siguiente trabajo continúe sin releer todo el proyecto.
- No saltarse tareas, no improvisar funcionalidades fuera de `docs/Plan.md` y no dejar tareas parciales ni archivos sin conectar.

## 4. Tests obligatorios y commit limpio tras CADA tarea
- **Después de cada tarea completada** (sin acumular varias tareas sin validar):
  1. Verificar que el proyecto compila sin errores (`./gradlew assembleDebug` o `gradlew.bat assembleDebug`).
  2. Ejecutar los tests correspondientes y toda la suite de tests unitarios (`./gradlew testDebugUnitTest` o `gradlew.bat test`).
  3. Confirmar que el 100% de los tests pasan (prohibido desactivar, ignorar o relajar aserciones para "hacer pasar" un test).
  4. Realizar un **commit limpio y atómico en Git** dentro de una rama de trabajo limpia (no `main`).
- *Nota sobre el estado inicial*: si el proyecto aún no tiene repositorio Git inicializado, asegurarse de configurar las ramas de trabajo y `Develop` siguiendo las indicaciones de Francisco sin comprometer ni manipular `main`.

## 5. Control estricto de ramas: `main` es intocable
- **NUNCA tocar `main` ni intentarlo**: prohibido hacer `checkout`, `commit`, `merge`, `rebase`, `reset` o `push` sobre `main`.
- El trabajo del agente está limitado **exclusivamente a las ramas de trabajo creadas** para el desarrollo de las tareas.
- En caso de querer integrar o hacer push hacia **`Develop`** (`develop`), es **obligatorio** haber compilado el proyecto entero y haber pasado todos los tests primero.
- **`main`** es manejado única y exclusivamente por **Francisco**, quien realizará el merge y push final únicamente tras verificar todos los tests.

---

## Checklist rápido de validación por tarea (para el agente)

Antes de hacer commit y pasar a la siguiente tarea o fase de `docs/Plan.md`, comprobar:
- [ ] ¿Se escribió primero el test (TDD RED) antes que el código de producción (GREEN)?
- [ ] ¿Todos los archivos creados/modificados están únicamente dentro de `model/`, `repository/`, `viewmodel/`, `view/` (o `MainActivity.kt` / `ui/theme/` y sus tests en `test/` / `androidTest/`)?
- [ ] ¿Cero referencias a Hilt/Dagger/Koin y todos los `ViewModel` usan `ViewModelProvider.Factory`?
- [ ] ¿La tarea corresponde exactamente a la fase y punto actual de `docs/Plan.md` y se respetó la puerta de fase?
- [ ] ¿Compila el proyecto completo y pasan todos los tests tras el último cambio?
- [ ] ¿Estoy en una rama de trabajo limpia (nunca en `main`) para hacer el commit y anoté la luz verde en `docs/progreso.md`?
