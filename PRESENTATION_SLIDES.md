# 📊 Presentación Diapositiva a Diapositiva

## Diapositiva 1: Portada

**Título**: Testing en Spring Boot  
**Subtítulo**: Tests Unitarios, Integración y End-to-End  
**Temática**: E-Commerce  

```
╔═══════════════════════════════════════════════════════════╗
║                                                           ║
║        Testing en Spring Boot                            ║
║     Una Guía Completa con Ejemplos Prácticos            ║
║                                                           ║
║        • Tests Unitarios (Mockito + AssertJ)            ║
║        • Tests Integración (H2 + MockMvc)               ║
║        • Tests End-to-End (H2 + RestAssured)            ║
║                                                           ║
║            Temática: E-Commerce                          ║
║                                                           ║
╚═══════════════════════════════════════════════════════════╝
```

---

## Diapositiva 2: Agenda

```
┌─────────────────────────────────────────────────────────┐
│ AGENDA (90 minutos)                                     │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  Parte 1: Fundamentos (15 min)                         │
│  • ¿Por qué testear?                                   │
│  • Tipos de tests                                       │
│  • Pirámide de tests                                    │
│                                                         │
│  Parte 2: Unit Tests (25 min)                          │
│  • Mockito: mocks y verificaciones                     │
│  • AssertJ: assertions fluidas                         │
│  • Demostraciones en vivo                              │
│                                                         │
│  Parte 3: Integration Tests (25 min)                   │
│  • H2: base de datos en memoria                        │
│  • MockMvc: tests HTTP                                 │
│  • Demostraciones en vivo                              │
│                                                         │
│  Parte 4: E2E Tests (20 min)                           │
│  • H2 con servidor real                                │
│  • RestAssured: flujos HTTP                            │
│  • Demostraciones en vivo                              │
│                                                         │
│  Q&A + Ejercicios (5 min)                              │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

---

## Diapositiva 3: Razones para Testear

```
¿Por qué testear?

❌ SIN TESTS                      ✅ CON TESTS
──────────────────────────────────────────────
Miedo a cambiar código           Cambios seguros
Bugs en producción               Bugs detectados pronto
Documentación desactualizada     Tests = especificación
Deuda técnica acumulada          Deuda técnica controlada
Mantenimiento lento              Refactoring rápido
Manual testing tedioso           Automatizado

ESTADÍSTICA:
───────────
✓ Costo de bug en desarrollo: $100
✓ Costo de bug en producción: $10,000
✓ ROI de tests: 3-5x
```

---

## Diapositiva 4: Tipos de Tests

```
┌──────────────────────────────────────────────────┐
│             TIPOS DE TESTS                       │
├──────────────────────────────────────────────────┤
│                                                  │
│  UNIT TESTS                                      │
│  ──────────                                      │
│  • Prueban componentes aislados                  │
│  • Mockean todas las dependencias                │
│  • Muy rápidos (<100ms)                          │
│  • Herramientas: Mockito, AssertJ               │
│  • Ejemplo: Validar que precio > 0              │
│                                                  │
│  INTEGRATION TESTS                               │
│  ──────────────                                  │
│  • Prueban capas juntas (Service + BD)          │
│  • Usan BD real o en memoria (H2)               │
│  • Velocidad media (1-2s)                        │
│  • Herramientas: MockMvc, H2, Spring Test      │
│  • Ejemplo: Guardar producto y recuperarlo     │
│                                                  │
│  E2E TESTS                                       │
│  ────────                                        │
│  • Prueban flujos completos                      │
│  • Usan H2 con servidor HTTP real               │
│  • Lentos (3-5s)                                │
│  • Herramientas: RestAssured, Spring Test      │
│  • Ejemplo: Crear pedido y confirmarlo         │
│                                                  │
└──────────────────────────────────────────────────┘
```

---

## Diapositiva 5: Pirámide de Tests

```
         ╱╲
        ╱  ╲
       ╱ E2E ╲          E2E Tests
      ╱        ╲        (5%)
     ╱──────────╲
    ╱            ╲
   ╱ Integration  ╲    Integration Tests
  ╱                ╲   (15%)
 ╱──────────────────╲
╱                    ╲
╱      Unit Tests     ╲  Unit Tests
╱                      ╲ (80%)
────────────────────────

REGLA: Muchos tests rápidos en la base,
       pocos tests lentos en la cima
