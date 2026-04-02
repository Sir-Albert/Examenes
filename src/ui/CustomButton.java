
package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder; // <-- Opcional importarlo explícitamente, pero viene en javax.swing.*
import javax.swing.event.*;

public class CustomButton extends JButton
{
		private String text;
		private int textsize;
		private Color color_def;
		private Color color_clicked;
		private Color color_entered;
		

		public CustomButton(String text,Font font, Color color_def,Color color_entered, Color color_clicked)
		{
			super(text);
			this.text = text ;
			this.textsize = textsize;
			this.color_def = color_def;
			this.color_entered =color_entered;
			this.color_clicked = color_clicked;
			
			setFont(font);
			setBackground(this.color_def); 
			setOpaque(true);           // Required on some Look-and-Feels
			setBorderPainted(false); 
			setFocusPainted(false);
			addMouseListener(new java.awt.event.MouseAdapter() 
			{
				public void mouseExited(java.awt.event.MouseEvent evt) {
					setBackground(color_def); 
				}	
				public void mouseMoved(java.awt.event.MouseEvent evt) {
					setBackground(color_entered); 
				}
				public void mouseEntered(java.awt.event.MouseEvent evt) {
					setBackground(color_entered); 
				}		
				public void mouseReleased(java.awt.event.MouseEvent evt) 
				{
					setBackground(color_entered); 
				}
				public void mousePressed(java.awt.event.MouseEvent evt) 
				{
					setBackground(color_clicked); 
				}
			});
		
		}
}