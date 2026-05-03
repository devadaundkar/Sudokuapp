package com.example.sudoku;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sudoku.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private int selectedSize = 9;
    private boolean hardMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        styleButton(binding.btn9x9, true);
        styleButton(binding.btn6x6, false);
        styleButton(binding.btn12x12, false);

        binding.btn6x6.setOnClickListener(v -> {
            selectedSize = 6;
            styleButton(binding.btn6x6, true);
            styleButton(binding.btn9x9, false);
            styleButton(binding.btn12x12, false);
        });

        binding.btn9x9.setOnClickListener(v -> {
            selectedSize = 9;
            styleButton(binding.btn9x9, true);
            styleButton(binding.btn6x6, false);
            styleButton(binding.btn12x12, false);
        });

        binding.btn12x12.setOnClickListener(v -> {
            selectedSize = 12;
            styleButton(binding.btn12x12, true);
            styleButton(binding.btn6x6, false);
            styleButton(binding.btn9x9, false);
        });

        binding.btnEasy.setBackgroundTintList(getColorStateList(R.color.btn_timer));
        binding.btnHard.setBackgroundTintList(getColorStateList(R.color.cell_selected));

        binding.btnEasy.setOnClickListener(v -> {
            hardMode = false;
            binding.btnEasy.setBackgroundTintList(getColorStateList(R.color.btn_timer));
            binding.btnHard.setBackgroundTintList(getColorStateList(R.color.cell_selected));
        });

        binding.btnHard.setOnClickListener(v -> {
            hardMode = true;
            binding.btnHard.setBackgroundTintList(getColorStateList(R.color.text_error));
            binding.btnEasy.setBackgroundTintList(getColorStateList(R.color.cell_selected));
        });

        binding.btnPlay.setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("size", selectedSize);
            intent.putExtra("hard", hardMode);
            intent.putExtra("timer", binding.switchTimer.isChecked());
            startActivity(intent);
        });
    }

    private void styleButton(Button btn, boolean selected) {
        btn.setBackgroundTintList(getColorStateList(
                selected ? R.color.accent_primary : R.color.cell_selected
        ));
    }
}