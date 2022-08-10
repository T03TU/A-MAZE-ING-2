package maze;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
/**
 *
 * @author Toetu Fatu Lafoai
 */
public class MenuPanel extends JPanel {
    private final JButton playButton;
    private final JButton quitButton;
    private final ImageIcon gif;
    private final JLabel animation;
    MenuPanel(){
        super();
        setBackground(Color.BLACK);
        playButton = new JButton(" Start ");
        playButton.setFont(new Font("Algerian", Font.BOLD,30));
        playButton.setBounds(100, 125, 300, 50);
        playButton.setForeground(Color.yellow);
        playButton.setBorder(BorderFactory.createLineBorder(Color.YELLOW));
        playButton.setBackground(Color.BLACK);
        quitButton = new JButton(" Quit ");
        quitButton.setFont(new Font("Algerian", Font.BOLD,30));
        quitButton.setBounds(100, 275, 300, 50);
        quitButton.setForeground(Color.yellow);
        quitButton.setBorder(BorderFactory.createLineBorder(Color.YELLOW));
        quitButton.setBackground(Color.BLACK);
        animation = new JLabel();
        gif = new ImageIcon("./resources/giphy.gif");
        animation.setIcon(gif);
        this.setLayout(new BorderLayout());
        animation.add(playButton);
        animation.add(quitButton);
        this.add(animation);
    }
    
    public void addActionListener(ActionListener listener){
        playButton.addActionListener(listener);
        quitButton.addActionListener(listener);
    }
}
