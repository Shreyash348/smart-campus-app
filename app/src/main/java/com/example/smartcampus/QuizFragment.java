package com.example.smartcampus;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.Serializable;
import java.util.List;

public class QuizFragment extends Fragment {

    private static final String ARG_SUBJECT = "subject";
    private String subject;
    private List<Question> questions;
    private int currentQuestionIndex = 0;

    private ProgressBar progressBar;
    private TextView tvQuestionCount, tvQuestionText;
    private RadioGroup rgOptions;
    private RadioButton rb1, rb2, rb3, rb4;
    private Button btnPrev, btnNext;

    public static QuizFragment newInstance(String subject) {
        QuizFragment fragment = new QuizFragment();
        Bundle args = new Bundle();
        args.putString(ARG_SUBJECT, subject);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            subject = getArguments().getString(ARG_SUBJECT);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_quiz, container, false);

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).setBottomNavVisibility(false);
        }

        if ("css".equals(subject)) {
            questions = QuizData.getCSSQuestions();
        } else if ("man".equals(subject)) {
            questions = QuizData.getMANQuestions();
        } else if ("sft".equals(subject)) {
            questions = QuizData.getSFTQuestions();
        } else if ("mad".equals(subject)) {
            questions = QuizData.getMADQuestions();
        } else {
            questions = QuizData.getETIQuestions();
        }

        progressBar = view.findViewById(R.id.quiz_progress_bar);
        tvQuestionCount = view.findViewById(R.id.tv_question_count);
        tvQuestionText = view.findViewById(R.id.tv_question_text);
        rgOptions = view.findViewById(R.id.rg_options);
        rb1 = view.findViewById(R.id.rb_option1);
        rb2 = view.findViewById(R.id.rb_option2);
        rb3 = view.findViewById(R.id.rb_option3);
        rb4 = view.findViewById(R.id.rb_option4);
        btnPrev = view.findViewById(R.id.btn_previous);
        btnNext = view.findViewById(R.id.btn_next);

        progressBar.setMax(questions.size());

        updateQuestion();

        btnNext.setOnClickListener(v -> {
            int checkedId = rgOptions.getCheckedRadioButtonId();
            if (checkedId == -1) {
                Toast.makeText(getContext(), "Please select an option", Toast.LENGTH_SHORT).show();
            } else {
                saveAnswer();
                if (currentQuestionIndex < questions.size() - 1) {
                    currentQuestionIndex++;
                    updateQuestion();
                } else {
                    showScore();
                }
            }
        });

        btnPrev.setOnClickListener(v -> {
            saveAnswer();
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--;
                updateQuestion();
            }
        });

        return view;
    }

    private void updateQuestion() {
        Question q = questions.get(currentQuestionIndex);
        tvQuestionCount.setText("Question " + (currentQuestionIndex + 1) + "/" + questions.size());
        tvQuestionText.setText(q.getQuestion());
        
        String[] options = q.getOptions();
        rb1.setText(options[0]);
        rb2.setText(options[1]);
        rb3.setText(options[2]);
        rb4.setText(options[3]);

        rgOptions.clearCheck();
        if (q.getSelectedOptionIndex() != -1) {
            ((RadioButton) rgOptions.getChildAt(q.getSelectedOptionIndex())).setChecked(true);
        }

        progressBar.setProgress(currentQuestionIndex + 1);

        btnPrev.setEnabled(currentQuestionIndex > 0);
        btnNext.setText(currentQuestionIndex == questions.size() - 1 ? "Finish" : "Next");
    }

    private void saveAnswer() {
        int checkedId = rgOptions.getCheckedRadioButtonId();
        if (checkedId != -1) {
            View radioButton = rgOptions.findViewById(checkedId);
            int index = rgOptions.indexOfChild(radioButton);
            questions.get(currentQuestionIndex).setSelectedOptionIndex(index);
        }
    }

    private void showScore() {
        int score = 0;
        for (Question q : questions) {
            if (q.getSelectedOptionIndex() == q.getAnswerIndex()) {
                score++;
            }
        }

        QuizScoreFragment scoreFragment = QuizScoreFragment.newInstance(score, (Serializable) questions, subject);
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, scoreFragment)
                .commit();
    }
}