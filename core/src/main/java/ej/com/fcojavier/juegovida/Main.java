package ej.com.fcojavier.juegovida;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class Main extends ApplicationAdapter {
    private static final String IMG_VIVA = "Pedro_Sanchez_in_2026.jpg";
    private static final String IMG_MUERTA = "shalom.jpg";

    private SpriteBatch batch;
    private Texture texturaViva;
    private Texture texturaMuerta;
    private BitmapFont font;
    private Viewport viewport;

    private int[][] mapa;
    private int filas = 0;
    private int columnas = 0;
    private int nGeneraciones = 0;
    private int generacionActual = 0;

    private float timer = 0f;
    private float updateInterval = 0.2f;

    // Estados de la pantalla: 0 = pedir tamaño, 1 = pedir generaciones, 2 = jugando
    private int estado = 0;
    private String textoEscrito = "";
    private String mensajeError = "";

    @Override
    public void create() {
        batch = new SpriteBatch();
        texturaViva = new Texture(IMG_VIVA);
        texturaMuerta = new Texture(IMG_MUERTA);
        font = new BitmapFont();
        font.getData().setScale(2.2f);
        font.setColor(Color.WHITE);
        viewport = new ScreenViewport();

        // Captura los números que escribas tanto en PC como en el teclado de Android
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyTyped(char character) {
                if (estado == 2) return false;

                if (character >= '0' && character <= '9') {
                    if (textoEscrito.length() < 4) {
                        textoEscrito += character;
                        mensajeError = "";
                    }
                } else if (character == '\b' && textoEscrito.length() > 0) {
                    // Tecla borrar (Backspace)
                    textoEscrito = textoEscrito.substring(0, textoEscrito.length() - 1);
                } else if (character == '\r' || character == '\n') {
                    // Tecla Enter / Intro
                    confirmarDato();
                }
                return true;
            }
        });

        // En móvil, abre el teclado en pantalla al empezar
        Gdx.input.setOnscreenKeyboardVisible(true);
    }

    private void confirmarDato() {
        if (textoEscrito.isEmpty()) return;

        int valor = Integer.parseInt(textoEscrito);
        if (valor <= 9) {
            mensajeError = "Debe ser mayor que 9";
            textoEscrito = "";
            return;
        }

        if (estado == 0) {
            filas = valor;
            columnas = valor;
            textoEscrito = "";
            mensajeError = "";
            estado = 1;
        } else if (estado == 1) {
            nGeneraciones = valor;
            textoEscrito = "";
            mensajeError = "";
            Gdx.input.setOnscreenKeyboardVisible(false);
            iniciarSimulacion();
        }
    }

    private void iniciarSimulacion() {
        generacionActual = 0;
        mapa = new int[filas][columnas];
        mapa = primeraCreacion.primeraGeneracion(mapa, filas, columnas);
        estado = 2;
    }

    @Override
    public void render() {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);

        float ancho = Gdx.graphics.getWidth();
        float alto = Gdx.graphics.getHeight();

        // Pantallas de introducción de datos (Estado 0 y 1)
        if (estado == 0 || estado == 1) {
            // Si en móvil se ocultó el teclado, tocar la pantalla lo vuelve a abrir
            if (Gdx.input.justTouched()) {
                Gdx.input.setOnscreenKeyboardVisible(true);
            }

            batch.begin();
            String pregunta = (estado == 0)
                ? "Tamano del tablero (> 9):"
                : "Numero de generaciones (> 9):";

            font.draw(batch, pregunta, ancho * 0.1f, alto * 0.65f);
            font.draw(batch, "> " + textoEscrito + "_", ancho * 0.1f, alto * 0.55f);
            font.draw(batch, "(Pulsa ENTER para confirmar)", ancho * 0.1f, alto * 0.45f);

            if (!mensajeError.isEmpty()) {
                font.setColor(Color.RED);
                font.draw(batch, mensajeError, ancho * 0.1f, alto * 0.35f);
                font.setColor(Color.WHITE);
            }
            batch.end();
            return;
        }

        // Estado 2: Simulación del Juego de la Vida
        if (generacionActual < nGeneraciones) {
            timer += Gdx.graphics.getDeltaTime();
            if (timer >= updateInterval) {
                timer = 0f;
                generacionActual++;
                mapa = siguienteCreacion.siguienteGeneracion(mapa, filas, columnas);
            }
        } else if (Gdx.input.justTouched()) {
            // Al acabar las generaciones, tocar la pantalla reinicia el proceso
            estado = 0;
            textoEscrito = "";
            Gdx.input.setOnscreenKeyboardVisible(true);
            return;
        }

        float cellWidth = ancho / columnas;
        float cellHeight = alto / filas;

        batch.begin();
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                Texture texturaActual = (mapa[i][j] == 1) ? texturaViva : texturaMuerta;
                batch.draw(
                    texturaActual,
                    j * cellWidth,
                    (filas - 1 - i) * cellHeight,
                    cellWidth - 1f,
                    cellHeight - 1f
                );
            }
        }
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
        texturaViva.dispose();
        texturaMuerta.dispose();
        font.dispose();
    }
}
