# Spec — DocumentsKeywords (DocumentsAnalizer)

> Borrador para validación · 2026-12-15
> Ubicación: `AI-Interactions/documents-keywords/spec.md`
> Esta spec define reglas de negocio y criterios de aceptación. La solución técnica se definirá en `plan.md`.

## 1. Propósito y alcance

Una **Asociación** es el vínculo que une un Documento con una Keyword. Un documento puede quedar vinculado a varias keywords y una keyword puede quedar vinculada a varios documentos.

Incluido:
- Crear una asociación entre un documento y una keyword existentes.
- Listar todas las asociaciones creadas.
- Consultar las asociaciones de un documento concreto y las de una keyword concreta.
- Desvincular una asociación existente, sin afectar al documento ni a la keyword.

Fuera de alcance:
- Crear, editar o dar de baja documentos o keywords: se gestionan en sus propios módulos.
- Cambiar el documento o la keyword de una asociación ya creada.
- Estados propios de la asociación ni baja lógica de la asociación.
- Usar o mostrar el contenido de los documentos.
- El análisis con IA que genera tópicos o palabras clave.
- La exposición externa directa de estas operaciones y las verificaciones automáticas: en esta versión quedan como operaciones internas.
- Autenticación, roles o control de acceso.

## 2. Datos de la Asociación

- **Identificador**: se asigna automáticamente al crearla y permite identificarla.
- **Documento vinculado**: el documento que se asocia, referenciado por su identificador.
- **Keyword vinculada**: la keyword que se asocia, referenciada por su identificador.
- **Estado**: sin estados; la asociación existe o no existe.
- **Contenido de documentos**: la asociación no lo guarda. Ninguna operación lo incluye en mensajes de error ni en registros del sistema.

## 3. Reglas de negocio

### Crear una asociación
- Para crear una asociación se indican un documento y una keyword.
- El documento y la keyword deben existir. Si falta cualquiera de los dos, se rechaza la creación, no se crea nada y se informa.
- Se puede vincular un documento en cualquier estado: Pendiente, Procesado, Error o Eliminado.
- Se permiten asociaciones repetidas: crear dos veces la misma pareja documento–keyword genera dos asociaciones independientes, cada una con su identificador.
- Al crearse, la asociación recibe su identificador, guarda el documento y la keyword vinculados y no tiene estados.

### Listar asociaciones
- El listado devuelve todas las asociaciones creadas, cada una con su identificador, el documento y la keyword.
- Si no hay asociaciones, se devuelve lista vacía.
- No hay paginación ni filtros generales en esta versión.

### Consultar asociaciones
- Se pueden consultar todas las asociaciones de un documento concreto, con la keyword de cada una.
- Se pueden consultar todas las asociaciones de una keyword concreta, con el documento de cada una.
- Si el documento o la keyword consultados no existen o no tienen asociaciones, se informa "sin resultados" y no se modifica nada.

### Desvincular
- Se puede quitar una asociación existente identificándola por su identificador.
- Al desvincular, la asociación deja de existir; el documento y la keyword permanecen sin cambios.
- Desvincular una asociación que ya no existe no cambia nada y se informa.

### Protección del contenido de documentos
- Ninguna operación incluye el contenido de un documento en mensajes de error ni en registros del sistema; solo se informa el motivo del problema.

## 4. Casos límite y errores

- Documento inexistente al crear → no se crea la asociación y se informa.
- Keyword inexistente al crear → no se crea la asociación y se informa.
- Documento en cualquier estado, incluido Eliminado → se vincula igual, sin restricción por estado.
- Pareja documento–keyword repetida → se crea otra asociación independiente con otro identificador.
- Listado sin asociaciones → lista vacía, sin error.
- Consulta por documento o keyword sin coincidencias → se informa "sin resultados".
- Desvincular una asociación ya desvinculada o inexistente → no cambia nada y se informa.
- Baja lógica de un documento → sus asociaciones siguen existiendo y siguen apareciendo en las consultas.
- Cualquier error → el mensaje informa el motivo sin contenido de documentos; los registros del sistema tampoco lo incluyen.

## 5. Criterios de aceptación

