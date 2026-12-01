# Landing pública antes del login — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** mostrar una portada con la identidad visual del login antes de iniciar sesión, con un botón superior «Iniciar sesión» que lleva a `/login`, sin cambiar el dashboard posterior al login.

**Architecture:** una sola ruta `/` sirve dos vistas: para anónimos devuelve `landing` sin consultar BD; para usuarios autenticados ejecuta el `DashboardController` actual y devuelve `index`. `SecurityConfig` permite `/` y mantiene el resto de reglas. `/login` queda intacto.

**Tech Stack:** Java 21 · Spring Boot 3.5.16 · Spring MVC + Thymeleaf · Spring Security · JUnit 5 + MockMvc + AssertJ · H2 en tests.

**Spec:** diseño acordado en conversación el 2026-12-01 (landing pública, botón → `/login`, mismo aspecto que el login sin la tarjeta de acceso).

## Global Constraints

- No tocar `login.html`, `index.html`, `SecurityConfig` más que para añadir `/` a `permitAll`.
- No crear capa `service`, ni dependencias nuevas, ni cambiar `pom.xml`, ni configuración de perfiles.
- No borrar ni modificar datos en Render/Supabase ni en la BD local.
- La landing no debe consultar repositorios ni mostrar KPIs.
- El texto del encabezado de la portada debe ser exactamente `RestoBar POS`, igual que en el login.
- El botón debe apuntar a `/login` (`th:href="@{/login}"`).
- Sin secretos en plantillas ni logs.

## Review Focus

- Anónimo que visita `/`: debe ver la portada, no un redirect a `/login` ni un 403. Test: `GET /` sin usuario → 200 y contenido de la landing.
- Usuario autenticado que visita `/`: debe seguir viendo el dashboard con «Resumen del día». Test: `GET /` con `user("admin").roles("ADMIN")` → 200 y contenido del dashboard.
- El botón de la portada: debe llevar a `/login`, no abrir un formulario duplicado. Test: aserción de `th:href`/HTML con `/login`.
- La portada no debe filtrar datos de negocio: sin KPIs, sin mesas, sin tickets. Test: ausencia de «Resumen del día» en la respuesta anónima.
- CSRF y roles del resto de endpoints: no deben cambiar. Test: `clean verify` completo y smoke de pantallas.

---

### Task 1: Portada pública en `/` con botón a `/login`

**Files:**
- Modify: `src/main/java/com/restobar/pos/controller/DashboardController.java` (método `index`, líneas 47-83)
- Modify: `src/main/java/com/restobar/pos/config/SecurityConfig.java` (lista `permitAll`, líneas 38-40)
- Create: `src/main/resources/templates/landing.html`
- Test: `src/test/java/com/restobar/pos/harness/LandingPublicaTest.java`

**Interfaces:**
- Consumes: `DashboardController.index(Model)` existente y la regla `anyRequest().authenticated()` actual.
- Produces: `GET /` anónimo → vista `landing`; `GET /` autenticado → vista `index` sin cambios; `/login` intacto.

- [ ] **Step 1: escribir el test que falla**

`LandingPublicaTest.java` con `@SpringBootTest` + `@AutoConfigureMockMvc` (sin `@WithMockUser` a nivel de clase):
  - `anonimo_veLanding`: `mockMvc.perform(get("/"))` → `status().isOk()`, `content().string(containsString("RestoBar POS"))`, `containsString("Iniciar sesión")`, `containsString("/login")`, y `not(containsString("Resumen del día"))`.
  - `autenticado_veDashboard`: `mockMvc.perform(get("/").with(user("admin").roles("ADMIN")))` → 200 y `containsString("Resumen del día")`.

- [ ] **Step 2: ejecutar el test y confirmar que falla**

Run: `$env:JAVA_HOME='C:\Program Files\Java\jdk-26.0.2'; .\mvnw.cmd -B test -Dtest=LandingPublicaTest`
Expected: FAIL (el anónimo recibe redirect a `/login`; no hay texto de landing).

- [ ] **Step 3: implementar el cambio mínimo**

En `DashboardController.index`, añadir parámetro `Authentication authentication` y, si `authentication == null`, devolver `"landing"` **antes** de cualquier consulta a repositorios. En `SecurityConfig`, añadir `"/"` a la lista de `requestMatchers(...).permitAll()`. Crear `landing.html` con: `head` de `fragments/layout :: head('Inicio')`; `body class="login-bg d-flex flex-column min-vh-100"`; cabecera superior con el texto `RestoBar POS` y un `<a class="btn login-btn" th:href="@{/login}">Iniciar sesión</a>`; cuerpo centrado reutilizando el SVG del logo y las tres `login-feature` de `login.html` (Mesas y sala / Órdenes y cobros / Cocina y caja) y el pie «Uso interno · Acceso restringido». Sin `<form>`, sin tarjeta de acceso, sin sidebar, sin KPIs.

- [ ] **Step 4: ejecutar el test y confirmar que pasa**

Run: `$env:JAVA_HOME='C:\Program Files\Java\jdk-26.0.2'; .\mvnw.cmd -B test -Dtest=LandingPublicaTest`
Expected: PASS (2 tests, 0 failures).

- [ ] **Step 5: verificación completa**

Run: `$env:JAVA_HOME='C:\Program Files\Java\jdk-26.0.2'; .\mvnw.cmd -B clean verify`
Expected: `BUILD SUCCESS`, `Tests run: 45`, 0 failures/errors.

- [ ] **Step 6: smoke HTTP local y público**

Local (8081) y Render: `GET /` sin sesión → 200 con «RestoBar POS» y enlace `/login`; `GET /login` → 200; login `admin` → redirect a `/`; `GET /` con sesión → dashboard con «Resumen del día»; 0 respuestas 500.

No hacer commit ni push hasta que el Tech Lead lo autorice.
