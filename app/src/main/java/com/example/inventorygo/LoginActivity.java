package com.example.inventorygo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private boolean esModoRegistro = false;

    private TextView tvTituloLogin, tvToggleModo;
    private TextInputLayout tilEmail, tilPassword, tilConfirmPassword;
    private TextInputEditText etEmail, etPassword, etConfirmPassword;
    private ProgressBar pbCargando;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        // Obtiene la instancia de Firebase Authentication para autenticar usuarios
        mAuth = FirebaseAuth.getInstance();

        // Obtiene referencias a las vistas declaradas en el xml
        tvTituloLogin = findViewById(R.id.tvTituloLogin);
        tvToggleModo = findViewById(R.id.tvToggleModo);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        pbCargando = findViewById(R.id.pbCargandoLogin);
        btnLogin = findViewById(R.id.btnLogin);

        tvToggleModo.setOnClickListener(v -> cambiarModo(!esModoRegistro));

        btnLogin.setOnClickListener(v -> procesarAutenticacion());
    }
    // Alterna la interfaz de usuario entre modo "Iniciar Sesión" y modo "Crear Cuenta"
    private void cambiarModo(boolean modoRegistro) {
        this.esModoRegistro = modoRegistro;
        // Limpia errores previos
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);

        if (esModoRegistro) {
            tvTituloLogin.setText("Crear Cuenta");
            tilConfirmPassword.setVisibility(View.VISIBLE);
            btnLogin.setText("Registrarse");
            tvToggleModo.setText("¿Ya tienes cuenta? Inicia sesión");
        } else {
            tvTituloLogin.setText("Iniciar Sesión");
            tilConfirmPassword.setVisibility(View.GONE);
            btnLogin.setText("Ingresar");
            tvToggleModo.setText("¿No tienes cuenta? Regístrate aquí");
        }
    }
    // Valida campos y ejecuta la autenticación en Firebase
    private void procesarAutenticacion() {
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
        // Lee y limpia los valores de los campos
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString().trim() : "";

        boolean esValido = true;
        // Valida correo: no vacío y formato válido
        if (email.isEmpty()) {
            tilEmail.setError("Ingresa tu correo electrónico");
            esValido = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Ingresa un correo electrónico válido");
            esValido = false;
        }
        // Valida contraseña, no vacío y mínimo 6 caracteres
        if (password.isEmpty()) {
            tilPassword.setError("Ingresa tu contraseña");
            esValido = false;
        } else if (password.length() < 6) {
            tilPassword.setError("La contraseña debe tener al menos 6 caracteres");
            esValido = false;
        }
        // Valida confirmar contraseña (en modo registro)
        if (esModoRegistro) {
            if (confirmPassword.isEmpty()) {
                tilConfirmPassword.setError("Confirma tu contraseña");
                esValido = false;
            } else if (!password.equals(confirmPassword)) {
                tilConfirmPassword.setError("Las contraseñas no coinciden");
                esValido = false;
            }
        }

        if (!esValido) return;

        setLoading(true);
        // Crea cuenta o inicia sesión según el modo
        if (esModoRegistro) {
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        setLoading(false);
                        if (task.isSuccessful()) {
                            AnalyticsHelper.logRegistro(LoginActivity.this);
                            Toast.makeText(LoginActivity.this, "Cuenta creada exitosamente", Toast.LENGTH_SHORT).show();
                            navegarAMain();
                        } else {
                            manejarErrorFirebase(task.getException());
                        }
                    });
        } else {
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        setLoading(false);
                        if (task.isSuccessful()) {
                            AnalyticsHelper.logLogin(LoginActivity.this);
                            Toast.makeText(LoginActivity.this, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show();
                            navegarAMain();
                        } else {
                            manejarErrorFirebase(task.getException());
                        }
                    });
        }
    }

    private void setLoading(boolean loading) {
        pbCargando.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
        tvToggleModo.setEnabled(!loading);
    }
    // Navega a MainActivity y cierra la actividad de login
    private void navegarAMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
    // Excepciones de Firebase en mensajes legibles para el usuario
    private void manejarErrorFirebase(Exception exception) {
        String mensajeError = "Error al autenticar con el servidor.";
        if (exception instanceof FirebaseAuthInvalidUserException || exception instanceof FirebaseAuthInvalidCredentialsException) {
            mensajeError = "Correo o contraseña incorrectos.";
        } else if (exception instanceof FirebaseAuthUserCollisionException) {
            mensajeError = "Este correo electrónico ya está registrado.";
        } else if (exception instanceof FirebaseAuthWeakPasswordException) {
            mensajeError = "La contraseña es muy débil (mínimo 6 caracteres).";
        } else if (exception != null && exception.getLocalizedMessage() != null) {
            mensajeError = exception.getLocalizedMessage();
        }
        Toast.makeText(LoginActivity.this, mensajeError, Toast.LENGTH_LONG).show();
    }
}
