package data.submission;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.io.*;
import java.util.*;


import java.util.List;
public class ExamSubmissionDTO 
{
    private Long examId;
    private Long studentId; // Para identificar quién hizo el examen
    private List<AnswerDTO> answers;
	
		
	public ExamSubmissionDTO()
	{
		this.studentId = Long.valueOf(0);
		answers = new ArrayList<AnswerDTO>();
	}
	
	public ExamSubmissionDTO(Long studentId)
	{
		this.studentId = studentId;
		answers = new ArrayList<AnswerDTO>();
	}
	
    // Getters y Setters...
    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }
    
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    
    public List<AnswerDTO> getAnswers() { return answers; }
    public void setAnswers(List<AnswerDTO> answers) { this.answers = answers; }
	
	public void addAnswerDTO(String msg)
	{
		AnswerDTO answer = deserializar_json(msg);
		int index = answers.indexOf(answer);
		if( index>=0)
		{
			answers.set(index,answer);
		}
		else
		{
			answers.add(answer);
		}		
	}
	
	private AnswerDTO deserializar_json(String answers)
    {
		AnswerDTO temp = null;
        Gson gson = new Gson();        
		Type answerType = new TypeToken<AnswerDTO>() {}.getType();
		temp = gson.fromJson(answers, answerType);		
		return temp;
    }
	
	public String toString()
	{
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		//Gson gson = new Gson();
        String json = gson.toJson(this);
		return json;
	}
	
	
	public static void to_file(String file,ExamSubmissionDTO examsubmissinDTO)
    {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        try (FileWriter writer = new FileWriter(file)) 
        {
            //CONVERTIR LISTA A STRING JSON
            String json = gson.toJson(examsubmissinDTO);
            //GUARDAR STRING JSON EN EL ARCHIVO
            writer.write(json);
            //System.out.println("Objetos guardado como JSON en Usuario.json");
        } catch (IOException e) 
        {
            System.out.println("ERROR AL SERIALIZAR JSON: "+examsubmissinDTO.getStudentId().toString());
            e.printStackTrace();
        }
       
    }
    
    public static ExamSubmissionDTO from_file(String file)
    {
        Gson gson = new Gson();
		ExamSubmissionDTO tmp = null;
        try (FileReader reader = new FileReader(file)) 
        {          
            //ESTABLECER EL TIPO DE OBJETO
            Type ExamSubmissionDTOType = new TypeToken<ExamSubmissionDTO>() {}.getType();
            //LEER EL OBJETO DEL ARCHIVO
            tmp = gson.fromJson(reader, ExamSubmissionDTOType);
            if(tmp!=null)
            {                
				return tmp;
            }
        } 
        catch (IOException e) 
        {
            System.out.println("ERROR AL DESERIALIZAR JSON");
            //e.printStackTrace();
        }  
		return null;
    }
	
}