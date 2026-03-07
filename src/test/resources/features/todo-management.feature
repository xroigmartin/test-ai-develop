Feature: Gestión de tareas

  Scenario: Crear una nueva tarea con estado pendiente
    Given el sistema está disponible
    When creo una tarea con título "Aprender hexagonal" y descripción "Practicar arquitectura"
    Then la tarea se persiste con estado pendiente
    And la tarea tiene fecha de creación

  Scenario: Completar una tarea existente
    Given existe una tarea con título "Revisar PR"
    When completo la tarea
    Then la tarea queda marcada como completada
