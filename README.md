# Sistema de Gestión de Pedidos — U12 Post-Contenido 1 y 2

**Asignatura:** Patrones de Diseño de Software  
**Estudiante:** Diego Marquez  
**Universidad:** Francisco de Paula Santander  

---

## Descripción

Sistema de gestión de pedidos construido con **Spring Boot 3.2** que integra cuatro patrones de diseño clásicos sobre una arquitectura hexagonal. El punto de partida es una clase monolítica (`ServicioPedidosLegacy`) con lógica mezclada; el resultado final es un diseño donde cada patrón resuelve un problema delimitado y el desacoplamiento entre capas es verificable con ArchUnit.

---

## Arquitectura del sistema

```
com.empresa.pedidos/
├── dominio/                          ← Núcleo de negocio (sin dependencias externas)
│   ├── Pedido.java                   ← Entidad JPA del dominio
│   ├── TipoPedido.java               ← Enum: ESTANDAR | EXPRESS | INTERNACIONAL
│   ├── EstadoPedido.java             ← Enum: PENDIENTE | PROCESADO | CANCELADO
│   ├── PedidoId.java                 ← Value Object (record)
│   ├── eventos/
│   │   └── PedidoProcesadoEvent.java ← Evento de dominio (Observer)
│   └── puertos/                      ← Interfaces / contratos
│       ├── ProcesadorPedido.java     ← Puerto Strategy
│       ├── RepositorioPedidos.java   ← Puerto de persistencia
│       └── ServicioNotificacion.java ← Puerto de notificación (Observer)
├── aplicacion/
│   └── ServicioPedidosLegacy.java    ← Punto de partida ANTES de refactorizar
├── infraestructura/                  ← Implementaciones concretas
│   ├── persistencia/
│   │   ├── PedidoJpaRepository.java
│   │   └── RepositorioPedidosJpa.java
│   └── notificaciones/
│       ├── NotificacionEmail.java    ← Listener Observer (email)
│       └── NotificacionLog.java      ← Listener Observer (log)
└── adaptadores/                      ← Entradas y salidas del sistema
    ├── procesadores/
    │   ├── ProcesadorPedidoEstandar.java    ← Strategy estándar
    │   ├── ProcesadorPedidoExpress.java     ← Strategy express
    │   ├── ProcesadorPedidoInternacional.java ← Strategy internacional
    │   └── ProcesadorPedidoFactory.java     ← Factory
    ├── facade/
    │   └── FachadaPedidos.java              ← Facade
    └── rest/
        └── PedidoController.java            ← Controlador REST
```

---

## Patrones implementados y justificación

### Paso 1 — Punto de partida (`ServicioPedidosLegacy`)

**Problema:** un solo método `procesarPedido()` mezcla:
- lógica condicional por tipo (Cyclomatic Complexity = 4, Cognitive Complexity = 6)
- cálculo de costos
- persistencia directa (`JpaRepository`)
- envío de notificaciones (`JavaMailSender`)

**Métricas antes de refactorizar (SonarQube):**

| Métrica | Valor inicial |
|---|---|
| Cyclomatic Complexity (método) | 4 |
| Cognitive Complexity | 6 |
| Acoplamiento directo infraestructura | Sí (JPA + Mail) |
| Código duplicable (if/else por tipo) | Sí |

---

### Paso 2 — Strategy (`ProcesadorPedido`)

**Problema resuelto:** la cadena `if/else` por tipo de pedido viola el principio Open/Closed; añadir un nuevo tipo implica modificar el servicio.

**Solución:** se define la interfaz `ProcesadorPedido` con dos métodos: `getTipo()` y `procesar(Pedido)`. Cada tipo de pedido tiene su propia clase con el algoritmo de cálculo encapsulado:

| Implementación | Fórmula |
|---|---|
| `ProcesadorPedidoEstandar` | `subtotal × 1.1` |
| `ProcesadorPedidoExpress` | `subtotal × 1.3` |
| `ProcesadorPedidoInternacional` | `subtotal × 1.5 + 25.0` |

**Beneficio:** añadir un nuevo tipo de pedido no requiere modificar ninguna clase existente.

---

### Paso 3 — Factory (`ProcesadorPedidoFactory`)

**Problema resuelto:** el cliente (servicio) necesita seleccionar el Strategy correcto en tiempo de ejecución sin conocer todas las implementaciones.

**Solución:** Spring inyecta automáticamente todas las implementaciones de `ProcesadorPedido` en una lista. La Factory construye un `Map<TipoPedido, ProcesadorPedido>` y expone un único método `obtener(TipoPedido)` que lanza `IllegalArgumentException` si el tipo no está registrado.

**Beneficio:** añadir un Strategy nuevo requiere solo crear la clase con `@Component`; la Factory lo detecta sin cambios.

---

### Paso 4 — Observer (`PedidoProcesadoEvent` + Spring Events)

**Problema resuelto:** el servicio legacy estaba acoplado directamente al mecanismo de notificación (`JavaMailSender`), imposibilitando añadir o quitar observadores sin modificar el servicio.

**Solución:** se publica un evento de dominio `PedidoProcesadoEvent` (record) a través de `ApplicationEventPublisher`. Los listeners implementan `ServicioNotificacion` y se anotan con `@EventListener`:

- `NotificacionEmail` — simula el envío de email
- `NotificacionLog` — registra con SLF4J

**Beneficio:** el servicio solo conoce el `ApplicationEventPublisher`; cualquier número de listeners puede reaccionar sin modificar el publicador.

---

### Paso 5 — Facade (`FachadaPedidos`)

