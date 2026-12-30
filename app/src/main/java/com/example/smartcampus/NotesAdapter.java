package com.example.smartcampus;

import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    private List<StudyNote> notesList;
    private Context context;
    private OnNoteEventListener listener;

    public interface OnNoteEventListener {
        void onNoteOpened(StudyNote note);
        void onFavoriteChanged(StudyNote note);
    }

    public NotesAdapter(List<StudyNote> notesList, Context context, OnNoteEventListener listener) {
        this.notesList = notesList;
        this.context = context;
        this.listener = listener;
    }

    public void updateList(List<StudyNote> newList) {
        this.notesList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note_card, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        StudyNote currentNote = notesList.get(position);
        holder.tvNoteTitle.setText(currentNote.getTitle());
        holder.tvSubject.setText(currentNote.getSubject());

        if (currentNote.isFavorite()) {
            holder.ivFavorite.setImageResource(android.R.drawable.btn_star_big_on);
            holder.ivFavorite.setColorFilter(ContextCompat.getColor(context, R.color.statusPendingText));
        } else {
            holder.ivFavorite.setImageResource(android.R.drawable.btn_star_big_off);
            holder.ivFavorite.setColorFilter(ContextCompat.getColor(context, R.color.textSecondary));
        }

        holder.ivFavorite.setOnClickListener(v -> {
            currentNote.setFavorite(!currentNote.isFavorite());
            notifyItemChanged(position);
            if (listener != null) listener.onFavoriteChanged(currentNote);
        });

        holder.ivDownload.setOnClickListener(v -> {
            try {
                DownloadManager.Request request = new DownloadManager.Request(Uri.parse(currentNote.getFileUrl()));
                request.setTitle(currentNote.getTitle());
                request.setDescription("Downloading study material...");
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, currentNote.getTitle());

                DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
                if (manager != null) {
                    manager.enqueue(request);
                    Toast.makeText(context, "Download started...", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        holder.btnOpenPdf.setOnClickListener(v -> {
            if (listener != null) listener.onNoteOpened(currentNote);
        });
    }

    @Override
    public int getItemCount() {
        return notesList.size();
    }

    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvNoteTitle, tvSubject;
        View btnOpenPdf;
        ImageView ivFavorite, ivDownload;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNoteTitle = itemView.findViewById(R.id.tvNoteTitle);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            btnOpenPdf = itemView.findViewById(R.id.btnOpenPdf);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
            ivDownload = itemView.findViewById(R.id.ivDownload);
        }
    }
}
