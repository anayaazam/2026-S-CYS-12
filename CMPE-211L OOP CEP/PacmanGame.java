import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;
public class PacmanGame {
    enum State { PLAYING, WIN, LOSS }
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean keepPlaying = true;
        System.out.println("----------------------------------");
        System.out.println("   WELCOME TO PAC-MAN GAME");
        System.out.println("-----------------------------------");
        System.out.println("P = Pacman, G = Ghost, # = Wall");
        System.out.println(". = Food, O = Power Pellet");
        System.out.println("Move using W, A, S, D. Press Q to Quit.");
        while (keepPlaying) {
            String[] mazeLayout = {
                    "###############",
                    "#O...........O#",
                    "#.###.###.###.#",
                    "#.............#",
                    "#.###.#.#.###.#",
                    "#.....#.#.....#",
                    "###.#.###.#.###",
                    "#...#.....#...#",
                    "#.#.#.###.#.#.#",
                    "#.#.......#.#.#",
                    "###.#######.###",
                    "#.............#",
                    "#.###.###.###.#",
                    "#O...........O#",
                    "###############"};
            Maze maze = new Maze(mazeLayout);
            Pacman pacman = new Pacman(1, 1);
            List<Ghost> ghosts = new ArrayList<>();
            ghosts.add(new Ghost(13, 13));
            ghosts.add(new Ghost(13, 1));
            List<Food> foods = new ArrayList<>();
            GameBoard board = new GameBoard(pacman, ghosts, foods, maze);
            // Put food on every open path
            for (int y = 0; y < maze.getHeight(); y++) {
                for (int x = 0; x < maze.getWidth(); x++) {
                    char cell = maze.cellAt(x, y);
                    if (cell == '.' || cell == 'O') {
                        boolean isPowerPellet = (cell == 'O');
                        board.addFood(new Food(x, y, isPowerPellet));}}}
            board.clearScreen();
            board.print();
            System.out.println("\nPress ENTER to start this round...");
            scanner.nextLine();
            State currentState = State.PLAYING;
            int powerModeMovesLeft = 0;
            // THE MAIN GAME
            while (currentState == State.PLAYING) {
                board.clearScreen();
                board.print();
                System.out.println("Score: " + pacman.getScore() + "  ||  State: PLAYING");
                if (powerModeMovesLeft > 0) {
                    System.out.println("POWER MODE! Ghosts are vulnerable for " + powerModeMovesLeft + " moves.");}
                System.out.print("Move: ");
                String userInput = scanner.next();
                // Check if user wants to quit
                if (userInput.equalsIgnoreCase("Q")) {
                    System.out.println("Game exited.\nFinal Score: " + pacman.getScore());
                    scanner.close();
                    return;}
                int nextX = pacman.getX();
                int nextY = pacman.getY();
                if (userInput.equalsIgnoreCase("W")) nextY--;
                else if (userInput.equalsIgnoreCase("S")) nextY++;
                else if (userInput.equalsIgnoreCase("D")) nextX++;
                else if (userInput.equalsIgnoreCase("A")) nextX--;
                else continue;
                if (board.isWall(nextX, nextY)) continue;
                pacman.moveTo(nextX, nextY);
                Food food = board.getFoodAt(nextX, nextY);
                if (food != null) {
                    food.eat();
                    if (food.isPowerPellet()) {
                        pacman.addScore(50);
                        powerModeMovesLeft = 10;
                    } else {
                        pacman.addScore(10);}}
                if (board.allFoodEaten()) {
                    currentState = State.WIN;
                    break;}
                // MOVE THE GHOSTS
                if (powerModeMovesLeft > 0) {
                    board.moveGhostsFrightened();
                    powerModeMovesLeft--;
                } else {
                    board.moveGhostsSmart(pacman);}
                if (board.isGhostAt(pacman.getX(), pacman.getY())) {
                    if (powerModeMovesLeft > 0) {
                        board.eatGhostsAt(pacman.getX(), pacman.getY());
                        pacman.addScore(200);
                    } else {
                        currentState = State.LOSS;
                        break;}}
                board.updateGhostTimers();}
            // GAME OVER SCREEN
            board.clearScreen();
            board.print();
            if (currentState == State.WIN) {
                System.out.println("Congratulations! You cleared the maze!\nFinal Score: " + pacman.getScore());
            } else {
                System.out.println("The Ghost got you!\nGame Over!\nFinal Score: " + pacman.getScore());}
            System.out.print("\nDo you want to play again? (Y/N): ");
            String playAgainChoice = scanner.next();
            scanner.nextLine(); // consume the leftover newline so the next "Press ENTER" prompt works
            if (!playAgainChoice.equalsIgnoreCase("Y")) {
                keepPlaying = false;
                System.out.println("Thank you for playing!");}}
        scanner.close();}}
