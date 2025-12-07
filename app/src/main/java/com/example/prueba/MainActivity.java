package com.example.prueba;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ArrayList<Estudiante> lista_estudiantes = new ArrayList<>();
    private ArrayList<String> arreglo = new ArrayList<>();
    private ArrayAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        adapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, arreglo);
        ListView listViewDatos = findViewById(R.id.lista_estudiantes);
        listViewDatos.setAdapter(adapter);

        // Cargar estudiantes desde Firestore
        db.collection("estudiantes")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    lista_estudiantes.clear();
                    arreglo.clear();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Estudiante obj = new Estudiante();
                        obj.ID = document.getId();
                        obj.NOMBRE = document.getString("nombre");
                        obj.APELLIDOS = document.getString("apellido");
                        obj.EDAD = document.getString("edad");
                        
                        lista_estudiantes.add(obj);
                        arreglo.add("# " + obj.NOMBRE + " " + obj.APELLIDOS);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Error al cargar estudiantes: " + e.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                });

        Button boton_editar = findViewById(R.id.boton_editar);
        boton_editar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AgregarActivity.class);
                startActivity(intent);
            }
        });

        listViewDatos.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Estudiante objeto_actual = lista_estudiantes.get(position);
                Intent intent_detalle = new Intent(MainActivity.this, DetalleActivity.class);
                intent_detalle.putExtra("ID", objeto_actual.ID);
                startActivity(intent_detalle);
            }
        });
    }
}
