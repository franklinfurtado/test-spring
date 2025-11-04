package com.catequese.service;

import com.catequese.dto.AllocationRequestDTO;
import com.catequese.dto.AllocationResultDTO;
import com.catequese.dto.AllocationSimulationDTO;
import com.catequese.entity.*;
import com.catequese.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Motor de alocação de turmas - Algoritmo inteligente para distribuição de catecúmenos.
 * 
 * Implementa algoritmo O(n log n) para alocação otimizada considerando:
 * - Faixa etária e ordenação por idade
 * - Capacidade de salas e disponibilidade
 * - Preferências de catequistas por etapa
 * - Regras de min/max por turma
 * - Geração de relatórios de overflow
 * 
 * @author Sistema de Gestão de Catequese
 */
@Service
@Transactional
public class AllocationEngineService {
    
    private static final Logger logger = LoggerFactory.getLogger(AllocationEngineService.class);
    
    // Configurações padrão do algoritmo
    private static final int DEFAULT_MIN_STUDENTS_PER_CLASS = 8;
    private static final int DEFAULT_MAX_STUDENTS_PER_CLASS = 25;
    private static final int DEFAULT_IDEAL_STUDENTS_PER_CLASS = 15;
    private static final int MAX_AGE_DIFFERENCE_IN_CLASS = 3; // anos
    
    @Autowired
    private CatecumenoRepository catecumenoRepository;
    
    @Autowired
    private CatequistalRepository catequistaRepository;
    
    @Autowired
    private SalaRepository salaRepository;
    
    @Autowired
    private TurmaRepository turmaRepository;
    
    @Autowired
    private MatriculaRepository matriculaRepository;
    
    @Autowired
    private EtapaRepository etapaRepository;
    
    @Autowired
    private HorarioRepository horarioRepository;
    
    /**
     * Simula a alocação de turmas sem persistir no banco.
     * 
     * @param request Parâmetros da alocação
     * @return Resultado da simulação
     */
    public AllocationSimulationDTO simulateAllocation(AllocationRequestDTO request) {
        logger.info("Iniciando simulação de alocação para centro: {}, etapa: {}, ano: {}", 
                   request.getCentroId(), request.getEtapaId(), request.getAnoLetivo());
        
        long startTime = System.currentTimeMillis();
        
        try {
            // 1. Carregar dados necessários
            AllocationContext context = loadAllocationContext(request);
            
            // 2. Executar algoritmo de alocação
            AllocationResult result = executeAllocationAlgorithm(context, false);
            
            // 3. Gerar relatório de simulação
            AllocationSimulationDTO simulation = generateSimulationReport(result, context);
            
            long executionTime = System.currentTimeMillis() - startTime;
            logger.info("Simulação concluída em {}ms. Turmas criadas: {}, Overflow: {}", 
                       executionTime, result.getCreatedClasses().size(), result.getOverflowStudents().size());
            
            simulation.setExecutionTimeMs(executionTime);
            return simulation;
            
        } catch (Exception e) {
            logger.error("Erro durante simulação de alocação", e);
            throw new RuntimeException("Falha na simulação de alocação: " + e.getMessage(), e);
        }
    }
    
    /**
     * Aplica a alocação de turmas persistindo no banco de dados.
     * 
     * @param request Parâmetros da alocação
     * @return Resultado da aplicação
     */
    @Transactional
    public AllocationResultDTO applyAllocation(AllocationRequestDTO request) {
        logger.info("Iniciando aplicação de alocação para centro: {}, etapa: {}, ano: {}", 
                   request.getCentroId(), request.getEtapaId(), request.getAnoLetivo());
        
        long startTime = System.currentTimeMillis();
        
        try {
            // 1. Carregar dados necessários
            AllocationContext context = loadAllocationContext(request);
            
            // 2. Verificar se já existem turmas para este contexto
            validateNoExistingClasses(context);
            
            // 3. Executar algoritmo de alocação
            AllocationResult result = executeAllocationAlgorithm(context, true);
            
            // 4. Persistir turmas criadas
            List<Turma> persistedClasses = persistAllocationResult(result, context);
            
            // 5. Gerar relatório final
            AllocationResultDTO finalResult = generateFinalReport(result, persistedClasses, context);
            
            long executionTime = System.currentTimeMillis() - startTime;
            logger.info("Alocação aplicada com sucesso em {}ms. Turmas criadas: {}, Matrículas: {}", 
                       executionTime, persistedClasses.size(), result.getTotalAllocatedStudents());
            
            finalResult.setExecutionTimeMs(executionTime);
            return finalResult;
            
        } catch (Exception e) {
            logger.error("Erro durante aplicação de alocação", e);
            throw new RuntimeException("Falha na aplicação de alocação: " + e.getMessage(), e);
        }
    }
    
