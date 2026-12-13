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
