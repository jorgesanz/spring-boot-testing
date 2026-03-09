# E-Commerce Testing - Guía Completa de Tests en Spring Boot

Esta es una aplicación e-commerce completa diseñada para la presentación sobre tests unitarios, integración y end-to-end en Spring Boot.

## Estructura de la Aplicación

### Entidades

#### `Product.java`
- Representa un producto en el catálogo
- Métodos importantes:
  - `isAvailable()`: Verifica si el producto está disponible (activo y con stock)
  - `decreaseStock(Integer quantity)`: Decrementa el stock
  - `increaseStock(Integer quantity)`: Incrementa el stock

#### `Order.java`
- Representa un pedido en el sistema
- Estados: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
- Métodos de transición de estados:
  - `confirm()`: Transición PENDING → CONFIRMED
  - `cancel()`: Transición PENDING/CONFIRMED → CANCELLED
  - `canBeCancelled()`: Valida si el pedido puede ser cancelado

#### `OrderItem.java`
- Representa un artículo dentro de un pedido
- Calcula automáticamente el subtotal (unitPrice * quantity)

### Servicios

#### `ProductService.java`
- CRUD completo de productos
- Búsqueda con filtros
- Validaciones de datos

#### `OrderService.java`
- Gestión completa del ciclo de vida del pedido
- Validación de stock antes de crear pedidos
- Transacciones para garantizar consistencia
- Restauración de stock al cancelar pedidos

### Controladores REST

#### `ProductController.java`
- Endpoints REST para gestionar productos
- Endpoints:
  - `POST /api/products`: Crear producto
  - `GET /api/products/{id}`: Obtener producto
  - `GET /api/products`: Listar productos disponibles
  - `GET /api/products/search?query=...`: Buscar productos
  - `PUT /api/products/{id}`: Actualizar producto
  - `DELETE /api/products/{id}`: Eliminar producto

#### `OrderController.java`
- Endpoints REST para gestionar pedidos
- Endpoints:
  - `POST /api/orders`: Crear pedido
  - `GET /api/orders/{id}`: Obtener pedido
  - `GET /api/orders/customer/{email}`: Obtener pedidos por cliente
  - `GET /api/orders/status/{status}`: Obtener pedidos por estado
  - `POST /api/orders/{id}/confirm`: Confirmar pedido
  - `POST /api/orders/{id}/cancel`: Cancelar pedido

## Tests Incluidos

### 1. Tests Unitarios

#### `ProductServiceTest.java`
**Conceptos demostrados:**
- `@Mock` y `@InjectMocks` de Mockito
- `@Nested` para organizar tests por funcionalidad
- `@DisplayName` para descripción clara de tests
- `verify()` para verificar llamadas a mocks
- `never()` para verificar que NO se llamó a un método
- AssertJ para assertions complejo
- Tests de casos normales y corner cases
- Tests de validaciones

**Casos de test:**
- Crear producto con datos válidos
- Fallar con nombre vacío
- Fallar con precio negativo
- Fallar con stock negativo
- Obtener producto existente
- Lanzar excepción para producto no encontrado
- Buscar productos disponibles
- Buscar productos por nombre (case-insensitive)
- Eliminar productos

#### `OrderServiceTest.java`
**Conceptos demostrados:**
- `ArgumentCaptor` para capturar argumentos
- Validaciones complejas
- Máquinas de estado
- Transacciones

**Casos de test:**
- Crear pedido exitosamente
- Validar email
- Validar stock disponible
- Transiciones de estados (PENDING → CONFIRMED)
- Cancelación de pedidos
- Restauración de stock

#### `ProductTest.java` y `OrderTest.java`
**Conceptos demostrados:**
- Tests de entidades sin mocks
- Tests de lógica de negocio pura
- Validaciones de excepciones
- Tests de máquinas de estado

### 2. Tests de Integración con H2

#### `ProductServiceIntegrationTest.java`
**Conceptos demostrados:**
- `@DataJpaTest` para cargar solo la capa de persistencia
- H2 como base de datos en memoria
- Tests que interactúan con la BD real
- Validaciones end-to-end sin mocks

**Casos de test:**
- Persistencia de productos en BD
- Búsqueda en BD
- Actualización de productos
- Eliminación de productos

#### `ProductControllerIntegrationTest.java`
**Conceptos demostrados:**
- `@SpringBootTest` con `@AutoConfigureMockMvc`
- `MockMvc` para tests HTTP sin servidor
- Validación de respuestas JSON
- Tests de casos de error

**Casos de test:**
- Crear producto vía HTTP
- Obtener producto vía HTTP
- Buscar productos
- Actualizar productos
- Eliminar productos
- Validación de errores

#### `OrderControllerIntegrationTest.java`
**Conceptos demostrados:**
- Tests de flujos completos
- Validación de transacciones
- Máquinas de estado vía HTTP
- Relaciones entre entidades

### 3. Tests End-to-End con H2

#### `EcommerceE2ETest.java`
**Conceptos demostrados:**
- `@SpringBootTest` con servidor real en puerto aleatorio
- H2 en memoria como base de datos para flujos E2E
- `RestAssured` para tests HTTP completos
- Flujos de negocio completos