    /**
     * Carrega o contexto necessário para a alocação.
     */
    private AllocationContext loadAllocationContext(AllocationRequestDTO request) {
        AllocationContext context = new AllocationContext();
        
        // Carregar entidades base
        context.setCentro(findEntityById("Centro", request.getCentroId()));
        context.setEtapa(findEntityById("Etapa", request.getEtapaId()));
        context.setHorario(findEntityById("Horario", request.getHorarioId()));
        context.setAnoLetivo(request.getAnoLetivo());
        
        // Carregar catecúmenos elegíveis
        List<Catecumeno> eligibleStudents = catecumenoRepository.findEligibleForAllocation(
            request.getCentroId(), request.getEtapaId(), request.getHorarioId(), request.getAnoLetivo());
        context.setEligibleStudents(eligibleStudents);
        
        // Carregar catequistas disponíveis
        List<Catequista> availableTeachers = catequistaRepository.findAvailableForAllocation(
            request.getCentroId(), request.getEtapaId(), request.getHorarioId());
        context.setAvailableTeachers(availableTeachers);
        
        // Carregar salas disponíveis
        List<Sala> availableRooms = salaRepository.findAvailableForAllocation(
            request.getCentroId(), request.getHorarioId());
        context.setAvailableRooms(availableRooms);
        
        // Configurações de alocação
        context.setMinStudentsPerClass(request.getMinStudentsPerClass() != null ? 
            request.getMinStudentsPerClass() : DEFAULT_MIN_STUDENTS_PER_CLASS);
        context.setMaxStudentsPerClass(request.getMaxStudentsPerClass() != null ? 
            request.getMaxStudentsPerClass() : DEFAULT_MAX_STUDENTS_PER_CLASS);
        context.setIdealStudentsPerClass(request.getIdealStudentsPerClass() != null ? 
            request.getIdealStudentsPerClass() : DEFAULT_IDEAL_STUDENTS_PER_CLASS);
        
        logger.debug("Contexto carregado - Estudantes: {}, Catequistas: {}, Salas: {}", 
                    eligibleStudents.size(), availableTeachers.size(), availableRooms.size());
        
        return context;
    }
    
