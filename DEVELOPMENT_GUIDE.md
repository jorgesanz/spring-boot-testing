# 🛠️ Guía de Desarrollo - Comandos y Troubleshooting

## Comandos Maven Esenciales

### Build y Compilación
```bash
# Compilar el proyecto
mvn clean compile

# Compilar sin tests
mvn compile -DskipTests

# Limpiar y rebuild completo
mvn clean install

# Compilar y generar JAR
mvn clean package -DskipTests
```

### Ejecución de Tests
```bash
# Todos los tests
mvn test

# Tests sin salida detallada
mvn test -q

# Tests con salida detallada
mvn test -X

# Mostrar logs de las pruebas
mvn test -e

# Un test específico
mvn test -Dtest=ProductServiceTest

# Método específico de un test
mvn test -Dtest=ProductServiceTest#shouldCreateProductWithValidData

# Pattern de tests (ej: todos los que empiezan con "Product")
mvn test -Dtest=Product*

# Excluir tests
mvn test -Dtest=!*E2E*

# Tests en paralelo (más rápido)
mvn test -T1C
```

### Cobertura de Código
```bash
# Generar reporte de cobertura
mvn jacoco:report

# Reporte en línea de comandos
mvn jacoco:report coverage:check

# Ver cobertura (HTML)
open target/site/jacoco/index.html
```

### Ejecución de Aplicación
```bash
# Ejecutar aplicación
mvn spring-boot:run

# Con propiedades personalizadas
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=9090"

# Debug mode
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=5005"
```

## Listar Dependencias
```bash
# Ver árbol de dependencias
mvn dependency:tree

# Ver dependencias con ámbito de test
mvn dependency:tree -Dscopes=test

# Buscar conflictos de versiones
mvn dependency:analyze
```

## IDE - IntelliJ IDEA

### Atajos Útiles
```
Cmd+Shift+T        → Navegar a/crear test
Cmd+Enter          → Generar código (getter, test, etc)
Cmd+Option+O       → Optimizar imports
Cmd+/              → Comentar/Descomenta línea
Cmd+Option+L       → Formatear código
Cmd+Shift+F        → Buscar en archivos
Cmd+Option+I       → Inlicar variable
F6                 → Refactor/Renombrar
Cmd+Shift+Return   → Complete statement
```

### Configuración de Debugging
1. **Poner breakpoint**: Click en la línea del número
2. **Debug test**: Click derecho en test → Debug
3. **Step over**: F10
4. **Step into**: F11
5. **Step out**: Shift+F11
6. **Resume**: Cmd+Option+R

### Run Tests en IDE
```
Click derecho en test class     → Run Tests
Click derecho en test method    → Run Test
Click en el "play" verde        → Run
Click en el "debug" rojo        → Debug
```

## Problemas Comunes y Soluciones

### 1. Maven no encuentra clases

**Problema**: `error: package does not exist`

**Soluciones**:
```bash
# Limpiar caché de Maven
mvn clean install

# Recargar Maven
mvn reload

# Invalidar cache IDE
# IntelliJ: File → Invalidate Caches → Invalidate and Restart

# Eliminar carpeta .m2
rm -rf ~/.m2/repository
mvn clean install
```

### 2. Tests no corren

**Problema**: `No tests found`

**Soluciones**:
```bash
# Verificar que existen tests
find src/test -name "*Test.java"

# Verificar nombre correcto (debe terminar en Test)
mvn test -Dtest=ProductServiceTest

# Verificar que el test está anotado correctamente
# @Test (JUnit5) o @org.junit.jupiter.api.Test
```

### 3. Tests fallan por dependencias

**Problema**: `ClassNotFoundException`, `NoClassDefFoundError`

**Soluciones**:
```bash
# Ver dependencias
mvn dependency:tree

# Buscar versiones conflictivas
mvn dependency:analyze

# Actualizar dependencias
mvn versions:use-latest-releases

# Limpiar e instalar
mvn clean install -U  # -U = force update
```

### 4. Puerto ya en uso

**Problema**: `Address already in use`


```bash
# macOS/Linux: Encontrar proceso en puerto 8080
lsof -i :8080

# Matar proceso
kill -9 <PID>

# O cambiar puerto
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=9090"
```

### 5. Tests lentos

**Problema**: Tests toman demasiado tiempo

