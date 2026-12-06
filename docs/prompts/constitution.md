Crea la constitución del proyecto "GymChat", un sistema de mensajería en tiempo real para un gimnasio (socios, entrenadores, recepción y administración). La constitución debe definir principios NO NEGOCIABLES, verificables y con su justificación (rationale). Incluye versionado semántico de la constitución (inicia en 1.0.0), fecha de ratificación y una sección de gobernanza.

Contexto del producto
Chat 1:1 (socio ↔ entrenador, socio ↔ recepción) y chats grupales (clases, retos, avisos del gym).
Mensajes en tiempo real, historial persistente, estado de lectura, presencia (online/offline).
Roles: MEMBER, TRAINER, STAFF, ADMIN. Moderación y anuncios solo para STAFF/ADMIN.
Principio I: API-First (NO NEGOCIABLE)
Todo contrato se diseña ANTES del código: OpenAPI 3.1 para REST y AsyncAPI 3.0 para WebSocket/STOMP, ubicados en el módulo Maven gymchat-contracts (src/main/resources/api).
Las interfaces y DTOs se generan en la fase generate-sources con openapi-generator-maven-plugin (interfaceOnly=true, useJakartaEe=true, useBeanValidation=true). El código generado vive en target/generated-sources, nunca se versiona ni se edita a mano.
Ningún endpoint existe si no está en el contrato. Cambios incompatibles exigen nueva versión de la API (/api/v1, /api/v2) y nota de migración.
Errores estandarizados con RFC 9457 (Problem Details).
El contrato se valida con Spectral en CI antes de mvn verify.
Principio II: Test-First / TDD (NO NEGOCIABLE)
Ciclo Red → Green → Refactor obligatorio: los tests se escriben, se revisan y DEBEN fallar antes de la implementación.
Orden de tests: 1) contrato, 2) integración, 3) dominio/unitarios, 4) implementación.
Separación en Maven:
maven-surefire-plugin: tests unitarios (*Test.java) en la fase test.
maven-failsafe-plugin: tests de integración y contrato (*IT.java) en integration-test/verify, con Testcontainers y PostgreSQL 16 real (prohibido H2).
Herramientas: JUnit Jupiter, AssertJ, Mockito, Testcontainers, ArchUnit, pruebas de contrato contra el OpenAPI.
Cobertura con jacoco-maven-plugin (goal check falla el build): ≥ 90% en gymchat-domain y gymchat-application, ≥ 80% global con reporte agregado (report-aggregate).
Mutation testing con pitest-maven en gymchat-domain (umbral ≥ 75%), perfil -Pmutation.
Un PR sin evidencia de tests que fallen primero (historial de commits) se rechaza.
Principio III: Arquitectura Hexagonal con módulos Maven (NO NEGOCIABLE)

Proyecto multi-módulo; las dependencias solo apuntan hacia el dominio:

gymchat-parent (pom, packaging=pom)
├── gymchat-contracts                 → OpenAPI/AsyncAPI + código generado
├── gymchat-domain                    → Java puro: entidades, value objects, agregados
│                                       (Conversation, Message, Participant), eventos de dominio
├── gymchat-application               → casos de uso, puertos in/out  (depende de: domain)
├── gymchat-adapter-in-rest           → controllers REST (depende de: application, contracts)
├── gymchat-adapter-in-websocket      → handlers STOMP (depende de: application, contracts)
├── gymchat-adapter-out-persistence   → Spring Data JPA + Flyway (depende de: application)
├── gymchat-adapter-out-notification  → push/email (depende de: application)
└── gymchat-bootstrap                 → @SpringBootApplication, config y wiring; único módulo
                                        con spring-boot-maven-plugin y artefacto ejecutable
