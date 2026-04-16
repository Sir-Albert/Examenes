
package net;

import ui.ServerUI;
import get.*;
import post.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

import javax.swing.*;

import java.util.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
	private boolean correr;
	private boolean answerloaded;

    public ClientHandler(Socket socket,List<ClientHandler> clientes,List<ExamDTO> examenes,ServerUI serverUI) 
    {
        this.socket = socket;
        this.clientes = clientes;
		this.serverUI = serverUI;
		this.examenes = examenes;
        this.matricula = "";
		this.nombre = "";
		this.examSubmissionDTO = new ExamSubmissionDTO();
		
		answerloaded = false;

		correr =true;
		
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
							if(answerloaded)
							{
								if(examen.getId() == examSubmissionDTO.getExamId() )
								{
									ExamPackage ep = new ExamPackage(examen,examSubmissionDTO);
									String response = "EXAM,"+ExamPackage.to_json(ep);
									sendMessage(socket,response);									
								}							
							}								
							else
							{
								if( examen.getId().toString().equals(jsonExamen) )
								{
									//SELECCIONAR EXAMEN
									/*
									examSubmissionDTO.setExamId(examen.getId());
									String response = "EXAM,"+examen.toStringWithoutSpaces();
									sendMessage(socket,response);	
									*/
									examSubmissionDTO.setExamId(examen.getId());
									ExamPackage ep = new ExamPackage(examen,null);
									String response = "EXAM,"+ExamPackage.to_json(ep);
									sendMessage(socket,response);	
									break;
								}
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
				//sendMessage(this.socket,"CHECK,HOLA MUNDO");						
				try{Thread.sleep(5000);}catch(Exception error){};					
			}
            try{socket.close();} catch (IOException f) {f.printStackTrace();}
            System.out.println("Thread Cliente desconectado: " + socket);    
			correr = false;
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
					examSubmissionDTO.setStudentId(Long.parseLong(array[0]));
					if(array.length>1)
						nombre = array[1];
					
									
					String path = "submissions/current/";
					List<String> archivos = obtenerNombresArchivos(path);
					for(String archivo:archivos)
					{
						if(archivo.contains("_"+matricula+"."))
						{
							examSubmissionDTO = examSubmissionDTO.from_file(path+archivo);
							if(examSubmissionDTO!=null)
							{
								answerloaded = true;
								break;
							}
						}
					}
					
					serverUI.actualizarTabla(clientes);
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
				}
            }
        } 
        catch (IOException e){
            //e.printStackTrace();
        }
		finally
		{			
            try{socket.close();} catch (IOException f) {}
            System.out.println("Finally Cliente desconectado: " + socket);
		}
		while(correr)
		{			
			try{Thread.sleep(2000);}catch(Exception error){};		
		}
		synchronized (clientes) {
			clientes.remove(this);
		}
		if (serverUI != null) 
		{
			// Usamos SwingUtilities para asegurar que el cambio visual ocurra en el hilo de la UI
			SwingUtilities.invokeLater(() -> {
				serverUI.actualizarTabla(clientes);
			});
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
	
	
	public List<String> obtenerNombresArchivos(String rutaDirectorio) 
	{
		try (Stream<Path> stream = Files.list(Paths.get(rutaDirectorio))) {
			return stream
				.filter(file -> !Files.isDirectory(file)) // Filtramos para que no incluya carpetas
				.map(Path::getFileName)                  // Obtenemos el nombre
				.map(Path::toString)                    // Convertimos a String
				.collect(Collectors.toList());
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
	
}

     

  