class Position {
    private int x;
    private int y;
    public Position(int x, int y) { this.x = x; this.y = y; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void set(int x, int y) { this.x = x; this.y = y; }}
class Maze {
    private final String[] layout;
    public Maze(String[] layout) { this.layout = layout; }
    public int getHeight() { return layout.length; }
    public int getWidth() { return layout[0].length(); }
    public char cellAt(int x, int y) { return layout[y].charAt(x); }
    public boolean isWall(int x, int y) {
        if (y < 0 || y >= layout.length || x < 0 || x >= layout[0].length()) {
            return true;}
        return layout[y].charAt(x) == '#';}}
class Pacman {
    private final Position position;
    private int score = 0;
    public Pacman(int x, int y) { this.position = new Position(x, y); }
    public int getX() { return position.getX(); }
    public int getY() { return position.getY(); }
    public int getScore() { return score; }
    public boolean isAt(int x, int y) { return position.getX() == x && position.getY() == y; }
    public void addScore(int points) { this.score += points; }
    public void moveTo(int x, int y) { position.set(x, y); }}
class Ghost {
    private final Position position;
    private final Position startPosition;
    private boolean isVisible = true;
    private int respawnTimer = 0;
    public Ghost(int x, int y) {
        this.position = new Position(x, y);
        this.startPosition = new Position(x, y);}
    public int getX() { return position.getX(); }
    public int getY() { return position.getY(); }
    public boolean isVisible() { return isVisible; }
    public boolean isAt(int px, int py) {
        return isVisible && position.getX() == px && position.getY() == py;
    }
    public void getEaten() {
        this.isVisible = false;
        this.respawnTimer = 7;
        this.position.set(startPosition.getX(), startPosition.getY());}
    public void updateTimer() {
        if (!isVisible) {
            respawnTimer--;
            if (respawnTimer <= 0) {
                isVisible = true;}}}
    // SMART AI: BFS PATHFINDING
    public void moveSmart(Pacman pacman, GameBoard board) {
        if (!isVisible) return;
        // Directions: Up, Down, Left, Right
        int[] moveX = {0, 0, -1, 1};
        int[] moveY = {-1, 1, 0, 0};
        boolean[][] visited = new boolean[board.getMazeHeight()][board.getMazeWidth()];
        Position[][] parent = new Position[board.getMazeHeight()][board.getMazeWidth()];
        Queue<Position> queue = new LinkedList<>();
        queue.add(new Position(this.getX(), this.getY()));
        visited[this.getY()][this.getX()] = true;
        Position target = null;
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (current.getX() == pacman.getX() && current.getY() == pacman.getY()) {
                target = current;
                break;}
            for (int i = 0; i < 4; i++) {
                int nextX = current.getX() + moveX[i];
                int nextY = current.getY() + moveY[i];
                if (!board.isWall(nextX, nextY) && !visited[nextY][nextX]) {
                    visited[nextY][nextX] = true;
                    parent[nextY][nextX] = current;
                    queue.add(new Position(nextX, nextY));}}}
        if (target != null) {
            Position step = target;
            while (parent[step.getY()][step.getX()] != null &&
                    !(parent[step.getY()][step.getX()].getX() == this.getX() &&
                            parent[step.getY()][step.getX()].getY() == this.getY())) {
                step = parent[step.getY()][step.getX()];
            }
            this.position.set(step.getX(), step.getY());}}
    public void moveRandom(GameBoard board) {
        if (!isVisible) return;
        int[] moveX = {0, 0, -1, 1};
        int[] moveY = {-1, 1, 0, 0};
        int validMoves = 0;
        int[] validX = new int[4];
        int[] validY = new int[4];
        for (int i = 0; i < 4; i++) {
            int nextX = this.getX() + moveX[i];
            int nextY = this.getY() + moveY[i];
            if (!board.isWall(nextX, nextY)) {
                validX[validMoves] = moveX[i];
                validY[validMoves] = moveY[i];
                validMoves++;}}
        if (validMoves > 0) {
            int randomChoice = (int) (Math.random() * validMoves);
            this.position.set(this.getX() + validX[randomChoice], this.getY() + validY[randomChoice]);}}}
