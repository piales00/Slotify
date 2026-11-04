package org.slotify;

// Nodo del árbol binario del catálogo: guarda un producto y dos punteros,
// uno al hijo izquierdo y otro al hijo derecho. Si ambos son null, el nodo es una hoja.
public class NodoArbol {
  private Producto dato;
  private NodoArbol izquierdo;
  private NodoArbol derecho;

  public NodoArbol(Producto dato) {
    this.dato = dato;
    this.izquierdo = null;
    this.derecho = null;
  }

  public boolean esHoja() {
    return izquierdo == null && derecho == null;
  }

  // getters y setters
  public Producto getDato() {
    return dato;
  }

  public void setDato(Producto newDato) {
    this.dato = newDato;
  }

  public NodoArbol getIzquierdo() {
    return izquierdo;
  }

  public void setIzquierdo(NodoArbol newIzquierdo) {
    this.izquierdo = newIzquierdo;
  }

  public NodoArbol getDerecho() {
    return derecho;
  }

  public void setDerecho(NodoArbol newDerecho) {
    this.derecho = newDerecho;
  }
}
