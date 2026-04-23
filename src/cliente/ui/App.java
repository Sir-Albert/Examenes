package cliente.ui;
import cliente.*;
import data.submission.*;
import data.exam.*;
import java.util.List;
import java.util.ArrayList;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import java.util.concurrent.*;


import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;

public class App extends JFrame implements WindowListener
{
	private UIQuestion panelPrincipal; 
    private JPanel panelIzquierdo; 
    private JPanel panelCentral;   
    private JPanel contenedorBase; 
    private ExamDTO examdto;
    private List<UIQuestion> uiquestions;
    
    // --- NUEVAS VARIABLES DE NAVEGACIÓN GLOBAL ---
    private int indiceActual = -1;
    private JButton btnAnterior;
    private JButton btnMarcar;
    private JButton btnCompleta;
    private JButton btnSiguiente;
	private Exchanger<String> exchanger;
    private Inicio contenedorInicio;
	private Cliente cliente;
	
	// private JButton btnGuardar; // <--- ELIMINAR ESTA LÍNEA
	//private JButton btnGuardar;
	private JButton btnEnviar;
	private JLabel lblInfoUsuario; // <--- AGREGAR ESTA LÍNEA
	
    public App(String label)
    {
        
        super(label);  		
		//conectar("127.0.0.1").start();
		
		//setSize(1080, 720);
		//setMinimumSize(new Dimension(640, 480));
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);           
		addWindowListener(this);
		
		// Inicializamos el contenedor base con BorderLayout
		contenedorBase = new JPanel(new BorderLayout());
		
		// Llamamos al método para configurar e insertar el panel de Inicio
		setupInicio();

		add(contenedorBase);
       
	
		System.out.println("¿Soporta AlwaysOnTop?: " + Toolkit.getDefaultToolkit().isAlwaysOnTopSupported());
		
		
		setUndecorated(true);
		setExtendedState(JFrame.MAXIMIZED_BOTH); 	
        
		setAlwaysOnTop(true);
		setType(Window.Type.UTILITY); 
	
		
		setVisible(true);
		//GraphicsDevice miPantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();

