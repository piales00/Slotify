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

        #######+##+      ######+ ########+##+#######+##+   ##+
        ##+====+##|     ##+===##++==##+==+##|##+====++##+ ##++
        #######+##|     ##|   ##|   ##|   ##|#####+   +####++
        +====##|##|     ##|   ##|   ##|   ##|##+==+    +##++
        #######|#######++######++   ##|   ##|##|        ##|
        +======++======+ +=====+    +=+   +=++=+        +=+
                  Gestion inteligente de almacenes
        """);
  }

  private static void iniciar() {
    mostrarBanner();
    System.out.println("Todo lo que veras pasa por una sola clase: Slotify.");
    System.out.println("El main solo pregunta y muestra; la fachada coordina catalogo, almacen y pedidos.");
    System.out.println();

    boolean salir = false;
    while (!salir) {
      Utils.mostrarMenu("MENU PRINCIPAL", new String[] {
          "Ver almacenes guardados", "Crear un almacen nuevo", "Abrir un almacen guardado",
          "Eliminar un almacen guardado" }, "Salir");
      int opcion = Utils.leerEntero("Elige una opcion: ", 0, 4);
      switch (opcion) {
        case 1 -> verAlmacenes();
        case 2 -> crearAlmacenNuevo();
        case 3 -> abrirAlmacenGuardado();
        case 4 -> eliminarAlmacenGuardado();
        default -> salir = Utils.confirmar("Seguro que quieres salir?");
      }
    }

    Utils.exito("Hasta luego! Gracias por usar Slotify.");
  }

  private static void verAlmacenes() {
    Utils.titulo("ALMACENES GUARDADOS");
    ArchivoAlmacen.Resumen[] almacenes = sistema.listarAlmacenes();
    if (almacenes.length == 0) {
      Utils.info("Todavia no hay almacenes guardados. Crea uno con la opcion 2.");
      Utils.pausa();
      return;
    }
    mostrarTablaAlmacenes(almacenes);
    Utils.pausa();
  }

  private static void mostrarTablaAlmacenes(ArchivoAlmacen.Resumen[] almacenes) {
    String formato = "  %-3s %-22s %-10s %10s %8s %12s%n";
    String cabecera = String.format(formato, "#", "Nombre", "Medidas", "Productos", "Pedidos", "Ultima vez");
    System.out.print(cabecera);
    System.out.println("  " + "-".repeat(cabecera.length() - 3));

    for (int i = 0; i < almacenes.length; i++) {
      ArchivoAlmacen.Resumen resumen = almacenes[i];
      System.out.printf(formato, i + 1, recortar(resumen.nombre(), 22),
          resumen.filas() + " x " + resumen.columnas(), resumen.productos(), resumen.pedidos(), resumen.fecha());
    }
  }

  private static void crearAlmacenNuevo() {
    Utils.titulo("CREAR UN ALMACEN NUEVO");
    System.out.println("Los bordes seran paredes y el sistema reparte pasillos y estanterias automaticamente.");

    String nombre = Utils.leerTexto("Nombre del almacen: ", 22);
    if (sistema.existeAlmacenGuardado(nombre)
        && !Utils.confirmar("Ya hay un almacen guardado en " + sistema.archivoDe(nombre) + ". Lo reemplazas?")) {
      return;
    }

    int filas = Utils.leerEntero("Cuantas filas quieres (" + Slotify.MIN_FILAS + "-" + Slotify.MAX_FILAS + ")? ",
        Slotify.MIN_FILAS, Slotify.MAX_FILAS);
    int columnas = Utils.leerEntero(
        "Cuantas columnas quieres (" + Slotify.MIN_COLUMNAS + "-" + Slotify.MAX_COLUMNAS + ")? ",
        Slotify.MIN_COLUMNAS, Slotify.MAX_COLUMNAS);

    sistema.crearAlmacen(nombre, filas, columnas);

    if (Utils.confirmar("Quieres cargar los productos y pedidos de ejemplo?")) {
      sistema.cargarCatalogoDeEjemplo();
      int colocados = sistema.llenarAlmacen();
      sistema.cargarPedidosDeEjemplo();
      Utils.exito("Almacen \"" + nombre + "\" de " + filas + "x" + columnas + " creado con "
          + sistema.totalProductos() + " productos (" + colocados + " colocados) y "
          + sistema.totalPedidos() + " pedidos.");
      Utils.info("Los productos con mas rotacion se colocaron mas cerca de la entrada (^).");
    } else {
      Utils.exito("Almacen \"" + nombre + "\" de " + filas + "x" + columnas + " creado vacio.");
    }

    System.out.println();
    sistema.mostrarAlmacen();
    Utils.pausa();
    trabajarConAlmacen();
  }

  private static void abrirAlmacenGuardado() {
    Utils.titulo("ABRIR UN ALMACEN");
    ArchivoAlmacen.Resumen[] almacenes = sistema.listarAlmacenes();
    if (almacenes.length == 0) {
      Utils.info("Todavia no hay almacenes guardados. Crea uno con la opcion 2.");
      Utils.pausa();
      return;
    }

    mostrarTablaAlmacenes(almacenes);
    int elegido = Utils.leerEntero("Numero del almacen (0 para volver): ", 0, almacenes.length);
    if (elegido == 0) {
      return;
    }

    if (!sistema.abrirAlmacen(almacenes[elegido - 1].archivo())) {
      Utils.pausa();
      return;
    }

    Utils.exito("Almacen \"" + sistema.getNombreAlmacen() + "\" abierto con " + sistema.totalProductos()
        + " productos y " + sistema.totalPedidos() + " pedidos.");
    System.out.println();
    sistema.mostrarAlmacen();
    Utils.pausa();
    trabajarConAlmacen();
  }

  private static void eliminarAlmacenGuardado() {
    Utils.titulo("ELIMINAR UN ALMACEN");
    ArchivoAlmacen.Resumen[] almacenes = sistema.listarAlmacenes();
    if (almacenes.length == 0) {
      Utils.info("Todavia no hay almacenes guardados.");
      Utils.pausa();
      return;
    }

    mostrarTablaAlmacenes(almacenes);
    int elegido = Utils.leerEntero("Numero del almacen a eliminar (0 para volver): ", 0, almacenes.length);
    if (elegido == 0) {
      return;
    }

    ArchivoAlmacen.Resumen objetivo = almacenes[elegido - 1];
    if (!Utils.confirmar("Se borrara \"" + objetivo.nombre() + "\" y no se puede deshacer. Continuar?")) {
      return;
    }

    if (sistema.eliminarAlmacen(objetivo.archivo())) {
      Utils.exito("Almacen \"" + objetivo.nombre() + "\" eliminado.");
    }
    Utils.pausa();
  }

  private static void trabajarConAlmacen() {
    boolean volver = false;
    while (!volver) {
      mostrarMenu();
      int opcion = Utils.leerEntero("Elige una opcion: ", 0, 6);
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
    Utils.mostrarMenu("ALMACEN: " + sistema.getNombreAlmacen(), new String[] {
        "Almacen", "Catalogo", "Pedidos (lista y cola con prioridad)",
        "Ruta de picking", "Arbol binario (ABB)", "Reporte general" }, "Guardar y volver al menu principal");
  }

  private static String recortar(String texto, int maximo) {
    return texto.length() <= maximo ? texto : texto.substring(0, maximo - 1) + "...";
  }

  private static void reporteGeneral() {
    Utils.titulo("REPORTE GENERAL");
    int ocupados = sistema.estantesOcupados();
    int capacidad = ocupados + sistema.estantesLibres();
    int porcentaje = capacidad == 0 ? 0 : ocupados * 100 / capacidad;
    int urgentes = sistema.contarPedidosUrgentes();

    System.out.println(" ALMACEN");
    System.out.println("   Tamanio              : " + sistema.getFilas() + "x" + sistema.getColumnas()
        + "  |  " + sistema.getPasillos() + " pasillo(s)");
    System.out.println("   Estanterias         : " + ocupados + "/" + capacidad + " ocupadas (" + porcentaje + "%)");
    System.out.println("   Cambios deshacibles : " + sistema.cambiosEnHistorial() + "/" + sistema.capacidadHistorial());
    System.out.println();
    System.out.println(" CATALOGO");
    System.out.println("   Productos           : " + sistema.totalProductos());
    System.out.println("   Por clasificacion   : A = " + sistema.contarProductosPorClasificacion("A")
        + "  |  B = " + sistema.contarProductosPorClasificacion("B")
        + "  |  C = " + sistema.contarProductosPorClasificacion("C"));
    System.out.println();
    System.out.println(" PEDIDOS");
    System.out.println("   En cola             : " + sistema.totalPedidos()
        + "  (urgentes = " + urgentes + "  |  normales = " + (sistema.totalPedidos() - urgentes) + ")");
    System.out.println("   Unidades pedidas    : " + sistema.totalUnidadesPedidas());
    System.out.println();
    System.out.println(" RUTA DE PICKING");
    if (sistema.paradasEnRuta() == 0) {
      System.out.println("   Sin armar (Ruta de picking -> 1)");
    } else {
      System.out.println("   Paradas             : " + sistema.paradasEnRuta()
          + "  |  distancia " + sistema.distanciaRuta() + " celda(s)");
    }
    System.out.println();
    System.out.println(" ARBOL BINARIO (ABB)");
    System.out.println("   Nodos / altura      : " + sistema.nodosArbol() + " / " + sistema.alturaArbol()
        + "  |  " + (sistema.arbolBalanceado() ? "balanceado" : "no balanceado"));
  }

  private static void submenu(int seccion) {
    String[] titulos = { "ALMACEN", "CATALOGO", "PEDIDOS (LISTA Y COLA CON PRIORIDAD)",
        "RUTA DE PICKING", "ARBOL BINARIO (ABB)" };
    String[][] opciones = {
        { "Ver almacen", "Ver productos por pasillo", "Buscar ubicacion de un producto",
            "Colocar un producto del catalogo", "Retirar un producto de su ubicacion",
            "Deshacer ultimo cambio", "Ver pila de cambios" },
        { "Ver catalogo", "Agregar y colocar un producto nuevo", "Actualizar un producto",
            "Ordenar el catalogo", "Buscar un producto por nombre", "Eliminar un producto del catalogo" },
        { "Ver pedidos", "Registrar un pedido", "Eliminar un pedido", "Recorrer la lista",
            "Buscar un pedido", "Ordenar los pedidos", "Atender siguiente pedido (cola con prioridad)" },
        { "Armar y recorrer la ruta" },
        { "Ver arbol y resumen", "Ver preorden, inorden y postorden", "Buscar SKU mostrando el camino",
            "Ver arbol degenerado vs balanceado", "Describir un nodo" }
    };
    // Cada posicion conserva una accion existente de la fachada.
    int[][] acciones = { { 1, 2, 3, 4, 5, 6, 7 }, { 8, 9, 10, 11, 12, 13 },
        { 14, 15, 16, 17, 18, 19, 26 }, { 20 }, { 21, 22, 23, 24, 25 } };
    int indice = seccion - 1;
    while (true) {
      Utils.mostrarMenu(titulos[indice], opciones[indice], "Volver al menu principal");
      int opcion = Utils.leerEntero("Elige una opcion: ", 0, opciones[indice].length);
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
      Utils.info("El catalogo esta vacio.");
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
    Utils.titulo("ALMACEN");
    sistema.mostrarAlmacen();
  }

  private static void verProductosPorPasillo() {
    Utils.titulo("PRODUCTOS POR PASILLO");
    sistema.mostrarProductosPorPasillo();
  }

  private static void buscarUbicacion() {
    Utils.titulo("BUSCAR UBICACION EN EL ALMACEN");
    String sku = Utils.leerTexto("SKU (ej: SKU-003): ").toUpperCase(java.util.Locale.ROOT);
    String ubicacion = sistema.describirUbicacionDe(sku);
    if (ubicacion == null) {
      Utils.error("El producto " + sku.toUpperCase() + " no esta en el almacen.");
    } else {
      Utils.exito("Esta en " + ubicacion + ".");
    }
  }

  private static void colocarProductoDelCatalogo() {
    Utils.titulo("COLOCAR UN PRODUCTO DEL CATALOGO");
    if (sistema.estantesLibres() == 0) {
      Utils.error("El almacen esta lleno, no hay estanterias libres.");
      return;
    }

    String sku = Utils.leerTexto("SKU del producto a colocar (ej: SKU-001): ").toUpperCase(java.util.Locale.ROOT);
    Producto producto = sistema.buscarPorSKU(sku);
    if (producto == null) {
      Utils.error("No existe ningun producto con el SKU " + sku.toUpperCase() + ".");
      return;
    }
    if (sistema.ubicacionDe(producto.getSKU()) != null) {
      Utils.error(producto.getNombre() + " ya esta en " + sistema.describirUbicacionDe(producto.getSKU())
          + ". Retiralo primero (Almacen -> 5).");
      return;
    }

    elegirCeldaYColocar(producto);
  }

  private static void elegirCeldaYColocar(Producto producto) {
    System.out.println();
    System.out.println("Elige donde colocarlo. Solo se puede en una estanteria libre [ ].");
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
    Utils.titulo("RETIRAR UN PRODUCTO DE SU UBICACION");
    if (sistema.estantesOcupados() == 0) {
      Utils.info("No hay productos en el almacen.");
      return;
    }

    System.out.println("Elige la fila y columna de una estanteria ocupada para retirar su producto.");
    sistema.mostrarAlmacen();
    int[] celda = leerCelda();
    if (celda == null) {
      return;
    }
    Producto retirado = sistema.retirarDeUbicacion(celda[0], celda[1]);
    if (retirado == null) {
      return;
    }
    Utils.exito(retirado.getNombre() + " retirado. Sigue en el catalogo, pero ya no ocupa lugar.");
    mostrarCambioApilado();
    System.out.println();
    sistema.mostrarAlmacen();
  }

  private static int[] leerCelda() {
    int fila = Utils.leerEntero("Fila: ", Integer.MIN_VALUE, Integer.MAX_VALUE);
    if (fila < 0 || fila >= sistema.getFilas()) {
      Utils.error("Fila fuera del almacen: debe estar entre 0 y " + (sistema.getFilas() - 1) + ".");
      return null;
    }
    int columna = Utils.leerEntero("Columna: ", Integer.MIN_VALUE, Integer.MAX_VALUE);
    if (columna < 0 || columna >= sistema.getColumnas()) {
      Utils.error("Columna fuera del almacen: debe estar entre 0 y " + (sistema.getColumnas() - 1) + ".");
      return null;
    }
    return new int[] { fila, columna };
  }

  private static void mostrarCambioApilado() {
    Utils.info("Apilado para deshacer: " + sistema.ultimoCambio() + "  ("
        + sistema.cambiosEnHistorial() + "/" + sistema.capacidadHistorial() + " en la pila)");
  }

  private static void deshacer() {
    Utils.titulo("DESHACER ULTIMO CAMBIO (PILA ESTATICA)");
    System.out.println("Se saca el ultimo cambio que entro (LIFO) y se aplica la operacion contraria.");
    System.out.println();
    System.out.println("Pila antes de deshacer:");
    sistema.mostrarHistorial();
    System.out.println();

    if (!sistema.hayCambios()) {
      Utils.info("No hay cambios que deshacer. Coloca o retira un producto primero desde Almacen o Catalogo.");
      return;
    }

    Cambio deshecho = sistema.deshacer();
    if (deshecho != null) {
      Utils.exito("Deshecho: " + deshecho);
      System.out.println();
      sistema.mostrarAlmacen();
    }
    System.out.println();
    System.out.println("Pila despues de deshacer:");
    sistema.mostrarHistorial();
  }

  private static void verPilaDeCambios() {
    Utils.titulo("PILA DE CAMBIOS");
    System.out.println("Arreglo de tamanio fijo: el tope es el ultimo cambio que entro y el primero que sale.");
    System.out.println();
    sistema.mostrarHistorial();
  }

  private static void verCatalogo() {
    Utils.titulo("CATALOGO");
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
    Utils.exito(producto.getNombre() + " agregado al catalogo.");

    if (sistema.estantesLibres() == 0) {
      Utils.error("El almacen esta lleno, no se puede colocar en una estanteria.");
      return;
    }
    elegirCeldaYColocar(producto);
  }

  private static void actualizarProducto() {
    Utils.titulo("ACTUALIZAR UN PRODUCTO");
    System.out.println("Catalogo antes de actualizar:");
    sistema.mostrarCatalogo();
    System.out.println();

    String sku = Utils.leerSKU("SKU del producto a actualizar (ej: SKU-001): ");
    Producto original = sistema.buscarPorSKU(sku);
    if (original == null) {
      Utils.error("No existe ningun producto con el SKU " + sku + ".");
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
      Utils.info("Tambien se actualizo en " + cambio.ubicacionSincronizada() + ".");
    }
    Utils.exito("Producto actualizado.");

    System.out.println();
    System.out.println("Catalogo despues de actualizar:");
    sistema.mostrarCatalogo();
  }

  private static void ordenarCatalogo() {
    Utils.titulo("ORDENAR EL CATALOGO");
    System.out.println("Por que criterio quieres ordenar el catalogo?");
    Slotify.OrdenCatalogo[] criterios = Slotify.OrdenCatalogo.values();
    for (int i = 0; i < criterios.length; i++) {
      System.out.printf("  %d) %-20s (%s)%n", i + 1, criterios[i].getCriterio(), criterios[i].getAlgoritmo());
    }
    int opcion = Utils.leerEntero("Criterio: ", 1, criterios.length);

    sistema.ordenarCatalogo(criterios[opcion - 1]);
    System.out.println();
    Utils.exito("Catalogo ordenado " + criterios[opcion - 1].getCriterio().toLowerCase()
        + " . " + criterios[opcion - 1].getAlgoritmo() + ":");
    sistema.mostrarCatalogo();
  }

  private static void buscarProducto() {
    Utils.titulo("BUSCAR UN PRODUCTO POR NOMBRE");
    System.out.println("Que tipo de busqueda quieres usar?");
    System.out.println("  1) Busqueda lineal   (revisa los productos uno por uno)");
    System.out.println("  2) Busqueda binaria  (necesita el catalogo ordenado por nombre)");
    boolean binaria = Utils.leerEntero("Tipo: ", 1, 2) == 2;
    if (binaria) {
      Utils.info("Si el catalogo no esta ordenado por nombre, se ordena primero.");
    }

    String nombre = Utils.leerTexto("Que producto quieres buscar? (nombre exacto): ", 25);
    ResultadoBusqueda resultado = sistema.buscarProducto(nombre, binaria);

    if (resultado.getProducto() == null) {
      Utils.error("No encontrado tras " + resultado.getComparaciones() + " comparacion(es).");
    } else {
      Utils.exito("Encontrado en " + resultado.getComparaciones() + " comparacion(es) de "
          + sistema.totalProductos() + " productos: " + resultado.getProducto());
    }
  }

  private static void eliminarProducto() {
    Utils.titulo("ELIMINAR UN PRODUCTO DEL CATALOGO");
    sistema.mostrarCatalogo();
    System.out.println();

    Slotify.BajaProducto baja = sistema.eliminarProducto(Utils.leerTexto("Nombre del producto a eliminar: ", 25));
    if (!baja.seEncontro()) {
      Utils.error("No existe ningun producto con ese nombre.");
      return;
    }
    if (baja.seLibero()) {
      Utils.info("Tambien se retiro de " + baja.ubicacionLiberada() + ".");
    }
    Utils.exito(baja.producto().getNombre() + " eliminado del catalogo.");
  }

  private static void registrarPedido() {
    Utils.titulo("REGISTRAR UN PEDIDO");
    Utils.info("Los urgentes se atienden primero; cada prioridad conserva su orden de llegada.");

    String codigo = Utils.leerTexto("Codigo del pedido (ej: PED-010): ", 10).toUpperCase(java.util.Locale.ROOT);
    if (sistema.existeCodigoPedido(codigo)) {
      Utils.error("Ya existe un pedido con el codigo " + codigo + ".");
      return;
    }
    String cliente = Utils.leerTexto("Cliente: ", 25);
    String sku = Utils.leerSKU("SKU del producto pedido (ej: SKU-001): ");
    if (!sistema.existeSKU(sku)) {
      Utils.error("No existe ningun producto con el SKU " + sku + ".");
      return;
    }
    int cantidad = Utils.leerEntero("Cantidad: ", 1, 10000);
    boolean urgente = Utils.confirmar("Es urgente?");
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
    System.out.println("El nodo anterior pasara a apuntar al siguiente.");
    String codigo = Utils.leerTexto("Codigo del pedido a eliminar: ", 10);
    Pedido eliminado = sistema.eliminarPedido(codigo);
    if (eliminado == null) {
      Utils.error("No existe ningun pedido con el codigo " + codigo.toUpperCase() + ".");
      return;
    }
    Utils.exito("Pedido eliminado: " + eliminado);
    mostrarPedidos("Lista tras eliminar");
  }

  private static void recorrerPedidos() {
    Utils.titulo("RECORRIDO DE LA LISTA");
    System.out.println("No hay indices: se empieza en la cabeza y se siguen los enlaces uno a uno.");
    System.out.println();
    sistema.recorrerPedidos();

    System.out.println();
    Utils.info("Nodos contados siguiendo enlaces: " + sistema.contarNodos()
        + "  (el contador dice " + sistema.totalPedidos() + ")");
    Utils.info("Unidades pedidas en total: " + sistema.totalUnidadesPedidas());

    if (!sistema.sinPedidos()) {
      int posicion = Utils.leerEntero("Que posicion quieres leer? (0 a "
          + (sistema.totalPedidos() - 1) + "): ", 0, sistema.totalPedidos() - 1);
      Utils.exito("nodo[" + posicion + "] = " + sistema.pedidoEnPosicion(posicion));
      Utils.info("Costo " + (posicion + 1) + " salto(s). En un arreglo habria sido un acceso directo.");
    }
  }

  private static void buscarPedido() {
    Utils.titulo("BUSQUEDA EN LA LISTA");
    System.out.println("Solo puede ser lineal: para llegar al nodo del medio ya habria que");
    System.out.println("recorrer media lista, asi que la busqueda binaria no aporta nada aqui.");
    System.out.println();
    System.out.println("  1) Por codigo");
    System.out.println("  2) Por SKU");

    if (Utils.leerEntero("Buscar: ", 1, 2) == 1) {
      String codigo = Utils.leerTexto("Codigo del pedido a buscar (ej: PED-002): ", 10);
      ResultadoBusquedaPedido resultado = sistema.buscarPedidoPorCodigo(codigo);

      if (resultado.getPedido() == null) {
        Utils.error("No existe ningun pedido con ese codigo.");
        Utils.info("Se recorrio la lista entera: " + resultado.getComparaciones() + " comparacion(es).");
      } else {
        Utils.exito("Encontrado: " + resultado.getPedido());
        Utils.info("Estaba en la posicion " + resultado.getPosicion()
            + " y costo " + resultado.getComparaciones() + " comparacion(es).");
      }
      return;
    }

    String sku = Utils.leerTexto("SKU para buscar el primer pedido que lo pide (ej: SKU-001): ")
        .toUpperCase(java.util.Locale.ROOT);
    Pedido porSKU = sistema.buscarPedidoPorSKU(sku);
    if (porSKU == null) {
      Utils.error("Ningun pedido de la lista incluye ese SKU.");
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
      System.out.printf("  %d) %-14s . %-38s . %s%n", i + 1,
          criterios[i].getCriterio(), criterios[i].getAlgoritmo(), criterios[i].getComplejidad());
    }
    int opcion = Utils.leerEntero("Elige un ordenamiento (1-" + criterios.length + "): ", 1, criterios.length);

    Slotify.OrdenPedidos orden = criterios[opcion - 1];
    Utils.exito("Vista ordenada " + orden.getCriterio().toLowerCase() + " . " + orden.getAlgoritmo() + ".");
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
    System.out.println("El operario sale del dock (^), pasa por la ubicacion de cada pedido y vuelve al");
    System.out.println("dock. Por eso la ruta es una lista circular: la ultima parada apunta al dock.");
    System.out.println();

    int omitidos = sistema.armarRuta();
    if (omitidos > 0) {
      Utils.info(omitidos + " pedido(s) quedaron fuera porque su producto no esta en el almacen.");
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
    Utils.info("Distancia: " + distanciaInicial + " -> " + sistema.distanciaRuta() + " celda(s).");
    System.out.println();
    Utils.titulo("RECORRIDO DE LA RUTA");
    System.out.println("Se empieza en el dock y se siguen los enlaces hasta volver a el: no hay null.");
    System.out.println();
    sistema.recorrerRuta();

    System.out.println();
    System.out.println("Al recoger un pedido su parada sale de la ruta: la anterior pasa a apuntar a la siguiente.");
    while (sistema.paradasEnRuta() > 0 && Utils.confirmar("Quieres recoger una parada?")) {
      String codigo = Utils.leerTexto("Codigo del pedido recogido (ej: PED-002): ", 10);
      Parada recogida = sistema.recogerParada(codigo);
      if (recogida == null) {
        Utils.error("Ese pedido no esta en la ruta.");
        return;
      } else {
        Utils.exito("Recogido: " + recogida);
        mostrarRuta("Ruta restante");
      }
    }
  }

  private static void verArbol() {
    Utils.titulo("ARBOL BINARIO (ABB) DEL CATALOGO");
    sistema.mostrarArbolCatalogo();
    sistema.mostrarResumenArbol();
  }

  private static void recorridosArbol() {
    Utils.titulo("RECORRIDOS DEL ABB");
    Utils.info("Preorden (raiz -> izq -> der): " + sistema.preordenCatalogo());
    Utils.info("Inorden (izq -> raiz -> der): " + sistema.inordenCatalogo());
    Utils.info("Postorden (izq -> der -> raiz): " + sistema.postordenCatalogo());
  }

  private static void buscarEnArbol() {
    String sku = Utils.leerTexto("SKU a buscar en el arbol: ").toUpperCase(java.util.Locale.ROOT);
    ResultadoBusqueda resultado = sistema.buscarEnArbol(sku);
    Utils.info("Camino recorrido: " + sistema.caminoEnArbol(sku));
    if (resultado.getProducto() == null) {
      Utils.error("No encontrado tras " + resultado.getComparaciones() + " comparacion(es).");
    } else {
      Utils.exito("Encontrado en " + resultado.getComparaciones() + " comparacion(es): " + resultado.getProducto());
    }
  }

  private static void compararArboles() {
    Utils.titulo("ABB DEGENERADO");
    Utils.info("Insertar SKU ordenados produce una cadena: busqueda O(n).");
    sistema.ordenarCatalogo(Slotify.OrdenCatalogo.SKU);
    sistema.cargarArbolCatalogo();
    sistema.mostrarArbolCatalogo();
    sistema.mostrarResumenArbol();
    Utils.titulo("ABB BALANCEADO");
    Utils.info("Insertar medianas primero reduce la altura: busqueda O(log n).");
    sistema.cargarArbolCatalogoBalanceado();
    sistema.mostrarArbolCatalogo();
    sistema.mostrarResumenArbol();
    Utils.info("El indice queda balanceado; las proximas altas y bajas no hacen rotaciones AVL.");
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
