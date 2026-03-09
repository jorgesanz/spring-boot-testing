# Spring Boot E-Commerce - Presentation Project

Aplicación e-commerce completa con ejemplos de tests unitarios, integración y end-to-end para una presentación sobre testing en Spring Boot.

## 📦 Estructura del Proyecto

```
spring-boot-tests/
├── src/main/java/
│   └── f5/factoria/spring_boot_tests/
│       ├── entity/
│       │   ├── Product.java
│       │   ├── Order.java
│       │   └── OrderItem.java
│       ├── dto/
│       │   ├── ProductDTO.java
│       │   ├── CreateProductRequest.java
│       │   ├── OrderDTO.java
│       │   ├── OrderItemDTO.java
│       │   ├── CreateOrderRequest.java
│       │   └── CreateOrderItemRequest.java
│       ├── repository/
│       │   ├── ProductRepository.java
│       │   └── OrderRepository.java
│       ├── service/
│       │   ├── ProductService.java
│       │   └── OrderService.java
│       ├── controller/
│       │   ├── ProductController.java
│       │   └── OrderController.java
│       └── SpringBootTestsApplication.java
│
├── src/test/java/
│   └── f5/factoria/spring_boot_tests/
│       ├── entity/
│       │   ├── ProductTest.java (Unit Tests)
│       │   └── OrderTest.java (Unit Tests)
│       ├── service/
│       │   ├── ProductServiceTest.java (Unit Tests)
│       │   ├── OrderServiceTest.java (Unit Tests)
│       │   └── ProductServiceIntegrationTest.java (Integration Tests)
│       ├── controller/
│       │   ├── ProductControllerIntegrationTest.java (Integration Tests)
│       │   └── OrderControllerIntegrationTest.java (Integration Tests)
│       ├── e2e/
│       │   └── EcommerceE2ETest.java (End-to-End Tests)
│
└── pom.xml
```

## 🚀 Requisitos Previos

- Java 21+
- Maven 3.8+

## ⚙️ Instalación y Configuración

### 1. Clonar el repositorio
```bash
git clone <repository>
cd spring-boot-tests
```

### 2. Instalar dependencias
```bash
mvn clean install
```

### 3. Compilar el proyecto
```bash
mvn clean compile
```

## 🧪 Ejecutar los Tests

### Ejecutar todos los tests
```bash
mvn test
```

### Ejecutar solo tests unitarios
```bash
mvn test -Dtest=*Test -Dexclude=**/*IntegrationTest.java,**/*E2ETest.java
```

### Ejecutar solo tests de integración
```bash
mvn test -Dtest=*IntegrationTest
```

### Ejecutar solo tests E2E
```bash
mvn test -Dtest=*E2ETest
```

### Ejecutar una clase de tests específica
```bash
mvn test -Dtest=ProductServiceTest
mvn test -Dtest=ProductControllerIntegrationTest
mvn test -Dtest=EcommerceE2ETest
```

### Ejecutar un método específico
```bash
mvn test -Dtest=ProductServiceTest#shouldCreateProductWithValidData
```

### Ver reporte de cobertura
```bash
mvn test jacoco:report
# Abierto en: target/site/jacoco/index.html
```

## 📝 Tests Disponibles

### Unit Tests (Tests Unitarios)

#### `ProductServiceTest.java`
- 15+ casos de test
- Mockito para mocks
- AssertJ para assertions
- Cobertura: Validaciones, casos normales y corner cases

**Temas:**
- Crear productos
- Búsqueda y filtrado
- Validaciones de datos
- Manejo de excepciones

#### `OrderServiceTest.java`
- 12+ casos de test
- ArgumentCaptor
- Máquinas de estado
- Validaciones complejas

**Temas:**
- Crear pedidos
- Confirmación de pedidos
- Cancelación de pedidos
- Restauración de stock

#### `ProductTest.java` y `OrderTest.java`
- Tests de entidades puras
- Lógica de negocio
- Sin dependencias externas

