import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.*;
import javax.swing.*;

/**creates the GUI for each of the client's side of the Multiplayer Game
 * displays all point information, and runs the whole game to the user
 */

public class Game extends JFrame {
    /**tracks the score of A using a Scoring object*/
    private Scoring scoreA = new Scoring();
    /**tracks the score of B using a Scoring object*/
    private Scoring scoreB = new Scoring();
    /**JLabel that displays the scores that A has*/
    private JLabel aScoreLabel;
    /**JLabel that displays the scores that B has*/
    private JLabel bScoreLabel;
    /**JLabel that displays the point total that A has*/
    private JLabel ptnLabelA;
    /**JLabel that displays the point total that B has*/
    private JLabel ptnLabelB;
    /**JTextField that can be altered to enter the answer */
    private JTextField answer;
    /**JTextArea that displays the tossup, one word at a time, along with the answer at the end*/
    private JTextArea tossup;
    /**JFrame for the GUI of the client */
    private JFrame frame;
    /**JButton for buzzing */
    private JButton buzz;
    /**JButton for moving to the next question */
    private JButton next;
    /**int that tracks the chosen diffculty for the questions */
    private int chosenDiff;
    /**Socket object that tracks the socket of the Client */
    private Socket socket;
    /**PrintWriter object that interacts with the server outside*/
    private PrintWriter serverOut;
    /**BufferedReader object that interacts with the server inwardly */
    private BufferedReader serverIn;
    /**String that tracks the team that should be analysed for scoring*/
    private String analyticalTeamDesignation = ""; 
    /**boolean that tracks whether it is this team's time to answer the question
     */
    private boolean isMyTurnToAnswer = false;

