package com.example.prueba;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AgregarActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.agregar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Button boton_agregar = findViewById(R.id.boton_editar);

        boton_agregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EditText input_nombre = findViewById(R.id.input_nombre);
                EditText input_apellidos = findViewById(R.id.input_apellidos);
                EditText input_edad = findViewById(R.id.input_edad);
                
                String nombre = input_nombre.getText().toString();
                String apellido = input_apellidos.getText().toString();
                String edad = input_edad.getText().toString();

                // Validar que los campos no estén vacíos
                if (nombre.isEmpty() || apellido.isEmpty() || edad.isEmpty()) {
                    Toast.makeText(AgregarActivity.this, "Por favor complete todos los campos", 
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                // Crear el mapa de datos del estudiante
                Map<String, Object> estudiante = new HashMap<>();
                estudiante.put("nombre", nombre);
                estudiante.put("apellido", apellido);
                estudiante.put("edad", edad);

                // Guardar en Firestore
                db.collection("estudiantes")
                        .add(estudiante)
                        .addOnSuccessListener(documentReference -> {
                            Toast.makeText(AgregarActivity.this, "Estudiante agregado exitosamente", 
                                    Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(AgregarActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(AgregarActivity.this, "Error al agregar: " + e.getMessage(), 
                                    Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }
}