        // 3. Forzamos la ventana a usar el modo Pantalla Completa Exclusiva
        //miPantalla.setFullScreenWindow(this);
    }
	
	public Exchanger<String> getExchanger(){return this.exchanger;}
	public Exchanger<ExamPackage> getExchangerDTO(){return cliente.getExchangeDTO();}
	public Cliente getCliente(){return cliente;}
	
	public Thread conectar(String ip)
	{		
		return new Thread(() -> 
        {	
		Thread secondThread = null;
		cliente = new Cliente("1229948",ip,10000);
		secondThread =  new Thread( cliente);	
		secondThread.start();		
		exchanger = cliente.getExchange();	
		try{Thread.sleep(5000);}catch(Exception e){};		
		});
	}
	
	/**
	 * Crea el panel de Inicio y lo coloca en el contenedor principal.
	 */
	public void setupInicio() {
		// 1. Instanciar el panel de inicio pasando esta instancia de App
		this.contenedorInicio = new Inicio(this);
		
		// 2. Limpiar el contenedor base por si hay algo previo
		contenedorBase.removeAll();
		
		// 3. Agregar el panel de inicio al centro
		contenedorBase.add(contenedorInicio, BorderLayout.CENTER);
		
		// 4. Refrescar la interfaz
		contenedorBase.revalidate();
		contenedorBase.repaint();
		
		// 5. Opcional: Dar foco al campo de texto del login
		this.contenedorInicio.defaultFocus();
	}
	
	 /**
	 * Configura toda la interfaz visual basada en la información del ExamDTO.
	 * @param examdto El objeto con los datos del examen a cargar.
	 */
	public void setupExamen(ExamPackage ep) {
		
		UtilidadesPortapapeles.limpiarPortapapeles();
		ExamDTO examdto = ep.getExamDTO();
		this.examdto = ep.getExamDTO();
		
		
        List<QuestionDTO> questions = examdto.getQuestions();
        
		contenedorBase.removeAll();
        //contenedorBase = new JPanel(new BorderLayout());        
		setContentPane(contenedorBase);
        
        // ==========================================
        // 2. CREACIÓN DE LA BARRA SUPERIOR (Con Padding)
        // ==========================================
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground( new Color(0,114,62));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Asumo que tienes una clase CustomButton en tu proyecto
        //btnGuardar = new CustomButton("Guardar",new Font("Arial", Font.BOLD, 20),new Color(223,151,23),new Color(223,178,104),new Color(221,191,108));
        btnEnviar = new CustomButton("Enviar",new Font("Arial", Font.BOLD, 20),new Color(223,151,23),new Color(223,178,104),new Color(221,191,108));
		
		btnEnviar.addActionListener(e -> {	
		
			SwingUtilities.invokeLater(() -> {
				
					JDialog dialog = new JDialog(this, "Confirmar salida", true); // true = modal
					JOptionPane pane = new JOptionPane(
						"¿Estás seguro que deseas terminar y enviar el examen?",
						JOptionPane.WARNING_MESSAGE,
						JOptionPane.YES_NO_OPTION);

					dialog.setContentPane(pane);
					//dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
					dialog.pack();
					dialog.setLocationRelativeTo(this);

					// Esto evita que se pierda en el fondo
					pane.addPropertyChangeListener(ef -> {
						if (dialog.isVisible() && (ef.getSource() == pane) && (ef.getPropertyName().equals(JOptionPane.VALUE_PROPERTY))) {
							dialog.setVisible(false);
						}
					});

					dialog.setVisible(true);
				
					Integer value = (Integer) pane.getValue();			
				
					if (value != null && value == JOptionPane.YES_OPTION) 
					{
						btnSiguiente.setEnabled(false);
						btnAnterior.setEnabled(false);
						btnEnviar.setEnabled(false);
						btnMarcar.setEnabled(false);
						btnCompleta.setEnabled(false);
						for(UIQuestion temUIQ:uiquestions)
						{
							temUIQ.deshabilitarUI();
						}

						// 3. Hilo para esperar 5 segundos y cerrar
						new Thread(() -> {
								try {
									int i = 10;
									while(i>0)
									{
										lblInfoUsuario.setText("Examen enviado. La aplicación se cerrará en "+Integer.toString(i)+" segundos...");
										Thread.sleep(1000); // Espera 10000ms
										i--;
									}
									
									// Cerrar conexión del cliente
									if (cliente != null) {
										cliente.setCorrer(false); // Detiene el bucle del hilo
										// Si tienes un método cliente.closeSocket(), llámalo aquí
									}
									
									System.out.println("Conexión cerrada. Saliendo...");
									setupInicio();
									//System.exit(0); // Cierra la aplicación
								} catch (InterruptedException ex) {
									ex.printStackTrace();
								}
							}).start();		
					}
			});
                
     
		});		
        
		String info = String.format("Examen: %s | Matrícula: %s | Usuario: %s", 
					examdto.getTitle(), 
					cliente.getMatricula(), // Asegúrate de tener este getter en Cliente
					cliente.getNombre());   // O el campo que uses para el nombre
		lblInfoUsuario = new JLabel(info);
		lblInfoUsuario.setHorizontalAlignment(SwingConstants.CENTER);
		lblInfoUsuario.setBorder(new EmptyBorder(10, 0, 10, 0));
		lblInfoUsuario.setFont(new Font("Arial", Font.BOLD, 24));
		lblInfoUsuario.setForeground(Color.WHITE);
	
        panelSuperior.add(lblInfoUsuario, BorderLayout.WEST); 
        panelSuperior.add(btnEnviar, BorderLayout.EAST);  
        
        contenedorBase.add(panelSuperior, BorderLayout.NORTH);
        
        // ==========================================
        // 3. CREACIÓN DEL PANEL CENTRAL (15% / 85%)
        // ==========================================
        panelCentral = new JPanel(new GridBagLayout());
        contenedorBase.add(panelCentral, BorderLayout.CENTER); 
        
		panelIzquierdo = new JPanel(new WrapLayout(FlowLayout.LEFT, 5, 5));         
        uiquestions = new ArrayList<UIQuestion>();
        
        for (int i = 0; i < questions.size(); i++) 
        {    
			if(examdto.getQuestions().get(i).getType() != QuestionType.INFO)
			{
				String temp = examdto.getQuestions().get(i).getText();
				examdto.getQuestions().get(i).setText(String.valueOf(i + 1)+". "+temp);
			}
			UIQuestion tmp = new UIQuestion(this, examdto.getQuestions().get(i),exchanger);
			if(ep.getExamSUB()!=null)
			{
				for(AnswerDTO answer: ep.getExamSUB().getAnswers())
				{
					if(tmp.getId() == answer.getQuestionId() )
					{
						tmp.cargarRespuesta(answer);
						break;
					}
				}
			}
            uiquestions.add(tmp);
            
            CustomButton btnPregunta = new CustomButton(
                String.valueOf(i + 1), 
                new Font("Arial", Font.BOLD, 14), 
                Color.LIGHT_GRAY,           // Color Default
                new Color(200, 200, 200),   // Color al pasar el ratón (gris un poco más oscuro)
                Color.GRAY                  // Color al hacer clic
            );
            btnPregunta.setMargin(new Insets(2, 6, 2, 6)); 
            
            final int index = i; 
            btnPregunta.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    setQuestion(index); 
                }
            });
			
			Dimension size = new Dimension(50, 40);
			btnPregunta.setPreferredSize(size);
			btnPregunta.setMinimumSize(size);
			btnPregunta.setMaximumSize(size);
            
            uiquestions.get(index).setButton(btnPregunta);
            panelIzquierdo.add(btnPregunta);
        }
		
        // 1. CREAMOS EL SCROLLPANE Y LE QUITAMOS EL BORDE
        JScrollPane scrollIzquierdo = new JScrollPane(panelIzquierdo);
        scrollIzquierdo.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER); 
        scrollIzquierdo.setPreferredSize(new Dimension(0, 0));
        scrollIzquierdo.setBorder(BorderFactory.createEmptyBorder()); // ¡CAMBIO! Adiós borde feo
        
        // 2. CREAMOS EL PANEL ENVOLTORIO PARA LA SECCIÓN IZQUIERDA
        JPanel wrapperIzquierdo = new JPanel(new BorderLayout());
        
        // 3. CREAMOS LA ETIQUETA "Preguntas"
        JLabel lblPreguntas = new JLabel("Preguntas", SwingConstants.CENTER);
        lblPreguntas.setFont(new Font("Arial", Font.BOLD, 18));
        // Un poco de margen arriba y abajo para que no se vea amontonado
        lblPreguntas.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0)); 
        
        // 4. ARMAMOS EL LADO IZQUIERDO
        wrapperIzquierdo.add(lblPreguntas, BorderLayout.NORTH);
        wrapperIzquierdo.add(scrollIzquierdo, BorderLayout.CENTER);
        
        // 5. LO AGREGAMOS AL PANEL CENTRAL (Usando el wrapper en vez del scroll directo)
        GridBagConstraints gbcIzquierdo = new GridBagConstraints();
        gbcIzquierdo.fill = GridBagConstraints.BOTH; 
        gbcIzquierdo.weighty = 1.0; 
        gbcIzquierdo.gridx = 0; 
        gbcIzquierdo.gridy = 0; 
        gbcIzquierdo.gridheight = 2; // Abarca la pregunta y los botones inferiores
        gbcIzquierdo.weightx = 0.15; 
        gbcIzquierdo.insets = new Insets(10, 10, 10, 5); 
        
        panelCentral.add(wrapperIzquierdo, gbcIzquierdo);
        // =========================================================
        // 4. CREACIÓN DEL PANEL DE BOTONES INFERIOR GLOBAL (Derecha)
        // =========================================================
        JPanel panelBotonesInferiores = new JPanel(new BorderLayout());
        
        btnAnterior = new CustomButton("Anterior", new Font("Arial", Font.BOLD, 16), new Color(223, 151, 23), new Color(255, 180, 50), new Color(180, 120, 10));
        btnMarcar = new CustomButton("Marcar", new Font("Arial", Font.BOLD, 16), new Color(223, 151, 23), new Color(255, 180, 50), new Color(180, 120, 10));
        btnCompleta = new CustomButton("Completa", new Font("Arial", Font.BOLD, 16), new Color(223, 151, 23), new Color(255, 180, 50), new Color(180, 120, 10));
        btnSiguiente = new CustomButton("Siguiente", new Font("Arial", Font.BOLD, 16), new Color(223, 151, 23), new Color(255, 180, 50), new Color(180, 120, 10));
        
        JPanel panelCentroBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panelCentroBotones.add(btnMarcar);
        panelCentroBotones.add(btnCompleta);
        
        panelBotonesInferiores.add(btnAnterior, BorderLayout.WEST);   
        panelBotonesInferiores.add(panelCentroBotones, BorderLayout.CENTER); 
        panelBotonesInferiores.add(btnSiguiente, BorderLayout.EAST);  

        GridBagConstraints gbcBotones = new GridBagConstraints();
        gbcBotones.fill = GridBagConstraints.HORIZONTAL; 
        gbcBotones.weighty = 0.0; // Evita que los botones crezcan verticalmente
        gbcBotones.gridx = 1; 
        gbcBotones.gridy = 1; // ¡Se colocan en la fila debajo de la pregunta!
        gbcBotones.weightx = 0.8; 
        gbcBotones.insets = new Insets(0, 5, 10, 10); 
        
        panelCentral.add(panelBotonesInferiores, gbcBotones);

        // --- ASIGNACIÓN DE EVENTOS (Solo se hace 1 vez) ---
        btnAnterior.addActionListener(e -> setQuestion(indiceActual - 1));
        btnSiguiente.addActionListener(e -> setQuestion(indiceActual + 1));
        btnMarcar.addActionListener(e -> uiquestions.get(indiceActual).alternarMarcar());
        btnCompleta.addActionListener(e -> uiquestions.get(indiceActual).alternarCompletar());
        
        // Iniciamos en la primera pregunta
        setQuestion(0);
        
        try{Thread.sleep(1000);}catch(Exception e){};
		contenedorBase.revalidate();
		contenedorBase.repaint();
        setVisible(true);
	}
     
   
	public void setQuestion(int index)
    {       
        if (panelPrincipal != null) 
        {
            panelCentral.remove(panelPrincipal);
        }
        /*
		if(indiceActual == index)
			return;
		*/
        indiceActual = index; // Guardamos dónde estamos parados
        
        panelPrincipal = uiquestions.get(index);
        panelPrincipal.setPreferredSize(new Dimension(0, 0));
        
        GridBagConstraints gbcDerecho = new GridBagConstraints();
        gbcDerecho.fill = GridBagConstraints.BOTH; 
        gbcDerecho.weighty = 1.0; 
        gbcDerecho.gridx = 1; 
        gbcDerecho.gridy = 0; // Fila superior derecha (la fila inferior tiene los botones)
        gbcDerecho.weightx = 0.85; 
        gbcDerecho.insets = new Insets(10, 5, 10, 10); 
        
        panelCentral.add(panelPrincipal, gbcDerecho);
        
        // --- CONTROL DE ESTADO DE LOS BOTONES ---
		if (uiquestions.get(index).getType() == QuestionType.INFO) 
		{
            btnMarcar.setEnabled(false);   
            btnCompleta.setEnabled(false); 
        }
		else
		{
            btnMarcar.setEnabled(true);   
            btnCompleta.setEnabled(true); 
		}
			
        btnAnterior.setEnabled(indiceActual > 0);
        btnSiguiente.setEnabled(indiceActual < uiquestions.size() - 1);
        
        panelCentral.revalidate(); 
        panelCentral.repaint();    
        
        panelPrincipal.defaultFocus();
    }
	
	public void actualizarDatosUsuario() 
	{
		if (examdto != null && cliente != null) {
			String info = String.format("Examen ID: %d | Matrícula: %s | Usuario: %s", 
                        examdto.getId(), 
                        cliente.getMatricula(), // Asegúrate de tener este getter en Cliente
                        cliente.getNombre());   // O el campo que uses para el nombre
			lblInfoUsuario.setText(info);
		}
	}
    
    public void windowActivated(WindowEvent e){}
    public void windowClosed(WindowEvent e){System.out.printf("\nCERRANDO");}
    public void windowClosing(WindowEvent e){System.out.printf("\nSALIENDO");}
    public void windowDeactivated(WindowEvent e){}
    public void windowDeiconified(WindowEvent e){}
    public void windowIconified(WindowEvent e){setExtendedState(Frame.NORMAL);}
    public void windowOpened(WindowEvent e){} 
}



