# 50 Cápsulas de Amor Propio

App móvil (React Native + Expo) para leer el libro *50 Cápsulas de Amor Propio*
de Sara Espejo Capuozzo. Diseño simple y cálido, pensado para leer una cápsula
a la vez.

## Qué incluye

- Portada con progreso de lectura (cápsulas leídas / 50) y acceso rápido para
  continuar donde quedaste.
- Cuadrícula con las 50 cápsulas, cada una con su número y título.
- Lector con tipografía serif pensada para lectura larga, y botones
  **Anterior** / **Siguiente** para navegar entre cápsulas sin volver al
  índice.
- El progreso de lectura se guarda en el dispositivo (AsyncStorage).

## Cómo correr el proyecto

```bash
npm install
npm start
```

Desde el Metro Bundler puedes:

- Escanear el QR con **Expo Go** en tu celular.
- Presionar `a` para Android o `i` para iOS (simulador, requiere macOS).
- Presionar `w` para abrirlo en el navegador.

## Estructura del proyecto

```
src/
  data/         Texto de las 50 cápsulas (capsulas.json) y progreso de lectura
  components/   CapsulaCard, ProgressBar
  screens/      HomeScreen (portada + índice), ReaderScreen (lector)
  navigation/   Configuración de React Navigation
  theme/        Paleta de colores y tipografías
```

## Contenido

El texto de las cápsulas fue extraído del libro original en PDF y revisado
para conservar títulos, subtítulos y listas tal como aparecen en la edición
original. Todos los derechos del texto pertenecen a Sara Espejo Capuozzo.
