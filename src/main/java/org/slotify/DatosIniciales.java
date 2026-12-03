package org.slotify;

public class DatosIniciales {

  public static void cargarProductos(Catalogo catalogo) {
    catalogo.agregarProducto(new Producto("Filtro de aceite", "SKU-001", "Filtros", 0.02, 0.5, 120, "A", "Manual"));
    catalogo.agregarProducto(new Producto("Motor electrico", "SKU-002", "Motores", 0.40, 35.0, 15, "B", "Montacargas"));
    catalogo
        .agregarProducto(new Producto("Tornillos M8 (caja)", "SKU-003", "Ferreteria", 0.01, 2.0, 200, "A", "Manual"));
    catalogo.agregarProducto(new Producto("Bateria 12V", "SKU-004", "Electrico", 0.03, 18.5, 60, "B", "Manual"));
    catalogo.agregarProducto(new Producto("Neumatico", "SKU-005", "Ruedas", 0.15, 12.0, 45, "B", "Manual"));
    catalogo
        .agregarProducto(new Producto("Bomba hidraulica", "SKU-006", "Hidraulica", 0.25, 48.0, 8, "C", "Montacargas"));
    catalogo
        .agregarProducto(new Producto("Bobina de cable", "SKU-007", "Electrico", 0.10, 25.0, 30, "B", "Montacargas"));
    catalogo
        .agregarProducto(new Producto("Aceite de motor 5L", "SKU-008", "Lubricantes", 0.006, 4.5, 150, "A", "Manual"));
    catalogo.agregarProducto(new Producto("Compresor industrial", "SKU-009", "Neumatica", 1.20, 180.0, 3, "C", "Grua"));
    catalogo.agregarProducto(new Producto("Guantes de trabajo", "SKU-010", "EPP", 0.002, 0.2, 180, "A", "Manual"));
    catalogo.agregarProducto(new Producto("Rodamientos", "SKU-011", "Ferreteria", 0.004, 1.2, 90, "A", "Manual"));
    catalogo.agregarProducto(new Producto("Transformador", "SKU-012", "Electrico", 0.80, 320.0, 2, "C", "Grua"));
  }

  public static void cargarPedidos(ListaPedidos pedidos) {
    pedidos.insertarPorPrioridad(new Pedido("PED-001", "Taller Duarte", "SKU-001", 4, false));
    pedidos.insertarPorPrioridad(new Pedido("PED-002", "Industrias Vega", "SKU-003", 10, true));
    pedidos.insertarPorPrioridad(new Pedido("PED-003", "Taller Duarte", "SKU-008", 2, false));
    pedidos.insertarPorPrioridad(new Pedido("PED-004", "Montajes Lira", "SKU-010", 25, true));
    pedidos.insertarPorPrioridad(new Pedido("PED-005", "Industrias Vega", "SKU-005", 6, false));
  }
}
