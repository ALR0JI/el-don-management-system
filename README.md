# PROP: Subgrupo 12.2

Proyecto desarrollado para la asignatura PROP de la FIB - UPC. Es la tercera entrega del Sistema de Gestión Criminal, una aplicación de escritorio llamada Gestiona Tus Atracos en la que el Don dirige su banda, planifica golpes y los ejecuta.


## Estructura del proyecto

Sigue la estructura de directorios de la normativa: `DOCS` para la documentación, `FONTS` para el código y `EXE` para el ejecutable y los juegos de prueba. El código se divide en un `backend` (capas de dominio y de persistencia) y un `frontend` (capa de presentación, hecha con Swing), y el frontend depende del backend. Cada directorio tiene un `index.txt` que describe su contenido.

```
DOCS/                   manual de usuario, juegos de prueba, relación de clases y Javadoc
FONTS/
  Makefile
  backend/
    lib/                librerías de los tests (JUnit 4 y Mockito)
    src/
      main/
        model/          entidades, enumerados y clases de solo datos
        uc/             CtrlDominio, controladores de caso de uso (XxxUC) y algoritmos
        ctrl/           controladores de datos (CtrlX) y FactoriaCtrl
        persistencia/   CtrlPersistencia y un gestor por cada sección del fichero de partida
      test/             tests JUnit
        model/
        uc/
        persistencia/
  frontend/
    src/
      main/
        presentacion/   Main, CtrlPresentacion y las vistas Swing
        resources/      imágenes de fondo y fuentes tipográficas
EXE/
  GestionaTusAtracos.jar
  ejecutar.*            lanzadores para Linux, macOS y Windows
  ejemplos/             ficheros de secuaces y misiones del enunciado
  juegos/               ficheros de los juegos de prueba, con una carpeta por bloque
  datos/                partida guardada (se crea al guardar por primera vez)
```

Los drivers de la primera entrega ya no se incluyen, porque ahora todas las funcionalidades se prueban con la interfaz gráfica.

## Cómo ejecutarlo

Hace falta Java 21 o una versión posterior. El programa ya está compilado en `EXE`, así que basta con usar el lanzador de cada sistema. En Linux, desde una terminal y en el directorio `EXE`:

```
./ejecutar.sh
```

Si la terminal responde que no hay permiso para ejecutarlo, hay que escribir antes `chmod +x ejecutar.sh`. En macOS se abre `ejecutar.command` y en Windows `ejecutar.bat`, los dos con doble clic. No hay que abrir el `.jar` directamente, porque la partida se guarda con una ruta relativa y podría no encontrarse.

El funcionamiento del programa está explicado en `DOCS/Manual de usuario.pdf`.

## Cómo compilarlo

Todos los comandos se lanzan desde `FONTS`.

```
make compile   # compila backend en out/backend y frontend en out/frontend
make run       # compila y abre el programa
make jar       # compila y vuelve a generar EXE/GestionaTusAtracos.jar
make test      # compila y ejecuta todos los tests JUnit
make javadoc   # genera la documentación Javadoc en DOCS/javadoc
make clean     # borra out/
```

Para ejecutar una sola clase de test se indica su nombre con el paquete, por ejemplo `make test T=test.model.MisionTest`.

## Partida guardada

Solo hay una partida guardada, que está en `EXE/datos/partida.txt`. Se guarda automáticamente al salir y, si existe al abrir el programa, la pantalla de título muestra el botón CONTINUAR. Para empezar una partida nueva hay que cerrar el programa y borrar ese fichero.

## Juegos de prueba

Se hacen con la interfaz gráfica y están descritos paso a paso en `DOCS/Juegos de prueba.pdf`, con su estado inicial, los valores estudiados y el resultado esperado. Los ficheros que usan están en `EXE/juegos`, en una carpeta por bloque, salvo los del enunciado, que están en `EXE/ejemplos`.

Hay dos tipos de ficheros. Los `partida_*.txt` son partidas preparadas, que se copian encima de `EXE/datos/partida.txt` con el programa cerrado y se abren con CONTINUAR. El resto son ficheros de secuaces o de misiones, que se cargan con los botones IMPORTAR al empezar una partida nueva.
