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
    private Font fontB;
    
    // Botón de salir
    private JButton salir_btn;
    
    // Campos de conexión
    private JTextField ip_tf;
    private JButton conectar_btn;
    
    // Campos de usuario
    private JTextField matricula_tf;
    private JTextField nombre_tf;
    private JLabel estado_lb; 
    private JButton iniciar_btn;
    
    private Exchanger<String> exchanger;
    private Exchanger<ExamPackage> exchangerDTO;
    public GridBagConstraints gbc;

    public Inicio(App app) 
    {
        super();
        this.app = app;
        setLayout(new GridBagLayout());
        setBackground( new Color(0,114,62));
        gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        font = new Font("Arial", Font.PLAIN, 28);
        fontB = new Font("Arial", Font.BOLD, 28);
        JLabel temp;

        // --- 0. BOTÓN DE SALIR (ARRIBA IZQUIERDA) ---
        salir_btn = new CustomButton("Salir",new Font("Arial", Font.BOLD, 28),new Color(223,151,23),new Color(223,178,104),new Color(221,191,108));
        salir_btn.setToolTipText("Cerrar aplicación");
        salir_btn.setActionCommand("SALIR");
        salir_btn.addActionListener(this);
        
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.NORTHEAST; // Pegarlo a la esquina superior izquierda
        gbc.fill = GridBagConstraints.NONE; // Evitar que se estire
        add(salir_btn, gbc);

        // Restaurar el fill y el anchor para los demás componentes
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        // --- 1. FILA DE ESTADO ---
        estado_lb = new JLabel("NO CONECTADO", SwingConstants.CENTER);
        estado_lb.setFont(new Font("Arial", Font.BOLD, 30));
        estado_lb.setForeground(Color.RED);
		estado_lb.setBackground(new Color(223,151,23));
		estado_lb.setOpaque(true);
        gbc.gridy = 1; // Bajamos a la fila 1
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(estado_lb, gbc);

        // --- 2. SECCIÓN DE CONEXIÓN IP ---
        gbc.gridwidth = 1;
        temp = new JLabel("Dirección IP:");
        temp.setFont(fontB);
        gbc.gridy = 2; // Bajamos a la fila 2
        gbc.gridx = 0;
        add(temp, gbc);

        ip_tf = new JTextField("127.0.0.1", 20); // Valor por defecto
        ip_tf.setFont(font);
        gbc.gridx = 1;
        add(ip_tf, gbc);

        conectar_btn = new CustomButton("Conectar",new Font("Arial", Font.BOLD, 20),new Color(223,151,23),new Color(223,178,104),new Color(221,191,108));
        conectar_btn.setFont(fontB);
        conectar_btn.setActionCommand("CONECTAR");
        conectar_btn.addActionListener(this);
        gbc.gridy = 3; // Fila 3
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(conectar_btn, gbc);

        // --- 3. SECCIÓN DE USUARIO ---
        gbc.gridwidth = 1;
        temp = new JLabel("Matrícula:");
        temp.setFont(fontB);
        gbc.gridy = 4; // Fila 4
        gbc.gridx = 0;
        add(temp, gbc);

        matricula_tf = new JTextField(20);
        matricula_tf.setFont(font);
        matricula_tf.setEnabled(false);
        gbc.gridx = 1;
        add(matricula_tf, gbc);

        temp = new JLabel("Nombre:");
        temp.setFont(fontB);
        gbc.gridy = 5; // Fila 5
        gbc.gridx = 0;
        add(temp, gbc);

        nombre_tf = new JTextField(20);
        nombre_tf.setFont(font);
        nombre_tf.setEnabled(false); 
        gbc.gridx = 1;
        add(nombre_tf, gbc);

        // --- 4. BOTÓN SOLICITAR ---
        iniciar_btn  = new CustomButton("Solicitar Examen",new Font("Arial", Font.BOLD, 20),new Color(223,151,23),new Color(223,178,104),new Color(221,191,108));
        iniciar_btn.setFont(fontB);
        iniciar_btn.setActionCommand("SOLICITAR");
        iniciar_btn.addActionListener(this);
        iniciar_btn.setEnabled(false); 
        
        gbc.gridy = 6; // Fila 6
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