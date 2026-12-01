package org.slotify;

public class Main {

  private static final Slotify sistema = new Slotify();

  public static void main(String[] args) {
    try {
      iniciar();
    } catch (Utils.FinEntrada e) {
      Utils.info("Fin de entrada. Cerrando Slotify.");
    } finally {
      sistema.cerrar();
    }
  }

  private static void mostrarBanner() {
    System.out.println("""

        ███████╗██╗      ██████╗ ████████╗██╗███████╗██╗   ██╗
        ██╔════╝██║     ██╔═══██╗╚══██╔══╝██║██╔════╝╚██╗ ██╔╝
        ███████╗██║     ██║   ██║   ██║   ██║█████╗   ╚████╔╝
        ╚════██║██║     ██║   ██║   ██║   ██║██╔══╝    ╚██╔╝
        ███████║███████╗╚██████╔╝   ██║   ██║██║        ██║
        ╚══════╝╚══════╝ ╚═════╝    ╚═╝   ╚═╝╚═╝        ╚═╝
                  Gestión inteligente de almacenes
        """);
  }

  private static void iniciar() {
    mostrarBanner();
    System.out.println("Todo lo que verás pasa por una sola clase: Slotify.");
    System.out.println("El main sólo pregunta y muestra; la fachada coordina catálogo, almacén y pedidos.");
    System.out.println();

    boolean salir = false;
    while (!salir) {
      Utils.mostrarMenu("MENÚ PRINCIPAL", new String[] {
          "Ver almacenes guardados", "Crear un almacén nuevo", "Abrir un almacén guardado",
          "Eliminar un almacén guardado" }, "Salir");
      int opcion = Utils.leerEntero("Elige una opción: ", 0, 4);
      switch (opcion) {
        case 1 -> verAlmacenes();
        case 2 -> crearAlmacenNuevo();
        case 3 -> abrirAlmacenGuardado();
        case 4 -> eliminarAlmacenGuardado();
        default -> salir = Utils.confirmar("¿Seguro que quieres salir?");
      }
    }

    Utils.exito("¡Hasta luego! Gracias por usar Slotify.");
  }

  private static void verAlmacenes() {
    Utils.titulo("ALMACENES GUARDADOS");
    ArchivoAlmacen.Resumen[] almacenes = sistema.listarAlmacenes();
    if (almacenes.length == 0) {
      Utils.info("Todavía no hay almacenes guardados. Crea uno con la opción 2.");
      Utils.pausa();
      return;
    }
    mostrarTablaAlmacenes(almacenes);
    Utils.pausa();
  }

  private static void mostrarTablaAlmacenes(ArchivoAlmacen.Resumen[] almacenes) {
    String formato = "  %-3s %-22s %-10s %10s %8s %12s%n";
    String cabecera = String.format(formato, "#", "Nombre", "Medidas", "Productos", "Pedidos", "Última vez");
    System.out.print(cabecera);
    System.out.println("  " + "─".repeat(cabecera.length() - 3));

    for (int i = 0; i < almacenes.length; i++) {
      ArchivoAlmacen.Resumen resumen = almacenes[i];
      System.out.printf(formato, i + 1, recortar(resumen.nombre(), 22),
          resumen.filas() + " x " + resumen.columnas(), resumen.productos(), resumen.pedidos(), resumen.fecha());
    }
  }

  private static void crearAlmacenNuevo() {
    Utils.titulo("CREAR UN ALMACÉN NUEVO");
    System.out.println("Los bordes serán paredes y el sistema reparte pasillos y estanterías automáticamente.");

    String nombre = Utils.leerTexto("Nombre del almacén: ", 22);
    if (sistema.existeAlmacenGuardado(nombre)
        && !Utils.confirmar("Ya hay un almacén guardado en " + sistema.archivoDe(nombre) + ". ¿Lo reemplazas?")) {
      return;
    }

    int filas = Utils.leerEntero("¿Cuántas filas quieres (" + Slotify.MIN_FILAS + "-" + Slotify.MAX_FILAS + ")? ",
        Slotify.MIN_FILAS, Slotify.MAX_FILAS);
    int columnas = Utils.leerEntero(
        "¿Cuántas columnas quieres (" + Slotify.MIN_COLUMNAS + "-" + Slotify.MAX_COLUMNAS + ")? ",
        Slotify.MIN_COLUMNAS, Slotify.MAX_COLUMNAS);

    sistema.crearAlmacen(nombre, filas, columnas);

    if (Utils.confirmar("¿Quieres cargar los productos y pedidos de ejemplo?")) {
      sistema.cargarCatalogoDeEjemplo();
      int colocados = sistema.llenarAlmacen();
      sistema.cargarPedidosDeEjemplo();
      Utils.exito("Almacén \"" + nombre + "\" de " + filas + "x" + columnas + " creado con "
          + sistema.totalProductos() + " productos (" + colocados + " colocados) y "
          + sistema.totalPedidos() + " pedidos.");
      Utils.info("Los productos con más rotación se colocaron más cerca de la entrada (▲).");
    } else {
      Utils.exito("Almacén \"" + nombre + "\" de " + filas + "x" + columnas + " creado vacío.");
    }

    System.out.println();
    sistema.mostrarAlmacen();
    Utils.pausa();
    trabajarConAlmacen();
  }

