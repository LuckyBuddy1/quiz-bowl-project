import java.io.*;
import java.net.*;
import java.util.*;

/**
 * QuizBowlServer is the main server for the Multiplayer mode of the game.
 * It sends messages to the Game clients that serve as GUIs for players. 
 * It evaluates the logic of evaluating answers and most of the back-end.
 */
public class QuizBowlServer {
    /**Variable for the client and server's port number*/
    private static final int PORT = 12345;
    /**Tracks the player clients in the game*/
    private static ArrayList<ClientHandler> clients = new ArrayList<>();
    /**Array that contains every word in the displayed question */
    private static String[] wordsInTossup;
    /**String that stores the answer to the tossup*/
    private static String tossupAnswer;
    /**boolean that tracks if the tossup has finished displaying*/
    private static boolean textFinishedReading = false;
    /**integer that tracks the position of the powermark*/
    private static int powermark;
    /**integer that tracks the current index in the question*/
    private static int currentIndex = 0;
    /**boolean that tracks if the question is being read*/
    private static boolean isQuestionActive = false;
    /**ClientHandler that tracks the behaviors of the buzzer to the client*/
    private static ClientHandler activeBuzzer = null;
    /**Thread that conveys information from the Server to the Client*/
    private static Thread streamThread;
    /**integer that tracks how many questions have been read*/
    private static int questionCount = 0;
    /**Timer that tracks the amount of time has passed after the end of the question, used to track if the question went dead*/
    private static Timer deadQuestionTimer;
    /**Timer that tracks the amount of time (normally 10 seconds) after the player has buzzed before taking their answer*/
    private static Timer playerAnswerTimer;
    /**ArrayList that contains the Category objects for each of the twenty questions, in a certain distribution*/
    private static ArrayList<Category> catsT = new ArrayList<>();
    /**boolean that tracks if the game has started*/
    private static boolean gameStarted = false;
    /**boolean that tracks if team A cannot buzz*/
    private static boolean teamALockedOut = false;
    /**boolean that tracks if team B cannot buzz*/
    private static boolean teamBLockedOut = false;
    /**boolean that tracks if someone buzzed at the end of the question*/
    private static boolean isEndOfQuestionBuzz = false;
    /**int that tracks what difficulty the questions will be set to*/
    private static int difficulty = 3;