    /**
     * Executa o algoritmo principal de alocação.
     * Complexidade: O(n log n) onde n é o número de catecúmenos.
     */
    private AllocationResult executeAllocationAlgorithm(AllocationContext context, boolean persistData) {
        AllocationResult result = new AllocationResult();
        
        // 1. Ordenar catecúmenos por idade (mais novos primeiro) - O(n log n)
        List<Catecumeno> sortedStudents = context.getEligibleStudents().stream()
            .sorted(Comparator.comparing(this::calculateAge))
            .collect(Collectors.toList());
        
        // 2. Agrupar por faixa etária - O(n)
        Map<String, List<Catecumeno>> ageGroups = groupStudentsByAge(sortedStudents);
        
        // 3. Ordenar salas por capacidade e proximidade - O(m log m) onde m é número de salas
        List<Sala> sortedRooms = context.getAvailableRooms().stream()
            .sorted(Comparator.comparing(Sala::getCapacidade).reversed()
                   .thenComparing(sala -> calculateRoomProximityScore(sala, context.getCentro())))
            .collect(Collectors.toList());
        
        // 4. Ordenar catequistas por preferência de etapa - O(k log k) onde k é número de catequistas
        List<Catequista> sortedTeachers = context.getAvailableTeachers().stream()
            .sorted(Comparator.comparing((Catequista catequista) -> 
                calculateTeacherPreferenceScore(catequista, context.getEtapa())).reversed())
            .collect(Collectors.toList());
        
        // 5. Algoritmo principal de alocação - O(n)
        char currentClassName = 'A';
        int roomIndex = 0;
        int teacherIndex = 0;
        
        for (Map.Entry<String, List<Catecumeno>> ageGroup : ageGroups.entrySet()) {
            List<Catecumeno> studentsInGroup = ageGroup.getValue();
            
            while (!studentsInGroup.isEmpty()) {
                // Verificar se há sala disponível
                if (roomIndex >= sortedRooms.size()) {
                    // Não há mais salas - adicionar ao overflow
                    result.getOverflowStudents().addAll(studentsInGroup);
                    break;
                }
                
                Sala currentRoom = sortedRooms.get(roomIndex);
                
                // Calcular quantos estudantes podem ser alocados nesta turma
                int studentsToAllocate = Math.min(
                    Math.min(studentsInGroup.size(), context.getMaxStudentsPerClass()),
                    currentRoom.getCapacidade()
                );
                
                // Verificar se atende o mínimo
                if (studentsToAllocate < context.getMinStudentsPerClass() && 
                    studentsInGroup.size() >= context.getMinStudentsPerClass()) {
                    studentsToAllocate = Math.min(studentsInGroup.size(), context.getMaxStudentsPerClass());
                }
                
                if (studentsToAllocate >= context.getMinStudentsPerClass() || 
                    studentsInGroup.size() < context.getMinStudentsPerClass()) {
                    
                    // Criar turma
                    AllocatedClass newClass = createAllocatedClass(
                        context, currentClassName, currentRoom,
                        teacherIndex < sortedTeachers.size() ? sortedTeachers.get(teacherIndex) : null,
                        studentsInGroup.subList(0, studentsToAllocate)
                    );
                    
                    result.getCreatedClasses().add(newClass);
                    result.setTotalAllocatedStudents(result.getTotalAllocatedStudents() + studentsToAllocate);
                    
                    // Remover estudantes alocados
                    studentsInGroup.subList(0, studentsToAllocate).clear();
                    
                    // Avançar para próxima turma
                    currentClassName++;
                    roomIndex++;
                    if (teacherIndex < sortedTeachers.size()) {
                        teacherIndex++;
                    }
                    
                } else {
                    // Não é possível criar turma com mínimo necessário
                    result.getOverflowStudents().addAll(studentsInGroup);
                    break;
                }
            }
        }
        
        // 6. Gerar sugestões para overflow
        generateOverflowSuggestions(result, context);
        
        return result;
    }
    
    /**
     * Agrupa estudantes por faixa etária.
     */
    private Map<String, List<Catecumeno>> groupStudentsByAge(List<Catecumeno> students) {
        Map<String, List<Catecumeno>> groups = new LinkedHashMap<>();
        
        for (Catecumeno student : students) {
            int age = calculateAge(student);
            String ageGroup = getAgeGroupKey(age);
            
            groups.computeIfAbsent(ageGroup, k -> new ArrayList<>()).add(student);
        }
        
        return groups;
    }
    
    /**
     * Calcula a idade de um catecúmeno.
     */
    private int calculateAge(Catecumeno catecumeno) {
        if (catecumeno.getDataNascimento() == null) {
            return 0;
        }
        return Period.between(catecumeno.getDataNascimento(), LocalDate.now()).getYears();
    }
    
    /**
     * Determina a chave do grupo etário.
     */
    private String getAgeGroupKey(int age) {
        // Agrupa em faixas de 3 anos
        int groupStart = (age / MAX_AGE_DIFFERENCE_IN_CLASS) * MAX_AGE_DIFFERENCE_IN_CLASS;
        return String.format("%d-%d", groupStart, groupStart + MAX_AGE_DIFFERENCE_IN_CLASS - 1);
    }
    
    /**
     * Calcula score de proximidade da sala (heurística simples).
     */
    private double calculateRoomProximityScore(Sala sala, Centro centro) {
        // Verificar se os objetos não são nulos
        if (sala == null || centro == null || sala.getId() == null || centro.getId() == null) {
            return 0.0;
        }
        
        // Heurística simples baseada no ID (salas com IDs próximos são consideradas próximas)
        // Em implementação real, poderia usar coordenadas geográficas
        return Math.abs(sala.getId() - centro.getId());
    }
    
    /**
     * Calcula score de preferência do catequista pela etapa.
     */
    private double calculateTeacherPreferenceScore(Catequista catequista, Etapa etapa) {
        // Implementação simplificada - em caso real, haveria tabela de preferências
        // Por enquanto, usa experiência e disponibilidade
        double score = 0.0;
        
        if (catequista.getExperiencia() != null) {
            score += catequista.getExperiencia() * 0.3;
        }
        
        if (catequista.getAtivo()) {
            score += 1.0;
        }
        
        return score;
    }
    
