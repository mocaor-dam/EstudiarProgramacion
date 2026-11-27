package service;

import exceptions.AppException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GestorDeFichero {
    //Constantes
    private static final int MAX_BYTE_MATRICULA = 7;
    private static final int MAX_BYTE_MARCA = 32;
    private static final int MAX_BYTE_MODELO = 32;
    private static final int TAM_REGISTRO = MAX_BYTE_MATRICULA + MAX_BYTE_MARCA + MAX_BYTE_MODELO;


    /**
     * Metodo encargado de copiar un String dentro de un array de bytes destino en una posicion
     * y un limite de bytes
     *
     * @param destino Array de bytes donde se escribira el texto
     * @param texto   El texto que se desea convertir y copiar
     * @param inicio  Es el byte exacto del array de 71 bytes en el que empieza ese campo
     * @param tamanio Numero maximo de bytes que puede ocupar el campo
     */
    private static void copiarCampo(byte[] destino, String texto, int inicio, int tamanio) {
        if (texto != null) {
            //Creamos el array usando codificacion ISO_8859_1 (ya que 1 caracter equivale a 1 byte con este formato)
            byte[] bytesTexto = texto.getBytes(StandardCharsets.ISO_8859_1);
            /*Copiamos en el array donde cada parametro es:
                bytesTexto: De dónde copio (origen).
                0: Empiezo a leer desde el primer byte del texto.
                destino: A dónde lo copio (el array de 71 bytes).
                inicio: A partir de qué posición del array de 71 bytes empiezo a pegar.
                Math.min(bytesTexto.length, tamanio): Cuántos bytes voy a copiar.
            */
            System.arraycopy(bytesTexto, 0, destino, inicio, Math.min(bytesTexto.length, tamanio));
        }
    }

    /**
     * Metodo encargado de empaquetar los datos de un coche en un unico array de bytes con 71 bytes de longitud, rellenando con espacio los huecos libres
     *
     * @param matricula Matricula del vehiculo
     * @param marca     Marca del vehiculo
     * @param modelo    Modelo del vehiculo
     * @return Un array de bytes con longitud de 71 bytes que representa el registro
     */
    public static byte[] empaquetarRegistro(String matricula, String marca, String modelo) {
        byte[] registro = new byte[TAM_REGISTRO];
        //Rellenamos el array con espacios
        Arrays.fill(registro, (byte) ' ');

        //Llamamos al metodo auxiliar copiarCampo
        copiarCampo(registro, matricula, 0, MAX_BYTE_MATRICULA);
        copiarCampo(registro, marca, MAX_BYTE_MATRICULA, MAX_BYTE_MARCA);
        copiarCampo(registro, modelo, MAX_BYTE_MATRICULA + MAX_BYTE_MARCA, MAX_BYTE_MODELO);

        return registro;
    }

    /**
     * Metodo encargado de extraer y convertir a texto limpio los campos de un registro almacenado en un array de 71 bytes
     *
     * @param registro Array de 71 bytes que representa al registro
     * @return Un array de String con los datos del coche(matricula, marca, modelo)
     */
    public static String[] desempaquetarRegistro(byte[] registro) {
        String[] registroDesEmpaquetado = new String[3];

        /*Extraccion desde el array de 71 bytes de los datos, donde cada parametro del constructor de String es:
          registro: el array
          offset : Desde donde debe empezar a leer
          MAX_BYTE_MATRICULA: longitud
          StandardCharsets.ISO_8859_1: La codificacion para que un caracter valga exactamente 1 byte
        */
        String matricula = new String(registro, 0, MAX_BYTE_MATRICULA, StandardCharsets.ISO_8859_1);
        String marca = new String(registro, MAX_BYTE_MATRICULA, MAX_BYTE_MARCA, StandardCharsets.ISO_8859_1);
        String modelo = new String(registro, MAX_BYTE_MATRICULA + MAX_BYTE_MARCA, MAX_BYTE_MODELO, StandardCharsets.ISO_8859_1);

        //Uso trim() para eliminar los espacios y guardar solamente el campo
        registroDesEmpaquetado[0] = matricula.trim();
        registroDesEmpaquetado[1] = marca.trim();
        registroDesEmpaquetado[2] = modelo.trim();

        return registroDesEmpaquetado;
    }

    /**
     * Metodo encargado de leer el fichero .dat y de devolver una lista (que guarda en cada posicion un
     * array de bytes de 71 bytes de longitud) con todos los registros
     *
     * @param rutaFichero Ruta del fichero .dat
     * @return Lista de array de bytes con cada registro
     * @throws AppException Si ocurre un error al leer el archivo
     */
    public static List<byte[]> cargarFicheroALista(String rutaFichero) throws AppException {
        List<byte[]> lista = new ArrayList<>();

        File f = new File(rutaFichero);

        if (!f.exists()) {
            return lista;
        }

        byte[] buffer = new byte[TAM_REGISTRO];

        //Usamos FileInputStream para poder leer el fichero, y dentro de un try-with-resources para que se cierre automaticamente
        try (FileInputStream fis = new FileInputStream(f)) {
            //El .read devuelve un entero con la cantidad que puede leer
            while (fis.read(buffer) == TAM_REGISTRO) {
                //Añadimos a la lista el array
                lista.add(buffer);
                //Creamos un nuevo array para que cojan diferentes datos
                buffer = new byte[TAM_REGISTRO];
            }

        } catch (IOException e) {
            throw new AppException(e.getMessage());
        }

        return lista;
    }

    /**
     * Metodo encargado de sobreescribir el fichero .dat
     *
     * @param rutaFichero Ruta del fichero .dat
     * @param lista Lista a escribir en el fichero
     * @throws AppException Si ocurre un error al escribir en el archivo
     */
    public static void guardarListaAFichero(String rutaFichero, List<byte[]> lista) throws AppException {
        //Usamos FileOutputStream para poder escribir en el fichero, y dentro de un try-with-resources para que se cierre automaticamente
        try (FileOutputStream fos = new FileOutputStream(rutaFichero)) {
            for (byte[] registro : lista) {
                fos.write(registro);
            }


        } catch (IOException e) {
            throw new AppException(e.getMessage());
        }
    }

    /**
     * Metodo encargado de buscar un vehiculo por matricula
     *
     * @param lista     Lista(de array de bytes) de coches en la que buscar
     * @param matricula Matricula del coche a buscar
     * @return devuelve la posicion del coche a buscar si lo ha encontrado, si no lo ha encontrado devuelve -1
     */
    public static int buscarPorMatricula(List<byte[]> lista, String matricula) {
        String[] datos = new String[3];

        for (int i = 0; i < lista.size(); i++) {
            //Desempaquetamos en un array de String
            datos = desempaquetarRegistro(lista.get(i));
            //Compromabos si existe la matricula
            if (datos[0].equalsIgnoreCase(matricula.trim())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Metodo encargado de cargar coches desde un fichero CSV
     *
     * @param rutaCsv  Ruta del fichero CSV
     * @param rutaBbdd Ruta del fichero .dat(que representa la base de datos)
     * @throws AppException Si ocurre un error al leer el CSV o al actualizar la base de datos
     */
    public static void cargarDesdeCsv(String rutaCsv, String rutaBbdd) throws AppException {
        //Creamos una lista con el contenido del fichero .dat
        List<byte[]> lista = cargarFicheroALista(rutaBbdd);

        //Usamos un bufferedReader para leer el fichero, y dentro de un try-with-resources para que se cierre automaticamente
        try (BufferedReader br = new BufferedReader(new FileReader(rutaCsv))) {
            //Leemos la primera linea que es la cabecera
            br.readLine();


            String linea;

            //Guardamos la linea en un String, y comprobamos que no sea nulo
            while ((linea = br.readLine()) != null) {
                //Separamos los datos de la linea con .split() con el separador , guardandolo en un array de String
                String[] partes = linea.split(",");

                if (partes.length == 3) {
                    //Obtenemos los datos del coche
                    String matricula = partes[0].trim();
                    String marca = partes[1].trim();
                    String modelo = partes[2].trim();
                    //Si al buscar por matricula devuelve -1 es que esa matricula no existe
                    if (buscarPorMatricula(lista, matricula) == -1) {
                        //Creamos un array de bytes que representa al coche
                        byte[] registro = empaquetarRegistro(matricula, marca, modelo);
                        //Lo añadimos a la lista de array de bytes
                        lista.add(registro);
                    }
                }
            }

            //Escribimos en el fichero .dat el contenido
            guardarListaAFichero(rutaBbdd, lista);
        } catch (IOException e) {
            throw new AppException(e.getMessage());
        }
    }


    /**
     * Metodo encargado de obtener todos los registros
     *
     * @param rutaBBDD Ruta del fichero .dat
     * @return Una lista de array de String, que son los coches que hay en la base de datos
     * @throws AppException Si ocurre un error al leer el fichero de datos
     */
    public static List<String[]> obtenerTodosLosRegistros(String rutaBBDD) throws AppException {
        List<byte[]> lista = cargarFicheroALista(rutaBBDD);

        List<String[]> listaString = new ArrayList<>();

        for (int i = 0; i < lista.size(); i++) {
            //Añadimos el registro con el metodo desempaquetarRegistro a la lista nueva de array de String
            listaString.add(desempaquetarRegistro(lista.get(i)));
        }
        return listaString;
    }

    /**
     * Metodo encargado de la modificacion de la marca y el modelo del coche
     *
     * @param rutaBBDD    Ruta del fichero .dat
     * @param posicion    Posicion del coche a modificar
     * @param nuevaMarca  La marca nueva
     * @param nuevoModelo El modelo nuevo
     * @throws AppException Si la posición está fuera de rango o falla el acceso al fichero
     */
    public static void modificarRegistro(String rutaBBDD, int posicion, String nuevaMarca, String nuevoModelo) throws AppException {
        List<byte[]> lista = cargarFicheroALista(rutaBBDD);

        //Comprobamos que la posicion sea valida
        if (posicion < 0 || posicion >= lista.size()) {
            throw new AppException("Posicion no valida");
        }

        //Obtenemos el coche y lo guardamos en un array de String
        String[] actual = desempaquetarRegistro(lista.get(posicion));

        //Creamos un nuevo array de bytes que representa el coche con la marca y el modelo nuevo, pero manteniendo la matricula original
        byte[] registroActualizado = empaquetarRegistro(actual[0], nuevaMarca, nuevoModelo);
        //Sobreescribimos el coche
        lista.set(posicion, registroActualizado);
        //Guardamos en el fichero .dat los cambios
        guardarListaAFichero(rutaBBDD, lista);
    }

    /**
     * Metodo encargado del borrado por posicion de un coche
     *
     * @param rutaBBDD Ruta del fichero .dat
     * @param posicion Posicion del coche a borrar
     * @throws AppException Si la posición no es válida o la matrícula no se encuentra en la base de datos
     */
    public static void borrarPorPosicion(String rutaBBDD, int posicion) throws AppException {
        List<byte[]> lista = cargarFicheroALista(rutaBBDD);

        if (posicion < 0 || posicion >= lista.size()) {
            throw new AppException("Posicion no valida");
        }

        //Usamos el metodo .remove para borrar el coche de la lista
        lista.remove(posicion);
        //Guardamos en el fichero .dat los cambios
        guardarListaAFichero(rutaBBDD, lista);
    }

    /**
     * Metodo encargado del borrado del coche buscando por matricula
     *
     * @param rutaBBDD  Ruta del fichero .dat
     * @param matricula Matricula del coche a borrar
     * @throws AppException Si la posición no es válida o la matrícula no se encuentra en la base de datos
     */
    public static void borrarPorMatricula(String rutaBBDD, String matricula) throws AppException {
        List<byte[]> lista = cargarFicheroALista(rutaBBDD);
        //Obtenemos la posicion del coche a borrar
        int posicionDelCocheABorrar = buscarPorMatricula(lista, matricula);

        //Comprobamos que la posicion del coche sea distinta de -1, ya que si es -1 significa que no existe ese coche
        if (posicionDelCocheABorrar != -1) {
            borrarPorPosicion(rutaBBDD, posicionDelCocheABorrar);
        } else {
            throw new AppException("No se ha encontrado un coche con esa matricula");
        }

    }

    /**
     * Metodo encargado de la insercion de un coche
     *
     * @param rutaBBDD Ruta del fichero .dat
     * @param posicion Posicion en la que insertar el coche
     * @param matricula Matricula del coche
     * @param marca Marca del coche
     * @param modelo Modelo del coche
     * @throws AppException Si la posición está fuera de rango y si la matricula esta vacia o ya existe
     */
    public static void insertarEnPosicion(String rutaBBDD, int posicion, String matricula, String marca, String modelo) throws AppException {
        List<byte[]> lista = cargarFicheroALista(rutaBBDD);

        //Comprobamos la posicion
        if (posicion < 0 || posicion > lista.size()) {
            throw new AppException("Posicion no valida");
        }
        if (matricula == null || matricula.trim().isEmpty()){
            throw new AppException("La matricula no puede estar vacia");
        }

        //Comprobamos si ya existe un coche con esa matricula
        if (buscarPorMatricula(lista, matricula) != -1) {
            throw new AppException("Ya existe un coche con esa matricula");
        }

        //Creamos un array de bytes que representa al coche
        byte[] nuevoRegistro = empaquetarRegistro(matricula, marca, modelo);

        //Lo añadimos a la lista
        lista.add(posicion, nuevoRegistro);

        //Guardamos en el fichero .dat los cambios
        guardarListaAFichero(rutaBBDD, lista);

    }

    /**
     * Metodo encargado de ordenar los coches por matricula
     *
     * @param rutaBBDD Ruta del fichero .dat
     * @throws AppException Si ocurre un error durante la lectura o escritura del fichero
     */
    public static void ordenarPorMatricula(String rutaBBDD) throws AppException {
        List<byte[]> lista = cargarFicheroALista(rutaBBDD);

        //Usamos .sort con una expresion lamda
        lista.sort((registro1, registro2) -> {
            //Obtenemos la matricula de ambos registros
            String mat1 = desempaquetarRegistro(registro1)[0];
            String mat2 = desempaquetarRegistro(registro2)[0];

            //Y usamos el metodo compareToIgnoreCase, para comparar las matriculas
            return mat1.compareToIgnoreCase(mat2);
        });

        //Guardamos en el fichero .dat los cambios
        guardarListaAFichero(rutaBBDD, lista);

    }
}
