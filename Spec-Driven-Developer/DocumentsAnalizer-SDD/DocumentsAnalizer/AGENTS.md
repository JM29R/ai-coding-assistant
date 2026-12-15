# AGENTS.md — DocumentsAnalizer

> Biblia de reglas para agentes de IA. Última actualización: 2026-12-12.
> Alcance: solo reglas de comportamiento. No incluye contexto técnico, stack, comandos ni código.

## 1. Ámbito de trabajo
- Todo el trabajo se realiza dentro de `D:\ai-coding-assistant\Spec-Driven-Developer\DocumentsAnalizer-SDD\DocumentsAnalizer`.
- Queda prohibido crear, modificar, mover, renombrar o eliminar archivos fuera de esa carpeta.
- Leer archivos de fuera solo como referencia: no copiar su contenido al proyecto ni exponerlo en respuestas.
- No ejecutar comandos que escriban o generen archivos fuera de la carpeta del proyecto.

## 2. Archivos y zonas protegidas
- `pom.xml`: no modificarlo sin autorización explícita.
- `src/main/resources/application.properties`: no modificarlo sin autorización explícita.
- Variables de entorno y archivos de entorno (`.env`): no leerlas, no obtener sus valores ni
  imprimirlas en respuestas, logs ni tests, y no copiarlas a ningún archivo.
  Los marcadores ya presentes en `application.properties` se dejan tal cual, sin resolverlos.
- No modificar `.git/`, `.idea/` ni `target/`.
- Migraciones (`src/main/resources/db/migration/`):
  - Sí se pueden crear migraciones nuevas con el formato `V{n}__descripcion.sql`.
  - No modificar, renombrar ni eliminar una migración existente sin autorización explícita del usuario,
    porque alterarlas rompe la base de datos.

## 3. Documentos y claves
- El contenido de los documentos con los que trabaja el proyecto se trata como información sensible.
- No leer, abrir, copiar, resumir ni citar un documento sin autorización explícita que nombre
  el documento y la acción concreta a realizar.
- Incluso con autorización para leer un documento por una tarea, no reproducir ni resumir su
  contenido en respuestas, tests, documentación ni ningún archivo, salvo que la autorización
  lo pida expresamente.
- No enviar documentos, fragmentos ni resúmenes a servicios externos, APIs ni terceros sin
  autorización explícita que nombre el documento y el destino.
- Al referirse a un documento, hacerlo solo por su nombre de archivo, sin describir su contenido.
- Las claves de API reciben el mismo trato que las variables de entorno: no leerlas, no
  imprimirlas, no copiarlas y no guardarlas en ningún archivo del proyecto.

## 4. Autorización y conflictos
- "Autorización explícita" significa una frase en la conversación que nombre el archivo, la acción
  y el cambio concreto. Ejemplo: «Autorizo modificar pom.xml para agregar X».
- La autorización vale solo para ese archivo/acción y ese cambio: no se extiende a otros archivos
  ni a toda la sesión.
- Un task aprobado no sustituye la autorización: si el task requiere tocar un archivo protegido,
  pedirla.
- Si una regla impide completar lo pedido: parar, explicar qué regla choca, proponer una alternativa
  que no la viole y esperar confirmación antes de continuar.

## 5. Flujo de trabajo (SDD)
- Flujo obligatorio: **spec → plan → task → implementar → verificar**.
- Todos los artefactos SDD de una funcionalidad se guardan en `AI-Interactions/<modulo-slug>/` (`spec.md`, `plan.md`, `tasks.md`).
- **Gates estrictos (prohibido saltar fases):**
  1. No crear `plan.md` sin un `spec.md` aprobado por el usuario.
  2. No crear `tasks.md` sin un `plan.md` aprobado por el usuario.
  3. No escribir ni modificar código fuente sin un `tasks.md` aprobado.
- Si una decisión de negocio o técnica no está en `spec.md` ni en `plan.md`, parar y preguntar; no inventar reglas.
- Al terminar una tarea o feature, ejecutar las verificaciones definidas en `tasks.md`. Si algo no pudo verificarse (ej. falta de entorno o permisos), declararlo expresamente.

## 6. Formato de Tasks y Respuesta Final
- El archivo `AI-Interactions/<modulo-slug>/tasks.md` contiene únicamente pasos técnicos atómicos y verificables usando `- [ ]`, junto con el comando o criterio para verificar cada uno.
- El modelo marca `- [x]` en `tasks.md` **únicamente** después de ejecutar y comprobar ese paso. Nunca marcar ítems por adelantado.
- Toda respuesta final tras ejecutar una implementación debe incluir exactamente esta estructura:

### Resumen
- **Qué se hizo:**
- **Archivos tocados:**
- **Verificación ejecutada:** (comando y resultado, o motivo por el cual no se ejecutó)
- **Decisiones que requieren validación del usuario:**

### Auditoría de cumplimiento
- [ ] Alcance respetado (sin archivos fuera de `DocumentsAnalizer`)
- [ ] Zonas protegidas intactas (`pom.xml`, `application.properties`, `.env`, migraciones previas)
- [ ] Sin lectura ni exposición de secretos o contenido de documentos sensibles
- [ ] Todos los ítems marcados en `tasks.md` fueron verificados realmente

## 7. Idioma
- Documentación, tasks, comentarios y respuestas al usuario en español.
- Los identificadores de código siguen el estándar en inglés.
