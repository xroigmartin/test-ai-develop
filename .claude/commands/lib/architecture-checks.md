# .claude/commands/lib/architecture-checks.md
## Verificaciones de arquitectura hexagonal y DDD

### 1. Spring en capas que no deben conocerlo
```bash
grep -r "import org.springframework" src/main/java/*/domain/ --include="*.java"
grep -r "import jakarta.persistence" src/main/java/*/domain/ --include="*.java"
grep -r "import org.springframework" src/main/java/*/application/ --include="*.java"
```
Severidad: Alta. El dominio y la aplicación no deben depender de frameworks.

### 2. Mappers con @Component en lugar de @UtilityClass
```bash
grep -r "@Component" src/main/java/*/infrastructure/*/mapper/ --include="*.java"
```
Severidad: Alta. Los mappers deben ser @UtilityClass con métodos estáticos.

### 3. Excepciones HTTP en capas de dominio o aplicación
```bash
grep -r "ResponseStatusException" src/main/java/*/domain/ --include="*.java"
grep -r "ResponseStatusException" src/main/java/*/application/ --include="*.java"
```
Severidad: Alta. Solo el GlobalExceptionHandler traduce a HTTP.

### 4. Lógica de negocio en controllers
```bash
grep -r "if\|for\|while" src/main/java/*/infrastructure/web/controller/ --include="*.java"
```
Severidad: Media. Los controllers solo delegan, no contienen lógica.

### 5. Acceso directo al repositorio JPA desde controllers
```bash
grep -r "Repository" src/main/java/*/infrastructure/web/controller/ --include="*.java"
```
Severidad: Alta. Los controllers solo conocen los ports de entrada.

## Evaluación del resultado
- Sin violaciones → ✅ Arquitectura correcta
- Solo severidad Media/Baja → ⚠️ Advertencias, continuar con cautela
- Alguna severidad Alta → ❌ Bloqueante, corregir antes de continuar