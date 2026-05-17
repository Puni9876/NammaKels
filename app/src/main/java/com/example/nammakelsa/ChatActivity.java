package com.example.nammakelsa;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatActivity extends BaseActivity {

    private static final int PICK_FILE = 100;
    private ChatAdapter adapter;
    private RecyclerView rvChat;
    private EditText etMessage;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        String chatName = getIntent().getStringExtra("customer_name");
        if (chatName == null) chatName = "Customer";

        ((TextView)findViewById(R.id.tv_chat_name)).setText(chatName);
        tvStatus = findViewById(R.id.tv_chat_status);
        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        rvChat = findViewById(R.id.rv_chat);
        etMessage = findViewById(R.id.et_message);
        
        List<ChatMessage> list = new ArrayList<>();
        list.add(new ChatMessage(getString(R.string.chat_msg_1), "11:30 AM", false));
        list.add(new ChatMessage(getString(R.string.chat_msg_2), "11:31 AM", true));
        list.add(new ChatMessage(getString(R.string.chat_msg_3), "11:32 AM", false));

        adapter = new ChatAdapter(list);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvChat.setLayoutManager(layoutManager);
        rvChat.setAdapter(adapter);

        findViewById(R.id.btn_send).setOnClickListener(v -> sendMessage());

        findViewById(R.id.btn_call_chat).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:9876543210"));
            startActivity(intent);
        });

        final String finalChatName = chatName;
        findViewById(R.id.btn_profile_chat).setOnClickListener(v -> 
            Toast.makeText(this, "Viewing " + finalChatName + "'s Profile", Toast.LENGTH_SHORT).show());
            
        findViewById(R.id.btn_attach).setOnClickListener(v -> openFilePicker());

        // Typing simulation
        simulateTyping();
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(Intent.createChooser(intent, "Select File"), PICK_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                String fileName = "Attached File";
                String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
                adapter.addMessage(new ChatMessage("📎 Sent: " + fileName, time, true));
                rvChat.smoothScrollToPosition(adapter.getItemCount() - 1);
                Toast.makeText(this, "File attached successfully", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void sendMessage() {
        String text = etMessage.getText().toString().trim();
        if (!text.isEmpty()) {
            String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
            adapter.addMessage(new ChatMessage(text, time, true));
            etMessage.setText("");
            rvChat.smoothScrollToPosition(adapter.getItemCount() - 1);
            
            // Auto-reply simulation
            new Handler().postDelayed(() -> {
                String replyTime = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
                adapter.addMessage(new ChatMessage("I'll check and let you know. Thanks!", replyTime, false));
                rvChat.smoothScrollToPosition(adapter.getItemCount() - 1);
            }, 2000);
        }
    }

    private void simulateTyping() {
        new Handler().postDelayed(() -> {
            if (tvStatus != null) {
                tvStatus.setText("typing...");
                new Handler().postDelayed(() -> {
                    tvStatus.setText(getString(R.string.online));
                }, 3000);
            }
        }, 5000);
    }
}
