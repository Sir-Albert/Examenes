

package server;

import data.exam.ExamDTO;
import java.util.concurrent.*;
import java.io.*;
import java.net.*;
import java.util.*;

import server.ui.ServerUI;


public class Server implements Runnable
{ 
	//LISTA PARA ALMACENAR LOS CLIENTES CONECTADOS
    private static List<ClientHandler> clientes = new ArrayList<>();
    private static List<ExamDTO> examenes = new ArrayList<>();
    private ServerSocket s_socket;
    private int port;
	private ServerUI serverUI;
    public Server(int port)
    {
        this.port = port;
		examenes.add( new ExamDTO("exams/current/ExamenA.json"));
		examenes.add( new ExamDTO("exams/current/ExamenB.json"));
		examenes.add( new ExamDTO("exams/current/ExamenC.json"));
		serverUI= new ServerUI("EXAMEN",examenes);
    }
    
    public void run()
    {
        ClientHandler tmp;
        try 
        {
			//SERVIDOR
			//ESTABLECER PUERTO QUE ESCUCHARA PETICIONES
            s_socket = new ServerSocket(port);
            System.out.println("Servidor iniciado en el puerto " + port +" "+s_socket.getInetAddress().getLocalHost().getHostAddress());

            while (true) 
            {
				//ESPERAR CONEXION CON CLIENTE
                Socket clientSocket = s_socket.accept();
				clientSocket.setKeepAlive(false);
				//CREAR MANEJADOR DE CLIENTE
				tmp = new ClientHandler(clientSocket,clientes,examenes,serverUI);	
				//AGREGARLO A LA LISTA DE CLIENTES CONECTADOS
                clientes.add(tmp);
				serverUI.actualizarTabla(clientes);
                System.out.println("Nuevo cliente conectado: " + clientSocket);
				//CREAR THREAD PARA MANEJAR LA COMUNICACION ENTRE
				//EL SERVIDOR Y EL CLIENTE
                new Thread(tmp).start();
            }
        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }        
    }
}
     