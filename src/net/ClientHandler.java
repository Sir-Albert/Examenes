
package net;

import ui.ServerUI;
import get.*;
import post.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

import java.util.*;

public class ClientHandler implements Runnable
{ 
    private List<ClientHandler> clientes;
	private List<ExamDTO> examenes;
    private Socket socket;
	private String matricula;
	private String nombre;
    private BufferedReader in;
	private ServerUI serverUI;
	private ExamSubmissionDTO examSubmissionDTO;
	private Exchanger<String> exchanger;

    public ClientHandler(Socket socket,List<ClientHandler> clientes,List<ExamDTO> examenes,ServerUI serverUI) 
    {
        this.socket = socket;
        this.clientes = clientes;
		this.serverUI = serverUI;
		this.examenes = examenes;
        this.matricula = "";
		this.nombre = "";
		this.examSubmissionDTO = new ExamSubmissionDTO();
		
		this.exchanger = new Exchanger<String>(); // Inicializar el exchanger

        // NUEVO: Hilo dedicado a escuchar al ServerUI mediante el Exchanger
        new Thread(() -> {
            try {
                while (!this.socket.isClosed()) {
                    // Se queda bloqueado aquí hasta que el ServerUI le mande un String
                    String jsonExamen = this.exchanger.exchange(null); 
                    if (jsonExamen != null) 
					{
						for(ExamDTO examen:examenes)
						{
							if( examen.getId().toString().equals(jsonExamen) )
							{
								
								System.out.printf("\n EXAMEN %s",jsonExamen);
								//sendMessage(this.socket, jsonExamen);
								//SELECCIONAR EXAMEN
								examSubmissionDTO.setExamId(examen.getId());
								String response = "EXAM,"+examen.toStringWithoutSpaces();
								sendMessage(socket,response);	
							}
						}
                    }
                }
            } catch (InterruptedException e) {
                System.out.println("Exchanger interrumpido para el cliente.");
            }
        }).start();
		
		
		new Thread(() -> {        
			while (!this.socket.isClosed()) 
			{
				//System.out.println("Revisando conexion" + socket);    
				//sendMessage(this.socket,"CHECK,HOLA MUNDO");						
				try{Thread.sleep(5000);}catch(Exception error){};					
			}
            try{socket.close();} catch (IOException f) {f.printStackTrace();}
            System.out.println("Cliente desconectado: " + socket);    
        }).start();
		
		
		
		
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
					System.out.printf("\n %s \n",message);
					response = "AUTH recibido";
					sendMessage(socket,response);	
					String username = message.replaceFirst("AUTH,", "");
					String[] array = username.split(",",2);
					matricula = array[0];
					if(array.length>1)
						nombre = array[1];
					
					serverUI.actualizarTabla(clientes);
					examSubmissionDTO.setStudentId(Long.parseLong(array[0]));
					//SELECCIONAR EXAMEN
					//examSubmissionDTO.setExamId(examenes.get(0).getId());
					//response = "EXAM,"+examenes.get(0).toStringWithoutSpaces();
					//sendMessage(socket,response);	
				}				
                else if(message.startsWith("GET,"))
                {
					System.out.printf("\n %s \n",message);
					response = GetHandler.procesar(this,message);
					sendMessage(socket,response);	
                }
				else if(message.startsWith("POST,"))
				{
					System.out.printf("\n %s \n",message);
					response = PostHandler.procesar(this,message);
					sendMessage(socket,response);					
				}
				else if( message.startsWith("ANSWER,"))
				{					
					String answer = message.replaceFirst("ANSWER,", "");
					examSubmissionDTO.addAnswerDTO(answer);					
					//System.out.printf("\n EXAMEN \n"+examSubmissionDTO.toString());
					String path = "submissions/current/";
					path = path+examSubmissionDTO.getExamId().toString();
					path = path+"_"+examSubmissionDTO.getStudentId().toString()+".json";
					ExamSubmissionDTO.to_file(path,examSubmissionDTO);					
				}			
				else
				{
					System.out.println("\nRAW: "+message+"\n");	
					examSubmissionDTO.addAnswerDTO(message);
					System.out.printf("\n EXAMEN \n"+examSubmissionDTO.toString());
					//response = PostHandler.procesar(this,message);
					//sendMessage(socket,response);					
				}
            }
        } 
        catch (IOException e){
            //e.printStackTrace();
            System.out.println("Cliente desconectado: " + socket);
        }
		finally
		{			
            try{socket.close();} catch (IOException f) {}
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
	
	public Socket getSocket()
	{
		return socket;
	}
	
	public String get_matricula()
	{
		return new String(matricula);
	}
	public String getMatricula()
	{
		return new String(matricula);
	}	
	public String getNombre()
	{
		return new String(nombre);
	}
	public Exchanger<String> getExchanger() {
        return exchanger;
    }
	
}

     

  

