package org.slotify;

// Árbol general con la jerarquía física del almacén: Almacén → Pasillo → Slot (producto).
// Cada pasillo tiene un número distinto de hijos, por eso no es binario.
public class ArbolAlmacen {

  private NodoGeneral raiz;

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

  // Preorden: se imprime el padre antes que sus hijos, ideal para mostrarlo como menú
  public void mostrar() {
    mostrar(raiz, 0);
  }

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

  // Postorden: primero se cuentan las hojas de los hijos y luego se suman en el padre
  public int contarHojas() {
    return contarHojas(raiz);
  }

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

  public int contarNodos() {
    return contarNodos(raiz);
  }

  private int contarNodos(NodoGeneral nodo) {
    if (nodo == null) {
      return 0;
    }
    int total = 1;
    for (NodoGeneral h = nodo.getPrimerHijo(); h != null; h = h.getSiguienteHermano()) {
      total += contarNodos(h);
    }
    return total;
  }

  public int altura() {
    return altura(raiz);
  }

  private int altura(NodoGeneral nodo) {
    if (nodo == null) {
      return 0;
    }
    int maximo = 0;
    for (NodoGeneral h = nodo.getPrimerHijo(); h != null; h = h.getSiguienteHermano()) {
      maximo = Math.max(maximo, altura(h));
    }
    return 1 + maximo;
  }

  // Grado del árbol: el mayor número de hijos que tiene algún nodo
  public int grado() {
    return grado(raiz);
  }

  private int grado(NodoGeneral nodo) {
    if (nodo == null) {
      return 0;
    }
    int maximo = nodo.grado();
    for (NodoGeneral h = nodo.getPrimerHijo(); h != null; h = h.getSiguienteHermano()) {
      maximo = Math.max(maximo, grado(h));
    }
    return maximo;
  }

  public NodoGeneral getRaiz() {
    return raiz;
  }
}
