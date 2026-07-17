import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.Scanner;

public class SudokuSolverApp {

    // ==========================================
    // 1. MAIN DRIVER PROGRAM
    // ==========================================
    public static void main(String[] args) {
        // String representation of the puzzle grid using 0s as empty blocks
        String puzzleData = 
            "7 0 2 0 5 0 6 0 0\n" +
            "0 0 0 0 0 3 0 0 0\n" +
            "1 0 0 0 0 9 5 0 0\n" +
            "8 0 0 0 0 0 0 9 0\n" +
            "0 4 3 0 0 0 7 5 0\n" +
            "0 9 0 0 0 0 0 0 8\n" +
            "0 0 9 7 0 0 0 0 1\n" +
            "0 0 0 2 0 0 0 0 0\n" +
            "0 0 4 0 6 0 3 0 2\n";

        SudokuBoard board = new SudokuBoard();
        ByteArrayInputStream inputStream = new ByteArrayInputStream(puzzleData.getBytes());
        
        System.out.println("--- Loading Sudoku Board Config ---");
        if (board.readFromStream(inputStream)) {
            System.out.println("Initial Layout Validated. Running Solvers...\n");
            
            if (board.solve()) {
                System.out.println("--- Solution Found! ---");
                board.print(System.out);
            } else {
                System.out.println("Error: Board configuration has no possible solutions.");
            }
        } else {
            System.out.println("Parse Error: Invalid matrix characters or out-of-bounds data.");
        }
    }

    // ==========================================
    // 2. SUDOKU BOARD OBJECT CLASS
    // ==========================================
    public static class SudokuBoard {
        private int[][] grid;

        // Default Constructor
        public SudokuBoard() {
            this.grid = new int[9][9];
        }

        // Overloaded Array Matrix Initialization Constructor
        public SudokuBoard(int[][] grid) {
            this.grid = new int[9][9];
            for (int i = 0; i < 9; i++) {
                System.arraycopy(grid[i], 0, this.grid[i], 0, 9);
            }
        }

        // Reads the board from an incoming stream sequence
        public boolean readFromStream(InputStream input) {
            this.grid = new int[9][9];
            Scanner scanner = new Scanner(input);

            for (int row = 0; row < 9; ++row) {
                for (int col = 0; col < 9; ++col) {
                    if (!scanner.hasNextInt()) {
                        return false;
                    }

                    int value = scanner.nextInt();
                    if (value < 0 || value > 9) {
                        return false;
                    }

                    grid[row][col] = value;
                }
            }
            return true;
        }

        // Solves the internal grid using structural pointer steps
        public boolean solve() {
            return solveFrom(0, 0);
        }

        // Evaluates move logic safety manually against board parameters
        public boolean isValidMove(int row, int col, int value) {
            return value >= 1 && value <= 9 && isSafe(row, col, value);
        }

        // Emits output buffer matrix out to requested stream targets
        public void print(OutputStream output) {
            PrintWriter writer = new PrintWriter(output);
            for (int row = 0; row < 9; ++row) {
                for (int col = 0; col < 9; ++col) {
                    writer.print(grid[row][col]);
                    if (col != 8) {
                        writer.print(' ');
                    }
                }
                writer.println();
            }
            writer.flush();
        }

        // Backtracking engine logic sequence loop
        private boolean solveFrom(int row, int col) {
            if (row == 9) {
                return true;
            }

            int nextRow = row;
            int nextCol = col + 1;
            if (nextCol == 9) {
                nextRow += 1;
                nextCol = 0;
            }

            if (grid[row][col] != 0) {
                return solveFrom(nextRow, nextCol);
            }

            for (int value = 1; value <= 9; ++value) {
                if (!isSafe(row, col, value)) {
                    continue;
                }

                grid[row][col] = value;
                if (solveFrom(nextRow, nextCol)) {
                    return true;
                }
                grid[row][col] = 0; // Backtracking step back
            }

            return false;
        }

        // Consolidated check block constraints validation rule
        private boolean isSafe(int row, int col, int value) {
            return !isInRow(row, value) && 
                !isInCol(col, value) && 
                !isInBox(row - row % 3, col - col % 3, value);
        }

        private boolean isInRow(int row, int value) {
            for (int col = 0; col < 9; ++col) {
                if (grid[row][col] == value) {
                    return true;
                }
            }
            return false;
        }

        private boolean isInCol(int col, int value) {
            for (int row = 0; row < 9; ++row) {
                if (grid[row][col] == value) {
                    return true;
                }
            }
            return false;
        }

        private boolean isInBox(int boxStartRow, int boxStartCol, int value) {
            for (int row = boxStartRow; row < boxStartRow + 3; ++row) {
                for (int col = boxStartCol; col < boxStartCol + 3; ++col) {
                    if (grid[row][col] == value) {
                        return true;
                    }
                }
            }
            return false;
        }
    }
}