  private static void abrirAlmacenGuardado() {
    Utils.titulo("ABRIR UN ALMACÉN");
    ArchivoAlmacen.Resumen[] almacenes = sistema.listarAlmacenes();
    if (almacenes.length == 0) {
      Utils.info("Todavía no hay almacenes guardados. Crea uno con la opción 2.");
      Utils.pausa();
      return;
    }

    mostrarTablaAlmacenes(almacenes);
    int elegido = Utils.leerEntero("Número del almacén (0 para volver): ", 0, almacenes.length);
    if (elegido == 0) {
      return;
    }

    if (!sistema.abrirAlmacen(almacenes[elegido - 1].archivo())) {
      Utils.pausa();
      return;
    }

    Utils.exito("Almacén \"" + sistema.getNombreAlmacen() + "\" abierto con " + sistema.totalProductos()
        + " productos y " + sistema.totalPedidos() + " pedidos.");
    System.out.println();
    sistema.mostrarAlmacen();
    Utils.pausa();
    trabajarConAlmacen();
  }

  private static void eliminarAlmacenGuardado() {
    Utils.titulo("ELIMINAR UN ALMACÉN");
    ArchivoAlmacen.Resumen[] almacenes = sistema.listarAlmacenes();
    if (almacenes.length == 0) {
      Utils.info("Todavía no hay almacenes guardados.");
      Utils.pausa();
      return;
    }

    mostrarTablaAlmacenes(almacenes);
    int elegido = Utils.leerEntero("Número del almacén a eliminar (0 para volver): ", 0, almacenes.length);
    if (elegido == 0) {
      return;
    }

    ArchivoAlmacen.Resumen objetivo = almacenes[elegido - 1];
    if (!Utils.confirmar("Se borrará \"" + objetivo.nombre() + "\" y no se puede deshacer. ¿Continuar?")) {
      return;
    }

    if (sistema.eliminarAlmacen(objetivo.archivo())) {
      Utils.exito("Almacén \"" + objetivo.nombre() + "\" eliminado.");
    }
    Utils.pausa();
  }

  private static void trabajarConAlmacen() {
    boolean volver = false;
    while (!volver) {
      mostrarMenu();
      int opcion = Utils.leerEntero("Elige una opción: ", 0, 6);
      if (opcion == 0) {
        volver = true;
      } else if (opcion == 6) {
        reporteGeneral();
        Utils.pausa();
      } else {
        submenu(opcion);
      }
    }

    if (sistema.guardarAlmacen()) {
      Utils.exito("Cambios guardados en datos/" + sistema.archivoDe(sistema.getNombreAlmacen()) + ".");
    }
  }

  private static void mostrarMenu() {
    Utils.mostrarMenu("ALMACÉN: " + sistema.getNombreAlmacen(), new String[] {
        "Almacén", "Catálogo", "Pedidos (lista y cola con prioridad)",
        "Ruta de picking", "Árbol binario (ABB)", "Reporte general" }, "Guardar y volver al menú principal");
  }

  private static String recortar(String texto, int maximo) {
    return texto.length() <= maximo ? texto : texto.substring(0, maximo - 1) + "…";
  }

