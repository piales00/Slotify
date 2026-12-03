package org.slotify;

public class Slotify {

  private static final int CAPACIDAD_CATALOGO = 50;
  private static final int CAPACIDAD_HISTORIAL = 10;

  public static final int MIN_FILAS = Almacen.MIN_FILAS;
  public static final int MAX_FILAS = Almacen.MAX_FILAS;
  public static final int MIN_COLUMNAS = Almacen.MIN_COLUMNAS;
  public static final int MAX_COLUMNAS = Almacen.MAX_COLUMNAS;

  private Catalogo catalogo;
  private final ArbolCatalogo arbolCatalogo;
  private ListaPedidos pedidos;
  private final PilaCambios historial;
  private RutaPicking ruta;
  private String nombreAlmacen;

  public Slotify() {
    this.catalogo = new Catalogo(CAPACIDAD_CATALOGO);
    this.arbolCatalogo = new ArbolCatalogo();
    this.pedidos = new ListaPedidos();
    this.historial = new PilaCambios(CAPACIDAD_HISTORIAL);
  }

  public record CambioProducto(boolean actualizado, String ubicacionSincronizada) {
    public boolean seSincronizoAlmacen() {
      return ubicacionSincronizada != null;
    }
  }

  public record BajaProducto(Producto producto, String ubicacionLiberada) {
    public boolean seEncontro() {
      return producto != null;
    }

    public boolean seLibero() {
      return ubicacionLiberada != null;
    }
  }

  public enum OrdenCatalogo {
    NOMBRE("Por nombre", "Bubble sort"),
    ROTACION("Por rotacion", "Selection sort"),
    CLASIFICACION("Por clasificacion", "Insertion sort"),
    PESO("Por peso", "Shell sort"),
    SKU("Por SKU", "Merge sort"),
    VOLUMEN("Por volumen", "Quick sort"),
    FAMILIA("Por familia", "Heap sort");

    private final String criterio;
    private final String algoritmo;

    OrdenCatalogo(String criterio, String algoritmo) {
      this.criterio = criterio;
      this.algoritmo = algoritmo;
    }

    public String getCriterio() {
      return criterio;
    }

    public String getAlgoritmo() {
      return algoritmo;
    }
  }

  public enum OrdenPedidos {
    CODIGO("Por codigo", "Insertion sort REENLAZANDO nodos", "O(n2), estable"),
    CANTIDAD("Por cantidad (desc)", "Selection sort intercambiando datos", "O(n2), no estable"),
    CLIENTE("Por cliente", "Bubble sort intercambiando datos", "O(n) si ya esta ordenada");

    private final String criterio;
    private final String algoritmo;
    private final String complejidad;

    OrdenPedidos(String criterio, String algoritmo, String complejidad) {
      this.criterio = criterio;
      this.algoritmo = algoritmo;
      this.complejidad = complejidad;
    }

    public String getCriterio() {
      return criterio;
    }

    public String getAlgoritmo() {
      return algoritmo;
    }

    public String getComplejidad() {
      return complejidad;
    }
  }

  public void crearAlmacen(int filas, int columnas) {
    Almacen.crearAlmacen(filas, columnas);
    historial.vaciar();
    ruta = null;
  }

  public void crearAlmacen(String nombre, int filas, int columnas) {
    catalogo = new Catalogo(CAPACIDAD_CATALOGO);
    pedidos = new ListaPedidos();
    arbolCatalogo.vaciar();
    nombreAlmacen = nombre;
    crearAlmacen(filas, columnas);
  }

  public String getNombreAlmacen() {
    return nombreAlmacen;
  }

  public ArchivoAlmacen.Resumen[] listarAlmacenes() {
    return ArchivoAlmacen.listar();
  }

  public boolean existeAlmacenGuardado(String nombre) {
    return ArchivoAlmacen.existe(nombre);
  }

  public boolean guardarAlmacen() {
    if (nombreAlmacen == null) {
      Utils.error("No hay ningun almacen abierto.");
      return false;
    }
    return ArchivoAlmacen.guardar(nombreAlmacen, catalogo, pedidos);
  }

  public boolean abrirAlmacen(String archivo) {
    Catalogo catalogoLeido = new Catalogo(CAPACIDAD_CATALOGO);
    ListaPedidos pedidosLeidos = new ListaPedidos();

    String nombre = ArchivoAlmacen.cargar(archivo, catalogoLeido, pedidosLeidos);
    if (nombre == null) {
      return false;
    }

    catalogo = catalogoLeido;
    pedidos = pedidosLeidos;
    nombreAlmacen = nombre;
    arbolCatalogo.cargarBalanceado(catalogo);
    historial.vaciar();
    ruta = null;
    return true;
  }