class Food {
    private final Position position;
    private boolean eaten = false;
    private final boolean isPowerPellet;
    public Food(int x, int y, boolean isPowerPellet) {
        this.position = new Position(x, y);
        this.isPowerPellet = isPowerPellet;}
    public int getX() { return position.getX(); }
    public int getY() { return position.getY(); }
    public boolean isEaten() { return eaten; }
    public boolean isPowerPellet() { return isPowerPellet; }
    public boolean isAt(int x, int y) { return position.getX() == x && position.getY() == y; }
    public void eat() { eaten = true; }}
class GameBoard {
    private final Pacman pacman;
    private final List<Ghost> ghosts;
    private final List<Food> foods;
    private final Maze maze;
    public GameBoard(Pacman pacman, List<Ghost> ghosts, List<Food> foods, Maze maze) {
        this.pacman = pacman;
        this.ghosts = ghosts;
        this.foods = foods;
        this.maze = maze;}
    public int getMazeHeight() { return maze.getHeight(); }
    public int getMazeWidth() { return maze.getWidth(); }
    public void addFood(Food food) { foods.add(food); }
    public boolean isWall(int x, int y) { return maze.isWall(x, y); }
    public boolean isGhostAt(int x, int y) {
        for (Ghost g : ghosts) {
            if (g.isAt(x, y)) return true;}
        return false;}
    public Food getFoodAt(int x, int y) {
        for (Food f : foods) {
            if (!f.isEaten() && f.isAt(x, y)) return f;}
        return null;}
    public boolean allFoodEaten() {
        for (Food f : foods) {
            if (!f.isEaten()) return false;}return true;}
    public void moveGhostsSmart(Pacman pacman) {
        for (Ghost g : ghosts) { g.moveSmart(pacman, this); }
    }
    public void moveGhostsFrightened() {
        for (Ghost g : ghosts) { g.moveRandom(this); }
    }
    // Eats only the ghost(s) actually standing at (x, y), not every ghost on the board
    public void eatGhostsAt(int x, int y) {
        for (Ghost g : ghosts) {
            if (g.isAt(x, y)) g.getEaten();}}
    public void updateGhostTimers() {
        for (Ghost g : ghosts) { g.updateTimer(); }
    }
    public void print() {
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                char cell = maze.cellAt(x, y);
                if (cell == '.' || cell == 'O') {
                    Food f = getFoodAt(x, y);
                    if (f == null) { cell = ' '; }
                    else if (f.isPowerPellet()) { cell = 'O';}
                    else { cell = '.'; }}
                boolean drawGhost = false;
                for (Ghost g : ghosts) {
                    if (g.isVisible() && g.getX() == x && g.getY() == y) {
                        drawGhost = true;
                        break;}}
                if (drawGhost) cell = 'G';
                if (pacman.isAt(x, y)) cell = 'P';
                System.out.print(cell + " ");}
            System.out.println();}}
    void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();}}