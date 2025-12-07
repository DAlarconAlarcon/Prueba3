package com.example.prueba;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditarActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.editar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        
        String ID_ELEMENTO = getIntent().getStringExtra("ID");

        TextView editar_titulo = findViewById(R.id.editar_titulo);
        EditText input_nombre = findViewById(R.id.input_nombre);
        EditText input_apellidos = findViewById(R.id.input_apellidos);
        EditText input_edad = findViewById(R.id.input_edad);

        editar_titulo.setText("Editar Estudiante");

        // Cargar datos del estudiante desde Firestore
        db.collection("estudiantes")
                .document(ID_ELEMENTO)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        input_nombre.setText(documentSnapshot.getString("nombre"));
                        input_apellidos.setText(documentSnapshot.getString("apellido"));
                        input_edad.setText(documentSnapshot.getString("edad"));
                    } else {
                        Toast.makeText(EditarActivity.this, "Estudiante no encontrado", 
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(EditarActivity.this, "Error al cargar datos: " + e.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                });

        Button boton_editar = findViewById(R.id.boton_editar);
        boton_editar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nombre = input_nombre.getText().toString();
                String apellido = input_apellidos.getText().toString();
                String edad = input_edad.getText().toString();

                // Validar que los campos no estén vacíos
                if (nombre.isEmpty() || apellido.isEmpty() || edad.isEmpty()) {
                    Toast.makeText(EditarActivity.this, "Por favor complete todos los campos", 
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                // Crear el mapa de datos actualizados
                Map<String, Object> estudiante = new HashMap<>();
                estudiante.put("nombre", nombre);
                estudiante.put("apellido", apellido);
                estudiante.put("edad", edad);

                // Actualizar en Firestore
                db.collection("estudiantes")
                        .document(ID_ELEMENTO)
                        .update(estudiante)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(EditarActivity.this, "Estudiante actualizado exitosamente", 
                                    Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(EditarActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(EditarActivity.this, "Error al actualizar: " + e.getMessage(), 
                                    Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }
}