### Crear asociaciones
- [ ] Dado un documento y una keyword existentes, cuando creo la asociación, entonces se crea con identificador propio, guarda ambos vínculos y no tiene estados.
- [ ] Dado un documento inexistente y una keyword existente, cuando intento crear la asociación, entonces no se crea nada y se informa.
- [ ] Dado un documento existente y una keyword inexistente, cuando intento crear la asociación, entonces no se crea nada y se informa.
- [ ] Dado un documento en cualquier estado, incluso Eliminado, y una keyword existente, cuando creo la asociación, entonces se crea normalmente.
- [ ] Dado que ya existe una asociación para una pareja documento–keyword, cuando creo otra igual, entonces existen dos asociaciones independientes con identificadores distintos.

### Listar asociaciones
- [ ] Dado que existen asociaciones, cuando listo, entonces recibo todas con su identificador, documento y keyword.
- [ ] Dado que no hay asociaciones, cuando listo, entonces recibo una lista vacía.

### Consultar asociaciones
- [ ] Dado un documento con varias asociaciones, cuando consulto por ese documento, entonces recibo todas sus asociaciones con la keyword de cada una.
- [ ] Dado una keyword con varias asociaciones, cuando consulto por esa keyword, entonces recibo todas sus asociaciones con el documento de cada una.
- [ ] Dado un documento sin asociaciones, cuando consulto por él, entonces se informa "sin resultados" y no se modifica nada.

### Desvincular
- [ ] Dado una asociación existente, cuando la desvinculo por su identificador, entonces deja de existir y el documento y la keyword siguen sin cambios.
- [ ] Dado una asociación ya desvinculada, cuando intento desvincularla otra vez, entonces no cambia nada y se informa.
- [ ] Dado un documento dado de baja lógicamente con asociaciones, cuando consulto, entonces sus vínculos siguen existiendo y aparecen en los resultados.

### Protección del contenido de documentos
- [ ] Dado un error al crear, listar, consultar o desvincular, entonces el mensaje y los registros del sistema no contienen contenido de documentos, solo el motivo del problema.

## 6. Decisiones registradas

- Un documento puede vincularse a varias keywords y una keyword puede vincularse a varios documentos; la asociación es el vínculo entre ambos.
- Cada asociación recibe su propio identificador al crearla. El modo concreto en que se asigna y se guarda se define en `plan.md`: no es una regla de negocio.
- La asociación referencia al documento y a la keyword por su identificador; no guarda su contenido.
- Se permiten repetidos: cada alta de la misma pareja crea una asociación independiente.
- La asociación no tiene estados. La baja lógica de un documento no altera sus vínculos; las keywords no se dan de baja según su propia spec.
- Al crear se exige que documento y keyword existan; el estado del documento no restringe la vinculación.
- Supuesto visible: la desvinculación se hace por el identificador de la asociación, derivado del identificador propio solicitado.
- Supuesto visible: la tabla no incluye fecha de alta; esta decisión se tomó al definir la espec con exactamente tres columnas (identificador, documento y keyword), tal como aprobó el usuario.
- Supuesto visible: la consulta es por documento y por keyword, según las opciones aprobadas; no se define consulta por identificador de la asociación en esta versión.
- La spec de Keyword declara la asociación fuera de alcance "en esta versión"; este módulo la incorpora ahora como cambio de alcance, sin modificar esa spec.
- Contexto futuro, fuera de esta versión: el análisis con IA que completa el tópico y genera palabras clave. Esta spec solo vincula entidades ya existentes; ninguna regla de la Sección 3 depende de ese flujo.
- La funcionalidad queda como operaciones internas: sin exposición externa directa ni verificaciones automáticas en esta versión.

## Checklist

- [ ] Leí esta spec completa antes de pasar al plan.
- [ ] Confirmé alcance incluido y excluido, datos obligatorios y ausencia de estados.
- [ ] Confirmé que ninguna regla de la Sección 3 depende de una versión futura.
- [ ] Confirmé los casos límite relevantes: duplicados permitidos, entidades inexistentes, sin coincidencias, desvinculación repetida y baja del documento.
- [ ] Verifiqué que no se escribió código ni términos técnicos en este archivo.
- [ ] Señalé las decisiones y supuestos que no estaban en la definición inicial.