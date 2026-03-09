# 📚 Índice Completo - Spring Boot Tests Presentation

## 🎓 Bienvenido

Este es un proyecto completo para aprender y enseñar sobre **Testing en Spring Boot** con una temática de **E-Commerce**.

Contiene:
- ✅ Aplicación funcional (17 clases)
- ✅ 135+ casos de test
- ✅ 6 documentos de referencia
- ✅ 32 diapositivas de presentación

---

## 📖 Documentación - En Orden de Lectura

### 1. **README.md** - COMIENZA AQUÍ
**Lectura**: 10 minutos  
**Contenido**:
- Estructura del proyecto
- Instalación y configuración
- Cómo ejecutar tests
- API endpoints completa

### 2. **PROJECT_SUMMARY.md** - Qué Se Creó
**Lectura**: 5 minutos  
**Contenido**:
- Resumen de lo que se ha creado
- Estadísticas del proyecto
- Checklist de features

### 3. **TESTING_GUIDE.md** - Conceptos Teóricos
**Lectura**: 20 minutos  
**Contenido**:
- Estructura de la aplicación
- Tests incluidos
- Características principales
- Flujos de negocio

### 4. **TEST_PATTERNS.md** - Patrones Prácticos
**Lectura**: 20 minutos  
**Contenido**:
- Patrones de testing
- Ejemplos de código
- Mockito patterns
- AssertJ patterns
- Corner cases

### 5. **PRESENTATION_SUMMARY.md** - Resumen para Presentar
**Lectura**: 15 minutos  
**Contenido**:
- Outline de presentación
- Key takeaways
- Comparación de tipos de tests
- Ejercicios para público

### 6. **PRESENTATION_SLIDES.md** - Diapositivas Completas
**Lectura**: 30 minutos (para revisar antes de presentar)  
**Contenido**:
- 32 diapositivas con contenido visual
- Demostraciones paso a paso
- Flujos E2E visualizados
- Referencias finales

### 7. **DEVELOPMENT_GUIDE.md** - Troubleshooting
**Lectura**: "As needed"  
**Contenido**:
- Comandos Maven
- Solución de problemas comunes
- Configuración de BD
- Performance tips

---

## 🏗️ Código - Estructura Física

```
src/main/java/f5/factoria/spring_boot_tests/
├── entity/                          (Modelo de datos)
│   ├── Product.java                 (Producto)
│   ├── Order.java                   (Pedido)
│   └── OrderItem.java               (Item de pedido)
│
├── dto/                             (Transfer Objects)
│   ├── ProductDTO.java
│   ├── CreateProductRequest.java
│   ├── OrderDTO.java
│   ├── OrderItemDTO.java
│   ├── CreateOrderRequest.java
│   └── CreateOrderItemRequest.java
│
├── repository/                      (Persistencia)
│   ├── ProductRepository.java
│   └── OrderRepository.java
│
├── service/                         (Lógica de negocio)
│   ├── ProductService.java
│   └── OrderService.java
│
├── controller/                      (REST API)
│   ├── ProductController.java
│   └── OrderController.java
│
└── SpringBootTestsApplication.java (Entrada)

src/test/java/f5/factoria/spring_boot_tests/
├── entity/                          (Unit Tests - Entidades)
│   ├── ProductTest.java
│   └── OrderTest.java
│
├── service/                         (Unit Tests - Servicios)
│   ├── ProductServiceTest.java
│   ├── OrderServiceTest.java
│   └── ProductServiceIntegrationTest.java
│
├── controller/                      (Integration Tests - Controllers)
│   ├── ProductControllerIntegrationTest.java
│   └── OrderControllerIntegrationTest.java
│
├── e2e/                             (E2E Tests)
│   └── EcommerceE2ETest.java
│
└── SpringBootTestsApplicationTests.java
```

---

## 🧪 Tests - Por Tipo

### Unit Tests (90+ casos)

#### Entity Tests
- **ProductTest.java** (20 casos)
  - isAvailable() - 3 casos
  - decreaseStock() - 5 casos
  - increaseStock() - 4 casos
  
- **OrderTest.java** (15 casos)
  - addItem() - 3 casos
  - removeItem() - 1 caso
  - canBeCancelled() - 4 casos
  - confirm() - 2 casos
  - cancel() - 3 casos

#### Service Tests
- **ProductServiceTest.java** (30 casos)
  - createProduct() - 5 casos (incl. corner cases)
  - getProduct() - 2 casos
  - getAvailableProducts() - 2 casos
  - searchProducts() - 4 casos
  - updateProduct() - 1 caso
  - deleteProduct() - 2 casos
  
- **OrderServiceTest.java** (25 casos)
  - createOrder() - 8 casos (validaciones complejas)
  - confirmOrder() - 2 casos
  - cancelOrder() - 2 casos
  - getOrdersByStatus() - 2 casos

### Integration Tests (35+ casos)

#### Service Integration
- **ProductServiceIntegrationTest.java** (8 casos)
  - Persistencia con H2
  - Búsquedas en BD

