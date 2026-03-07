# language: es
Feature: Gestión de tareas

  Scenario: Crear una nueva tarea exitosamente
    Given el sistema está disponible
    When creo una tarea con título "Aprender hexagonal" y descripción "Practicar arquitectura"
    Then la tarea se crea con estado pendiente
    And recibo un código de respuesta 201

  Scenario: Crear una tarea sin descripción
    Given el sistema está disponible
    When creo una tarea con título "Tarea sin descripción" y sin descripción
    Then la tarea se crea con estado pendiente
    And recibo un código de respuesta 201

  Scenario: Obtener una tarea por su identificador
    Given existe una tarea con título "Tarea existente"
    When solicito la tarea por su identificador
    Then recibo la tarea con título "Tarea existente"
    And recibo un código de respuesta 200

  Scenario: Obtener una tarea que no existe
    Given el sistema está disponible
    When solicito una tarea con un identificador inexistente
    Then recibo un código de respuesta 404

  Scenario: Listar todas las tareas
    Given existen 2 tareas creadas
    When solicito la lista de tareas
    Then recibo una lista con 2 tareas
    And recibo un código de respuesta 200

  Scenario: Actualizar una tarea existente
    Given existe una tarea con título "Título original"
    When actualizo la tarea con título "Título actualizado" y descripción "Nueva descripción"
    Then la tarea tiene el título "Título actualizado"
    And recibo un código de respuesta 200

  Scenario: Completar una tarea pendiente
    Given existe una tarea pendiente con título "Tarea a completar"
    When marco la tarea como completada
    Then la tarea tiene estado completado
    And recibo un código de respuesta 200

  Scenario: Completar una tarea ya completada
    Given existe una tarea ya completada
    When intento marcar la tarea como completada de nuevo
    Then recibo un código de respuesta 409

  Scenario: Eliminar una tarea existente
    Given existe una tarea con título "Tarea a eliminar"
    When elimino la tarea
    Then recibo un código de respuesta 204

  # Escenarios de validación
  Scenario: Crear una tarea con título vacío
    Given el sistema está disponible
    When creo una tarea con título vacío
    Then recibo un código de respuesta 400
    And recibo un error de validación en el campo "title"

  Scenario: Crear una tarea con título demasiado largo
    Given el sistema está disponible
    When creo una tarea con un título de 101 caracteres
    Then recibo un código de respuesta 400
    And recibo un error de validación en el campo "title"

  Scenario: Crear una tarea con descripción demasiado larga
    Given el sistema está disponible
    When creo una tarea con una descripción de 501 caracteres
    Then recibo un código de respuesta 400
    And recibo un error de validación en el campo "description"

  Scenario: Actualizar una tarea con título vacío
    Given existe una tarea con título "Tarea existente"
    When actualizo la tarea con título vacío
    Then recibo un código de respuesta 400
    And recibo un error de validación en el campo "title"

  # Escenarios de schema de base de datos
  Scenario: El schema de la tabla todos tiene todos los campos requeridos
    Given la base de datos está disponible
    Then la tabla todos existe con las columnas id, title, description, completed, created_at y updated_at

  Scenario: El schema aplica las constraints de integridad
    Given la base de datos está disponible
    Then no se puede insertar una tarea sin título
    And no se puede insertar una tarea con título de más de 100 caracteres
    And la descripción admite valores nulos
