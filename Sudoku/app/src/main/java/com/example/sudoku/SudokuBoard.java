package com.example.sudoku;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.Nullable;

public class SudokuBoard extends View {

    private int size = 9;
    private int boxRows = 3, boxCols = 3;
    private int[][] board;
    private int[][] solution;
    private boolean[][] prefilled;
    private boolean[][] errorCells;
    private boolean[][] hintCells;
    private int selectedRow = -1, selectedCol = -1;
    private float cellSize;

    private final Paint bgPaint = new Paint();
    private final Paint cellPaint = new Paint();
    private final Paint selectedPaint = new Paint();
    private final Paint highlightPaint = new Paint();
    private final Paint prefilledCellPaint = new Paint();
    private final Paint errorPaint = new Paint();
    private final Paint hintPaint = new Paint();
    private final Paint borderPaint = new Paint();
    private final Paint boxBorderPaint = new Paint();
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint prefilledTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint errorTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hintTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sameNumPaint = new Paint();

    private OnCellSelectedListener listener;

    public interface OnCellSelectedListener {
        void onCellSelected(int row, int col);
    }

    public SudokuBoard(Context context) { super(context); init(); }
    public SudokuBoard(Context context, @Nullable AttributeSet attrs) { super(context, attrs); init(); }

    private void init() {
        bgPaint.setColor(0xFF0D0D1A);
        cellPaint.setColor(0xFF1E1E3A);
        selectedPaint.setColor(0xFF3D2B8A);
        highlightPaint.setColor(0xFF2A2A50);
        prefilledCellPaint.setColor(0xFF252545);
        errorPaint.setColor(0xFF5C1A1A);
        hintPaint.setColor(0xFF1A3A2A);
        sameNumPaint.setColor(0xFF2D2060);

        borderPaint.setColor(0xFF2A2A4A);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1f);

        boxBorderPaint.setColor(0xFF7C4DFF);
        boxBorderPaint.setStyle(Paint.Style.STROKE);
        boxBorderPaint.setStrokeWidth(2.5f);

        textPaint.setColor(0xFFFFFFFF);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        prefilledTextPaint.setColor(0xFF9E9EC8);
        prefilledTextPaint.setTextAlign(Paint.Align.CENTER);

        errorTextPaint.setColor(0xFFFF5252);
        errorTextPaint.setTextAlign(Paint.Align.CENTER);
        errorTextPaint.setFakeBoldText(true);

        hintTextPaint.setColor(0xFF00E5FF);
        hintTextPaint.setTextAlign(Paint.Align.CENTER);
        hintTextPaint.setFakeBoldText(true);
    }

    public void setBoard(int[][] board, int[][] solution, boolean[][] prefilled, int size, int boxRows, int boxCols) {
        this.board = board;
        this.solution = solution;
        this.prefilled = prefilled;
        this.size = size;
        this.boxRows = boxRows;
        this.boxCols = boxCols;
        this.errorCells = new boolean[size][size];
        this.hintCells = new boolean[size][size];
        invalidate();
    }

    public void setOnCellSelectedListener(OnCellSelectedListener l) { this.listener = l; }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        setMeasuredDimension(w, w);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        cellSize = (float) w / size;
        float ts = cellSize * 0.45f;
        textPaint.setTextSize(ts);
        prefilledTextPaint.setTextSize(ts);
        errorTextPaint.setTextSize(ts);
        hintTextPaint.setTextSize(ts);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (board == null) return;
        int w = getWidth();
        canvas.drawRect(0, 0, w, w, bgPaint);

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                float left = c * cellSize + 1;
                float top  = r * cellSize + 1;
                float right  = left + cellSize - 2;
                float bottom = top  + cellSize - 2;
                RectF rect = new RectF(left, top, right, bottom);

                Paint bg = getCellPaint(r, c);
                canvas.drawRoundRect(rect, 4, 4, bg);
                canvas.drawRoundRect(rect, 4, 4, borderPaint);

                if (board[r][c] != 0) {
                    Paint tp = prefilled[r][c] ? prefilledTextPaint
                            : errorCells[r][c] ? errorTextPaint
                            : hintCells[r][c]  ? hintTextPaint
                            : textPaint;
                    canvas.drawText(
                            String.valueOf(board[r][c]),
                            c * cellSize + cellSize / 2,
                            r * cellSize + cellSize / 2 - (tp.descent() + tp.ascent()) / 2,
                            tp
                    );
                }
            }
        }

        // Box borders
        for (int br = 0; br <= size / boxRows; br++) {
            float y = br * boxRows * cellSize;
            canvas.drawLine(0, y, w, y, boxBorderPaint);
        }
        for (int bc = 0; bc <= size / boxCols; bc++) {
            float x = bc * boxCols * cellSize;
            canvas.drawLine(x, 0, x, w, boxBorderPaint);
        }
    }

    private Paint getCellPaint(int r, int c) {
        if (r == selectedRow && c == selectedCol) return selectedPaint;
        if (errorCells[r][c]) return errorPaint;
        if (hintCells[r][c]) return hintPaint;
        // Highlight same row/col/box as selected
        if (selectedRow >= 0 && selectedCol >= 0) {
            boolean sameBox = (r / boxRows == selectedRow / boxRows) && (c / boxCols == selectedCol / boxCols);
            if (r == selectedRow || c == selectedCol || sameBox) return highlightPaint;
            // Highlight same number
            if (board[r][c] != 0 && board[r][c] == board[selectedRow][selectedCol]) return sameNumPaint;
        }
        return prefilled[r][c] ? prefilledCellPaint : cellPaint;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            int col = (int)(event.getX() / cellSize);
            int row = (int)(event.getY() / cellSize);
            if (row >= 0 && row < size && col >= 0 && col < size) {
                selectedRow = row;
                selectedCol = col;
                if (listener != null) listener.onCellSelected(row, col);
                invalidate();
            }
        }
        return true;
    }

    public void markError(int r, int c, boolean err) { errorCells[r][c] = err; invalidate(); }
    public void markHint(int r, int c)               { hintCells[r][c]  = true; invalidate(); }
    public void clearHint(int r, int c)              { hintCells[r][c]  = false; invalidate(); }
    public void refresh()                            { invalidate(); }
    public int getSelectedRow() { return selectedRow; }
    public int getSelectedCol() { return selectedCol; }
}