  public boolean eliminarAlmacen(String archivo) {
    return ArchivoAlmacen.eliminar(archivo);
  }

  public String archivoDe(String nombre) {
    return ArchivoAlmacen.archivoDe(nombre);
  }

  public boolean hayAlmacen() {
    return Almacen.existe();
  }

  public int getFilas() {
    return Almacen.existe() ? Almacen.getInstancia().getFilas() : 0;
  }

  public int getColumnas() {
    return Almacen.existe() ? Almacen.getInstancia().getColumnas() : 0;
  }

  public int getPasillos() {
    return Almacen.existe() ? Almacen.getInstancia().getPasillos() : 0;
  }

  public int estantesLibres() {
    return Almacen.existe() ? Almacen.estantesLibres() : 0;
  }

  public int estantesOcupados() {
    return Almacen.existe() ? Almacen.estantesOcupados() : 0;
  }

  public void mostrarAlmacen() {
    Almacen.mostrarAlmacen();
  }

  public void mostrarProductosPorPasillo() {
    Almacen.mostrarProductosPorPasillo();
  }

  public void cargarCatalogoDeEjemplo() {
    DatosIniciales.cargarProductos(catalogo);
    // Los SKU de ejemplo vienen ordenados: cargarlos tal cual dejaria el ABB degenerado
    cargarArbolCatalogoBalanceado();
  }

  public int totalProductos() {
    return catalogo.numeroActualProductos;
  }

  public void mostrarCatalogo() {
    catalogo.mostrarTabla();
  }

  public boolean existeSKU(String sku) {
    return catalogo.buscarProductoPorSKU(sku) != null;
  }

  public Producto buscarPorSKU(String sku) {
    return catalogo.buscarProductoPorSKU(sku);
  }

  public boolean registrarProducto(Producto producto) {
    if (existeSKU(producto.getSKU())) {
      Utils.error("Ya existe un producto con el SKU " + producto.getSKU() + ".");
      return false;
    }
    if (!catalogo.agregarProducto(producto)) {
      return false;
    }
    arbolCatalogo.insertar(producto);
    return true;
  }

  public ResultadoBusqueda buscarProducto(String nombre, boolean binaria) {
    return binaria
        ? catalogo.buscarProductoBinario(nombre)
        : catalogo.buscarProductoLineal(nombre);
  }

  public void ordenarCatalogo(OrdenCatalogo orden) {
    switch (orden) {
      case NOMBRE -> catalogo.ordenarProductosPorNombre();
      case ROTACION -> catalogo.ordenarProductosPorRotacion();
      case CLASIFICACION -> catalogo.ordenarProductosPorClasificacion();
      case PESO -> catalogo.ordenarProductosPorPeso();
      case SKU -> catalogo.ordenarProductosPorSKU();
      case VOLUMEN -> catalogo.ordenarProductosPorVolumen();
      case FAMILIA -> catalogo.ordenarProductosPorFamilia();
    }
  }

  public int llenarAlmacen() {
    if (!Almacen.existe()) {
      Utils.error("Primero hay que crear el almacen.");
      return 0;
    }
    int colocados = Almacen.ubicarProductos(catalogo);
    historial.vaciar();
    return colocados;
  }

  public boolean colocarProducto(Producto producto, int fila, int columna) {
    if (!Almacen.existe()) {
      Utils.error("Primero hay que crear el almacen.");
      return false;
    }
    boolean colocado = Almacen.agregarProducto(producto, fila, columna);
    if (colocado) {
      historial.push(new Cambio(TipoCambio.COLOCAR, producto, fila, columna));
    }
    return colocado;
  }

  public Producto retirarDeUbicacion(int fila, int columna) {
    if (!Almacen.existe()) {
      Utils.error("Primero hay que crear el almacen.");
      return null;
    }
    Producto retirado = Almacen.eliminarProducto(fila, columna);
    if (retirado != null) {
      historial.push(new Cambio(TipoCambio.RETIRAR, retirado, fila, columna));
    }
    return retirado;
  }

  public boolean hayCambios() {
    return !historial.estaVacia();
  }

  public int cambiosEnHistorial() {
    return historial.tamano();
  }

  public int capacidadHistorial() {
    return historial.getCapacidad();
  }

  public Cambio ultimoCambio() {
    return historial.peek();
  }

