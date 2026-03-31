package com.example.studywithai.Activities;

import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studywithai.Adapters.ChatAdapter;
import com.example.studywithai.Models.ChatMessage;
import com.example.studywithai.R;
import com.example.studywithai.Repositories.ChatRepository;
import com.example.studywithai.Repositories.UserRepository;

import java.util.ArrayList;
import java.util.List;

public class AskingQuestionActivity extends AppCompatActivity {

    private RecyclerView recyclerViewChat;
    private ChatAdapter chatAdapter;
    private List<ChatMessage> chatMessages;
    private EditText editChatMessage;
    private ImageButton btnSend;
    private ImageButton btnBack;
    private ChatRepository chatRepository;
    private UserRepository userRepository;
    private int userId;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_asking_question);

        chatRepository = new ChatRepository(this);
        userRepository = new UserRepository(this);

        SharedPreferences spf = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        userId = spf.getInt("ID_USER", 0);
        Log.d("Gamification", "Current User ID: " + userId);

        recyclerViewChat = findViewById(R.id.recyclerViewChat);
        editChatMessage = findViewById(R.id.editChatMessage);
        btnSend = findViewById(R.id.btnSend);
        btnBack = findViewById(R.id.btnBack);

        // Load existing messages from database
        chatMessages = chatRepository.getAllMessages();
        
        // If no messages exist, add a welcome message
        if (chatMessages.isEmpty()) {
            String welcomeMsg = "Hello! How can I help you today?";
            ChatMessage welcome = new ChatMessage(welcomeMsg, false);
            chatMessages.add(welcome);
            chatRepository.saveMessage(welcomeMsg, false);
        }

        chatAdapter = new ChatAdapter(chatMessages);
        chatAdapter.setOnReviewClickListener(position -> {
            // Reward XP for reviewing AI answer
            if (userId > 0) {
                userRepository.addXP(userId, 5);
                Toast.makeText(AskingQuestionActivity.this, "+5 XP for reviewing AI answer!", Toast.LENGTH_SHORT).show();
                Log.d("Gamification", "Added 5 XP for user: " + userId);
            }
        });

        recyclerViewChat.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewChat.setAdapter(chatAdapter);
        recyclerViewChat.scrollToPosition(chatMessages.size() - 1);

        btnSend.setOnClickListener(v -> {
            String messageText = editChatMessage.getText().toString().trim();
            if (!messageText.isEmpty()) {
                sendMessage(messageText);
            }
        });

        btnBack.setOnClickListener(v -> {
            finish(); // Goes back to the previous activity (Main Menu)
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void sendMessage(String text) {
        // 1. Save and add user message
        chatRepository.saveMessage(text, true);
        chatMessages.add(new ChatMessage(text, true));
        
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        recyclerViewChat.scrollToPosition(chatMessages.size() - 1);
        editChatMessage.setText("");

        // Add XP for asking a question
        if (userId > 0) {
            userRepository.addXP(userId, 10);
            Toast.makeText(this, "+10 XP for asking a question!", Toast.LENGTH_SHORT).show();
            Log.d("Gamification", "Added 10 XP for user: " + userId);
        } else {
            Log.e("Gamification", "User ID is 0, cannot add XP");
        }

        // 2. Simulate AI response
        simulateResponse(text);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void simulateResponse(String userText) {
        // Delayed response to feel more natural
        recyclerViewChat.postDelayed(() -> {
            String response = "You asked: \"" + userText + "\". This is a simulated response.";
            
            // Save and add AI response
            chatRepository.saveMessage(response, false);
            chatMessages.add(new ChatMessage(response, false));
            
            chatAdapter.notifyItemInserted(chatMessages.size() - 1);
            recyclerViewChat.scrollToPosition(chatMessages.size() - 1);
        }, 1000);
    }
}
