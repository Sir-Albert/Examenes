package cliente.ui;
import data.exam.*;

import java.util.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.concurrent.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

public class Inicio extends JPanel implements ActionListener, FocusListener 
{
    private App app;
    private Font font;
    private Font fontB;
    
    // Botón de salir
    private CustomButton salir_btn;
    
    // Campos de conexión
    private JTextField ip_tf;
    private CustomButton conectar_btn;
    
    // Campos de usuario
    private JTextField matricula_tf;
    private JTextField nombre_tf;
    private JLabel estado_lb; 
    private CustomButton iniciar_btn;
    
    private Exchanger<String> exchanger;
    private Exchanger<ExamPackage> exchangerDTO;
    public GridBagConstraints gbc;

	public Inicio(App app) 
    {
        super();
        this.app = app;
        
        // 1. Configuración del layout principal
        setLayout(new BorderLayout());
        //setBackground(new Color(0, 114, 62)); // Mantenemos el color original
        
        font = new Font("Arial", Font.PLAIN, 28);
        fontB = new Font("Arial", Font.BOLD, 28);
        JLabel temp;

        // --- PANEL SUPERIOR (Estado y Salir) ---
        JPanel pnlSuperior = new JPanel(new BorderLayout());
        pnlSuperior.setOpaque(false); // Para que se vea el fondo verde de Inicio
        pnlSuperior.setBorder(new javax.swing.border.EmptyBorder(10, 20, 10, 10));

        estado_lb = new JLabel("NO CONECTADO", SwingConstants.CENTER);
        estado_lb.setFont(new Font("Arial", Font.BOLD, 20));
        estado_lb.setForeground(Color.RED);

        // Mantenemos exactamente los mismos parámetros del botón salir
        salir_btn = new CustomButton("X", new Font("Arial", Font.BOLD, 20),new Color(223,151,23),new Color(223,178,104),new Color(221,191,108));
        salir_btn.setActionCommand("SALIR");
        salir_btn.addActionListener(this);

        pnlSuperior.add(estado_lb, BorderLayout.CENTER);
        pnlSuperior.add(salir_btn, BorderLayout.EAST);

        // --- PANEL CENTRAL (Formulario) ---
        JPanel pnlCentral = new JPanel(new GridBagLayout());
        pnlCentral.setOpaque(false);
        
        gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
		
		
        temp = new JLabel("IP LOCAL:");
        temp.setFont(fontB);
        temp.setForeground(Color.BLACK);
        gbc.gridy = 0; gbc.gridx = 0; gbc.gridwidth = 1;
        pnlCentral.add(temp, gbc);

		JTextField tempT = null;
		try{
        tempT = new JTextField(InetAddress.getLocalHost().getHostAddress());
		}catch(UnknownHostException e){tempT = new JTextField("DESCONOCIDO");}
        tempT.setFont(font);
		tempT.setEditable(false);
        gbc.gridx = 1;
        pnlCentral.add(tempT, gbc);


        // Dirección IP
        temp = new JLabel("Dirección IP:");
        temp.setFont(fontB);
        temp.setForeground(Color.BLACK);
        gbc.gridy = 1; gbc.gridx = 0; gbc.gridwidth = 1;
        pnlCentral.add(temp, gbc);

        ip_tf = new JTextField("127.0.0.1", 15);
        ip_tf.setFont(font);
        gbc.gridx = 1;
        pnlCentral.add(ip_tf, gbc);

        // Botón Conectar (Mismos colores originales)
        conectar_btn = new CustomButton("Conectar", fontB,new Color(223,151,23),new Color(223,178,104),new Color(221,191,108));
        conectar_btn.setActionCommand("CONECTAR");
        conectar_btn.addActionListener(this);
        gbc.gridy = 2; gbc.gridx = 0; gbc.gridwidth = 2;
        pnlCentral.add(conectar_btn, gbc);

        // Matrícula
        gbc.gridwidth = 1;
        temp = new JLabel("Matrícula:");
        temp.setFont(fontB);
        temp.setForeground(Color.BLACK);
        gbc.gridy = 3; gbc.gridx = 0;
        pnlCentral.add(temp, gbc);

        matricula_tf = new JTextField(15);
        matricula_tf.setFont(font);
        matricula_tf.setEnabled(false);
        gbc.gridx = 1;
        pnlCentral.add(matricula_tf, gbc);

        // Nombre
        temp = new JLabel("Nombre:");
        temp.setFont(fontB);
        temp.setForeground(Color.BLACK);
        gbc.gridy = 4; gbc.gridx = 0;
        pnlCentral.add(temp, gbc);

        nombre_tf = new JTextField(15);
        nombre_tf.setFont(font);
        nombre_tf.setEnabled(false);
        gbc.gridx = 1;
        pnlCentral.add(nombre_tf, gbc);

        // Botón Solicitar Examen (Mismos colores originales)
        iniciar_btn = new CustomButton("Solicitar Examen", fontB,new Color(223,151,23),new Color(223,178,104),new Color(221,191,108));
        iniciar_btn.setActionCommand("SOLICITAR");
        iniciar_btn.addActionListener(this);
        iniciar_btn.setEnabled(false);
        gbc.gridy = 5; gbc.gridx = 0; gbc.gridwidth = 2;
        pnlCentral.add(iniciar_btn, gbc);

        // 2. Ensamblaje final
        add(pnlSuperior, BorderLayout.NORTH);
        add(pnlCentral, BorderLayout.CENTER);
        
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

        // LÓGICA DEL BOTÓN SALIR
        if (command.equals("SALIR")) 
        {
            int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro que deseas salir de la aplicación?",
                "Confirmar salida",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
                
            if (confirmacion == JOptionPane.YES_OPTION) 
			{
               	// Cerrar conexión del cliente
				if (app.getCliente() != null) 
				{
					app.getCliente().setCorrer(false); // Detiene el bucle del hilo
				}
				System.exit(0); // Cierra la aplicación completamente
            }
        }

        if (command.equals("CONECTAR")) 
        {
            String ip = ip_tf.getText();
            if(!ip.isEmpty())
            {
                System.out.println("Conectando a: " + ip);
                Thread test = new Thread(conectar(ip));
                test.start();
            }
        }
        
        if (command.equals("SOLICITAR")) 
        {
            String matricula = matricula_tf.getText();
            String nombre = nombre_tf.getText();
            
            if (!matricula.isEmpty() && !nombre.isEmpty() && isNumeric(matricula)) {
                estado_lb.setText("(ESPERANDO EXAMEN...)");
                iniciar_btn.setEnabled(false); 
                matricula_tf.setEditable(false);
                nombre_tf.setEditable(false);
                revalidate();
                repaint();

                nombre = nombre.replaceAll(","," ");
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
            ExamPackage ep = null;
            
            try{Thread.sleep(5000);}catch(Exception e){};
            try 
            {              
                ep = exchangerDTO.exchange(null);
                if(ep != null)
                {
                    System.out.printf("\n EXAMEN RECIBIDO");
                    app.setupExamen(ep);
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
            ip_tf.setEnabled(false);
            conectar_btn.setEnabled(false);
            
            Thread test = new Thread(app.conectar(ip));
            test.start();
            try{test.join();}catch(InterruptedException error){error.printStackTrace();}
            while( app.getCliente()==null || (app.getCliente()!=null  && app.getCliente().getTrying()==true  && app.getCliente().getStatus()==false ))
            {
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
            this.exchangerDTO = (Exchanger<ExamPackage>) app.getExchangerDTO();
        });
    }

    @Override
    public void focusGained(FocusEvent e) {}

    @Override
    public void focusLost(FocusEvent e) {}
}