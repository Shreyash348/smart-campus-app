package com.example.smartcampus;

import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class NotesActivity1 extends AppCompatActivity implements NotesAdapter1.OnNoteEventListener, SubjectAdapter1.OnSubjectActionListener {

    private RecyclerView recyclerView;
    private NotesAdapter1 notesAdapter1;
    private SubjectAdapter1 subjectAdapter1;
    private List<StudyNote1> allNotes = new ArrayList<>();
    private List<Subject1> allSubject1s = new ArrayList<>();
    private List<StudyNote1> currentDisplayedChapters = new ArrayList<>();
    
    private Map<String, List<StudyNote1>> noteMap = new HashMap<>();
    private List<String> subjectNamesFromDb = new ArrayList<>();

    private TextView tabAll, tabRecent, tabFavorites;
    private ImageView btnBack, ivSort;
    private TextView tvHeaderTitle;
    private TextView tvSummaryCount, tvSummaryLabel;
    private View summaryCard, filterLayout;
    private FloatingActionButton fabAdd;

    private boolean isViewingChapters = false;
    private String currentSubjectName = "";

    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private ListenerRegistration subjectListener, notesListener;

    private final ActivityResultLauncher<Intent> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri fileUri = result.getData().getData();
                    if (fileUri != null) {
                        uploadFileToFirebase(fileUri);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes1);

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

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
        fabAdd = findViewById(R.id.fabAdd);

        startListening();
        setupTabs();

        btnBack.setOnClickListener(v -> {
            if (isViewingChapters) {
                showSubjects();
            } else {
                finish();
            }
        });

        ivSort.setOnClickListener(this::showSortMenu);

        fabAdd.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(this, v);
            if (!isViewingChapters) {
                popupMenu.getMenu().add("Add Folder");
                popupMenu.setOnMenuItemClickListener(item -> {
                    if (item.getTitle().equals("Add Folder")) {
                        showAddFolderDialog();
                        return true;
                    }
                    return false;
                });
            } else {
                popupMenu.getMenu().add("Upload Files");
                popupMenu.setOnMenuItemClickListener(item -> {
                    if (item.getTitle().equals("Upload Files")) {
                        openFilePicker();
                        return true;
                    }
                    return false;
                });
            }
            popupMenu.show();
        });
    }

    private void startListening() {
        // Listen for subjects
        subjectListener = db.collection("subjects").addSnapshotListener((value, error) -> {
            if (error != null) return;
            subjectNamesFromDb.clear();
            if (value != null) {
                for (DocumentSnapshot doc : value.getDocuments()) {
                    String name = doc.getString("name");
                    if (name != null) subjectNamesFromDb.add(name);
                }
            }
            rebuildData();
        });

        // Listen for notes
        notesListener = db.collection("notes").orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    allNotes.clear();
                    noteMap.clear();
                    if (value != null) {
                        List<StudyNote1> notes = value.toObjects(StudyNote1.class);
                        allNotes.addAll(notes);
                        for (StudyNote1 note : notes) {
                            String sub = note.getSubject();
                            if (sub != null) {
                                String key = sub.toLowerCase();
                                if (!noteMap.containsKey(key)) noteMap.put(key, new ArrayList<>());
                                noteMap.get(key).add(note);
                            }
                        }
                    }
                    rebuildData();
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (subjectListener != null) subjectListener.remove();
        if (notesListener != null) notesListener.remove();
    }

    private void rebuildData() {
        allSubject1s.clear();
        Set<String> processed = new HashSet<>();

        // Add folders from subjects collection
        for (String sName : subjectNamesFromDb) {
            List<StudyNote1> notes = noteMap.get(sName.toLowerCase());
            allSubject1s.add(new Subject1(sName, notes != null ? notes : new ArrayList<>()));
            processed.add(sName.toLowerCase());
        }

        // Add folders that exist in notes but not in subjects collection (fallback)
        for (String subKey : noteMap.keySet()) {
            if (!processed.contains(subKey)) {
                List<StudyNote1> notes = noteMap.get(subKey);
                if (notes != null && !notes.isEmpty()) {
                    String originalName = notes.get(0).getSubject();
                    allSubject1s.add(new Subject1(originalName, notes));
                }
            }
        }

        if (!isViewingChapters) {
            showSubjects();
        } else {
            boolean found = false;
            for (Subject1 s : allSubject1s) {
                if (s.getName().equalsIgnoreCase(currentSubjectName)) {
                    showChapters(s.getChapters(), s.getName());
                    found = true;
                    break;
                }
            }
            if (!found) {
                showChapters(new ArrayList<>(), currentSubjectName);
            }
        }
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        String[] mimeTypes = {
                "application/pdf", 
                "image/*", 
                "application/msword", 
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.ms-powerpoint", 
                "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                "application/vnd.ms-excel",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "text/plain"
        };
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        filePickerLauncher.launch(Intent.createChooser(intent, "Select File"));
    }

    private void uploadFileToFirebase(Uri uri) {
        if (uri == null) return;
        
        final String fileName = getFileName(uri);
        final String fileTypeRaw = getContentResolver().getType(uri);
        final String fileType = (fileTypeRaw == null) ? "application/octet-stream" : fileTypeRaw;

        final ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Uploading...");
        progressDialog.setMessage("Starting upload for " + fileName);
        progressDialog.setCancelable(false);
        progressDialog.show();

        // Sanitize filename and create unique path
        String timestamp = String.valueOf(System.currentTimeMillis());
        String sanitizedName = fileName.replaceAll("[^a-zA-Z0-9.-]", "_");
        String filePath = "notes/" + timestamp + "_" + sanitizedName;
        
        final StorageReference fileRef = storage.getReference().child(filePath);

        // Upload using putFile with standard success/failure listeners
        fileRef.putFile(uri)
                .addOnProgressListener(snapshot -> {
                    long total = snapshot.getTotalByteCount();
                    if (total > 0) {
                        int progress = (int) (100.0 * snapshot.getBytesTransferred() / total);
                        progressDialog.setMessage("Uploading: " + progress + "%");
                    }
                })
                .addOnSuccessListener(taskSnapshot -> {
                    // Success! Now get the download URL safely.
                    fileRef.getDownloadUrl().addOnSuccessListener(downloadUri -> {
                        progressDialog.dismiss();
                        if (downloadUri != null) {
                            saveNoteToFirestore(fileName, downloadUri.toString(), fileType);
                        }
                    }).addOnFailureListener(e -> {
                        progressDialog.dismiss();
                        Toast.makeText(this, "Failed to get download URL: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Upload Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void saveNoteToFirestore(String title, String url, String type) {
        StudyNote1 note = new StudyNote1(title, currentSubjectName, url, type);
        db.collection("notes").add(note)
                .addOnSuccessListener(docRef -> {
                    docRef.update("id", docRef.getId());
                    Toast.makeText(this, "File Uploaded Successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Firestore Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index != -1) result = cursor.getString(index);
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) result = result.substring(cut + 1);
        }
        return result;
    }

    private void showAddFolderDialog() {
        showInputDialog("Create New Folder", "Folder Name", "", name -> {
            Map<String, Object> subject = new HashMap<>();
            subject.put("name", name);
            // Use the name directly as document ID for easier matching
            db.collection("subjects").document(name).set(subject)
                    .addOnSuccessListener(aVoid -> {
                        currentSubjectName = name;
                        Toast.makeText(this, "Folder '" + name + "' created.", Toast.LENGTH_SHORT).show();
                        showChapters(new ArrayList<>(), name);
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to create folder: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }

    private interface OnInputReceived {
        void onInput(String input);
    }

    private void showInputDialog(String title, String hint, String prefill, OnInputReceived callback) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        FrameLayout container = new FrameLayout(this);
        final EditText input = new EditText(this);
        input.setHint(hint);
        input.setText(prefill);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(60, 20, 60, 10);
        input.setLayoutParams(params);
        container.addView(input);
        builder.setView(container);
        builder.setPositiveButton("OK", (dialog, which) -> {
            String text = input.getText().toString().trim();
            if (!text.isEmpty()) callback.onInput(text);
            else Toast.makeText(this, "Input cannot be empty", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showSubjects() {
        isViewingChapters = false;
        currentSubjectName = "";
        ivSort.setVisibility(View.GONE);
        tvHeaderTitle.setText("Study Materials");
        tvSummaryCount.setText(String.valueOf(allSubject1s.size()));
        tvSummaryLabel.setText("Subjects");
        subjectAdapter1 = new SubjectAdapter1(allSubject1s, this);
        recyclerView.setAdapter(subjectAdapter1);
        filterLayout.setVisibility(View.VISIBLE);
        summaryCard.setVisibility(View.VISIBLE);
        selectTab(tabAll);
    }

    private void showChapters(List<StudyNote1> chapters, String subjectName) {
        isViewingChapters = true;
        currentSubjectName = subjectName;
        ivSort.setVisibility(View.VISIBLE);
        currentDisplayedChapters = new ArrayList<>(chapters);
        tvHeaderTitle.setText(subjectName);
        tvSummaryCount.setText(String.valueOf(chapters.size()));
        tvSummaryLabel.setText("Chapters");
        notesAdapter1 = new NotesAdapter1(currentDisplayedChapters, this, this);
        recyclerView.setAdapter(notesAdapter1);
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
            notesAdapter1.updateList(currentDisplayedChapters);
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
            for (StudyNote1 note : allNotes) if (note.getLastOpenedTime() > 0) currentDisplayedChapters.add(note);
            Collections.sort(currentDisplayedChapters, (o1, o2) -> Long.compare(o2.getLastOpenedTime(), o1.getLastOpenedTime()));
            tvHeaderTitle.setText("Recent Files");
            tvSummaryCount.setText(String.valueOf(currentDisplayedChapters.size()));
            tvSummaryLabel.setText("Opened Recently");
            notesAdapter1 = new NotesAdapter1(currentDisplayedChapters, this, this);
            recyclerView.setAdapter(notesAdapter1);
        });
        tabFavorites.setOnClickListener(v -> {
            selectTab(tabFavorites);
            isViewingChapters = true;
            ivSort.setVisibility(View.VISIBLE);
            currentDisplayedChapters = new ArrayList<>();
            for (StudyNote1 note : allNotes) if (note.isFavorite()) currentDisplayedChapters.add(note);
            tvHeaderTitle.setText("My Favorites");
            tvSummaryCount.setText(String.valueOf(currentDisplayedChapters.size()));
            tvSummaryLabel.setText("Saved Notes");
            notesAdapter1 = new NotesAdapter1(currentDisplayedChapters, this, this);
            recyclerView.setAdapter(notesAdapter1);
        });
    }

    private void selectTab(TextView t) {
        resetTabStyle(tabAll); resetTabStyle(tabRecent); resetTabStyle(tabFavorites);
        t.setBackgroundResource(R.drawable.filter_bg_selected1);
        t.setTextColor(ContextCompat.getColor(this, R.color.white));
    }

    private void resetTabStyle(TextView tab) { tab.setBackground(null); tab.setTextColor(ContextCompat.getColor(this, R.color.textPrimary)); }

    @Override public void onSubjectClick(Subject1 subject1) { showChapters(subject1.getChapters(), subject1.getName()); }
    
    @Override public void onSubjectDelete(Subject1 subject1, int position) {
        new AlertDialog.Builder(this).setTitle("Delete Folder").setMessage("Delete all files and this folder?").setPositiveButton("Delete", (dialog, which) -> {
            db.collection("subjects").document(subject1.getName()).delete();
            for (StudyNote1 note : subject1.getChapters()) {
                if (note.getId() != null) db.collection("notes").document(note.getId()).delete();
            }
            Toast.makeText(this, "Deleting folder...", Toast.LENGTH_SHORT).show();
        }).setNegativeButton("Cancel", null).show();
    }

    @Override public void onSubjectRename(Subject1 subject1, int position) {
        showInputDialog("Rename Folder", "Folder Name", subject1.getName(), newName -> {
            Map<String, Object> subject = new HashMap<>();
            subject.put("name", newName);
            db.collection("subjects").document(newName).set(subject).addOnSuccessListener(aVoid -> {
                db.collection("subjects").document(subject1.getName()).delete();
                for (StudyNote1 note : subject1.getChapters()) {
                    if (note.getId() != null) db.collection("notes").document(note.getId()).update("subject", newName);
                }
                Toast.makeText(this, "Folder renamed", Toast.LENGTH_SHORT).show();
            });
        });
    }

    @Override public void onNoteOpened(StudyNote1 note) {
        note.setLastOpenedTime(System.currentTimeMillis());
        if (note.getId() != null) db.collection("notes").document(note.getId()).update("lastOpenedTime", note.getLastOpenedTime());
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(Uri.parse(note.getFileUrl()), note.getFileType());
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(note.getFileUrl()));
            startActivity(browserIntent);
        }
    }
    
    @Override public void onFavoriteChanged(StudyNote1 note) { 
        if (note.getId() != null) db.collection("notes").document(note.getId()).update("isFavorite", note.isFavorite()); 
    }

    @Override public void onNoteDelete(StudyNote1 note, int position) {
        if (note.getId() != null) {
            db.collection("notes").document(note.getId()).delete().addOnSuccessListener(aVoid -> Toast.makeText(this, "File deleted", Toast.LENGTH_SHORT).show());
        }
    }

    @Override public void onNoteRename(StudyNote1 note, int position) {
        showInputDialog("Rename File", "File Name", note.getTitle(), newName -> {
            if (note.getId() != null) {
                db.collection("notes").document(note.getId()).update("title", newName);
                Toast.makeText(this, "File renamed", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
