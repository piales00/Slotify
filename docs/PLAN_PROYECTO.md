# Slotify · Plan del proyecto e implementación

> Documento integral del proyecto **Slotify** (curso *Algoritmos y Estructuras de Datos*): planteamiento, arquitectura, estructuras de datos implementadas con su código real, planificación por cortes, estado de avance y riesgos.
>
> Estado del código documentado: rama `main`, commit `f846567` (*feat: implementar árboles binarios*, 2026-11-04). Fecha de redacción: 2026-11-05.
> Todo fragmento de código de este documento está copiado literalmente del repositorio (`src/main/java/org/slotify/`) y se indica como `Archivo.java · método`. Las cifras de ejecución provienen de corridas reales del programa compilado con `mvn -q compile` (ver [Anexo A](#anexo-a--verificación-realizada)). Lo que no se pudo verificar se marca **[pendiente]**.

---

## Índice

1. [Ficha, resumen ejecutivo e introducción](#1-ficha-resumen-ejecutivo-e-introducción)
2. [Planteamiento del problema y objetivos](#2-planteamiento-del-problema-y-objetivos)
3. [Arquitectura](#3-arquitectura)
4. [Estructuras de datos y módulos](#4-estructuras-de-datos-y-módulos)
   - 4.1 [Matriz 2D del almacén](#41-matriz-2d-del-almacén-arreglo-bidimensional)
   - 4.2 [Catálogo: arreglo 1D, búsquedas y ordenamientos](#42-catálogo-arreglo-1d-búsquedas-y-ordenamientos)
   - 4.3 [Lista enlazada simple de pedidos](#43-lista-enlazada-simple-de-pedidos)
   - 4.4 [Pila estática de cambios (deshacer)](#44-pila-estática-de-cambios-deshacer)
   - 4.5 [Ruta de picking: lista circular](#45-ruta-de-picking-lista-circular-con-orden-en-serpentina)
   - 4.6 [Colas (FIFO y con prioridad)](#46-colas-fifo-y-con-prioridad--no-implementado)
   - 4.7 [Árbol general del almacén](#47-árbol-general-del-almacén)
   - 4.8 [Árbol binario de búsqueda del catálogo](#48-árbol-binario-de-búsqueda-abb-del-catálogo)
   - 4.9 [Árbol AVL](#49-árbol-avl--pendiente-corte-5)
   - 4.10 [Soporte: entrada/salida, resultados de búsqueda y fachada](#410-soporte-entradasalida-resultados-de-búsqueda-y-fachada)
5. [Planificación por cortes y responsables](#5-planificación-por-cortes-y-responsables)
6. [Pendientes, riesgos y mejoras detectadas](#6-pendientes-riesgos-y-mejoras-detectadas)
7. [Glosario y referencias](#7-glosario-y-referencias)
- [Anexo A · Verificación realizada](#anexo-a--verificación-realizada)

---

## 1. Ficha, resumen ejecutivo e introducción

### 1.1 Ficha del proyecto

| Campo | Valor |
|---|---|
| Nombre | **Slotify**: sistema de gestión de almacén, pedidos y rutas de picking |
| Curso | Algoritmos y Estructuras de Datos (código de sílabo 100000I53N, según la nota *06 - Plan Academico AED*) |
| Sección / docente | 39047 · Salvatierra Velarde, Dorio Alejandro (tomado de la diapositiva de integrantes del deck de exposición, `.deck-build/project/slides/equipo.html`; en el informe del Avance 1 estos campos siguen como plantilla) |
| Integrantes | Hurtado García, Jossep Miguel · Pérez Izquierdo, Piero Alessandro · Quispe Mescua, Katherine Andrea · Sanchez Oliva, Abigail Mia · Ortega Márquez, Samuel Alejandro |
| Tipo de aplicación | Consola, Java, sin interfaz gráfica ni persistencia |
| Build | Maven (`pom.xml`: `groupId org.example`, `artifactId Slotify`, `maven.compiler.source/target = 21`), sin dependencias externas |
| Paquete | Uno solo: `org.slotify` (commit `887c153` *fix: poner todo en un solo paquete*) |
| Tamaño | 26 archivos `.java`, 4 236 líneas (`wc -l`) |
| Puntos de entrada | `MainGuiado` (recorrido guiado de 14 pasos) y `MainFachada` (menú de 20 opciones sobre la fachada `Slotify`) |
| Origen | Reimplementación en Java/consola/2D del motor de reslotting **TwinSlot** (Python), ampliada a un mini-WMS (nota *00 - Index*) |
| Planificación | Bóveda Nautilus `01 - Projects/TwinSlot-Java/` (notas 00 a 10) |
| Estado | Corte 4 (árboles) implementado en su mayor parte; AVL (Corte 5) pendiente. Detalle en la [sección 5](#5-planificación-por-cortes-y-responsables) |

### 1.2 Resumen ejecutivo

Slotify es una aplicación de consola en Java que simula la operación de un almacén. Construye la distribución física (paredes, pasillos y estanterías), registra un catálogo de productos, ubica cada producto según su rotación, administra los pedidos de los clientes y genera la ruta de recolección (*picking*). La propuesta parte de una situación habitual en logística: cuando los productos se guardan "donde hay lugar" y no hay una ruta planificada, el operario camina de más y el armado de pedidos se vuelve lento.

El sistema usa estructuras de datos programadas por el equipo, sin colecciones de la biblioteca estándar:

| Estructura | Clase(s) | Uso en el dominio |
|---|---|---|
| Matriz 2D `Celda[][]` | `Almacen`, `Celda`, `EstadoProducto` | Plano del almacén |
| Arreglo 1D `Producto[]` | `Catalogo`, `Producto` | Catálogo, con 2 búsquedas y 7 ordenamientos |
| Lista enlazada simple | `ListaPedidos`, `Nodo`, `Pedido` | Pedidos pendientes, con 3 ordenamientos sobre nodos |
| Pila estática (arreglo) | `PilaCambios`, `Cambio`, `TipoCambio` | Deshacer colocar/retirar productos |
| Lista circular | `RutaPicking`, `NodoParada`, `Parada` | Ruta dock → paradas → dock, ordenada en serpentina |
| Árbol general (primer hijo / siguiente hermano) | `ArbolAlmacen`, `NodoGeneral` | Jerarquía Almacén → Pasillo → Slot |
| Árbol binario de búsqueda | `ArbolCatalogo`, `NodoArbol` | Índice del catálogo por SKU, con 3 recorridos y terminología |

Evidencia verificada sobre el código actual: compila sin errores; en un almacén de 10 × 20 se generan 7 pasillos y 66 estanterías; los 12 productos de ejemplo se colocan con los de mayor rotación junto a la entrada (12/66, 18 % de ocupación); la ruta de picking con los 5 pedidos de ejemplo baja de **18 a 12 celdas** al ordenarla en serpentina; y el ABB del catálogo pasa de altura 11 (degenerado) a altura 4 (balanceado por medianas) con 11 nodos.

### 1.3 Introducción

En la gestión de almacenes, el *picking* (recolectar físicamente los productos de un pedido) suele concentrar la mayor parte del tiempo operativo. Ese tiempo depende de dos decisiones: **dónde se guarda** cada producto (slotting o put-away) y **qué camino** sigue el operario (ruteo). Si los artículos de alta rotación quedan al fondo o el recorrido no se planifica, cada pedido arrastra desplazamientos extra que se repiten toda la jornada.

Ambas decisiones son, en el fondo, problemas de organización de información, y por eso sirven como caso de estudio para el curso. El almacén se modela de forma natural como una **matriz**. El catálogo es una colección que conviene **ordenar y buscar**. Los pedidos son una **secuencia dinámica** que crece y decrece, y la ruta es un **recorrido cerrado** que empieza y termina en el mismo punto. La jerarquía física del almacén y el índice del catálogo encajan como **árboles**.

El objetivo es construir un sistema que integre estas estructuras en una aplicación funcional, donde cada estructura se justifique por el problema que resuelve y cada operación se pueda analizar por su complejidad. El proyecto empezó como una reimplementación en Java de un motor de reslotting previo (TwinSlot) y se amplió hacia un pequeño WMS (*Warehouse Management System*) de consola.

---

## 2. Planteamiento del problema y objetivos

> Esta sección mantiene el contenido de las secciones 1 a 4 del *Informe Final – Avance 1* (`Informe_Final_Avance1_Slotify.docx`) y solo actualiza el estado de los objetivos al código actual.

### 2.1 Problema general

En un almacén sin un criterio de organización, armar un pedido toma más tiempo del necesario. Los productos más solicitados pueden estar lejos del punto de despacho (dock), la mercadería que llega se guarda en el primer espacio libre sin considerar su rotación, los pedidos se registran sin una estructura que permita insertarlos, buscarlos u ordenarlos con facilidad, y el operario recorre los pasillos sin una ruta planificada, retrocediendo o repitiendo tramos. Además, cuando se coloca o retira un producto por error, no hay un mecanismo simple para revertir la operación.

**Problema general:** la gestión ineficiente de la ubicación de productos, del registro de pedidos y de las rutas de recolección en un almacén, y la falta de una herramienta que organice esa información mediante estructuras de datos y algoritmos adecuados.

```mermaid
flowchart BT
    C1["Productos de alta rotación lejos del dock"] --> P
    C2["Almacenamiento 'donde hay lugar'"] --> P
    C3["Catálogo sin orden ni búsqueda eficiente"] --> P
    C4["Pedidos sin estructura de registro"] --> P
    C5["Ruta de recolección sin planificar"] --> P
    C6["Sin forma de revertir cambios"] --> P
    P(["PROBLEMA: gestión ineficiente de ubicación, pedidos y rutas de picking"])
    P --> E1["Mayor tiempo de picking por pedido"]
    P --> E2["Desorden y dificultad para localizar productos"]
    P --> E3["Consultas lentas y errores de registro"]
    P --> E4["Pedidos perdidos o difíciles de priorizar"]
    P --> E5["Recorridos largos y repetidos"]
    P --> E6["Errores de ubicación permanentes"]
```

### 2.2 Causas, efectos y respuesta de Slotify

| Causa | Efecto | Respuesta en Slotify |
|---|---|---|
| Productos de alta rotación lejos del dock | Mayor tiempo de picking por pedido | Ubicación por rotación en la matriz `Celda[][]` (los de mayor rotación, más cerca de la entrada) |
| Almacenamiento "donde hay lugar" | Desorden y dificultad para localizar productos | Búsqueda de ubicación por SKU (pasillo, fila, columna) y vista por pasillo |
| Catálogo sin orden ni búsqueda eficiente | Consultas lentas y errores de registro | Arreglo `Producto[]` con búsqueda lineal/binaria y 7 algoritmos de ordenamiento; índice ABB por SKU |
| Pedidos sin estructura de registro | Pedidos perdidos o difíciles de priorizar | Lista enlazada simple: inserción al inicio/final, eliminación, búsqueda y ordenamiento |
| Ruta de recolección sin planificar | Recorridos largos y repetidos | Lista circular dock → paradas → dock, ordenada en serpentina (S-shape) |
| Sin forma de revertir cambios | Errores de ubicación permanentes | Pila estática de cambios (LIFO) para deshacer la última operación |

### 2.3 Preguntas del proyecto

1. ¿Cómo representar la distribución física de un almacén (paredes, pasillos y estanterías) para ubicar y localizar productos rápido?
2. ¿Cómo organizar el catálogo para buscar y ordenar productos de forma eficiente por distintos criterios (nombre, SKU, rotación, peso, volumen, familia, clasificación ABC)?
3. ¿Qué estructura de datos permite registrar, eliminar, recorrer, buscar y ordenar pedidos cuya cantidad cambia durante la operación?
4. ¿Cómo modelar una ruta de picking que salga del dock y regrese a él, y cómo ordenarla para reducir la distancia recorrida?
5. ¿Cómo permitir que el usuario deshaga los cambios de ubicación hechos en el almacén?
6. ¿Cuál es la complejidad temporal y espacial de las operaciones implementadas y cómo se comportan con distintos volúmenes de datos?

### 2.4 Alcance

| Incluido | Fuera del alcance actual |
|---|---|
| Construcción del almacén por consola (filas 5–20, columnas 5–30) con pasillos y estanterías generados automáticamente | Interfaz gráfica |
| Catálogo de productos (SKU, familia, volumen, peso, rotación, ABC, herramienta de picking) con alta, actualización, búsqueda, ordenamiento y eliminación | Persistencia en base de datos o archivos |
| Ubicación de productos por rotación y búsqueda de ubicación por SKU | Reslotting automático (la reorganización la decide el usuario) |
| Pedidos en lista enlazada y ruta de picking en lista circular con orden en serpentina | Algoritmos de ruta óptima (p. ej., Dijkstra o 2-opt), previstos como mejora futura |
| Deshacer cambios de ubicación mediante una pila estática | Uso de colecciones de Java (`ArrayList`, `LinkedList`): las estructuras son propias |
| Árbol general de la jerarquía del almacén y ABB del catálogo (agregado después del Avance 1) | — |

> Nota: el plan de Nautilus (*04 - Modulos y Alcance*) define un alcance mayor (put-away con capacidad y compatibilidad de familias, heat, importación CSV, oleadas, colas con prioridad, distancias en metros). La tabla de arriba es el alcance **declarado en el informe**; lo que falta del plan se lista en la [sección 6](#6-pendientes-riesgos-y-mejoras-detectadas).

### 2.5 Objetivos

**Objetivo general.** Diseñar e implementar una aplicación de consola en Java que gestione la ubicación de productos, el registro de pedidos y la generación de rutas de picking en un almacén, usando estructuras de datos implementadas por el equipo (matriz, arreglo, lista enlazada, lista circular, pila y árboles) y algoritmos de búsqueda y ordenamiento, y analizando la complejidad computacional de sus operaciones.

**Objetivos específicos.**

1. **OE1.** Modelar el almacén como una matriz bidimensional de celdas que distinga paredes, pasillos, espacios libres y ocupados, y ubicar los productos según su rotación.
2. **OE2.** Implementar el catálogo sobre un arreglo, con alta, actualización y eliminación, búsqueda lineal y binaria, y siete algoritmos de ordenamiento (burbuja, selección, inserción, Shell, Merge, Quick y Heap sort).
3. **OE3.** Implementar una lista enlazada simple para los pedidos, con inserción al inicio y al final, eliminación, recorrido, búsqueda por código o SKU y ordenamiento sobre nodos.
4. **OE4.** Construir la ruta de picking como una lista circular que salga del dock y regrese a él, y ordenarla en serpentina (S-shape) para reducir la distancia recorrida.
5. **OE5.** Implementar una pila estática que registre los cambios de ubicación y permita deshacer la última operación.
6. **OE6.** Incorporar árboles para indexar el catálogo y la jerarquía del almacén.
7. **OE7.** Analizar la complejidad temporal y espacial de las operaciones y validarlas con pruebas de ejecución.

### 2.6 Objetivos, estructuras y estado actual

| N.° | Estructura | Clases | Estado en el Avance 1 | **Estado actual (commit `f846567`)** |
|---|---|---|---|---|
| OE1 | Matriz 2D | `Almacen`, `Celda`, `EstadoProducto` | Implementado | Implementado |
| OE2 | Arreglo | `Catalogo`, `Producto`, `ResultadoBusqueda` | Implementado | Implementado |
| OE3 | Lista enlazada simple | `ListaPedidos`, `Nodo`, `Pedido`, `ResultadoBusquedaPedido` | Implementado | Implementado |
| OE4 | Lista circular | `RutaPicking`, `NodoParada`, `Parada` | Implementado | Implementado (solo accesible desde `MainFachada`, opción 20) |
| OE5 | Pila estática | `PilaCambios`, `Cambio`, `TipoCambio` | Implementado | Implementado (solo accesible desde `MainFachada`, opciones 4–7 y 9) |
| OE6 | Árboles | `ArbolCatalogo`, `ArbolAlmacen`, `NodoArbol`, `NodoGeneral` | En desarrollo | **Implementado**: árbol general + ABB con recorridos, terminología y tipos. **Pendiente**: AVL con rotaciones (Corte 5) |
| OE7 | — | Todas | Pendiente | **Parcial**: complejidad documentada (este documento, `DOCUMENTACION.md`, `LISTAS-ENLAZADAS.md`); no hay pruebas automatizadas (`src/test` no existe) ni pruebas con distintos volúmenes **[pendiente]** |

---

## 3. Arquitectura

### 3.1 Módulos (un solo paquete `org.slotify`)

La nota *01 - Arquitectura* proponía un paquete por módulo (`com.twinslot.almacen`, `catalogo`, `putaway`, `ruteo`, `pedidos`, `heat`, `consola`). En el código se unificó todo en `org.slotify`. Los módulos lógicos son estos:

| Módulo lógico | Clases | Estructura | Líneas |
|---|---|---|---|
| M1 Almacén | `Almacen`, `Celda`, `EstadoProducto` | Matriz 2D | 326 + 41 + 12 |
| M2 Catálogo | `Catalogo`, `Producto`, `ResultadoBusqueda` | Arreglo 1D | 367 + 113 + 19 |
| M5 Pedidos | `ListaPedidos`, `Nodo`, `Pedido`, `ResultadoBusquedaPedido` | Lista enlazada simple | 363 + 30 + 55 + 28 |
| Deshacer | `PilaCambios`, `Cambio`, `TipoCambio` | Pila estática | 71 + 39 + 5 |
| M4 Ruteo | `RutaPicking`, `NodoParada`, `Parada` | Lista circular | 187 + 27 + 68 |
| Jerarquía | `ArbolAlmacen`, `NodoGeneral` | Árbol general | 109 + 55 |
| Índice | `ArbolCatalogo`, `NodoArbol` | ABB | 469 + 44 |
| Datos de ejemplo | `DatosIniciales` | — | 31 |
| M7 Consola | `MainGuiado`, `MainFachada`, `Slotify` (fachada), `Utils`, `SharedScanner` | — | 643 + 523 + 459 + 123 + 29 |

### 3.2 Diagrama de clases

```mermaid
classDiagram
    direction LR

    class EstadoProducto {
        <<enumeration>>
        VACIO
        OCUPADO
        PARED
        PASILLO
        +esTransitable() boolean
    }
    class TipoCambio {
        <<enumeration>>
        COLOCAR
        RETIRAR
    }

    class Producto {
        -String nombre
        -String SKU
        -String familia
        -Double volumen
        -Double peso
        -int rotacion
        -String clasificacion
        -String herramientaPicking
        +int posicion
    }
    class Celda {
        -Producto producto
        -EstadoProducto estado
        -int pasillo
    }
    class Almacen {
        <<Singleton>>
        -Almacen INSTANCIA$
        -Celda[][] almacen
        -int filas
        -int columnas
        -int pasillos
        -int entradaFila
        -int entradaColumna
        +crearAlmacen(int, int)$ Almacen
        +llenarAlmacen()$
        +agregarProducto(Producto, int, int)$ boolean
        +eliminarProducto(int, int)$ Producto
        +buscarUbicacion(String)$ int[]
        +ubicarProductos(Catalogo)$ int
        +mostrarAlmacen()$
        +mostrarProductosPorPasillo()$
    }
    class Catalogo {
        -Producto[] productos
        -int totalProductos
        +int numeroActualProductos
        -boolean ordenadoPorNombre
        +agregarProducto(Producto) boolean
        +eliminarProducto(String) Producto
        +actualizarProducto(Producto, Producto)
        +buscarProductoLineal(String) ResultadoBusqueda
        +buscarProductoBinario(String) ResultadoBusqueda
        +ordenarProductosPorNombre()
        +ordenarProductosPorRotacion()
        +ordenarProductosPorClasificacion()
        +ordenarProductosPorPeso()
        +ordenarProductosPorSKU()
        +ordenarProductosPorVolumen()
        +ordenarProductosPorFamilia()
        +copiarCatalogo() Catalogo
    }
    class ResultadoBusqueda {
        -Producto producto
        -int comparaciones
    }

    class Pedido {
        -String codigo
        -String cliente
        -String SKU
        -int cantidad
    }
    class Nodo {
        -Pedido dato
        -Nodo siguiente
    }
    class ListaPedidos {
        -Nodo cabeza
        -int numeroActualPedidos
        +insertarAlInicio(Pedido)
        +insertarAlFinal(Pedido)
        +eliminarPorCodigo(String) Pedido
        +recorrer()
        +obtenerPorPosicion(int) Pedido
        +buscarPorCodigo(String) ResultadoBusquedaPedido
        +buscarPorSKU(String) Pedido
        +ordenarPorCodigo()
        +ordenarPorCantidad()
        +ordenarPorCliente()
        +aArreglo() Pedido[]
    }
    class ResultadoBusquedaPedido {
        -Pedido pedido
        -int comparaciones
        -int posicion
    }

    class Cambio {
        -TipoCambio tipo
        -Producto producto
        -int fila
        -int columna
    }
    class PilaCambios {
        -Cambio[] elementos
        -int tope
        +push(Cambio) boolean
        +pop() Cambio
        +peek() Cambio
        +vaciar()
    }

    class Parada {
        -String codigoPedido
        -String sku
        -int cantidad
        -int fila
        -int columna
        -int pasillo
        -boolean dock
        +dock(int, int)$ Parada
        +distanciaA(Parada) int
    }
    class NodoParada {
        -Parada dato
        -NodoParada siguiente
    }
    class RutaPicking {
        -NodoParada dock
        -NodoParada cola
        -int numeroParadas
        +agregarParada(Parada)
        +recogerParada(String) Parada
        +distanciaTotal() int
        +ordenarSerpentina()
        +recorrer()
    }

    class NodoGeneral {
        -String dato
        -NodoGeneral primerHijo
        -NodoGeneral siguienteHermano
        +agregarHijo(String) NodoGeneral
        +grado() int
    }
    class ArbolAlmacen {
        -NodoGeneral raiz
        +construir()
        +mostrar()
        +contarHojas() int
        +contarNodos() int
        +altura() int
        +grado() int
    }
    class NodoArbol {
        -Producto dato
        -NodoArbol izquierdo
        -NodoArbol derecho
    }
    class ArbolCatalogo {
        -NodoArbol raiz
        -int numeroNodos
        +cargarDesde(Catalogo)
        +cargarBalanceado(Catalogo)
        +insertar(Producto) boolean
        +buscar(String) ResultadoBusqueda
        +eliminar(String) Producto
        +preorden() String
        +inorden() String
        +postorden() String
        +altura() int
        +esLleno() boolean
        +esCompleto() boolean
        +esBalanceado() boolean
    }

    class Slotify {
        <<Fachada>>
        -Catalogo catalogo
        -ListaPedidos pedidos
        -PilaCambios historial
        -RutaPicking ruta
        +colocarProducto(Producto, int, int) boolean
        +retirarDeUbicacion(int, int) Producto
        +deshacer() Cambio
        +armarRuta() int
    }
    class CambioProducto {
        <<record>>
        boolean actualizado
        String ubicacionSincronizada
    }
    class BajaProducto {
        <<record>>
        Producto producto
        String ubicacionLiberada
    }
    class OrdenCatalogo {
        <<enumeration>>
        NOMBRE ROTACION CLASIFICACION PESO SKU VOLUMEN FAMILIA
    }
    class OrdenPedidos {
        <<enumeration>>
        CODIGO CANTIDAD CLIENTE
    }
    class MainGuiado
    class MainFachada
    class DatosIniciales {
        +cargarProductos(Catalogo)$
        +cargarPedidos(ListaPedidos)$
    }
    class Utils {
        +leerTexto(String)$ String
        +leerEntero(String, int, int)$ int
        +confirmar(String)$ boolean
        +crearNuevoProducto()$ Producto
        +pausa()$
    }
    class SharedScanner {
        <<Singleton>>
        -Scanner sc
        +getInstancia()$ SharedScanner
    }

    Almacen "1" *-- "filas x columnas" Celda
    Celda --> EstadoProducto
    Celda o-- "0..1" Producto
    Almacen ..> Catalogo : ubicarProductos
    Catalogo "1" o-- "0..*" Producto
    Catalogo ..> ResultadoBusqueda
    ListaPedidos "1" *-- "0..*" Nodo
    Nodo --> Nodo : siguiente
    Nodo o-- Pedido
    ListaPedidos ..> ResultadoBusquedaPedido
    PilaCambios "1" *-- "0..capacidad" Cambio
    Cambio --> TipoCambio
    Cambio o-- Producto
    RutaPicking "1" *-- "1..*" NodoParada
    NodoParada --> NodoParada : siguiente (circular)
    NodoParada o-- Parada
    ArbolAlmacen *-- NodoGeneral
    NodoGeneral --> NodoGeneral : primerHijo / siguienteHermano
    ArbolAlmacen ..> Almacen : construir
    ArbolCatalogo *-- NodoArbol
    NodoArbol --> NodoArbol : izquierdo / derecho
    NodoArbol o-- Producto
    ArbolCatalogo ..> Catalogo : cargarDesde / cargarBalanceado
    Slotify o-- Catalogo
    Slotify o-- ListaPedidos
    Slotify o-- PilaCambios
    Slotify o-- RutaPicking
    Slotify ..> Almacen
    Slotify ..> CambioProducto
    Slotify ..> BajaProducto
    Slotify ..> OrdenCatalogo
    Slotify ..> OrdenPedidos
    MainFachada --> Slotify
    MainGuiado --> Catalogo
    MainGuiado --> ListaPedidos
    MainGuiado --> ArbolCatalogo
    MainGuiado ..> ArbolAlmacen
    MainGuiado ..> Almacen
    DatosIniciales ..> Catalogo
    DatosIniciales ..> ListaPedidos
    Utils ..> SharedScanner
    Utils ..> Producto
```

### 3.3 Flujo de datos

```mermaid
flowchart LR
    U(["Usuario (consola)"]) --> MG["MainGuiado<br/>14 pasos"]
    U --> MF["MainFachada<br/>menú 0–20"]
    MF --> F["Slotify (fachada)"]
    IO["Utils + SharedScanner<br/>(un solo Scanner)"] -.lectura validada.- MG
    IO -.- MF

    DI["DatosIniciales<br/>12 productos · 5 pedidos"] --> CAT
    DI --> LP

    MG --> CAT["Catalogo<br/>Producto[] (cap. 50)"]
    MG --> ALM["Almacen<br/>Celda[][]"]
    MG --> LP["ListaPedidos<br/>lista enlazada"]
    F --> CAT
    F --> ALM
    F --> LP
    F --> PILA["PilaCambios<br/>Cambio[] (cap. 10)"]
    F --> RUTA["RutaPicking<br/>lista circular"]

    CAT -- "copiarCatalogo + orden por rotación" --> ALM
    ALM -- "colocar / retirar → push(Cambio)" --> PILA
    PILA -- "pop() → operación inversa" --> ALM
    LP -- "aArreglo()" --> RUTA
    ALM -- "buscarUbicacion(SKU) → Parada(fila, col, pasillo)" --> RUTA
    CAT -- "cargarDesde / cargarBalanceado" --> ABB["ArbolCatalogo (ABB por SKU)"]
    ALM -- "construir() (celdas OCUPADO)" --> AG["ArbolAlmacen (árbol general)"]
    MG --> ABB
    MG --> AG
```

### 3.4 Recorrido guiado (`MainGuiado`), 14 pasos

`TOTAL_PASOS = 14`. Estado estático: `Catalogo catalogo = new Catalogo(50)`, `ListaPedidos pedidos`, `ArbolCatalogo arbol`. El almacén es el singleton `Almacen`.

| Paso | Método | Estructura | Qué hace / operaciones invocadas |
|---|---|---|---|
| 1 | `pasoCrearAlmacen` | Matriz 2D | Pide filas (5–20) y columnas (5–30); `Almacen.crearAlmacen` → `llenarAlmacen`; muestra el plano vacío |
| 2 | `pasoCargarCatalogo` | Arreglo | `DatosIniciales.cargarProductos` (12 productos) y `catalogo.mostrarTabla()` |
| 3 | `pasoLlenarAlmacen` | Matriz + arreglo | `Almacen.ubicarProductos(catalogo)`: celdas libres ordenadas por distancia a la entrada y copia del catálogo ordenada por rotación (selection sort) |
| 4 | `pasoProductosPorPasillo` | Matriz | `Almacen.mostrarProductosPorPasillo()` |
| 5 | `pasoAgregarProducto` *(opcional)* | Arreglo + matriz | `Utils.crearNuevoProducto`, control de SKU duplicado (`buscarProductoPorSKU`), `catalogo.agregarProducto`, `Almacen.agregarProducto(fila, col)` |
| 6 | `pasoActualizarProducto` *(opcional)* | Arreglo + matriz | `catalogo.actualizarProducto` y resincroniza la celda (`eliminarProducto` + `agregarProducto`) |
| 7 | `pasoOrdenarCatalogo` | Arreglo | Bucle con los 7 ordenamientos (nombre/Bubble, rotación/Selection, clasificación/Insertion, peso/Shell, SKU/Merge, volumen/Quick, familia/Heap) |
| 8 | `pasoBuscarProducto` | Arreglo | Búsqueda lineal o binaria por nombre, informa el n.º de comparaciones |
| 9 | `pasoBuscarUbicacion` | Matriz | `Almacen.buscarUbicacion(sku)` + `describirUbicacion` |
| 10 | `pasoRetirarProducto` | Matriz | `Almacen.eliminarProducto(fila, col)`: libera la celda; el producto sigue en el catálogo |
| 11 | `pasoEliminarProducto` | Arreglo + matriz | `catalogo.eliminarProducto(nombre)` (desplazamiento) y libera su celda si estaba colocado |
| 12 | `pasoPedidos` | Lista enlazada | Carga 5 pedidos; inserta al inicio y al final; elimina; `recorrerPedidos` (recorrido, `contarNodos`, `totalUnidades`, `obtenerPorPosicion`); `buscarPedido` (por código con conteo y por SKU, `contarPedidosDeCliente`); `ordenarPedidos` (3 algoritmos) |
| 13 | `pasoArboles` | Árbol general + ABB | `arbolGeneralAlmacen`, `arbolBinarioDegenerado`, `arbolBinarioBalanceado`, `recorridosArbol`, `tiposDeArbol`, `operacionesArbol` (insertar, buscar con camino, describir nodo, eliminar) |
| 14 | `pasoResumenFinal` | Todas | Tabla del catálogo, plano del almacén y tabla de pedidos |

> **Importante:** `MainGuiado` **no** muestra la pila de cambios ni la ruta de picking. Esas dos estructuras solo se ejercitan desde `MainFachada` (opciones 4–7, 9 y 20). Ver [riesgo R6](#6-pendientes-riesgos-y-mejoras-detectadas).

### 3.5 Menú de la fachada (`MainFachada`)

`prepararSistema()` crea el almacén, carga el catálogo de ejemplo, llena el almacén y carga los pedidos de ejemplo. Después se muestra el menú (`Utils.leerEntero("Elige una opción: ", 0, 20)`):

| Grupo | Opciones |
|---|---|
| Almacén | 1 Ver almacén · 2 Productos por pasillo · 3 Buscar ubicación · 4 Colocar un producto del catálogo · 5 Retirar un producto |
| Deshacer (pila estática) | 6 Deshacer último cambio · 7 Ver pila de cambios |
| Catálogo (arreglo) | 8 Ver · 9 Agregar y colocar · 10 Actualizar · 11 Ordenar · 12 Buscar por nombre · 13 Eliminar |
| Pedidos (lista enlazada) | 14 Ver · 15 Registrar · 16 Eliminar · 17 Recorrer · 18 Buscar · 19 Ordenar |
| Ruta (lista circular) | 20 Armar y recorrer la ruta |
| — | 0 Salir |

### 3.6 Patrones de diseño presentes

| Patrón | Dónde | Observación |
|---|---|---|
| Singleton | `Almacen.INSTANCIA` | Mezcla API estática (`Almacen.agregarProducto(...)`) con getters de instancia (`getFilas()`); `crearAlmacen` reemplaza la instancia |
| Singleton (holder idiom) | `SharedScanner.Propietario` | Un único `Scanner` sobre `System.in`, creado de forma perezosa |
| Fachada | `Slotify` | `MainFachada` solo lee y muestra; la fachada coordina catálogo, almacén, pedidos, pila y ruta |
| Objeto resultado | `ResultadoBusqueda`, `ResultadoBusquedaPedido`, records `CambioProducto`/`BajaProducto` | Devuelven el dato junto con métricas (comparaciones, posición) o el efecto colateral |

---

## 4. Estructuras de datos y módulos

> **Convención de complejidad.** Se da el **caso promedio** y solo en función de **n**, con n definido en cada tabla. Cuando el peor caso difiere de forma relevante, se aclara entre paréntesis.

### 4.1 Matriz 2D del almacén (arreglo bidimensional)

**Unidad del curso:** 1, arreglos 2D (PC1). **Clases:** `Almacen`, `Celda`, `EstadoProducto`.

#### Objetivo
Representar el plano físico del almacén como un tablero `Celda[filas][columnas]`. Cada celda tiene un estado (`PARED`, `PASILLO`, `VACIO`, `OCUPADO`), el número de pasillo al que pertenece y, si está ocupada, el producto que guarda.

#### Lógica
- **Bordes** (fila 0, última fila, columna 0, última columna) → `PARED`.
- **Primera y última fila interior** (filas 1 y `filas-2`) → `PASILLO` transversal.
- **Interior**: con `k = j - 1`, el patrón se repite cada 3 columnas: `k % 3 == 0` es columna de pasillo (`P1`, `P2`, …); `k % 3 == 1` es estantería asignada a ese pasillo; `k % 3 == 2` es estantería asignada al pasillo siguiente. Si la penúltima columna cae en `k % 3 == 2`, se vuelve pasillo extra.
- **Entrada / dock** en `(filas-1, 1)`, marcada `▲`.
- **Ubicación por rotación** (`ubicarProductos`): (1) junta las celdas `VACIO` en un arreglo y lo mantiene ordenado por distancia Manhattan a la entrada (inserción ordenada); (2) copia el catálogo y la ordena por rotación descendente (selection sort); (3) asigna el i-ésimo producto más rotado a la i-ésima celda más cercana.

Plano real generado con 10 × 20 tras el paso 3 (salida de `Almacen.mostrarAlmacen`):

```
    0  1  2  3  4  5  6  7  8  9  10 11 12 13 14 15 16 17 18 19
       P1       P2       P3       P4       P5       P6    P7
 0  ████████████████████████████████████████████████████████████
 1  ███ ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  · ███
 2  ███ · [ ][ ] · [ ][ ] · [ ][ ] · [ ][ ] · [ ][ ] · [ ] · ███
 3  ███ · [B][ ] · [ ][ ] · [ ][ ] · [ ][ ] · [ ][ ] · [ ] · ███
 4  ███ · [B][C] · [ ][ ] · [ ][ ] · [ ][ ] · [ ][ ] · [ ] · ███
 5  ███ · [A][B] · [ ][ ] · [ ][ ] · [ ][ ] · [ ][ ] · [ ] · ███
 6  ███ · [A][A] · [C][ ] · [ ][ ] · [ ][ ] · [ ][ ] · [ ] · ███
 7  ███ · [A][A] · [B][C] · [ ][ ] · [ ][ ] · [ ][ ] · [ ] · ███
 8  ███ ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  · ███
 9  ███ ▲ ██████████████████████████████████████████████████████
  Tamaño: 10x20  |  Pasillos: 7  |  Ocupación: 12/66 (18%)
```

```mermaid
flowchart LR
    A["Celdas VACIO"] -->|"inserción ordenada por<br/>distancia Manhattan a ▲"| L["libres[] (cercana → lejana)"]
    C["Catalogo"] -->|"copiarCatalogo()"| K["copia"]
    K -->|"ordenarProductosPorRotacion()<br/>(selection sort ↓)"| O["más rotado → menos rotado"]
    L --> Z{"emparejar i-ésimo con i-ésimo"}
    O --> Z
    Z --> M["Celda[][]: OCUPADO + producto"]
```

#### Pseudocódigo (`ubicarProductos`)
```
Inicio
    libres <- arreglo vacío; total <- 0
    Para cada celda (i, j) de la matriz
        Si celda = VACIO
            pos <- total - 1
            Mientras pos >= 0 y dist(libres[pos]) > dist((i, j))
                libres[pos + 1] <- libres[pos]; pos <- pos - 1
            libres[pos + 1] <- (i, j); total <- total + 1
    copia <- copiar(catálogo); ordenar copia por rotación descendente
    siguiente <- 0
    Para cada producto p de copia
        Si p ya está en el almacén: continuar
        Si siguiente = total: error "sin espacio"; salir
        colocar p en libres[siguiente]; siguiente <- siguiente + 1
Fin
```

#### Código real

`Almacen.java · llenarAlmacen`
```java
  public static void llenarAlmacen() {

    Celda[][] almacen = INSTANCIA.almacen;
    int filas = INSTANCIA.filas;
    int columnas = INSTANCIA.columnas;
    INSTANCIA.pasillos = 0;

    for (int i = 0; i < filas; i++) {
      for (int j = 0; j < columnas; j++) {

        // para el borde y la pared, revisen todo el codigo y luego lo terminan pls
        if (i == 0 || i == filas - 1 || j == 0 || j == columnas - 1) {
          almacen[i][j] = new Celda(EstadoProducto.PARED);
          continue;
        }

        // Primera y última fila interior
        if (i == 1 || i == filas - 2) {
          almacen[i][j] = new Celda(EstadoProducto.PASILLO);
          continue;
        }

        int k = j - 1; // posición dentro de
        int numeroPasillo = k / 3 + 1;
        boolean ultimaColumna = j == columnas - 2;

        if (k % 3 == 0) {
          almacen[i][j] = new Celda(EstadoProducto.PASILLO, numeroPasillo);
          INSTANCIA.pasillos = Math.max(INSTANCIA.pasillos, numeroPasillo);
        } else if (k % 3 == 2 && ultimaColumna) {
          almacen[i][j] = new Celda(EstadoProducto.PASILLO, numeroPasillo + 1);
          INSTANCIA.pasillos = Math.max(INSTANCIA.pasillos, numeroPasillo + 1);
        } else if (k % 3 == 1) {
          almacen[i][j] = new Celda(EstadoProducto.VACIO, numeroPasillo);
        } else {
          almacen[i][j] = new Celda(EstadoProducto.VACIO, numeroPasillo + 1);
        }
      }
    }

    almacen[INSTANCIA.entradaFila][INSTANCIA.entradaColumna] = new Celda(EstadoProducto.PASILLO);
  }
```

`Almacen.java · agregarProducto`
```java
  public static boolean agregarProducto(Producto producto, int fila, int columna) {
    if (!posicionValida(fila, columna)) {
      Utils.error("La posición (" + fila + ", " + columna + ") está fuera del almacén.");
      return false;
    }

    Celda celda = INSTANCIA.almacen[fila][columna];
    if (celda.getEstado() != EstadoProducto.VACIO) {
      Utils.error("No se puede colocar ahí: la celda es " + celda.getEstado() + ".");
      return false;
    }

    celda.setProducto(producto);
    celda.setEstado(EstadoProducto.OCUPADO);
    return true;
  }
```

`Almacen.java · buscarUbicacion`
```java
  public static int[] buscarUbicacion(String sku) {
    Celda[][] almacen = INSTANCIA.almacen;
    for (int i = 0; i < almacen.length; i++) {
      for (int j = 0; j < almacen[i].length; j++) {
        Producto producto = almacen[i][j].getProducto();
        if (producto != null && producto.getSKU().equalsIgnoreCase(sku)) {
          return new int[] { i, j };
        }
      }
    }
    return null;
  }
```

`Almacen.java · ubicarProductos`
```java
  public static int ubicarProductos(Catalogo catalogo) {
    Celda[][] almacen = INSTANCIA.almacen;

    int[][] libres = new int[INSTANCIA.filas * INSTANCIA.columnas][];
    int totalLibres = 0;
    for (int i = 0; i < almacen.length; i++) {
      for (int j = 0; j < almacen[i].length; j++) {
        if (almacen[i][j].getEstado() == EstadoProducto.VACIO) {
          int[] actual = { i, j };
          int pos = totalLibres - 1;
          while (pos >= 0 && distanciaEntrada(libres[pos]) > distanciaEntrada(actual)) {
            libres[pos + 1] = libres[pos];
            pos--;
          }
          libres[pos + 1] = actual;
          totalLibres++;
        }
      }
    }

    Catalogo copia = catalogo.copiarCatalogo();
    copia.ordenarProductosPorRotacion();

    int colocados = 0;
    int siguienteLibre = 0;
    for (int p = 0; p < copia.numeroActualProductos; p++) {
      Producto producto = copia.getProducto(p);
      if (buscarUbicacion(producto.getSKU()) != null) {
        continue;
      }
      if (siguienteLibre == totalLibres) {
        Utils.error("No hay más espacio: " + (copia.numeroActualProductos - p) + " producto(s) sin ubicar.");
        break;
      }
      int[] celda = libres[siguienteLibre++];
      agregarProducto(producto, celda[0], celda[1]);
      colocados++;
    }
    return colocados;
  }
```

#### Complejidad (n = número de celdas = filas × columnas)

| Operación | Promedio | Comentario |
|---|---|---|
| `crearAlmacen` / `llenarAlmacen` | O(n) | Una pasada por la matriz |
| `agregarProducto`, `eliminarProducto`, `getCelda` | O(1) | Acceso directo `almacen[f][c]` |
| `buscarUbicacion(sku)` | O(n) | Recorrido secuencial de la matriz |
| `mostrarAlmacen`, `estantesLibres`, `estantesOcupados` | O(n) | `contarEstado` recorre la matriz |
| `mostrarProductosPorPasillo` | O(n²) (P · n, con P pasillos ≤ n) | Recorre toda la matriz una vez por pasillo |
| `ubicarProductos` | O(n²) | Inserción ordenada de hasta n celdas libres, más un `buscarUbicacion` O(n) por producto |
| Espacio | O(n) | La matriz más el arreglo auxiliar `libres` |

#### En `MainGuiado`
Pasos **1** (crear y ver vacío), **3** (llenar por rotación), **4** (por pasillo), **5** (colocar en una celda elegida), **9** (buscar ubicación), **10** (retirar) y **14** (estado final).

---

### 4.2 Catálogo: arreglo 1D, búsquedas y ordenamientos

**Unidad del curso:** 1, arreglos 1D, más búsquedas y ordenamientos. **Clases:** `Catalogo`, `Producto`, `ResultadoBusqueda`.

#### Objetivo
Guardar los productos en un arreglo de capacidad fija (`new Catalogo(50)`) con alta, baja, actualización, copia, dos búsquedas con conteo de comparaciones y siete ordenamientos, uno por criterio.

#### Lógica
- **Alta** al final (`productos[numeroActualProductos]`); si está lleno, avisa "SE HA ALCANZADO EL LIMITE".
- **Baja** por nombre: localiza el producto (búsqueda lineal) y **desplaza** a la izquierda los elementos siguientes.
- **Actualizar**: reemplaza en `productos[producto.posicion]`.
- `Producto.posicion` guarda el índice; `actualizarPosiciones()` lo recalcula tras cada ordenamiento o baja.
- **Búsqueda binaria** por nombre: si la bandera `ordenadoPorNombre` es falsa, primero ordena con Bubble sort.

```
productos (capacidad 50, numeroActualProductos = 12)
 índice:  0        1        2        ...  11       12   ...  49
        [SKU-001][SKU-002][SKU-003] ... [SKU-012][null] ... [null]
                                                  ^ siguiente alta
Baja de índice 2:  [001][002][004][005]...[012][null]   (desplazamiento ←)
```

| Criterio | Método | Algoritmo | Orden |
|---|---|---|---|
| Nombre | `ordenarProductosPorNombre` | Bubble sort | A → Z (ignora mayúsculas) |
| Rotación | `ordenarProductosPorRotacion` | Selection sort | Mayor → menor |
| Clasificación ABC | `ordenarProductosPorClasificacion` | Insertion sort | A → C |
| Peso | `ordenarProductosPorPeso` | Shell sort (gap n/2) | Menor → mayor |
| SKU | `ordenarProductosPorSKU` | Merge sort | A → Z |
| Volumen | `ordenarProductosPorVolumen` | Quick sort (pivote = último, Lomuto) | Menor → mayor |
| Familia | `ordenarProductosPorFamilia` | Heap sort (max-heap) | A → Z |

#### Pseudocódigo (búsqueda binaria)
```
Inicio
    Si no ordenadoPorNombre: ordenar por nombre (burbuja)
    inicio <- 0; fin <- n - 1; comparaciones <- 0
    Mientras inicio <= fin
        medio <- (inicio + fin) / 2; comparaciones <- comparaciones + 1
        Si nombre(medio) = buscado: retornar (producto, comparaciones)
        Si nombre(medio) < buscado: inicio <- medio + 1
        Sino: fin <- medio - 1
    retornar (null, comparaciones)
Fin
```

#### Código real

`Catalogo.java · agregarProducto` y `Catalogo.java · eliminarProducto`
```java
  public boolean agregarProducto(Producto producto) {
    if (this.numeroActualProductos == totalProductos) {
      System.out.println("SE HA ALCANZADO EL LIMITE, POR FAVOR EXTENDER EL TAMAÑO");
      return false;
    }

    this.productos[this.numeroActualProductos] = producto;
    producto.posicion = numeroActualProductos;
    numeroActualProductos++;
    ordenadoPorNombre = false;
    return true;
  }

  public Producto eliminarProducto(String nombreProducto) {
    Producto producto = buscarProducto(nombreProducto);
    if (producto == null) {
      return null;
    }

    for (int i = producto.posicion; i < numeroActualProductos - 1; i++) {
      productos[i] = productos[i + 1];
    }
    productos[numeroActualProductos - 1] = null;
    numeroActualProductos--;
    actualizarPosiciones();
    return producto;
  }
```

`Catalogo.java · buscarProductoLineal`
```java
  public ResultadoBusqueda buscarProductoLineal(String nombre) {
    int comparaciones = 0;
    for (int i = 0; i < numeroActualProductos; i++) {
      comparaciones++;
      if (productos[i].getNombre().equalsIgnoreCase(nombre)) {
        return new ResultadoBusqueda(productos[i], comparaciones);
      }
    }
    return new ResultadoBusqueda(null, comparaciones);
  }
```

`Catalogo.java · buscarProductoBinario`
```java
  public ResultadoBusqueda buscarProductoBinario(String nombre) {
    if (!ordenadoPorNombre) {
      ordenarProductosPorNombre();
    }

    int inicio = 0;
    int fin = numeroActualProductos - 1;
    int comparaciones = 0;

    while (inicio <= fin) {
      int medio = (inicio + fin) / 2;
      int comparacion = productos[medio].getNombre().compareToIgnoreCase(nombre);
      comparaciones++;

      if (comparacion == 0) {
        return new ResultadoBusqueda(productos[medio], comparaciones);
      } else if (comparacion < 0) {
        inicio = medio + 1;
      } else {
        fin = medio - 1;
      }
    }

    return new ResultadoBusqueda(null, comparaciones);
  }
```

`Catalogo.java · ordenarProductosPorNombre` (Bubble sort)
```java
  public void ordenarProductosPorNombre() {
    // metodo de bubble sort
    for (int i = 0; i < numeroActualProductos - 1; i++) {
      for (int j = 0; j < numeroActualProductos - 1 - i; j++) {
        Producto temp;
        int comparacion = productos[j].getNombre().compareToIgnoreCase(productos[j + 1].getNombre());
        if (comparacion > 0) {
          temp = productos[j];
          productos[j] = productos[j + 1];
          productos[j + 1] = temp;
        }

      }
    }
    actualizarPosiciones();
    ordenadoPorNombre = true;
  }
```

`Catalogo.java · ordenarProductosPorRotacion` (Selection sort)
```java
  public void ordenarProductosPorRotacion() {
    // Selection sort
    for (int i = 0; i < numeroActualProductos - 1; i++) {
      int indiceMayor = i;
      Producto temp;
      for (int j = i + 1; j < numeroActualProductos; j++) {
        if (productos[j].getRotacion() > productos[indiceMayor].getRotacion()) {
          indiceMayor = j;
        }
      }
      temp = productos[i];
      productos[i] = productos[indiceMayor];
      productos[indiceMayor] = temp;
    }
    actualizarPosiciones();
    ordenadoPorNombre = false;
  }
```

`Catalogo.java · ordenarProductosPorClasificacion` (Insertion sort)
```java
  public void ordenarProductosPorClasificacion() {
    // Insertion sort
    for (int i = 1; i < numeroActualProductos; i++) {
      Producto actual = productos[i];
      int j = i - 1;
      while (j >= 0 && productos[j].getClasificacion().compareTo(actual.getClasificacion()) > 0) {
        productos[j + 1] = productos[j];
        j--;
      }
      productos[j + 1] = actual;
    }
    actualizarPosiciones();
    ordenadoPorNombre = false;
  }
```

`Catalogo.java · ordenarProductosPorPeso` (Shell sort)
```java
  public void ordenarProductosPorPeso() {
    // Shell sort
    for (int gap = numeroActualProductos / 2; gap > 0; gap /= 2) {
      for (int i = gap; i < numeroActualProductos; i++) {
        Producto actual = productos[i];
        int j;
        for (j = i; j >= gap && productos[j - gap].getPeso() > actual.getPeso(); j -= gap) {
          productos[j] = productos[j - gap];
        }
        productos[j] = actual;
      }
    }
    actualizarPosiciones();
    ordenadoPorNombre = false;
  }
```

`Catalogo.java · mergeSort` / `mezclar` (Merge sort, criterio SKU)
```java
  private void mergeSort(Producto[] auxiliar, int inicio, int fin) {
    if (inicio >= fin) {
      return;
    }
    int medio = (inicio + fin) / 2;
    mergeSort(auxiliar, inicio, medio);
    mergeSort(auxiliar, medio + 1, fin);
    mezclar(auxiliar, inicio, medio, fin);
  }

  private void mezclar(Producto[] auxiliar, int inicio, int medio, int fin) {
    for (int k = inicio; k <= fin; k++) {
      auxiliar[k] = productos[k];
    }
    int i = inicio;
    int j = medio + 1;
    int k = inicio;
    while (i <= medio && j <= fin) {
      if (auxiliar[i].getSKU().compareToIgnoreCase(auxiliar[j].getSKU()) <= 0) {
        productos[k++] = auxiliar[i++];
      } else {
        productos[k++] = auxiliar[j++];
      }
    }
    while (i <= medio) {
      productos[k++] = auxiliar[i++];
    }
    while (j <= fin) {
      productos[k++] = auxiliar[j++];
    }
  }
```

`Catalogo.java · quickSort` / `particionar` (Quick sort, criterio volumen)
```java
  private void quickSort(int inicio, int fin) {
    if (inicio >= fin) {
      return;
    }
    int indicePivote = particionar(inicio, fin);
    quickSort(inicio, indicePivote - 1);
    quickSort(indicePivote + 1, fin);
  }

  private int particionar(int inicio, int fin) {
    double pivote = productos[fin].getVolumen();
    int i = inicio - 1;
    for (int j = inicio; j < fin; j++) {
      if (productos[j].getVolumen() <= pivote) {
        i++;
        intercambiar(i, j);
      }
    }
    intercambiar(i + 1, fin);
    return i + 1;
  }
```

`Catalogo.java · ordenarProductosPorFamilia` / `hundir` (Heap sort)
```java
  public void ordenarProductosPorFamilia() {
    int n = numeroActualProductos;
    for (int i = n / 2 - 1; i >= 0; i--) {
      hundir(n, i);
    }
    for (int fin = n - 1; fin > 0; fin--) {
      intercambiar(0, fin);
      hundir(fin, 0);
    }
    actualizarPosiciones();
    ordenadoPorNombre = false;
  }

  private void hundir(int tamano, int raiz) {
    int mayor = raiz;
    int izquierdo = 2 * raiz + 1;
    int derecho = 2 * raiz + 2;
    if (izquierdo < tamano && compararFamilia(productos[izquierdo], productos[mayor]) > 0) {
      mayor = izquierdo;
    }
    if (derecho < tamano && compararFamilia(productos[derecho], productos[mayor]) > 0) {
      mayor = derecho;
    }
    if (mayor != raiz) {
      intercambiar(raiz, mayor);
      hundir(tamano, mayor);
    }
  }
```

#### Complejidad (n = productos en el catálogo)

| Operación | Promedio | Espacio extra | Estable |
|---|---|---|---|
| `agregarProducto` | O(1) | O(1) | — |
| `eliminarProducto` (búsqueda + desplazamiento) | O(n) | O(1) | — |
| `actualizarProducto` | O(1) | O(1) | — |
| `buscarProductoLineal`, `buscarProductoPorSKU` | O(n) | O(1) | — |
| `buscarProductoBinario` (ya ordenado) | O(log n) | O(1) | — |
| `buscarProductoBinario` (primera vez, sin ordenar) | O(n²) (ordena con Bubble antes) | O(1) | — |
| Bubble sort (nombre) | O(n²) | O(1) | Sí |
| Selection sort (rotación) | O(n²) | O(1) | No |
| Insertion sort (ABC) | O(n²) | O(1) | Sí |
| Shell sort (peso, gaps n/2) | ≈ O(n^1.5) (peor O(n²)) | O(1) | No |
| Merge sort (SKU) | O(n log n) | O(n) | Sí |
| Quick sort (volumen) | O(n log n) (peor O(n²) con datos ya ordenados) | O(log n) pila de recursión | No |
| Heap sort (familia) | O(n log n) | O(1) | No |
| `copiarCatalogo` | O(n) | O(n) | — |

Ejemplo real (paso 8, tras ordenar por nombre en el paso 7, 12 productos): buscar "Neumático" costó **9** comparaciones con búsqueda lineal y **2** con binaria.

#### En `MainGuiado`
Pasos **2** (carga), **5** (alta), **6** (actualización), **7** (los 7 ordenamientos en bucle), **8** (lineal vs. binaria), **11** (baja por nombre con desplazamiento) y **14**.

---

### 4.3 Lista enlazada simple de pedidos

**Unidad del curso:** 2, TAD y listas enlazadas (PC2). **Clases:** `ListaPedidos`, `Nodo`, `Pedido`, `ResultadoBusquedaPedido`.

#### Objetivo
Manejar pedidos cuya cantidad no se conoce de antemano y que entran y salen todo el tiempo, sin tamaño fijo: cada `Nodo` guarda un `Pedido` (código, cliente, SKU, cantidad) y la referencia al siguiente. El pedido solo guarda el SKU, así que los cambios del catálogo no dejan datos desactualizados.

#### Lógica

```
cabeza
  │
  ▼
[PED-001|•]──►[PED-002|•]──►[PED-003|•]──►[PED-004|•]──►[PED-005|null]

insertarAlInicio(PED-006):  cabeza ──► [PED-006|•]──►[PED-001|•]──► ...
insertarAlFinal(PED-007):   ... ──►[PED-005|•]──►[PED-007|null]
eliminarPorCodigo(PED-003): [PED-002|•]──────────────►[PED-004|•]   (anterior.siguiente = actual.siguiente)
```

Ordenamientos sobre la lista, con dos técnicas para poder compararlas:

| Criterio | Algoritmo | Técnica |
|---|---|---|
| Código | Insertion sort | **Reenlazando nodos** (se arma una lista ordenada moviendo punteros) |
| Cantidad ↓ | Selection sort | Intercambiando datos (`setDato`) |
| Cliente | Bubble sort con bandera | Intercambiando datos, corta si una pasada no intercambia |

#### Pseudocódigo (eliminar por código)
```
Inicio
    Si cabeza = null: retornar null
    anterior <- null; actual <- cabeza
    Mientras actual != null
        Si actual.codigo = buscado
            Si anterior = null: cabeza <- actual.siguiente
            Sino: anterior.siguiente <- actual.siguiente
            actual.siguiente <- null; tamaño <- tamaño - 1
            retornar actual.dato
        anterior <- actual; actual <- actual.siguiente
    retornar null
Fin
```

#### Código real

`ListaPedidos.java · insertarAlInicio` / `insertarAlFinal`
```java
  public void insertarAlInicio(Pedido pedido) {
    Nodo nuevo = new Nodo(pedido);
    nuevo.setSiguiente(cabeza);
    cabeza = nuevo;
    numeroActualPedidos++;
  }

  public void insertarAlFinal(Pedido pedido) {
    Nodo nuevo = new Nodo(pedido);
    if (cabeza == null) {
      cabeza = nuevo;
      numeroActualPedidos++;
      return;
    }

    Nodo actual = cabeza;
    while (actual.getSiguiente() != null) {
      actual = actual.getSiguiente();
    }
    actual.setSiguiente(nuevo);
    numeroActualPedidos++;
  }
```

`ListaPedidos.java · eliminarPorCodigo`
```java
  public Pedido eliminarPorCodigo(String codigo) {
    if (cabeza == null || codigo == null) {
      return null;
    }

    String buscado = codigo.trim().toUpperCase();
    Nodo anterior = null;
    Nodo actual = cabeza;

    while (actual != null) {
      if (actual.getDato().getCodigo().equalsIgnoreCase(buscado)) {
        if (anterior == null) {
          cabeza = actual.getSiguiente();
        } else {
          anterior.setSiguiente(actual.getSiguiente());
        }
        actual.setSiguiente(null);
        numeroActualPedidos--;
        return actual.getDato();
      }
      anterior = actual;
      actual = actual.getSiguiente();
    }

    return null;
  }
```

`ListaPedidos.java · buscarPorCodigo`
```java
  public ResultadoBusquedaPedido buscarPorCodigo(String codigo) {
    int comparaciones = 0;
    if (codigo == null) {
      return new ResultadoBusquedaPedido(null, comparaciones, -1);
    }

    String buscado = codigo.trim();
    int posicion = 0;
    Nodo actual = cabeza;

    while (actual != null) {
      comparaciones++;
      if (actual.getDato().getCodigo().equalsIgnoreCase(buscado)) {
        return new ResultadoBusquedaPedido(actual.getDato(), comparaciones, posicion);
      }
      posicion++;
      actual = actual.getSiguiente();
    }

    return new ResultadoBusquedaPedido(null, comparaciones, -1);
  }
```

`ListaPedidos.java · ordenarPorCodigo` (Insertion sort reenlazando nodos)
```java
  public void ordenarPorCodigo() {
    Nodo ordenada = null;
    Nodo actual = cabeza;

    while (actual != null) {
      Nodo siguiente = actual.getSiguiente(); // se guarda antes de romper el enlace

      if (ordenada == null
          || ordenada.getDato().getCodigo().compareToIgnoreCase(actual.getDato().getCodigo()) > 0) {
        // va al principio de la lista ordenada
        actual.setSiguiente(ordenada);
        ordenada = actual;
      } else {
        // se busca el nodo tras el cual hay que engancharlo
        Nodo busca = ordenada;
        while (busca.getSiguiente() != null
            && busca.getSiguiente().getDato().getCodigo()
                .compareToIgnoreCase(actual.getDato().getCodigo()) <= 0) {
          busca = busca.getSiguiente();
        }
        actual.setSiguiente(busca.getSiguiente());
        busca.setSiguiente(actual);
      }

      actual = siguiente;
    }

    cabeza = ordenada;
  }
```

`ListaPedidos.java · ordenarPorCliente` (Bubble sort con bandera)
```java
  public void ordenarPorCliente() {
    if (cabeza == null) {
      return;
    }

    boolean huboIntercambio = true;
    while (huboIntercambio) {
      huboIntercambio = false;
      Nodo actual = cabeza;

      while (actual.getSiguiente() != null) {
        Pedido a = actual.getDato();
        Pedido b = actual.getSiguiente().getDato();

        if (a.getCliente().compareToIgnoreCase(b.getCliente()) > 0) {
          actual.setDato(b);
          actual.getSiguiente().setDato(a);
          huboIntercambio = true;
        }

        actual = actual.getSiguiente();
      }
    }
  }
```

#### Complejidad (n = pedidos en la lista)

| Operación | Promedio | Comentario |
|---|---|---|
| `insertarAlInicio` | O(1) | Sin recorrido |
| `insertarAlFinal` | O(n) | No hay puntero a la cola |
| `eliminarPorCodigo` | O(n) | Búsqueda + reenlace O(1) |
| `recorrer`, `contarNodos`, `totalUnidades`, `mostrarTabla`, `mostrarEnlaces`, `aArreglo` | O(n) | Patrón `actual = actual.siguiente` |
| `obtenerPorPosicion(k)` | O(n) | Sin acceso directo |
| `buscarPorCodigo`, `buscarPorSKU`, `existeCodigo`, `contarPedidosDeCliente` | O(n) | Solo lineal; la binaria no aplica |
| `ordenarPorCodigo` (insertion, reenlace) | O(n²) | Espacio O(1), estable |
| `ordenarPorCantidad` (selection, datos) | O(n²) | No estable |
| `ordenarPorCliente` (bubble con bandera) | O(n²) (mejor caso O(n)) | Estable |
| Espacio | O(n) | Un nodo por pedido |

Ejemplo real (paso 12): tras insertar PED-006 al inicio y PED-007 al final y eliminar PED-003, el recorrido visitó **6** nodos (coincide con el contador), y buscar PED-002 lo encontró en la posición 2 con **3** comparaciones.

#### En `MainGuiado`
Paso **12** completo (`pasoPedidos` → `insertarPedido(true/false)`, `eliminarPedido`, `recorrerPedidos`, `buscarPedido`, `ordenarPedidos`) y paso **14**.

---

### 4.4 Pila estática de cambios (deshacer)

**Unidad del curso:** 3, pilas. **Clases:** `PilaCambios`, `Cambio`, `TipoCambio`; la usa `Slotify`.

#### Objetivo
Registrar cada colocación o retiro de un producto en el almacén y poder deshacer la última operación (LIFO). Se implementa con un arreglo de tamaño fijo (`CAPACIDAD_HISTORIAL = 10`) y un índice `tope` (vacía cuando `tope = -1`).

#### Lógica
- `Slotify.colocarProducto` hace `push(new Cambio(COLOCAR, ...))` si la colocación tuvo éxito; `retirarDeUbicacion` hace `push(new Cambio(RETIRAR, ...))`.
- `Slotify.deshacer` hace `pop()` y aplica la **operación inversa**: si fue COLOCAR, retira de esa celda (solo si el producto sigue ahí); si fue RETIRAR, lo vuelve a colocar (solo si sigue en el catálogo y no está colocado en otra celda).
- La pila se vacía al crear el almacén y al llenarlo automáticamente.
- Si la pila está llena, `push` rechaza el cambio con el mensaje "desbordamiento"; ese cambio ya no se puede deshacer.

```
        ┌──────────────────────────────────┐
tope →  │ [2] Retiró SKU-003 de (7, 2)     │  ← pop() saca este primero
        │ [1] Colocó SKU-020 en (2, 2)     │
        │ [0] Colocó SKU-013 en (3, 3)     │
        └──────────────────────────────────┘
        Ocupación: 3/10 · tope = 2
```

#### Pseudocódigo (deshacer)
```
Inicio
    c <- pila.pop(); Si c = null: error "no hay cambios"; retornar
    Si c.tipo = COLOCAR
        Si el SKU no está en (c.fila, c.columna): error; retornar
        retirar de (c.fila, c.columna)
    Sino   // RETIRAR
        p <- catálogo.buscarPorSKU(c.sku)
        Si p = null o p ya está colocado: error; retornar
        colocar p en (c.fila, c.columna)
    retornar c
Fin
```

#### Código real

`PilaCambios.java · push` / `pop` / `peek`
```java
  public boolean push(Cambio cambio) {
    if (estaLlena()) {
      Utils.error("Pila llena (desbordamiento): este cambio no se podrá deshacer.");
      return false;
    }
    tope++;
    elementos[tope] = cambio;
    return true;
  }

  public Cambio pop() {
    if (estaVacia()) {
      return null;
    }
    Cambio cambio = elementos[tope];
    elementos[tope] = null;
    tope--;
    return cambio;
  }

  public Cambio peek() {
    return estaVacia() ? null : elementos[tope];
  }
```

`Slotify.java · deshacer`
```java
  public Cambio deshacer() {
    Cambio cambio = historial.pop();
    if (cambio == null) {
      Utils.error("No hay cambios que deshacer.");
      return null;
    }

    String sku = cambio.getProducto().getSKU();
    int[] ubicacion = Almacen.buscarUbicacion(sku);

    if (cambio.getTipo() == TipoCambio.COLOCAR) {
      if (ubicacion == null || ubicacion[0] != cambio.getFila() || ubicacion[1] != cambio.getColumna()) {
        Utils.error(sku + " ya no está en (" + cambio.getFila() + ", " + cambio.getColumna()
            + "), no se puede deshacer.");
        return null;
      }
      Almacen.eliminarProducto(cambio.getFila(), cambio.getColumna());
      return cambio;
    }

    Producto actual = catalogo.buscarProductoPorSKU(sku);
    if (actual == null) {
      Utils.error(sku + " ya no existe en el catálogo, no se puede volver a colocar.");
      return null;
    }
    if (ubicacion != null) {
      Utils.error(sku + " ya está colocado en " + Almacen.describirUbicacion(ubicacion[0], ubicacion[1]) + ".");
      return null;
    }
    if (!Almacen.agregarProducto(actual, cambio.getFila(), cambio.getColumna())) {
      return null;
    }
    return cambio;
  }
```

#### Complejidad (n = elementos en la pila; para `deshacer`, n = celdas del almacén)

| Operación | Promedio |
|---|---|
| `push`, `pop`, `peek`, `estaVacia`, `estaLlena`, `tamano` | O(1) |
| `vaciar`, `mostrar` | O(n) |
| `Slotify.deshacer` | O(n) por `Almacen.buscarUbicacion` (más O(n) de `buscarProductoPorSKU` sobre el catálogo) |
| Espacio | O(capacidad) = O(10), fijo |

#### En `MainGuiado`
**No aparece.** Se demuestra en `MainFachada`: opción 4 (colocar → push), 5 (retirar → push), 9 (agregar y colocar → push), 6 (deshacer, con la pila antes y después) y 7 (ver pila). El encabezado del menú muestra la ocupación (`DESHACER (pila estática · k/10)`).

---

### 4.5 Ruta de picking: lista circular con orden en serpentina

**Unidad del curso:** 2, lista circular. **Clases:** `RutaPicking`, `NodoParada`, `Parada`; la usa `Slotify.armarRuta`.

#### Objetivo
Modelar el recorrido del operario: sale del **dock** (la entrada `▲`), pasa por la celda de cada pedido y **regresa al dock**. El nodo centinela `dock` se apunta a sí mismo cuando la ruta está vacía. La última parada siempre apunta al dock, así que no hay `null`.

#### Lógica
1. `Slotify.armarRuta` convierte la lista de pedidos en un arreglo (`aArreglo`), busca la celda de cada SKU en el almacén y agrega una `Parada(fila, columna, pasillo)`. Los pedidos cuyo SKU no está colocado quedan fuera.
2. `agregarParada` engancha al final en O(1) gracias al puntero `cola`.
3. `distanciaTotal` suma la distancia **Manhattan** (en celdas) de cada tramo, incluido el regreso al dock.
4. `ordenarSerpentina` (S-shape) hace un selection sort intercambiando datos con el criterio `vaAntes`: primero por número de pasillo ascendente. Dentro de un pasillo, en los pasillos visitados en posición par (0, 2, …) "sube", con la fila descendente desde el dock que está abajo, y en los impares "baja", con la fila ascendente.

Ejecución real (10 × 20, 5 pedidos de ejemplo, `MainFachada` opción 20):

```
Orden de pedidos (18 celdas):
[DOCK] → [PED-001 (5,2)] → [PED-002 (7,2)] → [PED-003 (7,3)] → [PED-004 (6,2)] → [PED-005 (5,3)] → [DOCK]

Serpentina (12 celdas):
[DOCK (9,1)] → [PED-002 (7,2)] → [PED-004 (6,2)] → [PED-001 (5,2)] → [PED-005 (5,3)] → [PED-003 (7,3)] → [DOCK]
     3 celdas        1               1               1                2               4      = 12
     └──── pasillo 1: sube (fila 7→5) ────┘   └─ pasillo 2: baja (fila 5→7) ─┘
```

```mermaid
flowchart LR
    D(("DOCK<br/>(9,1)")) -->|3| A["PED-002<br/>(7,2) P1"]
    A -->|1| B["PED-004<br/>(6,2) P1"]
    B -->|1| C["PED-001<br/>(5,2) P1"]
    C -->|1| E["PED-005<br/>(5,3) P2"]
    E -->|2| F["PED-003<br/>(7,3) P2"]
    F -->|4| D
```

#### Pseudocódigo (`ordenarSerpentina`)
```
Inicio
    orden[p] <- posición de visita de cada pasillo con paradas (0, 1, 2, ...)
    i <- dock.siguiente
    Mientras i != cola
        menor <- i; j <- i.siguiente
        Mientras j != dock
            Si vaAntes(j, menor): menor <- j
            j <- j.siguiente
        Si menor != i: intercambiar datos(i, menor)
        i <- i.siguiente
Fin

vaAntes(a, b):
    Si a.pasillo != b.pasillo: retornar a.pasillo < b.pasillo
    subiendo <- orden[a.pasillo] es par
    Si a.fila != b.fila: retornar (subiendo ? a.fila > b.fila : a.fila < b.fila)
    retornar a.columna < b.columna
```

#### Código real

`RutaPicking.java · RutaPicking` (constructor) / `agregarParada`
```java
  public RutaPicking(int filaDock, int columnaDock) {
    this.dock = new NodoParada(Parada.dock(filaDock, columnaDock));
    this.dock.setSiguiente(dock);
    this.cola = dock;
    this.numeroParadas = 0;
  }

  public void agregarParada(Parada parada) {
    NodoParada nuevo = new NodoParada(parada);
    nuevo.setSiguiente(dock);
    cola.setSiguiente(nuevo);
    cola = nuevo;
    numeroParadas++;
  }
```

`RutaPicking.java · recogerParada`
```java
  public Parada recogerParada(String codigoPedido) {
    if (codigoPedido == null) {
      return null;
    }

    String buscado = codigoPedido.trim();
    NodoParada anterior = dock;
    NodoParada actual = dock.getSiguiente();

    while (actual != dock) {
      if (actual.getDato().getCodigoPedido().equalsIgnoreCase(buscado)) {
        anterior.setSiguiente(actual.getSiguiente());
        if (actual == cola) {
          cola = anterior;
        }
        actual.setSiguiente(null);
        numeroParadas--;
        return actual.getDato();
      }
      anterior = actual;
      actual = actual.getSiguiente();
    }

    return null;
  }
```

`RutaPicking.java · distanciaTotal`
```java
  public int distanciaTotal() {
    int total = 0;
    NodoParada actual = dock;
    do {
      total += actual.getDato().distanciaA(actual.getSiguiente().getDato());
      actual = actual.getSiguiente();
    } while (actual != dock);
    return total;
  }
```

`RutaPicking.java · ordenarSerpentina` / `vaAntes`
```java
  public void ordenarSerpentina() {
    if (estaVacia()) {
      return;
    }

    int[] ordenPasillo = ordenDeVisitaDePasillos();
    NodoParada i = dock.getSiguiente();
    while (i != cola) {
      NodoParada menor = i;
      NodoParada j = i.getSiguiente();

      while (j != dock) {
        if (vaAntes(j.getDato(), menor.getDato(), ordenPasillo)) {
          menor = j;
        }
        j = j.getSiguiente();
      }

      if (menor != i) {
        Parada temp = i.getDato();
        i.setDato(menor.getDato());
        menor.setDato(temp);
      }

      i = i.getSiguiente();
    }
  }
```
```java
  private boolean vaAntes(Parada a, Parada b, int[] ordenPasillo) {
    if (a.getPasillo() != b.getPasillo()) {
      return a.getPasillo() < b.getPasillo();
    }

    boolean subiendo = ordenPasillo[a.getPasillo()] % 2 == 0;
    if (a.getFila() != b.getFila()) {
      return subiendo ? a.getFila() > b.getFila() : a.getFila() < b.getFila();
    }
    return a.getColumna() < b.getColumna();
  }
```

`Parada.java · distanciaA`
```java
  public int distanciaA(Parada otra) {
    return Math.abs(fila - otra.fila) + Math.abs(columna - otra.columna);
  }
```

#### Complejidad (n = paradas en la ruta)

| Operación | Promedio |
|---|---|
| `agregarParada` | O(1) (puntero `cola`) |
| `recogerParada` | O(n) |
| `distanciaTotal`, `recorrer`, `mostrarTabla`, `mostrarEnlaces` | O(n) |
| `ordenDeVisitaDePasillos` | O(n) (más O(P) para el arreglo de pasillos) |
| `ordenarSerpentina` | O(n²) (selection sort sobre datos) |
| `Slotify.armarRuta` | O(n · celdas) por un `buscarUbicacion` por pedido |
| Espacio | O(n) |

#### En `MainGuiado`
**No aparece.** Se demuestra en `MainFachada`, opción 20 (`rutaPicking`): arma la ruta, la muestra en el orden de los pedidos, la ordena en serpentina e informa `Distancia: 18 → 12 celda(s)`. Después la recorre tramo por tramo y permite recoger paradas.

---

### 4.6 Colas (FIFO y con prioridad): **no implementado**

**Unidad del curso:** 3, colas (clase 12: `Enqueue`/`Dequeue`, `Front`/`Rear`, cola estática/dinámica, cola con prioridad). El plan (*07*, Corte 3, P4) pide una **cola FIFO de pedidos pendientes**, una **cola con prioridad urgente/normal** y **oleadas**.

- Estado en el código: **[pendiente]**. No existe ninguna clase de cola. `Pedido` no tiene campo de prioridad ni timestamps. La lista de pedidos se comporta como FIFO solo cuando se usa `insertarAlFinal`.
- Propuesta mínima coherente con el resto del código, sin colecciones de Java: `ColaPedidos` con `frente`/`fin` sobre `Nodo` (enqueue O(1), dequeue O(1)) y `ColaPrioridad` que inserte los urgentes antes del primer normal (O(n)).

---

### 4.7 Árbol general del almacén

**Unidad del curso:** 4, árbol general y terminología (clase 13). **Clases:** `ArbolAlmacen`, `NodoGeneral`.

#### Objetivo
Representar la jerarquía física del almacén como un árbol de grado variable: **Almacén → Pasillo → Slot (producto)**. Cada pasillo tiene un número distinto de hijos, por eso no es binario. Se implementa con la representación **primer hijo / siguiente hermano**.

#### Lógica
- `construir()`: crea la raíz "Almacén", un hijo por pasillo y, para cada pasillo, recorre la matriz y cuelga como hoja cada celda `OCUPADO` de ese pasillo.
- `mostrar()` en **preorden** (padre antes que hijos, sirve como menú).
- `contarHojas()` en **postorden** (suma las hojas de los hijos en el padre).
- `contarNodos`, `altura`, `grado` (máximo de hijos de algún nodo).

Ejecución real (10 × 20, después de retirar SKU-001 en el paso 10 y eliminar SKU-012 en el paso 11):

```
  Almacén  (7 hijo(s))
     └─ Pasillo 1  (4 hijo(s))
        └─ (3,2) SKU-002  (hoja)
        └─ (4,2) SKU-004  (hoja)
        └─ (6,2) SKU-010  (hoja)
        └─ (7,2) SKU-003  (hoja)
     └─ Pasillo 2  (6 hijo(s))
        └─ (4,3) SKU-006 ... (7,5) SKU-007   (6 hojas)
     └─ Pasillo 3  (hoja)
     └─ Pasillo 4 … Pasillo 7  (hoja)
ℹ Nodos: 18  ·  Hojas (slots, contadas en postorden): 15  ·  Altura: 3  ·  Grado: 7
```

Representación interna (primer hijo ↓, siguiente hermano →):

```
Almacén
  ↓
Pasillo 1 ──→ Pasillo 2 ──→ Pasillo 3 ──→ … ──→ Pasillo 7 ──→ null
  ↓             ↓
(3,2)→(4,2)→…  (4,3)→(5,3)→…
```

```mermaid
graph TD
    A((Almacén)) --> P1((Pasillo 1))
    A --> P2((Pasillo 2))
    A --> P3((Pasillo 3))
    A --> P47(("Pasillos 4–7"))
    P1 --> S1["(3,2) SKU-002"]
    P1 --> S2["(4,2) SKU-004"]
    P1 --> S3["(6,2) SKU-010"]
    P1 --> S4["(7,2) SKU-003"]
    P2 --> T1["(4,3) SKU-006"]
    P2 --> T2["(5,3) SKU-005"]
    P2 --> T3["(6,3) SKU-011"]
    P2 --> T4["(6,5) SKU-009"]
    P2 --> T5["(7,3) SKU-008"]
    P2 --> T6["(7,5) SKU-007"]
```

> Diferencia con el plan: la nota *09 - Arbol General* diseña 5 niveles (**Almacén → Zona → Sub-zona → Pasillo → Slot**, con 8 zonas del dataset `ZONE_GRID_CONFIG`). El código implementa 3 niveles (no hay zonas ni sub-zonas en el modelo).

#### Pseudocódigo (construir y contar hojas)
```
construir():
    raiz <- nodo("Almacén")
    Para pasillo = 1 hasta P
        np <- raiz.agregarHijo("Pasillo " + pasillo)
        Para cada celda (i, j) de la matriz
            Si celda OCUPADO y celda.pasillo = pasillo: np.agregarHijo("(i,j) SKU")

contarHojas(nodo):          // postorden
    Si nodo = null: retornar 0
    Si nodo sin hijos: retornar 1
    total <- 0
    Para h = nodo.primerHijo; h != null; h = h.siguienteHermano: total <- total + contarHojas(h)
    retornar total
```

#### Código real

`NodoGeneral.java · agregarHijo`
```java
  public NodoGeneral agregarHijo(String datoHijo) {
    NodoGeneral hijo = new NodoGeneral(datoHijo);
    if (primerHijo == null) {
      primerHijo = hijo;
    } else {
      NodoGeneral actual = primerHijo;
      while (actual.siguienteHermano != null) {
        actual = actual.siguienteHermano;
      }
      actual.siguienteHermano = hijo;
    }
    return hijo;
  }
```

`ArbolAlmacen.java · construir`
```java
  public void construir() {
    raiz = new NodoGeneral("Almacén");
    Almacen almacen = Almacen.getInstancia();
    for (int pasillo = 1; pasillo <= almacen.getPasillos(); pasillo++) {
      NodoGeneral nodoPasillo = raiz.agregarHijo("Pasillo " + pasillo);
      for (int i = 0; i < almacen.getFilas(); i++) {
        for (int j = 0; j < almacen.getColumnas(); j++) {
          Celda celda = Almacen.getCelda(i, j);
          if (celda.getEstado() == EstadoProducto.OCUPADO && celda.getPasillo() == pasillo) {
            nodoPasillo.agregarHijo("(" + i + "," + j + ") " + celda.getProducto().getSKU());
          }
        }
      }
    }
  }
```

`ArbolAlmacen.java · mostrar` (preorden) y `contarHojas` (postorden)
```java
  private void mostrar(NodoGeneral nodo, int nivel) {
    if (nodo == null) {
      return;
    }
    String etiqueta = nodo.esHoja() && nivel > 0 ? "  (hoja)" : "  (" + nodo.grado() + " hijo(s))";
    System.out.println("  " + "   ".repeat(nivel) + (nivel == 0 ? "" : "└─ ") + nodo.getDato() + etiqueta);
    for (NodoGeneral h = nodo.getPrimerHijo(); h != null; h = h.getSiguienteHermano()) {
      mostrar(h, nivel + 1);
    }
  }
```
```java
  private int contarHojas(NodoGeneral nodo) {
    if (nodo == null) {
      return 0;
    }
    if (nodo.esHoja()) {
      return 1;
    }
    int total = 0;
    for (NodoGeneral h = nodo.getPrimerHijo(); h != null; h = h.getSiguienteHermano()) {
      total += contarHojas(h);
    }
    return total;
  }
```

#### Complejidad (n = nodos del árbol; para `construir`, n = celdas del almacén)

| Operación | Promedio | Comentario |
|---|---|---|
| `construir()` | O(n²) (P · n, con P pasillos ≤ n) | Recorre **toda la matriz una vez por pasillo** (riesgo R2) |
| `agregarHijo` | O(n) | Camina la lista de hermanos hasta el último |
| `mostrar`, `contarHojas`, `contarNodos`, `altura`, `grado` | O(n) | Cada nodo se visita una vez (`grado()` por nodo suma O(n) en total) |
| Espacio | O(n) | Más O(altura) de recursión |

#### En `MainGuiado`
Paso **13**, `arbolGeneralAlmacen()`: construye, dibuja en preorden e informa nodos, hojas, altura y grado.

---

### 4.8 Árbol binario de búsqueda (ABB) del catálogo

**Unidad del curso:** 4, árbol binario, recorridos y ABB. **Clases:** `ArbolCatalogo`, `NodoArbol`.

#### Objetivo
Indexar el catálogo por **SKU** (menores a la izquierda, mayores a la derecha) para buscar en O(log n) en promedio en vez de O(n). Mostrar los tres recorridos, la terminología (raíz, padre, hijo, hoja, nivel, altura, subárbol) y los tipos de árbol (lleno, completo, balanceado) y el problema de la degeneración.

#### Lógica
- `cargarDesde(catalogo)`: inserta en el orden del arreglo. Como `MainGuiado` ordena primero por SKU, el árbol **degenera en una lista** (todo a la derecha).
- `cargarBalanceado(catalogo)`: ordena una copia por SKU (insertion sort) e inserta primero la mediana y después cada mitad, de forma recursiva. Así la altura queda en ⌈log₂(n+1)⌉.
- `insertar` público: rechaza SKU duplicados (busca primero). El recursivo privado manda las claves iguales a la derecha (`< 0` izquierda, si no derecha).
- `eliminar`: tres casos (hoja; un hijo, que sube; dos hijos, que se reemplaza por el **sucesor**, el mínimo del subárbol derecho).
- Recorridos `preorden` / `inorden` / `postorden`; el inorden devuelve el catálogo ordenado por SKU sin aplicar ningún sort.
- Tipos: `esLleno` (0 o 2 hijos), `esCompleto` (numeración 2i+1 / 2i+2 < n), `esBalanceado` (regla AVL |h_izq − h_der| ≤ 1), `factorEquilibrioRaiz`.

Ejecución real (11 productos, después de eliminar SKU-012 en el paso 11):

| Carga | Raíz | Altura | Hojas | ¿Balanceado? |
|---|---|---|---|---|
| `cargarDesde` (SKU ya ordenados) | SKU-001 | **11** | 1 (SKU-011) | no: es una lista; buscar el último cuesta 11 comparaciones |
| `cargarBalanceado` (medianas) | SKU-006 | **4** | 4 (SKU-002, 005, 008, 011) | sí |

```mermaid
graph TD
    A((006)) -->|I| B((003))
    A -->|D| C((009))
    B -->|I| D((001))
    B -->|D| E((004))
    D -->|D| F((002))
    E -->|D| G((005))
    C -->|I| H((007))
    C -->|D| J((010))
    H -->|D| K((008))
    J -->|D| L((011))
```

Recorridos reales del árbol balanceado:
- Preorden: `SKU-006 SKU-003 SKU-001 SKU-002 SKU-004 SKU-005 SKU-009 SKU-007 SKU-008 SKU-010 SKU-011`
- Inorden: `SKU-001 SKU-002 SKU-003 SKU-004 SKU-005 SKU-006 SKU-007 SKU-008 SKU-009 SKU-010 SKU-011`
- Postorden: `SKU-002 SKU-001 SKU-005 SKU-004 SKU-003 SKU-008 SKU-007 SKU-011 SKU-010 SKU-009 SKU-006`

Buscar SKU-009: camino `SKU-006 → SKU-009`, **2** comparaciones de 11 nodos. Es un nodo interno de nivel 1, con un subárbol de 5 nodos y altura 3.

Ejemplos de "tipos de árbol" que muestra el paso 13 (`tiposDeArbol`):

| Inserción | Lleno | Completo | Balanceado | Altura |
|---|---|---|---|---|
| 050, 030, 070, 020, 040, 060, 080 | sí | sí | sí | 3 |
| 040, 020, 060, 010, 030, 050 | no | sí | sí | 3 |
| 020, 010, 030, 040 | no | no | sí | 3 |
| 010, 020, 030, 040 | no | no | no | 4 |

#### Pseudocódigo (insertar, buscar, eliminar)
```
insertar(nodo, p):
    Si nodo = null: retornar nuevo nodo(p)
    Si p.sku < nodo.sku: nodo.izq <- insertar(nodo.izq, p)
    Sino:                nodo.der <- insertar(nodo.der, p)
    retornar nodo

buscar(sku):
    actual <- raiz; comp <- 0
    Mientras actual != null
        comp <- comp + 1
        Si sku = actual.sku: retornar (actual, comp)
        actual <- (sku < actual.sku) ? actual.izq : actual.der
    retornar (null, comp)

eliminar(nodo, sku):
    Si nodo = null: retornar null
    Si sku < nodo.sku: nodo.izq <- eliminar(nodo.izq, sku)
    Sino si sku > nodo.sku: nodo.der <- eliminar(nodo.der, sku)
    Sino
        Si nodo.izq = null: retornar nodo.der
        Si nodo.der = null: retornar nodo.izq
        s <- mínimo(nodo.der); nodo.dato <- s.dato
        nodo.der <- eliminar(nodo.der, s.sku)
    retornar nodo
```

#### Código real

`ArbolCatalogo.java · insertar` (público y recursivo)
```java
  public boolean insertar(Producto producto) {
    if (buscar(producto.getSKU()).getProducto() != null) {
      return false;
    }
    raiz = insertar(raiz, producto);
    numeroNodos++;
    return true;
  }

  private NodoArbol insertar(NodoArbol nodo, Producto producto) {
    if (nodo == null) {
      return new NodoArbol(producto);
    }
    if (comparar(producto.getSKU(), nodo.getDato().getSKU()) < 0) {
      nodo.setIzquierdo(insertar(nodo.getIzquierdo(), producto));
    } else {
      nodo.setDerecho(insertar(nodo.getDerecho(), producto));
    }
    return nodo;
  }
```

`ArbolCatalogo.java · buscar`
```java
  public ResultadoBusqueda buscar(String sku) {
    NodoArbol actual = raiz;
    int comparaciones = 0;
    while (actual != null) {
      comparaciones++;
      int c = comparar(sku, actual.getDato().getSKU());
      if (c == 0) {
        return new ResultadoBusqueda(actual.getDato(), comparaciones);
      }
      actual = c < 0 ? actual.getIzquierdo() : actual.getDerecho();
    }
    return new ResultadoBusqueda(null, comparaciones);
  }
```

`ArbolCatalogo.java · eliminar` (recursivo)
```java
  private NodoArbol eliminar(NodoArbol nodo, String sku) {
    if (nodo == null) {
      return null;
    }
    int c = comparar(sku, nodo.getDato().getSKU());
    if (c < 0) {
      nodo.setIzquierdo(eliminar(nodo.getIzquierdo(), sku));
    } else if (c > 0) {
      nodo.setDerecho(eliminar(nodo.getDerecho(), sku));
    } else {
      if (nodo.getIzquierdo() == null) {
        return nodo.getDerecho();
      }
      if (nodo.getDerecho() == null) {
        return nodo.getIzquierdo();
      }
      NodoArbol sucesor = minimo(nodo.getDerecho());
      nodo.setDato(sucesor.getDato());
      nodo.setDerecho(eliminar(nodo.getDerecho(), sucesor.getDato().getSKU()));
    }
    return nodo;
  }
```

`ArbolCatalogo.java · cargarBalanceado` / `insertarMedianas`
```java
  public void cargarBalanceado(Catalogo catalogo) {
    vaciar();
    int n = catalogo.numeroActualProductos;
    Producto[] ordenados = new Producto[n];
    for (int i = 0; i < n; i++) {
      Producto actual = catalogo.getProducto(i);
      int j = i - 1;
      while (j >= 0 && comparar(ordenados[j].getSKU(), actual.getSKU()) > 0) {
        ordenados[j + 1] = ordenados[j];
        j--;
      }
      ordenados[j + 1] = actual;
    }
    insertarMedianas(ordenados, 0, n - 1);
  }

  private void insertarMedianas(Producto[] ordenados, int inicio, int fin) {
    if (inicio > fin) {
      return;
    }
    int medio = (inicio + fin) / 2;
    insertar(ordenados[medio]);
    insertarMedianas(ordenados, inicio, medio - 1);
    insertarMedianas(ordenados, medio + 1, fin);
  }
```

`ArbolCatalogo.java · inorden` (recursivo)
```java
  private void inorden(NodoArbol nodo, StringBuilder sb) {
    if (nodo == null) {
      return;
    }
    inorden(nodo.getIzquierdo(), sb);
    sb.append(nodo.getDato().getSKU()).append(" ");
    inorden(nodo.getDerecho(), sb);
  }
```

`ArbolCatalogo.java · alturaSiBalanceado` (comprobación AVL en una pasada)
```java
  private int alturaSiBalanceado(NodoArbol nodo) {
    if (nodo == null) {
      return 0;
    }
    int izq = alturaSiBalanceado(nodo.getIzquierdo());
    int der = alturaSiBalanceado(nodo.getDerecho());
    if (izq == -1 || der == -1 || Math.abs(izq - der) > 1) {
      return -1;
    }
    return 1 + Math.max(izq, der);
  }
```

#### Complejidad (n = nodos del árbol)

| Operación | Promedio | Peor caso (degenerado) |
|---|---|---|
| `buscar`, `camino`, `nivel`, `padre`, `menor`, `mayor` | O(log n) | O(n) |
| `insertar` (público: busca + inserta) | O(log n) | O(n) |
| `eliminar` (público: busca + elimina) | O(log n) | O(n) |
| `preorden`, `inorden`, `postorden`, `hojas`, `contarNodos`, `contarHojas`, `altura`, `esLleno`, `esCompleto`, `esBalanceado`, `mostrar` | O(n) | O(n) |
| `describirNodo` | O(n) (cuenta nodos y altura del subárbol) | O(n) |
| `cargarDesde` | O(n log n) | **O(n²)**: es lo que ocurre en `MainGuiado`, porque el catálogo llega ordenado por SKU |
| `cargarBalanceado` | O(n²) (lo domina el insertion sort de la copia; las inserciones suman O(n log n)) | O(n²) |
| Espacio | O(n) | O(n), más O(n) de recursión |

#### En `MainGuiado`
Paso **13**: `arbolBinarioDegenerado` (`ordenarProductosPorSKU` + `cargarDesde`, altura n), `arbolBinarioBalanceado` (`cargarBalanceado`), `recorridosArbol` (pre/in/post y el inorden detallado), `tiposDeArbol` (4 ejemplos) y `operacionesArbol` (insertar con camino y nivel, buscar con camino, `describirNodo`, eliminar con los 3 casos y resumen).

---

### 4.9 Árbol AVL: **pendiente (Corte 5)**

El plan (*07*, Corte 5, P2) pide pasar el índice ABB del catálogo a un **AVL**, porque el catálogo tiene altas y bajas constantes y un ABB puede degenerar (la nota *10* muestra la degeneración con 010…050 y la solución con rotaciones).

| Elemento | Estado en el código |
|---|---|
| Comprobación de balance (`esBalanceado`, `alturaSiBalanceado`) | Implementado |
| Factor de equilibrio de la raíz (`factorEquilibrioRaiz`) | Implementado (solo para la raíz, sin uso en `MainGuiado`) |
| Balanceo estático por medianas (`cargarBalanceado`) | Implementado (no es AVL: no se mantiene tras insertar o eliminar) |
| Altura almacenada en el nodo | **[pendiente]** (`NodoArbol` no tiene campo `altura`) |
| Rotaciones simple izquierda/derecha y dobles (LR, RL) | **[pendiente]** |
| Rebalanceo en `insertar` y `eliminar` | **[pendiente]** |
| Mensaje en `MainGuiado` | `tiposDeArbol` lo anuncia: "AVL y Red-Black se rebalancean solos (rotaciones / colores). Quedan para el índice AVL del proyecto final." |

Pseudocódigo **propuesto** (no está en el repositorio):
```
insertarAVL(nodo, p):
    nodo <- insertar ABB normal; actualizar nodo.altura
    fe <- altura(nodo.der) - altura(nodo.izq)
    Si fe < -1 y p.sku < nodo.izq.sku: retornar rotarDerecha(nodo)             // LL
    Si fe >  1 y p.sku > nodo.der.sku: retornar rotarIzquierda(nodo)           // RR
    Si fe < -1: nodo.izq <- rotarIzquierda(nodo.izq); retornar rotarDerecha(nodo)   // LR
    Si fe >  1: nodo.der <- rotarDerecha(nodo.der);   retornar rotarIzquierda(nodo) // RL
    retornar nodo
```
Complejidad objetivo: buscar/insertar/eliminar en O(log n) **garantizado**.

---

### 4.10 Soporte: entrada/salida, resultados de búsqueda y fachada

| Clase | Rol | Detalle relevante |
|---|---|---|
| `Utils` | Lectura validada y mensajes | `leerTexto` rechaza vacíos; `leerEntero(min, max)`; `leerDecimal` acepta coma; `leerClasificacion` (A/B/C); `confirmar` (s/n); `crearNuevoProducto` (herramienta 1 Manual, 2 Montacargas, 3 Grúa); `titulo`/`exito`/`error`/`info` |
| `SharedScanner` | Un único `Scanner(System.in)` | Holder idiom; `closeScanner()` al salir |
| `ResultadoBusqueda` / `ResultadoBusquedaPedido` | Resultado + métrica | Comparaciones (y posición, en pedidos) para comparar algoritmos |
| `DatosIniciales` | Datos de demostración | 12 productos (SKU-001…SKU-012, clases A/B/C, herramientas Manual/Montacargas/Grúa) y 5 pedidos (PED-001…PED-005) |
| `Slotify` | Fachada | Capacidades `CAPACIDAD_CATALOGO = 50` y `CAPACIDAD_HISTORIAL = 10`; mantiene sincronizados catálogo y almacén en actualizar y eliminar (records `CambioProducto`, `BajaProducto`); enums `OrdenCatalogo` y `OrdenPedidos` con el nombre del algoritmo |

---

## 5. Planificación por cortes y responsables

> Fuente: nota *07 - Planificacion Definitiva* (Nautilus, 2026-08-27), que "manda para saber qué entregar y cuándo". Los responsables figuran como **P1–P5**, igual que en el plan. **El plan no asigna nombres a P1–P5**: su punto "Qué falta para arrancar el corte 1 → 1. Confirmar quién es cada Persona 1-5" sigue abierto, así que la correspondencia persona ↔ integrante queda **[pendiente]**. Solo como referencia, el deck de exposición reparte los turnos así: Katherine (introducción y catálogo), Piero (almacén), Abigail (ordenamientos), Jossep (búsquedas, listas enlazadas e integración en el main).
>
> La columna **Estado** se determinó leyendo el código del commit `f846567`: ✅ hecho · 🟡 parcial · ❌ pendiente.

### 5.1 Calendario del curso

| Hito | Semana | Peso | Contenido |
|---|---|---|---|
| PC1 (individual) | 5 | 20 % | Unidad 1: arreglos 1D/2D |
| PC2 (individual) | 10 | 20 % | Unidad 2: TAD, listas enlazadas |
| Revisión de avance del proyecto | 13 | 60 % de PROY | Unidad 3: pilas, colas |
| PC3 (individual) | 15 | 20 % | Unidades 3/4: pilas, colas, árboles |
| PROY final (grupal) | 18 | 40 % | Todo, incluidos ABB y AVL |

`Nota final = 20% PC1 + 20% PC2 + 20% PC3 + 40% PROY`

### 5.2 Dependencias del plan

```mermaid
flowchart LR
    P1["P1 Almacén (M1)"] --> P3["P3 Put-away (M3)"]
    P1 --> P4["P4 Ruteo + Pedidos (M4/M5)"]
    P2["P2 Catálogo (M2)"] --> P3
    P2 --> P4
    P3 --> P5["P5 Consola + Heat + Integración (M6/M7)"]
    P4 --> P5
```

### 5.3 Corte 1, semana 5 (PC1 + base): almacén y catálogo con arreglos puros

| Persona | Módulo | Entregable (plan) | Estado | Evidencia / nota |
|---|---|---|---|---|
| P1 | Almacén (M1) | Grid 2D (pasillo × columna) con capacidad de slot; CRUD interactivo por consola (añadir pasillo/columna/estante); distancias reales en metros | 🟡 | Grid 2D ✅ (`Almacen`). No hay capacidad de slot por peso o volumen, ni CRUD de pasillo/columna/estante (el layout sale de filas × columnas) ni distancias en metros (se mide en celdas) |
| P2 | Catálogo (M2) | Arreglo 1D propio: alta, baja, actualización, recorrido, copia, comparación, clonación, fusión (import CSV) | 🟡 | Alta, baja, actualización, recorrido y copia (`copiarCatalogo`) ✅; comparación, fusión e import CSV ❌. Además: 2 búsquedas y 7 ordenamientos ✅ |
| P3 | Put-away (M3) | Arranca diseño | 🟡 | Solo existe la ubicación por rotación (`ubicarProductos`) |
| P4 | Ruteo + Pedidos | Arranca diseño | ✅ | Superado en cortes posteriores |
| P5 | Heat + Consola | Repo Maven; motor de heat; consola mínima almacén + catálogo | 🟡 | Repo Maven ✅ (repo `Slotify`, no `TwinSlot-Java`); consola ✅; heat ❌ |
| Todos | PC1 | Ejercicio de matrices (triangular/tridiagonal/determinante) aparte | — | Fuera del repo, por diseño |

### 5.4 Corte 2, semana 10 (PC2): TAD y estructuras enlazadas

| Persona | Entregable (plan) | Estado | Evidencia / nota |
|---|---|---|---|
| P1 | Recorrido de pasillo como lista doblemente enlazada | ❌ | No existe lista doble en el código |
| P2 | TAD formal de `Sku` | 🟡 | `Producto` documentado en `DOCUMENTACION.md`; no hay especificación TAD formal separada **[pendiente]** |
| P3 | Put-away: reparto proporcional + capacidad + compatibilidad de familias + ABC-A cerca del dock | 🟡 | Solo la "cercanía al dock por rotación" ✅; reparto proporcional, capacidad y familias ❌ |
| P4 | Ruta de picking como lista circular; TAD de `Pedido` | ✅ / 🟡 | `RutaPicking` ✅. TAD de `Pedido` especificado en la nota *08* (`id int`, `prioridad`, `atendido`), pero el código usa `codigo String`, `cliente`, `SKU`, `cantidad`, sin prioridad ni estado |
| P5 | Pedidos como lista enlazada simple propia | ✅ | `ListaPedidos` + `Nodo` (la nota *08* la llamaba `NodoPedido` e incluía `insertarPorPrioridad`, que no existe) |

### 5.5 Corte 3, semana 13 (avance 60 %): demo de punta a punta

| Persona | Entregable (plan) | Estado | Evidencia / nota |
|---|---|---|---|
| P1 | Pila para deshacer cambios en la **construcción** del almacén | 🟡 | `PilaCambios` ✅, pero deshace **colocar/retirar productos**, no la construcción (que no es incremental) |
| P2 | Catálogo consultable en vivo, altas/bajas en caliente | ✅ | `MainFachada` opciones 8–13 |
| P3 | Put-away integrado (recibe artículo → slot o rechazo con motivo) | 🟡 | Colocación manual con validación de celda (`agregarProducto` rechaza con motivo) y ubicación automática por rotación; sin motor put-away propiamente dicho |
| P4 | Cola FIFO + cola con prioridad; oleadas | ❌ / 🟡 | Colas ❌. `armarRuta` mete **todos** los pedidos en una sola ruta (equivale a una única oleada); no se pueden agrupar N pedidos |
| P5 | Consola que conecte los módulos en un menú; demo end-to-end; README | ✅ / ❌ | `MainFachada` + `Slotify` ✅; **no hay `README.md`** en el repo (existen `DOCUMENTACION.md` y `LISTAS-ENLAZADAS.md`) |

### 5.6 Corte 4, semana 15 (PC3): árboles

| Persona | Entregable (plan) | Estado | Evidencia / nota |
|---|---|---|---|
| P1 | Árbol general Zona → Sub-zona → Pasillo → Slot | 🟡 | `ArbolAlmacen` ✅, con 3 niveles (Almacén → Pasillo → Slot) |
| P2 | Árbol binario sobre el catálogo con preorden/inorden/postorden | ✅ | `ArbolCatalogo` (además es ABB, con terminología y tipos) |
| P3 | Aportar al árbol general o al binario | — | Sin trazabilidad por autor: el historial de git muestra commits de `piales00` y uno de `S4m090` **[pendiente]** |
| P4 | Ídem | — | Ídem |
| P5 | Validar la integración de las estructuras nuevas | 🟡 | Integradas en `MainGuiado` paso 13; **no** integradas en `Slotify`/`MainFachada` |

### 5.7 Corte 5, semana 18 (PROY final): ABB → AVL

| Persona | Entregable (plan) | Estado | Evidencia / nota |
|---|---|---|---|
| P2 | ABB por SKU, luego balanceado a AVL | 🟡 | ABB ✅; **rotaciones AVL ❌** ([4.9](#49-árbol-avl--pendiente-corte-5)) |
| P1 | Grid + jerarquía cerrados | 🟡 | Ver Cortes 1 y 4 |
| P3 | Put-away integrado con el índice AVL (búsqueda O(log n)) | ❌ | El índice no está sincronizado con el catálogo (riesgo R1) ni lo usa ningún otro módulo |
| P4 | Ruteo + pedidos cerrados, oleadas probadas con volumen | 🟡 | Ruteo y pedidos ✅; oleadas y pruebas de volumen ❌ |
| P5 | Tests de integración, validación contra `digital_twin_data.json`, README final, demo completa | ❌ | Sin `src/test`, sin validación contra el dataset, sin README |

### 5.8 Línea de tiempo real (git)

| Fecha | Commit | Hito |
|---|---|---|
| 2026-08-26 | `3b211be` | Estructura inicial |
| 2026-08-27 → 09-03 | `194f066` … `06e7d95` | `Producto`, altas/bajas, primer ordenamiento (bubble) |
| 2026-09-13 → 09-15 | `7c440b9` … `7bec65d` | Almacén 2D, ordenamientos del catálogo (`f82a842`, autor `S4m090`), búsqueda binaria, `MainGuiado` |
| 2026-09-17 | `887c153` | Todo en un solo paquete |
| 2026-09-24 → 09-29 | `f6b1f67`, `9128ab9`, `6b7f2be` | Lista enlazada de pedidos (insertar, eliminar, recorrer, buscar, ordenar) |
| 2026-10-22 | `f276b9d`, `79c0c3b` | Pila, lista circular, fachada `Slotify` + `MainFachada`; `MainGuiado` actualizado |
| 2026-11-04 | `f846567` | Árbol general y ABB |

---

## 6. Pendientes, riesgos y mejoras detectadas

### 6.1 Riesgos y defectos en el código

| ID | Hallazgo | Evidencia | Impacto | Mejora propuesta |
|---|---|---|---|---|
| R1 | **`ArbolCatalogo` no está sincronizado con `Catalogo`** | El árbol se carga solo en el paso 13 (`cargarDesde` / `cargarBalanceado`). `operacionesArbol` inserta y elimina **solo en el árbol** ("el catálogo no cambia"); las altas/bajas posteriores del catálogo no llegan al árbol. `Slotify` no tiene árbol | El índice se desactualiza; no sirve como índice real del catálogo | Mantener el ABB/AVL dentro de `Catalogo` (o `Slotify`) y actualizarlo en `agregarProducto`, `eliminarProducto` y `actualizarProducto` (si cambia el SKU: eliminar + insertar) |
| R2 | **`ArbolAlmacen.construir()` recorre todas las celdas una vez por pasillo** | Bucle `pasillo` × `filas` × `columnas` | O(P · n) en vez de O(n) | Crear primero los nodos de pasillo en un arreglo `NodoGeneral[P+1]` y hacer **una** pasada por la matriz colgando cada celda en `nodos[celda.getPasillo()]` |
| R3 | **`NoSuchElementException` en la opción 20 con entrada redirigida** | Reproducido: `printf '10\n20\n\n20\n\n' \| java -cp target/classes org.slotify.MainFachada` → `java.util.NoSuchElementException: No line found` en `Utils.leerTexto` ← `Utils.confirmar` ← `MainFachada.rutaPicking(MainFachada.java:505)`. Variante: sin la línea para la pausa intermedia falla en `Utils.pausa` ← `rutaPicking(MainFachada.java:495)` | Con stdin redirigido o EOF (scripts, pruebas automatizadas, Ctrl+D) el programa aborta. La opción 20 es la más expuesta porque tiene una pausa intermedia y un bucle `confirmar` | En `Utils.leerTexto`/`pausa`, comprobar `sc.hasNextLine()` y, si no hay más líneas, devolver un valor por defecto o terminar de forma ordenada |
| R4 | **Claves iguales a la derecha vs. duplicados bloqueados** | `insertar(NodoArbol, Producto)` manda `>= 0` a la derecha; el `insertar` público rechaza el SKU si `buscar` lo encuentra | Inconsistencia de diseño (la rama de iguales nunca se usa) y doble recorrido por inserción (buscar + insertar) | Decidir una política: rechazar en el recursivo cuando `c == 0` (una sola pasada) o documentar que se admiten duplicados |
| R5 | **"Hojas (slots)" cuenta pasillos vacíos** | En la corrida real: 10 productos colocados, pero `contarHojas()` = 15 (5 pasillos sin productos son hojas). `MainGuiado` lo etiqueta "Hojas (slots, contadas en postorden)" | Métrica engañosa en la demo | Contar solo hojas de nivel 2 o cambiar la etiqueta a "hojas" |
| R6 | **`MainGuiado` no muestra la pila ni la ruta de picking** | `pasoRetirarProducto` usa `Almacen.eliminarProducto` sin `push`; no hay paso de ruta | El recorrido guiado no cubre OE4 ni OE5; solo se ven en `MainFachada` | Añadir un paso "Deshacer" y otro "Ruta de picking" reutilizando `Slotify`, o hacer que `MainGuiado` use la fachada |
| R7 | `buscarProductoBinario` reordena el catálogo como efecto colateral | Si `ordenadoPorNombre` es falso llama a `ordenarProductosPorNombre()` (Bubble, O(n²)) y cambia el orden visible y las `posicion` | Sorpresa para el usuario; el costo real de la "binaria" en su primera llamada es O(n²) | Buscar sobre una copia ordenada o avisar del reordenamiento (hoy solo dice "se ordena primero") |
| R8 | Quick sort con pivote = último elemento | `particionar` usa `productos[fin]` | O(n²) con datos ya ordenados por volumen | Pivote mediana de tres o aleatorio |
| R9 | `cargarBalanceado` ordena con insertion sort | Bucle interno sobre `ordenados[]` | O(n²) para cargar | Reutilizar `ordenarProductosPorSKU` (merge sort) sobre `copiarCatalogo()` |
| R10 | Distancia de ruta Manhattan sin obstáculos | `Parada.distanciaA` | La distancia (18 → 12) ignora paredes y estanterías; además el dock `(filas-1, 1)` está en la fila de borde | Distancia por pasillos (BFS sobre `esTransitable()`, que ya existe en `EstadoProducto`) o en metros, según el plan |
| R11 | El almacén guarda **copias** de `Producto` | `ubicarProductos` coloca objetos de `copiarCatalogo()` | Objeto en la celda ≠ objeto del catálogo; coherente solo porque todo se cruza por SKU | Ordenar un arreglo de referencias en vez de clonar los productos |
| R12 | Deshacer un RETIRAR falla si el SKU se actualizó | `deshacer` busca por el SKU guardado en `Cambio` | Mensaje "ya no existe en el catálogo" | Guardar la referencia, o vaciar/ajustar la pila al actualizar |
| R13 | La pila descarta cambios al llenarse | `push` devuelve `false` con capacidad 10 | Cambios no deshacibles | Pila circular (sobrescribe el más antiguo) o pila dinámica enlazada |
| R14 | Encapsulamiento débil | `Catalogo.numeroActualProductos` y `Producto.posicion` son `public`; `Almacen` mezcla API estática e instancia; `getInstancia(f, c)` ignora los argumentos si ya existe | Acoplamiento y errores sutiles | Getters y una API de `Almacen` coherente |
| R15 | Sin pruebas automatizadas | No existe `src/test`; el commit `29a6ad8` "pruebas de test" solo agregó 4 líneas a `src/main/java/org/App/Main.java` (ya eliminado), nunca hubo tests | OE7 incompleto; regresiones sin detectar | JUnit sin dependencias de producción, o pruebas por consola con entradas redirigidas (requiere corregir R3) |

### 6.2 Pendientes respecto al plan (Nautilus)

| Pendiente | Corte del plan | Prioridad sugerida |
|---|---|---|
| AVL: altura en el nodo, rotaciones LL/RR/LR/RL, rebalanceo en insertar/eliminar | 5 | Alta (entrega final) |
| Integrar el índice ABB/AVL al catálogo (`Slotify`) y al put-away | 5 | Alta |
| Cola FIFO de pedidos y cola con prioridad (urgente/normal); `Pedido.prioridad` y timestamps | 3 | Alta (tema del sílabo, aún sin cubrir) |
| Oleadas (agrupar N pedidos por ruta) | 3 | Media |
| Lista doblemente enlazada (recorrido de pasillo) | 2 | Media |
| Put-away: capacidad de slot (peso/volumen), compatibilidad de familias, reparto proporcional | 2–3 | Media |
| Heat / métricas de picking (M6) | 1–5 | Baja |
| Importación CSV, comparación y fusión de catálogos | 1 | Baja |
| Distancias reales en metros y velocidad por herramienta | 1 | Baja |
| Árbol general con Zona y Sub-zona | 4 | Baja |
| README, tests de integración, validación contra `digital_twin_data.json` | 5 | Media |
| Asignar nombres a P1–P5 en el plan | 1 | Administrativa |

### 6.3 Inconsistencias entre documentos

| Tema | Plan / informe | Código real |
|---|---|---|
| Versión mínima de Java | Informe Avance 1 y `DOCUMENTACION.md`: "Java 14 o superior" | `Slotify` usa `record` (estándar desde **Java 16**); `pom.xml` fija 21 |
| Nombre y paquetes | `TwinSlot-Java`, `com.twinslot.<módulo>` | Repo `Slotify`, un solo paquete `org.slotify` |
| TAD `Pedido` / nodo | Nota *08*: `NodoPedido`, `id int`, `prioridad`, `atendido`, `insertarPorPrioridad` | `Nodo`, `codigo String`, `cliente`, sin prioridad ni estado |
| Pila | Deshacer la **construcción** del almacén | Deshace colocar/retirar productos |
| Árbol general | 5 niveles con zonas | 3 niveles |
| Integrantes / docente en el informe | Plantilla `[Nombre del integrante 1]…` | Nombres reales en el deck y en este documento |
| Demostración de OE4/OE5 | Informe: "Implementado" | Cierto, pero solo en `MainFachada`; el recorrido guiado no las incluye |

---

## 7. Glosario y referencias

### 7.1 Glosario

| Término | Definición |
|---|---|
| **SKU** | Código único de un producto (p. ej., `SKU-003`) |
| **Picking** | Recolección física de los productos de un pedido |
| **Put-away / slotting** | Decidir dónde guardar un producto que llega; *reslotting* es reubicar productos ya guardados |
| **Slot / estantería / celda** | Posición física donde se guarda un producto; en Slotify, una `Celda` en estado `VACIO`/`OCUPADO` |
| **Pasillo** | Celda transitable (`PASILLO`) desde la que se accede a las estanterías vecinas |
| **Dock / entrada (▲)** | Punto de inicio y fin de toda ruta de picking; en el código, `(filas-1, 1)` |
| **Rotación** | Unidades/mes que se mueven de un producto; criterio para ubicarlo cerca del dock |
| **Clasificación ABC** | A = alta rotación, B = media, C = baja |
| **S-shape / serpentina** | Heurística de ruteo: recorrer cada pasillo con paradas de punta a punta, alternando el sentido |
| **Oleada (batch)** | Agrupar varios pedidos en una sola ruta |
| **Heat** | Medida del costo en tiempo de acceder a un slot (módulo M6, no implementado) |
| **TAD** | Tipo abstracto de datos: datos + operaciones, especificados antes del código |
| **Lista enlazada simple / circular** | Nodos con referencia al siguiente; en la circular, el último apunta al primero (aquí, al dock centinela) |
| **Pila (LIFO)** | El último elemento en entrar es el primero en salir; `push`/`pop`/`peek`, índice `tope` |
| **Cola (FIFO)** | El primero en entrar es el primero en salir; `enqueue`/`dequeue`, `front`/`rear` |
| **Árbol general** | Árbol cuyos nodos tienen cualquier número de hijos; aquí con primer hijo / siguiente hermano |
| **ABB** | Árbol binario de búsqueda: claves menores a la izquierda, mayores a la derecha |
| **AVL** | ABB autobalanceado: en todo nodo, \|h_izq − h_der\| ≤ 1, mantenido con rotaciones |
| **Árbol lleno / completo / balanceado** | Lleno: cada nodo tiene 0 o 2 hijos. Completo: niveles llenos salvo el último, que se llena de izquierda a derecha. Balanceado: regla AVL |
| **Preorden / inorden / postorden** | Raíz-izq-der / izq-raíz-der / izq-der-raíz |
| **Fachada** | Patrón que expone una interfaz única (`Slotify`) sobre varios subsistemas |
| **Singleton** | Una sola instancia global (`Almacen`, `SharedScanner`) |

### 7.2 Referencias

**Repositorio** (`/home/uncore/Projects/Slotify`)
- Código fuente: `src/main/java/org/slotify/*.java` (26 archivos), `pom.xml`.
- `DOCUMENTACION.md`: documentación técnica por clase y método.
- `LISTAS-ENLAZADAS.md`: recorrido, búsqueda y ordenamiento de la lista de pedidos.
- Historial: `git log` (27 commits, del 2026-08-26 al 2026-11-04).
- Deck de exposición: `.deck-build/project/slides/` (ignorado por git).

**Planificación** (Nautilus, `01 - Projects/TwinSlot-Java/`)
- `00 - Index.md`, `01 - Arquitectura.md`, `02 - Datos y Estructuras.md`, `03 - Asignacion de Equipo.md`, `04 - Modulos y Alcance.md`, `05 - Documento Definitivo.md`, `06 - Plan Academico AED.md`, **`07 - Planificacion Definitiva.md`**, `08 - Listas Enlazadas.md`, **`09 - Arbol General.md`**, **`10 - Arbol Binario Catalogo.md`**, `BRAINSTORMMING.md`, `Imagenes para la EXPO.md`, `DOCUMENTACION.md`.

**Informes y material del curso**
- *Informe Final – Avance 1* (`Informe_Final_Avance1_Slotify.docx`), secciones 1–4.
- UTP, *Algoritmo y Estructura de datos*, Clase N.° 13: "Árboles generales y terminología" (`CLASE_13_A_AED-1.pdf`): terminología, representación, características y tipos de árboles; repaso de colas (`Enqueue`/`Dequeue`, `Front`/`Rear`, cola con prioridad).

---

## Anexo A · Verificación realizada

| Verificación | Comando / método | Resultado |
|---|---|---|
| Compilación | `mvn -q compile` | Sin errores (OpenJDK 21.0.12.1) |
| Conteo de código | `wc -l src/main/java/org/slotify/*.java` | 26 archivos, 4 236 líneas |
| Almacén 10 × 20 | `MainGuiado` pasos 1–4 | 7 pasillos, 66 estanterías; 12 colocados, 12/66 (18 %) |
| Ruta de picking | `printf '10\n20\n\n20\n\nn\n\n0\n' \| java -cp target/classes org.slotify.MainFachada` | 5 paradas; distancia **18 → 12** celdas; recorrido de 6 tramos |
| Búsquedas en el catálogo | `MainGuiado` paso 8, tras ordenar por nombre | "Neumático": lineal 9 comparaciones, binaria 2 (12 productos) |
| Lista de pedidos | `MainGuiado` paso 12 (insertar PED-006 al inicio, PED-007 al final, eliminar PED-003) | 6 nodos recorridos = contador; PED-002 en posición 2, 3 comparaciones |
| Árbol general | `MainGuiado` paso 13 (tras retirar SKU-001 y eliminar SKU-012) | Nodos 18, hojas 15, altura 3, grado 7 |
| ABB | `MainGuiado` paso 13 (11 productos) | Degenerado: altura 11, 1 hoja. Balanceado: raíz SKU-006, altura 4, 4 hojas, balanceado sí. SKU-009 en 2 comparaciones |
| Excepción con EOF | `printf '10\n20\n\n20\n\n' \| java … MainFachada` | `NoSuchElementException: No line found` en `MainFachada.rutaPicking:505` |
| Métricas no verificables | Tiempos de ejecución, pruebas con distintos volúmenes, cobertura de pruebas | **[pendiente]** |