  private static void reporteGeneral() {
    Utils.titulo("REPORTE GENERAL");
    int ocupados = sistema.estantesOcupados();
    int capacidad = ocupados + sistema.estantesLibres();
    int porcentaje = capacidad == 0 ? 0 : ocupados * 100 / capacidad;
    int urgentes = sistema.contarPedidosUrgentes();

    System.out.println(" ALMACÉN");
    System.out.println("   Tamaño              : " + sistema.getFilas() + "x" + sistema.getColumnas()
        + "  ·  " + sistema.getPasillos() + " pasillo(s)");
    System.out.println("   Estanterías         : " + ocupados + "/" + capacidad + " ocupadas (" + porcentaje + "%)");
    System.out.println("   Cambios deshacibles : " + sistema.cambiosEnHistorial() + "/" + sistema.capacidadHistorial());
    System.out.println();
    System.out.println(" CATÁLOGO");
    System.out.println("   Productos           : " + sistema.totalProductos());
    System.out.println("   Por clasificación   : A = " + sistema.contarProductosPorClasificacion("A")
        + "  ·  B = " + sistema.contarProductosPorClasificacion("B")
        + "  ·  C = " + sistema.contarProductosPorClasificacion("C"));
    System.out.println();
    System.out.println(" PEDIDOS");
    System.out.println("   En cola             : " + sistema.totalPedidos()
        + "  (urgentes = " + urgentes + "  ·  normales = " + (sistema.totalPedidos() - urgentes) + ")");
    System.out.println("   Unidades pedidas    : " + sistema.totalUnidadesPedidas());
    System.out.println();
    System.out.println(" RUTA DE PICKING");
    if (sistema.paradasEnRuta() == 0) {
      System.out.println("   Sin armar (Ruta de picking → 1)");
    } else {
      System.out.println("   Paradas             : " + sistema.paradasEnRuta()
          + "  ·  distancia " + sistema.distanciaRuta() + " celda(s)");
    }
    System.out.println();
    System.out.println(" ÁRBOL BINARIO (ABB)");
    System.out.println("   Nodos / altura      : " + sistema.nodosArbol() + " / " + sistema.alturaArbol()
        + "  ·  " + (sistema.arbolBalanceado() ? "balanceado" : "no balanceado"));
  }

  private static void submenu(int seccion) {
    String[] titulos = { "ALMACÉN", "CATÁLOGO", "PEDIDOS (LISTA Y COLA CON PRIORIDAD)",
        "RUTA DE PICKING", "ÁRBOL BINARIO (ABB)" };
    String[][] opciones = {
        { "Ver almacén", "Ver productos por pasillo", "Buscar ubicación de un producto",
            "Colocar un producto del catálogo", "Retirar un producto de su ubicación",
            "Deshacer último cambio", "Ver pila de cambios" },
        { "Ver catálogo", "Agregar y colocar un producto nuevo", "Actualizar un producto",
            "Ordenar el catálogo", "Buscar un producto por nombre", "Eliminar un producto del catálogo" },
        { "Ver pedidos", "Registrar un pedido", "Eliminar un pedido", "Recorrer la lista",
            "Buscar un pedido", "Ordenar los pedidos", "Atender siguiente pedido (cola con prioridad)" },
        { "Armar y recorrer la ruta" },
        { "Ver árbol y resumen", "Ver preorden, inorden y postorden", "Buscar SKU mostrando el camino",
            "Ver árbol degenerado vs balanceado", "Describir un nodo" }
    };
    // Cada posición conserva una acción existente de la fachada.
    int[][] acciones = { { 1, 2, 3, 4, 5, 6, 7 }, { 8, 9, 10, 11, 12, 13 },
        { 14, 15, 16, 17, 18, 19, 26 }, { 20 }, { 21, 22, 23, 24, 25 } };
    int indice = seccion - 1;
    while (true) {
      Utils.mostrarMenu(titulos[indice], opciones[indice], "Volver al menú principal");
      int opcion = Utils.leerEntero("Elige una opción: ", 0, opciones[indice].length);
      if (opcion == 0) {
        return;
      }
      ejecutar(acciones[indice][opcion - 1]);
      Utils.pausa();
    }
  }

