package com.example.decomanager.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.decomanager.R;
import com.example.decomanager.models.Ornament;
import java.util.List;

public class OrnamentCatalogAdapter extends RecyclerView.Adapter<OrnamentCatalogAdapter.ViewHolder> {

    public static class OrnamentItem {
        public Ornament.Type type;
        public int iconRes;
        public String name;

        public OrnamentItem(Ornament.Type type, int iconRes, String name) {
            this.type = type;
            this.iconRes = iconRes;
            this.name = name;
        }
    }

    private final List<OrnamentItem> items;
    private final OnOrnamentClickListener listener;

    public interface OnOrnamentClickListener {
        void onOrnamentClick(Ornament.Type type);
    }

    public OrnamentCatalogAdapter(List<OrnamentItem> items, OnOrnamentClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_catalog_ornament, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrnamentItem item = items.get(position);
        holder.tvName.setText(item.name);
        holder.ivIcon.setImageResource(item.iconRes);
        holder.itemView.setOnClickListener(v -> listener.onOrnamentClick(item.type));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivOrnamentIcon);
            tvName = itemView.findViewById(R.id.tvOrnamentName);
        }
    }
}