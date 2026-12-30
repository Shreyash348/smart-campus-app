package com.example.smartcampus;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotesActivity extends AppCompatActivity implements NotesAdapter.OnNoteEventListener, SubjectAdapter.OnSubjectClickListener {

    private RecyclerView recyclerView;
    private NotesAdapter notesAdapter;
    private SubjectAdapter subjectAdapter;
    private List<StudyNote> allNotes;
    private List<Subject> allSubjects;
    private List<StudyNote> currentDisplayedChapters;
    private TextView tabAll, tabRecent, tabFavorites;
    private ImageView btnBack, ivSort;
    private TextView tvHeaderTitle;
    private TextView tvSummaryCount, tvSummaryLabel;
    private View summaryCard, filterLayout;

    private boolean isViewingChapters = false;
    private String currentSubjectName = "";
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        db = FirebaseFirestore.getInstance();

        recyclerView = findViewById(R.id.notesRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        tabAll = findViewById(R.id.tabAll);
        tabRecent = findViewById(R.id.tabRecent);
        tabFavorites = findViewById(R.id.tabFavorites);
        btnBack = findViewById(R.id.btnBack);
        ivSort = findViewById(R.id.ivSort);
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvSummaryCount = findViewById(R.id.tvSummaryCount);
        tvSummaryLabel = findViewById(R.id.tvSummaryLabel);
        summaryCard = findViewById(R.id.summaryCard);
        filterLayout = findViewById(R.id.filterLayout);

        allNotes = new ArrayList<>();
        allSubjects = new ArrayList<>();

        fetchDataFromFirebase();
        setupTabs();

        btnBack.setOnClickListener(v -> {
            if (isViewingChapters) {
                showSubjects();
            } else {
                finish();
            }
        });

        ivSort.setOnClickListener(this::showSortMenu);
    }

    private void fetchDataFromFirebase() {
        // Fetch subjects first to show all folders (even empty ones)
        db.collection("subjects")
                .addSnapshotListener((subjectValue, subjectError) -> {
                    if (subjectError != null) return;

                    List<String> subjectNames = new ArrayList<>();
                    if (subjectValue != null) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : subjectValue.getDocuments()) {
                            subjectNames.add(doc.getString("name"));
                        }
                    }

                    db.collection("notes")
                            .orderBy("timestamp", Query.Direction.DESCENDING)
                            .addSnapshotListener((value, error) -> {
                                if (error != null) return;
                                if (value != null) {
                                    allNotes.clear();
                                    allSubjects.clear();
                                    List<StudyNote> notes = value.toObjects(StudyNote.class);
                                    allNotes.addAll(notes);

                                    Map<String, List<StudyNote>> subjectMap = new HashMap<>();
                                    for (String sName : subjectNames) {
                                        subjectMap.put(sName.toLowerCase(), new ArrayList<>());
                                    }

                                    for (StudyNote note : notes) {
                                        String sub = note.getSubject().toLowerCase();
                                        if (!subjectMap.containsKey(sub)) {
                                            subjectMap.put(sub, new ArrayList<>());
                                        }
                                        subjectMap.get(sub).add(note);
                                    }

                                    for (Map.Entry<String, List<StudyNote>> entry : subjectMap.entrySet()) {
                                        String originalName = entry.getKey();
                                        for (String sName : subjectNames) {
                                            if (sName.equalsIgnoreCase(entry.getKey())) {
                                                originalName = sName;
                                                break;
                                            }
                                        }
                                        allSubjects.add(new Subject(originalName, entry.getValue()));
                                    }

                                    if (!isViewingChapters) showSubjects();
                                    else {
                                        boolean found = false;
                                        for (Subject s : allSubjects) {
                                            if (s.getName().equalsIgnoreCase(currentSubjectName)) {
                                                showChapters(s.getChapters(), s.getName());
                                                found = true;
                                                break;
                                            }
                                        }
                                        if (!found) showChapters(new ArrayList<>(), currentSubjectName);
                                    }
                                }
                            });
                });
    }

    private void showSubjects() {
        isViewingChapters = false;
        currentSubjectName = "";
        ivSort.setVisibility(View.GONE);
        tvHeaderTitle.setText("Study Materials");
        tvSummaryCount.setText(String.valueOf(allSubjects.size()));
        tvSummaryLabel.setText("Subjects");
        subjectAdapter = new SubjectAdapter(allSubjects, this);
        recyclerView.setAdapter(subjectAdapter);
        filterLayout.setVisibility(View.VISIBLE);
        summaryCard.setVisibility(View.VISIBLE);
        selectTab(tabAll);
    }

    private void showChapters(List<StudyNote> chapters, String subjectName) {
        isViewingChapters = true;
        currentSubjectName = subjectName;
        ivSort.setVisibility(View.VISIBLE);
        currentDisplayedChapters = new ArrayList<>(chapters);
        tvHeaderTitle.setText(subjectName);
        tvSummaryCount.setText(String.valueOf(chapters.size()));
        tvSummaryLabel.setText("Chapters");
        notesAdapter = new NotesAdapter(currentDisplayedChapters, this, this);
        recyclerView.setAdapter(notesAdapter);
        filterLayout.setVisibility(View.GONE);
    }

    private void showSortMenu(View v) {
        PopupMenu popup = new PopupMenu(this, v);
        popup.getMenu().add("Ascending (A-Z)");
        popup.getMenu().add("Descending (Z-A)");
        popup.getMenu().add("By Recent (Newest First)");
        popup.setOnMenuItemClickListener(item -> {
            if (currentDisplayedChapters == null) return false;
            String title = item.getTitle().toString();
            if (title.contains("Ascending")) Collections.sort(currentDisplayedChapters, (o1, o2) -> o1.getTitle().compareToIgnoreCase(o2.getTitle()));
            else if (title.contains("Descending")) Collections.sort(currentDisplayedChapters, (o1, o2) -> o2.getTitle().compareToIgnoreCase(o1.getTitle()));
            else if (title.contains("Recent")) Collections.sort(currentDisplayedChapters, (o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
            notesAdapter.updateList(currentDisplayedChapters);
            return true;
        });
        popup.show();
    }

    private void setupTabs() {
        tabAll.setOnClickListener(v -> { selectTab(tabAll); showSubjects(); });
        tabRecent.setOnClickListener(v -> {
            selectTab(tabRecent);
            isViewingChapters = true;
            ivSort.setVisibility(View.VISIBLE);
            currentDisplayedChapters = new ArrayList<>();
            for (StudyNote note : allNotes) if (note.getLastOpenedTime() > 0) currentDisplayedChapters.add(note);
            Collections.sort(currentDisplayedChapters, (o1, o2) -> Long.compare(o2.getLastOpenedTime(), o1.getLastOpenedTime()));
            tvHeaderTitle.setText("Recent Files");
            tvSummaryCount.setText(String.valueOf(currentDisplayedChapters.size()));
            tvSummaryLabel.setText("Opened Recently");
            notesAdapter = new NotesAdapter(currentDisplayedChapters, this, this);
            recyclerView.setAdapter(notesAdapter);
        });
        tabFavorites.setOnClickListener(v -> {
            selectTab(tabFavorites);
            isViewingChapters = true;
            ivSort.setVisibility(View.VISIBLE);
            currentDisplayedChapters = new ArrayList<>();
            for (StudyNote note : allNotes) if (note.isFavorite()) currentDisplayedChapters.add(note);
            tvHeaderTitle.setText("My Favorites");
            tvSummaryCount.setText(String.valueOf(currentDisplayedChapters.size()));
            tvSummaryLabel.setText("Saved Notes");
            notesAdapter = new NotesAdapter(currentDisplayedChapters, this, this);
            recyclerView.setAdapter(notesAdapter);
        });
    }

    private void selectTab(TextView t) {
        resetTabStyle(tabAll); resetTabStyle(tabRecent); resetTabStyle(tabFavorites);
        t.setBackgroundResource(R.drawable.filter_bg_selected);
        t.setTextColor(ContextCompat.getColor(this, R.color.white));
    }

    private void resetTabStyle(TextView tab) { tab.setBackground(null); tab.setTextColor(ContextCompat.getColor(this, R.color.textPrimary)); }

    @Override public void onSubjectClick(Subject subject) { showChapters(subject.getChapters(), subject.getName()); }
    
    @Override public void onNoteOpened(StudyNote note) {
        note.setLastOpenedTime(System.currentTimeMillis());
        if (note.getId() != null) db.collection("notes").document(note.getId()).update("lastOpenedTime", note.getLastOpenedTime());
        
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(Uri.parse(note.getFileUrl()), note.getFileType());
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (Exception e) {
            // Fallback to browser if no app can handle the specific file type
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(note.getFileUrl()));
            startActivity(browserIntent);
        }
    }
    
    @Override public void onFavoriteChanged(StudyNote note) { 
        if (note.getId() != null) db.collection("notes").document(note.getId()).update("isFavorite", note.isFavorite()); 
    }
}
