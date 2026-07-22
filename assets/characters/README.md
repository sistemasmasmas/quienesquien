# Fotos de los personajes

Por defecto cada personaje se muestra con un avatar de placeholder (círculo
de color + iniciales), generado en código. No hay ninguna imagen con
derechos de autor en este proyecto.

Para usar tus propias fotos:

1. Copia cada imagen a esta carpeta (`assets/characters/`), por ejemplo
   `1.png`, `2.png`, etc. Se recomienda:
   - Formato cuadrado (1:1), mínimo 200x200px.
   - PNG o JPG.
2. Abre `src/data/characterImages.ts` y reemplaza el `null` del personaje
   correspondiente por un `require(...)`, por ejemplo:

   ```ts
   '1': require('../../assets/characters/1.png'),
   ```

3. Guarda y recarga la app. El personaje mostrará tu foto en vez del
   placeholder automáticamente (en el tablero, en las preguntas y en las
   pantallas de resultado).

Para ver qué `id` le corresponde a cada nombre, revisa `src/data/characters.ts`.