```

---

## Diapositiva 6: Modelo de E-Commerce

```
┌───────────────────────────────────────────────┐
│           ARQUITECTURA E-COMMERCE             │
├───────────────────────────────────────────────┤
│                                               │
│  CONTROLADORES (REST)                        │
│  ─────────────────────                        │
│  • ProductController (/api/products)         │
│  • OrderController (/api/orders)             │
│                                               │
│  SERVICIOS (Lógica de Negocio)              │
│  ────────────────────────────────             │
│  • ProductService (CRUD, búsqueda)           │
│  • OrderService (crear, confirmar, cancelar) │
│                                               │
│  REPOSITORIOS (BD)                           │
│  ──────────────────                          │
│  • ProductRepository (JPA)                   │
│  • OrderRepository (JPA)                     │
│                                               │
│  ENTIDADES                                    │
│  ──────────                                   │
│  • Product (id, name, price, stock)          │
│  • Order (id, customer, items, status)       │
│  • OrderItem (product, quantity, price)      │
│                                               │
└───────────────────────────────────────────────┘
```

---

## Diapositiva 7: Unit Tests - Patrón AAA

```
┌────────────────────────────────────────────────┐
│    UNIT TESTS - PATRÓN AAA                    │
├────────────────────────────────────────────────┤
│                                                │
│  A R R A N G E  (Preparar)                    │
│  ═════════════════════════                    │
│  • Crear datos de prueba                      │
│  • Mockear dependencias                       │
│  • Configurar expectativas                    │
│                                                │
│  A C T  (Actuar)                              │
│  ════════════                                 │
│  • Ejecutar el código a probar                │
│  • Una sola línea (idealmente)                │
│                                                │
│  A S S E R T  (Verificar)                     │
│  ═════════════════════                        │
│  • Verificar resultado es correcto            │
│  • Usar assertions claras                     │
│  • Verificar llamadas a mocks                 │
│                                                │
│  V E R I F Y  (Validar Interacciones)        │
│  ════════════════════════════════════         │
│  • Verificar que mocks se llamaron            │
│  • Verificar orden de llamadas                │
│  • Verificar parámetros                       │
│                                                │
└────────────────────────────────────────────────┘
```

---

## Diapositiva 8: Unit Test - Ejemplo Vivo

```java
@Test
@DisplayName("Debería crear un producto con datos válidos")
void shouldCreateProductWithValidData() {
    // ✓ ARRANGE
    CreateProductRequest request = new CreateProductRequest(
        "Laptop Dell",
        "Laptop profesional",
        BigDecimal.valueOf(999.99),
        10
    );
    
    Product savedProduct = new Product(1L, ...);
    when(productRepository.save(any(Product.class)))
        .thenReturn(savedProduct);
    
    // ✓ ACT
    ProductDTO result = productService.createProduct(request);
    
    // ✓ ASSERT
    assertThat(result)
        .isNotNull()
        .extracting(ProductDTO::name)
        .isEqualTo("Laptop Dell");
    
    // ✓ VERIFY
    verify(productRepository).save(any(Product.class));
}
```

---

## Diapositiva 9: Unit Tests - Corner Cases

```
┌─────────────────────────────────────────────────┐
│      CORNER CASES - CASOS LÍMITE              │
├─────────────────────────────────────────────────┤
│                                                 │
│  ✓ VALORES VÁLIDOS                             │
│    • Precio: 999.99                            │
│    • Stock: 10                                 │
│    • Email: valid@example.com                  │
│                                                 │
│  ✗ VALORES LÍMITE (BOUNDARY)                   │
│    • Precio: 0, -1, máximo                    │
│    • Stock: 0, -1, máximo                      │
│    • Email: "", null                           │
│                                                 │
│  ✗ VALORES ESPECIALES                          │
│    • Strings vacíos: ""                        │
│    • Strings con espacios: "   "              │
│    • Colecciones vacías: []                    │
│    • Valores nulos: null                       │
│                                                 │
│  ✗ ESTADOS INCONSISTENTES                      │
│    • Pedido DELIVERED intentando cancelar      │
│    • Stock negativo                            │
│    • Email inválido                            │
│                                                 │
│  COBERTURA RECOMENDADA: 80%+ de líneas        │
│  CASOS IMPORTANTES: Todos los corner cases    │
│                                                 │
└─────────────────────────────────────────────────┘
```

---

## Diapositiva 10: Mockito - Conceptos Clave

```
┌──────────────────────────────────────────────────┐
│        MOCKITO - CONCEPTOS CLAVE                │
├──────────────────────────────────────────────────┤
│                                                  │
│  @Mock                                           │
│  ─────                                           │
│  • Crea un mock de una dependencia               │
│  • El mock reemplaza la implementación real      │
│  • Permite controlar su comportamiento           │
│                                                  │
│  @InjectMocks                                    │
│  ───────────                                     │
│  • Crea instancia del servicio                   │
│  • Inyecta los @Mock en constructor/setters      │
│                                                  │
│  when(mock.method()).thenReturn(value)         │
│  ──────────────────────────────────────        │
│  • Define qué retorna el mock cuando se llama   │
│  • Permite comportamientos personalizados       │
│  • Soporta chainings                            │
│                                                  │
│  verify(mock).method()                          │
│  ──────────────────────                         │
│  • Verifica que el mock fue llamado             │
│  • Valida comportamiento (no estado)            │
│  • Soporta tiempos (times, never, atLeast)     │
│                                                  │
│  ArgumentCaptor                                  │
│  ───────────────                                │
│  • Captura argumentos pasados a mock            │
│  • Permite validar parámetros complejos         │
│                                                  │
└──────────────────────────────────────────────────┘
```

---

## Diapositiva 11: AssertJ - Assertions Fluidas

```
┌────────────────────────────────────────────────┐
│      ASSERTJ - ASSERTIONS FLUIDAS             │
├────────────────────────────────────────────────┤
│                                                │
│  BÁSICAS                                       │
│  ──────                                        │
│  assertThat(value).isEqualTo(expected)         │
│  assertThat(value).isNotNull()                 │
│  assertThat(value).isTrue()                    │
│                                                │
│  STRINGS                                       │
│  ──────                                        │
│  assertThat(name).contains("Laptop")           │
│  assertThat(name).startsWith("Lap")            │
│  assertThat(email).contains("@")               │
│                                                │
│  NÚMEROS                                       │
│  ──────                                        │
│  assertThat(price).isPositive()                │
│  assertThat(price).isCloseTo(100, within(1))  │
│  assertThat(stock).isBetween(0, 1000)         │
│                                                │
│  COLECCIONES                                   │
│  ───────────                                   │
│  assertThat(list).hasSize(3)                   │
│  assertThat(list).contains("a", "b")           │
│  assertThat(list).isEmpty()                    │
│                                                │
│  OBJETOS                                       │
│  ──────                                        │
│  assertThat(product)                           │
│    .extracting(Product::getName)               │
│    .isEqualTo("Laptop")                        │
│                                                │
│  EXCEPCIONES                                   │
│  ──────────                                    │
│  assertThatThrownBy(() -> service.delete(-1)) │
│    .isInstanceOf(IllegalArgumentException.class)
│    .hasMessage("ID debe ser positivo")         │
│                                                │
└────────────────────────────────────────────────┘
```

---

## Diapositiva 12: Demostración Unit Test #1

**ProductServiceTest - Crear Producto**

```
Demostración en vivo:
1. Mostrar test: shouldCreateProductWithValidData()
   ✓ Mock de productRepository
   ✓ Patrón AAA completo
   ✓ Assertions con AssertJ
   
