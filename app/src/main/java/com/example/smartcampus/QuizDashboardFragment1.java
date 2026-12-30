package com.example.smartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

public class QuizDashboardFragment1 extends Fragment {

    private LinearLayout llDynamicQuizzes;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_quiz_dashboard1, container, false);

        if (getActivity() instanceof MainActivity2) {
            ((MainActivity2) getActivity()).setBottomNavVisibility(true);
        }

        llDynamicQuizzes = view.findViewById(R.id.ll_dynamic_quizzes);

        view.findViewById(R.id.btn_create_quiz).setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), QuizCreatorActivity.class));
        });

        view.findViewById(R.id.btn_view_responses).setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new ResponsesFragment())
                    .addToBackStack(null)
                    .commit();
        });

        loadDynamicQuizzes();

        return view;
    }

    private void startQuizPreview(String subject) {
        QuizFragment1 quizFragment1 = QuizFragment1.newInstance(subject);
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, quizFragment1)
                .addToBackStack(null)
                .commit();
    }

    private void loadDynamicQuizzes() {
        llDynamicQuizzes.removeAllViews();
        
        DynamicQuizManager.getQuizzesFromFirebase(quizzes -> {
            if (getActivity() == null) return;
            
            if (quizzes.isEmpty()) {
                TextView tvEmpty = new TextView(getContext());
                tvEmpty.setText("No quizzes created yet. Tap 'Create Quiz' to start.");
                tvEmpty.setPadding(0, 40, 0, 0);
                tvEmpty.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                llDynamicQuizzes.addView(tvEmpty);
                return;
            }

            for (DynamicQuizManager.QuizDataModel quiz : quizzes) {
                View cardView = getLayoutInflater().inflate(R.layout.item_quiz_card, llDynamicQuizzes, false);
                TextView tvTitle = cardView.findViewById(R.id.tv_quiz_title);
                TextView tvStatus = cardView.findViewById(R.id.tv_quiz_status);
                LinearLayout llProgress = cardView.findViewById(R.id.ll_quiz_progress);
                
                tvTitle.setText(quiz.subject);
                
                // Teacher's dashboard doesn't need student progress
                tvStatus.setVisibility(View.GONE);
                llProgress.setVisibility(View.GONE);

                cardView.setOnClickListener(v -> startQuizPreview(quiz.subject));
                llDynamicQuizzes.addView(cardView);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDynamicQuizzes();
    }
}