### Integration Tests (Tests de Integración)

#### `ProductServiceIntegrationTest.java`
- Tests con H2
- `@DataJpaTest`
- Persistencia en BD real
- Búsquedas en BD

**Casos:**
- Guardar productos
- Buscar productos
- Actualizar productos
- Eliminar productos

#### `ProductControllerIntegrationTest.java`
- MockMvc para tests HTTP
- Validación de respuestas JSON
- Casos de error

**Endpoints:**
- POST /api/products
- GET /api/products/{id}
- GET /api/products
- GET /api/products/search
- PUT /api/products/{id}
- DELETE /api/products/{id}

#### `OrderControllerIntegrationTest.java`
- Tests del controller de pedidos
- Flujos de negocio
- Estados de pedidos

**Endpoints:**
- POST /api/orders
- GET /api/orders/{id}
- GET /api/orders/customer/{email}
- GET /api/orders/status/{status}
- POST /api/orders/{id}/confirm
- POST /api/orders/{id}/cancel

### End-to-End Tests

#### `EcommerceE2ETest.java`
- H2 en memoria con servidor real
- RestAssured para HTTP
- Flujos completos de negocio

**Flujos:**
1. **Crear productos** → Buscar → Crear pedido → Confirmar
2. **Validaciones**: Stock insuficiente, email inválido
3. **Persistencia**: Verificar que datos persisten en H2

## 🔧 API Endpoints

### Productos

#### Crear Producto
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop Dell",
    "description": "Laptop profesional",
    "price": 999.99,
    "stock": 10
  }'
```

#### Obtener Producto
```bash
curl http://localhost:8080/api/products/1
```

#### Listar Productos Disponibles
```bash
curl http://localhost:8080/api/products
```

#### Buscar Productos
```bash
curl http://localhost:8080/api/products/search?query=Laptop
```

#### Actualizar Producto
```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop Updated",
    "description": "Updated description",
    "price": 1199.99,
    "stock": 5
  }'
```

#### Eliminar Producto
```bash
curl -X DELETE http://localhost:8080/api/products/1
```

### Pedidos

#### Crear Pedido
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerEmail": "john@example.com",
    "items": [
      {
        "productId": 1,
        "quantity": 2
      },
      {
        "productId": 2,
        "quantity": 1
      }
    ]
  }'
```

#### Obtener Pedido
```bash
curl http://localhost:8080/api/orders/1
```

#### Obtener Pedidos por Cliente
```bash
curl http://localhost:8080/api/orders/customer/john@example.com
```

#### Obtener Pedidos por Estado
```bash
curl http://localhost:8080/api/orders/status/PENDING
curl http://localhost:8080/api/orders/status/CONFIRMED
```

#### Confirmar Pedido
```bash
curl -X POST http://localhost:8080/api/orders/1/confirm
```

#### Cancelar Pedido
```bash
curl -X POST http://localhost:8080/api/orders/1/cancel
```

## 🏃 Ejecutar la Aplicación

```bash
# Ejecutar en modo desarrollo
mvn spring-boot:run

# La aplicación estará disponible en: http://localhost:8080

# H2 Console estará disponible en: http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:ecommercedb
# User: sa
# Password: (vacío)
```

## 📊 Casos de Uso de la Aplicación

### 1. Workflow Completo de Compra

```
1. Visitante explora productos
   GET /api/products
   GET /api/products/search?query=Laptop

2. Visitante crea una cuenta (email)
   
3. Visitante crea un pedido
   POST /api/orders
   → Valida email
   → Valida productos existen
   → Valida stock disponible
   → Decrementa stock
   → Crea pedido (PENDING)

4. Visitante confirma el pedido
   POST /api/orders/{id}/confirm
   → Cambia estado a CONFIRMED

5. Admin verifica stock actualizado
   GET /api/products/{id}
   → Stock se decrementó

6. Admin cancela pedido (si es necesario)
   POST /api/orders/{id}/cancel
   → Restaura stock
   → Cambia estado a CANCELLED
```

