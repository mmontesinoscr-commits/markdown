. ¿Qué papel desempeña la aplicación dentro de una arquitectura cliente-servidor?

Actúa como un cliente HTTP que solicita un recurso web a un servidor remoto, recibe la respuesta y procesa localmente el documento HTML obtenido para transformarlo en otro formato (Markdown).

2. ¿Qué responsabilidades corresponden al servidor y cuáles al cliente?

El servidor aloja el recurso, evalúa la petición HTTP, responde con un código de estado (como 200, 404 o 500), define cabeceras (Content-Type, codificación) y envía el cuerpo HTML. El cliente (HTML2Markdown) valida la entrada, abre la conexión con límites de tiempo y tamaño, verifica que la respuesta sea HTML válido, interpreta la estructura, resuelve referencias y genera el archivo .md local.

3. ¿Qué diferencia existe entre recuperar HTML e interpretar su estructura?

Recuperar HTML es obtener la secuencia de caracteres/bytes desde la red mediante HTTP (WebClient). Interpretar su estructura es leer el flujo de etiquetas, atributos y texto (HtmlParser + MarkdownConverter) para reconocer la jerarquía semántica (títulos, párrafos, listas, enlaces, bloques de código) y darles significado.

4. ¿Por qué no basta reemplazar etiquetas HTML con expresiones regulares?

El HTML permite anidación arbitraria, atributos en distinto orden, etiquetas autocontenidas o mal cerradas, comentarios y bloques como <script> o <pre> donde los caracteres tienen otro contexto. Las expresiones regulares son frágiles ante estructuras anidadas y variaciones de formato.

5. ¿Qué dificultades presentan los elementos anidados?

Obligan a mantener estado o contexto (por ejemplo, saber si estás dentro de una lista ordenada o desordenada, qué nivel de indentación corresponde, o si estás dentro de un enlace o bloque de código) para abrir y cerrar delimitadores Markdown en el orden correcto sin mezclarlos.

6. ¿Qué información puede perderse al convertir HTML a Markdown?

Se pierden estilos CSS visuales (colores, márgenes, tipografías, posicionamiento), clases/IDs, atributos específicos de accesibilidad o metadatos complejos, comportamientos interactivos de JavaScript y ciertas construcciones avanzadas de HTML5 que no tienen equivalente directo en Markdown estándar.

7. ¿Por qué deben resolverse las URL relativas?

Porque un archivo .md guardado localmente (por ejemplo en output/articulo.md) ya no está en el mismo contexto de red que la página original; si un enlace o imagen apunta a /assets/img.png o notas.html, resolverlo contra la URL base garantiza que el enlace siga siendo válido y ubicable.

8. ¿Qué ventajas ofrece separar descarga, análisis y conversión en clases?

Aplica alta cohesión y bajo acoplamiento: cada clase tiene una única responsabilidad, es más fácil depurar un fallo de red (WebClient) sin tocar la lógica de Markdown (MarkdownConverter), y se pueden probar o reutilizar los componentes de forma independiente.

9. ¿Qué limitaciones presenta ParserDelegator con HTML moderno?

Es un analizador heredado basado principalmente en especificaciones antiguas de HTML (cercanas a HTML 3.2/4), por lo que no reconoce nativamente todas las etiquetas semánticas de HTML5 (<article>, <section>, <nav>, <main>, etc.) ni maneja con total precisión ciertas construcciones HTML5 modernas.

10. ¿Qué modificaciones serían necesarias para convertir tablas HTML a Markdown?

Habría que detectar <table>, <thead>, <tbody>, <tr>, <th> y <td>, recolectar las filas y celdas de cada fila, calcular el número de columnas, escapar caracteres | dentro del texto de las celdas y emitir la fila separadora con guiones (| --- | --- |) tras la cabecera.