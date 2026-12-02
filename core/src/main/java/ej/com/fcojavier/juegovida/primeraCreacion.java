package ej.com.fcojavier.juegovida;

/**
 * Write a description of class ss here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class primeraCreacion {
    public static int [][] primeraGeneracion(int mapa[][], int filas, int columnas) {
        for(int i = 0; i < filas; i++) {
            for(int j = 0; j < columnas; j++) {
                int Random = (int)(Math.random() * 100 + 1);
                if (Random > 70) {
                    mapa[i][j] = 1;
                } else {
                    mapa[i][j] = 0;
                }
            }
        }

        return mapa;
    }
}
