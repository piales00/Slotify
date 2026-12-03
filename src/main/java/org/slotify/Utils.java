package org.slotify;

import java.util.Scanner;

public class Utils {

  public static Producto crearNuevoProducto() {
    Producto p = new Producto();

    p.setNombre(leerTexto("Nombre del producto: ", 25));
    p.setSKU(leerSKU("SKU: "));
    p.setFamilia(leerTexto("Familia: ", 25));
    p.setVolumen(leerDecimal("Volumen (m3): ", 0.01, 100));
    p.setPeso(leerDecimal("Peso (kg): ", 0.01, 5000));
    p.setRotacion(leerEntero("Rotacion (unidades/mes): ", 0, 100000));
    p.setClasificacion(leerClasificacion());

    System.out.println("Herramienta de picking:  1) Manual   2) Montacargas   3) Grua");
    int herramienta = leerEntero("Opcion: ", 1, 3);
    String[] herramientas = { "Manual", "Montacargas", "Grua" };
    p.setHerramienta(herramientas[herramienta - 1]);

    return p;
  }

  public static boolean esPar(int valor) {

    if (valor % 2 == 0) {
      return true;
    }
    return false;
  }

  public static String leerTexto(String mensaje) {
    return leerTexto(mensaje, Integer.MAX_VALUE);
  }

  public static String leerTexto(String mensaje, int maxLongitud) {
    Scanner sc = SharedScanner.getInstancia().getScanner();
    while (true) {
      System.out.print(mensaje);
      String texto = leerLinea(sc).trim();
      if (texto.isEmpty()) {
        error("El valor no puede estar vacio.");
      } else if (texto.length() > maxLongitud) {
        error("El texto no puede superar " + maxLongitud + " caracteres.");
      } else {
        return texto;
      }
    }
  }

  public static int leerEntero(String mensaje, int min, int max) {
    while (true) {
      String texto = leerTexto(mensaje);
      try {
        int valor = Integer.parseInt(texto);
        if (valor >= min && valor <= max) {
          return valor;
        }
        error("Debe estar entre " + min + " y " + max + ".");
      } catch (NumberFormatException e) {
        error("Introduce un numero entero.");
      }
    }
  }

  public static double leerDecimal(String mensaje, double min, double max) {
    while (true) {
      String texto = leerTexto(mensaje).replace(',', '.');
      try {
        double valor = Double.parseDouble(texto);
        if (Double.isFinite(valor) && valor >= min && valor <= max) {
          return valor;
        }
        error("Debe ser un numero finito entre " + min + " y " + max + ".");
      } catch (NumberFormatException e) {
        error("Introduce un numero (ej: 2.5).");
      }
    }
  }

  public static String leerSKU(String mensaje) {
    while (true) {
      String sku = leerTexto(mensaje).toUpperCase(java.util.Locale.ROOT);
      if (sku.matches("SKU-[0-9]{3}")) {
        return sku;
      }
      error("El SKU debe tener el formato SKU- seguido de 3 digitos (ej: SKU-001).");
    }
  }

  public static void mostrarMenu(String titulo, String[] opciones, String salida) {
    titulo(titulo);
    for (int i = 0; i < opciones.length; i++) {
      System.out.printf("  %2d) %s%n", i + 1, opciones[i]);
    }
    System.out.println();
    System.out.printf("  %2d) %s%n", 0, salida);
  }

  public static String leerClasificacion() {
    while (true) {
      String texto = leerTexto("Clasificacion ABC (A/B/C): ").toUpperCase();
      if (texto.equals("A") || texto.equals("B") || texto.equals("C")) {
        return texto;
      }
      error("Solo se permite A, B o C.");
    }
  }

  public static boolean confirmar(String mensaje) {
    while (true) {
      String texto = leerTexto(mensaje + " (s/n): ").toLowerCase();
      if (texto.equals("s") || texto.equals("si") || texto.equals("s\u00ed")) {
        return true;
      }
      if (texto.equals("n") || texto.equals("no")) {
        return false;
      }
      error("Responde s o n.");
    }
  }

  public static void pausa() {
    System.out.print("\nPresiona ENTER para continuar...");
    leerLinea(SharedScanner.getInstancia().getScanner());
  }

  // EOF se comunica al main para cerrar los recursos incluso a mitad de un formulario.
  public static class FinEntrada extends RuntimeException {
  }

  private static String leerLinea(Scanner sc) {
    if (!sc.hasNextLine()) {
      throw new FinEntrada();
    }
    return sc.nextLine();
  }

  public static void titulo(String texto) {
    String linea = "=".repeat(texto.length() + 4);
    System.out.println();
    System.out.println("+" + linea + "+");
    System.out.println("|  " + texto + "  |");
    System.out.println("+" + linea + "+");
  }

  public static void exito(String texto) {
    System.out.println("[OK] " + texto);
  }

  public static void error(String texto) {
    System.out.println("[X] " + texto);
  }

  public static void info(String texto) {
    System.out.println("[i] " + texto);
  }
}