  private static void ejecutar(int opcion) {
    if (sistema.totalProductos() == 0
        && (opcion == 3 || opcion == 4 || (opcion >= 10 && opcion <= 13) || opcion == 15)) {
      Utils.info("El catálogo está vacío.");
      return;
    }
    if (sistema.sinPedidos() && opcion >= 16 && opcion <= 19) {
      Utils.info("No hay pedidos.");
      return;
    }
    switch (opcion) {
      case 1 -> verAlmacen();
      case 2 -> verProductosPorPasillo();
      case 3 -> buscarUbicacion();
      case 4 -> colocarProductoDelCatalogo();
      case 5 -> retirarProducto();
      case 6 -> deshacer();
      case 7 -> verPilaDeCambios();
      case 8 -> verCatalogo();
      case 9 -> agregarProducto();
      case 10 -> actualizarProducto();
      case 11 -> ordenarCatalogo();
      case 12 -> buscarProducto();
      case 13 -> eliminarProducto();
      case 14 -> mostrarPedidos("Pedidos");
      case 15 -> registrarPedido();
      case 16 -> eliminarPedido();
      case 17 -> recorrerPedidos();
      case 18 -> buscarPedido();
      case 19 -> ordenarPedidos();
      case 20 -> rutaPicking();
      case 21 -> verArbol();
      case 22 -> recorridosArbol();
      case 23 -> buscarEnArbol();
      case 24 -> compararArboles();
      case 25 -> sistema.describirNodoCatalogo(Utils.leerTexto("SKU del nodo: ").toUpperCase(java.util.Locale.ROOT));
      case 26 -> atenderPedido();
      default -> {
      }
    }
  }

  private static void verAlmacen() {
    Utils.titulo("ALMACÉN");
    sistema.mostrarAlmacen();
  }

  private static void verProductosPorPasillo() {
    Utils.titulo("PRODUCTOS POR PASILLO");
    sistema.mostrarProductosPorPasillo();
  }

  private static void buscarUbicacion() {
    Utils.titulo("BUSCAR UBICACIÓN EN EL ALMACÉN");
    String sku = Utils.leerTexto("SKU (ej: SKU-003): ").toUpperCase(java.util.Locale.ROOT);
    String ubicacion = sistema.describirUbicacionDe(sku);
    if (ubicacion == null) {
      Utils.error("El producto " + sku.toUpperCase() + " no está en el almacén.");
    } else {
      Utils.exito("Está en " + ubicacion + ".");
    }
  }

  private static void colocarProductoDelCatalogo() {
    Utils.titulo("COLOCAR UN PRODUCTO DEL CATÁLOGO");
    if (sistema.estantesLibres() == 0) {
      Utils.error("El almacén está lleno, no hay estanterías libres.");
      return;
    }

    String sku = Utils.leerTexto("SKU del producto a colocar (ej: SKU-001): ").toUpperCase(java.util.Locale.ROOT);
    Producto producto = sistema.buscarPorSKU(sku);
    if (producto == null) {
      Utils.error("No existe ningún producto con el SKU " + sku.toUpperCase() + ".");
      return;
    }
    if (sistema.ubicacionDe(producto.getSKU()) != null) {
      Utils.error(producto.getNombre() + " ya está en " + sistema.describirUbicacionDe(producto.getSKU())
          + ". Retíralo primero (Almacén → 5).");
      return;
    }

    elegirCeldaYColocar(producto);
  }

  private static void elegirCeldaYColocar(Producto producto) {
    System.out.println();
    System.out.println("Elige dónde colocarlo. Solo se puede en una estantería libre [ ].");
    sistema.mostrarAlmacen();
    int[] celda = leerCelda();
    if (celda == null || !sistema.colocarProducto(producto, celda[0], celda[1])) {
      return;
    }
    Utils.exito(producto.getNombre() + " colocado en " + sistema.describirUbicacionDe(producto.getSKU()) + ".");
    mostrarCambioApilado();
    System.out.println();
    sistema.mostrarAlmacen();
  }

  private static void retirarProducto() {
    Utils.titulo("RETIRAR UN PRODUCTO DE SU UBICACIÓN");
    if (sistema.estantesOcupados() == 0) {
      Utils.info("No hay productos en el almacén.");
      return;
    }

    System.out.println("Elige la fila y columna de una estantería ocupada para retirar su producto.");
    sistema.mostrarAlmacen();
    int[] celda = leerCelda();
    if (celda == null) {
      return;
    }
    Producto retirado = sistema.retirarDeUbicacion(celda[0], celda[1]);
    if (retirado == null) {
      return;
    }
    Utils.exito(retirado.getNombre() + " retirado. Sigue en el catálogo, pero ya no ocupa lugar.");
    mostrarCambioApilado();
    System.out.println();
    sistema.mostrarAlmacen();
  }

