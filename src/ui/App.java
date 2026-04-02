package ui;

import get.*;
import java.util.List;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder; // <-- Opcional importarlo explícitamente, pero viene en javax.swing.*
import javax.swing.event.*;

public class App extends JFrame implements WindowListener
{
    private UIQuestion panelPrincipal; 
    private JPanel panelIzquierdo; 
    private JPanel panelCentral;   
    private JPanel contenedorBase; 
    private ExamDTO examdto;
    
    public App(String label, ExamDTO examdto)
    {
        super(label);  
        setSize(640,600);
        setMinimumSize(new Dimension(640,480));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);           
        addWindowListener(this);
        
        this.examdto = examdto;
        List<QuestionDTO> questions = examdto.getQuestions();
        
        contenedorBase = new JPanel(new BorderLayout());
        setContentPane(contenedorBase);
        
        // ==========================================
        // 2. CREACIÓN DE LA BARRA SUPERIOR (Con Padding)
        // ==========================================
        JPanel panelSuperior = new JPanel(new BorderLayout());
        
        // AGREGAMOS EL PADDING: (Arriba, Izquierda, Abajo, Derecha)
        // Esto crea un margen interno de 10 pixeles en todos los lados.
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // NOTA: Eliminamos 'setPreferredSize(new Dimension(0, 30))'. 
        // Ahora la altura se ajustará sola perfectamente abrazando a los botones.
        
        JButton btnGuardar = new JButton("Guardar");
        JButton btnEnviar = new JButton("Enviar");
        
        panelSuperior.add(btnGuardar, BorderLayout.WEST); 
        panelSuperior.add(btnEnviar, BorderLayout.EAST);  
        
        contenedorBase.add(panelSuperior, BorderLayout.NORTH);
        
        // ==========================================
        // 3. CREACIÓN DEL PANEL CENTRAL (20% / 80%)
        // ==========================================
        panelCentral = new JPanel(new GridBagLayout());
        contenedorBase.add(panelCentral, BorderLayout.CENTER); 
        
        panelIzquierdo = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5)); 
        
        for (int i = 0; i < questions.size(); i++) {
            JButton btnPregunta = new JButton(String.valueOf(i + 1));
            btnPregunta.setMargin(new Insets(2, 6, 2, 6)); 
            
            final int index = i; 
            btnPregunta.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    setQuestion(index); 
                }
            });
            panelIzquierdo.add(btnPregunta);
        }
        
        JScrollPane scrollIzquierdo = new JScrollPane(panelIzquierdo);
        scrollIzquierdo.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER); 
        scrollIzquierdo.setPreferredSize(new Dimension(0, 0));
        
        GridBagConstraints gbcIzquierdo = new GridBagConstraints();
        gbcIzquierdo.fill = GridBagConstraints.BOTH; 
        gbcIzquierdo.weighty = 1.0; 
        gbcIzquierdo.gridx = 0; 
        gbcIzquierdo.gridy = 0; 
        gbcIzquierdo.weightx = 0.2; 
        gbcIzquierdo.insets = new Insets(10, 10, 10, 5); 
        
        panelCentral.add(scrollIzquierdo, gbcIzquierdo);
        
        setQuestion(0);
        
        setVisible(true);
    }    
    
    public void setQuestion(int index)
    {		
        if (panelPrincipal != null) {
            panelCentral.remove(panelPrincipal);
        }
        
        panelPrincipal = new UIQuestion(this, examdto.getQuestions().get(index));
        panelPrincipal.setPreferredSize(new Dimension(0, 0));
        
        GridBagConstraints gbcDerecho = new GridBagConstraints();
        gbcDerecho.fill = GridBagConstraints.BOTH; 
        gbcDerecho.weighty = 1.0; 
        gbcDerecho.gridx = 1; 
        gbcDerecho.gridy = 0; 
        gbcDerecho.weightx = 0.8; 
        gbcDerecho.insets = new Insets(10, 5, 10, 10); 
        
        panelCentral.add(panelPrincipal, gbcDerecho);
        
        panelCentral.revalidate(); 
        panelCentral.repaint();    
        
        panelPrincipal.defaultFocus();
    }    
    
    public void windowActivated(WindowEvent e){}
    public void windowClosed(WindowEvent e){System.out.printf("\nCERRANDO");}
    public void windowClosing(WindowEvent e){System.out.printf("\nSALIENDO");}
    public void windowDeactivated(WindowEvent e){}
    public void windowDeiconified(WindowEvent e){}
    public void windowIconified(WindowEvent e){}
    public void windowOpened(WindowEvent e){} 
}