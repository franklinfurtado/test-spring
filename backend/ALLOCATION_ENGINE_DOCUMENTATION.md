# 🧠 Motor de Alocação de Turmas - Documentação Técnica

**Versão:** 1.0.0  
**Data:** 02/11/2024  
**Autor:** Sistema de Gestão de Catequese

---

## 📋 Visão Geral

O Motor de Alocação de Turmas é um algoritmo inteligente que automatiza a distribuição de catecúmenos em turmas, considerando múltiplos critérios de otimização:

- **Faixa etária** e agrupamento por idade
- **Capacidade de salas** e disponibilidade
- **Experiência de catequistas** e preferências
- **Regras de negócio** específicas da catequese
- **Otimização de recursos** disponíveis

---

## 🎯 Objetivos do Algoritmo

### Primários:
1. **Maximizar alocação** de catecúmenos elegíveis
2. **Respeitar faixas etárias** apropriadas
3. **Otimizar uso de salas** por capacidade
4. **Priorizar catequistas experientes**
5. **Minimizar overflow** (estudantes não alocados)

### Secundários:
1. **Gerar sugestões** para problemas de alocação
2. **Fornecer métricas** de qualidade
3. **Manter performance** O(n log n)
4. **Permitir simulação** sem persistência

---

## 🏗️ Arquitetura do Algoritmo

### Complexidade Computacional: **O(n log n)**

```
Onde:
- n = número de catecúmenos elegíveis
- m = número de salas disponíveis  
- k = número de catequistas disponíveis

Operações principais:
- Ordenação de estudantes: O(n log n)
- Ordenação de salas: O(m log m)
- Ordenação de catequistas: O(k log k)
- Algoritmo de alocação: O(n)
- Total: O(n log n + m log m + k log k) ≈ O(n log n)
```

### Fases do Algoritmo:

```mermaid
graph TD
    A[Carregar Contexto] --> B[Ordenar Estudantes por Idade]
    B --> C[Agrupar por Faixa Etária]
    C --> D[Ordenar Salas por Capacidade]
    D --> E[Ordenar Catequistas por Experiência]
    E --> F[Algoritmo Principal de Alocação]
    F --> G[Gerar Sugestões para Overflow]
    G --> H[Calcular Métricas de Qualidade]
    H --> I[Retornar Resultado]
```

---

## 📊 Parâmetros Configuráveis

### Parâmetros Principais:

| Parâmetro | Padrão | Faixa | Descrição |
|-----------|--------|-------|-----------|
| `minStudentsPerClass` | 8 | 5-50 | Mínimo de estudantes por turma |
| `maxStudentsPerClass` | 25 | 10-100 | Máximo de estudantes por turma |
| `idealStudentsPerClass` | 15 | 8-80 | Número ideal de estudantes |
| `maxAgeGapInClass` | 3 | 1-5 | Diferença máxima de idade (anos) |

### Parâmetros de Otimização:

| Parâmetro | Padrão | Descrição |
|-----------|--------|-----------|
| `prioritizeAgeGrouping` | true | Priorizar agrupamento por idade |
| `allowMixedAgeGroups` | false | Permitir turmas com idades mistas |
| `preferExperiencedTeachers` | true | Priorizar catequistas experientes |
| `optimizeRoomCapacity` | true | Otimizar uso da capacidade das salas |

---

## 🔄 Fluxo Detalhado do Algoritmo

### 1. **Carregamento do Contexto**
```java
// Carrega entidades necessárias
Centro centro = findById(request.getCentroId());
Etapa etapa = findById(request.getEtapaId());
Horario horario = findById(request.getHorarioId());

// Carrega dados elegíveis
List<Catecumeno> students = findEligibleStudents(context);
List<Catequista> teachers = findAvailableTeachers(context);
List<Sala> rooms = findAvailableRooms(context);
```

### 2. **Ordenação de Estudantes**
```java
// Ordenação por idade (mais novos primeiro)
List<Catecumeno> sortedStudents = students.stream()
    .sorted(Comparator.comparing(this::calculateAge))
    .collect(Collectors.toList());
```

### 3. **Agrupamento por Faixa Etária**
```java
// Agrupa em faixas de MAX_AGE_DIFFERENCE_IN_CLASS anos
Map<String, List<Catecumeno>> ageGroups = groupStudentsByAge(sortedStudents);

// Exemplo de grupos:
// "6-8": [João(6), Maria(7), Pedro(8)]
// "9-11": [Ana(9), Carlos(10), Sofia(11)]
```

### 4. **Ordenação de Recursos**
```java
// Salas por capacidade (maiores primeiro) e proximidade
List<Sala> sortedRooms = rooms.stream()
    .sorted(Comparator.comparing(Sala::getCapacidade).reversed()
           .thenComparing(sala -> calculateProximityScore(sala, centro)))
    .collect(Collectors.toList());

// Catequistas por experiência e preferência de etapa
List<Catequista> sortedTeachers = teachers.stream()
    .sorted(Comparator.comparing(catequista -> 
        calculatePreferenceScore(catequista, etapa)).reversed())
    .collect(Collectors.toList());
```

