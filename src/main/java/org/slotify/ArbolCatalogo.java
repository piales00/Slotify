package org.slotify;

// Arbol binario de busqueda (ABB) que indexa el catalogo por SKU.
// Regla: los SKU menores van a la izquierda y los mayores a la derecha.
public class ArbolCatalogo {

  private NodoArbol raiz;
  private int numeroNodos;

  public ArbolCatalogo() {
    this.raiz = null;
    this.numeroNodos = 0;
  }

  public boolean estaVacio() {
    return raiz == null;
  }

  public NodoArbol getRaiz() {
    return raiz;
  }

  public int getNumeroNodos() {
    return numeroNodos;
  }

  public void vaciar() {
    raiz = null;
    numeroNodos = 0;
  }

  public void cargarDesde(Catalogo catalogo) {
    vaciar();
    for (int i = 0; i < catalogo.numeroActualProductos; i++) {
      insertar(catalogo.getProducto(i));
    }
  }

  // Inserta primero la mediana de los SKU ordenados y luego cada mitad: el arbol queda balanceado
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

  private int comparar(String a, String b) {
    return a.compareToIgnoreCase(b);
  }

  // --- INSERTAR -----------------------------------------------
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

  // --- BUSCAR -------------------------------------------------
  // En cada nodo se descarta un subarbol completo, por eso cuesta como mucho "altura" comparaciones.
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

  // Camino desde la raiz hasta el SKU (ej: SKU-006 -> SKU-009 -> SKU-007)
  public String camino(String sku) {
    StringBuilder sb = new StringBuilder();
    NodoArbol actual = raiz;
    while (actual != null) {
      if (sb.length() > 0) {
        sb.append(" -> ");
      }
      sb.append(actual.getDato().getSKU());
      int c = comparar(sku, actual.getDato().getSKU());
      if (c == 0) {
        return sb.toString();
      }
      actual = c < 0 ? actual.getIzquierdo() : actual.getDerecho();
    }
    return sb.append(" -> null").toString();
  }

  // --- ELIMINAR -----------------------------------------------
  // 3 casos: hoja (se quita), un hijo (el hijo sube) o dos hijos (se reemplaza por el sucesor).
  public Producto eliminar(String sku) {
    Producto encontrado = buscar(sku).getProducto();
    if (encontrado == null) {
      return null;
    }
    raiz = eliminar(raiz, sku);
    numeroNodos--;
    return encontrado;
  }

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

  private NodoArbol minimo(NodoArbol nodo) {
    while (nodo.getIzquierdo() != null) {
      nodo = nodo.getIzquierdo();
    }
    return nodo;
  }

  private NodoArbol maximo(NodoArbol nodo) {
    while (nodo.getDerecho() != null) {
      nodo = nodo.getDerecho();
    }
    return nodo;
  }

  public Producto menor() {
    return raiz == null ? null : minimo(raiz).getDato();
  }

  public Producto mayor() {
    return raiz == null ? null : maximo(raiz).getDato();
  }

  // --- RECORRIDOS ---------------------------------------------
  // Preorden: raiz -> izquierdo -> derecho
  public String preorden() {
    StringBuilder sb = new StringBuilder();
    preorden(raiz, sb);
    return sb.toString().trim();
  }

  private void preorden(NodoArbol nodo, StringBuilder sb) {
    if (nodo == null) {
      return;
    }
    sb.append(nodo.getDato().getSKU()).append(" ");
    preorden(nodo.getIzquierdo(), sb);
    preorden(nodo.getDerecho(), sb);
  }

  // Inorden: izquierdo -> raiz -> derecho (en un ABB sale ordenado)
  public String inorden() {
    StringBuilder sb = new StringBuilder();
    inorden(raiz, sb);
    return sb.toString().trim();
  }

  private void inorden(NodoArbol nodo, StringBuilder sb) {
    if (nodo == null) {
      return;
    }
    inorden(nodo.getIzquierdo(), sb);
    sb.append(nodo.getDato().getSKU()).append(" ");
    inorden(nodo.getDerecho(), sb);
  }

  // Postorden: izquierdo -> derecho -> raiz
  public String postorden() {
    StringBuilder sb = new StringBuilder();
    postorden(raiz, sb);
    return sb.toString().trim();
  }

  private void postorden(NodoArbol nodo, StringBuilder sb) {
    if (nodo == null) {
      return;
    }
    postorden(nodo.getIzquierdo(), sb);
    postorden(nodo.getDerecho(), sb);
    sb.append(nodo.getDato().getSKU()).append(" ");
  }