2. Ejecutar: mvn test -Dtest=ProductServiceTest#...
   ✓ Test pasa (verde)
   
3. Mostrar test: shouldFailWhenNameIsEmpty()
   ✓ Corner case: nombre vacío
   ✓ assertThatThrownBy()
   ✓ Verifica que NO se llamó a save (never())
   
4. Ejecutar test
   ✓ Test pasa (verde)
```

---

## Diapositiva 13: Demostración Unit Test #2

**OrderServiceTest - Crear Pedido**

```
Demostración en vivo:
1. Mostrar test: shouldCreateOrderSuccessfully()
   ✓ Multiples mocks (OrderRepository, ProductRepository)
   ✓ ArgumentCaptor para validar parámetros
   ✓ Cálculos de totales
   
2. Ejecutar: mvn test -Dtest=OrderServiceTest
   ✓ Todos los tests pasan
   
3. Mostrar test: shouldFailWhenInsufficientStock()
   ✓ Corner case: stock insuficiente
   ✓ Excepciones controladas
   ✓ Verify que NO se guardó pedido
```

---

## Diapositiva 14: Integration Tests - ¿Cuándo?

```
┌──────────────────────────────────────────────────┐
│   ¿CUÁNDO USAR INTEGRATION TESTS?              │
├──────────────────────────────────────────────────┤
│                                                  │
│  ✓ USAR INTEGRATION TESTS CUANDO:               │
│    • Necesitas persistir en BD                  │
│    • Necesitas testear Service + Repository     │
│    • Necesitas testear HTTP (Controller)        │
│    • Necesitas transacciones                    │
│    • Necesitas datos en BD                      │
│                                                  │
│  ✗ NO USAR INTEGRATION TESTS PARA:              │
│    • Lógica de negocio pura (unit tests)       │
│    • Validaciones simples (unit tests)         │
│    • Cada combinación de inputs (unit tests)   │
│                                                  │
│  REGLA PRÁCTICA:                               │
│  ───────────────                               │
│  1er paso: ¿Toca base de datos?                │
│    NO  → Unit Test                             │
│    SÍ  → Integration Test                      │
│                                                  │
│  2do paso: ¿Es un flujo completo?              │
│    NO  → Integration Test                      │
│    SÍ  → E2E Test                              │
│                                                  │
└──────────────────────────────────────────────────┘
```

---

## Diapositiva 15: H2 - BD en Memoria

```
┌──────────────────────────────────────────────────┐
│       H2 - BASE DE DATOS EN MEMORIA             │
├──────────────────────────────────────────────────┤
│                                                  │
│  ¿QUÉ ES H2?                                    │
│  ──────────                                     │
│  • BD relacional 100% Java                      │
│  • Completamente en memoria (embebida)         │
│  • Cero configuración                           │
│  • Perfecta para tests                          │
│                                                  │
│  VENTAJAS                                       │
│  ────────                                       │
│  ✓ Muy rápida (en memoria)                     │
│  ✓ Aislada por test (cada test nuevo)          │
│  ✓ Cero setup/teardown                         │
│  ✓ Compatible con JPA/Hibernate                │
│                                                  │
│  DESVENTAJAS                                    │
│  ───────────                                    │
│  ✗ No es la BD de producción                   │
│  ✗ Algunas características pueden faltar       │
│  ✗ Comportamiento puede diferir                │
│                                                  │
│  CONFIGURACIÓN                                  │
│  ─────────────                                  │
│  spring.datasource.url=jdbc:h2:mem:testdb      │
│  spring.jpa.hibernate.ddl-auto=create-drop     │
│  spring.h2.console.enabled=true                │
│                                                  │
│  ACCEDER A H2 CONSOLE                          │
│  ────────────────────                          │
│  http://localhost:8080/h2-console              │
│  JDBC URL: jdbc:h2:mem:ecommercedb             │
│  User: sa, Password: (vacío)                   │
│                                                  │
└──────────────────────────────────────────────────┘
```

---

## Diapositiva 16: @DataJpaTest vs @SpringBootTest

```
┌──────────────────────────────────────────────────┐
│    @DataJpaTest VS @SpringBootTest             │
├──────────────────────────────────────────────────┤
│                                                  │
│  @DataJpaTest (Capa de Persistencia)           │
│  ─────────────────────────────────              │
│  • Carga solo JPA + BD                         │
│  • Excluye Services, Controllers               │
│  • MÁS RÁPIDO                                  │
│  • Para: ProductRepository, entidades          │
│  • Ejemplo:                                     │
│    @DataJpaTest                                │
│    class ProductRepositoryTest {               │
│        @Autowired                              │
│        private ProductRepository repo;         │
│    }                                            │
│                                                  │
│  @SpringBootTest (Contexto Completo)           │
│  ─────────────────────────────────             │
│  • Carga toda la aplicación                    │
│  • Services, Controllers, Repositories         │
│  • MÁS LENTO                                   │
│  • Para: Controllers, flujos completos         │
│  • Ejemplo:                                     │
│    @SpringBootTest                             │
│    @AutoConfigureMockMvc                       │
│    class ProductControllerTest {               │
│        @Autowired                              │
│        private MockMvc mockMvc;                │
│    }                                            │
│                                                  │
│  CUÁNDO USAR                                    │
│  ────────────                                   │
│  @DataJpaTest      → Tests de Repository       │
│  @SpringBootTest   → Tests de Controller       │
│                                                  │
└──────────────────────────────────────────────────┘
```

---

## Diapositiva 17: MockMvc - Tests HTTP

```
┌──────────────────────────────────────────────────┐
│        MOCKMVC - TESTS HTTP SIN SERVIDOR        │
├──────────────────────────────────────────────────┤
│                                                  │
│  ¿QUÉ ES MOCKMVC?                              │
│  ───────────────                               │
│  • Simula requests HTTP sin servidor real      │
│  • Válida respuestas (status, headers, body)  │
│  • Permite testear Controllers                 │
│  • Rápido (no levanta servidor)               │
│                                                  │
│  PATRÓN                                         │
│  ──────                                         │
│  given()              // setup                 │
│  .perform(request)   // ejecuta request       │
│  .andExpect(...)     // valida respuesta      │
│                                                  │
│  EJEMPLOS                                       │
│  ──────────                                     │
│  GET:                                           │
│    mockMvc.perform(get("/api/products/1"))     │
│        .andExpect(status().isOk())             │
│        .andExpect(jsonPath("$.name")           │
│            .value("Laptop"));                  │
│                                                  │
│  POST:                                          │
│    mockMvc.perform(post("/api/products")       │
│        .contentType(MediaType.APPLICATION_JSON)
│        .content(json))                         │
│        .andExpect(status().isCreated())        │
│        .andExpect(jsonPath("$.id")             │
│            .exists());                         │
│                                                  │
│  DELETE:                                        │
│    mockMvc.perform(delete("/api/products/1"))  │
│        .andExpect(status().isNoContent());     │
│                                                  │
└──────────────────────────────────────────────────┘
```

---

## Diapositiva 18: Demostración Integration Test #1

**ProductServiceIntegrationTest - Con H2**

```
Demostración en vivo:
1. Mostrar: @DataJpaTest
   ✓ Carga solo JPA + BD H2
   ✓ Sin mocks, BD real
   
