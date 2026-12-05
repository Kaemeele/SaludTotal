# SaludTotal — Sistema de Gestión de Boxes Médicos

Aplicación de consola desarrollada en **Kotlin** para gestionar el ingreso, salida, cálculo de tarifas y reportes de cierre de turno de boxes de atención médica.

## Características principales

- **Modelado con POO:** Jerarquía basada en `Box` (`open class`) con especializaciones `BoxGeneral`, `BoxEspecialidad` y `BoxUrgencia` aplicando polimorfismo (`override fun calcularSubtotal`).
- **Estados con `sealed class`:** Control estricto de estados (`Libre`, `Ocupado`, `EnProceso`, `FueraDeServicio`) manejados mediante expresiones `when`.
- **Operaciones asíncronas:** Simulación de comunicación con sensores físicos usando corrutinas (`kotlinx-coroutines-core`, `suspend fun` y `delay`).
- **Consultas funcionales:** Uso de colecciones (`List`, `Array`) y funciones de orden superior (`filter`, `map`, `sumOf`, `groupBy`, `maxByOrNull`).
- **Manejo de errores:** Validación de códigos de atención (formato `LLNNLL`, ej. `RN12PA`), manejo de capacidad máxima y captura de excepciones con `try-catch` sin detener la ejecución.

## Reglas de cobro

1. **Tarifa base por tipo de box:**
   - **BoxGeneral:** `$8.000/hr` (20% de descuento en tiempo si el paciente es **Isapre**).
   - **BoxEspecialidad:** `$15.000/hr` (`$0` si el tiempo de atención es menor a 15 minutos).
   - **BoxUrgencia:** `$25.000/hr` (+30% de recargo si incluye procedimiento quirúrgico).
2. **IVA:** Se aplica el **19%** sobre el subtotal calculado.
3. **Beneficio Fonasa:** Se aplica un **50% de descuento** sobre el monto con IVA.

## Estructura del proyecto

```text
src/
├── main/kotlin/
│   ├── Enums.kt              # EstadoBox (sealed class), TipoPaciente, TipoBox
│   ├── Modelos.kt            # Paciente, Atencion, Ticket, Box y subclases
│   ├── SistemaSaludTotal.kt  # Lógica de negocio, validaciones, reportes y corrutinas
│   └── Main.kt               # Punto de entrada con datos de prueba
└── test/kotlin/
    └── SistemaSaludTotalTest.kt  # Pruebas unitarias
```

## Requisitos y ejecución

- **JDK 25** (o compatible con el `jvmToolchain` configurado en `build.gradle.kts`)
- **Gradle** (incluido mediante wrapper `./gradlew`)

### Ejecutar la aplicación

```bash
./gradlew run
```

### Ejecutar las pruebas unitarias

```bash
./gradlew test
```
