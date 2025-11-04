package com.catequese.dto;

import java.util.List;
import java.util.ArrayList;

/**
 * DTO para resultado de simulação de alocação de turmas.
 */
public class AllocationSimulationDTO {
    
    private Long executionTimeMs;
    private Integer totalEligibleStudents;
    private Integer totalAllocatedStudents;
    private Integer totalOverflowStudents;
    private Integer totalClassesCreated;
    private Integer totalRoomsUsed;
    private Integer totalTeachersAssigned;
    private Double averageClassSize;
    private Double averageRoomUtilization;
    
    // Detalhes das turmas simuladas
    private List<SimulatedClassDTO> simulatedClasses = new ArrayList<>();
    
    // Estudantes que não puderam ser alocados
    private List<OverflowStudentDTO> overflowStudents = new ArrayList<>();
    
    // Sugestões para resolver problemas de alocação
    private List<String> suggestions = new ArrayList<>();
    
    // Estatísticas por faixa etária
    private List<AgeGroupStatisticsDTO> ageGroupStatistics = new ArrayList<>();
    
    // Warnings e alertas
    private List<String> warnings = new ArrayList<>();
    
    // Métricas de qualidade da alocação
    private AllocationQualityMetricsDTO qualityMetrics;
    
    // Construtores
    public AllocationSimulationDTO() {}
    
    // Getters e Setters
    public Long getExecutionTimeMs() {
        return executionTimeMs;
    }
    
    public void setExecutionTimeMs(Long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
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
    
    public Integer getTotalRoomsUsed() {
        return totalRoomsUsed;
    }
    
    public void setTotalRoomsUsed(Integer totalRoomsUsed) {
        this.totalRoomsUsed = totalRoomsUsed;
    }
    
    public Integer getTotalTeachersAssigned() {
        return totalTeachersAssigned;
    }
    
    public void setTotalTeachersAssigned(Integer totalTeachersAssigned) {
        this.totalTeachersAssigned = totalTeachersAssigned;
    }
    
    public Double getAverageClassSize() {
        return averageClassSize;
    }
    
    public void setAverageClassSize(Double averageClassSize) {
        this.averageClassSize = averageClassSize;
    }
    
    public Double getAverageRoomUtilization() {
        return averageRoomUtilization;
    }
    
    public void setAverageRoomUtilization(Double averageRoomUtilization) {
        this.averageRoomUtilization = averageRoomUtilization;
    }
    
    public List<SimulatedClassDTO> getSimulatedClasses() {
        return simulatedClasses;
    }
    
    public void setSimulatedClasses(List<SimulatedClassDTO> simulatedClasses) {
        this.simulatedClasses = simulatedClasses;
    }
    
    public List<OverflowStudentDTO> getOverflowStudents() {
        return overflowStudents;
    }
    
    public void setOverflowStudents(List<OverflowStudentDTO> overflowStudents) {
        this.overflowStudents = overflowStudents;
    }
    
    public List<String> getSuggestions() {
        return suggestions;
    }
    
    public void setSuggestions(List<String> suggestions) {
        this.suggestions = suggestions;
    }
    
    public List<AgeGroupStatisticsDTO> getAgeGroupStatistics() {
        return ageGroupStatistics;
    }
    
    public void setAgeGroupStatistics(List<AgeGroupStatisticsDTO> ageGroupStatistics) {
        this.ageGroupStatistics = ageGroupStatistics;
    }
    
    public List<String> getWarnings() {
        return warnings;
    }
    
    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }
    
    public AllocationQualityMetricsDTO getQualityMetrics() {
        return qualityMetrics;
    }
    
