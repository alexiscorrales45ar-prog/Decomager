package com.example.decomanager.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.decomanager.R;
import com.example.decomanager.models.Design;
import java.util.List;
import java.util.Locale;

public class DesignAdapter extends RecyclerView.Adapter<DesignAdapter.DesignViewHolder> {

    private List<Design> designs;
    private OnDesignActionListener listener;

    public interface OnDesignActionListener {
        void onDesignClick(Design design);
        void onDesignDelete(Design design);
    }

    public DesignAdapter(List<Design> designs, OnDesignActionListener listener) {
        this.designs = designs;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DesignViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_design, parent, false);
        return new DesignViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DesignViewHolder holder, int position) {
        Design design = designs.get(position);
        holder.tvTitle.setText(design.getName());
        
        // Mejora 3: Mostrar el nombre del cliente si existe
        String clientInfo = (design.getClientName() != null && !design.getClientName().isEmpty()) 
                ? "Cliente: " + design.getClientName() 
                : design.getType();
        
        holder.tvSubtitle.setText(String.format(Locale.getDefault(), "%s\n%.2fm x %.2fm", 
                clientInfo, design.getWidth(), design.getHeight() + design.getArcHeight()));
        
        holder.itemView.setOnClickListener(v -> listener.onDesignClick(design));
        holder.btnDelete.setOnClickListener(v -> listener.onDesignDelete(design));
    }

    @Override
    public int getItemCount() {
        return designs.size();
    }

    static class DesignViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubtitle;
        ImageButton btnDelete;

        public DesignViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            btnDelete = itemView.findViewById(R.id.btnDeleteProject);
        }
    }
}