package com.example.nammakelsa;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class WorkerAdapter extends RecyclerView.Adapter<WorkerAdapter.ViewHolder> {

    private List<Worker> workers;

    public WorkerAdapter(List<Worker> workers) {
        this.workers = workers;
    }

    public void updateData(List<Worker> newWorkers) {
        this.workers = newWorkers;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_worker, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Worker worker = workers.get(position);
        Context context = holder.itemView.getContext();
        holder.tvName.setText(worker.getName());
        
        String details = worker.getSkill() + " • " + worker.getRating() + " ⭐";
        holder.tvDetails.setText(details);
        
        holder.tvLocation.setText(worker.getDistance());
        holder.tvPrice.setText(context.getString(R.string.rate_hint) + ": Rs " + worker.getPrice());

        if (worker.isAvailable()) {
            holder.tvAvailability.setText(context.getString(R.string.status_available));
            holder.tvAvailability.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.brand_green));
            holder.tvAvailability.setBackground(androidx.core.content.res.ResourcesCompat.getDrawable(context.getResources(), R.drawable.brand_green_light, null));
        } else {
            holder.tvAvailability.setText(context.getString(R.string.status_busy));
            holder.tvAvailability.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.status_red));
            holder.tvAvailability.setBackground(null);
        }

        holder.btnHire.setOnClickListener(v -> {
            Intent intent = new Intent(context, WorkerDetailActivity.class);
            intent.putExtra("worker_name", worker.getName());
            intent.putExtra("worker_skill", worker.getSkill());
            intent.putExtra("worker_rating", worker.getRating());
            intent.putExtra("worker_price", worker.getPrice());
            intent.putExtra("worker_phone", worker.getPhoneNumber());
            intent.putExtra("worker_location", worker.getDistance());
            intent.putExtra("worker_availability", worker.isAvailable());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return workers.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDetails, tvPrice, tvLocation, tvAvailability;
        View btnHire;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_worker_name);
            tvDetails = itemView.findViewById(R.id.tv_worker_details);
            tvPrice = itemView.findViewById(R.id.tv_worker_price);
            tvLocation = itemView.findViewById(R.id.tv_worker_location);
            tvAvailability = itemView.findViewById(R.id.tv_worker_availability);
            btnHire = itemView.findViewById(R.id.btn_hire);
        }
    }
}
