

/*
javac -d bin src/taller6/*.java
java -cp bin taller6.Main
*/

import java.util.*;
import get.*;
import post.*;
import ui.*;
import net.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.concurrent.*;

public class Main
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
		Server server = null;
		Cliente cliente = null;
		Thread mainThread = null;
		Thread secondThread = null;
		if(args.length<1)
			return;
		if(args[0].equals("Server"))
		{
			server = new Server(10000);
			mainThread = new Thread( server);	
		}			
		else if(args[0].equals("Cliente"))
		{
			SwingUtilities.invokeLater( () ->		
			{
				App app = new App("EXAMEN");			
			});		
			while(true)
			{					
				try{Thread.sleep(5000);}catch(Exception e){e.printStackTrace();}
			}	
		}
		else if(args[0].equals("Both"))
		{			
			server = new Server(10000);
			mainThread =  new Thread( server);					
			mainThread.start();	
			SwingUtilities.invokeLater( () ->		
			{
				App app = new App("EXAMEN");			
			});		
			while(true)
			{					
				try{Thread.sleep(5000);}catch(Exception e){e.printStackTrace();}
			}	
				
			
				
		}		
		
		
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



  

