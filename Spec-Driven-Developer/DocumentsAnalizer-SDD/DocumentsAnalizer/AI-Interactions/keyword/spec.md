# Spec — Keyword (DocumentsAnalizer)

> Borrador para validación · 2026-12-14
> Ubicación: `AI-Interactions/keyword/spec.md`
> Esta spec define reglas de negocio y criterios de aceptación. La solución técnica se definirá en `plan.md`.

## 1. Propósito y alcance

Una **Keyword** es una palabra clave normalizada que se almacena de forma única en el sistema.

Incluido:
- Crear una keyword a partir de un texto libre (se normaliza antes de guardar).
- Listar todas las keywords almacenadas.
- Buscar una keyword por su identificador.

Fuera de alcance:
- Editar una keyword existente.
- Eliminar o dar de baja una keyword.
- Filtrar o buscar por el texto de la keyword.
- Asociación de keywords a documentos u otras entidades.
- Autenticación, roles o control de acceso.

## 2. Datos de la Keyword

- **Identificador**: se asigna automáticamente al crearla y permite buscarla.
- **Texto normalizado**: la keyword resultante tras aplicar la normalización (minúsculas, sin comas, sin espacios, sin acentos, sin puntuación general). Es el dato de negocio principal y no se modifica tras crearse.
- **Fecha de alta**: se registra automáticamente al crearla.
- **Estado**: sin estados; la keyword existe o no existe.

## 3. Reglas de negocio

### Crear keyword
- Para crear una keyword se recibe un texto en bruto.
- Antes de guardar, el texto se normaliza aplicando, en este orden:
  1. Convertir a minúsculas.
  2. Eliminar acentos y diacríticos (p. ej., á → a, ñ → n).
  3. Eliminar comas, espacios y cualquier signo de puntuación general (puntos, guiones, dos puntos, punto y coma, interrogaciones, exclamaciones, comillas, paréntesis, corchetes, llaves, barra, etc.).
- El resultado de la normalización es el **texto normalizado** que se almacena.
- Si tras normalizar el texto resulta vacío, se rechaza la creación y se informa.
- Si ya existe una keyword con ese mismo texto normalizado, no se crea una nueva y se informa que ya existe.
- Al crearse, la keyword recibe su identificador, guarda su texto normalizado y su fecha de alta.

### Listar keywords
- El listado devuelve todas las keywords almacenadas, cada una con su identificador, texto normalizado y fecha de alta.
- No hay paginación ni filtros en esta versión.
- Si no hay keywords, se devuelve lista vacía.

### Buscar keyword por identificador
- Se puede consultar una keyword concreta por su identificador.
- Si no existe, se informa "no encontrado".

## 4. Casos límite y errores

- Texto en bruto que tras normalizar queda vacío → no se crea la keyword y se informa.
- Intento de crear una keyword cuyo texto normalizado ya existe → no se crea y se informa que ya existe.
- Identificador inexistente al buscar → se informa "no encontrado".
- Listado sin keywords → se devuelve lista vacía sin error.
- Cualquier error al crear, listar o buscar → el mensaje informa el motivo sin exponer datos internos.

## 5. Criterios de aceptación

### Crear keyword
- [ ] Dado un texto en bruto válido (p. ej., "Hola, Mundo!"), cuando lo creo, entonces se guarda una keyword con texto normalizado "holamundo", identificador asignado y fecha de alta.
- [ ] Dado un texto con acentos y mayúsculas (p. ej., "MÁQUINA"), cuando lo creo, entonces el texto normalizado queda "maquina".
- [ ] Dado un texto con puntuación variada (p. ej., "coche-casa; ¿qué?"), cuando lo creo, entonces el texto normalizado queda "cochecasaque".
- [ ] Dado un texto que tras normalizar queda vacío (p. ej., ", , ; ."), cuando intento crearlo, entonces no se crea ninguna keyword y se informa.
- [ ] Dado que ya existe una keyword con texto normalizado "holamundo", cuando intento crear otra con texto en bruto "HOLA MUNDO", entonces no se crea y se informa que ya existe.
- [ ] Dado un texto en bruto válido, cuando lo creo, entonces la keyword recibe un identificador único y su fecha de alta se registra automáticamente.

### Listar keywords
- [ ] Dado que existen varias keywords, cuando listo, entonces recibo todas con su identificador, texto normalizado y fecha de alta.
- [ ] Dado que no hay keywords, cuando listo, entonces recibo una lista vacía.

### Buscar keyword por identificador
- [ ] Dado una keyword existente, cuando la busco por su identificador, entonces la obtengo con su texto normalizado y fecha de alta.
- [ ] Dado un identificador inexistente, cuando busco, entonces se informa "no encontrado".

## 6. Decisiones registradas

- La entidad Keyword es independiente: no está ligada a Documentos en esta versión.
- Operaciones de esta versión: crear, listar, buscar por ID. Quedan fuera: editar, eliminar, filtrar por texto, asociación a documentos.
- Normalización: minúsculas + quitar acentos y diacríticos (incluye convertir ñ → n) + quitar comas, espacios y cualquier signo de puntuación o espacio, conservando únicamente letras y dígitos.
- Unicidad: se evalúa sobre el texto normalizado; duplicados se rechazan sin crear.
- No hay estados: la keyword existe o no existe.
- Sin límite de tamaño definido en esta versión para el texto en bruto de entrada.
- El texto normalizado no se considera confidencial (no es contenido de documento).

## Checklist

- [ ] Leí esta spec completa antes de pasar al plan.
- [ ] Confirmé alcance incluido y excluido, datos obligatorios y ausencia de estados.
- [ ] Confirmé que ninguna regla de la Sección 3 depende de una versión futura.
- [ ] Confirmé los casos límite relevantes: texto que normaliza a vacío, duplicados tras normalizar, identificador inexistente, listado vacío.
- [ ] Verifiqué que no se escribió código ni términos técnicos en este archivo.
- [ ] Señalé las decisiones y supuestos que no estaban en la definición inicial.