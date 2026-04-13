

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
			cliente = new Cliente("1229948","127.0.0.1",10000);
			mainThread = new Thread( cliente);
		}
		else if(args[0].equals("Both"))
		{			
			server = new Server(10000);
			cliente = new Cliente("1229948","127.0.0.1",10000);
			Exchanger<String> exchanger = cliente.getExchange();
			mainThread =  new Thread( server);			
			secondThread =  new Thread( cliente);		
			
			
			mainThread.start();
			secondThread.start();			
			
	
			ExamDTO exa = new ExamDTO("ExamenA.json");
			//System.out.printf("%s",exa);	
		
		
			SwingUtilities.invokeLater( () ->		
			{
				App app = new App(exa.getTitle(),exa,exchanger);
				
			});
			
			
			try
			{
				mainThread.join();
				secondThread.join();
			}
			catch(InterruptedException error)
			{
				error.printStackTrace();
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



  

