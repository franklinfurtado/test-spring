package com.catequese.service;

import com.catequese.dto.AllocationRequestDTO;
import com.catequese.dto.AllocationResultDTO;
import com.catequese.dto.AllocationSimulationDTO;
import com.catequese.entity.*;
import com.catequese.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para o AllocationEngineService.
 * 
 * Cobre cenários críticos:
 * - Alocação normal com recursos suficientes
 * - Cenários de overflow (excesso de estudantes)
 * - Falta de salas disponíveis
 * - Priorização por idade e experiência
 * - Performance com grandes volumes
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Motor de Alocação de Turmas - Testes Unitários")
class AllocationEngineServiceTest {

    @Mock
    private CatecumenoRepository catecumenoRepository;

    @Mock
    private CatequistalRepository catequistaRepository;

    @Mock
    private SalaRepository salaRepository;

    @Mock
    private TurmaRepository turmaRepository;

    @Mock
    private MatriculaRepository matriculaRepository;

    @Mock
    private EtapaRepository etapaRepository;

    @Mock
    private HorarioRepository horarioRepository;

    @InjectMocks
    private AllocationEngineService allocationEngineService;

    private AllocationRequestDTO standardRequest;
    private Centro mockCentro;
    private Etapa mockEtapa;
    private Horario mockHorario;

    @BeforeEach
    void setUp() {
        // Configurar requisição padrão
        standardRequest = new AllocationRequestDTO();
        standardRequest.setCentroId(1L);
        standardRequest.setEtapaId(1L);
        standardRequest.setHorarioId(1L);
        standardRequest.setAnoLetivo(2024);
        standardRequest.setMinStudentsPerClass(8);
        standardRequest.setMaxStudentsPerClass(25);
        standardRequest.setIdealStudentsPerClass(15);

        // Configurar entidades mock
        mockCentro = new Centro();
        mockCentro.setId(1L);
        mockCentro.setNome("Centro Teste");

        mockEtapa = new Etapa();
        mockEtapa.setId(1L);
        mockEtapa.setNome("Primeira Etapa");

        mockHorario = new Horario();
        mockHorario.setId(1L);
        mockHorario.setDescricao("Sábado 14h");
    }

    @Test
    @DisplayName("Deve simular alocação com recursos suficientes")
    void testSimulateAllocation_SufficientResources() {
        // Arrange
        List<Catecumeno> students = createMockStudents(20);
        List<Catequista> teachers = createMockTeachers(2);
        List<Sala> rooms = createMockRooms(2, 15);

        when(catecumenoRepository.findEligibleForAllocation(anyLong(), anyLong(), anyLong(), anyInt()))
            .thenReturn(students);
        when(catequistaRepository.findAvailableForAllocation(anyLong(), anyLong(), anyLong()))
            .thenReturn(teachers);
        when(salaRepository.findAvailableForAllocation(anyLong(), anyLong()))
            .thenReturn(rooms);

        // Act
        AllocationSimulationDTO result = allocationEngineService.simulateAllocation(standardRequest);

        // Assert
        assertNotNull(result);
        assertEquals(20, result.getTotalEligibleStudents());
        assertEquals(20, result.getTotalAllocatedStudents());
        assertEquals(0, result.getTotalOverflowStudents());
        assertEquals(2, result.getTotalClassesCreated());
        assertFalse(result.hasOverflow());
        assertTrue(result.getExecutionTimeMs() > 0);
    }

    @Test
    @DisplayName("Deve lidar com overflow de estudantes")
    void testSimulateAllocation_StudentOverflow() {
        // Arrange - Mais estudantes que capacidade das salas
        List<Catecumeno> students = createMockStudents(50);
        List<Catequista> teachers = createMockTeachers(2);
        List<Sala> rooms = createMockRooms(2, 15); // Capacidade total: 30

        when(catecumenoRepository.findEligibleForAllocation(anyLong(), anyLong(), anyLong(), anyInt()))
            .thenReturn(students);
        when(catequistaRepository.findAvailableForAllocation(anyLong(), anyLong(), anyLong()))
            .thenReturn(teachers);
        when(salaRepository.findAvailableForAllocation(anyLong(), anyLong()))
            .thenReturn(rooms);

        // Act
        AllocationSimulationDTO result = allocationEngineService.simulateAllocation(standardRequest);

        // Assert
        assertNotNull(result);
        assertEquals(50, result.getTotalEligibleStudents());
        assertEquals(30, result.getTotalAllocatedStudents()); // Limitado pela capacidade das salas
        assertEquals(20, result.getTotalOverflowStudents());
        assertEquals(2, result.getTotalClassesCreated());
        assertTrue(result.hasOverflow());
        assertFalse(result.getSuggestions().isEmpty());
    }