    /**Creates the GUI for the client-side game
     * creates the ActionListener logic for the next button, buzz button, space bar, and answer entering
     * sets the frame visible after creation
     */
    public Game(int diff) {
        chosenDiff = diff;

        frame = new JFrame();
        frame.setTitle("Quiz Bowl Game - Multiplayer");
        frame.setSize(600, 500);
        frame.getContentPane().setBackground(new Color(0, 119, 190));
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel aPanel = new JPanel();
        aPanel.setBounds(50, 390, 150, 50);
        aScoreLabel = new JLabel("Score: 0");
        aScoreLabel.setFont(new Font("Verdana", Font.BOLD, 12));
        ptnLabelA = new JLabel("P/T/N: 0/0/0");
        ptnLabelA.setFont(new Font("Verdana", Font.BOLD, 12));
        aPanel.add(aScoreLabel);
        aPanel.add(ptnLabelA);
        frame.add(aPanel);

        JPanel bPanel = new JPanel();
        bPanel.setBounds(379, 390, 150, 50);
        bScoreLabel = new JLabel("Score: 0");
        bScoreLabel.setFont(new Font("Verdana", Font.BOLD, 12));
        ptnLabelB = new JLabel("P/T/N: 0/0/0");
        ptnLabelB.setFont(new Font("Verdana", Font.BOLD, 12));
        bPanel.add(bScoreLabel);
        bPanel.add(ptnLabelB);
        frame.add(bPanel);

        tossup = new JTextArea();
        tossup.setFont(new Font("Verdana", Font.PLAIN, 13));
        tossup.setBounds(50, 90, 480, 220);
        tossup.setLineWrap(true);
        tossup.setWrapStyleWord(true);
        tossup.setEditable(false);
        frame.add(tossup);

        answer = new JTextField();
        answer.setFont(new Font("Verdana", Font.PLAIN, 12));
        answer.setBounds(190, 330, 200, 30);
        answer.setEditable(false);
        frame.add(answer);

        buzz = new JButton("BUZZ");
        buzz.setFont(new Font("Verdana", Font.BOLD, 12));
        buzz.setBounds(240, 370, 100, 40);
        frame.add(buzz);

        next = new JButton("NEXT");
        next.setFont(new Font("Verdana", Font.BOLD, 12));
        next.setBounds(50, 25, 100, 40);
        next.setEnabled(false);
        frame.add(next);

        buzz.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (serverOut != null) {
                    serverOut.println("REQUEST_BUZZ");
                }
            }
        });

        Action spaceBuzzAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (buzz.isEnabled() && serverOut != null) {
                    serverOut.println("REQUEST_BUZZ");
                }
            }
        };
        JPanel contentPane = (JPanel) frame.getContentPane();
        contentPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke("SPACE"), "spaceBuzz"
        );
        contentPane.getActionMap().put("spaceBuzz", spaceBuzzAction);

        answer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isMyTurnToAnswer && serverOut != null) {
                    String submissionText = answer.getText().trim();
                    if (!submissionText.isEmpty()) {
                        serverOut.println("SUBMIT_ANSWER:" + submissionText);
                    }
                }
            }
        });

        next.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (serverOut != null) {
                    next.setEnabled(false);
                    serverOut.println("REQUEST_NEXT");
                }
            }
        });

        frame.setVisible(true);
        connectToServer();
    }

    /**Connects the Client to the server in order to hear directives*/
    private void connectToServer() {
        try {
            socket = new Socket("localhost", 12345);
            serverOut = new PrintWriter(socket.getOutputStream(), true);
            serverOut.println("SET_DIFFICULTY:" + chosenDiff);
            serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            new Thread(() -> {
                try {
                    String serverResponse;
                    while ((serverResponse = serverIn.readLine()) != null) {
                        processIncomingCommand(serverResponse);
                    }
                } catch (IOException e) {
                    tossup.append("\n[Connection lost from Quiz Bowl Server]");
                }
            }).start();

        } catch (IOException e) {
            tossup.setText("Could not establish connection to the server.\nEnsure that QuizBowlServer is running.");
        }
    }

    /**method that decides what to do after processing directives from the server after communicating information
     * this includes starting a new question, printing the words of the question, assigning teams, accepting, prompting, and denying answers, and ending the game
    @param cmd  the command that the Server sends to the Client
    */
    private void processIncomingCommand(String cmd) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (cmd.startsWith("ASSIGN_TEAM:")) {
                    analyticalTeamDesignation = cmd.split(":")[1];
                    frame.setTitle("Quiz Bowl Game - Team " + analyticalTeamDesignation);
                    
                }
                else if (cmd.equals("NEW_QUESTION_READY")) {
                    tossup.setText("");
                    answer.setText("");
                    answer.setEditable(false);
                    next.setEnabled(false);
                    buzz.setEnabled(true);
                    isMyTurnToAnswer = false;
                    
                }
                else if (cmd.startsWith("STREAM_WORD:")) {
                    String word = cmd.substring(12);
                    tossup.append(word + " ");
                    frame.repaint();
                    
                }
                else if (cmd.startsWith("LOCK_FOR_BUZZ:")) {
                    String[] segments = cmd.split(":");
                    String teamWhoBuzzed = segments[1];
                    tossup.append("(#"+ teamWhoBuzzed + ")");
                    buzz.setEnabled(false);
                    
                }
                else if (cmd.equals("ALLOW_ANSWER")) {
                    isMyTurnToAnswer = true;
                    answer.setEditable(true);
                    answer.requestFocus();
                    
                }
                else if (cmd.equals("ALLOW_PROMPT")) {
                    tossup.append("\n[PROMPT]");
                    if (isMyTurnToAnswer) {
                        answer.setEditable(true);
                        answer.requestFocus();
                    }
                    
                }
                else if (cmd.equals("BUZZ_DENIED") || cmd.startsWith("SYSTEM_MSG:")) {
                    String errorMsg;
                        if (cmd.contains(":")) {
                            errorMsg = cmd.split(":")[1];
                        }
                        else {
                            errorMsg = "Buzzer lock failed! Too slow.";
                        }
                    JOptionPane.showMessageDialog(frame, errorMsg);
                }
                else if (cmd.startsWith("GAME_OVER:")) {
                    String finalResult;
                    if (scoreA.getScore() > scoreB.getScore()) {
                        finalResult = "Team A Wins! Final Score: " + scoreA.getScore() + " to " + scoreB.getScore();
                    }
                    else if (scoreB.getScore() > scoreA.getScore()) {
                        finalResult = "Team B Wins! Final Score: " + scoreB.getScore() + " to " + scoreA.getScore();
                    }
                    else {
                        finalResult = "It's a Tie! Score: " + scoreA.getScore() + " to " + scoreB.getScore();
                    }
                    tossup.setText("\n\n\t=== MATCH COMPLETE ===\n\n\t" + finalResult);
                    buzz.setEnabled(false);
                    next.setEnabled(false);
                    answer.setEnabled(false);
                }
                else if (cmd.startsWith("ANSWER_RESULT:")) {
                    String[] segments = cmd.split(":");
                    String state = segments[1];
                    String team = segments[2];
                    String trueAnswer = segments[3];
                    boolean powerValue = Boolean.parseBoolean(segments[4]);

                    if (state.equals("CORRECT")) {
                        if (team.equals("A")) {
                            if (powerValue) {
                                scoreA.power();
                            }
                            else {
                                scoreA.ten();
                            }
                        }
                        else {
                            if (powerValue) {
                                scoreB.power();
                            }
                            else {
                                scoreB.ten();
                            }
                        }
                        String pointsAdded = powerValue ? "POWER - 15" : "TEN - 10";
                        tossup.setText(tossup.getText().replace("\n\n[PROMPT]", ""));
                        tossup.append("\n\n[ANSWER] - " + trueAnswer + "\n\t" + pointsAdded);
                        
                        answer.setText("");
                        answer.setEditable(false);
                        next.setEnabled(true);
                    } else {
                        boolean isQuestionDead = !powerValue;
                        if (team.equals("A")) {
                            scoreA.neg(isQuestionDead);
                        }
                        else {
                            scoreB.neg(isQuestionDead);
                        }
                        
                        if (team.equals(analyticalTeamDesignation)) {
                            answer.setText("");
                            answer.setEditable(false);
                            isMyTurnToAnswer = false;
                        }
                        if (!team.equals(analyticalTeamDesignation)) {
                            buzz.setEnabled(true);
                        }
                    }
                    updateScores();
                    
                }
                else if (cmd.startsWith("REVEAL_DEAD_QUESTION:")) {
                    String displayAnswer = cmd.substring(21);
                    tossup.append("\n\n[ANSWER] - " + displayAnswer);
                    next.setEnabled(true);
                    buzz.setEnabled(false);
                    answer.setEditable(false);
                    
                }
                else if (cmd.equals("TIME_EXPIRED")) {
                    if (serverOut != null) {
                        serverOut.println("REQUEST_SKIP");
                    }
                }
            }
        });
    }

    /**updates the scores for player A and B when needed */
    private void updateScores() {
        aScoreLabel.setText("A Score: " + scoreA.getScore());
        bScoreLabel.setText("B Score: " + scoreB.getScore());
        ptnLabelA.setText(scoreA.getPTN());
        ptnLabelB.setText(scoreB.getPTN());
        frame.repaint();
    }
}