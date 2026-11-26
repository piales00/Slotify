# Slotify

Aplicación de consola para organizar un almacén, su catálogo, pedidos y rutas de picking. `MainFachada` es el único punto de entrada y coordina las operaciones mediante la fachada `Slotify`. Las estructuras usan arreglos y nodos propios, sin colecciones de `java.util`.

## Requisitos y ejecución

Java 21 y Maven. Desde la raíz:

```bash
mvn -q compile && java -cp target/classes org.slotify.MainFachada
```

El programa pide las dimensiones del almacén y carga productos y pedidos de ejemplo. La opción 0 del menú principal pide confirmación para salir; en los submenús vuelve al menú principal; el fin de entrada (EOF) también cierra el programa ordenadamente.

## Estructuras de datos

| Estructura | Clase | Dónde se ve en el menú |
| --- | --- | --- |
| Matriz de celdas | `Almacen`, `Celda` | Almacén → 1–5: almacén y ubicaciones |
| Arreglo de productos | `Catalogo` | Catálogo → 1–6: catálogo, ordenamientos y búsquedas |
| Pila estática (LIFO) | `PilaCambios`, `Cambio` | Almacén → 6–7: deshacer e historial |
| Lista simplemente enlazada | `ListaPedidos`, `Nodo` | Pedidos → 1–6: pedidos, recorrido y vista ordenada |
| Cola con prioridad (FIFO por prioridad) | `ListaPedidos`, `Pedido` | Pedidos → 2: registrar urgente/normal; 7: atender cabeza |
| Lista circular | `RutaPicking`, `NodoParada` | Ruta de picking → 1: armar y recorrer |
| Árbol binario de búsqueda por SKU | `ArbolCatalogo`, `NodoArbol` | Árbol binario (ABB) → 1–5: árbol, resumen, recorridos, búsqueda con camino, comparación y nodos |

El ABB se sincroniza con las altas, modificaciones y bajas del catálogo. Árbol binario (ABB) → 4 compara la carga de SKU ordenados con la carga por medianas y deja el índice balanceado. Pedidos → 6 ordena una copia para conservar el FIFO de la cola.

## Mejoras futuras

AVL con rotaciones, preparación de pedidos por oleadas, put-away por capacidad, heat (mapa de actividad), importación CSV, lista doble y tests automatizados.