  private static int[] leerCelda() {
    int fila = Utils.leerEntero("Fila: ", Integer.MIN_VALUE, Integer.MAX_VALUE);
    if (fila < 0 || fila >= sistema.getFilas()) {
      Utils.error("Fila fuera del almacén: debe estar entre 0 y " + (sistema.getFilas() - 1) + ".");
      return null;
    }
    int columna = Utils.leerEntero("Columna: ", Integer.MIN_VALUE, Integer.MAX_VALUE);
    if (columna < 0 || columna >= sistema.getColumnas()) {
      Utils.error("Columna fuera del almacén: debe estar entre 0 y " + (sistema.getColumnas() - 1) + ".");
      return null;
    }
    return new int[] { fila, columna };
  }

  private static void mostrarCambioApilado() {
    Utils.info("Apilado para deshacer: " + sistema.ultimoCambio() + "  ("
        + sistema.cambiosEnHistorial() + "/" + sistema.capacidadHistorial() + " en la pila)");
  }

  private static void deshacer() {
    Utils.titulo("DESHACER ÚLTIMO CAMBIO (PILA ESTÁTICA)");
    System.out.println("Se saca el último cambio que entró (LIFO) y se aplica la operación contraria.");
    System.out.println();
    System.out.println("Pila antes de deshacer:");
    sistema.mostrarHistorial();
    System.out.println();

    if (!sistema.hayCambios()) {
      Utils.info("No hay cambios que deshacer. Coloca o retira un producto primero desde Almacén o Catálogo.");
      return;
    }

    Cambio deshecho = sistema.deshacer();
    if (deshecho != null) {
      Utils.exito("Deshecho: " + deshecho);
      System.out.println();
      sistema.mostrarAlmacen();
    }
    System.out.println();
    System.out.println("Pila después de deshacer:");
    sistema.mostrarHistorial();
  }

  private static void verPilaDeCambios() {
    Utils.titulo("PILA DE CAMBIOS");
    System.out.println("Arreglo de tamaño fijo: el tope es el último cambio que entró y el primero que sale.");
    System.out.println();
    sistema.mostrarHistorial();
  }

  private static void verCatalogo() {
    Utils.titulo("CATÁLOGO");
    sistema.mostrarCatalogo();
  }

  private static void agregarProducto() {
    Utils.titulo("AGREGAR Y COLOCAR UN PRODUCTO NUEVO");
    Producto producto = Utils.crearNuevoProducto();
    while (!sistema.registrarProducto(producto)) {
      if (!sistema.existeSKU(producto.getSKU())) {
        return;
      }
      producto.setSKU(Utils.leerSKU("Introduce otro SKU: "));
    }
    Utils.exito(producto.getNombre() + " agregado al catálogo.");

    if (sistema.estantesLibres() == 0) {
      Utils.error("El almacén está lleno, no se puede colocar en una estantería.");
      return;
    }
    elegirCeldaYColocar(producto);
  }

  private static void actualizarProducto() {
    Utils.titulo("ACTUALIZAR UN PRODUCTO");
    System.out.println("Catálogo antes de actualizar:");
    sistema.mostrarCatalogo();
    System.out.println();

    String sku = Utils.leerSKU("SKU del producto a actualizar (ej: SKU-001): ");
    Producto original = sistema.buscarPorSKU(sku);
    if (original == null) {
      Utils.error("No existe ningún producto con el SKU " + sku + ".");
      return;
    }

    System.out.println("Introduce los nuevos datos de " + original.getNombre() + ":");
    Producto nuevo = Utils.crearNuevoProducto();

    Slotify.CambioProducto cambio = sistema.actualizarProducto(original, nuevo);
    while (!cambio.actualizado()) {
      nuevo.setSKU(Utils.leerSKU("Introduce otro SKU: "));
      cambio = sistema.actualizarProducto(original, nuevo);
    }
    if (cambio.seSincronizoAlmacen()) {
      Utils.info("También se actualizó en " + cambio.ubicacionSincronizada() + ".");
    }
    Utils.exito("Producto actualizado.");

    System.out.println();
    System.out.println("Catálogo después de actualizar:");
    sistema.mostrarCatalogo();
  }

