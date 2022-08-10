/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package maze;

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
 * @author OEM
 */
public class PauseScreen extends JPanel {
    private final JButton RESUME;
    private final JButton QUIT;
    private final JLabel background;
    private final ImageIcon gif;
    
    PauseScreen(){
        super();
        //Background------------------------------------------------------------
        //Buttons---------------------------------------------------------------
        RESUME = new JButton("Resume");
        RESUME.setFont(new Font("Forte", Font.BOLD,40));
        RESUME.setBounds(175, 125, 300, 100);
        RESUME.setForeground(Color.WHITE);
        RESUME.setBackground(Color.BLACK);
        RESUME.setBorder(BorderFactory.createLineBorder(Color.MAGENTA));
        QUIT = new JButton("Quit to menu");
        QUIT.setFont(new Font("Forte", Font.BOLD,40));
        QUIT.setBounds(175, 275, 300, 100);
        QUIT.setBackground(Color.WHITE);
        QUIT.setBackground(Color.BLACK);
        QUIT.setBorder(BorderFactory.createLineBorder(Color.MAGENTA));
        gif = new ImageIcon("./resources/pause.gif");
        background = new JLabel();
        background.setIcon(gif);
        background.add(RESUME);
        background.add(QUIT);
        add(background, BorderLayout.CENTER);
    }
    public void addActionListener(ActionListener l){
        RESUME.addActionListener(l);
        QUIT.addActionListener(l);
    }
}
