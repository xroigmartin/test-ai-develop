# .claude/commands/feature-done.md
---
allowed-tools: Read, Glob, Grep, Bash
model: haiku
---
Cierra la feature actual. Nombre: $ARGUMENTS

## Paso 1 — Tests
```bash
mvn test -q
```
Si fallan, PARA e informa.

## Paso 2 — Cobertura
```bash
mvn verify jacoco:report -q
```
Si cobertura global < 85%, PARA e informa las clases afectadas.

## Paso 3 — Revisión de arquitectura
Lee y ejecuta todas las verificaciones de
.claude/commands/lib/architecture-checks.md

Si hay violaciones de severidad Alta: PARA e informa. No continuar.
Si hay violaciones de severidad Media/Baja: muestra advertencia y pregunta al usuario.

## Paso 4 — Commit
```bash
git add .
git status
```
Genera mensaje Conventional Commits en español y ejecuta el commit.

## Paso 5 — Resumen
- ✅/❌ Tests
- ✅/❌ Cobertura (porcentaje actual)
- ✅/⚠️/❌ Arquitectura
- ✅ Commit aplicado