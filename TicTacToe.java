import java.util.*;

/**
 * TicTacToe - single-file Java console game.
 * Modes:
 *  1) Player vs Player
 *  2) Player vs Computer [Easy (random) | Hard (unbeatable Minimax)]
 *
 * Run:
 *   javac TicTacToe.java
 *   java TicTacToe
 */
public class TicTacToe {

    private static final char EMPTY = ' ';
    private static final char X = 'X';
    private static final char O = 'O';

    private final char[] board = new char[9];  // indices 0..8 (we’ll show 1..9 to user)
    private final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        new TicTacToe().run();
    }

    private void run() {
        Arrays.fill(board, EMPTY);
        System.out.println("=== Tic-Tac-Toe (Java) ===");
        int mode = askMode();
        if (mode == 1) playPvp();
        else playCpu();
        System.out.println("Thanks for playing!");
    }

    private int askMode() {
        while (true) {
            System.out.println("Choose mode:");
            System.out.println("1) Player vs Player");
            System.out.println("2) Player vs Computer");
            System.out.print("> ");
            String s = in.nextLine().trim();
            if (s.equals("1")) return 1;
            if (s.equals("2")) return 2;
            System.out.println("Invalid option. Try again.\n");
        }
    }

    private void playPvp() {
        char current = X;
        while (true) {
            printBoard();
            System.out.println("Player " + current + " — choose a cell (1-9):");
            int cell = readHumanMove();
            makeMove(cell, current);

            if (hasWon(current)) {
                printBoard();
                System.out.println("Player " + current + " wins!");
                break;
            }
            if (isDraw()) {
                printBoard();
                System.out.println("It's a draw!");
                break;
            }
            current = (current == X) ? O : X;
        }
    }

    private void playCpu() {
        char human = chooseMarker();
        char cpu = (human == X) ? O : X;
        int difficulty = chooseDifficulty(); // 1 easy, 2 hard

        char current = X; // X always goes first
        while (true) {
            printBoard();
            if (current == human) {
                System.out.println("Your turn (" + human + "). Choose a cell (1-9):");
                int cell = readHumanMove();
                makeMove(cell, human);
                if (hasWon(human)) {
                    printBoard();
                    System.out.println("You win! 🎉");
                    break;
                }
            } else {
                System.out.println("Computer's turn (" + cpu + ")...");
                int move = (difficulty == 1) ? randomMove() : bestMove(cpu, human);
                makeMove(move, cpu);
                if (hasWon(cpu)) {
                    printBoard();
                    System.out.println("Computer wins! 🤖");
                    break;
                }
            }

            if (isDraw()) {
                printBoard();
                System.out.println("It's a draw!");
                break;
            }
            current = (current == X) ? O : X;
        }
    }

    private char chooseMarker() {
        while (true) {
            System.out.print("Do you want to be X (go first) or O (go second)? [X/O]: ");
            String s = in.nextLine().trim().toUpperCase();
            if (s.equals("X")) return X;
            if (s.equals("O")) return O;
            System.out.println("Please enter X or O.\n");
        }
    }

    private int chooseDifficulty() {
        while (true) {
            System.out.println("Difficulty:");
            System.out.println("1) Easy (random)");
            System.out.println("2) Hard (unbeatable)");
            System.out.print("> ");
            String s = in.nextLine().trim();
            if (s.equals("1")) return 1;
            if (s.equals("2")) return 2;
            System.out.println("Invalid option.\n");
        }
    }

    // ---- Input / Output helpers ----

    private void printBoard() {
        System.out.println();
        for (int i = 0; i < 9; i++) {
            char c = (board[i] == EMPTY) ? Character.forDigit(i + 1, 10) : board[i];
            System.out.print(" " + c + " ");
            if (i % 3 != 2) System.out.print("|");
            if (i % 3 == 2 && i < 8) System.out.println("\n---+---+---");
        }
        System.out.println("\n");
    }

    private int readHumanMove() {
        while (true) {
            System.out.print("> ");
            String s = in.nextLine().trim();
            if (s.length() == 1 && Character.isDigit(s.charAt(0))) {
                int cell = s.charAt(0) - '0'; // 1..9
                if (cell >= 1 && cell <= 9 && board[cell - 1] == EMPTY) {
                    return cell;
                }
            }
            System.out.println("Invalid move. Pick an empty cell (1-9).");
        }
    }

    private void makeMove(int cell1to9, char player) {
        board[cell1to9 - 1] = player;
    }

    // ---- Game logic ----

    private boolean isDraw() {
        for (char c : board) if (c == EMPTY) return false;
        return !(hasWon(X) || hasWon(O));
    }

    private boolean hasWon(char p) {
        int[][] wins = {
            {0,1,2}, {3,4,5}, {6,7,8}, // rows
            {0,3,6}, {1,4,7}, {2,5,8}, // cols
            {0,4,8}, {2,4,6}           // diags
        };
        for (int[] w : wins) {
            if (board[w[0]] == p && board[w[1]] == p && board[w[2]] == p) return true;
        }
        return false;
    }

    private int randomMove() {
        List<Integer> empties = new ArrayList<>();
        for (int i = 0; i < 9; i++) if (board[i] == EMPTY) empties.add(i + 1);
        return empties.get(new Random().nextInt(empties.size()));
    }

    // ---- Minimax with alpha-beta pruning (unbeatable) ----

    private int bestMove(char ai, char human) {
        int bestCell = -1;
        int bestScore = Integer.MIN_VALUE;

        for (int i = 0; i < 9; i++) {
            if (board[i] == EMPTY) {
                board[i] = ai;
                int score = minimax(false, ai, human, Integer.MIN_VALUE, Integer.MAX_VALUE);
                board[i] = EMPTY;
                if (score > bestScore) {
                    bestScore = score;
                    bestCell = i + 1;
                }
            }
        }
        return bestCell;
    }

    private int minimax(boolean isMaximizing, char ai, char human, int alpha, int beta) {
        // Terminal checks
        if (hasWon(ai)) return +10;
        if (hasWon(human)) return -10;
        if (isFull()) return 0;

        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < 9; i++) {
                if (board[i] == EMPTY) {
                    board[i] = ai;
                    int val = minimax(false, ai, human, alpha, beta);
                    board[i] = EMPTY;
                    best = Math.max(best, val);
                    alpha = Math.max(alpha, best);
                    if (beta <= alpha) break; // prune
                }
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < 9; i++) {
                if (board[i] == EMPTY) {
                    board[i] = human;
                    int val = minimax(true, ai, human, alpha, beta);
                    board[i] = EMPTY;
                    best = Math.min(best, val);
                    beta = Math.min(beta, best);
                    if (beta <= alpha) break; // prune
                }
            }
            return best;
        }
    }

    private boolean isFull() {
        for (char c : board) if (c == EMPTY) return false;
        return true;
    }
}
