package com.catequese.bean;

import com.catequese.dto.CatecumenoDTO;
import com.catequese.service.RestClientService;
import com.catequese.util.SecurityUtil;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.primefaces.event.SelectEvent;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Managed Bean para gerenciamento de Catecúmenos.
 */
@Named
@ViewScoped
public class CatecumenoBean implements Serializable {
    
    private static final Logger logger = Logger.getLogger(CatecumenoBean.class.getName());
    
    @Inject
    private RestClientService restClient;
    
    @Inject
    private SecurityUtil securityUtil;
    
    // Modelo lazy para paginação server-side
    private LazyDataModel<CatecumenoDTO> lazyModel;
    
    // Catecúmeno selecionado/editando
    private CatecumenoDTO selectedCatecumeno;
    private CatecumenoDTO editingCatecumeno;
    
    // Controles de UI
    private boolean showDialog = false;
    private boolean editMode = false;
    
    // Filtros
    private String filterNome;
    private Integer filterIdadeMin;
    private Integer filterIdadeMax;
    private Boolean filterAtivo;
    
    @PostConstruct
    public void init() {
        logger.info("Inicializando CatecumenoBean...");
        initLazyModel();
    }
    
    /**
     * Inicializa o modelo lazy para paginação server-side.
     */
    private void initLazyModel() {
        lazyModel = new LazyDataModel<CatecumenoDTO>() {
            @Override
            public int count(Map<String, FilterMeta> filterBy) {
                try {
                    // TODO: Implementar contagem real via REST
                    return 100; // Simulado
                } catch (Exception e) {
                    logger.log(Level.WARNING, "Erro ao contar catecúmenos: " + e.getMessage());
                    return 0;
                }
            }
            
            @Override
            public List<CatecumenoDTO> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
                try {
                    // TODO: Implementar carregamento real via REST
                    return loadMockData(first, pageSize);
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "Erro ao carregar catecúmenos: " + e.getMessage(), e);
                    securityUtil.addErrorMessage("Erro", "Não foi possível carregar os catecúmenos.");
                    return new ArrayList<>();
                }
            }
        };
    }
    
    /**
     * Carrega dados simulados (remover quando backend estiver disponível).
     */
    private List<CatecumenoDTO> loadMockData(int first, int pageSize) {
        List<CatecumenoDTO> catecumenos = new ArrayList<>();
        
        for (int i = first; i < first + pageSize && i < 100; i++) {
            CatecumenoDTO catecumeno = new CatecumenoDTO();
            catecumeno.setId((long) (i + 1));
            catecumeno.setNome("Catecúmeno " + (i + 1));
            catecumeno.setDataNascimento(LocalDate.now().minusYears(8 + (i % 15))); // Idades entre 8 e 22 anos
            catecumeno.setCpf("000.000.00" + String.format("%01d", i % 10) + "-" + String.format("%02d", i % 100));
            catecumeno.setRg("MG-" + String.format("%07d", i + 1000000));
            catecumeno.setEndereco("Rua das Crianças, " + (100 + i) + " - Bairro");
            catecumeno.setTelefone("(31) 9999-" + String.format("%04d", i));
            catecumeno.setEmail("catecumeno" + (i + 1) + "@email.com");
            catecumeno.setNomeResponsavel("Responsável " + (i + 1));
            catecumeno.setTelefoneResponsavel("(31) 8888-" + String.format("%04d", i));
            catecumeno.setAtivo(i % 20 != 0); // 95% ativos
            catecumenos.add(catecumeno);
        }
        
        return catecumenos;
    }
    
    /**
     * Abre o diálogo para criar novo catecúmeno.
     */
    public void openNewDialog() {
        editingCatecumeno = new CatecumenoDTO();
        editMode = false;
        showDialog = true;
    }
    
    /**
     * Abre o diálogo para editar catecúmeno existente.
     */
    public void openEditDialog() {
        if (selectedCatecumeno != null) {
            editingCatecumeno = cloneCatecumeno(selectedCatecumeno);
            editMode = true;
            showDialog = true;
        } else {
            securityUtil.addWarningMessage("Aviso", "Selecione um catecúmeno para editar.");
        }
    }
    
    /**
     * Salva o catecúmeno (criar ou atualizar).
     */
    public void save() {
        try {
            if (editingCatecumeno == null) {
                securityUtil.addErrorMessage("Erro", "Dados do catecúmeno não encontrados.");
                return;
            }
            
            // Validações básicas
            if (editingCatecumeno.getNome() == null || editingCatecumeno.getNome().trim().isEmpty()) {
                securityUtil.addErrorMessage("Erro", "Nome do catecúmeno é obrigatório.");
                return;
            }
            
            if (editingCatecumeno.getDataNascimento() == null) {
                securityUtil.addErrorMessage("Erro", "Data de nascimento é obrigatória.");
                return;
            }
            
            // TODO: Implementar salvamento real via REST
            if (editMode) {
                logger.info("Atualizando catecúmeno: " + editingCatecumeno.getNome());
                securityUtil.addSuccessMessage("Sucesso", "Catecúmeno atualizado com sucesso!");
            } else {
                logger.info("Criando novo catecúmeno: " + editingCatecumeno.getNome());
                securityUtil.addSuccessMessage("Sucesso", "Catecúmeno criado com sucesso!");
            }
            
            closeDialog();
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro ao salvar catecúmeno: " + e.getMessage(), e);
            securityUtil.addErrorMessage("Erro", "Não foi possível salvar o catecúmeno.");
        }
    }
    
    /**
     * Exclui o catecúmeno selecionado.
     */
    public void delete() {
        try {
            if (selectedCatecumeno == null) {
                securityUtil.addWarningMessage("Aviso", "Selecione um catecúmeno para excluir.");
                return;
            }
            
            // TODO: Implementar exclusão real via REST
            logger.info("Excluindo catecúmeno: " + selectedCatecumeno.getNome());
            
            securityUtil.addSuccessMessage("Sucesso", "Catecúmeno excluído com sucesso!");
            selectedCatecumeno = null;
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro ao excluir catecúmeno: " + e.getMessage(), e);
            securityUtil.addErrorMessage("Erro", "Não foi possível excluir o catecúmeno.");
        }
    }
    
    /**
     * Aplica filtros na tabela.
     */
    public void applyFilters() {
        logger.info("Aplicando filtros - Nome: " + filterNome + ", Idade: " + filterIdadeMin + "-" + filterIdadeMax);
    }
    
    /**
     * Limpa todos os filtros.
     */
    public void clearFilters() {
        filterNome = null;
        filterIdadeMin = null;
        filterIdadeMax = null;
        filterAtivo = null;
        logger.info("Filtros limpos");
    }
    
    /**
     * Exporta dados para CSV.
     */
    public void exportCSV() {
        try {
            logger.info("Exportando catecúmenos para CSV...");
            securityUtil.addSuccessMessage("Sucesso", "Exportação iniciada. O arquivo será baixado em breve.");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro ao exportar CSV: " + e.getMessage(), e);
            securityUtil.addErrorMessage("Erro", "Não foi possível exportar os dados.");
        }
    }
    
    /**
     * Fecha o diálogo de edição.
     */
    public void closeDialog() {
        showDialog = false;
        editingCatecumeno = null;
        editMode = false;
    }
    
    /**
     * Manipula seleção de linha na tabela.
     */
    public void onRowSelect(SelectEvent<CatecumenoDTO> event) {
        selectedCatecumeno = event.getObject();
        logger.info("Catecúmeno selecionado: " + selectedCatecumeno.getNome());
    }
    
    /**
     * Clona um catecúmeno para edição.
     */
    private CatecumenoDTO cloneCatecumeno(CatecumenoDTO original) {
        CatecumenoDTO clone = new CatecumenoDTO();
        clone.setId(original.getId());
        clone.setNome(original.getNome());
        clone.setDataNascimento(original.getDataNascimento());
        clone.setCpf(original.getCpf());
        clone.setRg(original.getRg());
        clone.setEndereco(original.getEndereco());
        clone.setTelefone(original.getTelefone());
        clone.setEmail(original.getEmail());
        clone.setNomeResponsavel(original.getNomeResponsavel());
        clone.setTelefoneResponsavel(original.getTelefoneResponsavel());
        clone.setObservacoes(original.getObservacoes());
        clone.setAtivo(original.getAtivo());
        return clone;
    }
    
    // Getters e Setters
    public LazyDataModel<CatecumenoDTO> getLazyModel() {
        return lazyModel;
    }
    
    public CatecumenoDTO getSelectedCatecumeno() {
        return selectedCatecumeno;
    }
    
    public void setSelectedCatecumeno(CatecumenoDTO selectedCatecumeno) {
        this.selectedCatecumeno = selectedCatecumeno;
    }
    
    public CatecumenoDTO getEditingCatecumeno() {
        return editingCatecumeno;
    }
    
    public void setEditingCatecumeno(CatecumenoDTO editingCatecumeno) {
        this.editingCatecumeno = editingCatecumeno;
    }
    
    public boolean isShowDialog() {
        return showDialog;
    }
    
    public void setShowDialog(boolean showDialog) {
        this.showDialog = showDialog;
    }
    
    public boolean isEditMode() {
        return editMode;
    }
    
    public String getFilterNome() {
        return filterNome;
    }
    
    public void setFilterNome(String filterNome) {
        this.filterNome = filterNome;
    }
    
    public Integer getFilterIdadeMin() {
        return filterIdadeMin;
    }
    
    public void setFilterIdadeMin(Integer filterIdadeMin) {
        this.filterIdadeMin = filterIdadeMin;
    }
    
    public Integer getFilterIdadeMax() {
        return filterIdadeMax;
    }
    
    public void setFilterIdadeMax(Integer filterIdadeMax) {
        this.filterIdadeMax = filterIdadeMax;
    }
    
    public Boolean getFilterAtivo() {
        return filterAtivo;
    }
    
    public void setFilterAtivo(Boolean filterAtivo) {
        this.filterAtivo = filterAtivo;
    }
}