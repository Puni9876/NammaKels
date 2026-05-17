package com.example.nammakelsa;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HorizontalWorkerAdapter extends RecyclerView.Adapter<HorizontalWorkerAdapter.ViewHolder> {

    private List<Worker> workers;

    public HorizontalWorkerAdapter(List<Worker> workers) {
        this.workers = workers;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_worker_horizontal, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Worker worker = workers.get(position);
        holder.tvName.setText(worker.getName());
        holder.tvSkill.setText(worker.getSkill());
        holder.tvRating.setText(worker.getRating());
        
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), WorkerDetailActivity.class);
            intent.putExtra("worker_name", worker.getName());
            intent.putExtra("worker_skill", worker.getSkill());
            intent.putExtra("worker_rating", worker.getRating());
            intent.putExtra("worker_price", worker.getPrice());
            intent.putExtra("worker_phone", worker.getPhoneNumber());
            intent.putExtra("worker_location", worker.getDistance());
            intent.putExtra("worker_availability", worker.isAvailable());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return workers.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvSkill, tvRating;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_worker_name);
            tvSkill = itemView.findViewById(R.id.tv_worker_skill);
            tvRating = itemView.findViewById(R.id.tv_worker_rating);
        }
    }
}
