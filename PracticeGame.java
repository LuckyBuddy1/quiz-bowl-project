import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import javax.swing.Action;
import javax.swing.AbstractAction;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;

public class PracticeGame extends JFrame {
    private Scoring scoreA = new Scoring();
    private JLabel aScoreLabel;
    private JLabel ptnLabelA;
    private JTextField answer;
    private int i = 0;
    private Timer timer;
    private Timer timer2;
    private JTextArea tossup;
    private int cycleCount;
    private int difficulty;
    private String[] wordsInTossup;
    private JFrame frame;
    private JButton buzz;
    private JButton next;
    private boolean buzzed = false; 
    private ArrayList<Category> catsT;
    private String tossupAnswer;
    private String question;
    private int powermark;
    private int promptCount = 0;
    
    public PracticeGame(int diff) {
        catsT = new ArrayList<>();
        tossups();
        cycleCount = 1;
        difficulty = diff;
        frame = new JFrame();
        frame.setTitle("Quiz Bowl Game - Solo");
        frame.setSize(600,600);
        frame.getContentPane().setBackground(new Color(0, 119, 190));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);
        
        JPanel aPanel = new JPanel();
        aPanel.setBounds(225, 390, 150, 50);
        aScoreLabel = new JLabel("Score: 0");
        aScoreLabel.setFont(new Font("Verdana", Font.BOLD, 12));
        ptnLabelA = new JLabel("P/T/N: 0/0/0");
        ptnLabelA.setFont(new Font("Verdana", Font.BOLD, 12));
        aPanel.add(aScoreLabel);
        aPanel.add(ptnLabelA);
        frame.add(aPanel);

        tossup = new JTextArea();
        tossup.setText("");
        tossup.setBounds(48, 30, 500, 270);
        tossup.setLineWrap(true);
        tossup.setWrapStyleWord(true);
        tossup.setEditable(false);
        tossup.setFont(new Font("Verdana", Font.BOLD, 13));
        frame.add(tossup);
        
        answer = new JTextField();
        answer.setBounds(150, 330, 300, 30);
        answer.setFont(new Font("Verdana", Font.BOLD, 13));
        frame.add(answer);
        
        frame.setVisible(true);

        buzz = new JButton("BUZZ");
        buzz.setBounds(250, 475, 100, 50);
        frame.add(buzz);

        next = new JButton("Next");
        next.setBounds(500, 520, 80, 30);
        frame.add(next);

        tossupLoading(catsT.get(0).getCat(), catsT.get(0).getSubCat(), difficulty);
        
