package com.example.smartcampus;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ResponsesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_responses1, container, false);

        RecyclerView rvResponses = view.findViewById(R.id.rv_responses);
        rvResponses.setLayoutManager(new LinearLayoutManager(getContext()));

        DynamicQuizManager.getAllResponses(responses -> {
            if (getActivity() != null) {
                ResponsesAdapter adapter = new ResponsesAdapter(responses);
                rvResponses.setAdapter(adapter);
            }
        });

        return view;
    }
}
