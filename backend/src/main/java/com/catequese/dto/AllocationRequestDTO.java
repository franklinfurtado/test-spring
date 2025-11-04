package com.catequese.dto;

// Validation imports removed - using basic validation in service layer

/**
 * DTO para requisição de alocação de turmas.
 */
public class AllocationRequestDTO {
    
    private Long centroId;
    private Long etapaId;
    private Long horarioId;
    private Integer anoLetivo;
    private Integer minStudentsPerClass;
    private Integer maxStudentsPerClass;
    private Integer idealStudentsPerClass;
    
    // Parâmetros opcionais para customização do algoritmo
    private Boolean prioritizeAgeGrouping = true;
    private Boolean allowMixedAgeGroups = false;
    private Integer maxAgeGapInClass = 3;
    private Boolean preferExperiencedTeachers = true;
    private Boolean optimizeRoomCapacity = true;
    
    // Construtores
    public AllocationRequestDTO() {}
    
    public AllocationRequestDTO(Long centroId, Long etapaId, Long horarioId, Integer anoLetivo) {
        this.centroId = centroId;
        this.etapaId = etapaId;
        this.horarioId = horarioId;
        this.anoLetivo = anoLetivo;
    }
    
    // Getters e Setters
    public Long getCentroId() {
        return centroId;
    }
    
    public void setCentroId(Long centroId) {
        this.centroId = centroId;
    }
    
    public Long getEtapaId() {
        return etapaId;
    }
    
    public void setEtapaId(Long etapaId) {
        this.etapaId = etapaId;
    }
    
    public Long getHorarioId() {
        return horarioId;
    }
    
    public void setHorarioId(Long horarioId) {
        this.horarioId = horarioId;
    }
    
    public Integer getAnoLetivo() {
        return anoLetivo;
    }
    
    public void setAnoLetivo(Integer anoLetivo) {
        this.anoLetivo = anoLetivo;
    }
    
    public Integer getMinStudentsPerClass() {
        return minStudentsPerClass;
    }
    
    public void setMinStudentsPerClass(Integer minStudentsPerClass) {
        this.minStudentsPerClass = minStudentsPerClass;
    }
    
    public Integer getMaxStudentsPerClass() {
        return maxStudentsPerClass;
    }
    
    public void setMaxStudentsPerClass(Integer maxStudentsPerClass) {
        this.maxStudentsPerClass = maxStudentsPerClass;
    }
    
    public Integer getIdealStudentsPerClass() {
        return idealStudentsPerClass;
    }
    
    public void setIdealStudentsPerClass(Integer idealStudentsPerClass) {
        this.idealStudentsPerClass = idealStudentsPerClass;
    }
    
    public Boolean getPrioritizeAgeGrouping() {
        return prioritizeAgeGrouping;
    }
    
    public void setPrioritizeAgeGrouping(Boolean prioritizeAgeGrouping) {
        this.prioritizeAgeGrouping = prioritizeAgeGrouping;
    }
    
    public Boolean getAllowMixedAgeGroups() {
        return allowMixedAgeGroups;
    }
    
    public void setAllowMixedAgeGroups(Boolean allowMixedAgeGroups) {
        this.allowMixedAgeGroups = allowMixedAgeGroups;
    }
    
    public Integer getMaxAgeGapInClass() {
        return maxAgeGapInClass;
    }
    
    public void setMaxAgeGapInClass(Integer maxAgeGapInClass) {
        this.maxAgeGapInClass = maxAgeGapInClass;
    }
    
    public Boolean getPreferExperiencedTeachers() {
        return preferExperiencedTeachers;
    }
    
    public void setPreferExperiencedTeachers(Boolean preferExperiencedTeachers) {
        this.preferExperiencedTeachers = preferExperiencedTeachers;
    }
    
    public Boolean getOptimizeRoomCapacity() {
        return optimizeRoomCapacity;
    }
    
    public void setOptimizeRoomCapacity(Boolean optimizeRoomCapacity) {
        this.optimizeRoomCapacity = optimizeRoomCapacity;
    }
    
    @Override
    public String toString() {
        return "AllocationRequestDTO{" +
                "centroId=" + centroId +
                ", etapaId=" + etapaId +
                ", horarioId=" + horarioId +
                ", anoLetivo=" + anoLetivo +
                ", minStudentsPerClass=" + minStudentsPerClass +
                ", maxStudentsPerClass=" + maxStudentsPerClass +
                ", idealStudentsPerClass=" + idealStudentsPerClass +
                '}';
    }
}