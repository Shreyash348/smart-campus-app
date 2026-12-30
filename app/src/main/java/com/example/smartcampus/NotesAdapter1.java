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
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NotesAdapter1 extends RecyclerView.Adapter<NotesAdapter1.NoteViewHolder> {

    private List<StudyNote1> notesList;
    private Context context;
    private OnNoteEventListener listener;

    public interface OnNoteEventListener {
        void onNoteOpened(StudyNote1 note);
        void onFavoriteChanged(StudyNote1 note);
        void onNoteDelete(StudyNote1 note, int position);
        void onNoteRename(StudyNote1 note, int position);
    }

    public NotesAdapter1(List<StudyNote1> notesList, Context context, OnNoteEventListener listener) {
        this.notesList = notesList;
        this.context = context;
        this.listener = listener;
    }

    public void updateList(List<StudyNote1> newList) {
        this.notesList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note_card1, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        StudyNote1 currentNote = notesList.get(position);
        holder.tvNoteTitle.setText(currentNote.getTitle());
        holder.tvSubject.setText(currentNote.getSubject());

        // Favorite Icon logic: Grey when not clicked, Orange when favorite
        if (currentNote.isFavorite()) {
            holder.ivFavorite.setImageResource(android.R.drawable.btn_star_big_on);
            holder.ivFavorite.setColorFilter(ContextCompat.getColor(context, R.color.statusPendingText)); // Orange
        } else {
            holder.ivFavorite.setImageResource(android.R.drawable.btn_star_big_off);
            holder.ivFavorite.setColorFilter(ContextCompat.getColor(context, R.color.textSecondary)); // Grey
        }

        holder.ivFavorite.setOnClickListener(v -> {
            currentNote.setFavorite(!currentNote.isFavorite());
            if (listener != null) listener.onFavoriteChanged(currentNote);
            notifyItemChanged(position);
        });

        holder.ivOptionsNote.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, v);
            popup.getMenu().add("Rename");
            popup.getMenu().add("Delete");
            popup.getMenu().add("Download");
            popup.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Rename")) {
                    if (listener != null) listener.onNoteRename(currentNote, position);
                    return true;
                } else if (item.getTitle().equals("Delete")) {
                    if (listener != null) listener.onNoteDelete(currentNote, position);
                    return true;
                } else if (item.getTitle().equals("Download")) {
                    downloadFile(currentNote);
                    return true;
                }
                return false;
            });
            popup.show();
        });

        // Open File logic
        holder.btnOpenPdf.setOnClickListener(v -> {
            if (listener != null) listener.onNoteOpened(currentNote);
        });
    }

    private void downloadFile(StudyNote1 note) {
        try {
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(note.getFileUrl()));
            request.setTitle(note.getTitle());
            request.setDescription("Downloading study material...");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, note.getTitle());

            DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
            if (manager != null) {
                manager.enqueue(request);
                Toast.makeText(context, "Download started...", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public int getItemCount() {
        return notesList.size();
    }

    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvNoteTitle, tvSubject;
        View btnOpenPdf;
        ImageView ivOptionsNote, ivFavorite;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNoteTitle = itemView.findViewById(R.id.tvNoteTitle);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            btnOpenPdf = itemView.findViewById(R.id.btnOpenPdf);
            ivOptionsNote = itemView.findViewById(R.id.ivOptionsNote);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
        }
    }
}