    @Test
    @DisplayName("Deve lidar com falta de salas")
    void testSimulateAllocation_InsufficientRooms() {
        // Arrange - Estudantes suficientes mas poucas salas
        List<Catecumeno> students = createMockStudents(30);
        List<Catequista> teachers = createMockTeachers(3);
        List<Sala> rooms = createMockRooms(1, 20); // Apenas 1 sala

        when(catecumenoRepository.findEligibleForAllocation(anyLong(), anyLong(), anyLong(), anyInt()))
            .thenReturn(students);
        when(catequistaRepository.findAvailableForAllocation(anyLong(), anyLong(), anyLong()))
            .thenReturn(teachers);
        when(salaRepository.findAvailableForAllocation(anyLong(), anyLong()))
            .thenReturn(rooms);

        // Act
        AllocationSimulationDTO result = allocationEngineService.simulateAllocation(standardRequest);

        // Assert
        assertNotNull(result);
        assertEquals(30, result.getTotalEligibleStudents());
        assertEquals(20, result.getTotalAllocatedStudents()); // Limitado por 1 sala
        assertEquals(10, result.getTotalOverflowStudents());
        assertEquals(1, result.getTotalClassesCreated());
        assertTrue(result.hasOverflow());
        assertTrue(result.getSuggestions().stream()
            .anyMatch(s -> s.contains("salas adicionais")));
    }

    @Test
    @DisplayName("Deve respeitar ordenação por idade")
    void testSimulateAllocation_AgeOrdering() {
        // Arrange - Estudantes com idades variadas
        List<Catecumeno> students = createMockStudentsWithAges(new int[]{6, 8, 7, 9, 6, 8});
        List<Catequista> teachers = createMockTeachers(1);
        List<Sala> rooms = createMockRooms(1, 10);

        when(catecumenoRepository.findEligibleForAllocation(anyLong(), anyLong(), anyLong(), anyInt()))
            .thenReturn(students);
        when(catequistaRepository.findAvailableForAllocation(anyLong(), anyLong(), anyLong()))
            .thenReturn(teachers);
        when(salaRepository.findAvailableForAllocation(anyLong(), anyLong()))
            .thenReturn(rooms);

        // Act
        AllocationSimulationDTO result = allocationEngineService.simulateAllocation(standardRequest);

        // Assert
        assertNotNull(result);
        assertEquals(6, result.getTotalAllocatedStudents());
        assertEquals(1, result.getTotalClassesCreated());
        
        // Verificar se a turma tem faixa etária coerente
        AllocationSimulationDTO.SimulatedClassDTO firstClass = result.getSimulatedClasses().get(0);
        assertTrue(firstClass.getAgeRange().contains("6") || firstClass.getAgeRange().contains("9"));
    }

    @Test
    @DisplayName("Deve aplicar alocação com persistência")
    void testApplyAllocation_Success() {
        // Arrange
        List<Catecumeno> students = createMockStudents(15);
        List<Catequista> teachers = createMockTeachers(1);
        List<Sala> rooms = createMockRooms(1, 20);

        when(catecumenoRepository.findEligibleForAllocation(anyLong(), anyLong(), anyLong(), anyInt()))
            .thenReturn(students);
        when(catequistaRepository.findAvailableForAllocation(anyLong(), anyLong(), anyLong()))
            .thenReturn(teachers);
        when(salaRepository.findAvailableForAllocation(anyLong(), anyLong()))
            .thenReturn(rooms);
        when(turmaRepository.findByContexto(anyLong(), anyLong(), anyLong(), anyInt()))
            .thenReturn(new ArrayList<>()); // Nenhuma turma existente

        // Act
        AllocationResultDTO result = allocationEngineService.applyAllocation(standardRequest);

        // Assert
        assertNotNull(result);
        assertTrue(result.getSuccess());
        assertEquals(15, result.getTotalAllocatedStudents());
        assertEquals(1, result.getTotalClassesCreated());
        assertNotNull(result.getAllocationId());
        assertNotNull(result.getAllocationTimestamp());
    }

