

/*
javac -d bin src/taller6/*.java
java -cp bin taller6.Main
*/

import java.util.*;
import get.*;
import post.*;
import ui.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;

public class Main
{
    public static void main(String []args)
    {   
		
	
		ExamDTO exa = new ExamDTO("ExamenA.json");
		System.out.printf("%s",exa);	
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
			App app = new App(exa.getTitle(),exa);
			
		});
	
		Thread mainThread = null;
		if(args.length<1)
			return;
		if(args[0].equals("Server"))	
			mainThread = new Thread( new Server(10000) );			
		else if(args[0].equals("Cliente"))
			mainThread = new Thread( new Cliente("1229948","127.0.0.1",10000) );
		if(mainThread == null)
			return;
		mainThread.start();
		try
		{
			mainThread.join();
		}
		catch(InterruptedException error)
		{
			error.printStackTrace();
		}
	}
}



  

