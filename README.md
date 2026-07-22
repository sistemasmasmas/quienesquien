# ¿Quién es Quién?

App móvil (React Native + Expo) del clásico juego de adivinar el personaje
secreto con preguntas de sí o no.

## Modos de juego

- **Jugar en el mismo celular**: 2 jugadores pasan el dispositivo por turnos.
  Cada uno elige su personaje secreto en privado, y por turnos hacen
  preguntas y descartan personajes hasta adivinar.
- **Tú adivinas**: la app elige un personaje secreto. Tocas las preguntas
  para hacérselas, descartas personajes del tablero y adivinas.
- **La máquina adivina**: eliges tu personaje secreto y la app te hace
  preguntas (eligiendo siempre la más útil según tus respuestas anteriores)
  hasta intentar adivinarlo.

## Requisitos

- Node.js 18+
- La app Expo Go (Android/iOS) para probar en tu celular, o un emulador.

## Cómo correr el proyecto

```bash
npm install
npm start
```

Esto abre el Metro Bundler de Expo. Desde ahí puedes:

- Escanear el QR con la app **Expo Go** en tu celular (mismo Wi-Fi que tu compu).
- Presionar `a` para abrir un emulador de Android.
- Presionar `i` para abrir el simulador de iOS (requiere macOS).
- Presionar `w` para probarlo en el navegador.

## Estructura del proyecto

```
src/
  components/     Componentes reutilizables (avatar, tarjeta, tablero, modal)
  data/            Personajes, rasgos/preguntas y mapa de imágenes
  game/            Tipos y motor de IA (elige la mejor pregunta para adivinar)
  navigation/      Configuración de React Navigation
  screens/         Pantallas del juego
assets/characters/ Fotos de los personajes (ver README ahí para reemplazar los placeholders)
```

## Personajes

El juego trae 24 personajes con rasgos variados (lentes, sombrero, barba,
bigote, aretes, color y largo de pelo, pecas, género), usados tanto para el
modo local como para las preguntas del modo contra la máquina.

Por ahora se muestran con un avatar de placeholder (círculo de color +
iniciales) para no depender de fotos con derechos de autor. Para poner tus
propias imágenes, ve a `assets/characters/README.md`.
