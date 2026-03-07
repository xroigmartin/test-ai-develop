Feature: API REST de gestión de tareas

  Scenario: Crear una nueva tarea exitosamente
    Given el sistema está disponible
    When creo una tarea via API con título "Aprender TDD" y descripción "Ciclo rojo-verde-refactor"
    Then recibo el código de respuesta 201
    And la respuesta contiene el título "Aprender TDD"
    And la respuesta indica que la tarea está pendiente

  Scenario: Obtener todas las tareas
    Given existe una tarea registrada con título "Tarea en BD"
    When solicito la lista de tareas
    Then recibo el código de respuesta 200
    And la respuesta es un array JSON

  Scenario: Obtener una tarea por id
    Given existe una tarea registrada con título "Tarea concreta"
    When solicito la tarea por su identificador
    Then recibo el código de respuesta 200
    And la respuesta contiene el título "Tarea concreta"

  Scenario: Error 404 al obtener tarea inexistente
    When solicito una tarea con id aleatorio
    Then recibo el código de respuesta 404

  Scenario: Completar una tarea via PATCH
    Given existe una tarea registrada con título "Tarea a completar"
    When completo la tarea vía PATCH
    Then recibo el código de respuesta 200
    And la respuesta indica que la tarea está completada

  Scenario: Eliminar una tarea
    Given existe una tarea registrada con título "Tarea a eliminar"
    When elimino la tarea vía DELETE
    Then recibo el código de respuesta 204

  Scenario: Rechazar tarea con título vacío
    Given el sistema está disponible
    When intento crear una tarea con título vacío
    Then recibo el código de respuesta 400
    And la respuesta contiene errores de validación

  Scenario: Rechazar tarea con título demasiado largo
    Given el sistema está disponible
    When intento crear una tarea con título de 101 caracteres
    Then recibo el código de respuesta 400
    And la respuesta contiene errores de validación

  Scenario: Rechazar tarea con descripción demasiado larga
    Given el sistema está disponible
    When intento crear una tarea con descripción de 501 caracteres
    Then recibo el código de respuesta 400
    And la respuesta contiene errores de validación
