
package data.exam;


import data.submission.*;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.io.*;
import java.util.*;



public class ExamPackage
{
	private ExamDTO examDTO;
	private ExamSubmissionDTO examSUB;
	
	public ExamPackage(ExamDTO examDTO,ExamSubmissionDTO examSUB)
	{
		this.examDTO = examDTO;
		this.examSUB = examSUB;
	}
	
	public ExamDTO getExamDTO(){return examDTO;}
	public ExamSubmissionDTO getExamSUB(){return examSUB;}
	
	public static String to_json(ExamPackage exampackage)
	{
		
		//Gson gson = new GsonBuilder().setPrettyPrinting().create();
		Gson gson = new Gson();
        String json = gson.toJson(exampackage);
		return json;
	}
	
	public static ExamPackage from_json(String exampackage)
	{
		
        Gson gson = new Gson();
		ExamPackage tmp = null;
          
		//ESTABLECER EL TIPO DE OBJETO
		Type ExamPackageType = new TypeToken<ExamPackage>() {}.getType();
		//LEER EL OBJETO DEL ARCHIVO
		tmp = gson.fromJson(exampackage, ExamPackageType);
		if(tmp!=null)
		{                
			return tmp;
		}
     
		return null;
	}

}
