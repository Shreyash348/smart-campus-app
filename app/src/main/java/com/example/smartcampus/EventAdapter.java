package com.example.smartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private List<CollegeEvent> eventList;
    private OnEventClickListener listener;
    private String currentUserEmail;

    public interface OnEventClickListener {
        void onRegisterClick(CollegeEvent event);
    }

    public EventAdapter(List<CollegeEvent> eventList, String currentUserEmail, OnEventClickListener listener) {
        this.eventList = eventList;
        this.currentUserEmail = currentUserEmail;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event_card, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        CollegeEvent event = eventList.get(position);
        holder.tvTitle.setText(event.getTitle());
        holder.tvDescription.setText(event.getDescription());
        holder.tvDate.setText(event.getDate() + " | " + event.getTime());
        holder.tvLocation.setText(event.getLocation());

        if (event.getParticipants() != null && event.getParticipants().contains(currentUserEmail)) {
            holder.btnRegister.setText("Registered");
            holder.btnRegister.setEnabled(false);
            holder.btnRegister.setAlpha(0.6f);
        } else {
            holder.btnRegister.setText("Register");
            holder.btnRegister.setEnabled(true);
            holder.btnRegister.setAlpha(1.0f);
            holder.btnRegister.setOnClickListener(v -> listener.onRegisterClick(event));
        }
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvDate, tvLocation;
        Button btnRegister;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvEventTitle);
            tvDescription = itemView.findViewById(R.id.tvEventDescription);
            tvDate = itemView.findViewById(R.id.tvEventDate);
            tvLocation = itemView.findViewById(R.id.tvEventLocation);
            btnRegister = itemView.findViewById(R.id.btnRegisterEvent);
        }
    }
}
