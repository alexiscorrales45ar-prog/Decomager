package com.example.decomanager;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.decomanager.adapters.GalleryAdapter;
import com.example.decomanager.data.AppDatabase;
import com.example.decomanager.models.GalleryItem;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

public class GalleryActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 200;
    private static final int TAKE_PHOTO = 201;
    private AppDatabase db;
    private RecyclerView rvGallery;
    private TextView tvEmpty;
    private GalleryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        db = AppDatabase.getInstance(this);
        rvGallery = findViewById(R.id.rvGallery);
        tvEmpty = findViewById(R.id.tvGalleryEmpty);
        Toolbar toolbar = findViewById(R.id.toolbarGallery);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        FloatingActionButton fab = findViewById(R.id.fabAddPhoto);
        fab.setOnClickListener(v -> showImageSourceDialog());

        loadGallery();
    }

    private void showImageSourceDialog() {
        String[] options = {"Cámara", "Galería"};
        new AlertDialog.Builder(this)
                .setTitle("Añadir Trabajo Realizado")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        startActivityForResult(intent, TAKE_PHOTO);
                    } else {
                        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        startActivityForResult(intent, PICK_IMAGE);
                    }
                }).show();
    }

    private void loadGallery() {
        List<GalleryItem> items = db.galleryDao().getAll();
        if (items.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvGallery.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvGallery.setVisibility(View.VISIBLE);
            adapter = new GalleryAdapter(items, item -> {
                // Borrar con toque largo
                new AlertDialog.Builder(this)
                        .setTitle("Eliminar Foto")
                        .setMessage("¿Quieres quitar esta foto del catálogo?")
                        .setPositiveButton("Sí", (d, w) -> {
                            db.galleryDao().delete(item);
                            loadGallery();
                        }).setNegativeButton("No", null).show();
            });
            rvGallery.setLayoutManager(new GridLayoutManager(this, 2));
            rvGallery.setAdapter(adapter);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == PICK_IMAGE) {
                saveToGallery(data.getData().toString());
            } else if (requestCode == TAKE_PHOTO) {
                Bitmap photo = (Bitmap) data.getExtras().get("data");
                saveBitmapToInternal(photo);
            }
        }
    }

    private void saveBitmapToInternal(Bitmap bitmap) {
        try {
            File file = new File(getFilesDir(), "job_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.close();
            saveToGallery(Uri.fromFile(file).toString());
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void saveToGallery(String path) {
        final EditText et = new EditText(this);
        et.setHint("Descripción (ej: Portón en Barrio Norte)");
        new AlertDialog.Builder(this)
                .setTitle("Detalles del Trabajo")
                .setView(et)
                .setPositiveButton("Guardar", (d, w) -> {
                    String desc = et.getText().toString();
                    db.galleryDao().insert(new GalleryItem(path, desc));
                    loadGallery();
                }).show();
    }
}