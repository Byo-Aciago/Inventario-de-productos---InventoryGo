package com.example.inventorygo;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import com.google.firebase.analytics.FirebaseAnalytics;

public class AnalyticsHelper {

    private static final String TAG = "AnalyticsHelper";
    private static FirebaseAnalytics mFirebaseAnalytics;

    private static FirebaseAnalytics getInstance(Context context) {
        if (mFirebaseAnalytics == null && context != null) {
            mFirebaseAnalytics = FirebaseAnalytics.getInstance(context.getApplicationContext());
        }
        return mFirebaseAnalytics;
    }

    public static void logLogin(Context context) {
        FirebaseAnalytics analytics = getInstance(context);
        if (analytics != null) {
            Bundle bundle = new Bundle();
            bundle.putString(FirebaseAnalytics.Param.METHOD, "email_password");
            analytics.logEvent(FirebaseAnalytics.Event.LOGIN, bundle);
            Log.d(TAG, "Evento registrado: LOGIN");
        }
    }

    public static void logRegistro(Context context) {
        FirebaseAnalytics analytics = getInstance(context);
        if (analytics != null) {
            Bundle bundle = new Bundle();
            bundle.putString(FirebaseAnalytics.Param.METHOD, "email_password");
            analytics.logEvent(FirebaseAnalytics.Event.SIGN_UP, bundle);
            Log.d(TAG, "Evento registrado: SIGN_UP");
        }
    }

    public static void logProductoCreado(Context context, String nombre, boolean tieneFoto, boolean tieneQr) {
        FirebaseAnalytics analytics = getInstance(context);
        if (analytics != null) {
            Bundle bundle = new Bundle();
            bundle.putString("nombre_producto", nombre != null ? nombre : "");
            bundle.putBoolean("tiene_foto", tieneFoto);
            bundle.putBoolean("tiene_qr", tieneQr);
            analytics.logEvent("producto_creado", bundle);
            Log.d(TAG, "Evento registrado: producto_creado (" + nombre + ")");
        }
    }

    public static void logProductoEditado(Context context, int id, String nombre) {
        FirebaseAnalytics analytics = getInstance(context);
        if (analytics != null) {
            Bundle bundle = new Bundle();
            bundle.putInt("producto_id", id);
            bundle.putString("nombre_producto", nombre != null ? nombre : "");
            analytics.logEvent("producto_editado", bundle);
            Log.d(TAG, "Evento registrado: producto_editado (ID " + id + ")");
        }
    }

    public static void logQrGenerado(Context context, int id, String nombre, boolean esNuevo) {
        FirebaseAnalytics analytics = getInstance(context);
        if (analytics != null) {
            Bundle bundle = new Bundle();
            bundle.putInt("producto_id", id);
            bundle.putString("nombre_producto", nombre != null ? nombre : "");
            bundle.putBoolean("es_nuevo", esNuevo);
            analytics.logEvent("qr_generado", bundle);
            Log.d(TAG, "Evento registrado: qr_generado (" + nombre + ")");
        }
    }
}