  private static void ordenarCatalogo() {
    Utils.titulo("ORDENAR EL CATÁLOGO");
    System.out.println("¿Por qué criterio quieres ordenar el catálogo?");
    Slotify.OrdenCatalogo[] criterios = Slotify.OrdenCatalogo.values();
    for (int i = 0; i < criterios.length; i++) {
      System.out.printf("  %d) %-20s (%s)%n", i + 1, criterios[i].getCriterio(), criterios[i].getAlgoritmo());
    }
    int opcion = Utils.leerEntero("Criterio: ", 1, criterios.length);

    sistema.ordenarCatalogo(criterios[opcion - 1]);
    System.out.println();
    Utils.exito("Catálogo ordenado " + criterios[opcion - 1].getCriterio().toLowerCase()
        + " · " + criterios[opcion - 1].getAlgoritmo() + ":");
    sistema.mostrarCatalogo();
  }

  private static void buscarProducto() {
    Utils.titulo("BUSCAR UN PRODUCTO POR NOMBRE");
    System.out.println("¿Qué tipo de búsqueda quieres usar?");
    System.out.println("  1) Búsqueda lineal   (revisa los productos uno por uno)");
    System.out.println("  2) Búsqueda binaria  (necesita el catálogo ordenado por nombre)");
    boolean binaria = Utils.leerEntero("Tipo: ", 1, 2) == 2;
    if (binaria) {
      Utils.info("Si el catálogo no está ordenado por nombre, se ordena primero.");
    }

    String nombre = Utils.leerTexto("¿Qué producto quieres buscar? (nombre exacto): ", 25);
    ResultadoBusqueda resultado = sistema.buscarProducto(nombre, binaria);

    if (resultado.getProducto() == null) {
      Utils.error("No encontrado tras " + resultado.getComparaciones() + " comparación(es).");
    } else {
      Utils.exito("Encontrado en " + resultado.getComparaciones() + " comparación(es) de "
          + sistema.totalProductos() + " productos: " + resultado.getProducto());
    }
  }

  private static void eliminarProducto() {
    Utils.titulo("ELIMINAR UN PRODUCTO DEL CATÁLOGO");
    sistema.mostrarCatalogo();
    System.out.println();

    Slotify.BajaProducto baja = sistema.eliminarProducto(Utils.leerTexto("Nombre del producto a eliminar: ", 25));
    if (!baja.seEncontro()) {
      Utils.error("No existe ningún producto con ese nombre.");
      return;
    }
    if (baja.seLibero()) {
      Utils.info("También se retiró de " + baja.ubicacionLiberada() + ".");
    }
    Utils.exito(baja.producto().getNombre() + " eliminado del catálogo.");
  }

  private static void registrarPedido() {
    Utils.titulo("REGISTRAR UN PEDIDO");
    Utils.info("Los urgentes se atienden primero; cada prioridad conserva su orden de llegada.");

    String codigo = Utils.leerTexto("Código del pedido (ej: PED-010): ", 10).toUpperCase(java.util.Locale.ROOT);
    if (sistema.existeCodigoPedido(codigo)) {
      Utils.error("Ya existe un pedido con el código " + codigo + ".");
      return;
    }
    String cliente = Utils.leerTexto("Cliente: ", 25);
    String sku = Utils.leerSKU("SKU del producto pedido (ej: SKU-001): ");
    if (!sistema.existeSKU(sku)) {
      Utils.error("No existe ningún producto con el SKU " + sku + ".");
      return;
    }
    int cantidad = Utils.leerEntero("Cantidad: ", 1, 10000);
    boolean urgente = Utils.confirmar("¿Es urgente?");
    Pedido pedido = sistema.registrarPedido(codigo, cliente, sku, cantidad, urgente);
    if (pedido == null) {
      return;
    }

    Utils.exito("Pedido registrado en la cola: " + pedido);
    mostrarPedidos("Lista actual");
  }

  private static void eliminarPedido() {
    Utils.titulo("ELIMINAR UN PEDIDO");
    if (sistema.sinPedidos()) {
      Utils.info("No hay pedidos.");
      return;
    }

    mostrarPedidos("Pedidos");
    System.out.println("El nodo anterior pasará a apuntar al siguiente.");
    String codigo = Utils.leerTexto("Código del pedido a eliminar: ", 10);
    Pedido eliminado = sistema.eliminarPedido(codigo);
    if (eliminado == null) {
      Utils.error("No existe ningún pedido con el código " + codigo.toUpperCase() + ".");
      return;
    }
    Utils.exito("Pedido eliminado: " + eliminado);
    mostrarPedidos("Lista tras eliminar");
  }