### 5. **Algoritmo Principal de Alocação**
```java
char currentClassName = 'A';
int roomIndex = 0;
int teacherIndex = 0;

for (Map.Entry<String, List<Catecumeno>> ageGroup : ageGroups.entrySet()) {
    List<Catecumeno> studentsInGroup = ageGroup.getValue();
    
    while (!studentsInGroup.isEmpty()) {
        // Verificar disponibilidade de sala
        if (roomIndex >= sortedRooms.size()) {
            // Adicionar ao overflow
            result.getOverflowStudents().addAll(studentsInGroup);
            break;
        }
        
        Sala currentRoom = sortedRooms.get(roomIndex);
        
        // Calcular alocação ótima
        int studentsToAllocate = calculateOptimalAllocation(
            studentsInGroup.size(), 
            currentRoom.getCapacidade(),
            context.getMinStudentsPerClass(),
            context.getMaxStudentsPerClass()
        );
        
        if (studentsToAllocate >= context.getMinStudentsPerClass()) {
            // Criar turma
            AllocatedClass newClass = createClass(
                context, currentClassName, currentRoom,
                getCurrentTeacher(sortedTeachers, teacherIndex),
                studentsInGroup.subList(0, studentsToAllocate)
            );
            
            result.getCreatedClasses().add(newClass);
            
            // Avançar índices
            currentClassName++;
            roomIndex++;
            teacherIndex++;
        } else {
            // Não é possível criar turma viável
            result.getOverflowStudents().addAll(studentsInGroup);
            break;
        }
    }
}
```

---

## 📈 Métricas de Qualidade

### Métricas Calculadas:

1. **Taxa de Alocação Bem-sucedida**
   ```
   successRate = (estudantesAlocados / estudantesElegíveis) * 100
   ```

2. **Score de Balanceamento**
   ```
   balanceScore = 1 - (desvio_padrão_tamanho_turmas / tamanho_médio_turmas)
   ```

3. **Score de Utilização de Salas**
   ```
   utilizationScore = média(estudantes_turma / capacidade_sala)
   ```

4. **Score de Agrupamento Etário**
   ```
   ageGroupingScore = 1 - (média_diferença_idade_turmas / MAX_AGE_GAP)
   ```

5. **Score Geral**
   ```
   overallScore = (successRate * 0.4) + (balanceScore * 0.2) + 
                  (utilizationScore * 0.2) + (ageGroupingScore * 0.2)
   ```

---

## 🚨 Tratamento de Cenários Especiais

### 1. **Overflow de Estudantes**
```java
// Quando há mais estudantes que capacidade disponível
if (totalStudents > totalRoomCapacity) {
    // Priorizar por idade (mais novos primeiro)
    // Gerar sugestões:
    // - Horários alternativos
    // - Salas adicionais
    // - Lista de espera
    // - Aumentar capacidade das turmas
}
```

### 2. **Falta de Catequistas**
```java
// Quando há menos catequistas que turmas
if (availableTeachers.size() < requiredClasses) {
    // Permitir turmas sem catequista (temporariamente)
    // Sugerir recrutamento de novos catequistas
    // Priorizar catequistas mais experientes
}
```

### 3. **Salas Insuficientes**
```java
// Quando há menos salas que turmas necessárias
if (availableRooms.size() < requiredClasses) {
    // Otimizar uso das salas disponíveis
    // Sugerir horários alternativos
    // Recomendar salas adicionais
}
```

### 4. **Faixas Etárias Desbalanceadas**
```java
// Quando há muitos estudantes de uma idade específica
if (ageGroupSize > maxStudentsPerClass * availableRooms) {
    // Permitir turmas mistas (se configurado)
    // Distribuir excesso para outras faixas
    // Sugerir criação de turmas adicionais
}
```

---

## 🔧 Configurações Avançadas

### Heurísticas de Proximidade de Salas:
```java
private double calculateRoomProximityScore(Sala sala, Centro centro) {
    // Implementação atual: baseada em IDs
    // Implementação futura: coordenadas geográficas
    return Math.abs(sala.getId() - centro.getId());
}
```

### Score de Preferência de Catequistas:
```java
private double calculateTeacherPreferenceScore(Catequista catequista, Etapa etapa) {
    double score = 0.0;
    
    // Experiência (peso 30%)
    if (catequista.getExperiencia() != null) {
        score += catequista.getExperiencia() * 0.3;
    }
    
    // Status ativo (peso 10%)
    if (catequista.getAtivo()) {
        score += 1.0;
    }
    
    // Preferência por etapa (peso 60% - implementação futura)
    // score += calculateEtapaPreference(catequista, etapa) * 0.6;
    
    return score;
}
```