**Casos de test:**
- Flujo completo de compra:
  1. Crear productos
  2. Buscar productos
  3. Crear pedido
  4. Confirmar pedido
  5. Verificar stock actualizado
  6. Consultar pedidos por cliente y estado
- Escenarios de error:
  - Stock insuficiente
  - Email inválido
  - Datos inválidos
- Persistencia en H2

## Características Principales

### Validaciones
- Validaciones en DTOs con `@NotBlank`, `@NotNull`, `@Positive`
- Validaciones en servicios
- Validaciones en entidades

### Transacciones
- `@Transactional` en servicios
- `@Transactional(readOnly = true)` en operaciones de lectura

### Manejo de Errores
- Excepciones personalizadas
- `@ExceptionHandler` en controladores
- Respuestas de error estructuradas

### Testing Best Practices
- **Unit Tests**: Tests con mocks para lógica de negocio
- **Integration Tests**: Tests con BD real (H2) para validar persistencia
- **E2E Tests**: Tests con H2 y servidor real para flujos completos
- **Naming**: Nombres descriptivos con `@DisplayName`
- **Organization**: Tests organizados con `@Nested`
- **Assertions**: AssertJ para assertions legibles

## Dependencias Principales

```xml
<!-- Testing -->
- JUnit Jupiter
- Mockito (unit tests)
- AssertJ (assertions)
- Spring Boot Test
- REST Assured (e2e tests)

<!-- Application -->
- Spring Web
- Spring Data JPA
- Spring Validation
- H2 Database
```

## Cómo Ejecutar los Tests

```bash
# Todos los tests
mvn test

# Solo tests unitarios
mvn test -Dtest=*Test

# Solo tests de integración
mvn test -Dtest=*IntegrationTest

# Solo tests E2E
mvn test -Dtest=*E2ETest

# Clase específica
mvn test -Dtest=ProductServiceTest

# Método específico
mvn test -Dtest=ProductServiceTest#shouldCreateProductWithValidData
```

## Configuración de la BD

### Para Desarrollo (H2)
```properties
spring.datasource.url=jdbc:h2:mem:ecommercedb
spring.datasource.driver-class-name=org.h2.Driver
spring.h2.console.enabled=true
```

### Para Tests de Integración y E2E (H2)
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop
```


## Temas Clave para la Presentación

### 1. Test Unitarios
- Qué son: Tests de componentes aislados
- Mockito: `@Mock`, `@InjectMocks`
- AssertJ: Assertions fluidas
- Casos: Happy path y corner cases
- Coverage: Debe ser alto (80%+)

### 2. Tests de Integración
- Qué son: Tests de la integración entre capas
- H2: Base de datos en memoria
- `@DataJpaTest`: Solo carga persistencia
- `@SpringBootTest`: Carga contexto completo
- MockMvc: Tests sin servidor

### 3. Tests End-to-End
- Qué son: Tests de flujos completos
- H2: Base de datos en memoria con servidor real
- RestAssured: Tests HTTP
- Validación: Flujos de negocio reales

### 4. Pirámide de Tests
```
       E2E Tests (Pocas, lentas)
      /                        \
    Integration Tests (Medianas)
   /                            \
Unit Tests (Muchas, rápidas)
```

## Flujos de Negocio Completos Demostrados

### Flujo 1: Crear Producto
1. POST /api/products
2. Validar datos
3. Guardar en BD
4. Retornar DTO

### Flujo 2: Crear Pedido
1. POST /api/orders
2. Validar email
3. Validar productos existen
4. Validar stock disponible
5. Decrementar stock
6. Crear pedido
7. Guardar en BD
8. Retornar DTO

### Flujo 3: Confirmar Pedido
1. POST /api/orders/{id}/confirm
2. Validar estado es PENDING
3. Cambiar a CONFIRMED
4. Actualizar BD
5. Retornar DTO

### Flujo 4: Cancelar Pedido
1. POST /api/orders/{id}/cancel
2. Validar que se puede cancelar
3. Restaurar stock de productos
4. Cambiar a CANCELLED
5. Actualizar BD
6. Retornar DTO

## Puntos a Explicar en la Presentación

1. **Diferencia entre mocks y stubs**: 
   - Mocks: Verifican comportamiento
   - Stubs: Retornan valores

2. **Cuándo usar cada tipo de test**:
   - Unit: Lógica de negocio
   - Integration: Persistencia y APIs
   - E2E: Flujos completos

3. **Piramide de Tests**:
   - Muchos unitarios (rápidos)
   - Menos integración
   - Pocos E2E (lentos)

4. **Cobertura vs Calidad**:
   - No es lo mismo 100% coverage que 100% calidad
   - Tests significativos

5. **H2 para todos los tests**:
   - H2: Rápido, en memoria, sin dependencias externas
   - Válido tanto para integration tests como para E2E

## Ejercicios Prácticos para el Público

1. **Escribir un test unitario** para validar precio negativo
3. **Escribir un test de integración** para búsqueda de productos
4. **Ejecutar un test E2E** completo y ver el flujo en consola
5. **Modificar un test** para que falle y explicar el error

---

**Autor:** Presentación de Tests en Spring Boot  
**Temática:** E-Commerce  
**Tecnologías:** Java 21, Spring Boot 3.2, JUnit 5, Mockito, AssertJ, RestAssured

