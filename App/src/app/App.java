package app;
 
import javax.swing.*;
 
/**
 *
 * @author EDEN COMPUTERS
 */
public class App{
  
    public static void main(String[] args){
        
        final String GAME_NAME = "Faseeh The Great ki Game";
        JFrame app = new JFrame(GAME_NAME);
        Panel game = new Panel();
        app.add(game);
        app.pack();
        
        app.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        app.setLocationRelativeTo(null);
        app.setResizable(false);
        app.setVisible(true);
        
    }
    
}