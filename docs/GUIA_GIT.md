# Guía de trabajo con Git

Esta guía propone una forma de organizar el trabajo en cambios pequeños y revisables. Ajusta ramas y responsabilidades a las reglas de tu curso o equipo.

## Antes de empezar

- Mantén `main` en un estado que compile y sea demostrable.
- No subas contraseñas reales. Usa las variables de entorno `LUZ_DB_URL`, `LUZ_DB_USER` y `LUZ_DB_PASS` para la conexión local.
- Revisa `.gitignore` antes de agregar archivos del IDE, compilados o configuraciones locales.

## Ramas sugeridas

- `main`: versión estable.
- `feature/modelo`: entidades, estados y validaciones.
- `feature/vista`: pantallas JavaFX y estilos.
- `feature/persistencia`: esquema, conexión, DAO y repositorio.

## Ejemplos de commits

Usa mensajes concretos que describan el cambio. Por ejemplo:

1. `chore: crear estructura Maven y JavaFX`
2. `feat: agregar estados y entidades del modelo`
3. `feat: validar organizadores y solicitudes`
4. `feat: definir esquema MySQL y modelo entidad-relación`
5. `feat: agregar conexión JDBC y contratos DAO`
6. `feat: implementar persistencia de organizadores`
7. `feat: guardar reservas y subtipos en una transacción`
8. `feat: agregar formulario de solicitudes`
9. `feat: mostrar y filtrar solicitudes`
10. `feat: administrar organizadores desde la vista`
11. `style: resaltar estados de las solicitudes`
12. `docs: documentar instalación y arquitectura`

Antes de cada commit, revisa `git status` y `git diff`; registra solo los archivos que pertenecen a ese cambio.