#### Controller Integration
- **ProductControllerIntegrationTest.java** (15 casos)
  - POST /api/products
  - GET /api/products/{id}
  - GET /api/products
  - GET /api/products/search
  - PUT /api/products/{id}
  - DELETE /api/products/{id}
  
- **OrderControllerIntegrationTest.java** (12 casos)
  - POST /api/orders
  - GET /api/orders/{id}
  - GET /api/orders/customer/{email}
  - GET /api/orders/status/{status}
  - POST /api/orders/{id}/confirm
  - POST /api/orders/{id}/cancel

### E2E Tests (10+ casos)

- **EcommerceE2ETest.java**
  - Flujo completo de compra (4 pasos)
  - Escenarios de error (3 casos)
  - Persistencia en H2 (3 casos)

---

## 🎯 Mapeo: Tests ↔ Temáticas de Presentación

| Temática | Unit Test | Integration Test | E2E Test |
|----------|-----------|------------------|----------|
| **Crear Producto** | ProductServiceTest | ProductControllerIntegrationTest | EcommerceE2ETest |
| **Validaciones** | ProductServiceTest | ProductControllerIntegrationTest | EcommerceE2ETest |
| **Stock** | ProductTest | ProductServiceIntegrationTest | EcommerceE2ETest |
| **Crear Pedido** | OrderServiceTest | OrderControllerIntegrationTest | EcommerceE2ETest |
| **Estados** | OrderTest | OrderControllerIntegrationTest | EcommerceE2ETest |
| **Flujos Completos** | N/A | OrderControllerIntegrationTest | EcommerceE2ETest |

---

## 📊 Resumen de Contenido por Documento

### TEST_PATTERNS.md
Cómo usarlo: **Referencias rápidas durante desarrollo**

Incluye patrones de:
- Unit Tests con Mockito (AAA pattern)
- @Nested para organización
- AssertJ assertions
- Integration Tests
- Testcontainers
- Corner cases
- Checklist de testing

### PRESENTATION_SUMMARY.md
Cómo usarlo: **Antes y durante presentación**

Incluye:
- Outline de 90 minutos
- Key takeaways
- Demostraciones sugeridas
- Flujos de negocio
- Ejercicios
- Métricas recomendadas

### PRESENTATION_SLIDES.md
Cómo usarlo: **Durante presentación en vivo**

Incluye:
- 32 diapositivas completas
- Visualizaciones ASCII
- Contenido de cada slide
- Demostraciones paso a paso
- Ejercicios para público

---

## 🎬 Flujo de Presentación Recomendado

### Antes (Preparación - 30 minutos)
1. Leer **README.md**
2. Ejecutar `mvn test` (compilar proyecto)
3. Revisar **PRESENTATION_SUMMARY.md**
4. Revisar **PRESENTATION_SLIDES.md**
5. Ejecutar tests manualmente en IDE

### Durante (Presentación - 90 minutos)
1. Diapositiva 1-5: Conceptos (15 min)
2. Diapositiva 6-13: Unit Tests + Demos (25 min)
3. Diapositiva 14-19: Integration Tests + Demos (25 min)
4. Diapositiva 20-26: E2E Tests + Demos (20 min)
5. Diapositiva 27-32: Conclusiones + Q&A (5 min)

### Después (Recursos)
- Compartir README.md
- Compartir este INDEX.md
- Proporcionar acceso al repositorio

---

## 🚀 Quick Start Commands

```bash
# 1. Ir al directorio
cd /Users/jorge.sanz/git/spring-boot-tests

# 2. Compilar
mvn clean compile

# 3. Ejecutar TODOS los tests
mvn test

# 4. Ejecutar SOLO unitarios (5-10 segundos)
mvn test -Dtest=**/*Test

# 5. Ejecutar SOLO integración (20-30 segundos)
mvn test -Dtest=**/*IntegrationTest

# 6. Ejecutar SOLO E2E (30-60 segundos)
mvn test -Dtest=**/*E2ETest

# 7. Ver cobertura
mvn clean test jacoco:report && open target/site/jacoco/index.html

# 8. Ejecutar aplicación
mvn spring-boot:run

# 9. Test específico
mvn test -Dtest=ProductServiceTest#shouldCreateProductWithValidData

# 10. Tests con output detallado
mvn test -X
```

---

## 📱 En IDE (IntelliJ IDEA)

### Navegar Tests
- Cmd+Shift+T: Ir a test de clase
- Cmd+Click: Navegar entre classes y tests

### Ejecutar Tests
- Click derecho → Run Tests
- Click derecho → Debug Tests
- Cmd+R: Ejecutar último test
- Cmd+D: Debug último test

### Ver Cobertura
- Cmd+Shift+F10: Run with coverage
- View → Tool Windows → Coverage

---

## 🔍 Cómo Encontrar Información

### Quiero aprender sobre...

**Mockito**
→ TEST_PATTERNS.md (Sección 1)
→ ProductServiceTest.java (ejemplo vivo)

