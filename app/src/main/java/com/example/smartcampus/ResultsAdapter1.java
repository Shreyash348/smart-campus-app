package com.example.smartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ResultsAdapter1 extends RecyclerView.Adapter<ResultsAdapter1.ViewHolder> {

    private final List<Question1> question1s;

    public ResultsAdapter1(List<Question1> question1s) {
        this.question1s = question1s;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Question1 q = question1s.get(position);
        holder.tvQuestion.setText((position + 1) + ". " + q.getQuestion());
        
        String[] options = q.getOptions();
        int selectedIdx = q.getSelectedOptionIndex();
        int correctIdx = q.getAnswerIndex();

        for (int i = 0; i < holder.rgOptions.getChildCount(); i++) {
            RadioButton rb = (RadioButton) holder.rgOptions.getChildAt(i);
            rb.setText(options[i]);
            rb.setChecked(i == selectedIdx);
            
            // Default text color
            rb.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.black));
            
            if (i == correctIdx) {
                rb.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.correct_green));
                // Optionally show a checkmark or similar
                rb.setText(options[i] + " (Correct)");
            } else if (i == selectedIdx) {
                rb.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.wrong_red));
                rb.setText(options[i] + " (Your Choice)");
            }
        }
    }

    @Override
    public int getItemCount() {
        return question1s.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestion;
        RadioGroup rgOptions;

        ViewHolder(View itemView) {
            super(itemView);
            tvQuestion = itemView.findViewById(R.id.tv_result_question);
            rgOptions = itemView.findViewById(R.id.rg_result_options);
        }
    }
}