2. Test: shouldPersistProductInDatabase()
   ✓ Crear producto vía service
   ✓ Guardar en H2
   ✓ Recuperar y verificar datos
   
3. Ejecutar: mvn test -Dtest=ProductServiceIntegrationTest
   ✓ Todos los tests pasan
   ✓ Muestra que persiste en BD
```

---

## Diapositiva 19: Demostración Integration Test #2

**ProductControllerIntegrationTest - MockMvc**

```
Demostración en vivo:
1. Mostrar: @SpringBootTest + @AutoConfigureMockMvc
   ✓ Contexto completo
   ✓ H2 como BD
   ✓ MockMvc para HTTP
   
2. Test: shouldCreateProduct()
   ✓ POST /api/products
   ✓ Validar status 201
   ✓ Validar response JSON
   
3. Test: shouldReturn404ForNonExistentProduct()
   ✓ GET /api/products/999
   ✓ Status 400 (bad request)
   
4. Ejecutar: mvn test -Dtest=ProductControllerIntegrationTest
   ✓ Tests de HTTP completos
```

---

## Diapositiva 20: End-to-End Tests - ¿Cuándo?

```
┌──────────────────────────────────────────────────┐
│    ¿CUÁNDO USAR END-TO-END TESTS?             │
├──────────────────────────────────────────────────┤
│                                                  │
│  ✓ USAR E2E TESTS CUANDO:                       │
│    • Necesitas flujos COMPLETOS                │
│    • Quieres usar BD REAL                      │
│    • Necesitas validar flujo de negocio        │
│    • Aceptación de requisitos                  │
│                                                  │
│  ✗ NO USAR E2E TESTS PARA:                     │
│    • Cada combinación de inputs (unit)         │
│    • Validaciones simples (unit)               │
│    • Casos de error aislados (unit)            │
│    • Comportamiento de componente (int)        │
│                                                  │
│  VELOCIDAD                                      │
│  ────────                                       │
│  • Unit Tests: < 100ms cada una               │
│  • Integration Tests: 1-2s cada una           │
│  • E2E Tests: 5-10s cada una                  │
│                                                  │
│  REGLA 80/15/5:                                │
│  ─────────────                                 │
│  80% Tests Unitarios (rápidos)                │
│  15% Tests Integración (medio)                │
│   5% Tests E2E (lentos)                       │
│                                                  │
└──────────────────────────────────────────────────┘
```

---

## Diapositiva 21: E2E Tests con H2

```
┌──────────────────────────────────────────────────┐
│      E2E TESTS CON H2 Y SERVIDOR REAL          │
├──────────────────────────────────────────────────┤
│                                                  │
│  ¿QUÉ SON LOS E2E TESTS?                       │
│  ───────────────────────                         │
│  • Tests de flujos completos de negocio        │
│  • Servidor HTTP real en puerto aleatorio      │
│  • H2 en memoria como base de datos            │
│  • RestAssured para hacer peticiones HTTP      │
│                                                  │
│  VENTAJAS                                       │
│  ────────                                       │
│  ✓ Sin dependencias externas (Docker, etc)    │
│  ✓ Rápidos de configurar                       │
│  ✓ Reproducibles en cualquier entorno          │
│  ✓ Validan flujos completos de negocio         │
│                                                  │
│  CONFIGURACIÓN                                  │
│  ─────────────                                  │
│  @SpringBootTest(                              │
│    webEnvironment = RANDOM_PORT)               │
│  @TestPropertySource(properties = {            │
│    "spring.datasource.url=                     │
│       jdbc:h2:mem:e2edb;DB_CLOSE_DELAY=-1",   │
│    "spring.jpa.hibernate.ddl-auto=create-drop" │
│  })                                             │
│                                                  │
└──────────────────────────────────────────────────┘
```

---

## Diapositiva 22: RestAssured

```
┌──────────────────────────────────────────────────┐
│        RESTASSURED - TESTS HTTP FLUIDOS        │
├──────────────────────────────────────────────────┤
│                                                  │
│  ¿QUÉ ES RESTASSURED?                          │
│  ───────────────────                           │
│  • Facilita tests de APIs REST                 │
│  • Sintaxis fluida y natural                   │
│  • Validaciones en cadena                      │
│  • Muy legible                                 │
│                                                  │
│  PATRÓN BÁSICO                                  │
│  ─────────────                                  │
│  given()          // preparar (headers, body) │
│      .when()      // ejecutar (request)        │
│      .then()      // validar (response)       │
│                                                  │
│  EJEMPLO: Crear Producto                       │
│  ──────────────────────                        │
│  given()                                       │
│    .contentType("application/json")           │
│    .body(request)                             │
│  .when()                                       │
│    .post("/api/products")                      │
│  .then()                                       │
│    .statusCode(201)                            │
│    .body("id", notNullValue())                 │
│    .body("name", equalTo("Laptop"))            │
│                                                  │
│  MATCHERS                                       │
│  ────────                                       │
│  statusCode(201)                               │
│  body("$.length()", is(3))                     │
│  body("name", containsString("Laptop"))        │
│  body("price", greaterThan(100))              │
│  body("$[0].name", equalTo("Product1"))        │
│                                                  │
└──────────────────────────────────────────────────┘
```

---

## Diapositiva 23: Demostración E2E Test - Flujo Completo

**EcommerceE2ETest - Flujo Completo**

```
Demostración en vivo:
1. Mostrar: @SpringBootTest + @TestPropertySource
   ✓ H2 en memoria como BD
   ✓ Servidor real en puerto aleatorio
   ✓ RestAssured para HTTP
   
