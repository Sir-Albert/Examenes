package post;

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
	
}