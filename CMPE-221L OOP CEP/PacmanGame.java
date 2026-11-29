import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
public class PacmanGame {
    static final int size = 5;
    public static void main(String [] args) {
        Scanner sc = new Scanner(System.in);
        Random rand = new Random();
        Pacman pacman = new Pacman(0,0);
        List<Ghost> ghosts = new ArrayList<>();
        ghosts.add(new Ghost(4,4));
        ghosts.add(new Ghost(4,0));
        List<Food> foods = new ArrayList<>();
        GameBoard board = new GameBoard(size,pacman,ghosts,foods);
        board.addWall(2,2);
        board.addWall(1,3);
        for(int x=0; x<size; x++){
            for(int y=0; y<size; y++){
                if(!board.isWall(x,y)&& !pacman.isAt(x,y) && !board.isGhostAt(x,y)){
                    board.addFood(new Food(x,y));}}}
        System.out.println("Pacman Game");
        System.out.println("P= Pacman, G = ghost, # = Wall, . = Food");
        while(true){
            board.clearScreen();
            board.print();
            System.out.println("Score: "+pacman.getScore()+ "  || State: RUNNING");
            System.out.println("Move W, S, D, A or press Q to Quit:");
            String move = sc.next();
            if (move.equals("Q") || (move.equals("q"))){
                System.out.println("Game exited."+"\n"+"Final Score: "+pacman.getScore());
                break;}
            int nextX = pacman.getX();
            int nextY = pacman.getY();
            if (move.equalsIgnoreCase("W")) nextY--;
            else if (move.equalsIgnoreCase("S")) nextY++;
            else if (move.equalsIgnoreCase("D")) nextX++;
            else if (move.equalsIgnoreCase("A")) nextX--;
            else{System.out.println("Invalid move! Press Enter to continue.");
                sc.nextLine(); sc.nextLine(); continue;}
            if(!board.isInside(nextX, nextY)){
                System.out.println("You are outside the grid!Press Enter to continue.");
                sc.nextLine(); continue;}
            if(board.isWall(nextX,nextY)){
                System.out.println("Wall Ahead! Press Enter to continue.");
                sc.nextLine(); continue;}
            pacman.moveTo(nextX, nextY);
            board.moveGhosts(rand);
            Food food = board.getFoodAt(nextX, nextY);
            if (food != null){
                food.eat();
                pacman.addScore();
                System.out.println("Food eaten!"+"\n"+"Your score: "+pacman.getScore());}
            if (board.isGhostAt(pacman.getX(),pacman.getY())){
                System.out.println("The Ghost got you!"+"\n"+"Game Over!"+"\n"+"Final Score: "+ pacman.getScore());
                break;}
            if(board.allFoodEaten()){
                System.out.println("You Win!"+"\n"+"Final score: "+pacman.getScore());
                break;}}
        sc.close();}}
class Position{
    private int x;
    private int y;
    public Position(int x, int y) {this.x = x;this.y = y;}
    public int getX() {return x;}
    public int getY() {return y;}
    public void set(int x, int y){this.x =x; this.y = y; }}
class Pacman{
    private final Position position;
    private int score =0;
    public Pacman(int x, int y){
        this.position = new Position(x,y);}
    public int getX() {return position.getX();}
    public int getY() {return position.getY();}
    public boolean isAt(int x, int y){return position.getX() == x && position.getY() == y;}
    public int getScore(){return score;}
    public int addScore(){return score++;}
    public void moveTo(int x, int y){position.set(x,y);}}
class Ghost{
    private final Position position;
    public Ghost(int x, int y) {
        this.position = new Position(x, y);}
    public int getX() {return position.getX();}
    public int getY() {return position.getY();}
    public boolean isAt(int px, int py){return position.getX() == px && position.getY() == py;}
    public void move(GameBoard board, Random rand){
        int nx = position.getX();
        int ny = position.getY();
        int choice = rand.nextInt(4);
        if(choice==0) ny--;
        else if (choice== 1) ny++;
        else if (choice== 2) nx--;
        else {nx++;}
        if (board.isInside(nx,ny) && !board.isWall(nx,ny)){position.set(nx,ny);}}}
class Food{
    private final Position position;
    private boolean eaten = false;
    public Food(int x, int y){
        this.position = new Position(x,y);}
    public  int getX(){return position.getX();}
    public int getY() {return position.getY();}
    public boolean isAt(int x, int y){return position.getX() == x && position.getY() == y;}
    public boolean isEaten(){return eaten;}
    public void eat(){eaten = true;}}
class GameBoard{
    private final int size;
    private final boolean[][] walls;
    private final Pacman pacman;
    private final List<Ghost> ghosts;
    private final List<Food> foods;
    public GameBoard(int size, Pacman pacman, List<Ghost> ghosts, List<Food> foods){
        this.size = size;
        this.walls = new boolean[size][size];
        this.pacman = pacman;
        this.ghosts = ghosts;
        this.foods = foods;}
    public void addWall(int x, int y){
        walls[x][y] = true;}
    public void addFood(Food food){foods.add(food);}
    public boolean isInside(int x, int y){return x>=0 && x<size && y>=0 && y<size;}
    public boolean isWall(int x, int y){return walls[x][y];}
    public boolean isGhostAt(int x, int y){
        for (Ghost g: ghosts){
            if(g.isAt(x,y)){return true;}}
        return false;}
    public Food getFoodAt(int x, int y){
        for (Food f: foods){
            if(!f.isEaten() && f.isAt(x,y)){return f;}}
        return null;}
    public boolean allFoodEaten(){
        for (Food f: foods){
            if(!f.isEaten()){return false;}}
        return true;}
    public void moveGhosts(Random rand){
        for(Ghost g: ghosts){g.move(this,rand);}}
    public void print(){
        for (int y=0; y<size; y++){
            for(int x=0; x<size; x++){
                char cell = ' ';
                if (getFoodAt(x,y)!=null) cell = '.';
                if (walls[x][y]) cell = '#';
                if (isGhostAt(x,y)) cell = 'G';
                if (pacman.isAt(x,y)) cell = 'P';
                System.out.print(cell + " ");}
            System.out.println();}}
    // clearScreen() method works in IntelliJ IDEA terminal
    public void clearScreen(){
        System.out.print("\033[H\033[2J");
        System.out.flush();}}
