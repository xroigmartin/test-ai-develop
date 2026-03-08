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

## Paso 5 — Actualizar CHANGELOG.md
Lee el git log desde el último tag o commit de feature para entender
los cambios realizados:
```bash
git log --oneline $(git describe --tags --abbrev=0 2>/dev/null || git rev-list --max-parents=0 HEAD)..HEAD
```

Actualiza CHANGELOG.md siguiendo el formato Keep a Changelog (https://keepachangelog.com):
- Si no existe CHANGELOG.md, créalo con la estructura base
- Añade una entrada en la sección [Unreleased] con los cambios de esta feature
- Categorías a usar: Added, Changed, Fixed, Removed, Security
- Descripción en español, orientada al usuario no al desarrollador

Ejemplo de entrada:
```markdown
## [Unreleased]
### Added
- Gestión completa de tareas con soporte para completar y filtrar por estado
```

## Paso 6 — Actualizar README.md
Lee el README.md actual y evalúa si necesita actualización basándote en:
- ¿Se han añadido nuevos endpoints? → Actualizar sección de API si existe
- ¿Han cambiado los requisitos o dependencias? → Actualizar sección de instalación
- ¿Hay nuevas funcionalidades relevantes para el usuario? → Actualizar descripción

Si no hay nada relevante que actualizar, indicarlo explícitamente.
No actualizar el README por actualizar — solo si aporta información útil.

## Paso 7 — Propuesta de commit message
Genera una propuesta de commit message siguiendo Conventional Commits
basándote en todos los cambios pendientes:
```bash
git diff --staged
git status
```

Muestra la propuesta en este formato exacto para que puedas copiarlo:

─────────────────────────────────────
PROPUESTA DE COMMIT:

git commit -m "tipo(scope): descripción corta en español

- detalle del cambio 1
- detalle del cambio 2
- detalle del cambio 3"
─────────────────────────────────────

No ejecutes el commit. El desarrollador lo revisará y ejecutará manualmente.

## Paso 8 — Resumen final
- ✅/❌ Tests
- ✅/❌ Cobertura (porcentaje actual)
- ✅/⚠️/❌ Arquitectura
- ✅ CHANGELOG.md actualizado
- ✅/➡️ README.md (actualizado / sin cambios necesarios)
- 📋 Commit message propuesto (pendiente de revisión manual)