**Problema resuelto:** el controlador REST no debería orquestar la Factory, el Strategy, el repositorio y el publisher. Exponer esa complejidad al controlador crea acoplamiento innecesario.

**Solución:** `FachadaPedidos` (anotada `@Service`) unifica las operaciones disponibles en dos métodos:

```java
Pedido crearPedido(Pedido pedido)        // factory → strategy → repo → publisher
Optional<Pedido> buscarPorId(Long id)    // repositorio
```

`PedidoController` solo inyecta `FachadaPedidos`, sin ninguna otra dependencia.

**Métricas después de refactorizar (SonarQube esperadas):**

| Métrica | Valor inicial | Valor final |
|---|---|---|
| Cyclomatic Complexity (`FachadaPedidos`) | — | **1** |
| Cyclomatic Complexity (legacy) | 4 | — |
| Cognitive Complexity | 6 | **0** |
| Acoplamiento directo infraestructura | Sí | **No** |
| Quality Gate | — | **Passed** |

---

## Pruebas

| Prueba | Tipo | Qué verifica |
|---|---|---|
| `ProcesadorPedidoEstandarTest` | Unitaria (Strategy) | recargo 10 %, estado PROCESADO |
| `ProcesadorPedidoExpressTest` | Unitaria (Strategy) | recargo 30 %, estado PROCESADO |
| `ProcesadorPedidoInternacionalTest` | Unitaria (Strategy) | recargo 50 % + $25, estado PROCESADO |
| `ProcesadorPedidoFactoryTest` | Unitaria (Factory) | cada tipo retorna la implementación correcta; tipo nulo lanza excepción |
| `PedidosIntegrationTest` | Integración (@SpringBootTest) | flujo completo para 3 tipos; evento publicado y capturado; búsqueda por id |
| `ArquitecturaTest` | Arquitectura (ArchUnit) | 5 reglas de desacoplamiento entre capas |

### Ejecutar pruebas

```bash
mvn clean test
```

### Reglas ArchUnit verificadas (ArquitecturaTest)

1. `dominio` no depende de `infraestructura`
2. `dominio` no depende de `adaptadores`
3. `aplicacion` no depende de `infraestructura`
4. `adaptadores.rest` no depende de `infraestructura`
5. `infraestructura` no depende de `adaptadores.rest`

---

## Validación Arquitectónica (Post-Contenido 2)

Las restricciones de diseño se codifican como pruebas ArchUnit ejecutables en CI.
La clase `ReglasArquitectura` define **5 reglas** que se validan automáticamente
en cada push mediante GitHub Actions (`.github/workflows/arquitectura.yml`).

### Las 5 reglas de ReglasArquitectura

| # | Nombre | Descripción |
|---|---|---|
| 1 | `dominioAislado` | El dominio no depende de `infraestructura`, `adaptadores`, `javax.persistence` ni `spring.mail` |
| 2 | `controladorSoloFacade` | Los controladores REST solo acceden a `adaptadores.facade`, `dominio` y clases de Spring Web/Http |
| 3 | `puertosComoInterfaces` | Todo elemento en `dominio.puertos` debe ser una interfaz (nunca clase concreta) |
| 4 | `procesadoresImplementanPuerto` | Todo elemento en `adaptadores.procesadores` implementa `ProcesadorPedido` |
| 5 | `infraNoAccedeRest` | La infraestructura no accede a los controladores REST |

### Ejecutar solo las reglas de arquitectura

```bash
mvn test -Dtest=ReglasArquitectura
# Salida esperada: Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
```

### Pipeline de GitHub Actions

El workflow `arquitectura.yml` ejecuta en cada push a `main` o `develop`:
1. Compila el proyecto con Java 17 (Temurin)
2. Ejecuta `mvn test -Dtest=ReglasArquitectura` → falla si hay violación arquitectónica
3. Ejecuta `mvn verify` → suite completa de 19 pruebas + cobertura JaCoCo

### Decisiones de diseño (ADRs)

La carpeta [`docs/adr/`](docs/adr/) documenta las tres decisiones arquitectónicas clave:

| ADR | Título | Estado |
|---|---|---|
| [ADR-001](docs/adr/ADR-001.md) | Arquitectura Hexagonal para aislar el dominio | Aceptado |
| [ADR-002](docs/adr/ADR-002.md) | Factory + Strategy para selección de procesador | Aceptado |
| [ADR-003](docs/adr/ADR-003.md) | Spring Events (Observer) para notificaciones desacopladas | Aceptado |

---

## Análisis SonarQube

```bash
# Iniciar SonarQube en Docker (primera vez)
docker run -d -p 9000:9000 sonarqube:lts-community

# Ejecutar análisis
mvn clean verify sonar:sonar \
  -Dsonar.projectKey=pedidos-integrado \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=<token>
```

Ver capturas en el directorio `capturas/`.

---

## Cómo ejecutar la aplicación

```bash
mvn spring-boot:run
```

### Ejemplos de uso

```bash
# Crear pedido estándar (subtotal=100 → costo=110)
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{"tipo":"ESTANDAR","subtotal":100.0}'

# Crear pedido express (subtotal=100 → costo=130)
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{"tipo":"EXPRESS","subtotal":100.0}'

# Crear pedido internacional (subtotal=100 → costo=175)
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{"tipo":"INTERNACIONAL","subtotal":100.0}'

# Buscar pedido por id
curl http://localhost:8080/api/pedidos/1
```

---

## Tecnologías

- Java 17+ / Spring Boot 3.2
- Spring Data JPA + H2 (en memoria)
- Spring Events (Observer)
- ArchUnit 1.3 (verificación de arquitectura)
- JaCoCo (cobertura de pruebas)
- SonarQube (análisis de calidad)
