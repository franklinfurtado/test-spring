package com.catequese.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/**
 * DTO para resultado final da aplicação de alocação de turmas.
 */
public class AllocationResultDTO {
    
    private Long executionTimeMs;
    private LocalDateTime allocationTimestamp;
    private String allocationId; // UUID para rastreamento
    private Boolean success;
    private String message;
    
    // Estatísticas da alocação aplicada
    private Integer totalEligibleStudents;
    private Integer totalAllocatedStudents;
    private Integer totalOverflowStudents;
    private Integer totalClassesCreated;
    private Integer totalEnrollmentsCreated;
    
    // Detalhes das turmas criadas
    private List<CreatedClassDTO> createdClasses = new ArrayList<>();
    
    // Estudantes não alocados
    private List<OverflowStudentDTO> overflowStudents = new ArrayList<>();
    
    // Matrículas criadas
    private List<EnrollmentDTO> enrollments = new ArrayList<>();
    
    // Relatório de execução
    private AllocationExecutionReportDTO executionReport;
    
    // Sugestões para próximas alocações
    private List<String> suggestions = new ArrayList<>();
    
    // Construtores
    public AllocationResultDTO() {
        this.allocationTimestamp = LocalDateTime.now();
        this.success = false;
    }
    
    public AllocationResultDTO(Boolean success, String message) {
        this();
        this.success = success;
        this.message = message;
    }
    
    // Getters e Setters
    public Long getExecutionTimeMs() {
        return executionTimeMs;
    }
    
