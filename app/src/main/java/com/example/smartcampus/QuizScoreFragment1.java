package com.example.smartcampus;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.Serializable;
import java.util.List;

public class QuizScoreFragment1 extends Fragment {

    private static final String ARG_SCORE = "score";
    private static final String ARG_QUESTIONS = "question1s";
    private static final String ARG_SUBJECT = "subject";

    private int score;
    private List<Question1> question1s;
    private String subject;

    public static QuizScoreFragment1 newInstance(int score, Serializable questions, String subject) {
        QuizScoreFragment1 fragment = new QuizScoreFragment1();
        Bundle args = new Bundle();
        args.putInt(ARG_SCORE, score);
        args.putSerializable(ARG_QUESTIONS, questions);
        args.putString(ARG_SUBJECT, subject);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            score = getArguments().getInt(ARG_SCORE);
            question1s = (List<Question1>) getArguments().getSerializable(ARG_QUESTIONS);
            subject = getArguments().getString(ARG_SUBJECT);
        }
        
        saveCompletionStatus();
        recordResponse();
    }

    private void saveCompletionStatus() {
        if (getActivity() != null && subject != null) {
            SharedPreferences prefs = getActivity().getSharedPreferences("QuizPrefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean(subject + "_completed", true);
            editor.putInt(subject + "_score", score);
            editor.apply();
        }
    }

    private void recordResponse() {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() != null && subject != null) {
            String uid = mAuth.getCurrentUser().getUid();
            FirebaseFirestore.getInstance().collection("users").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        String name = documentSnapshot.exists() ? documentSnapshot.getString("name") : "Unknown Student";
                        DynamicQuizManager.recordResponseToFirebase(name, uid, subject, score, (question1s != null ? question1s.size() : 0));
                    });
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_quiz_score1, container, false);

        TextView tvScore = view.findViewById(R.id.tv_score);
        RecyclerView rvResults = view.findViewById(R.id.rv_results);
        Button btnFinish = view.findViewById(R.id.btn_finish);

        tvScore.setText("Your Score: " + score + "/" + (question1s != null ? question1s.size() : 0));

        if (question1s != null) {
            rvResults.setLayoutManager(new LinearLayoutManager(getContext()));
            rvResults.setAdapter(new ResultsAdapter1(question1s));
        }

        btnFinish.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new QuizDashboardFragment())
                        .commit();
            } else {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new QuizDashboardFragment1())
                        .commit();
            }
        });

        return view;
    }
}