    @Test
    @DisplayName("Deve falhar quando já existem turmas")
    void testApplyAllocation_ExistingClasses() {
        // Arrange
        List<Turma> existingClasses = List.of(new Turma());
        when(turmaRepository.findByContexto(anyLong(), anyLong(), anyLong(), anyInt()))
            .thenReturn(existingClasses);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            allocationEngineService.applyAllocation(standardRequest);
        });
    }

    @Test
    @DisplayName("Deve ter performance adequada com muitos estudantes")
    void testSimulateAllocation_Performance() {
        // Arrange - Simular cenário com muitos estudantes (1000)
        List<Catecumeno> students = createMockStudents(1000);
        List<Catequista> teachers = createMockTeachers(50);
        List<Sala> rooms = createMockRooms(50, 25);

        when(catecumenoRepository.findEligibleForAllocation(anyLong(), anyLong(), anyLong(), anyInt()))
            .thenReturn(students);
        when(catequistaRepository.findAvailableForAllocation(anyLong(), anyLong(), anyLong()))
            .thenReturn(teachers);
        when(salaRepository.findAvailableForAllocation(anyLong(), anyLong()))
            .thenReturn(rooms);

        // Act
        long startTime = System.currentTimeMillis();
        AllocationSimulationDTO result = allocationEngineService.simulateAllocation(standardRequest);
        long executionTime = System.currentTimeMillis() - startTime;

        // Assert
        assertNotNull(result);
        assertTrue(executionTime < 5000, "Execução deve ser menor que 5 segundos para 1000 estudantes");
        assertEquals(1000, result.getTotalEligibleStudents());
        assertTrue(result.getTotalAllocatedStudents() > 0);
    }

    @Test
    @DisplayName("Deve gerar sugestões para overflow")
    void testSimulateAllocation_OverflowSuggestions() {
        // Arrange - Cenário com overflow
        List<Catecumeno> students = createMockStudents(100);
        List<Catequista> teachers = createMockTeachers(2);
        List<Sala> rooms = createMockRooms(2, 20); // Capacidade insuficiente

        when(catecumenoRepository.findEligibleForAllocation(anyLong(), anyLong(), anyLong(), anyInt()))
            .thenReturn(students);
        when(catequistaRepository.findAvailableForAllocation(anyLong(), anyLong(), anyLong()))
            .thenReturn(teachers);
        when(salaRepository.findAvailableForAllocation(anyLong(), anyLong()))
            .thenReturn(rooms);
        when(horarioRepository.findAlternativeSchedules(anyLong(), anyLong()))
            .thenReturn(List.of(mockHorario));
        when(salaRepository.findAdditionalRooms(anyLong()))
            .thenReturn(createMockRooms(3, 15));

        // Act
        AllocationSimulationDTO result = allocationEngineService.simulateAllocation(standardRequest);

        // Assert
        assertNotNull(result);
        assertTrue(result.hasOverflow());
        assertFalse(result.getSuggestions().isEmpty());
        assertTrue(result.getSuggestions().stream()
            .anyMatch(s -> s.contains("horários alternativos")));
        assertTrue(result.getSuggestions().stream()
            .anyMatch(s -> s.contains("lista de espera")));
    }

    // Métodos auxiliares para criar dados de teste

    private List<Catecumeno> createMockStudents(int count) {
        List<Catecumeno> students = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Catecumeno student = new Catecumeno();
            student.setId((long) i + 1);
            student.setNome("Estudante " + (i + 1));
            student.setDataNascimento(LocalDate.now().minusYears(7 + (i % 5))); // Idades entre 7-11
            student.setAtivo(true);
            students.add(student);
        }
        return students;
    }

    private List<Catecumeno> createMockStudentsWithAges(int[] ages) {
        List<Catecumeno> students = new ArrayList<>();
        for (int i = 0; i < ages.length; i++) {
            Catecumeno student = new Catecumeno();
            student.setId((long) i + 1);
            student.setNome("Estudante " + (i + 1));
            student.setDataNascimento(LocalDate.now().minusYears(ages[i]));
            student.setAtivo(true);
            students.add(student);
        }
        return students;
    }

    private List<Catequista> createMockTeachers(int count) {
        List<Catequista> teachers = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Catequista teacher = new Catequista();
            teacher.setId((long) i + 1);
            teacher.setNome("Catequista " + (i + 1));
            teacher.setExperiencia(5 + (i % 10)); // Experiência entre 5-14 anos
            teacher.setAtivo(true);
            teachers.add(teacher);
        }
        return teachers;
    }

    private List<Sala> createMockRooms(int count, int capacity) {
        List<Sala> rooms = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Sala room = new Sala();
            room.setId((long) i + 1);
            room.setNome("Sala " + (i + 1));
            room.setCapacidade(capacity);
            room.setAtivo(true);
            room.setCentro(mockCentro);
            rooms.add(room);
        }
        return rooms;
    }
}