    /**Main method that runs the server
     * Creates the server and begins the listening for clients on the PORT through the Threads
     * gets the distribution of categories
     * sets the difficulty based on the dropdown
     * prints out actions in the server
     */
    public static void main(String[] args) {
        System.out.println("[SERVER] Starting Quiz Bowl Server on port " + PORT + "...");

        catsT.add(new Category("History", "American%20History"));
        catsT.add(new Category("History", "European%20History"));
        catsT.add(new Category("History", "World%20History"));
        catsT.add(new Category("History", "Ancient%20History"));

        catsT.add(new Category("Literature", "American%20Literature"));
        catsT.add(new Category("Literature", "British%20Literature"));
        catsT.add(new Category("Literature", "European%20Literature"));
        catsT.add(new Category("Literature", "World%20Literature"));

        catsT.add(new Category("Science", "Biology"));
        catsT.add(new Category("Science", "Chemistry"));
        catsT.add(new Category("Science", "Physics"));
        catsT.add(new Category("Science", "Other%20Science"));

        catsT.add(new Category("Fine%20Arts", "Visual%20Fine%20Arts"));
        catsT.add(new Category("Fine%20Arts", "Auditory%20Fine%20Arts"));
        catsT.add(new Category("Fine%20Arts", "Other%20Fine%20Arts"));

        catsT.add(new Category("Religion"));
        catsT.add(new Category("Mythology"));
        catsT.add(new Category("Philosophy"));
        catsT.add(new Category("Social%20Science"));
        catsT.add(new Category("Geography"));
        Collections.shuffle(catsT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            
            while (clients.size() < 2) {
                Socket socket = serverSocket.accept();
                String assignedTeam;
                if (clients.isEmpty()) {
                    assignedTeam = "A";
                }
                else {
                    assignedTeam = "B";
                }
                ClientHandler client = new ClientHandler(socket, assignedTeam);
                clients.add(client);
                new Thread(client).start();
                System.out.println("[SERVER] Team " + assignedTeam + " connected.");
            }

            System.out.println("[SERVER] Both players ready. Requesting difficulty selection...");
            broadcast("STATUS:Connected! Initializing game content...");

        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**sets the difficulty for the questions
     * @param newDiff   value to set the difficulty to when calling the QBReader API*/
    public static synchronized void setDifficulty(int newDiff) {
        if (gameStarted) {
            return;
        }
        difficulty = newDiff;
        System.out.println("[SERVER] Difficulty synchronized to: " + difficulty);
        if (clients.size() == 2 && !gameStarted) {
            gameStarted = true;
            loadNextQuestion();
        }
    }
    /**Handles "buzzerrace" logic and who buzzed first
     * 
     * @param player    ClientHandler object, representing the actions that a player takes being communicated between the server and client
     */
    public static synchronized void handleBuzzRequest(ClientHandler player) {
        if (player.getTeam().equals("A") && teamALockedOut) {
            player.sendMessage("SYSTEM_MSG:You are locked out of this question!");
            return;
        }
        if (player.getTeam().equals("B") && teamBLockedOut) {
            player.sendMessage("SYSTEM_MSG:You are locked out of this question!");
            return;
        }

        if (isQuestionActive && activeBuzzer == null) {
            isQuestionActive = false;
            isEndOfQuestionBuzz = textFinishedReading;
            activeBuzzer = player;
            
            broadcast("LOCK_FOR_BUZZ:" + player.getTeam() + ":" + currentIndex);
            player.sendMessage("ALLOW_ANSWER");
            System.out.println("[GAME] Team " + player.getTeam() + " locked the buzzer.");
            playerAnswerTimer = new Timer();
            playerAnswerTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    synchronized (QuizBowlServer.class) {
                        if (activeBuzzer != null) {
                            System.out.println("[GAME] Team " + activeBuzzer.getTeam() + " timed out!");
                            handleAnswerSubmission(activeBuzzer, ""); 
                        }
                    }
                }
            }, 10000);
        }
        else {
            player.sendMessage("BUZZ_DENIED");
        }
    }

    /**handles the logic for the result of checking the given answer to the answer using the CheckAnswer class
     * can enabled Correct, Prompt (in which the user will be given another change to respond), and Wrong results, with those states being displayed on the screen
     * 
     * @param player    ClienHandler representing the actions that the user undergoes being communicated to the server
     * @param givenAnswer   String object representing what the user submitted as their answer
     */
    public static synchronized void handleAnswerSubmission(ClientHandler player, String givenAnswer) {
        if (activeBuzzer != player || tossupAnswer == null) {
            return;
        }

        if (playerAnswerTimer != null) {
            playerAnswerTimer.cancel();
            playerAnswerTimer = null;
        }

        String displayAnswer = tossupAnswer.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ");
        String result = CheckAnswer.validate(givenAnswer, displayAnswer);

        if (result.equals("Correct")) {
            Boolean isPower;
            if (currentIndex <= powermark) {
                isPower = true;
            }
            else {
                isPower = false;
            }
            broadcast("ANSWER_RESULT:CORRECT:" + player.getTeam() + ":" + displayAnswer + ":" + isPower);
            resetForNextQuestion();
        }
        else if (result.equals("Prompt")) {
            player.sendMessage("ALLOW_PROMPT");
            playerAnswerTimer = new Timer();
            playerAnswerTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    synchronized (QuizBowlServer.class) {
                        if (activeBuzzer != null) {
                            System.out.println("[GAME] Team " + activeBuzzer.getTeam() + " timed out on prompt!");
                            handleAnswerSubmission(activeBuzzer, "");
                        }
                    }
                }
            }, 10000);
        }
        else {
            if (player.getTeam().equals("A")) {
                teamALockedOut = true;
            }
            else if (player.getTeam().equals("B")) {
                teamBLockedOut = true;
            }
            boolean applyNegPenalty = !isEndOfQuestionBuzz;
            broadcast("ANSWER_RESULT:WRONG:" + player.getTeam() + ":" + displayAnswer + ":" + applyNegPenalty);
            activeBuzzer = null;

            if (teamALockedOut && teamBLockedOut) {
                broadcast("REVEAL_DEAD_QUESTION:" + displayAnswer);
                resetForNextQuestion();
            }
            else {
                isQuestionActive = true;
                startStreamingWords();
            }
        }
    }

    /**handles NullPointerExceptions with the tossup answer if the server is too slow, and completely displays the answer to the question when used */
    public static synchronized void skipQuestion() {
        if (tossupAnswer == null || !isQuestionActive) {
            System.out.println("No question to skip");
            return;
        }
        String displayAnswer = tossupAnswer.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ");
        broadcast("REVEAL_DEAD_QUESTION:" + displayAnswer);
        resetForNextQuestion();
    }

    /**broadcasts if the game is over after all 20 tossups have been heard
     * fetches the next tossup using the categories in catsT by use of the QBReaderTossup class
     * resets all state-based boolean variables
    */
    public static void loadNextQuestion() {
        if (questionCount >= 20) {
            broadcast("GAME_OVER:");
            return;
        }
        isQuestionActive = false;
        tossupAnswer = null;
        textFinishedReading = false;
        isEndOfQuestionBuzz = false;

        System.out.println("[GAME] Querying QBReader API for next tossup...");
        
        QBReaderTossup t = new QBReaderTossup(catsT.get(questionCount).getCat(), catsT.get(questionCount).getSubCat(), difficulty);
        questionCount++;
        String rawQuestionText = t.getQuestion();
        tossupAnswer = t.getAnswer();
        String questionText = rawQuestionText.replaceAll("<[^>]*>", " ");
        
        wordsInTossup = questionText.split("\\s+");
        powermark = wordsInTossup.length;

        for (int i = 0; i < wordsInTossup.length; i++) {
            if (wordsInTossup[i].contains("(*)")) {
                powermark = i;
                break;
            }
        }

        currentIndex = 0;
        activeBuzzer = null;
        teamALockedOut = false;
        teamBLockedOut = false;
        isQuestionActive = true;
        
        broadcast("NEW_QUESTION_READY");
        startStreamingWords();
    }

    /**displays the words in the question at the desired rate
     * tracks whether the question went dead
     */
    private static void startStreamingWords() {
        if (streamThread != null && streamThread.isAlive()) {
            streamThread.interrupt();
        }

        streamThread = new Thread(new Runnable() {
            @Override
            public void run() {
                if (wordsInTossup == null) {
                    return;
                }
                try {
                    while (currentIndex < wordsInTossup.length && isQuestionActive) {
                        broadcast("STREAM_WORD:" + wordsInTossup[currentIndex]);
                        currentIndex++;
                        Thread.sleep(210);
                    }
                    if (currentIndex >= wordsInTossup.length && isQuestionActive) {
                        textFinishedReading=true;
                        broadcast("TEXT_COMPLETE"); 

                        deadQuestionTimer = new Timer();
                        
                        deadQuestionTimer.schedule(new TimerTask() {
                            @Override
                            public void run() {
                                if (isQuestionActive) { 
                                    isQuestionActive = false;
                                    broadcast("TIME_EXPIRED");
                                }
                                
                            }
                        }, 3000); 
                    }
                } catch (InterruptedException e) {
                }
            }
        });
        streamThread.start();
    }

    /**resets the status variables for the next question
    */
    private static void resetForNextQuestion() {
        isQuestionActive = false;
        activeBuzzer = null;
        if (playerAnswerTimer != null) {
            playerAnswerTimer.cancel();
            playerAnswerTimer = null;
        }
    }

    /**broadcasts the message that the server wants to the clients*/
    public static void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    /**cancels the timer after the dead tossup*/
    public static void cancelDeadTimer() {
        if (deadQuestionTimer != null) {
        deadQuestionTimer.cancel();
        deadQuestionTimer = null;
    }
}
    /**class that handles interaction with the client and the variety of calls*/
    static class ClientHandler implements Runnable {
        private Socket socket;
        private String team;
        private PrintWriter out;
        private BufferedReader in;

        /**creates the object that the client will interact along witht the server with
         * 
         * @param socket    the socket that creates the connection to the client
         * @param team     the team of the client "A" or "B"
        */
        public ClientHandler(Socket socket, String team) {
            this.socket = socket;
            this.team = team;
        }

        /** @return the team of the client
        */
        public String getTeam() {
            return team;
        }

        /** handles the logic for communicating between the server and client
         */
        @Override
        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                
                out.println("ASSIGN_TEAM:" + team);

                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    if (inputLine.equals("REQUEST_BUZZ")) {
                        QuizBowlServer.cancelDeadTimer();
                        QuizBowlServer.handleBuzzRequest(this);
                    }
                    else if (inputLine.startsWith("SET_DIFFICULTY:")) {
                        int chosenDiff = Integer.parseInt(inputLine.split(":")[1]);
                        QuizBowlServer.setDifficulty(chosenDiff);
                    }
                    else if (inputLine.startsWith("SUBMIT_ANSWER:")) {
                        String answer = inputLine.substring(14);
                        QuizBowlServer.handleAnswerSubmission(this, answer);
                    }
                    else if (inputLine.equals("REQUEST_NEXT")) {
                        QuizBowlServer.loadNextQuestion();
                    }
                    else if (inputLine.equals("REQUEST_SKIP")) {
                        QuizBowlServer.skipQuestion();
                    }
                }
            }
            catch (IOException e) {
                System.out.println("[SERVER] Team " + team + " disconnected.");
            }
        }

        /**send a message on the server
         * 
         * @param message   the message to be displayed on the server
         */
        public void sendMessage(String message) {
            if (out != null) {
                out.println(message);
            }
        }
    }
}