  private static void recorrerPedidos() {
    Utils.titulo("RECORRIDO DE LA LISTA");
    System.out.println("No hay índices: se empieza en la cabeza y se siguen los enlaces uno a uno.");
    System.out.println();
    sistema.recorrerPedidos();

    System.out.println();
    Utils.info("Nodos contados siguiendo enlaces: " + sistema.contarNodos()
        + "  (el contador dice " + sistema.totalPedidos() + ")");
    Utils.info("Unidades pedidas en total: " + sistema.totalUnidadesPedidas());

    if (!sistema.sinPedidos()) {
      int posicion = Utils.leerEntero("¿Qué posición quieres leer? (0 a "
          + (sistema.totalPedidos() - 1) + "): ", 0, sistema.totalPedidos() - 1);
      Utils.exito("nodo[" + posicion + "] = " + sistema.pedidoEnPosicion(posicion));
      Utils.info("Costó " + (posicion + 1) + " salto(s). En un arreglo habría sido un acceso directo.");
    }
  }

  private static void buscarPedido() {
    Utils.titulo("BÚSQUEDA EN LA LISTA");
    System.out.println("Solo puede ser lineal: para llegar al nodo del medio ya habría que");
    System.out.println("recorrer media lista, así que la búsqueda binaria no aporta nada aquí.");
    System.out.println();
    System.out.println("  1) Por código");
    System.out.println("  2) Por SKU");

    if (Utils.leerEntero("Buscar: ", 1, 2) == 1) {
      String codigo = Utils.leerTexto("Código del pedido a buscar (ej: PED-002): ", 10);
      ResultadoBusquedaPedido resultado = sistema.buscarPedidoPorCodigo(codigo);

      if (resultado.getPedido() == null) {
        Utils.error("No existe ningún pedido con ese código.");
        Utils.info("Se recorrió la lista entera: " + resultado.getComparaciones() + " comparación(es).");
      } else {
        Utils.exito("Encontrado: " + resultado.getPedido());
        Utils.info("Estaba en la posición " + resultado.getPosicion()
            + " y costó " + resultado.getComparaciones() + " comparación(es).");
      }
      return;
    }

    String sku = Utils.leerTexto("SKU para buscar el primer pedido que lo pide (ej: SKU-001): ")
        .toUpperCase(java.util.Locale.ROOT);
    Pedido porSKU = sistema.buscarPedidoPorSKU(sku);
    if (porSKU == null) {
      Utils.error("Ningún pedido de la lista incluye ese SKU.");
    } else {
      Utils.exito("Primer pedido con ese SKU: " + porSKU);
      Utils.info("Pedidos de " + porSKU.getCliente() + ": " + sistema.contarPedidosDeCliente(porSKU.getCliente()));
    }
  }

  private static void ordenarPedidos() {
    Utils.titulo("ORDENAR LA LISTA");
    System.out.println("Una lista se puede ordenar de dos formas: cambiando los enlaces entre");
    System.out.println("nodos, o dejando los nodos quietos e intercambiando los datos.");
    System.out.println();

    Slotify.OrdenPedidos[] criterios = Slotify.OrdenPedidos.values();
    for (int i = 0; i < criterios.length; i++) {
      System.out.printf("  %d) %-14s · %-38s · %s%n", i + 1,
          criterios[i].getCriterio(), criterios[i].getAlgoritmo(), criterios[i].getComplejidad());
    }
    int opcion = Utils.leerEntero("Elige un ordenamiento (1-" + criterios.length + "): ", 1, criterios.length);

    Slotify.OrdenPedidos orden = criterios[opcion - 1];
    Utils.exito("Vista ordenada " + orden.getCriterio().toLowerCase() + " · " + orden.getAlgoritmo() + ".");
    sistema.ordenarPedidos(orden);
    Utils.info("La cola conserva el FIFO dentro de cada prioridad.");
  }

  private static void mostrarPedidos(String titulo) {
    System.out.println();
    System.out.println(titulo + " (" + sistema.totalPedidos() + "):");
    sistema.mostrarPedidos();
    if (!sistema.sinPedidos()) {
      System.out.println();
      sistema.mostrarEnlaces();
    }
  }