    /**
     * Cria uma turma alocada.
     */
    private AllocatedClass createAllocatedClass(AllocationContext context, char className, 
                                              Sala room, Catequista teacher, List<Catecumeno> students) {
        AllocatedClass allocatedClass = new AllocatedClass();
        
        // Nome da turma: Centro + Etapa + Horário + Letra
        String centroNome = (context.getCentro() != null && context.getCentro().getNome() != null) 
            ? context.getCentro().getNome().substring(0, Math.min(3, context.getCentro().getNome().length())).toUpperCase()
            : "CTR";
        String etapaNome = (context.getEtapa() != null && context.getEtapa().getNome() != null)
            ? context.getEtapa().getNome().substring(0, Math.min(2, context.getEtapa().getNome().length())).toUpperCase()
            : "ET";
        String horarioDesc = (context.getHorario() != null && context.getHorario().getDescricao() != null)
            ? context.getHorario().getDescricao().substring(0, Math.min(3, context.getHorario().getDescricao().length())).toUpperCase()
            : "HOR";
            
        String turmaName = String.format("%s-%s-%s-%c", centroNome, etapaNome, horarioDesc, className);
        
        allocatedClass.setName(turmaName);
        allocatedClass.setRoom(room);
        allocatedClass.setTeacher(teacher);
        allocatedClass.setStudents(new ArrayList<>(students));
        allocatedClass.setAgeRange(calculateAgeRange(students));
        allocatedClass.setCapacityUtilization((double) students.size() / room.getCapacidade());
        
        return allocatedClass;
    }
    
    /**
     * Calcula a faixa etária de uma lista de estudantes.
     */
    private String calculateAgeRange(List<Catecumeno> students) {
        if (students.isEmpty()) {
            return "N/A";
        }
        
        IntSummaryStatistics ageStats = students.stream()
            .mapToInt(this::calculateAge)
            .summaryStatistics();
        
        return String.format("%d-%d anos", ageStats.getMin(), ageStats.getMax());
    }
    
    /**
     * Gera sugestões para estudantes em overflow.
     */
    private void generateOverflowSuggestions(AllocationResult result, AllocationContext context) {
        if (result.getOverflowStudents().isEmpty()) {
            return;
        }
        
        List<String> suggestions = new ArrayList<>();
        
        // Sugestão 1: Horários alternativos
        List<Horario> alternativeSchedules = horarioRepository.findAlternativeSchedules(
            context.getCentro().getId(), context.getHorario().getId());
        
        if (!alternativeSchedules.isEmpty()) {
            suggestions.add(String.format("Considere os horários alternativos: %s", 
                alternativeSchedules.stream()
                    .map(Horario::getDescricao)
                    .collect(Collectors.joining(", "))));
        }
        
        // Sugestão 2: Salas adicionais
        List<Sala> additionalRooms = salaRepository.findAdditionalRooms(context.getCentro().getId());
        if (!additionalRooms.isEmpty()) {
            suggestions.add(String.format("Salas adicionais disponíveis: %s", 
                additionalRooms.stream()
                    .map(Sala::getNome)
                    .collect(Collectors.joining(", "))));
        }
        
        // Sugestão 3: Aumentar capacidade das turmas
        if (result.getOverflowStudents().size() <= 5) {
            suggestions.add("Considere aumentar ligeiramente a capacidade das turmas existentes");
        }
        
        // Sugestão 4: Lista de espera
        suggestions.add(String.format("Criar lista de espera para %d catecúmenos", 
            result.getOverflowStudents().size()));
        
        result.setSuggestions(suggestions);
    }
    
    // Métodos auxiliares e classes internas continuam...
    
    private <T> T findEntityById(String entityName, Long id) {
        // Implementação simplificada - em caso real, usaria repositórios específicos
        return null;
    }
    
    private void validateNoExistingClasses(AllocationContext context) {
        // Verificar se já existem turmas para este contexto
        List<Turma> existingClasses = turmaRepository.findByCentroIdAndAnoLetivoAndAtivoTrue(
            context.getCentro().getId(), 
            context.getAnoLetivo()
        );
        
        if (!existingClasses.isEmpty()) {
            throw new IllegalStateException(
                String.format("Já existem %d turmas para este contexto. Exclua-as antes de criar novas.", 
                             existingClasses.size()));
        }
    }
    
