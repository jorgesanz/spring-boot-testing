# 🎓 Resumen Ejecutivo - Testing en Spring Boot

## Presentación: Tests Unitarios, Integración y End-to-End

**Duración**: 90 minutos  
**Temática**: E-Commerce  
**Tecnologías**: Java 21, Spring Boot 3.2, JUnit 5, Mockito, AssertJ, RestAssured  

---

## 📋 Agenda de la Presentación

### Parte 1: Fundamentos (15 minutos)

#### 1.1 ¿Por qué testear?
- **Confianza**: Cambios seguros
- **Documentación**: Tests como especificación
- **Deuda técnica**: Reducir bugs

#### 1.2 Tipos de tests
- **Unit Tests**: Componentes aislados
- **Integration Tests**: Capas integradas
- **E2E Tests**: Flujos completos

#### 1.3 Pirámide de Tests
```
    E2E (5%)
      ↓
  Integration (15%)
      ↓
   Unit (80%)
```

### Parte 2: Unit Tests - Mockito y AssertJ (25 minutos)

#### 2.1 Estructura AAA
```java
@Test
void shouldCreateProduct() {
    // ARRANGE: Preparar datos y mocks
    CreateProductRequest request = new CreateProductRequest(...);
    when(repository.save(any())).thenReturn(product);
    
    // ACT: Ejecutar código
    ProductDTO result = service.createProduct(request);
    
    // ASSERT: Verificar resultado
    assertThat(result).isNotNull();
    verify(repository).save(any());
}
```

#### 2.2 Mockito
- **@Mock**: Crear mocks
- **@InjectMocks**: Inyectar mocks
- **when()...thenReturn()**: Comportamiento
- **verify()**: Verificar llamadas

#### 2.3 AssertJ
```java
// Assertions fluidas y legibles
assertThat(product)
    .isNotNull()
    .hasFieldOrPropertyWithValue("name", "Laptop")
    .extracting(Product::getPrice)
    .isEqualByComparingTo(BigDecimal.valueOf(999.99));

// Excepciones
assertThatThrownBy(() -> service.delete(-1))
    .isInstanceOf(IllegalArgumentException.class)
    .hasMessage("ID debe ser positivo");
```

#### 2.4 Corner Cases (Casos Límite)
```
✓ Valores válidos
✓ Valores límite (0, negativo, máximo)
✓ Valores nulos
✓ Strings vacíos
✓ Colecciones vacías
✓ Estados inconsistentes
```

#### 2.5 Demostraciones en Vivo
1. **ProductServiceTest**: Crear producto
   - Caso: Datos válidos
   - Caso: Nombre vacío (corner case)
   - Caso: Precio negativo (corner case)

2. **OrderServiceTest**: Crear pedido
   - Caso: Éxito con múltiples artículos
   - Caso: Stock insuficiente (validación)
   - Caso: Email inválido (validación)

3. **ProductTest**: Lógica de entidad
   - Caso: isAvailable() en diferentes estados
   - Caso: Decrementar stock válido
   - Caso: Decrementar stock insuficiente (excepción)

### Parte 3: Integration Tests - H2 y MockMvc (25 minutos)

#### 3.1 ¿Cuándo usar tests de integración?
- ✓ Persistencia en BD
- ✓ Flujos entre capas
- ✓ Validaciones del controlador
- ✗ Lógica de negocio pura (unitarios)

#### 3.2 @DataJpaTest vs @SpringBootTest
```java
// Solo capa de persistencia (rápido)
@DataJpaTest
class ProductRepositoryTest { }

// Contexto completo (lento)
@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest { }
```

#### 3.3 H2: BD en Memoria
- Ventajas:
  - ✓ Muy rápida
  - ✓ Cero configuración
  - ✓ Aislada por test
- Desventajas:
  - ✗ No es DB producción (PostgreSQL, MySQL)
  - ✗ Algunas características faltantes

#### 3.4 MockMvc: Tests HTTP sin Servidor
```java
mockMvc.perform(post("/api/products")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
    .andExpect(status().isCreated())
    .andExpect(jsonPath("$.id").exists());
```

#### 3.5 Demostraciones en Vivo
1. **ProductServiceIntegrationTest**: Con H2
   - Crear y guardar en BD
   - Buscar en BD
   - Actualizar en BD

2. **ProductControllerIntegrationTest**: MockMvc
   - POST /api/products (201)
   - GET /api/products/{id} (200)
   - DELETE /api/products/{id} (204)
   - Errores (400, 404, 409)

