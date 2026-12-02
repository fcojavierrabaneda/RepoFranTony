package ej.com.fcojavier.juegovida;

import java.util.Scanner;
/**
 * Write a description of class JuegoDeLaVida here.
 *
 * @author (Tony)
 * @version (BlueJ.V1)
 */
public class JuegoDeLaVida {
    public static void main (String[]args) throws InterruptedException {
        Scanner sc = new Scanner(System.in);
        int matriz;
        int nGeneraciones=50;
        /*do{
            System.out.println("Introduce el tamaño de la matriz del tablero");
            matriz = sc.nextInt();
            System.out.println("Introduce el número de generaciones que quieres que tenga nuestra familia de bacterias favorita");
            nGeneraciones = sc.nextInt();
        }while(matriz<=9||nGeneraciones<=9);*/
        int filas = 25;
        int columnas = 25;
        int generacion = 0;

        int mapa[][] = new int [filas][columnas];
        System.out.println("Generacion nº: " + generacion);
        mapa = primeraCreacion.primeraGeneracion(mapa,filas,columnas);
        pintarMapa.pintarTablero(mapa,filas,columnas);

        for(int i = 0; i < nGeneraciones; i++) {
            refrescarVista.refrescarPantalla();
            generacion++;
            mapa = siguienteCreacion.siguienteGeneracion(mapa,filas,columnas);
            System.out.println("Generacion nº: " + generacion);
            pintarMapa.pintarTablero(mapa,filas,columnas);
            Thread.sleep(300);
        }
    }
}
