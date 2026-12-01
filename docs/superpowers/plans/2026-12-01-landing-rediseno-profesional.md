# Rediseño profesional de la portada pública — Implementation Plan

**Goal:** convertir la landing actual en una portada profesional con **header**, **logotipo centrado** y **footer**, conservando identidad (rojo `#E11D48` / oscuro `#0F172A`), el CTA a `/login` y el dashboard tras el login.

**Architecture:** cambio de **una sola plantilla** (`landing.html`). No se toca Java, ni `SecurityConfig`, ni `login.html`, ni `index.html`, ni `fragments/layout.html`. Estilos nuevos con alcance `lp-*` dentro de la propia plantilla para no alterar otras pantallas.

**Tech Stack:** Java 21 · Spring Boot 3.5.16 · Thymeleaf + Bootstrap 5 · Inter (ya cargada en `fragments/layout :: head`).

**Spec:** petición del usuario 2026-12-01 — «más profesional, con header, footer y el logotipo centrado, como el mejor diseñador de portadas».

## Global Constraints

- Contrato existente `LandingPublicaTest` debe seguir pasando: literal `RestoBar POS`, literal `Iniciar sesión`, literal `/login`, ausencia de `Resumen del día`.
- La verificación HTTP añade: sin `<form`, sin `name="username"`, sin `Usuarios demo`, sin `href="/login"` duplicado dentro de un formulario.
- Sin `<script>` nuevo, sin dependencias nuevas, sin imágenes nuevas, sin datos del modelo.
- Accesibilidad: `aria-hidden` en iconos decorativos, foco visible, objetivos táctiles ≥44 px, `prefers-reduced-motion`, responsive 375/768/1024/1440.

## Diseño acordado

- **Header** (`lp-header`): barra superior con borde inferior sutil y fondo semitransparente; a la izquierda el logotipo pequeño + texto literal `RestoBar POS`; a la derecha chip de estado y CTA «Iniciar sesión» → `/login`.
- **Hero** (`lp-hero`): centrado; insignia superior, logotipo grande centrado (`lp-logo`) con halo, `h1` con jerarquía, subtítulo y CTA principal centrado.
- **Features** (`lp-features`): tres tarjetas (Mesas y sala / Órdenes y cobros / Cocina y barra) con icono SVG/Bootstrap y descripción corta; rejilla 1 col en móvil, 3 en escritorio.
- **Footer** (`lp-footer`): borde superior, `© 2026 RestoBar POS`, `Uso interno · Acceso restringido` y enlace secundario a `/login`.

## Tasks

### Task 1: Rediseñar `landing.html` y ampliar el contrato

- [ ] **Step 1 (rojo):** ampliar `LandingPublicaTest.anonimo_veLanding` con `containsString("lp-header")`, `containsString("lp-logo")`, `containsString("lp-footer")`. Ejecutar `$env:JAVA_HOME='C:\Program Files\Java\jdk-26.0.2'; .\mvnw.cmd -B test -Dtest=LandingPublicaTest` → FAIL esperado.
- [ ] **Step 2 (verde):** reescribir `src/main/resources/templates/landing.html` con header/hero/features/footer y estilos con prefijo `lp-`, respetando el contrato y las constraint de arriba. Ejecutar el mismo test → PASS (2 tests).
- [ ] **Step 3:** `$env:JAVA_HOME='C:\Program Files\Java\jdk-26.0.2'; .\mvnw.cmd -B clean verify` → BUILD SUCCESS, `Tests run: 45`, 0 fallos.
- [ ] **Step 4:** verificación HTTP real local + pública (anónimo `/` con header/footer/logo, `/login` intacto, login → dashboard).
- [ ] **Step 5:** gate SecOps (plantilla pública) con evidencia cifrada.
- [ ] **Step 6:** commit/push/deploy **solo con autorización explícita**.
