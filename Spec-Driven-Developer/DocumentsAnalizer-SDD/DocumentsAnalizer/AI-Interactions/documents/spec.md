# Spec — Documents (DocumentsAnalizer)

> Borrador para validación · 2026-12-12
> Ubicación: `AI-Interactions/documents/spec.md`
> Esta spec define reglas de negocio y criterios de aceptación. La solución técnica se definirá en `plan.md`.

## 1. Propósito y alcance

Un **Documento** es un archivo registrado en el sistema junto con el texto transcripto de su contenido.

Incluido:
- Registrar un documento a partir de su archivo (formatos admitidos: PDF, DOCX, PPTX, TXT, HTML, MD).
- Consultar documentos: listado normal, búsqueda por identificador y filtros por estado y formato.
- Dar de baja lógica un documento por su identificador.
- Consultar explícitamente los documentos dados de baja.

Fuera de alcance:
- El análisis con IA del documento.
- Resúmenes, respuestas a preguntas u otros contenidos generados por IA.
- Editar los datos de un documento registrado.
- Eliminar físicamente un documento.
- Autenticación, roles o control de acceso.

## 2. Datos del Documento

- **Identificador**: se asigna automáticamente al registrar el documento y permite buscarlo.
- **Hash**: código que se genera al registrar el documento a partir de su contenido. No lo aporta quien registra ni se modifica después.
- **Formato**: se determina a partir del archivo al registrar. Solo se admiten PDF, DOCX, PPTX, TXT, HTML y MD.
- **Texto transcripto**: texto del contenido del documento, guardado en el registro del documento al registrarse. Es contenido confidencial: nunca se expone en logs ni en mensajes de error.
- **Topico o tema**: texto asociado al documento. En esta versión puede estar vacío; ninguna operación de esta spec lo asigna.
- **Dificultad**: nivel de dificultad del documento. Valores admitidos: Inicial | Intermedio | Avanzado.
- **Estado**: Pendiente | Procesado | Error | Eliminado. Todo documento nace en Pendiente.
- **Fecha de alta**: se registra automáticamente al crear el documento.

## 3. Reglas de negocio

### Registro
- Para registrar un documento se requiere su archivo  no se pide nombre ni registrador.
- Solo se admiten los formatos PDF, DOCX, PPTX, TXT, HTML y MD. Un formato no admitido se rechaza y no se crea el documento.
- La dificultad debe ser uno de los valores admitidos: Inicial, Intermedio o Avanzado. Una dificultad faltante o no admitida se rechaza y no se crea el documento.
- Si el archivo está vacío (0 bytes) o no contiene texto extraíble (por ejemplo, un PDF escaneado sin texto), se rechaza el registro y no se crea ningún documento.
- Tamaño: sin límite de tamaño definido en esta versión; ningún archivo se rechaza por su tamaño.
- Al registrarse, el documento recibe su identificador y su hash, guarda su texto transcripto junto con su formato, su dificultad y su fecha de alta, y nace en estado Pendiente.
- Registrar el mismo archivo dos veces crea dos documentos independientes, cada uno con su propio identificador. Los duplicados se permiten.
- No se define quién puede registrar documentos; no hay control de acceso en esta spec.

### Protección del texto transcripto
- El texto transcripto nunca se incluye en logs ni en mensajes de error, en ninguna operación (registro, consulta, baja o cualquier fallo).
- Todo mensaje de error informa el motivo del problema sin reproducir el texto transcripto ni parte de él.

### Consulta
- El listado normal incluye todos los documentos que no están dados de baja; nunca incluye documentos en estado Eliminado.
- Se puede buscar un documento por su identificador.
- Se pueden aplicar filtros por estado (Pendiente, Procesado, Error), por formato y por dificultad (Inicial, Intermedio, Avanzado).
- Existe una consulta explícita y separada para ver los documentos dados de baja (en estado Eliminado).
- Si no hay coincidencias, se informa "sin resultados" o "no encontrado", sin otro efecto.

