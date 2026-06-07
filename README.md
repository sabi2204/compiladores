# Analizador Léxico, Sintáctico y Traductor JSON a XML

## Descripción
Este proyecto implementa un analizador léxico, sintáctico y un traductor dirigido por sintaxis en Java para un lenguaje JSON simplificado. El programa lee un archivo fuente (`fuente.txt`), analiza cada línea léxicamente generando un archivo de salida (`output.txt`) con la secuencia de tokens reconocidos, y luego traduce el JSON a XML generando el archivo `output.xml`. En caso de errores se aplica la estrategia de recuperación Panic Mode con sincronización.

## Instrucciones de compilación y ejecución

1. Compila el proyecto con Maven o desde tu IDE.
2. Asegúrate de que `fuente.txt` esté en `src/main/resources`.
3. Ejecuta la clase `Main`. El resultado del análisis léxico se guardará en `src/main/resources/output.txt` y la traducción a XML en `src/main/resources/output.xml`.

## Notas
1. El programa utiliza rutas basadas en la ubicación del proyecto.
2. Ejecutar preferentemente el programa desde la raíz del proyecto para evitar problemas de rutas.

## Integrantes
- Sabina Medina
- Aldo Medina

## Repositorio
https://github.com/sabi2204/compiladores
