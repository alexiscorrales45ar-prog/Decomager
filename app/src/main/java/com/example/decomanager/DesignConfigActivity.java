package com.example.decomanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.decomanager.data.AppDatabase;
import com.example.decomanager.models.Design;

public class DesignConfigActivity extends AppCompatActivity {

    private EditText etName, etWidth, etHeight, etArcHeight;
    private EditText etClientName, etClientPhone, etClientAddress;
    private Spinner spinnerType;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_design_config);

        db = AppDatabase.getInstance(this);
        
        Toolbar toolbar = findViewById(R.id.toolbarConfig);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etName = findViewById(R.id.etName);
        etWidth = findViewById(R.id.etWidth);
        etHeight = findViewById(R.id.etHeight);
        etArcHeight = findViewById(R.id.etArcHeight);
        etClientName = findViewById(R.id.etClientName);
        etClientPhone = findViewById(R.id.etClientPhone);
        etClientAddress = findViewById(R.id.etClientAddress);
        spinnerType = findViewById(R.id.spinnerType);
        Button btnCreate = findViewById(R.id.btnCreate);

        btnCreate.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String widthStr = etWidth.getText().toString();
            String heightStr = etHeight.getText().toString();
            String arcHeightStr = etArcHeight.getText().toString();
            String type = spinnerType.getSelectedItem().toString();

            // Client info
            String clientName = etClientName.getText().toString();
            String clientPhone = etClientPhone.getText().toString();
            String clientAddress = etClientAddress.getText().toString();

            if (name.isEmpty() || widthStr.isEmpty() || heightStr.isEmpty()) {
                Toast.makeText(DesignConfigActivity.this, "Por favor completa el nombre y las medidas", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                float width = Float.parseFloat(widthStr);
                float height = Float.parseFloat(heightStr);
                float arcHeight = arcHeightStr.isEmpty() ? 0 : Float.parseFloat(arcHeightStr);

                Design newDesign = new Design(name, type, width, height);
                newDesign.setArcHeight(arcHeight);
                newDesign.setClientName(clientName);
                newDesign.setClientPhone(clientPhone);
                newDesign.setClientAddress(clientAddress);

                long id = db.designDao().insert(newDesign);

                Intent intent = new Intent(DesignConfigActivity.this, DesignCanvasActivity.class);
                intent.putExtra("DESIGN_ID", (int) id);
                intent.putExtra("DESIGN_NAME", name);
                intent.putExtra("DESIGN_TYPE", type);
                intent.putExtra("DESIGN_WIDTH", width);
                intent.putExtra("DESIGN_HEIGHT", height);
                intent.putExtra("DESIGN_ARC", arcHeight);
                startActivity(intent);
                finish();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Las medidas deben ser números válidos", Toast.LENGTH_SHORT).show();
            }
        });
    }
}