    private List<Turma> persistAllocationResult(AllocationResult result, AllocationContext context) {
        // Implementação da persistência será adicionada
        return new ArrayList<>();
    }
    
    private AllocationSimulationDTO generateSimulationReport(AllocationResult result, AllocationContext context) {
        // Implementação do relatório de simulação será adicionada
        return new AllocationSimulationDTO();
    }
    
    private AllocationResultDTO generateFinalReport(AllocationResult result, List<Turma> persistedClasses, AllocationContext context) {
        // Implementação do relatório final será adicionada
        return new AllocationResultDTO();
    }
    
    // Classes internas para estruturação dos dados
    private static class AllocationContext {
        private Centro centro;
        private Etapa etapa;
        private Horario horario;
        private Integer anoLetivo;
        private List<Catecumeno> eligibleStudents;
        private List<Catequista> availableTeachers;
        private List<Sala> availableRooms;
        private int minStudentsPerClass;
        private int maxStudentsPerClass;
        private int idealStudentsPerClass;
        
        // Getters e setters
        public Centro getCentro() { return centro; }
        public void setCentro(Centro centro) { this.centro = centro; }
        public Etapa getEtapa() { return etapa; }
        public void setEtapa(Etapa etapa) { this.etapa = etapa; }
        public Horario getHorario() { return horario; }
        public void setHorario(Horario horario) { this.horario = horario; }
        public Integer getAnoLetivo() { return anoLetivo; }
        public void setAnoLetivo(Integer anoLetivo) { this.anoLetivo = anoLetivo; }
        public List<Catecumeno> getEligibleStudents() { return eligibleStudents; }
        public void setEligibleStudents(List<Catecumeno> eligibleStudents) { this.eligibleStudents = eligibleStudents; }
        public List<Catequista> getAvailableTeachers() { return availableTeachers; }
        public void setAvailableTeachers(List<Catequista> availableTeachers) { this.availableTeachers = availableTeachers; }
        public List<Sala> getAvailableRooms() { return availableRooms; }
        public void setAvailableRooms(List<Sala> availableRooms) { this.availableRooms = availableRooms; }
        public int getMinStudentsPerClass() { return minStudentsPerClass; }
        public void setMinStudentsPerClass(int minStudentsPerClass) { this.minStudentsPerClass = minStudentsPerClass; }
        public int getMaxStudentsPerClass() { return maxStudentsPerClass; }
        public void setMaxStudentsPerClass(int maxStudentsPerClass) { this.maxStudentsPerClass = maxStudentsPerClass; }
        public int getIdealStudentsPerClass() { return idealStudentsPerClass; }
        public void setIdealStudentsPerClass(int idealStudentsPerClass) { this.idealStudentsPerClass = idealStudentsPerClass; }
    }
    
    private static class AllocationResult {
        private List<AllocatedClass> createdClasses = new ArrayList<>();
        private List<Catecumeno> overflowStudents = new ArrayList<>();
        private List<String> suggestions = new ArrayList<>();
        private int totalAllocatedStudents = 0;
        
        // Getters e setters
        public List<AllocatedClass> getCreatedClasses() { return createdClasses; }
        public List<Catecumeno> getOverflowStudents() { return overflowStudents; }
        public List<String> getSuggestions() { return suggestions; }
        public void setSuggestions(List<String> suggestions) { this.suggestions = suggestions; }
        public int getTotalAllocatedStudents() { return totalAllocatedStudents; }
        public void setTotalAllocatedStudents(int totalAllocatedStudents) { this.totalAllocatedStudents = totalAllocatedStudents; }
    }
    
    private static class AllocatedClass {
        private String name;
        private Sala room;
        private Catequista teacher;
        private List<Catecumeno> students;
        private String ageRange;
        private double capacityUtilization;
        
        // Getters e setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Sala getRoom() { return room; }
        public void setRoom(Sala room) { this.room = room; }
        public Catequista getTeacher() { return teacher; }
        public void setTeacher(Catequista teacher) { this.teacher = teacher; }
        public List<Catecumeno> getStudents() { return students; }
        public void setStudents(List<Catecumeno> students) { this.students = students; }
        public String getAgeRange() { return ageRange; }
        public void setAgeRange(String ageRange) { this.ageRange = ageRange; }
        public double getCapacityUtilization() { return capacityUtilization; }
        public void setCapacityUtilization(double capacityUtilization) { this.capacityUtilization = capacityUtilization; }
    }
}