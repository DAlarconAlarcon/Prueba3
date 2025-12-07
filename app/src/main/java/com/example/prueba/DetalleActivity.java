package com.example.prueba;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class DetalleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.detalle);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        
        String ID_ELEMENTO = getIntent().getStringExtra("ID");

        TextView detalle_id = findViewById(R.id.detalle_id);
        TextView detalle_nombre = findViewById(R.id.detalle_nombre);
        TextView detalle_apellido = findViewById(R.id.detalle_apellido);
        TextView detalle_edad = findViewById(R.id.detalle_edad);
        Button boton_volver = findViewById(R.id.boton_detalle);
        Button boton_editar = findViewById(R.id.boton_editar);
        Button boton_eliminar = findViewById(R.id.boton_eliminar);

        // Cargar datos del estudiante desde Firestore
        db.collection("estudiantes")
                .document(ID_ELEMENTO)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String nombre = documentSnapshot.getString("nombre");
                        String apellido = documentSnapshot.getString("apellido");
                        String edad = documentSnapshot.getString("edad");

                        detalle_id.setText("ID : " + ID_ELEMENTO);
                        detalle_nombre.setText("NOMBRE : " + nombre);
                        detalle_apellido.setText("APELLIDOS : " + apellido);
                        detalle_edad.setText("EDAD : " + edad);
                    } else {
                        Toast.makeText(DetalleActivity.this, "Estudiante no encontrado", 
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(DetalleActivity.this, "Error al cargar datos: " + e.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                });

        boton_volver.setOnClickListener(v -> {
            Intent intent_listar = new Intent(DetalleActivity.this, MainActivity.class);
            startActivity(intent_listar);
            finish();
        });

        boton_editar.setOnClickListener(v -> {
            Intent intent_editar = new Intent(DetalleActivity.this, EditarActivity.class);
            intent_editar.putExtra("ID", ID_ELEMENTO);
            startActivity(intent_editar);
        });

        boton_eliminar.setOnClickListener(v -> {
            // Eliminar de Firestore
            db.collection("estudiantes")
                    .document(ID_ELEMENTO)
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(DetalleActivity.this, "Estudiante eliminado exitosamente", 
                                Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(DetalleActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(DetalleActivity.this, "Error al eliminar: " + e.getMessage(), 
                                Toast.LENGTH_SHORT).show();
                    });
        });
    }
}
