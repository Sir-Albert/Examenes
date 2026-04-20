

/*
javac -d bin src/taller6/*.java
java -cp bin taller6.Main
*/

import java.util.*;
import cliente.ui.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.concurrent.*;

public class MainCliente
{
    public static void main(String []args)
    {   
		try
        {         
            //CARGAR INTERFAZ DE SISTEMA
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            //REVERTIR
            //UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        }
        catch(Exception error)
        {
            System.out.println(error);
        }  
	

		SwingUtilities.invokeLater( () ->		
		{
			App app = new App("EXAMEN");			
		});		
		while(true)
		{					
			try{Thread.sleep(5000);}catch(Exception e){e.printStackTrace();}
	
		}
	
	}
}



  