2. Test: shouldCompleteFullPurchaseFlow()
   ✓ Paso 1: Crear Producto A (POST)
   ✓ Paso 2: Crear Producto B (POST)
   ✓ Paso 3: Buscar "Magic" (GET con param)
   ✓ Paso 4: Crear Pedido (POST)
   ✓ Paso 5: Confirmar Pedido (POST)
   ✓ Paso 6: Verificar Stock decrementado (GET)
   
3. Ejecutar: mvn test -Dtest=EcommerceE2ETest
   ✓ Muestra flujo completo
   ✓ H2 como BD
   ✓ Todo integrado
```

---

## Diapositiva 24: Flujo E2E Completo Visualizado

```
FLUJO E2E: CREAR PRODUCTO → CREAR PEDIDO → CONFIRMAR

1. Crear Producto
   POST /api/products
   {
     "name": "Laptop",
     "description": "Gaming laptop",
     "price": 1999.99,
     "stock": 5
   }
   ↓ [201 Created]
   { "id": 1, ... }

2. Buscar Producto
   GET /api/products/search?query=Laptop
   ↓ [200 OK]
   [{ "id": 1, "name": "Laptop", ... }]

3. Crear Pedido
   POST /api/orders
   {
     "customerEmail": "john@example.com",
     "items": [{ "productId": 1, "quantity": 2 }]
   }
   ↓ [201 Created]
   { "id": 100, "totalAmount": 3999.98, "status": "PENDING" }

