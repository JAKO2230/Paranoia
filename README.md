# PARANOIA

**6 niveles. 1 salida. Algo te persigue.**

Videojuego 2D de supervivencia, sigilo y resolución de acertijos desarrollado en **Java (Swing)** aplicando Programación Orientada a Objetos (POO) y el patrón arquitectónico **Modelo - Vista - Controlador (MVC)**.

---

## Información Académica

* **Institución:** Universidad Autónoma de Manizales (UAM)
* **Asignatura:** Técnicas de Programación – Proyecto Corte III
* **Docente:** Leonardo Montes
* **Integrantes:**
  * Jacobo Castañeda Alarcón
  * Sergio Andrés Naranjo Benavides

---

## Descripción del Juego

En **Paranoia**, el jugador asume el rol del **Humano**, quien debe recorrer **6 niveles** de laberintos oscuros para abrir el cofre de cada piso resolviendo un acertijo y escapar por la salida antes de perder sus **3 vidas** a manos del **Monstruo**.

El juego cuenta con dos modalidades:
1. **1 Jugador (vs. IA):** El Monstruo persigue automáticamente al Humano calculando la ruta más corta en tiempo real.
2. **2 Jugadores (Local):** Un jugador controla al Humano y otro controla al Monstruo desde el mismo teclado.

### Mecánicas Principales
* **Sistema de 3 Vidas:** Si el Monstruo alcanza al Humano, este pierde 1 vida, descuenta 100 puntos y reaparece en el inicio del nivel con un breve parpadeo de invulnerabilidad.
* **Puntaje Dinámico y Ranking Top 3:** Se acumulan puntos por resolver acertijos (+150 pts), superar niveles (+300 pts), recoger ítems (+50 a +100 pts) y destruir muros (+25 pts por bloque). Al finalizar la partida, el récord se guarda en `ranking_paranoia.txt` y se ordena automáticamente para mostrar el **Top 3**.
* **Ítems Aleatorios y Power-Ups:** En cada nivel se generan automáticamente en casillas alcanzables:
  * **Corazón (`V`):** Recupera +1 vida (hasta un máximo de 3) y otorga +100 pts.
  * **Bomba (`B`):** Permite detonar una explosión 3x3 con `ESPACIO` para destruir muros internos del laberinto.
  * **Escudo (`E`):** Otorga inmunidad visual y funcional frente al Monstruo durante 4 segundos.

---

## Controles

| Acción | Jugador 1 (Humano) | Jugador 2 (Monstruo) |
| :--- | :---: | :---: |
| **Mover Arriba** | `W` | `↑` |
| **Mover Abajo** | `S` | `↓` |
| **Mover Izquierda** | `A` | `←` |
| **Mover Derecha** | `D` | `→` |
| **Detonar Bomba** | `ESPACIO` | — |
| **Volver al Menú** | `ESC` | `ESC` |

---

## Arquitectura del Proyecto (MVC)

El código fuente está organizado en paquetes dentro de `JuegoTecnicas/src/`:

* **`Model/` (Lógica y Reglas):**
  * `Entidad`: Clase padre abstracta con posición y dirección (Herencia y Polimorfismo).
  * `Humano` y `Monstruo`: Heredan de `Entidad`; gestionan vidas, invulnerabilidad, escudo e inventario de bombas.
  * `Juego`: Controla el estado de la partida, colisiones, puntaje e inteligencia artificial de persecución.
  * `Laberinto`: Representa el mapa matricial e incluye validación **recursiva** de caminos alcanzables.
  * `Cofre` y `Puzzle`: Gestionan los acertijos de opción múltiple de cada nivel.
  * `RegistroPuntaje`: Modela los datos guardados de cada partida.
* **`View/` (Interfaz Gráfica):**
  * `VentanaPrincipal`, `PanelMenu`, `PanelJuego`, `DialogoPuzzle`, `DialogoNombre` y `DialogoMensaje`.
* **`Controller/` (Eventos y Concurrencia):**
  * `Main`: Punto de entrada de la aplicación.
  * `JuegoController`: Coordina el ciclo de juego, el cronómetro y los hilos (`Thread`) de renderizado e IA.
  * `TecladoListener`: Captura los eventos de teclado.
  * `GestorAudio` y `ReproductorAudio`: Reproducción concurrente en hilos de música en bucle y efectos de sonido.
* **`util/` (Utilidades y Persistencia):**
  * `CargadorNivel`: Lee los 6 niveles desde `Resources/levels/` y distribuye ítems aleatorios alcanzables.
  * `GestorRanking`: Persistencia en archivo plano y algoritmo de **Ordenamiento Burbuja** para calcular el Top 3.
  * `AnimacionEntidad` y `Recursos`: Carga de sprites, fuentes e imágenes.

---

## Requisitos y Ejecución

* **Java JDK 17** o superior.
* Abrir la carpeta `JuegoTecnicas` en **IntelliJ IDEA** (o NetBeans), verificar que la carpeta `Resources` esté marcada como directorio de recursos y ejecutar la clase `Controller.Main`.
