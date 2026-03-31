package com.example.studywithai.Activities;

import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studywithai.Adapters.LeaderboardAdapter;
import com.example.studywithai.Models.UserModel;
import com.example.studywithai.R;
import com.example.studywithai.Repositories.UserRepository;

import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    private RecyclerView recyclerViewLeaderboard;
    private LeaderboardAdapter adapter;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        userRepository = new UserRepository(this);
        recyclerViewLeaderboard = findViewById(R.id.recyclerViewLeaderboard);
        recyclerViewLeaderboard.setLayoutManager(new LinearLayoutManager(this));

        List<UserModel> topUsers = userRepository.getLeaderboard();
        adapter = new LeaderboardAdapter(topUsers);
        recyclerViewLeaderboard.setAdapter(adapter);
    }
}
