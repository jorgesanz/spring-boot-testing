# Patrones de Testing - Referencia Rápida

## 1. Unit Tests con Mockito

### Patrón AAA (Arrange-Act-Assert)

```java
@Test
@DisplayName("Debería crear un producto")
void shouldCreateProduct() {
    // ARRANGE - Preparar datos y mocks
    CreateProductRequest request = new CreateProductRequest(...);
    Product savedProduct = new Product(...);
    
    when(productRepository.save(any(Product.class)))
        .thenReturn(savedProduct);
    
    // ACT - Ejecutar código
    ProductDTO result = productService.createProduct(request);
    
    // ASSERT - Verificar resultado
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(1L);
    
    // VERIFY - Verificar interacciones
    verify(productRepository, times(1)).save(any(Product.class));
}
```

### Anotaciones Comunes

```java
@ExtendWith(MockitoExtension.class)  // Habilita Mockito
class MyTest {
    @Mock
    private Dependency dependency;  // Crea un mock
    
    @InjectMocks
    private Service service;  // Inyecta los mocks
}
```

### Mockito Patterns

```java
// Cuando el mock retorna un valor
when(repository.findById(1L)).thenReturn(Optional.of(product));

// Cuando el mock retorna valores diferentes
when(repository.find(...))
    .thenReturn(first)
    .thenReturn(second);

// Cuando el mock lanza excepción
when(repository.save(null))
    .thenThrow(new IllegalArgumentException());

// Verificar que se llamó
verify(repository).save(any());
verify(repository, times(1)).save(any());
verify(repository, never()).delete(any());

// ArgumentCaptor para capturar argumentos
ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
verify(repository).save(captor.capture());
Product saved = captor.getValue();
assertThat(saved.getName()).isEqualTo("Test");
```

### AssertJ Assertions

```java
// Básicos
assertThat(value).isEqualTo(expected);
assertThat(value).isNotNull();
assertThat(value).isTrue();
assertThat(value).isFalse();

// Strings
assertThat(name).isEqualTo("Product")
                 .isNotEmpty()
                 .startsWith("Prod")
                 .endsWith("uct")
                 .contains("duct");

// Números
assertThat(price).isPositive()
                  .isLessThan(1000)
                  .isCloseTo(99.99, within(0.01));

// Colecciones
assertThat(list).hasSize(3)
                 .contains("a", "b", "c")
                 .doesNotContain("d")
                 .isNotEmpty();

// Objects
assertThat(product)
    .extracting(Product::getName)
    .isEqualTo("Laptop");

assertThat(products)
    .extracting(Product::getId)
    .containsExactly(1L, 2L, 3L);

// Satisfies
assertThat(product).satisfies(p -> {
    assertThat(p.getName()).isEqualTo("Laptop");
    assertThat(p.getPrice()).isPositive();
});

// Excepciones
assertThatThrownBy(() -> service.delete(-1))
    .isInstanceOf(IllegalArgumentException.class)
    .hasMessage("ID debe ser positivo");
```

## 2. Organizando Tests

### Usando @Nested

```java
@DisplayName("ProductService")
class ProductServiceTest {
    
    @Nested
    @DisplayName("createProduct")
    class CreateProductTest {
        
        @Test
        @DisplayName("Debería crear con datos válidos")
        void shouldCreateWithValidData() {
            // ...
        }
        
        @Test
        @DisplayName("Debería fallar con nombre vacío")
        void shouldFailWithEmptyName() {
            // ...
        }
    }
    
    @Nested
    @DisplayName("deleteProduct")
    class DeleteProductTest {
        
        @Test
        @DisplayName("Debería eliminar existente")
        void shouldDelete() {
            // ...
        }
    }
}
```

### Parametrized Tests

```java
@ParameterizedTest
@ValueSource(ints = { -1, 0, 1 })
void testWithDifferentValues(int value) {
    // Ejecuta 3 veces con -1, 0, 1
}

@ParameterizedTest
@CsvSource({
    "Laptop,   999.99, true",
    "Phone,    499.99, false",
    "Tablet,   299.99, true"
})
void testWithCsvSource(String name, String price, boolean active) {
    // ...
}
```

## 3. Integration Tests

### Con @DataJpaTest

```java
@DataJpaTest
@Import(ProductService.class)  // Importa service
class ProductRepositoryTest {
    
    @Autowired
    private ProductRepository repository;
    
    @Autowired
    private ProductService service;
    
    @Test
    void shouldSaveAndFindProduct() {
        // Arranges
        Product product = new Product(...);
        
        // Act
        Product saved = repository.save(product);
        
        // Assert
        assertThat(repository.findById(saved.getId()))
            .isPresent()
            .get()
            .extracting(Product::getName)
            .isEqualTo("Laptop");
    }
}
```

### Con @SpringBootTest

```java
@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void shouldCreateProduct() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Laptop"));
    }
}
```

### MockMvc Patterns