  public void mostrarHistorial() {
    historial.mostrar();
  }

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
        Utils.error(sku + " ya no esta en (" + cambio.getFila() + ", " + cambio.getColumna()
            + "), no se puede deshacer.");
        return null;
      }
      Almacen.eliminarProducto(cambio.getFila(), cambio.getColumna());
      return cambio;
    }

    Producto actual = catalogo.buscarProductoPorSKU(sku);
    if (actual == null) {
      Utils.error(sku + " ya no existe en el catalogo, no se puede volver a colocar.");
      return null;
    }
    if (ubicacion != null) {
      Utils.error(sku + " ya esta colocado en " + Almacen.describirUbicacion(ubicacion[0], ubicacion[1]) + ".");
      return null;
    }
    if (!Almacen.agregarProducto(actual, cambio.getFila(), cambio.getColumna())) {
      return null;
    }
    return cambio;
  }

  public String describirUbicacionDe(String sku) {
    int[] ubicacion = ubicacionDe(sku);
    return ubicacion == null ? null : Almacen.describirUbicacion(ubicacion[0], ubicacion[1]);
  }

  public int[] ubicacionDe(String sku) {
    return Almacen.existe() ? Almacen.buscarUbicacion(sku) : null;
  }

  public CambioProducto actualizarProducto(Producto original, Producto nuevo) {
    if (original == null || nuevo == null) {
      return new CambioProducto(false, null);
    }

    Producto choque = catalogo.buscarProductoPorSKU(nuevo.getSKU());
    if (choque != null && choque != original) {
      Utils.error("Ya existe otro producto con el SKU " + nuevo.getSKU() + ".");
      return new CambioProducto(false, null);
    }

    int[] ubicacion = ubicacionDe(original.getSKU());
    // Se reemplaza tambien con el mismo SKU para no dejar el dato anterior en el nodo.
    arbolCatalogo.eliminar(original.getSKU());
    catalogo.actualizarProducto(original, nuevo);
    arbolCatalogo.insertar(nuevo);

    if (ubicacion == null) {
      return new CambioProducto(true, null);
    }

    Almacen.eliminarProducto(ubicacion[0], ubicacion[1]);
    Almacen.agregarProducto(nuevo, ubicacion[0], ubicacion[1]);
    return new CambioProducto(true, Almacen.describirUbicacion(ubicacion[0], ubicacion[1]));
  }

  public BajaProducto eliminarProducto(String nombre) {
    return completarBaja(catalogo.eliminarProducto(nombre));
  }

  private BajaProducto completarBaja(Producto eliminado) {
    if (eliminado == null) {
      return new BajaProducto(null, null);
    }

    arbolCatalogo.eliminar(eliminado.getSKU());
    int[] ubicacion = ubicacionDe(eliminado.getSKU());
    if (ubicacion == null) {
      return new BajaProducto(eliminado, null);
    }

    String descripcion = Almacen.describirUbicacion(ubicacion[0], ubicacion[1]);
    Almacen.eliminarProducto(ubicacion[0], ubicacion[1]);
    return new BajaProducto(eliminado, descripcion);
  }


  public void cargarArbolCatalogo() {
    arbolCatalogo.cargarDesde(catalogo);
  }

  public void cargarArbolCatalogoBalanceado() {
    arbolCatalogo.cargarBalanceado(catalogo);
  }

  public ResultadoBusqueda buscarEnArbol(String sku) {
    return arbolCatalogo.buscar(sku);
  }

  public String caminoEnArbol(String sku) {
    return arbolCatalogo.camino(sku);
  }

  public String preordenCatalogo() {
    return arbolCatalogo.preorden();
  }

  public String inordenCatalogo() {
    return arbolCatalogo.inorden();
  }

  public String postordenCatalogo() {
    return arbolCatalogo.postorden();
  }

  public void mostrarArbolCatalogo() {
    arbolCatalogo.mostrar();
  }

  public void mostrarResumenArbol() {
    arbolCatalogo.mostrarResumen();
  }

  public void describirNodoCatalogo(String sku) {
    arbolCatalogo.describirNodo(sku);
  }

  // -- Datos para el reporte general --

  // Recorrido lineal del arreglo: O(n)
  public int contarProductosPorClasificacion(String clasificacion) {
    int total = 0;
    for (int i = 0; i < catalogo.numeroActualProductos; i++) {
      if (catalogo.getProducto(i).getClasificacion().equals(clasificacion)) {
        total++;
      }
    }
    return total;
  }

  // Recorrido de la lista desde la cabeza: O(n)
  public int contarPedidosUrgentes() {
    int total = 0;
    for (Pedido pedido : pedidos.aArreglo()) {
      if (pedido.isUrgente()) {
        total++;
      }
    }
    return total;
  }

  public int nodosArbol() {
    return arbolCatalogo.contarNodos();
  }

  public int alturaArbol() {
    return arbolCatalogo.altura();
  }

  public boolean arbolBalanceado() {
    return arbolCatalogo.esBalanceado();
  }

  public void cargarPedidosDeEjemplo() {
    DatosIniciales.cargarPedidos(pedidos);
  }

  public boolean sinPedidos() {
    return pedidos.estaVacia();
  }

  public int totalPedidos() {
    return pedidos.getNumeroActualPedidos();
  }

  public int contarNodos() {
    return pedidos.contarNodos();
  }

  public int totalUnidadesPedidas() {
    return pedidos.totalUnidades();
  }

  public boolean existeCodigoPedido(String codigo) {
    return pedidos.existeCodigo(codigo);
  }

  public void mostrarPedidos() {
    pedidos.mostrarTabla();
  }

  public void mostrarEnlaces() {
    pedidos.mostrarEnlaces();
  }

  public void recorrerPedidos() {
    pedidos.recorrer();
  }

  public Pedido pedidoEnPosicion(int posicion) {
    return pedidos.obtenerPorPosicion(posicion);
  }

  public Pedido registrarPedido(String codigo, String cliente, String sku, int cantidad, boolean urgente) {
    if (pedidos.existeCodigo(codigo)) {
      Utils.error("Ya existe un pedido con el codigo " + codigo + ".");
      return null;
    }

    Producto producto = catalogo.buscarProductoPorSKU(sku);
    if (producto == null) {
      Utils.error("No existe ningun producto con el SKU " + sku + " en el catalogo.");
      return null;
    }

    Pedido pedido = new Pedido(codigo, cliente, producto.getSKU(), cantidad, urgente);
    pedidos.insertarPorPrioridad(pedido);
    return pedido;
  }

  public Pedido atenderSiguientePedido() {
    return pedidos.atenderSiguiente();
  }

  public Pedido eliminarPedido(String codigo) {
    return pedidos.eliminarPorCodigo(codigo);
  }

  public ResultadoBusquedaPedido buscarPedidoPorCodigo(String codigo) {
    return pedidos.buscarPorCodigo(codigo);
  }

  public Pedido buscarPedidoPorSKU(String sku) {
    return pedidos.buscarPorSKU(sku);
  }

  public int contarPedidosDeCliente(String cliente) {
    return pedidos.contarPedidosDeCliente(cliente);
  }

  public void ordenarPedidos(OrdenPedidos orden) {
    // La demostracion ordena otros nodos para conservar el FIFO de la cola original.
    ListaPedidos vista = new ListaPedidos();
    for (Pedido pedido : pedidos.aArreglo()) {
      vista.insertarAlFinal(pedido);
    }
    switch (orden) {
      case CODIGO -> vista.ordenarPorCodigo();
      case CANTIDAD -> vista.ordenarPorCantidad();
      case CLIENTE -> vista.ordenarPorCliente();
    }
    vista.mostrarTabla();
    vista.mostrarEnlaces();
  }

  public int armarRuta() {
    if (!Almacen.existe()) {
      Utils.error("Primero hay que crear el almacen.");
      return 0;
    }

    ruta = new RutaPicking(Almacen.getEntradaFila(), Almacen.getEntradaColumna());
    int omitidos = 0;
    for (Pedido pedido : pedidos.aArreglo()) {
      int[] ubicacion = Almacen.buscarUbicacion(pedido.getSKU());
      if (ubicacion == null) {
        Utils.info(pedido.getCodigo() + ": " + pedido.getSKU() + " no esta en el almacen, queda fuera de la ruta.");
        omitidos++;
        continue;
      }
      ruta.agregarParada(new Parada(pedido.getCodigo(), pedido.getSKU(), pedido.getCantidad(),
          ubicacion[0], ubicacion[1], Almacen.pasilloDe(ubicacion[0], ubicacion[1])));
    }
    return omitidos;
  }

  public int paradasEnRuta() {
    return ruta == null ? 0 : ruta.getNumeroParadas();
  }

  public int distanciaRuta() {
    return ruta == null ? 0 : ruta.distanciaTotal();
  }

  public void ordenarRuta() {
    if (ruta != null) {
      ruta.ordenarSerpentina();
    }
  }

  public void mostrarRuta() {
    if (ruta == null) {
      System.out.println("  (todavia no se armo la ruta)");
      return;
    }
    ruta.mostrarTabla();
    System.out.println();
    ruta.mostrarEnlaces();
  }

  public void recorrerRuta() {
    if (ruta != null) {
      ruta.recorrer();
    }
  }

  public Parada recogerParada(String codigoPedido) {
    return ruta == null ? null : ruta.recogerParada(codigoPedido);
  }

  public void cerrar() {
    SharedScanner.getInstancia().closeScanner();
  }
}
