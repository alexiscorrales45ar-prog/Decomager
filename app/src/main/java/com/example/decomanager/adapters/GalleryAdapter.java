package com.example.decomanager.adapters;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.decomanager.R;
import com.example.decomanager.models.GalleryItem;
import java.util.List;

public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.GalleryViewHolder> {

    private List<GalleryItem> items;
    private OnItemLongClickListener listener;

    public interface OnItemLongClickListener {
        void onItemLongClick(GalleryItem item);
    }

    public GalleryAdapter(List<GalleryItem> items, OnItemLongClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GalleryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_gallery, parent, false);
        return new GalleryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GalleryViewHolder holder, int position) {
        GalleryItem item = items.get(position);
        holder.tvDesc.setText(item.getDescription());
        
        if (item.getImagePath() != null) {
            holder.ivPhoto.setImageURI(Uri.parse(item.getImagePath()));
        }

        holder.itemView.setOnLongClickListener(v -> {
            listener.onItemLongClick(item);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class GalleryViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvDesc;

        public GalleryViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivGalleryPhoto);
            tvDesc = itemView.findViewById(R.id.tvGalleryDesc);
        }
    }
}