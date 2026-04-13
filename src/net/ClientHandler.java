
package net;


import java.io.*;
import java.net.*;
import java.util.*;

public class ClientHandler implements Runnable
{ 
    private List<ClientHandler> clientes;
    private Socket socket;
	private String matricula;
    private BufferedReader in;

    public ClientHandler(Socket socket,List<ClientHandler> clientes) 
    {
        this.clientes = clientes;
        this.socket = socket;
        this.matricula = "";
        try 
        {
            //SE CREA UN BUFFER PARA LA RECEPCION DE MENSAJES DEL SERVIDOR
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        }       
        catch (IOException e) 
        {
            e.printStackTrace();
        }
    }

    public void run() 
    {
        String message,response;
        try 
        {
            //ESPERA PARA RECEPCION DE MENSAJES
            while (socket.isConnected() && (message = in.readLine()) != null) 
            {
				response = null;
				if( message.startsWith("AUTH,"))
				{					
					System.out.println(message);
					response = "AUTH recibido";
					sendMessage(socket,response);	
				}				
                else if(message.startsWith("GET,"))
                {
					System.out.println(message);
					response = GetHandler.procesar(this,message);
					sendMessage(socket,response);	
                }
				else if(message.startsWith("POST,"))
				{
					System.out.println(message);
					response = PostHandler.procesar(this,message);
					sendMessage(socket,response);					
				}
				else
				{
					System.out.println("RAW: "+message);
					//response = PostHandler.procesar(this,message);
					//sendMessage(socket,response);					
				}
            }
        } 
        catch (IOException e){
            e.printStackTrace();
            try{socket.close();} catch (IOException f) {}
            System.out.println("Cliente desconectado: " + socket);
        }
    }

    private void sendMessage(Socket sender, String response) 
    {
		try 
		{
			//SE CREA UN BUFFER PARA TRANSMISION DE MENSAJES PARA CADA CLIENTE
			PrintWriter out = new PrintWriter(sender.getOutputStream(), true);
			//ENVIAR MENSAJE
			out.println(response);
		} 
		catch (IOException e) 
		{
			e.printStackTrace();
		}         
    }
	
	public Socket get_Socket()
	{
		return socket;
	}
	
	public String get_matricula()
	{
		return new String(matricula);
	}
}

     

  

