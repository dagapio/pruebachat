# Pruebachat

Juego multijugador en tiempo real en el que dos jugadores deben saltar obstáculos
para mantenerse con vida el mayor tiempo posible. El servidor sincroniza el
estado para que cada jugador pueda conectarse desde cualquier dispositivo con un
navegador moderno.

## Requisitos

- [Node.js](https://nodejs.org/) 18 o superior
- Acceso a Internet para instalar las dependencias indicadas en `package.json`

## Instalación

```bash
npm install
```

## Cómo ejecutar el servidor

```bash
npm start
```

Esto levanta un servidor HTTP/WebSocket en `http://localhost:3000`. Si deseas
jugar desde otro dispositivo en la misma red, asegúrate de exponer el puerto
3000 (por ejemplo, usando la IP local de tu equipo anfitrión).

## Cómo jugar

1. Abre `http://<IP-del-servidor>:3000` en el navegador de cada jugador.
2. El servidor asignará automáticamente los roles disponibles:
   - Jugador 1 salta con **W** o **Barra espaciadora**.
   - Jugador 2 salta con **Flecha ↑** o **Numpad 8**.
   - Conexiones adicionales entran como espectadores hasta que quede un lugar
     libre.
3. Evita chocar con los obstáculos rojos. A medida que avanzas la velocidad
   aumenta y la puntuación se sincroniza en tiempo real.
4. Cuando ambos jugadores chocan, cualquiera de ellos puede reiniciar la partida
   con el botón **Volver a jugar**.

## Tecnologías

- HTML5 Canvas para el renderizado 2D.
- JavaScript para la interfaz y la comunicación en tiempo real.
- Node.js, Express y WebSockets (`ws`) para el servidor multijugador.