### Baja lógica
- Un documento se puede dar de baja por su identificador en cualquier estado, salvo que ya esté Eliminado.
- Al darse de baja, el documento pasa a estado Eliminado: conserva su registro completo (identificador, hash, formato, texto transcripto, topico o tema, dificultad y fecha de alta), sale del listado normal y solo aparece en la consulta explícita de documentos dados de baja.
- Dar de baja un documento ya dado de baja no cambia nada y se informa.
- La baja lógica nunca elimina físicamente el documento ni su texto transcripto.

## 4. Casos límite y errores

- Falta el archivo al registrar → no se crea el documento y se informa.
- Falta la dificultad al registrar → no se crea el documento y se informa.
- Dificultad no admitida (distinta de Inicial, Intermedio o Avanzado) → no se crea el documento y se informa.
- Formato no admitido (distinto de PDF, DOCX, PPTX, TXT, HTML o MD) → no se crea el documento y se informa que el formato no es admitido.
- Archivo vacío (0 bytes) al ingresar → se rechaza el registro, no se crea el documento y se informa.
- Archivo sin texto extraíble (por ejemplo, un PDF escaneado sin texto) → se rechaza el registro, no se crea el documento y se informa.
- Tamaño del archivo: sin límite definido en esta versión; el tamaño nunca es motivo de rechazo.
- Documento inexistente → se informa "no encontrado".
- Dar de baja un documento ya dado de baja → no cambia nada y se informa.
- Filtro o búsqueda sin coincidencias → se informa "sin resultados".
- El listado normal nunca incluye documentos dados de baja, aunque coincidan con el filtro pedido.
- Cualquier error al registrar, consultar o dar de baja → el mensaje informa el motivo sin incluir el texto transcripto ni parte de él; los logs tampoco lo incluyen.

## 5. Criterios de aceptación

### Registrar documentos
- [ ] Dado un archivo en un formato admitido y con texto extraíble, cuando lo registro indicando una dificultad admitida, entonces se crea el documento en estado Pendiente, recibe un identificador y su hash, y puedo consultarlo.
- [ ] Dado un documento registrado, cuando lo consulto, entonces su texto transcripto, su formato, su dificultad y su fecha de alta están guardados en su registro.
- [ ] Dado que registro el mismo archivo dos veces, cuando consulto, entonces existen dos documentos independientes, cada uno con su propio identificador.
- [ ] Dado un archivo en un formato no admitido, cuando intento registrarlo, entonces no se crea ningún documento y se informa.
- [ ] Dado un archivo vacío (0 bytes), cuando intento registrarlo, entonces no se crea ningún documento y se informa.
- [ ] Dado un archivo sin texto extraíble, como un PDF escaneado sin texto, cuando intento registrarlo, entonces no se crea ningún documento y se informa.
- [ ] Dado un archivo en un formato admitido y con texto extraíble, cualquiera sea su tamaño, cuando lo registro, entonces no se rechaza por tamaño.
- [ ] Dado una dificultad no admitida, cuando intento registrar un documento, entonces no se crea ningún documento y se informa.
- [ ] Dado que no indico nombre ni registrador, cuando registro un documento, entonces el registro se completa igual, sin pedir esos datos.

### Consultar documentos
- [ ] Dado que existen documentos en Pendiente, Procesado y Error, cuando listo, entonces aparecen todos los que no están dados de baja.
- [ ] Dado un documento dado de baja, cuando consulto el listado normal, entonces no aparece.
- [ ] Dado que aplico filtros por estado, formato y dificultad, cuando consulto, entonces obtengo solo los documentos que cumplen los filtros aplicados.
- [ ] Dado que busco un documento por su identificador, cuando consulto, entonces obtengo ese documento.
- [ ] Dado un documento dado de baja, cuando uso la consulta explícita de dados de baja, entonces aparece con su registro completo.
- [ ] Dado que no hay coincidencias, cuando consulto, entonces recibo "sin resultados" y no se modifica nada.

