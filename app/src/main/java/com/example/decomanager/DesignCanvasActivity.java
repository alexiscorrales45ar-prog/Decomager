package com.example.decomanager;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;
import com.example.decomanager.data.AppDatabase;
import com.example.decomanager.models.Design;
import com.example.decomanager.models.Ornament;
import com.google.android.material.chip.ChipGroup;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DesignCanvasActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 100;
    private AppDatabase db;
    private int designId;
    private float width, height, arcHeight;
    private String clientName = "N/A", clientPhone = "";
    private DesignCanvasView canvasView;
    private Spinner spinnerGauge;

    private static final Map<String, Float> GAUGE_WEIGHTS = new HashMap<>() {{
        put("1/2\"", 0.55f); put("3/4\"", 0.85f); put("1\"", 1.15f);
        put("1 1/4\"", 1.45f); put("1 1/2\"", 1.75f); put("2\"", 2.40f);
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_design_canvas);

        db = AppDatabase.getInstance(this);
        canvasView = findViewById(R.id.canvasView);
        TextView tvInfo = findViewById(R.id.tvCanvasInfo);
        ChipGroup chipGroupMaterial = findViewById(R.id.chipGroupMaterial);
        spinnerGauge = findViewById(R.id.spinnerGauge);
        Toolbar toolbar = findViewById(R.id.toolbarCanvas);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Setup Spinner
        String[] gauges = {"1/2\"", "3/4\"", "1\"", "1 1/4\"", "1 1/2\"", "2\""};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, gauges);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGauge.setAdapter(adapter);
        spinnerGauge.setSelection(2);

        // --- REFERENCIAS A BOTONES CORREGIDAS ---
        findViewById(R.id.btnUndo).setOnClickListener(v -> canvasView.undo());
        findViewById(R.id.btnRedo).setOnClickListener(v -> canvasView.redo());
        findViewById(R.id.btn3D).setOnClickListener(v -> canvasView.toggle3D());
        findViewById(R.id.btnToggleGrid).setOnClickListener(v -> canvasView.toggleGrid());
        findViewById(R.id.btnShare).setOnClickListener(v -> shareDesign()); // Corrección 1

        findViewById(R.id.btnEditClient).setOnClickListener(v -> showClientEditDialog());
        findViewById(R.id.btnMirror).setOnClickListener(v -> canvasView.mirrorSelected());
        findViewById(R.id.btnRotate).setOnClickListener(v -> canvasView.rotateSelected());
        findViewById(R.id.btnDuplicate).setOnClickListener(v -> canvasView.duplicateSelected());
        findViewById(R.id.btnDelete).setOnClickListener(v -> canvasView.deleteSelected());
        findViewById(R.id.btnAutoBars).setOnClickListener(v -> showAutoDistributeDialog());
        findViewById(R.id.btnCalculate).setOnClickListener(v -> showCostCalculatorDialog()); // Corrección 2

        setupOrnamentButtons();

        findViewById(R.id.btnPickColor).setOnClickListener(v -> showColorPicker());
        findViewById(R.id.btnPdf).setOnClickListener(v -> shareDesign());
        findViewById(R.id.btnSave).setOnClickListener(v -> saveDesign(canvasView.getOrnaments()));

        chipGroupMaterial.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chipBlack)) canvasView.setFrameStyle(DesignCanvasView.FrameStyle.BLACK_IRON);
            else if (checkedIds.contains(R.id.chipSteel)) canvasView.setFrameStyle(DesignCanvasView.FrameStyle.STAINLESS_STEEL);
            else if (checkedIds.contains(R.id.chipGold)) canvasView.setFrameStyle(DesignCanvasView.FrameStyle.RUSTIC_GOLD);
            else if (checkedIds.contains(R.id.chipWhite)) canvasView.setFrameStyle(DesignCanvasView.FrameStyle.MODERN_WHITE);
        });

        findViewById(R.id.btnBackground).setOnClickListener(v -> showBackgroundSourceDialog());

        designId = getIntent().getIntExtra("DESIGN_ID", -1);
        String designName = getIntent().getStringExtra("DESIGN_NAME");
        String designType = getIntent().getStringExtra("DESIGN_TYPE");
        width = getIntent().getFloatExtra("DESIGN_WIDTH", 2.0f);
        height = getIntent().getFloatExtra("DESIGN_HEIGHT", 1.0f);
        arcHeight = getIntent().getFloatExtra("DESIGN_ARC", 0f);

        loadInitialData();

        if (designName != null) setTitle(designName);
        tvInfo.setText(String.format(Locale.getDefault(), "%s - %.2fm x %.2fm", designType, width, height + arcHeight));
        canvasView.setDimensions(width, height, arcHeight);
        canvasView.setStructureType(designType != null ? designType : "Reja");
    }

    private void setupOrnamentButtons() {
        findViewById(R.id.btnAddBar).setOnClickListener(v -> canvasView.addOrnament(Ornament.Type.BAR));
        findViewById(R.id.btnAddScroll).setOnClickListener(v -> canvasView.addOrnament(Ornament.Type.SCROLL));
        findViewById(R.id.btnAddSpear).setOnClickListener(v -> canvasView.addOrnament(Ornament.Type.SPEAR));
        findViewById(R.id.btnAddFlower).setOnClickListener(v -> canvasView.addOrnament(Ornament.Type.FLOWER));
        findViewById(R.id.btnAddLeaf).setOnClickListener(v -> canvasView.addOrnament(Ornament.Type.LEAF));
    }

    private void shareDesign() {
        File f = createPdfFile();
        if (f == null || !f.exists()) {
            Toast.makeText(this, "Error al crear el PDF", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri uri = FileProvider.getUriForFile(this, "com.example.decomanager.fileprovider", f);
        String message = "Hola, adjunto envío el diseño y presupuesto de ornamentación: " + getTitle();

        String[] options = {"WhatsApp al Cliente", "Enviar por Correo", "Compartir con otras apps"};
        new AlertDialog.Builder(this)
                .setTitle("Exportar y Enviar")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) { // WhatsApp
                        try {
                            String cleanPhone = clientPhone.replaceAll("[^0-9]", "");
                            Intent i = new Intent(Intent.ACTION_VIEW);
                            i.setData(Uri.parse("https://api.whatsapp.com/send?phone=" + cleanPhone + "&text=" + message));
                            startActivity(i);
                        } catch (Exception e) {
                            Toast.makeText(this, "WhatsApp no instalado", Toast.LENGTH_SHORT).show();
                        }
                    } else if (which == 1) { // Correo
                        final EditText input = new EditText(this);
                        input.setHint("correo@ejemplo.com");
                        new AlertDialog.Builder(this).setTitle("Enviar a:").setView(input)
                            .setPositiveButton("Enviar", (d, w) -> {
                                Intent email = new Intent(Intent.ACTION_SEND);
                                email.setType("application/pdf");
                                email.putExtra(Intent.EXTRA_EMAIL, new String[]{input.getText().toString()});
                                email.putExtra(Intent.EXTRA_SUBJECT, "Presupuesto Ornamentación: " + getTitle());
                                email.putExtra(Intent.EXTRA_STREAM, uri);
                                email.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                startActivity(Intent.createChooser(email, "Enviar vía:"));
                            }).show();
                    } else { // Otros
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.setType("application/pdf");
                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                        intent.putExtra(Intent.EXTRA_TEXT, message);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(Intent.createChooser(intent, "Exportar diseño:"));
                    }
                }).show();
    }

    private File createPdfFile() {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        paint.setColor(Color.BLACK);
        paint.setTextSize(20);
        paint.setFakeBoldText(true);
        canvas.drawText("FICHA TÉCNICA - DISEÑO DE ORNAMENTACIÓN", 50, 50, paint);

        paint.setTextSize(12);
        paint.setFakeBoldText(false);
        String report = generateTechnicalReport(0, 0);
        int y = 80;
        for (String line : report.split("\n")) {
            canvas.drawText(line, 50, y, paint);
            y += 25;
        }

        if (canvasView.getWidth() > 0 && canvasView.getHeight() > 0) {
            Bitmap b = Bitmap.createBitmap(canvasView.getWidth(), canvasView.getHeight(), Bitmap.Config.ARGB_8888);
            canvasView.draw(new Canvas(b));
            canvas.drawBitmap(Bitmap.createScaledBitmap(b, 480, 320, true), 50, y + 20, null);
        }

        document.finishPage(page);
        File f = new File(getExternalFilesDir(null), "Diseño_Ornamentacion.pdf");
        try {
            document.writeTo(new FileOutputStream(f));
            document.close();
            return f;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String generateTechnicalReport(float priceMeter, float labor) {
        List<Ornament> ornaments = canvasView.getOrnaments();
        float frameMetros = (width + height) * 2;
        if (arcHeight > 0) frameMetros += (float)(Math.PI * width / 2);
        int countBars = 0;
        for (Ornament o : ornaments) { if (o.getType() == Ornament.Type.BAR) countBars++; }
        float totalMetros = frameMetros + (countBars * height);
        String gauge = spinnerGauge.getSelectedItem().toString();
        Float gaugeWeight = GAUGE_WEIGHTS.get(gauge);
        float weight = totalMetros * (gaugeWeight != null ? gaugeWeight : 1.15f);
        float matCost = totalMetros * priceMeter;
        return String.format(Locale.getDefault(), "Reporte: %s\nCliente: %s\nMedidas: %.2fm x %.2fm\nMaterial: %s\nPeso aprox: %.2f kg\nTOTAL: $%.2f",
                getTitle(), clientName, width, height + arcHeight, gauge, weight, matCost + labor);
    }

    private void loadInitialData() {
        if (designId != -1) {
            new Thread(() -> {
                Design d = db.designDao().getDesignById(designId);
                if (d != null) {
                    clientName = (d.getClientName() != null && !d.getClientName().isEmpty()) ? d.getClientName() : "N/A";
                    clientPhone = d.getClientPhone() != null ? d.getClientPhone() : "";
                }
                final List<Ornament> savedOrnaments = db.ornamentDao().getOrnamentsForDesign(designId);
                runOnUiThread(() -> canvasView.setOrnaments(savedOrnaments));
            }).start();
        }
    }

    private void showClientEditDialog() {
        final EditText et = new EditText(this);
        et.setHint("Nombre del Cliente");
        et.setText(clientName);
        new AlertDialog.Builder(this).setTitle("Editar Cliente").setView(et).setPositiveButton("Ok", (d, w) -> {
            clientName = et.getText().toString();
            Toast.makeText(this, "Datos actualizados", Toast.LENGTH_SHORT).show();
        }).show();
    }

    private void showColorPicker() {
        final int[] colors = {Color.BLACK, Color.parseColor("#2C3E50"), Color.parseColor("#c0392b"), Color.WHITE};
        final String[] names = {"Negro Hierro", "Azul Industrial", "Rojo Óxido", "Blanco"};
        new AlertDialog.Builder(this).setTitle("Color de Acabado").setItems(names, (dialog, which) -> canvasView.setCustomColor(colors[which])).show();
    }

    private void saveDesign(List<Ornament> ornaments) {
        if (designId != -1) {
            new Thread(() -> {
                Design d = db.designDao().getDesignById(designId);
                if (d != null) {
                    d.setClientName(clientName);
                    db.designDao().update(d);
                }
                db.ornamentDao().deleteForDesign(designId);
                for (Ornament o : ornaments) { o.setDesignId(designId); db.ornamentDao().insert(o); }
                runOnUiThread(() -> Toast.makeText(this, "¡Diseño guardado!", Toast.LENGTH_SHORT).show());
            }).start();
        }
    }

    private void showCostCalculatorDialog() {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_cost_calculator, null);
        final EditText etP = v.findViewById(R.id.etPricePerMeter);
        final EditText etL = v.findViewById(R.id.etLabor);
        new AlertDialog.Builder(this).setTitle("Simulador de Costos").setView(v).setPositiveButton("Calcular", (d, w) -> {
            float p = etP.getText().toString().isEmpty() ? 0 : Float.parseFloat(etP.getText().toString());
            float l = etL.getText().toString().isEmpty() ? 0 : Float.parseFloat(etL.getText().toString());
            new AlertDialog.Builder(this).setTitle("Presupuesto").setMessage(generateTechnicalReport(p, l)).setPositiveButton("Ok", null).show();
        }).show();
    }

    private void showAutoDistributeDialog() {
        final EditText et = new EditText(this); et.setHint("0.12 (m)"); et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        new AlertDialog.Builder(this).setTitle("Distribución Automática").setMessage("Separación entre barrotes:").setView(et).setPositiveButton("Ok", (d, w) -> {
            if (!et.getText().toString().isEmpty()) canvasView.distributeBars(Float.parseFloat(et.getText().toString()));
        }).show();
    }

    private void showBackgroundSourceDialog() {
        String[] options = {"Elegir de Galería", "Quitar Fondo"};
        new AlertDialog.Builder(this).setTitle("Imagen de Referencia").setItems(options, (dialog, which) -> {
            if (which == 0) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE);
            } else {
                canvasView.setBackground(null);
            }
        }).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && requestCode == PICK_IMAGE) {
            try {
                InputStream is = getContentResolver().openInputStream(data.getData());
                Bitmap bitmap = BitmapFactory.decodeStream(is);
                if (is != null) is.close();
                if (bitmap != null) canvasView.setBackground(new android.graphics.drawable.BitmapDrawable(getResources(), bitmap));
            } catch (Exception e) {
                Toast.makeText(this, "Error al cargar fondo", Toast.LENGTH_SHORT).show();
            }
        }
    }
}