package org.slotify;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ArchivoAlmacen {

  private static final String CARPETA = "datos";
  private static final String EXTENSION = ".json";

  public record Resumen(String nombre, String archivo, int filas, int columnas, int productos, int pedidos,
      String fecha) {
  }

  public static String archivoDe(String nombre) {
    String base = Normalizer.normalize(nombre.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
    base = base.replaceAll("[^a-z0-9 ]", "").trim().replace(' ', '-');
    if (base.isEmpty()) {
      base = "almacen";
    }
    return base + EXTENSION;
  }

  public static boolean existe(String nombre) {
    return new File(CARPETA, archivoDe(nombre)).exists();
  }

  public static Resumen[] listar() {
    File carpeta = new File(CARPETA);
    File[] archivos = carpeta.listFiles((dir, nombre) -> nombre.endsWith(EXTENSION));
    if (archivos == null || archivos.length == 0) {
      return new Resumen[0];
    }

    Resumen[] resumenes = new Resumen[archivos.length];
    int encontrados = 0;
    for (File archivo : archivos) {
      Resumen resumen = leerResumen(archivo);
      if (resumen != null) {
        resumenes[encontrados] = resumen;
        encontrados++;
      }
    }

    Resumen[] validos = new Resumen[encontrados];
    for (int i = 0; i < encontrados; i++) {
      validos[i] = resumenes[i];
    }
    ordenarPorNombre(validos);
    return validos;
  }

  public static boolean guardar(String nombre, Catalogo catalogo, ListaPedidos pedidos) {
    if (!Almacen.existe()) {
      Utils.error("No hay ningún almacén abierto.");
      return false;
    }

    File carpeta = new File(CARPETA);
    if (!carpeta.exists() && !carpeta.mkdirs()) {
      Utils.error("No se pudo crear la carpeta " + CARPETA + ".");
      return false;
    }

    Almacen almacen = Almacen.getInstancia();
    try (PrintWriter salida = new PrintWriter(new File(carpeta, archivoDe(nombre)), StandardCharsets.UTF_8)) {
      salida.println("{");
      salida.println("  \"nombre\": \"" + escapar(nombre) + "\",");
      salida.println("  \"filas\": " + almacen.getFilas() + ",");
      salida.println("  \"columnas\": " + almacen.getColumnas() + ",");
      salida.println("  \"productos\": [");
      salida.println(lineasProductos(catalogo));
      salida.println("  ],");
      salida.println("  \"ubicaciones\": [");
      salida.println(lineasUbicaciones(almacen));
      salida.println("  ],");
      salida.println("  \"pedidos\": [");
      salida.println(lineasPedidos(pedidos));
      salida.println("  ]");
      salida.println("}");
    } catch (IOException e) {
      Utils.error("No se pudo guardar el almacén: " + e.getMessage());
      return false;
    }
    return true;
  }

  public static String cargar(String archivo, Catalogo catalogo, ListaPedidos pedidos) {
    File origen = new File(CARPETA, archivo);
    if (!origen.exists()) {
      Utils.error("No se encontró el archivo " + archivo + ".");
      return null;
    }

    String nombre = null;
    int filas = 0;
    int columnas = 0;

    try (BufferedReader entrada = new BufferedReader(new FileReader(origen, StandardCharsets.UTF_8))) {
      String linea = entrada.readLine();
      while (linea != null) {
        if (contiene(linea, "familia")) {
          catalogo.agregarProducto(productoDe(linea));
        } else if (contiene(linea, "fila")) {
          colocar(catalogo, linea);
        } else if (contiene(linea, "codigo")) {
          pedidos.insertarPorPrioridad(pedidoDe(linea));
        } else if (contiene(linea, "nombre")) {
          nombre = textoDe(linea, "nombre");
        } else if (contiene(linea, "filas")) {
          filas = enteroDe(linea, "filas");
        } else if (contiene(linea, "columnas")) {
          columnas = enteroDe(linea, "columnas");
          if (filas > 0 && columnas > 0) {
            Almacen.crearAlmacen(filas, columnas);
          }
        }
        linea = entrada.readLine();
      }
    } catch (IOException e) {
      Utils.error("No se pudo leer el almacén: " + e.getMessage());
      return null;
    }

    if (nombre == null || !Almacen.existe()) {
      Utils.error("El archivo " + archivo + " está incompleto.");
      return null;
    }
    return nombre;
  }

  public static boolean eliminar(String archivo) {
    File objetivo = new File(CARPETA, archivo);
    if (!objetivo.exists()) {
      Utils.error("No se encontró el archivo " + archivo + ".");
      return false;
    }
    if (!objetivo.delete()) {
      Utils.error("No se pudo eliminar " + archivo + ".");
      return false;
    }
    return true;
  }

  private static String lineasProductos(Catalogo catalogo) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < catalogo.numeroActualProductos; i++) {
      Producto p = catalogo.getProducto(i);
      if (i > 0) {
        sb.append(",\n");
      }
      sb.append("    { \"sku\": \"").append(p.getSKU())
          .append("\", \"nombre\": \"").append(escapar(p.getNombre()))
          .append("\", \"familia\": \"").append(escapar(p.getFamilia()))
          .append("\", \"volumen\": ").append(p.getVolumen())
          .append(", \"peso\": ").append(p.getPeso())
          .append(", \"rotacion\": ").append(p.getRotacion())
          .append(", \"clasificacion\": \"").append(p.getClasificacion())
          .append("\", \"herramienta\": \"").append(escapar(p.getHerramienta()))
          .append("\" }");
    }
    return sb.toString();
  }

  private static String lineasUbicaciones(Almacen almacen) {
    StringBuilder sb = new StringBuilder();
    boolean primera = true;
    for (int i = 0; i < almacen.getFilas(); i++) {
      for (int j = 0; j < almacen.getColumnas(); j++) {
        Celda celda = Almacen.getCelda(i, j);
        if (celda.getEstado() != EstadoProducto.OCUPADO || celda.getProducto() == null) {
          continue;
        }
        if (!primera) {
          sb.append(",\n");
        }
        sb.append("    { \"sku\": \"").append(celda.getProducto().getSKU())
            .append("\", \"fila\": ").append(i)
            .append(", \"columna\": ").append(j)
            .append(" }");
        primera = false;
      }
    }
    return sb.toString();
  }

  private static String lineasPedidos(ListaPedidos pedidos) {
    StringBuilder sb = new StringBuilder();
    Pedido[] arreglo = pedidos.aArreglo();
    for (int i = 0; i < arreglo.length; i++) {
      if (i > 0) {
        sb.append(",\n");
      }
      sb.append("    { \"codigo\": \"").append(arreglo[i].getCodigo())
          .append("\", \"cliente\": \"").append(escapar(arreglo[i].getCliente()))
          .append("\", \"sku\": \"").append(arreglo[i].getSKU())
          .append("\", \"cantidad\": ").append(arreglo[i].getCantidad())
          .append(", \"urgente\": ").append(arreglo[i].isUrgente())
          .append(" }");
    }
    return sb.toString();
  }

  private static Producto productoDe(String linea) {
    return new Producto(textoDe(linea, "nombre"), textoDe(linea, "sku"), textoDe(linea, "familia"),
        decimalDe(linea, "volumen"), decimalDe(linea, "peso"), enteroDe(linea, "rotacion"),
        textoDe(linea, "clasificacion"), textoDe(linea, "herramienta"));
  }

  private static Pedido pedidoDe(String linea) {
    return new Pedido(textoDe(linea, "codigo"), textoDe(linea, "cliente"), textoDe(linea, "sku"),
        enteroDe(linea, "cantidad"), crudoDe(linea, "urgente").equals("true"));
  }

  private static void colocar(Catalogo catalogo, String linea) {
    Producto producto = catalogo.buscarProductoPorSKU(textoDe(linea, "sku"));
    if (producto != null) {
      Almacen.agregarProducto(producto, enteroDe(linea, "fila"), enteroDe(linea, "columna"));
    }
  }

  private static Resumen leerResumen(File archivo) {
    String nombre = null;
    int filas = 0;
    int columnas = 0;
    int productos = 0;
    int pedidos = 0;

    try (BufferedReader entrada = new BufferedReader(new FileReader(archivo, StandardCharsets.UTF_8))) {
      String linea = entrada.readLine();
      while (linea != null) {
        if (contiene(linea, "familia")) {
          productos++;
        } else if (contiene(linea, "codigo")) {
          pedidos++;
        } else if (contiene(linea, "nombre")) {
          nombre = textoDe(linea, "nombre");
        } else if (contiene(linea, "filas")) {
          filas = enteroDe(linea, "filas");
        } else if (contiene(linea, "columnas")) {
          columnas = enteroDe(linea, "columnas");
        }
        linea = entrada.readLine();
      }
    } catch (IOException e) {
      return null;
    }

    if (nombre == null) {
      return null;
    }
    return new Resumen(nombre, archivo.getName(), filas, columnas, productos, pedidos, fechaDe(archivo));
  }

  private static String fechaDe(File archivo) {
    return Instant.ofEpochMilli(archivo.lastModified()).atZone(ZoneId.systemDefault()).toLocalDate()
        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
  }

  private static void ordenarPorNombre(Resumen[] resumenes) {
    for (int i = 1; i < resumenes.length; i++) {
      Resumen actual = resumenes[i];
      int j = i - 1;
      while (j >= 0 && resumenes[j].nombre().compareToIgnoreCase(actual.nombre()) > 0) {
        resumenes[j + 1] = resumenes[j];
        j--;
      }
      resumenes[j + 1] = actual;
    }
  }

  private static boolean contiene(String linea, String clave) {
    return linea.contains("\"" + clave + "\":");
  }

  private static String crudoDe(String linea, String clave) {
    int inicio = linea.indexOf("\"" + clave + "\":");
    if (inicio < 0) {
      return "";
    }
    int desde = inicio + clave.length() + 3;
    int hasta = desde;
    while (hasta < linea.length() && linea.charAt(hasta) != ',' && linea.charAt(hasta) != '}') {
      hasta++;
    }
    return linea.substring(desde, hasta).trim();
  }

  private static String textoDe(String linea, String clave) {
    int inicio = linea.indexOf("\"" + clave + "\":");
    if (inicio < 0) {
      return "";
    }
    int abre = linea.indexOf('"', inicio + clave.length() + 3);
    if (abre < 0) {
      return "";
    }

    StringBuilder valor = new StringBuilder();
    int i = abre + 1;
    while (i < linea.length()) {
      char c = linea.charAt(i);
      if (c == '\\' && i + 1 < linea.length()) {
        valor.append(linea.charAt(i + 1));
        i += 2;
      } else if (c == '"') {
        break;
      } else {
        valor.append(c);
        i++;
      }
    }
    return valor.toString();
  }

  private static int enteroDe(String linea, String clave) {
    try {
      return Integer.parseInt(crudoDe(linea, clave));
    } catch (NumberFormatException e) {
      return 0;
    }
  }

  private static double decimalDe(String linea, String clave) {
    try {
      return Double.parseDouble(crudoDe(linea, clave));
    } catch (NumberFormatException e) {
      return 0;
    }
  }

  private static String escapar(String texto) {
    return texto == null ? "" : texto.replace("\\", "\\\\").replace("\"", "\\\"");
  }
}
