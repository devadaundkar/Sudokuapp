package com.example.sudoku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SudokuGenerator {

    private final int size;
    private final int boxRows;
    private final int boxCols;
    private final int[][] solution;
    private final int[][] puzzle;
    private final Random random = new Random();

    public SudokuGenerator(int size) {
        this.size = size;
        // Box dimensions: 6->2x3, 9->3x3, 12->3x4
        if (size == 6) { boxRows = 2; boxCols = 3; }
        else if (size == 9) { boxRows = 3; boxCols = 3; }
        else { boxRows = 3; boxCols = 4; } // 12x12
        solution = new int[size][size];
        puzzle   = new int[size][size];
    }

    public int[][] getSolution() { return solution; }
    public int[][] getPuzzle()   { return puzzle; }

    public void generate(boolean hard) {
        fillBoard(0, 0);
        copyBoard(solution, puzzle);
        int clues = computeClues(hard);
        removeClues(clues);
    }

    private int computeClues(boolean hard) {
        // Total cells minus cells to keep as clues
        int total = size * size;
        double keepRatio = hard ? 0.27 : 0.45;
        return (int)(total * keepRatio);
    }

    private boolean fillBoard(int row, int col) {
        if (row == size) return true;
        int nextRow = (col == size - 1) ? row + 1 : row;
        int nextCol = (col == size - 1) ? 0 : col + 1;
        List<Integer> nums = new ArrayList<>();
        for (int i = 1; i <= size; i++) nums.add(i);
        Collections.shuffle(nums, random);
        for (int num : nums) {
            if (isValid(solution, row, col, num)) {
                solution[row][col] = num;
                if (fillBoard(nextRow, nextCol)) return true;
                solution[row][col] = 0;
            }
        }
        return false;
    }

    private boolean isValid(int[][] board, int row, int col, int num) {
        for (int i = 0; i < size; i++) {
            if (board[row][i] == num || board[i][col] == num) return false;
        }
        int startRow = (row / boxRows) * boxRows;
        int startCol = (col / boxCols) * boxCols;
        for (int r = startRow; r < startRow + boxRows; r++)
            for (int c = startCol; c < startCol + boxCols; c++)
                if (board[r][c] == num) return false;
        return true;
    }

    private void removeClues(int clues) {
        List<int[]> cells = new ArrayList<>();
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++)
                cells.add(new int[]{r, c});
        Collections.shuffle(cells, random);
        int toRemove = size * size - clues;
        for (int i = 0; i < toRemove && i < cells.size(); i++) {
            puzzle[cells.get(i)[0]][cells.get(i)[1]] = 0;
        }
    }

    private void copyBoard(int[][] src, int[][] dst) {
        for (int r = 0; r < size; r++)
            System.arraycopy(src[r], 0, dst[r], 0, size);
    }

    public int getBoxRows() { return boxRows; }
    public int getBoxCols() { return boxCols; }
    public int getSize()    { return size; }
}