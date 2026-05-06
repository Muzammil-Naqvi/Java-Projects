package oops;
public class MazeGame extends Game implements Scorable{

    // # is wall
    // ' ' is empty space
    // S is the starting point
    // E is the ending point
    // player can move in ' ' areas

    private char[][] easyMap;
    private char[][] hardMap;
    private char[][] chosen = new char[6][6];
    private String difficulty = "easy";
    private boolean exitReached;

    int playerRow;
    int playerCol;

    public void initialize(){
        
        easyMap = new char[][] {
            {'#','#','#','#','#','#'},
            {'#','S',' ',' ','#','#'},
            {'#',' ','#',' ','#','#'},
            {'#',' ',' ',' ',' ','#'},
            {'#',' ',' ','#','E','#'},
            {'#','#','#','#','#','#'}
        };

        // 2 hardcoded maps

        hardMap = new char[][] {
            {'#','#','#','#','#','#'},
            {'#','S','#','E',' ','#'},
            {'#',' ',' ','#',' ','#'},
            {'#',' ',' ','#',' ','#'},
            {'#','#',' ',' ',' ','#'},
            {'#','#','#','#','#','#'}
        };
    }

    public MazeGame() {
        initialize();
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public char[][] getBoard(){
        return chosen;
    }

    @Override
    public void startGame() {
        startGame(difficulty.equals("easy"));
    }

    public void startGame(boolean isEasy){
        exitReached = false;

        if(isEasy){
            difficulty = "easy";
        } else {
            difficulty = "hard";
        }

        if(isEasy){
            for(int x = 0; x < 6; x++)
                for(int y = 0; y < 6; y++)
                    chosen[x][y] = easyMap[x][y];
        } else {
            for(int x = 0; x < 6; x++)
                for(int y = 0; y < 6; y++)
                    chosen[x][y] = hardMap[x][y];
        }

        chosen[1][1] = 'P';
        playerRow = 1;
        playerCol = 1;
        currentScore = 0;
    }

    public void move(String direction){
        if(direction.equals("UP")){
            if(chosen[playerRow-1][playerCol] == '#') return;
            chosen[playerRow][playerCol] = ' ';
            playerRow--;
            if(chosen[playerRow][playerCol] == 'E') exitReached = true;
            else chosen[playerRow][playerCol] = 'P';
            currentScore++;
        }
        else if(direction.equals("DOWN")){
            if(chosen[playerRow+1][playerCol] == '#') return;
            chosen[playerRow][playerCol] = ' ';
            playerRow++;
            if(chosen[playerRow][playerCol] == 'E') exitReached = true;
            else chosen[playerRow][playerCol] = 'P';
            currentScore++;
        }
        else if(direction.equals("RIGHT")){
            if(chosen[playerRow][playerCol+1] == '#') return;
            chosen[playerRow][playerCol] = ' ';
            playerCol++;
            if(chosen[playerRow][playerCol] == 'E') exitReached = true;
            else chosen[playerRow][playerCol] = 'P';
            currentScore++;
        }
        else if(direction.equals("LEFT")){
            if(chosen[playerRow][playerCol-1] == '#') return;
            chosen[playerRow][playerCol] = ' ';
            playerCol--;
            if(chosen[playerRow][playerCol] == 'E') exitReached = true;
            else chosen[playerRow][playerCol] = 'P';
            currentScore++;
        }
    }

    boolean isExitReached(){
        return exitReached;
    }

    @Override
    public void saveScore(String username){
        System.out.println("Score saved for " + username);
    }
}
