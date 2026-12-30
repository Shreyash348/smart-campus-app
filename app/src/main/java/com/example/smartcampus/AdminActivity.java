package com.example.smartcampus;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity implements AdminEventAdapter.OnAdminEventClickListener {

    private EditText etTitle, etDate, etDescription;
    private Button btnAddEvent;
    private RecyclerView recyclerView;
    private FirebaseFirestore db;
    private List<CollegeEvent> events;
    private AdminEventAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        db = FirebaseFirestore.getInstance();

        etTitle = findViewById(R.id.etTitle);
        etDate = findViewById(R.id.etDate);
        etDescription = findViewById(R.id.etDescription);
        btnAddEvent = findViewById(R.id.btnAddEvent);
        recyclerView = findViewById(R.id.adminRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        events = new ArrayList<>();
        adapter = new AdminEventAdapter(events, this);
        recyclerView.setAdapter(adapter);

        btnAddEvent.setOnClickListener(v -> addEvent());

        loadEvents();
    }

    private void addEvent() {
        String title = etTitle.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty() || date.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = db.collection("events").document().getId();
        CollegeEvent event = new CollegeEvent(id, title, description, date, "10:00 AM", "Main Hall", "admin@gmail.com");

        db.collection("events").document(id).set(event)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Event Added", Toast.LENGTH_SHORT).show();
                    etTitle.setText("");
                    etDate.setText("");
                    etDescription.setText("");
                    loadEvents();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadEvents() {
        db.collection("events")
                .orderBy("date", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    events.clear();
                    if (!queryDocumentSnapshots.isEmpty()) {
                        events.addAll(queryDocumentSnapshots.toObjects(CollegeEvent.class));
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    @Override
    public void onDeleteClick(CollegeEvent event) {
        db.collection("events").document(event.getEventId()).delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Event Deleted", Toast.LENGTH_SHORT).show();
                    loadEvents();
                });
    }

    @Override
    public void onEditClick(CollegeEvent event) {
        // Mock edit: Update title
        db.collection("events").document(event.getEventId()).update("title", event.getTitle() + " (Updated)")
                .addOnSuccessListener(aVoid -> loadEvents());
    }

    @Override
    public void onViewParticipantsClick(CollegeEvent event) {
        String participants = (event.getParticipants() != null) ? event.getParticipants().toString() : "No participants";
        Toast.makeText(this, "Participants: " + participants, Toast.LENGTH_LONG).show();
    }
}
