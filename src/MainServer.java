

/*
javac -d bin src/taller6/*.java
java -cp bin taller6.Main
*/

import java.util.*;
import server.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.concurrent.*;

public class MainServer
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
		Thread mainThread = null;
	
		if(args[0].equals("Server"))
		{
			server = new Server(10000);
			mainThread = new Thread( server);	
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



  

