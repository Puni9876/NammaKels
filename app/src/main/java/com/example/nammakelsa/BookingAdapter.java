package com.example.nammakelsa;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private List<Booking> bookings;
    private OnBookingActionListener listener;
    private boolean isWorker;

    public interface OnBookingActionListener {
        void onAccept(Booking booking);
        void onDecline(Booking booking);
        void onChat(Booking booking);
        void onTrack(Booking booking);
    }

    public BookingAdapter(List<Booking> bookings, OnBookingActionListener listener) {
        this.bookings = bookings;
        this.listener = listener;
        this.isWorker = true; // Default
    }

    public void setRole(boolean isWorker) {
        this.isWorker = isWorker;
        notifyDataSetChanged();
    }

    public void updateData(List<Booking> newBookings) {
        this.bookings = newBookings;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        Context context = holder.itemView.getContext();
        
        holder.tvCustomerName.setText(booking.getCustomerName());
        holder.tvServiceType.setText(booking.getServiceType() + " • Rs " + booking.getPrice());
        holder.tvStatusBadge.setText(booking.getStatus().toUpperCase());
        holder.tvAddress.setText(booking.getAddress());
        holder.tvTime.setText(booking.getTime());

        // Set status badge colors
        if ("PENDING".equalsIgnoreCase(booking.getStatus())) {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.brand_green_light);
            holder.tvStatusBadge.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.brand_green));
            
            holder.btnSecondary.setVisibility(View.VISIBLE);
            holder.btnPrimary.setVisibility(isWorker ? View.VISIBLE : View.GONE);
            
            holder.btnSecondary.setText(isWorker ? context.getString(R.string.decline) : "Cancel Booking");
            holder.btnPrimary.setText(context.getString(R.string.accept));
            
            holder.btnPrimary.setOnClickListener(v -> listener.onAccept(booking));
            holder.btnSecondary.setOnClickListener(v -> listener.onDecline(booking));

        } else if ("CONFIRMED".equalsIgnoreCase(booking.getStatus())) {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.brand_green_light);
            holder.tvStatusBadge.setTextColor(context.getResources().getColor(R.color.brand_green));

            holder.btnSecondary.setVisibility(View.VISIBLE);
            holder.btnPrimary.setVisibility(View.VISIBLE);
            holder.btnSecondary.setText("Chat");
            holder.btnPrimary.setText(context.getString(R.string.track));

            holder.btnPrimary.setOnClickListener(v -> listener.onTrack(booking));
            holder.btnSecondary.setOnClickListener(v -> listener.onChat(booking));

        } else if ("COMPLETED".equalsIgnoreCase(booking.getStatus())) {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.brand_green_light);
            holder.tvStatusBadge.setTextColor(context.getResources().getColor(R.color.brand_green));
            holder.layoutActions.setVisibility(View.GONE);
        } else if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.edit_text_background);
            holder.tvStatusBadge.setTextColor(context.getResources().getColor(R.color.status_red));
            holder.layoutActions.setVisibility(View.GONE);
        } else {
            holder.tvStatusBadge.setBackgroundColor(context.getResources().getColor(R.color.divider_grey));
            holder.tvStatusBadge.setTextColor(context.getResources().getColor(R.color.text_grey));
            holder.layoutActions.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvCustomerName, tvServiceType, tvStatusBadge, tvAddress, tvTime;
        Button btnSecondary, btnPrimary;
        View layoutActions;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCustomerName = itemView.findViewById(R.id.tv_customer_name);
            tvServiceType = itemView.findViewById(R.id.tv_service_type);
            tvStatusBadge = itemView.findViewById(R.id.tv_status_badge);
            tvAddress = itemView.findViewById(R.id.tv_booking_address);
            tvTime = itemView.findViewById(R.id.tv_booking_time);
            btnSecondary = itemView.findViewById(R.id.btn_action_secondary);
            btnPrimary = itemView.findViewById(R.id.btn_action_primary);
            layoutActions = itemView.findViewById(R.id.layout_actions);
        }
    }
}
