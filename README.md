# Endless Runner en Java

Implementación en Java de un juego multijugador donde dos jugadores deben saltar
obstáculos el mayor tiempo posible. Un servidor autoritativo mantiene la
simulación y envía el estado a los clientes conectados. Cada cliente cuenta con
una interfaz gráfica en Swing que muestra la carrera en tiempo real.

## Requisitos

- JDK 17 o superior instalado y disponible en el `PATH`.
- Conectividad de red entre los dispositivos que ejecutarán el servidor y los
  clientes.

## Compilación

Desde la raíz del repositorio:

```bash
javac -d out $(find src -name "*.java")
```

Este comando compila tanto el servidor como el cliente dentro del directorio
`out`.

## Ejecución del servidor

```bash
java -cp out com.example.runner.GameServer [puerto]
```

- `puerto` es opcional (por defecto 7777).
- El servidor acepta hasta dos jugadores activos; conexiones adicionales entran
  como espectadores hasta que haya un lugar disponible.

## Ejecución del cliente

En cada dispositivo que vaya a jugar o ver la partida:

```bash
java -cp out com.example.runner.GameClient <host> <puerto>
```

- `<host>` debe apuntar a la dirección IP o nombre del servidor.
- `<puerto>` debe coincidir con el puerto usado por el servidor.

## Controles

- Jugador 1: tecla **W** para saltar.
- Jugador 2: tecla **Flecha arriba** para saltar.
- Cualquier jugador puede presionar **R** para solicitar un reinicio de la
  partida después de una colisión.

## Estado del juego

- El marcador muestra el tiempo de supervivencia de cada jugador en segundos y
  el total de victorias acumuladas mientras dure la sesión del servidor.
- Los obstáculos se sincronizan por el servidor para garantizar que todos los
  clientes vean la misma carrera.
