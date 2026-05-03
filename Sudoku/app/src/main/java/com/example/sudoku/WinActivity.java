package com.example.sudoku;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sudoku.databinding.ActivityWinBinding;

public class WinActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityWinBinding binding = ActivityWinBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String time   = getIntent().getStringExtra("time");
        int mistakes  = getIntent().getIntExtra("mistakes", 0);
        int hints     = getIntent().getIntExtra("hints", 0);
        int size      = getIntent().getIntExtra("size", 9);
        boolean hard  = getIntent().getBooleanExtra("hard", false);
        boolean timer = getIntent().getBooleanExtra("timerOn", true);

        binding.tvWinTime.setText(time);
        binding.tvWinMistakes.setText(String.valueOf(mistakes));
        binding.tvWinHints.setText(String.valueOf(hints));

        String subtitle = size + "×" + size + " · " + (hard ? "Hard" : "Easy");
        binding.tvWinSubtitle.setText(subtitle);

        binding.btnPlayAgain.setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("size", size);
            intent.putExtra("hard", hard);
            intent.putExtra("timer", timer);
            startActivity(intent);
            finish();
        });

        binding.btnMainMenu.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });
    }
}