        buzz.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!buzzed) {
                    buzzed = true;
                    if (timer != null) {
                        timer.stop();
                    }

                    tossup.append(" (#) ");

                    timer2 = new Timer(10000, new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            evaluateAnswer();
                        }
                    });
                    timer2.setRepeats(false);
                    timer2.start();

                    for (ActionListener a : answer.getActionListeners()) {
                        answer.removeActionListener(a);
                    }
                    
                    answer.addActionListener(new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            if (timer2 != null && timer2.isRunning()) {
                                timer2.stop();
                            }
                            evaluateAnswer();
                        }
                    });
                }
            }
        });

                // Define an Action that simulates clicking the buzz button locally
        Action spacePracticeBuzzAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Only run if a buzz hasn't happened yet and the button is active
                if (buzz.isEnabled() && !buzzed) {
                    buzzed = true;
                    if (timer != null) {
                        timer.stop();
                    }

                    tossup.append(" (#) ");

                    timer2 = new Timer(10000, new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            evaluateAnswer();
                        }
                    });
                    timer2.setRepeats(false);
                    timer2.start();

                    for (ActionListener a : answer.getActionListeners()) {
                        answer.removeActionListener(a);
                    }
                    
                    answer.addActionListener(new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            if (timer2 != null && timer2.isRunning()) {
                                timer2.stop();
                            }
                            evaluateAnswer();
                        }
                    });
                }
            }
        };

        // Bind the Spacebar key for Practice Mode
        JPanel practicePane = (JPanel) frame.getContentPane();
        practicePane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke("SPACE"), "spacePracticeBuzz"
        );
        practicePane.getActionMap().put("spacePracticeBuzz", spacePracticeBuzzAction);

        next.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                if (timer != null){
                    timer.stop();
                }
                i = 0;
                cycleCount++;
                tossup.setText("");
                if (cycleCount > 20) {
                    tossup.setText("GOOD JOB!");
                    next.setEnabled(false);
                }
                else {
                    tossupLoading(catsT.get(cycleCount - 1).getCat(), catsT.get(cycleCount - 1).getSubCat(), difficulty);
                }
            }
        });
    }
    public void update()
    {
        aScoreLabel.setText("Score: " + scoreA.getScore());
        ptnLabelA.setText("P/T/N: " + scoreA.getPTN());
    }

    public void tossupLoading(String category, String subcat, int diff) {
        next.setEnabled(false);
        QBReaderTossup thing = new QBReaderTossup(category, subcat, diff);
        question = thing.getQuestion();
        tossupAnswer = thing.getAnswer();
        question = question.replaceAll("<[^>]*>", " ");
        question = question.replaceAll("\\s+", " ");
        wordsInTossup = question.split(" ");

        String thingAnswer = tossupAnswer;
        thingAnswer = thingAnswer.replaceAll("<[^>]*>", " ");
        thingAnswer = thingAnswer.replaceAll("\\s+", " ");
        System.out.println(thingAnswer);

        for (int j = 0; j < wordsInTossup.length; j++) {
            if (wordsInTossup[j].equals("(*)")) {
                powermark = j;
            }
        }

        i = 0;
        buzzed = false;
        buzz.setEnabled(true);
        timer = new Timer(210, new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                if (i < wordsInTossup.length){
                    tossup.append(wordsInTossup[i] + " ");
                    frame.repaint();
                    i = i + 1;
                }
                else{
                    timer.stop();
                    Timer endDelay = new Timer(3000, new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            if (!buzzed) {
                                deadQuestion();
                            }
                        }
                    });
                    endDelay.setRepeats(false);
                    endDelay.start();
                }
            }
        });

        timer.start();
    }
    public void tossups() {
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
    }

    private void evaluateAnswer() {
        String isCorrect = CheckAnswer.validate(answer.getText(), tossupAnswer);
        
        if (isCorrect.equals("Correct")) {
            correct();
        } 
        else if (isCorrect.equals("Wrong")) {
            incorrect();
        }
        else if (isCorrect.equals("Prompt")) {
            prompting();
        }
        update();
    }
    private void deadQuestion() {
        if (timer != null) {
            timer.stop();
        }
        
        while (i < wordsInTossup.length) {
            tossup.append(wordsInTossup[i] + " ");
            i++;
        }
        String displayAnswer = tossupAnswer;
        displayAnswer = displayAnswer.replaceAll("<[^>]*>", " ");
        displayAnswer = displayAnswer.replaceAll("\\s+", " ");
        
        tossup.append("\n\n[QUESTION DEAD] - " + displayAnswer);
        next.setEnabled(true);
        frame.repaint();

        buzz.setEnabled(false);
    }
    private void prompting() {
        promptCount++;
        if (promptCount > 2) {
            incorrect();
        }

        tossup.append("\n\n[PROMPT]");

        answer.setText("");
        frame.repaint();

        timer2 = new Timer(10000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                evaluateAnswer();
            }
        });
        timer2.setRepeats(false);
        timer2.start();

        for (ActionListener a : answer.getActionListeners()) {
            answer.removeActionListener(a);
        }

        answer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (timer2 != null && timer2.isRunning()) {
                    timer2.stop();
                }
                tossup.setText(tossup.getText().replace("\n\n[PROMPT]", ""));
                evaluateAnswer();
            }
        });
    }
    private void incorrect() {
        scoreA.neg(false);
        answer.setText("");
        buzzed = false;
        if (timer != null) {
            timer.stop();
        }
            
        while (i < wordsInTossup.length) {
            tossup.append(wordsInTossup[i] + " ");
            i++;
        }
        frame.repaint();
        deadQuestion();
    }
    private void correct() {
        String status;
        if (i <= powermark) {
            scoreA.power();
            status = "\n\n\t                        POWER - 15";
        } else {
            scoreA.ten();
            status = "\n\n\t                          TEN - 10";
        }
        if (timer != null) {
            timer.stop();
        }
        
        while (i < wordsInTossup.length) {
            tossup.append(wordsInTossup[i] + " ");
            i++;
        }

        String displayAnswer = tossupAnswer;
        displayAnswer = displayAnswer.replaceAll("<[^>]*>", " ");
        displayAnswer = displayAnswer.replaceAll("\\s+", " ");
    
        tossup.append("\n\n[ANSWER] - " + displayAnswer);
        tossup.append(status);
        answer.setText("");
        buzzed = false;
        frame.repaint();
        buzz.setEnabled(false);
        next.setEnabled(true);
    }
}