    public void setExecutionTimeMs(Long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
    
    public LocalDateTime getAllocationTimestamp() {
        return allocationTimestamp;
    }
    
    public void setAllocationTimestamp(LocalDateTime allocationTimestamp) {
        this.allocationTimestamp = allocationTimestamp;
    }
    
    public String getAllocationId() {
        return allocationId;
    }
    
    public void setAllocationId(String allocationId) {
        this.allocationId = allocationId;
    }
    
    public Boolean getSuccess() {
        return success;
    }
    
    public void setSuccess(Boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public Integer getTotalEligibleStudents() {
        return totalEligibleStudents;
    }
    
    public void setTotalEligibleStudents(Integer totalEligibleStudents) {
        this.totalEligibleStudents = totalEligibleStudents;
    }
    
    public Integer getTotalAllocatedStudents() {
        return totalAllocatedStudents;
    }
    
    public void setTotalAllocatedStudents(Integer totalAllocatedStudents) {
        this.totalAllocatedStudents = totalAllocatedStudents;
    }
    
    public Integer getTotalOverflowStudents() {
        return totalOverflowStudents;
    }
    
    public void setTotalOverflowStudents(Integer totalOverflowStudents) {
        this.totalOverflowStudents = totalOverflowStudents;
    }
    
    public Integer getTotalClassesCreated() {
        return totalClassesCreated;
    }
    
    public void setTotalClassesCreated(Integer totalClassesCreated) {
        this.totalClassesCreated = totalClassesCreated;
    }
    
    public Integer getTotalEnrollmentsCreated() {
        return totalEnrollmentsCreated;
    }
    
    public void setTotalEnrollmentsCreated(Integer totalEnrollmentsCreated) {
        this.totalEnrollmentsCreated = totalEnrollmentsCreated;
    }
    
    public List<CreatedClassDTO> getCreatedClasses() {
        return createdClasses;
    }
    
    public void setCreatedClasses(List<CreatedClassDTO> createdClasses) {
        this.createdClasses = createdClasses;
    }
    
    public List<OverflowStudentDTO> getOverflowStudents() {
        return overflowStudents;
    }
    
    public void setOverflowStudents(List<OverflowStudentDTO> overflowStudents) {
        this.overflowStudents = overflowStudents;
    }
    
    public List<EnrollmentDTO> getEnrollments() {
        return enrollments;
    }
    
    public void setEnrollments(List<EnrollmentDTO> enrollments) {
        this.enrollments = enrollments;
    }
    
    public AllocationExecutionReportDTO getExecutionReport() {
        return executionReport;
    }
    
    public void setExecutionReport(AllocationExecutionReportDTO executionReport) {
        this.executionReport = executionReport;
    }
    
    public List<String> getSuggestions() {
        return suggestions;
    }
    
    public void setSuggestions(List<String> suggestions) {
        this.suggestions = suggestions;
    }
    
    // Métodos de conveniência
    public double getAllocationSuccessRate() {
        if (totalEligibleStudents == null || totalEligibleStudents == 0) {
            return 0.0;
        }
        return (double) totalAllocatedStudents / totalEligibleStudents * 100.0;
    }
    
    public boolean hasOverflow() {
        return totalOverflowStudents != null && totalOverflowStudents > 0;
    }
    
    // Classes internas para DTOs específicos
    public static class CreatedClassDTO {
        private Long turmaId;
        private String className;
        private String roomName;
        private String teacherName;
        private Integer studentCount;
        private String ageRange;
        private LocalDateTime creationTimestamp;
        private List<Long> enrolledStudentIds = new ArrayList<>();
        
        // Getters e Setters
        public Long getTurmaId() { return turmaId; }
        public void setTurmaId(Long turmaId) { this.turmaId = turmaId; }
        public String getClassName() { return className; }
        public void setClassName(String className) { this.className = className; }
        public String getRoomName() { return roomName; }
        public void setRoomName(String roomName) { this.roomName = roomName; }
        public String getTeacherName() { return teacherName; }
        public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
        public Integer getStudentCount() { return studentCount; }
        public void setStudentCount(Integer studentCount) { this.studentCount = studentCount; }
        public String getAgeRange() { return ageRange; }
        public void setAgeRange(String ageRange) { this.ageRange = ageRange; }
        public LocalDateTime getCreationTimestamp() { return creationTimestamp; }
        public void setCreationTimestamp(LocalDateTime creationTimestamp) { this.creationTimestamp = creationTimestamp; }
        public List<Long> getEnrolledStudentIds() { return enrolledStudentIds; }
        public void setEnrolledStudentIds(List<Long> enrolledStudentIds) { this.enrolledStudentIds = enrolledStudentIds; }
    }
    
    public static class OverflowStudentDTO {
        private Long studentId;
        private String studentName;
        private Integer age;
        private String reason;
        private List<String> alternativeSuggestions = new ArrayList<>();
        private Boolean addedToWaitlist = false;
        
        // Getters e Setters
        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
        public String getStudentName() { return studentName; }
        public void setStudentName(String studentName) { this.studentName = studentName; }
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public List<String> getAlternativeSuggestions() { return alternativeSuggestions; }
        public void setAlternativeSuggestions(List<String> alternativeSuggestions) { this.alternativeSuggestions = alternativeSuggestions; }
        public Boolean getAddedToWaitlist() { return addedToWaitlist; }
        public void setAddedToWaitlist(Boolean addedToWaitlist) { this.addedToWaitlist = addedToWaitlist; }
    }
    
    public static class EnrollmentDTO {
        private Long matriculaId;
        private Long studentId;
        private String studentName;
        private Long turmaId;
        private String className;
        private LocalDateTime enrollmentDate;
        private String status;
        
        // Getters e Setters
        public Long getMatriculaId() { return matriculaId; }
        public void setMatriculaId(Long matriculaId) { this.matriculaId = matriculaId; }
        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
        public String getStudentName() { return studentName; }
        public void setStudentName(String studentName) { this.studentName = studentName; }
        public Long getTurmaId() { return turmaId; }
        public void setTurmaId(Long turmaId) { this.turmaId = turmaId; }
        public String getClassName() { return className; }
        public void setClassName(String className) { this.className = className; }
        public LocalDateTime getEnrollmentDate() { return enrollmentDate; }
        public void setEnrollmentDate(LocalDateTime enrollmentDate) { this.enrollmentDate = enrollmentDate; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
    
    public static class AllocationExecutionReportDTO {
        private String algorithmVersion;
        private Map<String, Object> parameters;
        private List<String> executionSteps = new ArrayList<>();
        private List<String> warnings = new ArrayList<>();
        private Map<String, Long> performanceMetrics;
        
        // Getters e Setters
        public String getAlgorithmVersion() { return algorithmVersion; }
        public void setAlgorithmVersion(String algorithmVersion) { this.algorithmVersion = algorithmVersion; }
        public Map<String, Object> getParameters() { return parameters; }
        public void setParameters(Map<String, Object> parameters) { this.parameters = parameters; }
        public List<String> getExecutionSteps() { return executionSteps; }
        public void setExecutionSteps(List<String> executionSteps) { this.executionSteps = executionSteps; }
        public List<String> getWarnings() { return warnings; }
        public void setWarnings(List<String> warnings) { this.warnings = warnings; }
        public Map<String, Long> getPerformanceMetrics() { return performanceMetrics; }
        public void setPerformanceMetrics(Map<String, Long> performanceMetrics) { this.performanceMetrics = performanceMetrics; }
    }
}