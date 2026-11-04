package org.slotify;

// Nodo de un árbol general: puede tener 0, 1 o muchos hijos.
// Se enlaza con dos punteros: el primer hijo y el siguiente hermano.
public class NodoGeneral {
  private String dato;
  private NodoGeneral primerHijo;
  private NodoGeneral siguienteHermano;

  public NodoGeneral(String dato) {
    this.dato = dato;
    this.primerHijo = null;
    this.siguienteHermano = null;
  }

  // Engancha un hijo al final de la lista de hijos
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

  public boolean esHoja() {
    return primerHijo == null;
  }

  // Grado: cantidad de hijos del nodo
  public int grado() {
    int grado = 0;
    for (NodoGeneral h = primerHijo; h != null; h = h.siguienteHermano) {
      grado++;
    }
    return grado;
  }

  public String getDato() {
    return dato;
  }

  public NodoGeneral getPrimerHijo() {
    return primerHijo;
  }

  public NodoGeneral getSiguienteHermano() {
    return siguienteHermano;
  }
}
