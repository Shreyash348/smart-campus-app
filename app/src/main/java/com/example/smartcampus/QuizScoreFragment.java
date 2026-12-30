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

import java.io.Serializable;
import java.util.List;

public class QuizScoreFragment extends Fragment {

    private static final String ARG_SCORE = "score";
    private static final String ARG_QUESTIONS = "questions";
    private static final String ARG_SUBJECT = "subject";

    private int score;
    private List<Question> questions;
    private String subject;

    public static QuizScoreFragment newInstance(int score, Serializable questions, String subject) {
        QuizScoreFragment fragment = new QuizScoreFragment();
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
            questions = (List<Question>) getArguments().getSerializable(ARG_QUESTIONS);
            subject = getArguments().getString(ARG_SUBJECT);
        }
        
        saveCompletionStatus();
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

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_quiz_score, container, false);

        TextView tvScore = view.findViewById(R.id.tv_score);
        RecyclerView rvResults = view.findViewById(R.id.rv_results);
        Button btnFinish = view.findViewById(R.id.btn_finish);

        tvScore.setText("Your Score: " + score + "/" + (questions != null ? questions.size() : 0));

        if (questions != null) {
            rvResults.setLayoutManager(new LinearLayoutManager(getContext()));
            rvResults.setAdapter(new ResultsAdapter(questions));
        }

        btnFinish.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new QuizDashboardFragment())
                    .commit();
        });

        return view;
    }
}