**AssertJ**
→ TEST_PATTERNS.md (Sección 1)
→ ProductServiceTest.java (ejemplo vivo)

**H2**
→ TESTING_GUIDE.md (Sección sobre Integration Tests)
→ DEVELOPMENT_GUIDE.md (Configuración)
→ ProductServiceIntegrationTest.java (ejemplo vivo)

**E2E Tests (H2 + RestAssured)**
→ TESTING_GUIDE.md (Sección sobre E2E Tests)
→ TEST_PATTERNS.md (Sección 5)
→ EcommerceE2ETest.java (ejemplo vivo)

**MockMvc**
→ TEST_PATTERNS.md (Sección 3)
→ ProductControllerIntegrationTest.java (ejemplo vivo)

**RestAssured**
→ TEST_PATTERNS.md (Sección 4)
→ EcommerceE2ETest.java (ejemplo vivo)

---

## 💡 Consejos de Uso

1. **Para aprender**: Lee en orden:
   - README.md
   - TESTING_GUIDE.md
   - TEST_PATTERNS.md
   - Código de ejemplo

2. **Para presentar**: Usa:
   - PRESENTATION_SUMMARY.md (outline)
   - PRESENTATION_SLIDES.md (contenido)
   - Demostraciones en vivo del código

3. **Para referenciar**: Mantén a mano:
   - TEST_PATTERNS.md (patterns)
   - DEVELOPMENT_GUIDE.md (troubleshooting)

4. **Para enseñar otros**: Comparte:
   - README.md (inicio)
   - Este INDEX.md (navegación)
   - Acceso al repositorio

---

## 📈 Progresión de Aprendizaje

```
Básico ──────► Intermedio ──────► Avanzado
  │                │                 │
  │                │                 │
  V                V                 V
Tests          Tests          Tests
Unitarios +    Integración +  E2E +
Validaciones   Persistencia   Docker +
               MockMvc        RestAssured

Documentos:
README.md  →  TESTING_GUIDE.md  →  TEST_PATTERNS.md
            →  Código Fuente    →  DEVELOPMENT_GUIDE.md
```

---

## ✅ Checklist Antes de Presentar

- [ ] Leer README.md (5 min)
- [ ] Compilar proyecto: `mvn clean compile` (2 min)
- [ ] Ejecutar tests: `mvn test` (5 min)
- [ ] Revisar PRESENTATION_SUMMARY.md (5 min)
- [ ] Revisar PRESENTATION_SLIDES.md (10 min)
- [ ] Ejecutar 3-4 tests en IDE (5 min)
- [ ] Preparar demostración live coding (10 min)
- [ ] Probar ejecución de tests una más vez (5 min)

**Tiempo Total de Preparación**: ~1 hora

---

## 🎓 Estructura de Presentación Sugerida

### Bloque 1: Fundamentos (15 min)
**Diapositivas**: 1-5  
**Documentos**: README.md + PRESENTATION_SUMMARY.md sección 1  
**Demos**: Ninguna aún

### Bloque 2: Unit Tests (25 min)
**Diapositivas**: 6-13  
**Documentos**: TESTING_GUIDE.md + TEST_PATTERNS.md sección 1-2  
**Demos**:
- Mostrar ProductServiceTest.java
- Ejecutar test exitoso
- Ejecutar test que falla

### Bloque 3: Integration Tests (25 min)
**Diapositivas**: 14-19  
**Documentos**: TESTING_GUIDE.md + TEST_PATTERNS.md sección 3  
**Demos**:
- Mostrar ProductServiceIntegrationTest.java
- Ejecutar test con H2
- Mostrar MockMvc test

### Bloque 4: E2E Tests (20 min)
**Diapositivas**: 20-26  
**Documentos**: TESTING_GUIDE.md + TEST_PATTERNS.md sección 4-5  
**Demos**:
- Mostrar EcommerceE2ETest.java
- Ejecutar flujo completo

### Bloque 5: Conclusiones (5 min)
**Diapositivas**: 27-32  
**Q&A**: Preguntas del público

---

## 📞 En Caso de Dudas

1. **Error compilando**: Ver DEVELOPMENT_GUIDE.md sección 1
2. **Tests no corren**: Ver DEVELOPMENT_GUIDE.md sección 2
3. **No entiendo un patrón**: Ver TEST_PATTERNS.md sección correspondiente
4. **¿Cuándo usar qué tipo de test?**: Ver PRESENTATION_SUMMARY.md

---

## 🎉 Resumen Final

Este proyecto contiene TODO lo que necesitas para:
- ✅ Aprender testing en Spring Boot
- ✅ Entender diferencia entre unit/integration/E2E
- ✅ Ver patrones en acción (Mockito, AssertJ, RestAssured, etc)
- ✅ Ejecutar ejemplos funcionales sin dependencias externas
- ✅ Enseñar a otros sobre testing

**Total**: 135+ tests | 8200+ líneas | 7 documentos | Listo para usar 🚀

---

**Última actualización**: 2026-03-08  
**Versión**: 1.0  
**Estado**: ✅ Completado y listo para presentación

