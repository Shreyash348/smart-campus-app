package com.example.smartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.FeedbackViewHolder> {

    private List<Feedback> feedbackList;

    public FeedbackAdapter(List<Feedback> feedbackList) {
        this.feedbackList = feedbackList;
    }

    @NonNull
    @Override
    public FeedbackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_feedback_card, parent, false);
        return new FeedbackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedbackViewHolder holder, int position) {
        Feedback feedback = feedbackList.get(position);
        holder.tvTitle.setText(feedback.getTitle());
        holder.tvDescription.setText(feedback.getDescription());
        holder.tvCategory.setText(feedback.getCategory());
        holder.tvSubject.setText(feedback.getSubject());
        holder.tvStudentEmail.setText("From: " + feedback.getUserEmail());

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
        String dateString = sdf.format(new Date(feedback.getTimestamp()));
        holder.tvDate.setText(dateString);
    }

    @Override
    public int getItemCount() {
        return feedbackList.size();
    }

    public static class FeedbackViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvCategory, tvSubject, tvStudentEmail, tvDate;

        public FeedbackViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvFeedbackTitle);
            tvDescription = itemView.findViewById(R.id.tvFeedbackDescription);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvStudentEmail = itemView.findViewById(R.id.tvStudentEmail);
            tvDate = itemView.findViewById(R.id.tvFeedbackDate);
        }
    }
}
