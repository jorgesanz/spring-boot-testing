# ⚡ Referencia Rápida - Spring Boot Tests

## 📋 Documentos en 1 Página

| Documento | Propósito | Lectura |
|-----------|-----------|---------|
| **README.md** | Guía principal | 10 min |
| **INDEX.md** | Navegación del proyecto | 5 min |
| **PROJECT_SUMMARY.md** | Qué se creó | 5 min |
| **TESTING_GUIDE.md** | Conceptos teóricos | 20 min |
| **TEST_PATTERNS.md** | Patrones de código | 20 min |
| **PRESENTATION_SUMMARY.md** | Resumen de presentación | 15 min |
| **DEVELOPMENT_GUIDE.md** | Troubleshooting | Según sea |
| **PRESENTATION_SLIDES.md** | Diapositivas 1-32 | 30 min |

---

## 🎯 Guía de Referencia por Tema

### Mockito
```java
@Mock           // Crear mock de dependencia
@InjectMocks    // Inyectar mocks en servicio

when(mock.method()).thenReturn(value)  // Comportamiento
verify(mock).method()                   // Verificar
verify(mock, never()).method()          // Verificar NO llamado
verify(mock, times(2)).method()         // Verificar cuántas veces
```

### AssertJ
```java
assertThat(value).isEqualTo(expected)          // Igualdad
assertThat(value).isNotNull()                  // No nulo
assertThat(list).hasSize(3)                    // Tamaño
assertThat(string).contains("text")            // Contiene
assertThatThrownBy(() -> code()).isInstanceOf(Exception.class)  // Excepción
```

### Tests Unitarios
```java
@ExtendWith(MockitoExtension.class)  // Habilitar Mockito
@Test @DisplayName("Descripción")    // Test con nombre
// Patrón AAA: Arrange → Act → Assert
```

### H2 (Integration)
```java
@DataJpaTest           // Solo persistencia
spring.datasource.url=jdbc:h2:mem:testdb
spring.h2.console.enabled=true
```

### MockMvc
```java
@SpringBootTest @AutoConfigureMockMvc
mockMvc.perform(post("/api/products")
    .content(json))
  .andExpect(status().isCreated())
  .andExpect(jsonPath("$.id").exists())
```

### E2E Tests (H2 + RestAssured)
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:e2edb;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class EcommerceE2ETest { }
```

### RestAssured
```java
given()
    .contentType("application/json")
    .body(request)
.when()
    .post("/api/products")
.then()
    .statusCode(201)
    .body("id", notNullValue())
```

---

## 📊 Tipos de Tests Comparados

```
CARACTERÍSTICA      UNIT      INTEGRATION    E2E
────────────────────────────────────────────────────
Aislamiento         Total     Parcial        Ninguno
Base de Datos       No        H2             H2
Velocidad           <100ms    1-2s           3-5s
Herramientas        Mockito   MockMvc        RestAssured
Cuando Usar         Lógica    Persistencia   Flujos
Cobertura           80%+      50-70%         Específica
Mocks               Sí        Parcial        No
```

---

## 🚀 Comandos Maven

```bash
# Compilar
mvn clean compile

# Todos los tests
mvn test

# Solo unitarios (rápido: 5-10s)
mvn test -Dtest=**/*Test

# Solo integración (medio: 20-30s)
mvn test -Dtest=**/*IntegrationTest

