Feature: Gestión de tareas personales (Todo App)

  Como usuario final de la aplicación
  Quiero poder crear, consultar, actualizar, completar y eliminar mis tareas
  Para organizar y hacer seguimiento de mis pendientes diarios

  Background:
    Given que la aplicación está disponible
    And que existe al menos una tarea creada con los campos:
      | Campo       | Tipo      | Notas                  |
      | id          | Long      | Autogenerado           |
      | title       | String    | Obligatorio, máx 100   |
      | description | String    | Opcional, máx 500      |
      | completed   | Boolean   | Default false          |
      | createdAt   | Timestamp | Gestionado por sistema |
      | updatedAt   | Timestamp | Gestionado por sistema |

  # ─── CREAR ───────────────────────────────────────────────

  Scenario: Crear una tarea válida
    Given un payload con title "Comprar leche" y description "Sin lactosa"
    When el usuario crea la tarea
    Then la tarea se guarda correctamente y se devuelve con su id asignado

  Scenario: Intentar crear una tarea sin título
    Given un payload sin el campo title
    When el usuario intenta crear la tarea
    Then se devuelve un error indicando que el título es obligatorio

  Scenario: Intentar crear una tarea con título demasiado largo
    Given un payload con un title de más de 100 caracteres
    When el usuario intenta crear la tarea
    Then se devuelve un error indicando que el título supera el límite permitido

  Scenario: Intentar crear una tarea con descripción demasiado larga
    Given un payload con una description de más de 500 caracteres
    When el usuario intenta crear la tarea
    Then se devuelve un error indicando que la descripción supera el límite permitido

  # ─── CONSULTAR ───────────────────────────────────────────

  Scenario: Consultar todas las tareas con paginación
    Given que existen tareas en el sistema
    When el usuario solicita la lista de tareas con page=0 y size=10
    Then se devuelven hasta 10 tareas junto con los metadatos de paginación

  Scenario: Filtrar tareas por estado
    Given que existen tareas completadas y pendientes
    When el usuario filtra por completed=true
    Then solo se devuelven las tareas completadas
    When el usuario filtra por completed=false
    Then solo se devuelven las tareas pendientes

  Scenario: Consultar una tarea existente por ID
    Given que existe una tarea con id "1"
    When el usuario consulta la tarea con id "1"
    Then se devuelve la tarea con todos sus campos

  Scenario: Consultar una tarea que no existe
    Given que no existe ninguna tarea con id "99"
    When el usuario consulta la tarea con id "99"
    Then se devuelve un error indicando que la tarea no fue encontrada

  # ─── ACTUALIZAR ──────────────────────────────────────────

  Scenario: Actualizar una tarea existente
    Given que existe una tarea con id "1"
    When el usuario actualiza el título a "Comprar pan"
    Then la tarea refleja los nuevos datos correctamente

  Scenario: Marcar una tarea como completada
    Given que existe una tarea con id "1" y completed = false
    When el usuario marca la tarea con id "1" como completada
    Then la tarea queda con completed = true

  # ─── ELIMINAR ────────────────────────────────────────────

  Scenario: Eliminar una tarea existente
    Given que existe una tarea con id "1"
    When el usuario elimina la tarea con id "1"
    Then la tarea ya no existe en el sistema
    And consultar la tarea con id "1" devuelve un error de no encontrada