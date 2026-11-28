import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class HomeScreen {
    private String diff = "3";
    
    public HomeScreen() {
        JFrame screenHome = new JFrame("Welcome");
        screenHome.setSize(500, 400);
        screenHome.getContentPane().setBackground(new Color(0, 119, 190));
        screenHome.setLayout(null);
        screenHome.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel opening = new JLabel("WELCOME TO QUIZZER!");
        opening.setFont(new Font("Verdana", Font.BOLD, 20));
        opening.setForeground(Color.WHITE);
        opening.setBounds(110, 25, 300, 50);
        screenHome.add(opening);

        JLabel title = new JLabel("<html>Choose a game mode and difficulty (default is 3): <html>");
        title.setFont(new Font("Verdana", Font.BOLD, 15));
        title.setForeground(Color.WHITE);
        title.setBounds(40, 40, 420, 100);
        screenHome.add(title);

        String[] diffs = {"1", "2", "3", "4", "5", "6", "7"};
        JComboBox<String> difficulty = new JComboBox<>(diffs);
        difficulty.setBounds(220, 110, 60, 20);
        difficulty.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                diff = (String) difficulty.getSelectedItem();
            }
        });
        difficulty.setSelectedIndex(2);
        screenHome.add(difficulty);

        JButton practice = new JButton("Solo");
        practice.setBounds(175, 150, 150, 50);
        practice.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                screenHome.dispose();
                new PracticeGame(Integer.parseInt(diff));
            }
        });
        screenHome.add(practice);

        JButton multiplayer = new JButton("Multiplayer");
        multiplayer.setBounds(175, 220, 150, 50);
        multiplayer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                screenHome.dispose();
                new Game(Integer.parseInt(diff)); 
            }
        });
        screenHome.add(multiplayer);

        screenHome.setVisible(true);
    } 

    public static void main(String[] args) {
        new HomeScreen();
    }
}