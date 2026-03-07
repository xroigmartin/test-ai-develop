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
