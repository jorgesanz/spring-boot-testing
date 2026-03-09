# Spring Boot E-Commerce - Presentation Project

Aplicación e-commerce completa con ejemplos de tests unitarios, integración y end-to-end.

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