  // Inorden mostrando la tabla completa: el catalogo ordenado por SKU sin aplicar ningun sort
  public void mostrarInordenDetallado() {
    mostrarInordenDetallado(raiz);
  }

  private void mostrarInordenDetallado(NodoArbol nodo) {
    if (nodo == null) {
      return;
    }
    mostrarInordenDetallado(nodo.getIzquierdo());
    System.out.println("  " + nodo.getDato().getSKU() + "  " + nodo.getDato().getNombre());
    mostrarInordenDetallado(nodo.getDerecho());
  }

  // --- TERMINOLOGIA -------------------------------------------
  // Altura: numero de niveles desde la raiz hasta la hoja mas profunda (arbol vacio = 0)
  public int altura() {
    return altura(raiz);
  }

  private int altura(NodoArbol nodo) {
    if (nodo == null) {
      return 0;
    }
    return 1 + Math.max(altura(nodo.getIzquierdo()), altura(nodo.getDerecho()));
  }

  public int contarNodos() {
    return contarNodos(raiz);
  }

  private int contarNodos(NodoArbol nodo) {
    if (nodo == null) {
      return 0;
    }
    return 1 + contarNodos(nodo.getIzquierdo()) + contarNodos(nodo.getDerecho());
  }

  // Hojas: nodos sin hijos
  public String hojas() {
    StringBuilder sb = new StringBuilder();
    hojas(raiz, sb);
    return sb.toString().trim();
  }

  private void hojas(NodoArbol nodo, StringBuilder sb) {
    if (nodo == null) {
      return;
    }
    if (nodo.esHoja()) {
      sb.append(nodo.getDato().getSKU()).append(" ");
    }
    hojas(nodo.getIzquierdo(), sb);
    hojas(nodo.getDerecho(), sb);
  }

  public int contarHojas() {
    return contarHojas(raiz);
  }

  private int contarHojas(NodoArbol nodo) {
    if (nodo == null) {
      return 0;
    }
    if (nodo.esHoja()) {
      return 1;
    }
    return contarHojas(nodo.getIzquierdo()) + contarHojas(nodo.getDerecho());
  }

  // Nodos internos (padres): tienen al menos un hijo
  public int contarInternos() {
    return contarNodos() - contarHojas();
  }

  // Nivel: la raiz esta en el nivel 0. Devuelve -1 si no existe.
  public int nivel(String sku) {
    NodoArbol actual = raiz;
    int nivel = 0;
    while (actual != null) {
      int c = comparar(sku, actual.getDato().getSKU());
      if (c == 0) {
        return nivel;
      }
      actual = c < 0 ? actual.getIzquierdo() : actual.getDerecho();
      nivel++;
    }
    return -1;
  }

  // Padre: el nodo desde el que se llego al SKU. null si es la raiz o no existe.
  public Producto padre(String sku) {
    NodoArbol padre = null;
    NodoArbol actual = raiz;
    while (actual != null) {
      int c = comparar(sku, actual.getDato().getSKU());
      if (c == 0) {
        return padre == null ? null : padre.getDato();
      }
      padre = actual;
      actual = c < 0 ? actual.getIzquierdo() : actual.getDerecho();
    }
    return null;
  }

  // Describe un nodo con toda la terminologia: padre, hijos, nivel, tipo y tamanio de su subarbol
  public void describirNodo(String sku) {
    NodoArbol nodo = buscarNodo(sku);
    if (nodo == null) {
      Utils.error("No existe el SKU " + sku.toUpperCase() + " en el arbol.");
      return;
    }
    Producto padre = padre(sku);
    String tipo = nodo == raiz ? "RAIZ" : nodo.esHoja() ? "HOJA" : "INTERNO (padre)";
    System.out.println("  Nodo           : " + nodo.getDato());
    System.out.println("  Tipo           : " + tipo);
    System.out.println("  Padre          : " + (padre == null ? "(ninguno)" : padre.getSKU()));
    System.out.println("  Hijo izquierdo : " + skuONull(nodo.getIzquierdo()));
    System.out.println("  Hijo derecho   : " + skuONull(nodo.getDerecho()));
    System.out.println("  Nivel          : " + nivel(sku));
    System.out.println("  Subarbol       : " + contarNodos(nodo) + " nodo(s), altura " + altura(nodo));
    System.out.println();
    mostrar(nodo, "  ", true, true);
  }