gymchat-domain y gymchat-application NO dependen de Spring, JPA ni Jackson. Se garantiza con maven-enforcer-plugin (regla bannedDependencies sobre org.springframework*, jakarta.persistence*, com.fasterxml.jackson*).
Ningún adaptador depende de otro adaptador.
Las entidades JPA son distintas de las de dominio; se mapean con MapStruct (annotation processor configurado en maven-compiler-plugin).
ArchUnit valida las reglas de capas y nombres en cada build.
Principio IV: Stack tecnológico y gestión con Maven
Java 25 (LTS): maven.compiler.release=25; usar records, sealed interfaces, pattern matching y virtual threads.
Spring Boot 4.x (Spring Framework 7): Web MVC, WebSocket/STOMP, Security, Data JPA, Validation, Actuator.
PostgreSQL 16; migraciones exclusivamente con Flyway (prohibido ddl-auto=update).
Maven Wrapper (mvnw) obligatorio y versionado; nadie depende del Maven instalado localmente.
POM padre:
Importa el BOM spring-boot-dependencies en <dependencyManagement>.
Todas las versiones se centralizan en <properties>, <dependencyManagement> y <pluginManagement>; los módulos hijos no declaran versiones.
maven-enforcer-plugin: requireJavaVersion [25,), requireMavenVersion [3.9,), dependencyConvergence, banDuplicatePomDependencyVersions, requireReleaseDeps en releases.
Estilo con spotless-maven-plugin (formato) y maven-checkstyle-plugin; las violaciones rompen el build.
Comando único de calidad: ./mvnw clean verify (compila, genera desde contratos, ejecuta unitarios, integración, ArchUnit, JaCoCo y estilo).
Perfiles Maven: -Pmutation (PIT), -Psecurity (OWASP Dependency-Check), -Pdocker.
Cualquier nueva dependencia o plugin requiere justificación escrita en el plan.
Principio V: Contenerización con Docker
Dockerfile multi-stage:
Etapa build con JDK 25: copia mvnw, .mvn/ y los pom.xml primero y ejecuta ./mvnw -B dependency:go-offline para cachear dependencias; luego compila con ./mvnw -B -DskipTests package -pl gymchat-bootstrap -am (los tests ya corrieron en CI con verify).
Etapa runtime con JRE 25 mínima, usuario no-root, healthcheck sobre Actuator y extracción en capas del jar de Spring Boot (-Djarmode=tools extract --layers).
Alternativa permitida: ./mvnw spring-boot:build-image (Buildpacks), sin mezclar ambos métodos.
docker compose levanta app + PostgreSQL 16 para desarrollo local con un solo comando.
Configuración por variables de entorno (12-Factor); cero secretos en el repositorio.
La misma imagen se promueve entre ambientes (dev → staging → prod).
Principio VI: Seguridad y privacidad
Autenticación OAuth2/OIDC con JWT; autorización por rol y por pertenencia a la conversación (un usuario solo lee conversaciones donde participa).
TLS obligatorio; WebSocket autenticado en el handshake.
Datos personales y de salud de los socios tratados conforme a la Ley 1581 de 2012 (Habeas Data, Colombia): consentimiento, derecho de supresión y minimización.
Validación de entrada, rate limiting por usuario y sanitización de mensajes.
dependency-check-maven (perfil -Psecurity) falla con CVSS ≥ 7; la imagen se escanea con Trivy.
Principio VII: Observabilidad y rendimiento
Logs estructurados en JSON con correlation-id; nunca registrar contenido de mensajes ni datos personales.
Métricas con Micrometer y trazas con OpenTelemetry; health checks vía Actuator.
Objetivos: entrega de mensajes p95 < 300 ms, 1.000 conexiones WebSocket concurrentes por instancia, historial paginado por cursor (nunca por offset).
Principio VIII: Simplicidad
YAGNI: monolito modular desplegado como un único artefacto (gymchat-bootstrap). No se agregan microservicios, brokers (Kafka/RabbitMQ), cachés ni módulos Maven nuevos sin una necesidad medida y documentada.
Toda complejidad adicional se justifica en la sección "Complexity Tracking" del plan.
Gobernanza
La constitución prevalece sobre cualquier otra práctica o documento.
Cada /speckit.plan incluye un "Constitution Check" que verifica los principios I–VIII.
Enmiendas: PR con justificación, impacto y plan de migración; versionado MAJOR.MINOR.PATCH.
Definición de Hecho: contrato validado, tests escritos primero y en verde, ./mvnw clean verify exitoso (ArchUnit, JaCoCo, Enforcer, Spotless y Checkstyle en verde), imagen Docker construida y documentación actualizada.