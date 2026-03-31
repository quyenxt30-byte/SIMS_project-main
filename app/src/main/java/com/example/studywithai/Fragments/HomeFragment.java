package com.example.studywithai.Fragments;

import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.studywithai.Activities.AskingQuestionActivity;
import com.example.studywithai.Models.UserModel;
import com.example.studywithai.R;
import com.example.studywithai.Repositories.UserRepository;

public class HomeFragment extends Fragment {

    private TextView tvLevel, tvXp;
    private ProgressBar pbXp;
    private Button btnGoToQuestions;
    private UserRepository userRepository;
    private int userId;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        
        tvLevel = view.findViewById(R.id.tvUserLevel);
        tvXp = view.findViewById(R.id.tvUserXp);
        pbXp = view.findViewById(R.id.pbXpProgress);
        btnGoToQuestions = view.findViewById(R.id.btnGoToQuestions);

        userRepository = new UserRepository(getContext());
        SharedPreferences spf = getActivity().getSharedPreferences("USER_INFO", MODE_PRIVATE);
        userId = spf.getInt("ID_USER", 0);

        btnGoToQuestions.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AskingQuestionActivity.class);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateUserData();
    }

    private void updateUserData() {
        if (userId > 0) {
            UserModel user = userRepository.getUserById(userId);
            if (user != null) {
                // Hiển thị Level
                tvLevel.setText("Level: " + user.getLevel());
                
                // Hiển thị XP
                int currentXp = user.getXp();
                int nextLevelXp = user.getLevel() * 100;
                tvXp.setText("XP: " + currentXp + " / " + nextLevelXp);
                
                // Tính toán phần trăm thanh Progress (XP hiện tại trong level đó)
                int xpInCurrentLevel = currentXp % 100;
                pbXp.setProgress(xpInCurrentLevel);
            }
        }
    }
}
