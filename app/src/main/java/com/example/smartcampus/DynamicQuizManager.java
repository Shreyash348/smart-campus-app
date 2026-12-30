package com.example.smartcampus;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DynamicQuizManager {
    private static final String COLLECTION_QUIZZES = "quizzes";
    private static final String COLLECTION_RESPONSES = "responses";

    public interface FirestoreCallback<T> {
        void onCallback(T data);
    }

    // Firestore - Save Quiz
    public static void saveQuizToFirebase(String subject, List<Question1> questions, FirestoreCallback<Boolean> callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        
        List<Map<String, Object>> questionsList = new ArrayList<>();
        for (Question1 q : questions) {
            Map<String, Object> qMap = new HashMap<>();
            qMap.put("question", q.getQuestion());
            qMap.put("options", Arrays.asList(q.getOptions()));
            qMap.put("answerIndex", q.getAnswerIndex());
            questionsList.add(qMap);
        }

        Map<String, Object> quiz = new HashMap<>();
        quiz.put("subject", subject);
        quiz.put("questions", questionsList);
        quiz.put("timestamp", System.currentTimeMillis());

        db.collection(COLLECTION_QUIZZES).add(quiz)
                .addOnSuccessListener(documentReference -> callback.onCallback(true))
                .addOnFailureListener(e -> callback.onCallback(false));
    }

    // Firestore - Get All Quizzes
    public static void getQuizzesFromFirebase(FirestoreCallback<List<QuizDataModel>> callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection(COLLECTION_QUIZZES)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<QuizDataModel> quizzes = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String subject = document.getString("subject");
                        List<Map<String, Object>> qList = (List<Map<String, Object>>) document.get("questions");
                        List<Question1> questions = new ArrayList<>();
                        if (qList != null) {
                            for (Map<String, Object> qMap : qList) {
                                String qText = (String) qMap.get("question");
                                List<String> opts = (List<String>) qMap.get("options");
                                int ans = ((Long) qMap.get("answerIndex")).intValue();
                                questions.add(new Question1(qText, opts.toArray(new String[0]), ans));
                            }
                        }
                        quizzes.add(new QuizDataModel(subject, questions));
                    }
                    callback.onCallback(quizzes);
                })
                .addOnFailureListener(e -> {
                    Log.e("DynamicQuizManager", "Error fetching quizzes", e);
                    callback.onCallback(new ArrayList<>());
                });
    }

    // Firestore - Record Response
    public static void recordResponseToFirebase(String studentName, String studentId, String subject, int score, int total) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> response = new HashMap<>();
        response.put("studentName", studentName);
        response.put("studentId", studentId);
        response.put("subject", subject);
        response.put("score", score);
        response.put("total", total);
        response.put("timestamp", System.currentTimeMillis());

        db.collection(COLLECTION_RESPONSES).add(response);
    }

    // Firestore - Get All Responses
    public static void getAllResponses(FirestoreCallback<List<QuizResponse>> callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection(COLLECTION_RESPONSES)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<QuizResponse> responses = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        responses.add(new QuizResponse(
                                document.getString("studentName"),
                                document.getString("subject"),
                                document.getLong("score").intValue(),
                                document.getLong("total").intValue(),
                                document.getLong("timestamp")
                        ));
                    }
                    callback.onCallback(responses);
                })
                .addOnFailureListener(e -> {
                    Log.e("DynamicQuizManager", "Error fetching responses", e);
                    callback.onCallback(new ArrayList<>());
                });
    }

    public static class QuizDataModel {
        public String subject;
        public List<Question1> questions;

        public QuizDataModel(String subject, List<Question1> questions) {
            this.subject = subject;
            this.questions = questions;
        }
    }

    public static class QuizResponse {
        public String studentName;
        public String subject;
        public int score;
        public int total;
        public long timestamp;

        public QuizResponse(String studentName, String subject, int score, int total, long timestamp) {
            this.studentName = studentName;
            this.subject = subject;
            this.score = score;
            this.total = total;
            this.timestamp = timestamp;
        }
    }
}