```java
// GET Request
mockMvc.perform(get("/api/products/1"))
    .andExpect(status().isOk())
    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
    .andExpect(jsonPath("$.name").value("Laptop"));

// POST Request
mockMvc.perform(post("/api/products")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
    .andExpect(status().isCreated())
    .andExpect(jsonPath("$.id").exists());

// Query Parameters
mockMvc.perform(get("/api/products/search")
        .param("query", "Laptop"))
    .andExpect(status().isOk());

// PUT/DELETE
mockMvc.perform(put("/api/products/1").content(json))
    .andExpect(status().isOk());

mockMvc.perform(delete("/api/products/1"))
    .andExpect(status().isNoContent());

// Assertions
.andExpect(status().isOk())
.andExpect(status().isCreated())
.andExpect(status().isBadRequest())
.andExpect(status().isNotFound())
.andExpect(status().isConflict())
.andExpect(content().string("..."))
.andExpect(jsonPath("$").isArray())
.andExpect(jsonPath("$.length()").value(2))
.andExpect(jsonPath("$[0].name").value("Product"))
.andExpect(jsonPath("$[*].id", hasItems(1, 2, 3)))
```

## 4. Tests End-to-End con RestAssured

### Patrón Básico

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:e2edb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class EcommerceE2ETest {
    
    @LocalServerPort
    private int port;
    
    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost:" + port;
    }
    
    @Test
    void shouldCompleteFlow() {
        given()
            .contentType("application/json")
            .body(request)
        .when()
            .post("/api/products")
        .then()
            .statusCode(201)
            .body("id", notNullValue());
    }
}
```

### RestAssured Patterns

```java
// GET
given()
    .when()
    .get("/api/products/1")
    .then()
    .statusCode(200)
    .body("name", equalTo("Laptop"))
    .body("price", is(999.99));

// POST
given()
    .contentType("application/json")
    .body("{\"name\":\"Product\"}")
    .when()
    .post("/api/products")
    .then()
    .statusCode(201)
    .header("Location", containsString("/1"));

// PUT
given()
    .contentType("application/json")
    .body(updateRequest)
    .when()
    .put("/api/products/1")
    .then()
    .statusCode(200);

// DELETE
given()
    .when()
    .delete("/api/products/1")
    .then()
    .statusCode(204);

// Query Parameters
given()
    .param("query", "Laptop")
    .when()
    .get("/api/products/search")
    .then()
    .statusCode(200);

// Headers
given()
    .header("Authorization", "Bearer token")
    .when()
    .get("/api/products")
    .then()
    .statusCode(200);

// Extract Response
Response response = given()
    .when()
    .post("/api/products")
    .then()
    .statusCode(201)
    .extract()
    .response();

String id = response.jsonPath().getString("id");
```

### RestAssured Matchers

```java
// Números
statusCode(200)
statusCode(is(200))
body("price", equalTo(999.99))
body("price", greaterThan(100))
body("price", lessThan(2000))
body("stock", is(5))

// Strings
body("name", equalTo("Laptop"))
body("name", containsString("Laptop"))
body("name", startsWith("Lap"))

// Arrays
body("$", hasSize(3))
body("$[0].name", equalTo("Product1"))
body("name", hasItems("Product1", "Product2"))

// Null/Empty
body("id", notNullValue())
body("email", nullValue())
body("$", empty())

// Combinadas
body("status", equalTo("SUCCESS"))
.body("data.id", notNullValue())
.body("data.name", containsString("Laptop"))
```

## 5. Tests End-to-End con H2

### Patrón Básico

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:e2edb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class EcommerceE2ETest {

    @LocalServerPort
    private int port;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost:" + port;
        productRepository.deleteAll();
    }

    @Test
    void shouldCompleteFlow() {
        given()
            .contentType("application/json")
            .body(request)
        .when()
            .post("/api/products")
        .then()
            .statusCode(201)
            .body("id", notNullValue());
    }
}
```

## 6. Corner Cases a Testear

```java
// Valores límite
@Test
void testBoundaryValues() {
    // Min value
    assertThatThrownBy(() -> service.buy(0))
        .hasMessage("Cantidad debe ser > 0");
    
    // Max value
    assertThatThrownBy(() -> service.buy(Integer.MAX_VALUE))
        .hasMessage("Cantidad excede stock");
    
    // Exact boundary
    service.buy(1);  // OK
}

// Valores nulos
@Test
void testNullValues() {
    assertThatThrownBy(() -> service.create(null))
        .isInstanceOf(NullPointerException.class);
}

// Valores vacíos
@Test
void testEmptyValues() {
    assertThatThrownBy(() -> service.search(""))
        .hasMessage("Query cannot be empty");
}

// Valores especiales
@Test
void testSpecialValues() {
    // String con espacios
    assertThatThrownBy(() -> service.search("   "))
        .hasMessage("Query cannot be blank");
    
    // Decimales
    assertThat(service.calculatePrice(0.1))
        .isCloseTo(0.1, within(0.01));
}

// Estados inconsistentes
@Test
void testInconsistentStates() {
    Order order = Order.builder()
        .status(DELIVERED)
        .build();
    
    assertThatThrownBy(order::cancel)
        .hasMessage("Cannot cancel delivered orders");
}
```

## 7. Checklist de Testing

```
□ Nombres claros con @DisplayName
□ Patrón AAA (Arrange-Act-Assert)
□ Tests independientes (sin orden)
□ Casos normales + corner cases
□ Validaciones de excepciones
□ Mocks solo donde sea necesario
□ Assertions claras y específicas
□ Datos de test realistas
□ Transacciones en integración
□ Sin sleeps o waits innecesarios
□ Coverage > 80%
□ Tests rápidos (<1s para unitarios)
```

---

**Última actualización**: 2026-03-08  
**Versión**: 1.0