    public void setQualityMetrics(AllocationQualityMetricsDTO qualityMetrics) {
        this.qualityMetrics = qualityMetrics;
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
    
    public boolean hasWarnings() {
        return warnings != null && !warnings.isEmpty();
    }
    
    // Classes internas para DTOs específicos
    public static class SimulatedClassDTO {
        private String className;
        private String roomName;
        private Integer roomCapacity;
        private String teacherName;
        private Integer studentCount;
        private String ageRange;
        private Double roomUtilization;
        private List<String> studentNames = new ArrayList<>();
        
        // Getters e Setters
        public String getClassName() { return className; }
        public void setClassName(String className) { this.className = className; }
        public String getRoomName() { return roomName; }
        public void setRoomName(String roomName) { this.roomName = roomName; }
        public Integer getRoomCapacity() { return roomCapacity; }
        public void setRoomCapacity(Integer roomCapacity) { this.roomCapacity = roomCapacity; }
        public String getTeacherName() { return teacherName; }
        public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
        public Integer getStudentCount() { return studentCount; }
        public void setStudentCount(Integer studentCount) { this.studentCount = studentCount; }
        public String getAgeRange() { return ageRange; }
        public void setAgeRange(String ageRange) { this.ageRange = ageRange; }
        public Double getRoomUtilization() { return roomUtilization; }
        public void setRoomUtilization(Double roomUtilization) { this.roomUtilization = roomUtilization; }
        public List<String> getStudentNames() { return studentNames; }
        public void setStudentNames(List<String> studentNames) { this.studentNames = studentNames; }
    }
    
    public static class OverflowStudentDTO {
        private String studentName;
        private Integer age;
        private String reason;
        private List<String> alternativeSuggestions = new ArrayList<>();
        
        // Getters e Setters
        public String getStudentName() { return studentName; }
        public void setStudentName(String studentName) { this.studentName = studentName; }
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public List<String> getAlternativeSuggestions() { return alternativeSuggestions; }
        public void setAlternativeSuggestions(List<String> alternativeSuggestions) { this.alternativeSuggestions = alternativeSuggestions; }
    }
    
    public static class AgeGroupStatisticsDTO {
        private String ageGroup;
        private Integer totalStudents;
        private Integer allocatedStudents;
        private Integer overflowStudents;
        private Integer classesCreated;
        
        // Getters e Setters
        public String getAgeGroup() { return ageGroup; }
        public void setAgeGroup(String ageGroup) { this.ageGroup = ageGroup; }
        public Integer getTotalStudents() { return totalStudents; }
        public void setTotalStudents(Integer totalStudents) { this.totalStudents = totalStudents; }
        public Integer getAllocatedStudents() { return allocatedStudents; }
        public void setAllocatedStudents(Integer allocatedStudents) { this.allocatedStudents = allocatedStudents; }
        public Integer getOverflowStudents() { return overflowStudents; }
        public void setOverflowStudents(Integer overflowStudents) { this.overflowStudents = overflowStudents; }
        public Integer getClassesCreated() { return classesCreated; }
        public void setClassesCreated(Integer classesCreated) { this.classesCreated = classesCreated; }
    }
    
    public static class AllocationQualityMetricsDTO {
        private Double balanceScore; // Quão bem balanceadas estão as turmas
        private Double utilizationScore; // Quão bem utilizadas estão as salas
        private Double ageGroupingScore; // Quão bem agrupadas estão as idades
        private Double teacherMatchScore; // Quão bem os catequistas foram alocados
        private Double overallScore; // Score geral da alocação
        
        // Getters e Setters
        public Double getBalanceScore() { return balanceScore; }
        public void setBalanceScore(Double balanceScore) { this.balanceScore = balanceScore; }
        public Double getUtilizationScore() { return utilizationScore; }
        public void setUtilizationScore(Double utilizationScore) { this.utilizationScore = utilizationScore; }
        public Double getAgeGroupingScore() { return ageGroupingScore; }
        public void setAgeGroupingScore(Double ageGroupingScore) { this.ageGroupingScore = ageGroupingScore; }
        public Double getTeacherMatchScore() { return teacherMatchScore; }
        public void setTeacherMatchScore(Double teacherMatchScore) { this.teacherMatchScore = teacherMatchScore; }
        public Double getOverallScore() { return overallScore; }
        public void setOverallScore(Double overallScore) { this.overallScore = overallScore; }
    }
}