  private NodoArbol buscarNodo(String sku) {
    NodoArbol actual = raiz;
    while (actual != null) {
      int c = comparar(sku, actual.getDato().getSKU());
      if (c == 0) {
        return actual;
      }
      actual = c < 0 ? actual.getIzquierdo() : actual.getDerecho();
    }
    return null;
  }

  private String skuONull(NodoArbol nodo) {
    return nodo == null ? "null" : nodo.getDato().getSKU();
  }

  // --- TIPOS DE ARBOL -----------------------------------------
  // Lleno: todos los nodos tienen 0 o 2 hijos (nunca exactamente uno)
  public boolean esLleno() {
    return esLleno(raiz);
  }

  private boolean esLleno(NodoArbol nodo) {
    if (nodo == null) {
      return true;
    }
    boolean izq = nodo.getIzquierdo() != null;
    boolean der = nodo.getDerecho() != null;
    if (izq != der) {
      return false;
    }
    return esLleno(nodo.getIzquierdo()) && esLleno(nodo.getDerecho());
  }

  // Completo: todos los niveles llenos salvo el ultimo, que se llena de izquierda a derecha.
  // Se numeran los nodos como en un arreglo (hijos 2i+1 y 2i+2): ningun indice puede pasar de n-1.
  public boolean esCompleto() {
    return esCompleto(raiz, 0, contarNodos());
  }

  private boolean esCompleto(NodoArbol nodo, int indice, int total) {
    if (nodo == null) {
      return true;
    }
    if (indice >= total) {
      return false;
    }
    return esCompleto(nodo.getIzquierdo(), 2 * indice + 1, total)
        && esCompleto(nodo.getDerecho(), 2 * indice + 2, total);
  }

  // Balanceado (regla AVL): en cada nodo la diferencia de altura entre subarboles es <= 1
  public boolean esBalanceado() {
    return alturaSiBalanceado(raiz) != -1;
  }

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

  public int factorEquilibrioRaiz() {
    return raiz == null ? 0 : altura(raiz.getDerecho()) - altura(raiz.getIzquierdo());
  }

  // --- REPRESENTACION GRAFICA ---------------------------------
  // Dibuja el arbol de forma jerarquica (raiz arriba, izquierdo con +-, derecho con +-)
  public void mostrar() {
    if (raiz == null) {
      System.out.println("  (arbol vacio . raiz = null)");
      return;
    }
    mostrar(raiz, "  ", true, true);
  }

  private void mostrar(NodoArbol nodo, String prefijo, boolean esUltimo, boolean esRaiz) {
    mostrar(nodo, prefijo, esUltimo, esRaiz, ' ');
  }

  private void mostrar(NodoArbol nodo, String prefijo, boolean esUltimo, boolean esRaiz, char lado) {
    String rama = esRaiz ? "" : (esUltimo ? "+-" : "+-") + lado + " ";
    System.out.println(prefijo + rama + nodo.getDato().getSKU() + " " + nodo.getDato().getNombre()
        + (nodo.esHoja() ? "  (hoja)" : ""));
    String nuevoPrefijo = prefijo + (esRaiz ? "" : (esUltimo ? "    " : "|   "));
    NodoArbol izq = nodo.getIzquierdo();
    NodoArbol der = nodo.getDerecho();
    if (izq != null) {
      mostrar(izq, nuevoPrefijo, der == null, false, 'I');
    }
    if (der != null) {
      mostrar(der, nuevoPrefijo, true, false, 'D');
    }
  }

  public void mostrarResumen() {
    System.out.println("  Raiz            : " + (raiz == null ? "null" : raiz.getDato().getSKU()));
    System.out.println("  Nodos           : " + contarNodos());
    System.out.println("  Hojas           : " + contarHojas() + "  [" + hojas() + "]");
    System.out.println("  Nodos internos  : " + contarInternos());
    System.out.println("  Altura          : " + altura());
    System.out.println("  Menor / mayor   : " + (raiz == null ? "-" : menor().getSKU() + " / " + mayor().getSKU()));
    System.out.println("  Lleno?         : " + (esLleno() ? "si" : "no") + "  (cada nodo con 0 o 2 hijos)");
    System.out.println("  Completo?      : " + (esCompleto() ? "si" : "no") + "  (niveles llenos de izq. a der.)");
    System.out.println("  Balanceado?    : " + (esBalanceado() ? "si" : "no") + "  (regla AVL: |h izq - h der| <= 1)");
  }
}
