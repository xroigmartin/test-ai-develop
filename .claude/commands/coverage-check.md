# .claude/commands/coverage-check.md
---
allowed-tools: Read, Glob, Grep, Bash
model: haiku
---
Analiza la cobertura de tests del proyecto y genera los tests faltantes.

## Paso 1 — Ejecutar cobertura actual
```bash
mvn verify jacoco:report -q
```

## Paso 2 — Analizar el informe
Lee el informe en `target/site/jacoco/index.html` o el XML en 
`target/site/jacoco/jacoco.xml` e identifica:
- Cobertura global actual vs mínimo requerido (85%)
- Clases con cobertura por debajo del 85%
- Clases con 0% de cobertura (crítico)

Prioridad de análisis:
1. Clases de excepción (dominio, aplicación, infraestructura) — suelen tener 0%
2. Casos de uso y servicios de dominio
3. Mappers
4. Controllers

## Paso 3 — Generar tests faltantes
Para cada clase con cobertura insuficiente, genera tests siguiendo estas reglas:
- Tests unitarios con JUnit 5 + Mockito para dominio y aplicación
- Tests de integración con Testcontainers para infraestructura y web
- Tests de excepciones verificando mensaje, errorCode y causa
- Nomenclatura: should_[resultado]_when_[condicion]
- BDD con Gherkin para casos de uso nuevos

## Paso 4 — Verificar mejora
```bash
mvn verify jacoco:report -q
```
Confirma que la cobertura global supera el 85% y ninguna clase 
queda por debajo de ese umbral.

## Formato del informe previo
| Clase | Cobertura actual | Tests generados | Cobertura esperada |
|-------|-----------------|-----------------|-------------------|
| TodoNotFoundException | 0% | 2 | 100% |