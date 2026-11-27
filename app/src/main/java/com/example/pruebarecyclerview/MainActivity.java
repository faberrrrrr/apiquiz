package com.example.pruebarecyclerview;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.pruebarecyclerview.adaptadores.UsuarioAdaptador;
import com.example.pruebarecyclerview.clases.Usuario;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;


public class MainActivity extends AppCompatActivity {

    RecyclerView rcv_usuarios;
    List<Usuario> listaUsuarios = new ArrayList<>();
    UsuarioAdaptador adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        rcv_usuarios = findViewById(R.id.rcv_usuarios);

        adaptador = new UsuarioAdaptador(listaUsuarios);
        rcv_usuarios.setLayoutManager(new LinearLayoutManager(this));
        rcv_usuarios.setAdapter(adaptador);

        cargarInformacion();
    }

    private void cargarInformacion() {
        String url = "https://dattebayo-api.onrender.com/characters?limit=20";

        StringRequest myRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("API", "RESPUESTA: " + response);
                    try {
                        recibirRespuesta(new JSONObject(response));
                    } catch (JSONException e) {
                        Log.e("API", "Error parseando: " + e.getMessage());
                        Toast.makeText(this, "Respuesta con formato inesperado", Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    Log.e("API", "ERROR: " + error);
                    Toast.makeText(this, "Error en el servidor", Toast.LENGTH_LONG).show();
                });

        myRequest.setRetryPolicy(new DefaultRetryPolicy(60000, 1, 1f));

        Volley.newRequestQueue(getApplicationContext()).add(myRequest);
    }

    private void recibirRespuesta(JSONObject jsonObject) throws JSONException {
        JSONArray lista = jsonObject.getJSONArray("characters");

        for (int i = 0; i < lista.length(); i++) {
            JSONObject p = lista.getJSONObject(i);

            String nombre = p.optString("name", "Sin nombre");
            JSONArray imgs = p.optJSONArray("images");
            String imagen = (imgs != null && imgs.length() > 0) ? imgs.getString(0) : "";
            String detalle = "ID " + p.optInt("id");

            listaUsuarios.add(new Usuario(imagen, nombre, detalle));
        }
        adaptador.notifyDataSetChanged();
    }
}