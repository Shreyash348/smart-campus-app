package com.example.smartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SubjectAdapter1 extends RecyclerView.Adapter<SubjectAdapter1.SubjectViewHolder> {

    private List<Subject1> subject1List;
    private OnSubjectActionListener listener;

    public interface OnSubjectActionListener {
        void onSubjectClick(Subject1 subject1);
        void onSubjectDelete(Subject1 subject1, int position);
        void onSubjectRename(Subject1 subject1, int position);
    }

    public SubjectAdapter1(List<Subject1> subject1List, OnSubjectActionListener listener) {
        this.subject1List = subject1List;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subject_folder1, parent, false);
        return new SubjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectViewHolder holder, int position) {
        Subject1 subject1 = subject1List.get(position);
        holder.tvSubjectName.setText(subject1.getName());
        holder.tvChapterCount.setText(subject1.getChapters().size() + " Chapters");
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onSubjectClick(subject1);
        });

        holder.ivOptions.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(v.getContext(), v);
            popup.getMenu().add("Rename");
            popup.getMenu().add("Delete");
            popup.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Rename")) {
                    if (listener != null) listener.onSubjectRename(subject1, position);
                    return true;
                } else if (item.getTitle().equals("Delete")) {
                    if (listener != null) listener.onSubjectDelete(subject1, position);
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return subject1List.size();
    }

    public static class SubjectViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubjectName, tvChapterCount;
        ImageView ivOptions;

        public SubjectViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubjectName = itemView.findViewById(R.id.tvSubjectName);
            tvChapterCount = itemView.findViewById(R.id.tvChapterCount);
            ivOptions = itemView.findViewById(R.id.ivOptions);
        }
    }
}