**Soluciones**:
```bash
# Ejecutar en paralelo
mvn test -T1C  # 1 test por core

# Saltar tests E2E
mvn test -Dtest=**/*Test -Dexclude=**/*E2ETest

# Solo unitarios (más rápido)
mvn test -Dtest=**/*Service*Test

# Profiling
mvn test -Dorg.slf4j.simpleLogger.defaultLogLevel=debug

# Verificar tests lentos
mvn test | grep "took"
```

### 7. H2 no persiste datos

**Problema**: Datos en H2 desaparecen después del test

**Soluciones**: H2 en memoria es NORMAL:
```java
@SpringBootTest
class MyTest {
    // H2 pierde datos entre tests (es en memoria)
    // Usa @Sql para inicializar
}

// Inicializar datos antes de test
@Sql("/data.sql")
@Test
void testWithData() {
    // Datos cargados de data.sql
}
```

### 8. Mockito no funciona

**Problema**: `NullPointerException` en test con mocks

**Soluciones**:
```java
// Verificar que uso @ExtendWith
@ExtendWith(MockitoExtension.class)
class MyTest {
    @Mock
    private Dependency dep;
    
    // Verificar que tengo @InjectMocks
    @InjectMocks
    private Service service;  // Los mocks se inyectan aquí
}

// O usar open() en setUp
@BeforeEach
void setUp() {
    MockitoAnnotations.openMocks(this);
}
```

### 9. AssertJ no compila

**Problema**: `No static import AssertJ`

**Soluciones**:
```java
// Agregar import estático
import static org.assertj.core.api.Assertions.*;

// O usar siempre con el prefijo
Assertions.assertThat(value).isNotNull();
```

### 10. RestAssured error en E2E

**Problema**: `Connection refused` o `Failed to connect`

**Soluciones**:
```java
// Verificar que puerto está configurado
@LocalServerPort
private int port;

@BeforeEach
void setUp() {
    RestAssured.baseURI = "http://localhost:" + port;
    // Importante! Sin esto no funciona
}

// Verificar que aplicación está corriendo
// En logs debe ver "Started Application in X seconds"

// Si aún falla, debuggear
given().log().all()  // Loguea request
    .when()
    .get("/api/products")
    .then().log().all();  // Loguea response
```

## Configuración de Base de Datos

### H2 (Desarrollo, Tests de Integración y E2E)
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driver-class-name=org.h2.Driver
spring.h2.console.enabled=true
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
```

**Acceder H2 Console**:
```
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:ecommercedb
Username: sa
Password: (vacío)
```


## Verificar Instalación Correcta

### Checklist
```bash
# 1. Java 21+
java -version
# Output: openjdk version "21.x.x"

# 2. Maven
mvn -v
# Output: Apache Maven X.X.X

# 3. Proyecto compilable
mvn clean compile

# 4. Tests corren
mvn test -Dtest=ProductServiceTest

# 5. Aplicación arranca
mvn spring-boot:run
# Esperar: "Started Application in X seconds"
```

## Optimizaciones de Performance

### Compilación más rápida
```bash
# Usar caché de Maven
export MAVEN_OPTS="-XX:+TieredCompilation -XX:TieredStopAtLevel=1"

# Compilación paralela
mvn clean install -T 1C
```

### Tests más rápidos
```bash

# Tests en paralelo
mvn test -T 1C

# Saltar tests innecesarios
mvn test -Dtest=**/*Service*Test
```

### Debugging más eficiente
```bash
# Logging selectivo
export JAVA_OPTS="-Dorg.slf4j.simpleLogger.defaultLogLevel=warn"

# Sin output de tests
mvn test -q
```

## CI/CD - Github Actions

### Workflow ejemplo
```yaml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
      - uses: actions/checkout@v3
      
      - name: Set up JDK 21
        uses: actions/setup-java@v3
        with:
          java-version: '21'
          distribution: 'temurin'
      
      - name: Run tests
        run: mvn clean test
      
      - name: Upload coverage
        uses: codecov/codecov-action@v3
```

## Recursos de Referencia

### Documentación Oficial
- [JUnit 5](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito](https://javadoc.io/doc/org.mockito/mockito-core/latest/)
- [AssertJ](https://assertj.github.io/assertj-core-features-highlight)
- [Spring Test](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)
- [RestAssured](https://rest-assured.io/)

### Tutoriales
- [Testing Spring Boot Applications](https://www.baeldung.com/spring-boot-testing)
- [Mockito Tutorial](https://www.baeldung.com/mockito-series)
- [Testcontainers Guide](https://www.testcontainers.org/quickstart/)

---

**Última actualización**: 2026-03-08

