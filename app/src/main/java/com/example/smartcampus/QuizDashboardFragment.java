package com.example.smartcampus;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

public class QuizDashboardFragment extends Fragment {

    private TextView tvStatusEti, tvPercentageEti;
    private LinearLayout llProgressEti;
    private ProgressBar pbScoreEti;

    private TextView tvStatusMan, tvPercentageMan;
    private LinearLayout llProgressMan;
    private ProgressBar pbScoreMan;

    private TextView tvStatusSft, tvPercentageSft;
    private LinearLayout llProgressSft;
    private ProgressBar pbScoreSft;

    private TextView tvStatusMad, tvPercentageMad;
    private LinearLayout llProgressMad;
    private ProgressBar pbScoreMad;

    private TextView tvStatusCss, tvPercentageCss;
    private LinearLayout llProgressCss;
    private ProgressBar pbScoreCss;

    private LinearLayout llQuizzesContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_quiz_dashboard, container, false);

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).setBottomNavVisibility(true);
        }

        llQuizzesContainer = view.findViewById(R.id.ll_quizzes_container);

        // ETI Views
        tvStatusEti = view.findViewById(R.id.tv_status_eti);
        llProgressEti = view.findViewById(R.id.ll_progress_eti);
        pbScoreEti = view.findViewById(R.id.pb_score_eti);
        tvPercentageEti = view.findViewById(R.id.tv_percentage_eti);

        // MAN Views
        tvStatusMan = view.findViewById(R.id.tv_status_man);
        llProgressMan = view.findViewById(R.id.ll_progress_man);
        pbScoreMan = view.findViewById(R.id.pb_score_man);
        tvPercentageMan = view.findViewById(R.id.tv_percentage_man);

        // SFT Views
        tvStatusSft = view.findViewById(R.id.tv_status_sft);
        llProgressSft = view.findViewById(R.id.ll_progress_sft);
        pbScoreSft = view.findViewById(R.id.pb_score_sft);
        tvPercentageSft = view.findViewById(R.id.tv_percentage_sft);

        // MAD Views
        tvStatusMad = view.findViewById(R.id.tv_status_mad);
        llProgressMad = view.findViewById(R.id.ll_progress_mad);
        pbScoreMad = view.findViewById(R.id.pb_score_mad);
        tvPercentageMad = view.findViewById(R.id.tv_percentage_mad);

        // CSS Views
        tvStatusCss = view.findViewById(R.id.tv_status_css);
        llProgressCss = view.findViewById(R.id.ll_progress_css);
        pbScoreCss = view.findViewById(R.id.pb_score_css);
        tvPercentageCss = view.findViewById(R.id.tv_percentage_css);

        updateAllStatuses();

        view.findViewById(R.id.card_eti).setOnClickListener(v -> startQuiz("eti"));
        view.findViewById(R.id.card_man).setOnClickListener(v -> startQuiz("man"));
        view.findViewById(R.id.card_sft).setOnClickListener(v -> startQuiz("sft"));
        view.findViewById(R.id.card_mad).setOnClickListener(v -> startQuiz("mad"));
        view.findViewById(R.id.card_css).setOnClickListener(v -> startQuiz("css"));

        loadFirebaseQuizzes();

        return view;
    }

    private void loadFirebaseQuizzes() {
        llQuizzesContainer.removeAllViews();
        DynamicQuizManager.getQuizzesFromFirebase(quizzes -> {
            if (getActivity() == null) return;
            
            if (quizzes.isEmpty()) {
                TextView tvEmpty = new TextView(getContext());
                tvEmpty.setText("No new quizzes from teachers.");
                tvEmpty.setPadding(20, 20, 20, 20);
                llQuizzesContainer.addView(tvEmpty);
                return;
            }

            for (DynamicQuizManager.QuizDataModel quiz : quizzes) {
                View cardView = getLayoutInflater().inflate(R.layout.item_quiz_card, llQuizzesContainer, false);
                TextView tvTitle = cardView.findViewById(R.id.tv_quiz_title);
                TextView tvStatus = cardView.findViewById(R.id.tv_quiz_status);
                LinearLayout llProgress = cardView.findViewById(R.id.ll_quiz_progress);
                ProgressBar pbScore = cardView.findViewById(R.id.pb_quiz_score);
                TextView tvPercentage = cardView.findViewById(R.id.tv_quiz_percentage);

                tvTitle.setText(quiz.subject);
                
                SharedPreferences prefs = getActivity().getSharedPreferences("QuizPrefs", Context.MODE_PRIVATE);
                boolean isCompleted = prefs.getBoolean(quiz.subject + "_completed", false);
                int score = prefs.getInt(quiz.subject + "_score", 0);
                int total = quiz.questions.size();

                if (isCompleted) {
                    tvStatus.setText("Status: Completed (" + score + "/" + total + ")");
                    tvStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    llProgress.setVisibility(View.VISIBLE);
                    int percentage = (total > 0) ? (score * 100) / total : 0;
                    pbScore.setProgress(percentage);
                    tvPercentage.setText(percentage + "%");
                } else {
                    tvStatus.setText("Status: New Quiz");
                    tvStatus.setTextColor(getResources().getColor(R.color.blue_primary));
                    llProgress.setVisibility(View.GONE);
                }

                cardView.setOnClickListener(v -> startDynamicQuiz(quiz.subject));
                llQuizzesContainer.addView(cardView);
            }
        });
    }

    private void startQuiz(String subject) {
        QuizFragment quizFragment = QuizFragment.newInstance(subject);
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, quizFragment)
                .addToBackStack(null)
                .commit();
    }

    private void startDynamicQuiz(String subject) {
        QuizFragment1 quizFragment = QuizFragment1.newInstance(subject);
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, quizFragment)
                .addToBackStack(null)
                .commit();
    }

    private void updateAllStatuses() {
        updateStatus("eti", tvStatusEti, llProgressEti, pbScoreEti, tvPercentageEti, 10);
        updateStatus("man", tvStatusMan, llProgressMan, pbScoreMan, tvPercentageMan, 10);
        updateStatus("sft", tvStatusSft, llProgressSft, pbScoreSft, tvPercentageSft, 10);
        updateStatus("mad", tvStatusMad, llProgressMad, pbScoreMad, tvPercentageMad, 10);
        updateStatus("css", tvStatusCss, llProgressCss, pbScoreCss, tvPercentageCss, 10);
    }

    private void updateStatus(String subject, TextView tvStatus, LinearLayout llProgress, ProgressBar pbScore, TextView tvPercentage, int total) {
        if (getActivity() != null && tvStatus != null) {
            SharedPreferences prefs = getActivity().getSharedPreferences("QuizPrefs", Context.MODE_PRIVATE);
            boolean isCompleted = prefs.getBoolean(subject + "_completed", false);
            int score = prefs.getInt(subject + "_score", 0);

            if (isCompleted) {
                tvStatus.setText("Status: Completed (Score: " + score + "/" + total + ")");
                tvStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                
                if (llProgress != null) llProgress.setVisibility(View.VISIBLE);
                if (pbScore != null) {
                    int percentage = (score * 100) / total;
                    pbScore.setProgress(percentage);
                    if (tvPercentage != null) tvPercentage.setText(percentage + "%");
                }
            } else {
                tvStatus.setText("Status: Not Completed");
                tvStatus.setTextColor(getResources().getColor(android.R.color.darker_gray));
                if (llProgress != null) llProgress.setVisibility(View.GONE);
            }
        }
    }
}