// =====================================================================
// CLASE AUXILIAR: Permite que el FlowLayout salte de línea correctamente
// =====================================================================
class WrapLayout extends FlowLayout {

    public WrapLayout(int align, int hgap, int vgap) {
        super(align, hgap, vgap);
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        return layoutSize(target, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        return layoutSize(target, false);
    }

    private Dimension layoutSize(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            int targetWidth = target.getSize().width;
            
            // Si el contenedor está dentro de un JScrollPane, toma el ancho visible
            if (targetWidth == 0 && target.getParent() != null) {
                targetWidth = target.getParent().getSize().width;
            }
            if (targetWidth == 0) {
                targetWidth = Integer.MAX_VALUE;
            }

            int hgap = getHgap();
            int vgap = getVgap();
            Insets insets = target.getInsets();
            int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
            int maxWidth = targetWidth - horizontalInsetsAndGap;

            Dimension dim = new Dimension(0, 0);
            int rowWidth = 0;
            int rowHeight = 0;

            // Recorre los botones y calcula cuándo deben saltar de línea
            for (int i = 0; i < target.getComponentCount(); i++) {
                Component m = target.getComponent(i);
                if (m.isVisible()) {
                    Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                    
                    // Si añadir este botón supera el ancho del panel, salta de renglón
                    if (rowWidth + d.width > maxWidth && rowWidth > 0) {
                        dim.width = Math.max(dim.width, rowWidth);
                        dim.height += rowHeight + vgap;
                        rowWidth = 0;
                        rowHeight = 0;
                    }
                    rowWidth += d.width + hgap;
                    rowHeight = Math.max(rowHeight, d.height);
                }
            }
            dim.width = Math.max(dim.width, rowWidth);
            dim.height += rowHeight + insets.top + insets.bottom + vgap * 2;
            return dim;
        }
    }
}

class UtilidadesPortapapeles 
{

    public static void limpiarPortapapeles() {
        try {
            // Creamos una selección de texto vacía
            StringSelection seleccionVacia = new StringSelection("");
            
            // Obtenemos el portapapeles del sistema
            Clipboard portapapeles = Toolkit.getDefaultToolkit().getSystemClipboard();
            
            // Sobrescribimos el contenido actual con el texto vacío
            portapapeles.setContents(seleccionVacia, seleccionVacia);
            
            System.out.println("Portapapeles borrado con éxito.");
        } catch (Exception e) {
            System.out.println("Error al intentar limpiar el portapapeles: " + e.getMessage());
        }
    }
}