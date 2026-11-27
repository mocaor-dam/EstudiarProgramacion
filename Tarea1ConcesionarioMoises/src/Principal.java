import exceptions.AppException;
import exceptions.MiEntradaSalidaException;
import service.GestorDeFichero;
import utils.MiEntradaSalida;

import java.util.List;

/**
 * Clase Principal encargada de la interaccion con el usuario
 */
public class Principal {
    public static void main(String[] args) {

        String rutaBBDD = "bbdd.dat";
        String rutaCsv = "BBDD Coches.csv";
        boolean activo = true;


        while (activo) {
            try {
                interfaz();
                int opcion = MiEntradaSalida.leerEnteroRango("Elige una opción (1-7): ", 1, 7);

                switch (opcion) {
                    case 1 -> {
                        //Importacion del CSV
                        GestorDeFichero.cargarDesdeCsv(rutaCsv, rutaBBDD);
                        System.out.println("Fichero Csv cargado correctamente!");
                    }
                    case 2 -> {
                        //Insertar un coche por posicion
                        int posicion = MiEntradaSalida.leerEntero("Introduce la posicion: ");
                        String matricula = MiEntradaSalida.leerLinea("Introduce la matricula: ");
                        String marca = MiEntradaSalida.leerLinea("Introduce la marca: ");
                        String modelo = MiEntradaSalida.leerLinea("Introduce el modelo: ");

                        GestorDeFichero.insertarEnPosicion(rutaBBDD, posicion, matricula, marca, modelo);

                        System.out.println("Coche insertado correctamente!");
                    }
                    case 3 -> {
                        //Ordenar por matricula
                        GestorDeFichero.ordenarPorMatricula(rutaBBDD);
                        System.out.println("El fichero ha sido ordenado por matricula correctamente.");
                    }
                    case 4 -> {
                        //Borrar coche por posicion o matricula
                        System.out.println("1. Posicion");
                        System.out.println("2. Matricula");
                        int op = MiEntradaSalida.leerEnteroRango("Elige por que opcion deseas borrar: ", 1, 2);

                        if (op == 1) {
                            int posicionABorrar = MiEntradaSalida.leerEntero("Introduce la posicion del coche que quieras borrar: ");
                            GestorDeFichero.borrarPorPosicion(rutaBBDD, posicionABorrar);
                        } else {
                            String matriculaABorrar = MiEntradaSalida.leerLinea("Introduce la matricula del coche que quieras borrar: ");
                            GestorDeFichero.borrarPorMatricula(rutaBBDD, matriculaABorrar);
                        }
                        System.out.println("Coche borrado correctamente.");
                    }
                    case 5 -> {
                        //Modificar un coche por posicion
                        int posicionAModificar = MiEntradaSalida.leerEntero("Introduce la posicion del coche a modificar: ");
                        String nuevaMarca = MiEntradaSalida.leerLinea("Introduce la nueva marca del coche: ");
                        String nuevoModelo = MiEntradaSalida.leerLinea("Introduce el nuevo modelo del coche: ");

                        GestorDeFichero.modificarRegistro(rutaBBDD, posicionAModificar, nuevaMarca, nuevoModelo);

                        System.out.println("Coche modificado correctamente.");
                    }
                    case 6 -> {
                        //Mostrar todos los coches
                        List<String[]> coches = GestorDeFichero.obtenerTodosLosRegistros(rutaBBDD);
                        if (coches.isEmpty()){
                            System.out.println("La lista de coches esta vacia");
                        }
                        for (int i = 0; i < coches.size(); i++) {
                            String[] c = coches.get(i);
                            System.out.println("Posicion : " + i + " | Matricula: " + c[0] + " | Marca: " + c[1] + " | Modelo: " + c[2]);
                        }
                    }
                    case 7 -> {
                        //Finalizacion del programa
                        activo = false;
                    }
                }
            } catch (AppException | MiEntradaSalidaException e) {
                System.out.println(e.getMessage());            }
        }

    }

    /**
     * Metodo encargado de la impresion del menu
     */
    public static void interfaz() {
        System.out.println("\n=== Bienvenido al menu de gestion del concesionario ===");
        System.out.println("1. Cargar informacion desde fichero CSV");
        System.out.println("2. Insertar un coche en una posición concreta");
        System.out.println("3. Ordenar el fichero por matrícula");
        System.out.println("4. Borrar un registro (por Matrícula o Posición)");
        System.out.println("5. Modificar el registro de una posición dada");
        System.out.println("6. Mostrar todos los registros de la BBDD");
        System.out.println("7. Salir");

    }

}

