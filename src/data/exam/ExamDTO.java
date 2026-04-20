

package data.exam;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.google.gson.JsonSyntaxException;
import java.lang.reflect.Type;
import java.io.*;

import java.util.List;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;
// Objeto principal que representa el examen
public class ExamDTO 
{
	private String filename;
    private Long id;
    private String title;
    private String description;
    private List<QuestionDTO> questions;

    // Constructores, Getters y Setters
	public ExamDTO(){	}
	
    public ExamDTO(String filename)
	{
		questions = null;
		setFilename(filename);
		deserializar_json();
		
	}
	@Override
	public String toString()
	{
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(this);
		return json;
	}
	
	
	public String toStringWithoutSpaces()
	{
		Gson gson = new Gson();
        String json = gson.toJson(this);
		return json;
	}
	
	public static ExamDTO fromString(String exam)
	{
        Gson gson = new Gson();
		ExamDTO temp = null;
		try  
        {          
            //ESTABLECER EL TIPO DE OBJETO
            Type examType = new TypeToken<ExamDTO>() {}.getType();
            //LEER EL OBJETO DEL ARCHIVO
            temp = gson.fromJson(exam, examType);			
        } 
        catch (JsonSyntaxException e) 
        {
            System.out.println("ERROR AL DESERIALIZAR EXAMDTO");
            //e.printStackTrace();
			return null;
        }   
		return temp;
	}
	
	
	
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public List<QuestionDTO> getQuestions() { return questions; }
    public void setQuestions(List<QuestionDTO> questions) 
	{ 
		this.questions = questions; 
		
        for (int i = 0; i < this.questions.size(); i++) 
        {    	
			
			String urlImage = this.questions.get(i).getUrlImage();
			if (urlImage != null && !urlImage.trim().isEmpty())
			{				
				try
				{
					byte[] imageBytes = Files.readAllBytes(Paths.get(urlImage));					
					// 2. Encode bytes to Base64 string
					String encodedImage = Base64.getEncoder().encodeToString(imageBytes);
					this.questions.get(i).setBase64Image(encodedImage);
				}catch(IOException e)
				{
					e.printStackTrace();
				}
			}
		}
	}
	
	
	    
    private void serializar_json()
    {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        try (FileWriter writer = new FileWriter(filename)) 
        {
            //CONVERTIR LISTA A STRING JSON
            String json = gson.toJson(this);
            //GUARDAR STRING JSON EN EL ARCHIVO
            writer.write(json);
            System.out.println("Objetos guardado como JSON en Usuario.json");
        } catch (IOException e) 
        {
            System.out.println("ERROR AL SERIALIZAR JSON");
            //e.printStackTrace();
        }
       
    }
    
    private void deserializar_json()
    {
        Gson gson = new Gson();

        try (FileReader reader = new FileReader(filename)) 
        {          
            //ESTABLECER EL TIPO DE OBJETO
            Type examType = new TypeToken<ExamDTO>() {}.getType();
            //LEER EL OBJETO DEL ARCHIVO
            ExamDTO temp = gson.fromJson(reader, examType);
			if(temp!= null)
			{
				setId(temp.getId());
				setTitle(temp.getTitle());
				setDescription(temp.getDescription());
				setQuestions(temp.getQuestions());
			}
			
        } 
        catch (IOException e) 
        {
            System.out.println("ERROR AL DESERIALIZAR JSON");
            e.printStackTrace();
        }       
    }
}