4. Confirmar Pedido
   POST /api/orders/100/confirm
   ↓ [200 OK]
   { "id": 100, "status": "CONFIRMED" }

5. Verificar Stock
   GET /api/products/1
   ↓ [200 OK]
   { "id": 1, "stock": 3, ... }  // Decrementó de 5 a 3
```

---

## Diapositiva 25: Demostración E2E - Errores

**EcommerceE2ETest - Validaciones**

```
Demostración en vivo:
1. Test: shouldNotAllowInsufficientStockOrder()
   ✓ Crear producto con stock=2
   ✓ Intentar crear pedido con quantity=5
   ✓ Status 409 (Conflict)
   ✓ Mensaje: "Stock insuficiente"
   
2. Test: shouldNotAllowInvalidEmailOrder()
   ✓ Crear pedido con email="invalidemail"
   ✓ Status 400 (Bad Request)
   ✓ Mensaje: contiene "email"
   
3. Ejecutar: mvn test -Dtest=EcommerceE2ETest
   ✓ Demuestra validaciones
```

---

## Diapositiva 26: Resumen Comparativo

```
┌────────────────────────────────────────────────────────┐
│           COMPARACIÓN DE TIPOS DE TESTS               │
├────────────────────────────────────────────────────────┤
│                                                        │
│           UNIT    INT.    E2E                         │
│ ─────────────────────────────────────                 │
│ Aislamiento    Total  Parcial  Ninguno               │
│ BD             No     H2       H2                    │
│ Velocidad      Rápida Medio    Lenta                 │
│ Cobertura      80%    50-70%   Específica            │
│ Cantidad       Muchas Medianas Pocas                 │
│ Mocks          Sí     Parcial  No                     │
│ Confianza      Media  Alta     Muy Alta              │
│ Mantenimiento  Fácil  Medio    Difícil               │
│                                                        │
│ CUÁNDO USAR                                           │
│ ──────────                                            │
│ Unit:  Lógica de negocio aislada                     │
│ Int:   Capas juntas, persistencia                    │
│ E2E:   Flujos completos, validación final           │
│                                                        │
└────────────────────────────────────────────────────────┘
```

---

## Diapositiva 27: Best Practices

```
┌────────────────────────────────────────────────────────┐
│            BEST PRACTICES EN TESTING                  │
├────────────────────────────────────────────────────────┤
│                                                        │
│  ✓ NOMBRES CLAROS                                      │
│    shouldCreateProductWithValidData()                │
│    (Inglés, presente, verbo should)                  │
│                                                        │
│  ✓ PATRÓN AAA                                          │
│    Arrange → Act → Assert                            │
│    (Separar con comentarios)                         │
│                                                        │
│  ✓ UN ASSERT POR TEST (idealmente)                    │
│    O múltiples del mismo objeto                      │
│                                                        │
│  ✓ DATOS REALISTAS                                    │
│    Usar valores reales, no random                    │
│                                                        │
│  ✓ TESTS INDEPENDIENTES                               │
│    No dependencies entre tests                       │
│    Usar @BeforeEach para setup                       │
│                                                        │
│  ✓ FAST FEEDBACK                                       │
│    Unit < 100ms, Int < 2s, E2E < 10s                │
│                                                        │
│  ✓ CORNER CASES PRIMERO                               │
│    Pensar en qué puede fallar                        │
│                                                        │
│  ✓ EVITAR SLEEP/WAIT                                  │
│    Usar fixtures o polling                           │
│                                                        │
│  ✓ COVERAGE SIGNIFICATIVO                             │
│    80% > 100% (calidad > cantidad)                   │
│                                                        │
│  ✓ MANTENER TESTS SIMPLES                             │
│    Si es difícil testear → código complejo          │
│                                                        │
└────────────────────────────────────────────────────────┘
```

---

## Diapositiva 28: Ejecución de Tests en Proyecto

```
┌────────────────────────────────────────────────────────┐
│        EJECUTAR TESTS EN EL PROYECTO                  │
├────────────────────────────────────────────────────────┤
│                                                        │
│  TODOS LOS TESTS                                       │
│  ───────────────                                       │
│  mvn test                                             │
│                                                        │
│  SOLO UNITARIOS (SIN INTEGRATION/E2E)                 │
│  ─────────────────────────────────────                │
│  mvn test -Dtest=**/*Test                             │
│                                                        │
│  SOLO INTEGRACIÓN                                      │
│  ────────────────                                      │
│  mvn test -Dtest=**/*IntegrationTest                  │
│                                                        │
│  SOLO E2E                                              │
│  ────────                                              │
│  mvn test -Dtest=**/*E2ETest                          │
│                                                        │
│  CLASE ESPECÍFICA                                      │
│  ────────────────                                      │
│  mvn test -Dtest=ProductServiceTest                   │
│                                                        │
│  MÉTODO ESPECÍFICO                                     │
│  ──────────────────                                    │
│  mvn test -Dtest=ProductServiceTest#shouldCreate...   │
│                                                        │
│  CON COBERTURA                                         │
│  ──────────────                                        │
│  mvn clean test jacoco:report                         │
│  open target/site/jacoco/index.html                   │
│                                                        │
│  EN PARALELO (MÁS RÁPIDO)                             │
│  ────────────────────────                             │
│  mvn test -T1C                                        │
│                                                        │
└────────────────────────────────────────────────────────┘
```

---

## Diapositiva 29: Conclusiones

```
┌────────────────────────────────────────────────────────┐
│            CONCLUSIONES Y APRENDIZAJES               │
├────────────────────────────────────────────────────────┤
│                                                        │
│  1. TESTING ES INVERSIÓN, NO COSTO                    │
│     • Menos bugs en producción                        │
│     • Refactoring más seguro                          │
│     • Código más confiable                            │
│                                                        │
│  2. PIRÁMIDE CORRECTA                                 │
│     • 80% Unit Tests (rápidos)                        │
│     • 15% Integration Tests                           │
│     •  5% E2E Tests (validación)                      │
│                                                        │
│  3. UNIT TESTS CON MOCKITO + ASSERTJ                 │
│     • Aislar componentes                              │
│     • Mockear dependencias                            │
│     • Validar comportamiento                          │
│                                                        │
│  4. INTEGRATION TESTS CON H2 + MOCKMVC                │
│     • Validar persistencia                            │
│     • Testear endpoints REST                          │
│     • Flujos de capas                                 │
│                                                        │
│  5. E2E TESTS CON H2 + RESTASSURED                    │
│     • Servidor HTTP real                              │
│     • Flujos completos de negocio                     │
│     • Confianza en cambios                            │
│                                                        │
│  6. NOMBRES SIGNIFICATIVOS                            │
│     • Tests son documentación                         │
│     • Otro desarrollador debe entender               │
│                                                        │
│  7. CORNER CASES PRIMERO                              │
│     • Pensar en qué puede fallar                      │
│     • Valores límite, nulos, vacíos                   │
│                                                        │
│  8. FAST FEEDBACK                                      │
│     • Tests rápidos = ejecutables siempre            │
│     • Lentitud desanima a testear                     │
│                                                        │
└────────────────────────────────────────────────────────┘
```

---

## Diapositiva 30: Preguntas y Ejercicios

```
┌────────────────────────────────────────────────────────┐
│           EJERCICIOS PARA EL PÚBLICO                  │
├────────────────────────────────────────────────────────┤
│                                                        │
│  EJERCICIO 1: Unit Test (5 minutos)                  │
│  ─────────────────────────────                        │
│  Escribir test: "Producto con precio negativo       │
│                  debe lanzar excepción"              │
│  • Usar assertThatThrownBy()                         │
│  • Patrón AAA                                        │
│                                                        │
│  EJERCICIO 2: Mockear Dependencia (5 min)            │
│  ──────────────────────────────────                  │
│  Escribir test de OrderService                       │
│  • Mockear ProductRepository                         │
│  • Usar when()...thenReturn()                        │
│  • Usar verify()                                     │
│                                                        │
│  EJERCICIO 3: Integration Test (5 min)               │
│  ───────────────────────────────────                │
│  Escribir test que:                                 │
│  • Cree producto en H2                              │
│  • Lo busque                                         │
│  • Verifique que persiste                           │
│                                                        │
│  EJERCICIO 4: E2E Test (5 min)                      │
│  ──────────────────────────────                     │
│  Ver test EcommerceE2ETest en vivo                 │
│  • Crear producto                                   │
│  • Crear pedido                                     │
│  • Confirmar pedido                                 │
│  • Verificar stock actualizado                      │
│                                                        │
│  PREGUNTAS Y RESPUESTAS                              │
│  ──────────────────────                             │
│  (Abierto al público)                               │
│                                                        │
└────────────────────────────────────────────────────────┘
```

---

## Diapositiva 31: Recursos y Referencias

```
┌────────────────────────────────────────────────────────┐
│         RECURSOS Y REFERENCIAS                        │
├────────────────────────────────────────────────────────┤
│                                                        │
│  DOCUMENTACIÓN OFICIAL                                │
│  ──────────────────────                               │
│  • JUnit 5: https://junit.org/junit5/                 │
│  • Mockito: https://javadoc.io/doc/org.mockito/      │
│  • AssertJ: https://assertj.github.io/              │
│  • Spring Test: https://docs.spring.io/spring-boot/ │
│  • RestAssured: https://rest-assured.io/            │
│                                                        │
│  ARCHIVOS DEL PROYECTO                                │
│  ──────────────────────                               │
│  • README.md: Instrucciones principales             │
│  • TESTING_GUIDE.md: Guía completa                  │
│  • TEST_PATTERNS.md: Patrones de tests              │
│  • PRESENTATION_SUMMARY.md: Resumen                 │
│  • DEVELOPMENT_GUIDE.md: Solución de problemas      │
│                                                        │
│  ARCHIVOS CON TESTS                                   │
│  ──────────────────                                   │
│  Unit Tests (50+ casos):                             │
│    • ProductServiceTest.java                         │
│    • OrderServiceTest.java                           │
│    • ProductTest.java                                │
│    • OrderTest.java                                  │
│                                                        │
│  Integration Tests (30+ casos):                      │
│    • ProductServiceIntegrationTest.java              │
│    • ProductControllerIntegrationTest.java           │
│    • OrderControllerIntegrationTest.java             │
│                                                        │
│  E2E Tests (10+ casos):                              │
│    • EcommerceE2ETest.java                           │
│                                                        │
│  TOTAL: 100+ CASOS DE TEST COMPLETAMENTE FUNCIONALES │
│                                                        │
└────────────────────────────────────────────────────────┘
```

---

## Diapositiva 32: Cierre

```
╔════════════════════════════════════════════════════════╗
║                                                        ║
║  🎓 TESTING EN SPRING BOOT - FIN DE PRESENTACIÓN     ║
║                                                        ║
║  ✓ Conceptos: Unit, Integration, E2E                 ║
║  ✓ Herramientas: Mockito, AssertJ, Testcontainers  ║
║  ✓ Prácticas: Nombres, AAA, Corner Cases           ║
║  ✓ 100+ ejemplos funcionales en el proyecto         ║
║  ✓ Flujos completos de negocio demostrados          ║
║                                                        ║
║  PRÓXIMOS PASOS                                       ║
║  ──────────────                                       ║
║  1. Clonar el proyecto                               ║
║  2. Estudiar los tests                               ║
║  3. Ejecutar: mvn test                               ║
║  4. Experimentar: Modificar tests                    ║
║  5. Crear: Nuevos tests                              ║
║                                                        ║
║  CONTACTO                                             ║
║  ────────                                             ║
║  GitHub: [repositorio del proyecto]                 ║
║  Documentación: README.md                            ║
║                                                        ║
║  ¡Gracias por asistir! 🚀                            ║
║                                                        ║
╚════════════════════════════════════════════════════════╝
```

---

**Presentación Completa**: 32 diapositivas con ejemplos, demos y ejercicios
**Duración Total**: 90 minutos
**Código Práctico**: 100+ casos de test funcionales
**Recursos**: 5 documentos de referencia incluidos

