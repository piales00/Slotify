package org.slotify;

// Igual que ResultadoBusqueda pero para pedidos: devuelve el pedido encontrado (o null)
// junto con cuantas comparaciones costo encontrarlo, para poder medir la busqueda.
public class ResultadoBusquedaPedido {
  private Pedido pedido;
  private int comparaciones;
  private int posicion;

  public ResultadoBusquedaPedido(Pedido pedido, int comparaciones, int posicion) {
    this.pedido = pedido;
    this.comparaciones = comparaciones;
    this.posicion = posicion;
  }

  public Pedido getPedido() {
    return pedido;
  }

  public int getComparaciones() {
    return comparaciones;
  }

  // Posicion (0, 1, 2...) del nodo dentro de la lista, o -1 si no se encontro
  public int getPosicion() {
    return posicion;
  }
}
