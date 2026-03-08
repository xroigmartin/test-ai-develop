# .claude/commands/architecture-review.md
---
allowed-tools: Read, Glob, Grep, Bash
model: sonnet
---
Ejecuta una revisión completa de arquitectura sobre: $ARGUMENTS
Si no se especifica ruta, analiza todo el proyecto.

Lee y ejecuta todas las verificaciones definidas en
.claude/commands/lib/architecture-checks.md

Para cada violación encontrada muestra:
- Fichero y línea
- Regla incumplida
- Severidad: Alta / Media / Baja
- Cómo corregirlo

Al final muestra el resumen:
✅ Arquitectura correcta / ⚠️ Mejoras recomendadas / ❌ Violaciones críticas