### 2. Gestión de Inventario

```
1. Admin crea nuevo producto
   POST /api/products
   
2. Admin busca productos
   GET /api/products/search?query=...
   
3. Admin actualiza stock
   PUT /api/products/{id}
   
4. Admin ve productos con bajo stock
   GET /api/products
   → Filtra por stock < 5
```

## 📚 Concepto de Tests

### Unit Tests (Tests Unitarios)
- **Qué prueban**: Componentes aislados
- **Velocidad**: Muy rápidos (<100ms)
- **Cobertura**: Alta (80%+)
- **Mocks**: Sí, todo mockeado
- **Base de datos**: No

**Ejemplo:**
```java
@Test
void shouldCreateProductWithValidData() {
    // Arrange
    CreateProductRequest request = new CreateProductRequest(...);
    when(productRepository.save(any())).thenReturn(...);
    
    // Act
    ProductDTO result = productService.createProduct(request);
    
    // Assert
    assertThat(result).isNotNull();
}
```

### Integration Tests (Tests de Integración)
- **Qué prueban**: Capas juntas (service + repository)
- **Velocidad**: Lentamente (~1-2s)
- **Cobertura**: Media (50-70%)
- **Mocks**: Parciales
- **Base de datos**: H2 (en memoria)

**Ejemplo:**
```java
@SpringBootTest
@AutoConfigureMockMvc
void shouldCreateProductInDatabase() {
    // Act
    mockMvc.perform(post("/api/products")...)
           .andExpect(status().isCreated());
    
    // Verificar en BD
    Product saved = productRepository.findById(...);
    assertThat(saved).isNotNull();
}
```

### End-to-End Tests (Tests E2E)
- **Qué prueban**: Flujos completos de negocio
- **Velocidad**: Lentos (~3-5s)
- **Cobertura**: Específica a flujos
- **Mocks**: No, todo real
- **Base de datos**: H2 en memoria

**Ejemplo:**
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
void shouldCompleteFullPurchaseFlow() {
    // 1. Crear producto
    Response createResp = given().post("/api/products")...;
    Long productId = createResp.jsonPath().getLong("id");
    
    // 2. Crear pedido
    Response orderResp = given().post("/api/orders")...;
    
    // 3. Confirmar pedido
    given().post("/api/orders/{id}/confirm")...;
}
```

## 🎯 Temas para la Presentación

### 1. Introducción a Tests
- Por qué testear
- Tipos de tests
- Pirámide de tests

### 2. Unit Tests con Mockito
- Qué son mocks
- @Mock vs @InjectMocks
- verify() y when()
- Casos: happy path + corner cases

### 3. Integration Tests con Spring
- @DataJpaTest vs @SpringBootTest
- MockMvc
- H2 como BD de pruebas
- Validación de persistencia

### 4. E2E Tests con RestAssured
- RestAssured para HTTP con servidor real
- H2 como base de datos
- Flujos completos de negocio

### 5. Best Practices
- Naming: shouldXxxWhenYyy()
- Organize: @Nested
- Assertions: AssertJ
- Coverage vs Quality

## 🐛 Solución de Problemas

### Error: "Port already in use"
```bash
# Mata el proceso en el puerto
lsof -ti:8080 | xargs kill -9
```

### Tests lentos
```bash
# Ejecutar solo unitarios
mvn test -Dtest=**/*Test
```

## 📖 Recursos Adicionales

- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ Documentation](https://assertj.github.io/assertj-core-features-highlight)
- [Spring Boot Testing](https://spring.io/guides/gs/testing-web/)
- [REST Assured Documentation](https://rest-assured.io/)

## 📞 Soporte

Para preguntas o problemas con el proyecto, crear un issue en el repositorio.

---

**Version**: 1.0  
**Last Update**: 2026-03-08  
**Java Version**: 21  
**Spring Boot Version**: 4.0.3

