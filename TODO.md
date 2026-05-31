# TODO — Implementación notacredito-service

## Pasos para completar

1. [x] Agregar `notacredito-service` (y `exam-notacredito-integration-tests`) al `pom.xml` raíz.
2. [x] Agregar ruta `/api/notas-credito/**` al `api-gateway` (`application.yml`).
3. [x] Crear estructura del módulo `notacredito-service`.
   - [x] `pom.xml`
   - [x] `application.yml` (puerto 8087, H2, Eureka, JWT)
   - [x] `logback-spring.xml`
   - [x] `NotaCreditoServiceApplication.java`
   - [x] `config/SecurityConfig.java`
   - [x] `model/NotaCredito.java` (entidad JPA + validaciones)
   - [x] `repository/NotaCreditoRepository.java`
   - [x] `service/NotaCreditoService.java`
   - [x] `controller/NotaCreditoController.java`
4. [ ] Compilar y levantar servicios para probar tests.
5. [ ] Ejecutar `mvn -pl exam-notacredito-integration-tests verify`.

