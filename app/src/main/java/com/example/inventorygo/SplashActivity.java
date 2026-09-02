package com.example.inventorygo;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Ocultar la barra de título superior para que se vea a pantalla completa
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Temporizador de 2500 milisegundos (2.5 segundos)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Saltamos a la pantalla principal
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);

            // Cerramos el Splash Screen para que no se pueda regresar a él con el botón "Atrás"
            finish();
        }, 2500);
    }
}