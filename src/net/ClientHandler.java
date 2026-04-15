
package net;


import get.*;
import post.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class ClientHandler implements Runnable
{ 
    private List<ClientHandler> clientes;
	private List<ExamDTO> examenes;
    private Socket socket;
	private String matricula;
	private String nombre;
    private BufferedReader in;

	private ExamSubmissionDTO examSubmissionDTO;

    public ClientHandler(Socket socket,List<ClientHandler> clientes,List<ExamDTO> examenes) 
    {
        this.socket = socket;
        this.clientes = clientes;
		this.examenes = examenes;
        this.matricula = "";
		this.examSubmissionDTO = new ExamSubmissionDTO();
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
					examSubmissionDTO.setStudentId(Long.parseLong(array[0]));
					//SELECCIONAR EXAMEN
					examSubmissionDTO.setExamId(examenes.get(0).getId());
					response = "EXAM,"+examenes.get(0).toStringWithoutSpaces();
					sendMessage(socket,response);	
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
					String path = "submissions/";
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

     

  

