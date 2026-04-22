package cliente;
import data.submission.*;
import data.exam.*;
import java.util.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class Cliente implements Runnable
{
	private ExamSubmissionDTO examSubmissionDTO;
    private String serverAddress;
    private int port;
    private String username;
	private String matricula;
	private String nombre;
	private boolean correr;
	private Socket socket;
	private Exchanger<String> exchanger;
	private Exchanger<ExamPackage> exchangerDTO;
	private boolean trying;
	
    public Cliente(String username,String serverAddress, int port)
    {
        this.serverAddress = serverAddress;
        this.port = port;
        this.correr = false;
        this.trying = true;
		this.socket = null;
		exchanger = new Exchanger<String>();	
		exchangerDTO = new Exchanger<ExamPackage>();
    }
    
    public void run() 
    {  
        //try-with-resources
        //LOS ELEMENTOS ENTRE ( ... ) SE CIERRAN AL TERMINAR EL TRY
        //Socket,BufferedReader,PrintWriter
        try ( Socket socket = new Socket(serverAddress, port);
             BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) 
        {
			out.println("IP,"+socket.getLocalAddress().toString());
			
            this.correr = true;
            this.socket = socket;
            System.out.println("Conectado al servidor.");
                
            // THREAD PARA LECTURA DE MENSAJES DEL SERVIDOR
            verMensajes(serverIn).start();

            // ENVIO DE MENSAJES AL SERVIDOR	
            enviarMensajes(out).start();
            
            //MANTENER LA CONEXIÓN VIVA
            while(socket.isConnected() && correr)
                try{Thread.sleep(5000);}catch(Exception e){};
        } 
        catch (IOException e) 
        {
            e.printStackTrace();
			socket = null;
			correr = false;
			trying = false;
        }
    }
	
	public Socket getSocket(){return socket;}
	public boolean getStatus(){return correr;}
	public boolean getTrying(){return trying;}
	
	public Exchanger<String> getExchange(){return exchanger;}
	public Exchanger<ExamPackage> getExchangeDTO(){return exchangerDTO;}
    
	
    private Thread verMensajes(BufferedReader param_serverIn)
    {
        return new Thread(() -> 
        {
            Socket socket = this.socket;
            BufferedReader serverIn = param_serverIn;
            String serverMessage;
            try 
            {
                //SE MUESTRA EL MENSAJE RECIBIDO EN EL CHAT
                while ((serverMessage = serverIn.readLine()) != null ) 
				{
                    //System.out.printf("\n SERVER RESPONDE: %s",serverMessage);
					if(serverMessage.startsWith("EXAM,"))
					{					
						serverMessage = serverMessage.replaceFirst("EXAM,", "");
						try
						{
							//INTERCAMBIAR CON INICIO.java
							ExamPackage tmp =  ExamPackage.from_json(serverMessage);
							if(tmp!=null)
							{
								ExamDTO dto = tmp.getExamDTO();
								ExamSubmissionDTO sub = tmp.getExamSUB();
								if(dto!=null)
									getExchangeDTO().exchange(tmp);	
								
							}
							//getExchangeDTO().exchange( ExamDTO.fromString(serverMessage));							
							try{Thread.sleep(5000);}catch(Exception error){};
						}catch(InterruptedException error){error.printStackTrace();}
					}
					else if(serverMessage.startsWith("CHECK,"))
					{
						continue;
					}
				}
				
            } 
            catch (IOException e) 
            {
                e.printStackTrace();System.out.println("Conexión cerrada.");
                try{socket.close();}catch(IOException f){}
            }
        });
    }

    private Thread enviarMensajes(PrintWriter param_out)
    {
        return new Thread(() -> 
        {
            Socket socket = this.socket;
            PrintWriter out = param_out;
            Scanner input = new Scanner(System.in);
            String userInput = null;
			String message = null;
            //boolean correr = true;
            while(correr)
            {
                //CAPTURA DE MENSAJE POR EL USUARIO
                //userInput = input.nextLine();
				try 
				{
					//INTERCAMBIAR BUFFER VACIO POR BUFFER CON ALGO.
					userInput = exchanger.exchange(new String());
					message = userInput;
					
					if( message.startsWith("AUTH,"))
					{					
						String username = message.replaceFirst("AUTH,", "");
						String[] array = username.split(",",2);
						this.matricula = array[0];
						this.nombre = array[1];
						examSubmissionDTO = new ExamSubmissionDTO(Long.parseLong(array[0]));						
					}	
					if( message.startsWith("ANSWER,"))
					{					
						String answer = message.replaceFirst("ANSWER,", "");
						examSubmissionDTO.addAnswerDTO(answer);						
					}						
				} 
				catch(InterruptedException exc) {
					System.out.println(exc);
				}
				
                //SE ENVIA AL SERVIDOR
                out.println(userInput);             
            }
        });
    }
	
	public String getMatricula(){return matricula;}
	public String getNombre(){return nombre;}
	
	public boolean getCorrer() 
	{
		return correr;
	}
	
	public void setCorrer(boolean correr) 
	{
		this.correr = correr;
		if (!correr && socket != null) 
		{
			try {
				socket.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
    
}
