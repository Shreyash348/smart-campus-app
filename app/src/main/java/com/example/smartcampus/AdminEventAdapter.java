package com.example.smartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdminEventAdapter extends RecyclerView.Adapter<AdminEventAdapter.AdminViewHolder> {

    private List<CollegeEvent> eventList;
    private OnAdminEventClickListener listener;

    public interface OnAdminEventClickListener {
        void onDeleteClick(CollegeEvent event);
        void onEditClick(CollegeEvent event);
        void onViewParticipantsClick(CollegeEvent event);
    }

    public AdminEventAdapter(List<CollegeEvent> eventList, OnAdminEventClickListener listener) {
        this.eventList = eventList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_event, parent, false);
        return new AdminViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminViewHolder holder, int position) {
        CollegeEvent event = eventList.get(position);
        holder.tvTitle.setText(event.getTitle());
        holder.tvDescription.setText(event.getDescription());
        holder.tvDateTime.setText(event.getDate() + " | " + event.getTime());
        
        int count = event.getParticipants() != null ? event.getParticipants().size() : 0;
        holder.tvCount.setText(count + " Participants");

        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(event));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(event));
        holder.tvCount.setOnClickListener(v -> listener.onViewParticipantsClick(event));
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public static class AdminViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvDateTime, tvCount;
        ImageButton btnDelete, btnEdit;

        public AdminViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvAdminEventTitle);
            tvDescription = itemView.findViewById(R.id.tvAdminEventDescription);
            tvDateTime = itemView.findViewById(R.id.tvAdminEventDateTime);
            tvCount = itemView.findViewById(R.id.tvParticipantCount);
            btnDelete = itemView.findViewById(R.id.btnDeleteEvent);
            btnEdit = itemView.findViewById(R.id.btnEditEvent);
        }
    }
}
