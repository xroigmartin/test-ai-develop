# ~/.claude/commands/architecture-review.md
---
allowed-tools: Read, Glob, Grep, Bash
---
Realiza una revisión completa de arquitectura hexagonal y DDD sobre: $ARGUMENTS

Si no se especifica ruta, analiza todo el proyecto.

## Qué verificar

### Reglas de dependencia hexagonal
- El dominio NO importa nada de org.springframework, jakarta.persistence, 
  ni ningún framework externo
- Los ports son interfaces definidas en el dominio
- La infraestructura depende del dominio, nunca al revés
- Los controllers NO acceden directamente al repositorio JPA

Busca violaciones con:
```bash
grep -r "import org.springframework" src/main/java/*/domain/ --include="*.java"
grep -r "import jakarta.persistence" src/main/java/*/domain/ --include="*.java"
```

### Tácticas DDD
- Los Value Objects son Records o clases inmutables sin setters
- Los Aggregate Roots tienen un ID tipado (Value Object), no Long ni String directo
- Los Domain Events son Records en domain/model/event/
- No hay lógica de negocio en controllers ni en mappers

### Mappers
- Los mappers usan @UtilityClass, no @Component
- No hay lógica de mapeo directamente en controllers o repositories

### Excepciones
- Las excepciones de dominio no importan Spring
- El GlobalExceptionHandler es el único punto de traducción a HTTP
- Cada capa tiene su propio paquete de excepciones

## Formato del informe
Para cada violación encontrada:
- **Fichero**: ruta completa
- **Línea**: número de línea
- **Violación**: descripción de la regla que incumple
- **Severidad**: Alta / Media / Baja
- **Sugerencia**: cómo corregirlo

Al final incluye un resumen con el número de violaciones por categoría 
y una valoración global: ✅ Arquitectura correcta / ⚠️ Mejoras recomendadas / 
❌ Violaciones críticas