3. **OrderControllerIntegrationTest**: Flujos complejos
   - Crear pedido → Confirmar → Verificar stock
   - Validaciones de estado
   - Cascadas de datos

### Parte 4: End-to-End Tests - H2 + RestAssured (20 minutos)

#### 4.1 ¿Cuándo usar tests E2E?
- ✓ Flujos de negocio completos
- ✓ Servidor HTTP real
- ✓ APIs internas
- ✗ Cada línea de código (demasiado lento)

#### 4.2 E2E con H2 y servidor real
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:e2edb;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class E2ETest { }
```

#### 4.3 RestAssured: Tests HTTP Fluidos
```java
given()
    .contentType("application/json")
    .body(request)
.when()
    .post("/api/products")
.then()
    .statusCode(201)
    .body("id", notNullValue());
```

#### 4.4 Flujo E2E Típico
```
1. Crear Producto A    (POST /api/products)
2. Crear Producto B    (POST /api/products)
3. Buscar Productos    (GET /api/products/search)
4. Crear Pedido        (POST /api/orders)
5. Confirmar Pedido    (POST /api/orders/{id}/confirm)
6. Verificar Stock     (GET /api/products/{id})
7. Cancelar Pedido     (POST /api/orders/{id}/cancel)
8. Verificar Stock Restaurado
```

#### 4.5 Demostraciones en Vivo
1. **EcommerceE2ETest**: Flujo completo
   - Crear productos
   - Crear y confirmar pedido
   - Verificar persistencia

2. **Error Scenarios**
   - Stock insuficiente
   - Email inválido
   - Producto no disponible

3. **Persistencia PostgreSQL**
   - Crear → Leer → Actualizar → Verificar
   - Datos persisten entre operaciones

---

## 🎯 Ejemplo Práctico Paso a Paso

### Caso de Uso: Sistema de E-Commerce

```
USUARIO                      APLICACIÓN              BD
  │                             │                    │
  ├─ Busca "Laptop" ──────────→ │                    │
  │                             ├─ Query products ──→│
  │                             │                    │
  │                       ← [Laptop1, Laptop2] ←────┤
  │                             │                    │
  ├─ Crea pedido (qty:2) ──────→│                    │
  │                             ├─ Check stock ────→│
  │                             │ (Ok: stock=5)     │
  │                             ├─ Decrement stock→ │
  │                             ├─ Create order ──→ │
  │                             │                   │
  │              ← Pedido ID:123 ←──────────────────┤
  │                             │                    │
  ├─ Confirma pedido ─────────→ │                    │
  │                             ├─ Update status ──→│
  │                             │                   │
  │          ← Pedido Confirmado ←───────────────────┤
```

### Tests Correspondientes

```
UNIT TEST                 INTEGRATION TEST         E2E TEST
    ↓                             ↓                  ↓
┌─────────────────┐        ┌──────────────┐   ┌──────────────┐
│ Validar         │        │ BD + Service │   │ Todo integrado
│ cantidad > 0    │        │ + Controller │   │ HTTP + H2
│ (sin BD)        │        │ + H2         │   │ Servidor real
├─────────────────┤        ├──────────────┤   ├──────────────┤
│ @Mock repo      │        │ @DataJpaTest │   │ @SpringBoot
│ verify calls    │        │ or           │   │ RestAssured
│ Fast: <100ms    │        │ @SpringBoot  │   │ Slow: >3s
└─────────────────┘        │ Fast: 1s     │   └──────────────┘
                           └──────────────┘
```

---

## 💡 Key Takeaways

### 1. Tests Unitarios ✅
- **Cuándo**: Lógica de negocio
- **Herramientas**: Mockito, AssertJ
- **Velocidad**: Muy rápido
- **Cobertura**: Alta (80%+)
- **Ejemplo**: `shouldCreateProductWithValidData()`

### 2. Tests Integración ✅
- **Cuándo**: Capas juntas
- **Herramientas**: H2, MockMvc, Spring Test
- **Velocidad**: Lento (1-2s)
- **Cobertura**: Media (50-70%)
- **Ejemplo**: `shouldPersistProductInDatabase()`

### 3. Tests E2E ✅
- **Cuándo**: Flujos completos
- **Herramientas**: H2, RestAssured, Spring Test
- **Velocidad**: Lento (3-5s)
- **Cobertura**: Específica
- **Ejemplo**: `shouldCompleteFullPurchaseFlow()`

---

## 🔍 Comparación de Tests

| Aspecto | Unit | Integration | E2E |
|---------|------|-------------|-----|
| **Aislamiento** | Total (Mocks) | Parcial | Ninguno |
| **BD Real** | No | H2 | H2 |
| **Velocidad** | <100ms | 1-2s | 3-5s |
| **Cobertura** | 80%+ | 50-70% | Específica |
| **Cantidad** | Muchas | Medianas | Pocas |
| **Mantenibilidad** | Fácil | Media | Difícil |
| **Confianza** | Media | Alta | Muy Alta |

---

## 📊 Métricas Recomendadas

```
Cobertura de Código: 80%+ (no al 100%)
├─ Unit Tests: 70% del código
├─ Integration Tests: 15% del código
└─ E2E Tests: 5% del código