  private static void rutaPicking() {
    Utils.titulo("RUTA DE PICKING (LISTA CIRCULAR)");
    System.out.println("El operario sale del dock (▲), pasa por la ubicación de cada pedido y vuelve al");
    System.out.println("dock. Por eso la ruta es una lista circular: la última parada apunta al dock.");
    System.out.println();

    int omitidos = sistema.armarRuta();
    if (omitidos > 0) {
      Utils.info(omitidos + " pedido(s) quedaron fuera porque su producto no está en el almacén.");
    }
    if (sistema.paradasEnRuta() == 0) {
      Utils.info("No hay paradas: el operario no tiene que salir del dock.");
      return;
    }

    mostrarRuta("Ruta en el orden de los pedidos");
    int distanciaInicial = sistema.distanciaRuta();

    System.out.println();
    System.out.println("Ahora se ordena en serpentina (S-shape): pasillo por pasillo, subiendo en uno y");
    System.out.println("bajando en el siguiente, para no tener que retroceder.");
    sistema.ordenarRuta();
    mostrarRuta("Ruta en serpentina");
    Utils.info("Distancia: " + distanciaInicial + " → " + sistema.distanciaRuta() + " celda(s).");
    System.out.println();
    Utils.titulo("RECORRIDO DE LA RUTA");
    System.out.println("Se empieza en el dock y se siguen los enlaces hasta volver a él: no hay null.");
    System.out.println();
    sistema.recorrerRuta();

    System.out.println();
    System.out.println("Al recoger un pedido su parada sale de la ruta: la anterior pasa a apuntar a la siguiente.");
    while (sistema.paradasEnRuta() > 0 && Utils.confirmar("¿Quieres recoger una parada?")) {
      String codigo = Utils.leerTexto("Código del pedido recogido (ej: PED-002): ", 10);
      Parada recogida = sistema.recogerParada(codigo);
      if (recogida == null) {
        Utils.error("Ese pedido no está en la ruta.");
        return;
      } else {
        Utils.exito("Recogido: " + recogida);
        mostrarRuta("Ruta restante");
      }
    }
  }

  private static void verArbol() {
    Utils.titulo("ÁRBOL BINARIO (ABB) DEL CATÁLOGO");
    sistema.mostrarArbolCatalogo();
    sistema.mostrarResumenArbol();
  }

  private static void recorridosArbol() {
    Utils.titulo("RECORRIDOS DEL ABB");
    Utils.info("Preorden (raíz → izq → der): " + sistema.preordenCatalogo());
    Utils.info("Inorden (izq → raíz → der): " + sistema.inordenCatalogo());
    Utils.info("Postorden (izq → der → raíz): " + sistema.postordenCatalogo());
  }

  private static void buscarEnArbol() {
    String sku = Utils.leerTexto("SKU a buscar en el árbol: ").toUpperCase(java.util.Locale.ROOT);
    ResultadoBusqueda resultado = sistema.buscarEnArbol(sku);
    Utils.info("Camino recorrido: " + sistema.caminoEnArbol(sku));
    if (resultado.getProducto() == null) {
      Utils.error("No encontrado tras " + resultado.getComparaciones() + " comparación(es).");
    } else {
      Utils.exito("Encontrado en " + resultado.getComparaciones() + " comparación(es): " + resultado.getProducto());
    }
  }

  private static void compararArboles() {
    Utils.titulo("ABB DEGENERADO");
    Utils.info("Insertar SKU ordenados produce una cadena: búsqueda O(n).");
    sistema.ordenarCatalogo(Slotify.OrdenCatalogo.SKU);
    sistema.cargarArbolCatalogo();
    sistema.mostrarArbolCatalogo();
    sistema.mostrarResumenArbol();
    Utils.titulo("ABB BALANCEADO");
    Utils.info("Insertar medianas primero reduce la altura: búsqueda O(log n).");
    sistema.cargarArbolCatalogoBalanceado();
    sistema.mostrarArbolCatalogo();
    sistema.mostrarResumenArbol();
    Utils.info("El índice queda balanceado; las próximas altas y bajas no hacen rotaciones AVL.");
  }

  private static void atenderPedido() {
    Utils.titulo("ATENDER SIGUIENTE PEDIDO");
    Pedido atendido = sistema.atenderSiguientePedido();
    if (atendido == null) {
      Utils.info("No hay pedidos que atender.");
    } else {
      Utils.exito("Pedido atendido: " + atendido);
    }
    mostrarPedidos("Cola restante");
  }

  private static void mostrarRuta(String titulo) {
    System.out.println();
    System.out.println(titulo + " (" + sistema.paradasEnRuta() + " parada(s), "
        + sistema.distanciaRuta() + " celda(s) en total):");
    sistema.mostrarRuta();
  }
}
