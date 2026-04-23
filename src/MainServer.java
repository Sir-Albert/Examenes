

/*
javac -d bin src/taller6/*.java
java -cp bin taller6.Main
*/
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;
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
		String rutaRelativa = "submissions/current";
        Path ruta = Paths.get(rutaRelativa);

        // Comprobar si existe, si no, crearla
        if (!Files.exists(ruta)) {
            try {
                // createDirectories crea todas las carpetas padre necesarias si no existen
                Files.createDirectories(ruta);
                System.out.println("Directorio creado exitosamente: " + ruta.toString());
            } catch (IOException e) {
                System.err.println("Fallo al crear el directorio: " + e.getMessage());
            }
        } 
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
	
		server = new Server(10000);
		mainThread = new Thread( server);	
	
		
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



  