# Solo E2E (lento: 30-60s)
mvn test -Dtest=**/*E2ETest

# Test específico
mvn test -Dtest=ProductServiceTest

# Método específico
mvn test -Dtest=ProductServiceTest#shouldCreate*

# Con cobertura (genera reporte HTML)
mvn clean test jacoco:report

# Aplicación
mvn spring-boot:run

# Clean y rebuild
mvn clean install
```

---

## 🎬 Flujo de Demostración

### Demo 1: Unit Test (5 min)
1. Abrir ProductServiceTest.java
2. Mostrar: shouldCreateProductWithValidData()
3. Ejecutar: `mvn test -Dtest=ProductServiceTest`
4. ✅ Pasa (verde)
5. Mostrar: shouldFailWhenNameIsEmpty()
6. ✅ Pasa (valida excepción)

### Demo 2: Integration Test (5 min)
1. Abrir ProductServiceIntegrationTest.java
2. Mostrar: shouldPersistProductInDatabase()
3. Ejecutar: `mvn test -Dtest=ProductServiceIntegrationTest`
4. ✅ Pasa (persiste en H2)
5. Abrir ProductControllerIntegrationTest.java
6. Mostrar test de POST, GET, DELETE

### Demo 3: E2E Test (5 min)
1. Abrir EcommerceE2ETest.java
2. Mostrar: shouldCompleteFullPurchaseFlow()
3. Ejecutar: `mvn test -Dtest=EcommerceE2ETest`
4. ✅ Pasa (todo integrado con H2 y servidor real)
5. Mostrar error scenarios

---

## 📈 Pirámide de Tests Visual

```
        ╱╲           E2E Tests (5%)
       ╱  ╲          Pocos, lentos
      ╱ E2E ╲        Flujos completos
     ╱        ╲
    ╱──────────╲
   ╱            ╲     Integration (15%)
  ╱ Integration   ╲   Medianos, rápidos
 ╱                ╲   Persistencia + BD
╱──────────────────╲
╱      Unit         ╲  Unit (80%)
╱     Tests         ╲ Muchos, muy rápidos
────────────────────  Lógica pura
```

---

## 🎯 Matriz de Decisión: ¿Qué tipo de test usar?

```
¿Toca base de datos?
├─ NO  ──────────────────────┬─→ Unit Test ✓
│                             │
└─ SÍ                         │
   ├─ ¿BD en memoria (H2)?
   │  ├─ SÍ ─────────────────┬─→ Integration Test ✓
   │  └─ NO
   │
   └─ ¿Es un flujo completo con servidor real?
      ├─ SÍ ─────────────────┬─→ E2E Test (H2) ✓
      └─ NO

¿Es un flujo completo?
├─ NO  ──────────────────────┬─→ Unit/Integration ✓
└─ SÍ  ──────────────────────┬─→ E2E Test ✓

¿Necesitas HTTP (Controller)?
├─ NO  ──────────────────────┬─→ Unit Test ✓
├─ SÍ + H2  ──────────────────┬─→ Integration Test ✓
└─ SÍ + Servidor real  ────────┬─→ E2E Test ✓
```

---

## 🔍 Checklist: Código Bien Testeado

```
UNIT TEST CHECKLIST
──────────────────
☐ Patrón AAA (Arrange-Act-Assert)
☐ @DisplayName descriptivo
☐ @Nested para organización
☐ Casos normales + corner cases
☐ Validaciones de excepciones
☐ Mocks todo lo externo
☐ Assertions claras (AssertJ)
☐ Un propósito por test
☐ Sin datos hardcodeados (realistas)
☐ Nombres: shouldXxxWhenYyy()

INTEGRATION TEST CHECKLIST
──────────────────────────
☐ @DataJpaTest O @SpringBootTest
☐ BD real (H2)
☐ Validación de persistencia
☐ Tests HTTP (si Controller)
☐ Casos de error (4xx, 5xx)
☐ @BeforeEach para setup
☐ Transacciones correctas
☐ Datos de test realistas

E2E TEST CHECKLIST
──────────────────
☐ @SpringBootTest(webEnvironment = RANDOM_PORT)
☐ @TestPropertySource con H2
☐ RestAssured para HTTP
☐ Flujos completos
☐ Escenarios de error
☐ Validación de persistencia
☐ Sin hardcodes de puerto
```

---

## 💡 Tips Rápidos

### Tests Más Rápidos
- Usa H2 en todos los tests (integration y E2E)
- Ejecuta unitarios sin bd
- Paraleliza: `mvn test -T1C`

### Tests Más Confiables
- Mockea dependencias (unit)
- Usa H2 con servidor real en E2E
- Evita sleeps/waits

### Nombres Mejores
- ❌ test1(), testCreate()
- ✅ shouldCreateProductWithValidData()
- Formato: shouldXxxWhenYyy()

### Debugging
- Click derecho → Debug
- F6 = Step over
- F11 = Step into
- Cmd+Option+R = Resume

### Cobertura
- Target: 80%+
- No target: 100% (calidad > cantidad)
- Tools: Jacoco
- Comando: `mvn clean test jacoco:report`

---

## 📞 SOS - Cuando Algo Falla

### Tests no compilan
```bash
mvn clean compile
# Si sigue fallando:
rm -rf ~/.m2/repository
mvn clean install
```

### Tests no corren
```bash
# Verificar que existen
find src/test -name "*Test.java"
# Nombre debe terminar en Test
mvn test -Dtest=ProductServiceTest
```

### Docker no funciona
```bash
docker --version
docker ps
# Si falla: inicia Docker Desktop
open -a Docker  # macOS
```

### Puerto ocupado (8080)
```bash
lsof -i :8080
kill -9 <PID>
# O cambiar puerto:
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=9090"
```

### Mockito no funciona
```java
@ExtendWith(MockitoExtension.class)  // ¡Obligatorio!
@Mock private Dependency dep;        // Necesario
@InjectMocks private Service svc;    // Inyecta mocks
```

---

## 📚 Arquivos Clave del Proyecto

| Archivo | Líneas | Propósito |
|---------|--------|----------|
| ProductService.java | 100 | CRUD de productos |
| OrderService.java | 110 | Gestión de pedidos |
| ProductServiceTest.java | 250 | 30 unit tests |
| OrderServiceTest.java | 220 | 25 unit tests |
| ProductServiceIntegrationTest.java | 150 | 8 integration tests |
| ProductControllerIntegrationTest.java | 200 | 15 integration tests |
| EcommerceE2ETest.java | 300 | 10 E2E tests |

**Total Tests**: 135+ casos  
**Total LOC Aplicación**: ~2000  
**Total LOC Tests**: ~3500

---

## 🎓 Plan de 1 Hora para Aprender

| Tiempo | Actividad |
|--------|-----------|
| 0:00-0:10 | Leer README.md |
| 0:10-0:15 | Compilar: `mvn compile` |
| 0:15-0:25 | Leer TESTING_GUIDE.md |
| 0:25-0:35 | Ver ProductServiceTest.java + ejecutar |
| 0:35-0:40 | Ver ProductServiceIntegrationTest.java + ejecutar |
| 0:40-0:55 | Ver EcommerceE2ETest.java + ejecutar |
| 0:55-1:00 | Leer PRESENTATION_SUMMARY.md |

---

## 🎬 Plan de 90 Minutos para Presentación

| Tiempo | Diapositivas | Actividad |
|--------|--------------|-----------|
| 0:00-0:15 | 1-5 | Conceptos teóricos |
| 0:15-0:25 | 6-10 | Unit Tests - Teoría |
| 0:25-0:40 | 11-13 | Unit Tests - Demos (show code + run) |
| 0:40-0:55 | 14-18 | Integration Tests - Teoría + Demos |
| 0:55-1:10 | 20-25 | E2E Tests - Teoría + Demos |
| 1:10-1:25 | 26-28 | Comparaciones + Best Practices |
| 1:25-1:30 | 29-32 | Conclusiones + Q&A |

---

## 🚀 Comienza Ahora

```bash
# 1. Ve al directorio
cd /Users/jorge.sanz/git/spring-boot-tests

# 2. Comienza con lo básico
cat README.md

# 3. Compila
mvn clean compile

# 4. Ejecuta tests
mvn test

# 5. Abre el código en IDE
open -a "IntelliJ IDEA" .

# 6. Lee la documentación mientras esperas
# (en terminal diferente)
cat TESTING_GUIDE.md
```

---

**Version**: 1.0  
**Última actualización**: 2026-03-08  
**Status**: ✅ Listo para usar

