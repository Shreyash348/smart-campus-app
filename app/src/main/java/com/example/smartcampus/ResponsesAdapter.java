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

public class ResponsesAdapter extends RecyclerView.Adapter<ResponsesAdapter.ViewHolder> {

    private final List<DynamicQuizManager.QuizResponse> responses;

    public ResponsesAdapter(List<DynamicQuizManager.QuizResponse> responses) {
        this.responses = responses;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_response, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DynamicQuizManager.QuizResponse res = responses.get(position);
        holder.tvStudentName.setText("Student: " + res.studentName);
        holder.tvSubject.setText("Subject: " + res.subject);
        holder.tvScore.setText("Score: " + res.score + "/" + res.total);
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
        holder.tvTime.setText("Date: " + sdf.format(new Date(res.timestamp)));
    }

    @Override
    public int getItemCount() {
        return responses.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStudentName, tvSubject, tvScore, tvTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tv_res_student_name);
            tvSubject = itemView.findViewById(R.id.tv_res_subject);
            tvScore = itemView.findViewById(R.id.tv_res_score);
            tvTime = itemView.findViewById(R.id.tv_res_time);
        }
    }
}