Duración de Tests:
├─ Unit Tests: < 5 segundos
├─ Integration Tests: < 30 segundos  
└─ E2E Tests: < 1 minuto

Ejecución en CI/CD:
├─ Unit: Siempre
├─ Integration: En PRs
└─ E2E: Antes de deploy
```

---

## 🚀 Quick Start

### Ejecutar todos los tests
```bash
mvn test
```

### Ejecutar solo unitarios
```bash
mvn test -Dtest=*Test -Dexclude=**/*IntegrationTest
```

### Ejecutar un test específico
```bash
mvn test -Dtest=ProductServiceTest#shouldCreateProductWithValidData
```

### Ver cobertura
```bash
mvn test jacoco:report
open target/site/jacoco/index.html
```

---

## 📚 Archivos Principales del Proyecto

```
Lógica de Negocio:
├── service/ProductService.java
├── service/OrderService.java
├── controller/ProductController.java
└── controller/OrderController.java

Tests Unitarios:
├── service/ProductServiceTest.java (50+ casos)
├── service/OrderServiceTest.java (40+ casos)
├── entity/ProductTest.java (20+ casos)
└── entity/OrderTest.java (15+ casos)

Tests Integración:
├── service/ProductServiceIntegrationTest.java
├── controller/ProductControllerIntegrationTest.java
└── controller/OrderControllerIntegrationTest.java

Tests E2E:
└── e2e/EcommerceE2ETest.java (3+ flujos completos)
```

---

## 🎓 Ejercicios para el Público

### Ejercicio 1: Escribir Unit Test (5 min)
- Escribir test para: "Validar que precio negativo lanza excepción"
- Usar: `assertThatThrownBy()`
- Patrón: AAA (Arrange-Act-Assert)

### Ejercicio 2: Mockear Dependencia (5 min)
- Mockear `productRepository`
- Usar: `when()...thenReturn()`
- Verificar: `verify()`

### Ejercicio 3: Integration Test (5 min)
- Test que guarde en H2
- Usar: `@DataJpaTest`
- Verificar persistencia

### Ejercicio 4: E2E Test (5 min)
- Test con RestAssured
- Usar: `given().when().then()`
- Flujo: Crear → Buscar → Actualizar

---

## 📞 Referencias Rápidas

### Comandos Útiles
```bash
# Compilar
mvn compile

# Tests unitarios solo
mvn test -Dtest=**/*Test -DexcludeGroups=integration,e2e

# Tests con salida detallada
mvn test -X

# Limpiar y rebuildar
mvn clean install

# Ejecutar aplicación
mvn spring-boot:run
```

### Atajos en IDE
```
Ctrl+Shift+T    → Crear test para clase
Ctrl+Alt+T      → Generar código de test
Alt+Enter       → Quick fix / Suggestions
Ctrl+/          → Comentar/Descomenta código
```

### Extensiones Recomendadas
- Spring Boot Extension Pack
- REST Client
- Coverage Gutters

---

## 🎯 Conclusiones

1. **Escribe tests desde el principio**: No al final
2. **Pirámide correcta**: 80% unit, 15% integration, 5% E2E
3. **Test debe ser claro**: Alguien debería entender sin comentarios
4. **No hagas todas iguales**: Unit ≠ Integration ≠ E2E
5. **Mantén los tests rápidos**: <5s para unitarios
6. **Automática en CI/CD**: No manual

---

**Presentación:** Tests Unitarios, Integración y End-to-End en Spring Boot  
**Fecha:** 2026-03-08  
**Duración:** 90 minutos  
**Participantes:** Presentador + Público

