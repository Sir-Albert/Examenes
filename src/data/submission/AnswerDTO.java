package data.submission;

import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.io.*;


public class AnswerDTO 
{
    private Long questionId;
    
    // Se usa si la pregunta era MULTIPLE_CHOICE (puede ser null)
    private Long selectedOptionId; 
    
    // Se usa si la pregunta era OPEN_ENDED (puede ser null)
    private String textResponse;   

    // NUEVO: Se usa si la pregunta era MATCHING (puede ser null)
    // Llave: ID del MatchPair (el enunciado), Valor: La respuesta seleccionada
    private Map<Long, String> matchingResponses;

    // Getters y Setters...
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    
    public Long getSelectedOptionId() { return selectedOptionId; }
    public void setSelectedOptionId(Long selectedOptionId) { this.selectedOptionId = selectedOptionId; }
    
    public String getTextResponse() { return textResponse; }
    public void setTextResponse(String textResponse) { this.textResponse = textResponse; }

    // Nuevos Getters y Setters para Matching
    public Map<Long, String> getMatchingResponses() { return matchingResponses; }
    public void setMatchingResponses(Map<Long, String> matchingResponses) { this.matchingResponses = matchingResponses; }
	
	@Override
	public String toString()
	{
		//Gson gson = new GsonBuilder().setPrettyPrinting().create();
		Gson gson = new Gson();
        String json = gson.toJson(this);
		return json;
	}
	
	
	 @Override
	public boolean equals(Object obj)
	{
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass()) 
			return false;
		AnswerDTO otro = (AnswerDTO) obj; 
		if(getQuestionId() == otro.getQuestionId())
			return true;
		return false;
	}  
	
}