package com.example.decomanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.decomanager.adapters.DesignAdapter;
import com.example.decomanager.data.AppDatabase;
import com.example.decomanager.models.Design;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvDesigns;
    private View tvEmptyState;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        db = AppDatabase.getInstance(this);
        rvDesigns = findViewById(R.id.rvDesigns);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        rvDesigns.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fabAddDesign = findViewById(R.id.fabAddDesign);
        fabAddDesign.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, DesignConfigActivity.class);
            startActivity(intent);
        });

        // Abrir Galería/Catálogo
        ImageButton btnOpenGallery = findViewById(R.id.btnOpenGallery);
        btnOpenGallery.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GalleryActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDesigns();
    }

    private void loadDesigns() {
        List<Design> designs = db.designDao().getAll();
        if (designs.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvDesigns.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvDesigns.setVisibility(View.VISIBLE);
            DesignAdapter adapter = new DesignAdapter(designs, new DesignAdapter.OnDesignActionListener() {
                @Override
                public void onDesignClick(Design design) {
                    Intent intent = new Intent(MainActivity.this, DesignCanvasActivity.class);
                    intent.putExtra("DESIGN_ID", design.getId());
                    intent.putExtra("DESIGN_NAME", design.getName());
                    intent.putExtra("DESIGN_TYPE", design.getType());
                    intent.putExtra("DESIGN_WIDTH", design.getWidth());
                    intent.putExtra("DESIGN_HEIGHT", design.getHeight());
                    intent.putExtra("DESIGN_ARC", design.getArcHeight());
                    startActivity(intent);
                }

                @Override
                public void onDesignDelete(Design design) {
                    showDeleteConfirmation(design);
                }
            });
            rvDesigns.setAdapter(adapter);
        }
    }

    private void showDeleteConfirmation(Design design) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Proyecto")
                .setMessage("¿Estás seguro de que quieres eliminar \"" + design.getName() + "\"?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    db.designDao().delete(design);
                    loadDesigns();
                    Toast.makeText(MainActivity.this, "Proyecto eliminado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
