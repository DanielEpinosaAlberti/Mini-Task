# Aprendizaje - Mini Tasks

Registro de cambios entre versiones, decisiones y responsabilidades de las capas.
Cada ciclo TDD anota el test que produjo el rojo, por que fallo y que cambio lo hizo pasar.

## Sesion 1 - TDD: primer test de la entidad Task (doc. 02-tdd-primer-test.md)

- **Rojo:** TaskTest.newTaskShouldNotBeDone (creado antes que la clase).
  Fallo en compilacion: cannot find symbol: class Task.
- **Verde:** clase domain.Task minima con constructor Task(String title) que fija
  done = false. El test comprueba tambien que el titulo se conserva (Comprar leche).
- **Decision de nombre:** el doc. de la sesion 2 de Battleship habla de completed/isCompleted(),
  pero el enunciado de Mini Tasks (README.md y seccion 10 del doc. de controladores) manda el campo
  done. Se usa done/isDone() en todo el proyecto.

## Sesion 2 - Controladores REST en memoria + GET por id (doc. 03-controladores-rest.md, seccion 10)

Reconocimiento del codigo previo (listado/creacion V1 y 201+Location de V2) con tests MVC:
- createsTask y listsTasks (V1): POST y GET /v1/tasks sobre la lista en memoria.
- createsTaskWith201AndLocation (V2): POST /v2/tasks responde 201 con cabecera Location.

Ciclo TDD de la capacidad nueva GET /v1/tasks/{id}:
- **Rojo:** getsCreatedTaskById creo la tarea con POST dentro del mismo test y pidio
  GET /v1/tasks/{id}; fallo con Status expected:<200> but was:<404> (la ruta no existia).
  missingTaskReturns404 pide 404 y cuerpo vacio para un id inexistente.
- **Verde:** metodo @GetMapping("/{id}") en TaskControllerV1 (y simetrico en V2) que busca
  en la lista en memoria: ResponseEntity.ok si existe, notFound().build() si no.
- **Nota:** en esta fase los datos viven en memoria (SimpleTask + List), sin servicio ni JPA;
  es la arquitectura basica previa a la sesion 3.

## Sesion 3 - Capa de servicios y DTOs: titulo sin espacios en los extremos (doc. 04-capa-servicios-dtos.md, seccion 8)

- **Rojo:** TaskServiceTest.createStripsTitleEdges, con el repositorio mockeado y save
  devolviendo su argumento. El servicio inicial guardaba dto.title() sin normalizar:
  expected: "Repasar Spring Boot" but was: "  Repasar Spring Boot  ".
- **Verde:** en TaskService.createTask se guarda dto.title().strip(). El caso
  createPreservesTitleWithoutEdges comprueba que un titulo ya limpio se conserva y que done=false.
- **Refactor de capas (sin cambiar rutas ni contratos):** los controladores V1/V2 dejan de
  guardar la lista en memoria y pasan a depender de TaskService; devuelven TaskResponseDTO
  (record) en vez de la entidad. La ausencia se modela con TaskNotFoundException de dominio
  (sin dependencia de HTTP) y cada controlador la traduce a 404 sin cuerpo.
  Se elimina SimpleTask: la entidad Task pasa a ser responsabilidad del repositorio.
  Responsabilidades: controlador = rutas/codigos/Location; servicio = casos de uso y mapeo a DTO;
  repositorio = acceso a datos.
- La estructura de repositorio usada por el servicio (save/findById/findAll/findByDone) se mantiene
  estable para poder sustituir la implementacion en memoria por Spring Data JPA en el slice final.
