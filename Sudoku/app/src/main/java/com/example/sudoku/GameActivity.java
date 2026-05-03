package com.example.sudoku;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sudoku.databinding.ActivityGameBinding;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

public class GameActivity extends AppCompatActivity {

    private ActivityGameBinding binding;
    private SudokuGenerator generator;
    private int[][] board, solution;
    private boolean[][] prefilled;
    private int size, boxRows, boxCols;
    private boolean hardMode, showTimer;
    private int mistakes = 0, hintsUsed = 0;
    private long secondsElapsed = 0;
    private Handler timerHandler;
    private Runnable timerRunnable;
    private Button[] numButtons;
    private int selectedNum = -1;
    private final Deque<int[]> undoStack = new ArrayDeque<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        size     = getIntent().getIntExtra("size", 9);
        hardMode = getIntent().getBooleanExtra("hard", false);
        showTimer= getIntent().getBooleanExtra("timer", true);

        binding.tvTimer.setVisibility(showTimer ? android.view.View.VISIBLE : android.view.View.INVISIBLE);
        binding.tvGameTitle.setText(size + "×" + size + " · " + (hardMode ? "Hard" : "Easy"));

        generatePuzzle();
        buildNumberPad();
        setupBoard();
        setupButtons();
        if (showTimer) startTimer();
    }

    private void generatePuzzle() {
        generator = new SudokuGenerator(size);
        generator.generate(hardMode);
        solution = generator.getSolution();
        int[][] puzzle = generator.getPuzzle();
        board = new int[size][size];
        prefilled = new boolean[size][size];
        boxRows = generator.getBoxRows();
        boxCols = generator.getBoxCols();
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++) {
                board[r][c] = puzzle[r][c];
                prefilled[r][c] = puzzle[r][c] != 0;
            }
    }

    private void setupBoard() {
        binding.sudokuBoard.setBoard(board, solution, prefilled, size, boxRows, boxCols);
        binding.sudokuBoard.setOnCellSelectedListener((r, c) -> {
            if (selectedNum != -1 && !prefilled[r][c]) {
                placeNumber(r, c, selectedNum);
            }
        });
    }

    private void placeNumber(int r, int c, int num) {
        undoStack.push(new int[]{r, c, board[r][c]});
        board[r][c] = num;
        if (num != solution[r][c]) {
            binding.sudokuBoard.markError(r, c, true);
            mistakes++;
            binding.tvMistakes.setText(String.valueOf(mistakes));
        } else {
            binding.sudokuBoard.markError(r, c, false);
            binding.sudokuBoard.clearHint(r, c);
        }
        binding.sudokuBoard.refresh();
        updateProgress();
        if (isSolved()) onWin();
    }

    private void buildNumberPad() {
        binding.numberPad.removeAllViews();
        int cols = size <= 6 ? 6 : size <= 9 ? 9 : 6;
        binding.numberPad.setColumnCount(cols);
        numButtons = new Button[size];
        for (int i = 1; i <= size; i++) {
            Button btn = new Button(this);
            btn.setText(String.valueOf(i));
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(16f);
            btn.setBackgroundColor(0xFF1E1E3A);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width  = 0;
            lp.height = GridLayout.LayoutParams.WRAP_CONTENT;
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
            lp.setMargins(3, 3, 3, 3);
            btn.setLayoutParams(lp);
            btn.setPadding(0, 16, 0, 16);
            int num = i;
            btn.setOnClickListener(v -> {
                selectedNum = num;
                highlightNumBtn(num);
                // If a cell is already selected, place immediately
                int sr = binding.sudokuBoard.getSelectedRow();
                int sc = binding.sudokuBoard.getSelectedCol();
                if (sr >= 0 && sc >= 0 && !prefilled[sr][sc]) {
                    placeNumber(sr, sc, num);
                }
            });
            numButtons[i - 1] = btn;
            binding.numberPad.addView(btn);
        }
    }

    private void highlightNumBtn(int num) {
        for (int i = 0; i < size; i++) {
            numButtons[i].setBackgroundColor(i == num - 1 ? 0xFF7C4DFF : 0xFF1E1E3A);
        }
    }

    private void setupButtons() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnUndo.setOnClickListener(v -> {
            if (!undoStack.isEmpty()) {
                int[] last = undoStack.pop();
                binding.sudokuBoard.markError(last[0], last[1], false);
                binding.sudokuBoard.clearHint(last[0], last[1]);
                board[last[0]][last[1]] = last[2];
                binding.sudokuBoard.refresh();
                updateProgress();
            }
        });

        binding.btnHint.setOnClickListener(v -> {
            int sr = binding.sudokuBoard.getSelectedRow();
            int sc = binding.sudokuBoard.getSelectedCol();
            if (sr >= 0 && sc >= 0 && !prefilled[sr][sc] && board[sr][sc] != solution[sr][sc]) {
                undoStack.push(new int[]{sr, sc, board[sr][sc]});
                board[sr][sc] = solution[sr][sc];
                binding.sudokuBoard.markError(sr, sc, false);
                binding.sudokuBoard.markHint(sr, sc);
                binding.sudokuBoard.refresh();
                hintsUsed++;
                binding.tvHints.setText(String.valueOf(hintsUsed));
                updateProgress();
                if (isSolved()) onWin();
            }
        });
    }

    private void updateProgress() {
        int filled = 0, total = size * size;
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++)
                if (board[r][c] != 0) filled++;
        int pct = (int)(100.0 * filled / total);
        binding.tvProgress.setText(pct + "%");
    }

    private boolean isSolved() {
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++)
                if (board[r][c] != solution[r][c]) return false;
        return true;
    }

    private void startTimer() {
        timerHandler = new Handler(Looper.getMainLooper());
        timerRunnable = new Runnable() {
            @Override public void run() {
                secondsElapsed++;
                long m = secondsElapsed / 60, s = secondsElapsed % 60;
                binding.tvTimer.setText(String.format(Locale.US, "%02d:%02d", m, s));
                timerHandler.postDelayed(this, 1000);
            }
        };
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void onWin() {
        if (timerHandler != null) timerHandler.removeCallbacks(timerRunnable);
        long m = secondsElapsed / 60, s = secondsElapsed % 60;
        String time = String.format(Locale.US, "%02d:%02d", m, s);
        Intent intent = new Intent(this, WinActivity.class);
        intent.putExtra("time", showTimer ? time : "--:--");
        intent.putExtra("mistakes", mistakes);
        intent.putExtra("hints", hintsUsed);
        intent.putExtra("size", size);
        intent.putExtra("hard", hardMode);
        intent.putExtra("timerOn", showTimer);
        startActivity(intent);
        finish();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (timerHandler != null) timerHandler.removeCallbacks(timerRunnable);
    }
}