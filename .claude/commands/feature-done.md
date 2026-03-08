# .claude/commands/feature-done.md
---
allowed-tools: Read, Glob, Grep, Bash
---
Cierra la feature actual siguiendo el workflow del equipo. 
Nombre de la feature: $ARGUMENTS

## Paso 1 — Verificar que los tests pasan
```bash
mvn test -q
```
Si fallan tests, PARA aquí e informa. No continuar hasta que estén en verde.

## Paso 2 — Verificar cobertura
```bash
mvn verify jacoco:report -q
```
Si la cobertura global está por debajo del 85%, ejecuta /coverage-check 
antes de continuar.

## Paso 3 — Revisión de arquitectura
Ejecuta una verificación rápida de las reglas críticas:
- Sin imports de Spring en el dominio
- Mappers con @UtilityClass
- Excepciones en su capa correcta

Si hay violaciones críticas, PARA e informa antes de continuar.

## Paso 4 — Commit
```bash
git add .
git status
```
Genera un mensaje de commit siguiendo Conventional Commits:
- feat: para nueva funcionalidad
- fix: para correcciones
- test: para tests
- refactor: para refactorizaciones
- docs: para documentación

Formato: `tipo(scope): descripción en español`
Ejemplo: `feat(todo): añadir caso de uso de completar tarea con validación de estado`
```bash
git commit -m "[mensaje generado]"
```

## Paso 5 — Resumen
Muestra un resumen de lo realizado:
- Tests ejecutados y resultado
- Cobertura final
- Ficheros modificados
- Mensaje de commit aplicado