---

## 📊 Relatórios e Sugestões

### Tipos de Sugestões Geradas:

1. **Horários Alternativos**
   - Busca horários com menor ocupação
   - Considera disponibilidade de salas e catequistas

2. **Salas Adicionais**
   - Identifica salas não utilizadas
   - Sugere salas de outros centros (se aplicável)

3. **Otimização de Capacidade**
   - Sugere aumento ligeiro da capacidade das turmas
   - Calcula impacto na qualidade pedagógica

4. **Lista de Espera**
   - Cria lista priorizada por idade
   - Sugere critérios de desempate

### Formato do Relatório de Overflow:
```json
{
  "overflowStudents": [
    {
      "studentName": "João Silva",
      "age": 7,
      "reason": "Capacidade de salas insuficiente",
      "alternativeSuggestions": [
        "Horário de domingo 9h disponível",
        "Lista de espera - posição 1"
      ]
    }
  ],
  "suggestions": [
    "Considere os horários alternativos: Domingo 9h, Sábado 16h",
    "Salas adicionais disponíveis: Sala 3, Sala 4",
    "Criar lista de espera para 5 catecúmenos"
  ]
}
```

---

## ⚡ Otimizações de Performance

### 1. **Lazy Loading**
- Carregamento sob demanda de entidades relacionadas
- Evita consultas desnecessárias ao banco

### 2. **Caching de Cálculos**
- Cache de idades calculadas
- Cache de scores de preferência

### 3. **Algoritmos Eficientes**
- Uso de estruturas de dados otimizadas (LinkedHashMap)
- Evita operações O(n²) no loop principal

### 4. **Paralelização (Futura)**
```java
// Processamento paralelo de grupos etários
ageGroups.parallelStream()
    .forEach(this::processAgeGroup);
```

---

## 🧪 Cenários de Teste

### Cenários Críticos Cobertos:

1. **Alocação Normal** (20 estudantes, 2 salas, 2 catequistas)
2. **Overflow de Estudantes** (50 estudantes, 2 salas de 15)
3. **Falta de Salas** (30 estudantes, 1 sala de 20)
4. **Ordenação por Idade** (idades variadas: 6,8,7,9,6,8)
5. **Performance** (1000 estudantes, 50 salas, 50 catequistas)
6. **Geração de Sugestões** (cenários de overflow)

### Métricas de Performance Esperadas:

| Cenário | Estudantes | Tempo Esperado | Memória |
|---------|------------|----------------|---------|
| Pequeno | 50 | < 100ms | < 10MB |
| Médio | 500 | < 500ms | < 50MB |
| Grande | 1000 | < 2s | < 100MB |
| Muito Grande | 5000 | < 10s | < 500MB |

---

## 🔮 Roadmap de Melhorias

### Versão 1.1 (Próxima):
- [ ] Preferências de catequistas por etapa
- [ ] Coordenadas geográficas para proximidade de salas
- [ ] Algoritmo genético para otimização global
- [ ] Cache distribuído para performance

### Versão 1.2 (Futura):
- [ ] Machine Learning para predição de preferências
- [ ] Otimização multi-objetivo (Pareto)
- [ ] Interface gráfica para visualização
- [ ] Integração com calendário escolar

### Versão 2.0 (Longo Prazo):
- [ ] Alocação dinâmica durante o ano letivo
- [ ] Rebalanceamento automático
- [ ] Análise preditiva de evasão
- [ ] Otimização por recursos financeiros

---

## 📚 Referências Técnicas

1. **Algoritmos de Otimização Combinatória**
   - Problema da Mochila Multidimensional
   - Algoritmos de Matching Bipartido

2. **Heurísticas de Agrupamento**
   - K-means para agrupamento etário
   - Algoritmos Gulosos com Backtracking

3. **Métricas de Qualidade**
   - Coeficiente de Gini para balanceamento
   - Índice de Utilização de Recursos

4. **Performance e Escalabilidade**
   - Complexidade Algorítmica (Big O)
   - Estruturas de Dados Eficientes

---

## 🎯 Conclusão

O Motor de Alocação de Turmas representa uma solução robusta e escalável para o problema complexo de distribuição automática de estudantes. Com complexidade O(n log n) e múltiplos critérios de otimização, o algoritmo atende aos requisitos de performance e qualidade necessários para sistemas de gestão educacional.

A arquitetura modular permite fácil extensão e customização, enquanto os testes abrangentes garantem confiabilidade em cenários diversos. As métricas de qualidade e sugestões automáticas fornecem insights valiosos para otimização contínua do processo de alocação.

---

*Documentação gerada automaticamente pelo Sistema de Gestão de Catequese*  
*Última atualização: 2024-11-02 22:45:00 UTC*