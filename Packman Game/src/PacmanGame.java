import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

// Food
class Food {
    private int row, col;
    private boolean eaten = false;

    public Food(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public boolean isEaten() { return eaten; }
    public void eat() { eaten = true; }
}

// GameBoard
class GameBoard {
    private char[][] grid;
    private ArrayList<Food> foods = new ArrayList<>();

    private static final String[] LAYOUT = {
            "###########",
            "#.........#",
            "#.##.#.##.#",
            "#.........#",
            "#.#.###.#.#",
            "#.........#",
            "#.##.#.##.#",
            "#.........#",
            "###########"
    };

    public GameBoard() {
        grid = new char[LAYOUT.length][];
        for (int r = 0; r < LAYOUT.length; r++) {
            grid[r] = LAYOUT[r].replace('.', ' ').toCharArray();
        }
    }

    public int getRows() { return grid.length; }
    public int getCols() { return grid[0].length; }

    public boolean isWall(int r, int c) {
        return grid[r][c] == '#';
    }


    public void addFood(Food f) { foods.add(f); }

        public boolean eatFoodAt(int r, int c) {
        for (Food f : foods) {
            if (!f.isEaten() && f.getRow() == r && f.getCol() == c) {
                f.eat();
                return true;
            }
        }
        return false;
    }

    public boolean allFoodEaten() {
        for (Food f : foods) {
            if (!f.isEaten()) return false;
        }
        return true;
    }

    private boolean hasFoodAt(int r, int c) {
        for (Food f : foods) {
            if (!f.isEaten() && f.getRow() == r && f.getCol() == c) return true;
        }
        return false;
    }

    public void display(Pacman p, ArrayList<Ghost> ghosts) {
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                char ch = grid[r][c];
                if (hasFoodAt(r, c)) ch = '.';
                for (Ghost g : ghosts) {
                    if (g.getRow() == r && g.getCol() == c) ch = 'G';
                }
                if (p.getRow() == r && p.getCol() == c) ch = 'P';
                System.out.print(ch + " ");
            }
            System.out.println();
        }
    }
}

// Pacman
class Pacman {
    private int row, col, score = 0;

    public Pacman(int row, int col) {
        this.row = row;
        this.col = col;
    }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getScore() { return score; }
    public void move(int dr, int dc, GameBoard board) {
        int newR = row + dr;
        int newC = col + dc;
        if (!board.isWall(newR, newC)) {
            row = newR;
            col = newC;
            if (board.eatFoodAt(row, col)) {
                score += 10;
            }
        }
    }
}

// Ghost
class Ghost {
    private int row, col;
    private Random rand = new Random();

    public Ghost(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }

    public void move(GameBoard board) {
        int[][] dirs = { {-1, 0}, {1, 0}, {0, -1}, {0, 1} };
        for (int tries = 0; tries < 10; tries++) {
            int[] d = dirs[rand.nextInt(4)];
            int newR = row + d[0];
            int newC = col + d[1];
            if (!board.isWall(newR, newC)) {
                row = newR;
                col = newC;
                return;
            }
        }
    }
}

//  (main class)
public class PacmanGame {
    private GameBoard board;
    private Pacman pacman;
    private ArrayList<Ghost> ghosts = new ArrayList<>();
    private String state = "RUNNING";


    public PacmanGame() {
        board = new GameBoard();
        pacman = new Pacman(7, 5);
        ghosts.add(new Ghost(1, 1));
        ghosts.add(new Ghost(1, 9));


        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                boolean free = !board.isWall(r, c);
                boolean pacHere = (r == pacman.getRow() && c == pacman.getCol());
                boolean ghostHere = false;
                for (Ghost g : ghosts) {
                    if (g.getRow() == r && g.getCol() == c) ghostHere = true;
                }
                if (free && !pacHere && !ghostHere) {
                    board.addFood(new Food(r, c));
                }
            }
        }
    }

    private boolean pacmanCaught() {
        for (Ghost g : ghosts) {
            if (g.getRow() == pacman.getRow() && g.getCol() == pacman.getCol()) {
                return true;
            }
        }
        return false;
    }


    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
        for (int i = 0; i < 2; i++) System.out.println();
    }

    private void draw() {
        clearScreen();
        System.out.println(" PACMAN ");
        board.display(pacman, ghosts);
        System.out.println("Score: " + pacman.getScore());
        System.out.println("State: " + state);
    }

    public void play() {
        Scanner sc = new Scanner(System.in);

        while (state.equals("RUNNING")) {
            draw();
            System.out.print("Move (W/A/S/D, Q = quit): ");
            String input = sc.nextLine().trim().toLowerCase();

            if (input.equals("q")) {
                System.out.println("You quit the game. Final score: " + pacman.getScore());
                sc.close();
                return;
            }

            switch (input) {
                case "w": pacman.move(-1, 0, board); break;
                case "s": pacman.move(1, 0, board); break;
                case "a": pacman.move(0, -1, board); break;
                case "d": pacman.move(0, 1, board); break;
                default: continue;
            }

            if (pacmanCaught()) {
                state = "GAME OVER";
            } else if (board.allFoodEaten()) {
                state = "WON";
            } else {
                for (Ghost g : ghosts) g.move(board);
                if (pacmanCaught()) state = "GAME OVER";
            }
        }

        draw();
        if (state.equals("WON")) {
            System.out.println("You ate all the food. YOU WIN!");
        } else {
            System.out.println("A ghost caught you. GAME OVER!");
        }
        sc.close();
    }

    public static void main(String[] args) {
        PacmanGame game = new PacmanGame();
        game.play();
    }
}