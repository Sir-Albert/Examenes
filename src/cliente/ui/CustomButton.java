package cliente.ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class CustomButton extends JButton
{
    private String text;
    private int textsize;
	
    private Color original;
    private Color original_clicked;
    private Color original_entered;
	
    private Color color_def;
    private Color color_clicked;
    private Color color_entered;
    
    public CustomButton(String text, Font font, Color color_def, Color color_entered, Color color_clicked)
    {
        super(text);
        this.text = text ;
		
        this.original = color_def;
        this.original_clicked = color_entered;
        this.original_entered = color_clicked;
		
        this.color_def = color_def;
        this.color_entered = color_entered;
        this.color_clicked = color_clicked;
        
        setFont(font);
        setBackground(this.color_def); 
        setOpaque(true);           
        setBorderPainted(false); 
        setFocusPainted(false);
        
        addMouseListener(new java.awt.event.MouseAdapter() 
        {
            public void mouseExited(java.awt.event.MouseEvent evt) {
                setBackground(CustomButton.this.color_def); // Usa el color actual
            }	
            public void mouseMoved(java.awt.event.MouseEvent evt) {
                setBackground(CustomButton.this.color_entered); 
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                setBackground(CustomButton.this.color_entered); 
            }		
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                setBackground(CustomButton.this.color_entered); 
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                setBackground(CustomButton.this.color_clicked); 
            }
        });
    }

    // ¡NUEVO MÉTODO! Permite cambiar el color base dinámicamente sin romper el hover
    public void setColors(Color color_def,Color color_entered,Color color_clicked) 
	{
        this.color_def = color_def;
        this.color_entered = color_entered;
        this.color_clicked = color_clicked;
        setBackground(this.color_def);
    }
	
    public void restoreColors() 
	{    
		this.color_def = original;
        this.color_entered = original_clicked;
        this.color_clicked = original_entered;
        setBackground(this.color_def);
    }
}