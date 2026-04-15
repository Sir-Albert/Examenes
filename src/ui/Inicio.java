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
    private JTextField matricula_tf;
    private JTextField nombre_tf;
    private JLabel estado_lb; // Nuevo label de estado
    private JButton iniciar_btn;
    private Exchanger<String> exchanger;
    private Exchanger<ExamDTO> exchangerDTO;
    public GridBagConstraints gbc;

    public Inicio(App app) 
    {
        super();
        this.app = app;
        this.exchanger = (Exchanger<String>) app.getExchanger();
        this.exchangerDTO = (Exchanger<ExamDTO>) app.getExchangerDTO();
        setLayout(new GridBagLayout());
        
        gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        font = new Font("Arial", Font.PLAIN, 18);
        JLabel temp;

        // --- LABEL DE ESTADO (ESPERANDO EXAMEN) ---
        estado_lb = new JLabel("", SwingConstants.CENTER);
        estado_lb.setFont(new Font("Arial", Font.BOLD, 20));
        estado_lb.setForeground(Color.RED);
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(estado_lb, gbc);

        // --- CAMPO MATRÍCULA ---
        gbc.gridwidth = 1; // Resetear ancho
        temp = new JLabel("Matrícula:");
        temp.setFont(font);
        gbc.gridy = 1;
        gbc.gridx = 0;
        add(temp, gbc);

        matricula_tf = new JTextField(20);
        matricula_tf.setFont(font);
        matricula_tf.addFocusListener(this);
        gbc.gridx = 1;
        add(matricula_tf, gbc);

        // --- CAMPO NOMBRE ---
        temp = new JLabel("Nombre:");
        temp.setFont(font);
        gbc.gridy = 2;
        gbc.gridx = 0;
        add(temp, gbc);

        nombre_tf = new JTextField(20);
        nombre_tf.setFont(font);
        nombre_tf.addFocusListener(this);
        gbc.gridx = 1;
        add(nombre_tf, gbc);

        // --- BOTÓN SOLICITAR ---
        iniciar_btn = new JButton("Solicitar Examen");
        iniciar_btn.setFont(font);
        iniciar_btn.setActionCommand("SOLICITAR");
        iniciar_btn.addActionListener(this);
        iniciar_btn.addFocusListener(this);
        
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2; 
        add(iniciar_btn, gbc);
    }

    public void defaultFocus() 
    {     
		matricula_tf.requestFocus();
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

    @Override
    public void focusGained(FocusEvent e) {}

    @Override
    public void focusLost(FocusEvent e) {}
}