### Baja lógica
- [ ] Dado un documento registrado, cuando lo doy de baja por su identificador, entonces pasa a Eliminado, conserva su registro completo y sale del listado normal.
- [ ] Dado un documento ya dado de baja, cuando intento darlo de baja otra vez, entonces no cambia nada y se informa.
- [ ] Dado un documento dado de baja, cuando consulto su identificador en el listado normal, entonces no aparece; solo aparece en la consulta explícita de dados de baja.

### Protección del texto transcripto
- [ ] Dado un documento con texto transcripto guardado, cuando ocurre un error al registrarlo o consultarlo, entonces el mensaje informado y los logs no contienen el texto transcripto ni parte de él.

## 6. Decisiones registradas

- Esta versión incluye solo el CRUD básico. Contexto futuro, fuera de esta versión: el flujo de análisis con IA completará el topico o tema y las palabras clave, y cuando exista, cada documento podrá analizarse una sola vez, sin reanálisis ni reintentos. Ninguna tarea de esta versión debe implementar esa validación.
- Para registrar un documento se requiere el archivo y la dificultad: no se pide nombre ni registrador, y no hay login ni roles.
- Los formatos admitidos son PDF, DOCX, PPTX, TXT, HTML y MD.
- Cada documento guarda su texto transcripto, su hash generado al registrarse y su identificador asignado automáticamente.
- El topico o tema queda vacío en esta versión; ninguna operación de esta spec lo asigna.
- La dificultad es un dato del documento con valores admitidos Inicial, Intermedio y Avanzado.
- Los estados son Pendiente, Procesado, Error y Eliminado. En esta versión todo documento nace en Pendiente y ninguna operación lo pasa a Procesado o a Error.
- La baja es lógica por identificador: conserva el registro completo y solo se ve en la consulta explícita de dados de baja.
- Los registros duplicados se permiten: cada archivo registrado es un documento independiente.
- Un archivo vacío (0 bytes) o sin texto extraíble (por ejemplo, un PDF escaneado sin texto) se rechaza al ingresar: no se crea el documento.
- Sin límite de tamaño definido en esta versión: ningún archivo se rechaza por su tamaño. Un límite numérico podrá fijarse en una versión posterior.
- El texto transcripto es confidencial: nunca se expone en logs ni en mensajes de error.

## Checklist

- [ ] Leí esta spec completa antes de pasar al plan.
- [ ] Confirmé que esta versión es solo CRUD básico y que el análisis con IA queda para una versión posterior.
- [ ] Confirmé que para registrar se requiere el archivo y la dificultad, sin nombre ni registrador.
- [ ] Confirmé los datos del documento: identificador automático, hash, formato, texto transcripto, topico o tema, dificultad, estado y fecha de alta.
- [ ] Confirmé que la dificultad admite solo los valores Inicial, Intermedio y Avanzado.
- [ ] Confirmé que los estados son Pendiente, Procesado, Error y Eliminado, y que en esta versión todo documento nace en Pendiente.
- [ ] Confirmé que la baja es lógica, conserva el registro completo y solo se ve en la consulta explícita.
- [ ] Confirmé que los duplicados se permiten y que no hay login ni roles.
- [ ] Confirmé que un archivo vacío (0 bytes) o sin texto extraíble se rechaza al ingresar y no crea ningún documento.
- [ ] Confirmé que no hay límite de tamaño definido en esta versión y que el tamaño nunca es motivo de rechazo.
- [ ] Confirmé que el texto transcripto nunca se expone en logs ni en mensajes de error.
- [ ] Confirmé que ninguna regla de la Sección 3 depende del flujo de IA posterior: todo lo de esta spec es implementable hoy.
- [ ] Verifiqué que no se escribió código ni términos técnicos en este archivo.
- [ ] Señalé las decisiones tomadas que no estaban en la definición inicial.
