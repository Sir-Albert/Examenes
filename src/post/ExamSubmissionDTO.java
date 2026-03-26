package post;


import java.util.List;
public class ExamSubmissionDTO 
{
    private Long examId;
    private Long studentId; // Para identificar quién hizo el examen
    private List<AnswerDTO> answers;

    // Getters y Setters...
    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }
    
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    
    public List<AnswerDTO> getAnswers() { return answers; }
    public void setAnswers(List<AnswerDTO> answers) { this.answers = answers; }
}