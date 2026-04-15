package ui;

import get.*;
import java.util.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.concurrent.*;

public class Inicio extends JPanel implements ActionListener, FocusListener 
{
	private App app;
    private Font font;
    
    // Campos de conexión
    private JTextField ip_tf;
    private JButton conectar_btn;
    
    // Campos de usuario
    private JTextField matricula_tf;
    private JTextField nombre_tf;
    private JLabel estado_lb; 
    private JButton iniciar_btn;
    
    private Exchanger<String> exchanger;
    private Exchanger<ExamDTO> exchangerDTO;
    public GridBagConstraints gbc;

    public Inicio(App app) 
    {
        super();
        this.app = app;
        setLayout(new GridBagLayout());
        
        gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        font = new Font("Arial", Font.PLAIN, 18);
        JLabel temp;

        // --- 1. FILA DE ESTADO ---
        estado_lb = new JLabel("", SwingConstants.CENTER);
        estado_lb.setFont(new Font("Arial", Font.BOLD, 20));
        estado_lb.setForeground(Color.RED);
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(estado_lb, gbc);

        // --- 2. SECCIÓN DE CONEXIÓN IP ---
        gbc.gridwidth = 1;
        temp = new JLabel("Dirección IP:");
        temp.setFont(font);
        gbc.gridy = 1;
        gbc.gridx = 0;
        add(temp, gbc);

        ip_tf = new JTextField("127.0.0.1", 20); // Valor por defecto
        ip_tf.setFont(font);
        gbc.gridx = 1;
        add(ip_tf, gbc);

        conectar_btn = new JButton("Conectar");
        conectar_btn.setFont(font);
        conectar_btn.setActionCommand("CONECTAR");
        conectar_btn.addActionListener(this);
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(conectar_btn, gbc);

        // --- 3. SECCIÓN DE USUARIO (DESHABILITADA POR DEFECTO) ---
        gbc.gridwidth = 1;
        temp = new JLabel("Matrícula:");
        temp.setFont(font);
        gbc.gridy = 3;
        gbc.gridx = 0;
        add(temp, gbc);

        matricula_tf = new JTextField(20);
        matricula_tf.setFont(font);
        matricula_tf.setEnabled(false); // Inicia deshabilitado
        gbc.gridx = 1;
        add(matricula_tf, gbc);

        temp = new JLabel("Nombre:");
        temp.setFont(font);
        gbc.gridy = 4;
        gbc.gridx = 0;
        add(temp, gbc);

        nombre_tf = new JTextField(20);
        nombre_tf.setFont(font);
        nombre_tf.setEnabled(false); // Inicia deshabilitado
        gbc.gridx = 1;
        add(nombre_tf, gbc);

        // --- 4. BOTÓN SOLICITAR ---
        iniciar_btn = new JButton("Solicitar Examen");
        iniciar_btn.setFont(font);
        iniciar_btn.setActionCommand("SOLICITAR");
        iniciar_btn.addActionListener(this);
        iniciar_btn.setEnabled(false); // Inicia deshabilitado
        
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2; 
        add(iniciar_btn, gbc);
		
		revisarConexion().start();
    }

    public void defaultFocus() 
    {     
		ip_tf.requestFocus();
    }
	
	public static boolean isNumeric(String str) 
	{ 
		try 
		{  
			Long.parseLong(str);  
			return true;
		}catch(NumberFormatException e){  
			return false;  
		}  
	}

 	@Override
    public void actionPerformed(ActionEvent e) 
    {
        String command = e.getActionCommand();

        if (command.equals("CONECTAR")) 
        {
            String ip = ip_tf.getText();
            if(!ip.isEmpty())
			{
                // Lógica de conexión (aquí podrías iniciar tu cliente net)
                System.out.println("Conectando a: " + ip);
				Thread test = new Thread( conectar(ip));
				test.start();
				//try{test.join();}catch(InterruptedException error){error.printStackTrace();}
				
			}
        }
        if (command.equals("SOLICITAR")) 
        {
            String matricula = matricula_tf.getText();
            String nombre = nombre_tf.getText();
            
            if (!matricula.isEmpty() && !nombre.isEmpty() && isNumeric(matricula)) {
                // 1. Cambiar estado visual
                estado_lb.setText("(ESPERANDO EXAMEN...)");
                iniciar_btn.setEnabled(false); // Deshabilitar botón
                matricula_tf.setEditable(false);
                nombre_tf.setEditable(false);
				revalidate();
				repaint();

                //System.out.printf("\nSolicitando examen - Matrícula: %s, Nombre: %s", matricula, nombre);
                nombre = nombre.replaceAll(","," ");
                // 2. Aquí enviarías la señal al servidor por el exchanger
				try
				{
					exchanger.exchange("AUTH," + matricula +","+nombre );
					solicitarExamen().start();				
				}catch(InterruptedException error)
				{
					error.printStackTrace();
				}
                
            } 
			else if(!isNumeric(matricula))
			{
                JOptionPane.showMessageDialog(this, "La matricula debe ser numerica.", "Error", JOptionPane.ERROR_MESSAGE);				
			}
			else
			{
                JOptionPane.showMessageDialog(this, "Por favor, complete todos los campos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
	
	private Thread solicitarExamen()
    {
        return new Thread(() -> 
        {
			ExamDTO examDTO = null;
			
			try{Thread.sleep(5000);}catch(Exception e){};
            try 
            {              
				//RECIBIDO DE CLIENTE VERMENSAJES
				examDTO = exchangerDTO.exchange(null);
				if(examDTO != null)
				{
					System.out.printf("\n EXAMEN RECIBIDO");
					app.setupExamen(examDTO);
				}
            } 
            catch (InterruptedException e) 
            {
                e.printStackTrace();
            }
        });
    }
	
	
	private Thread conectar(String ip)
    {
        return new Thread(() -> 
        {	
	
			// Habilitar campos de captura
			ip_tf.setEnabled(false);
			conectar_btn.setEnabled(false);
			
			
			
			Thread test = new Thread(app.conectar(ip));
			test.start();
			try{test.join();}catch(InterruptedException error){error.printStackTrace();}
			while( app.getCliente()==null || (app.getCliente()!=null  && app.getCliente().getTrying()==true  && app.getCliente().getStatus()==false ))
			{
				//NOTHING
				System.out.printf(",");
				try{Thread.sleep(2000);}catch(Exception e){};
			}
			if(app.getCliente().getStatus()==false)
			{
				ip_tf.setEnabled(true);
				conectar_btn.setEnabled(true);
			}
            
        });
    }
	
	private Thread revisarConexion()
	{
		
        return new Thread(() -> 
        {		
			while( app.getCliente()==null || (app.getCliente()!=null  && app.getCliente().getStatus()==false ))
			{
				//NOTHING
				System.out.printf(".");
				try{Thread.sleep(2000);}catch(Exception e){};
			}
			ip_tf.setEnabled(false);
			conectar_btn.setEnabled(false);
			
			matricula_tf.setEnabled(true);
			nombre_tf.setEnabled(true);
			iniciar_btn.setEnabled(true);
			
			estado_lb.setForeground(new Color(0, 150, 0));
			estado_lb.setText("CONECTADO");
			matricula_tf.requestFocus();
			
			this.exchanger = (Exchanger<String>) app.getExchanger();
			this.exchangerDTO = (Exchanger<ExamDTO>) app.getExchangerDTO();
		});
	}

    @Override
    public void focusGained(FocusEvent e) {}

    @Override
    public void focusLost(FocusEvent e) {}
}