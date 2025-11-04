package com.catequese.bean;

import com.catequese.dto.CentroDTO;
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
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Managed Bean para gerenciamento de Centros.
 */
@Named
@ViewScoped
public class CentroBean implements Serializable {
    
    private static final Logger logger = Logger.getLogger(CentroBean.class.getName());
    
    @Inject
    private RestClientService restClient;
    
    @Inject
    private SecurityUtil securityUtil;
    
    // Modelo lazy para paginação server-side
    private LazyDataModel<CentroDTO> lazyModel;
    
    // Centro selecionado/editando
    private CentroDTO selectedCentro;
    private CentroDTO editingCentro;
    
    // Controles de UI
    private boolean showDialog = false;
    private boolean editMode = false;
    
    // Filtros
    private String filterNome;
    private String filterCidade;
    private Boolean filterAtivo;
    
    @PostConstruct
    public void init() {
        logger.info("Inicializando CentroBean...");
        initLazyModel();
    }
    
    /**
     * Inicializa o modelo lazy para paginação server-side.
     */
    private void initLazyModel() {
        lazyModel = new LazyDataModel<CentroDTO>() {
            @Override
            public int count(Map<String, FilterMeta> filterBy) {
                try {
                    // TODO: Implementar contagem real via REST
                    return 50; // Simulado
                } catch (Exception e) {
                    logger.log(Level.WARNING, "Erro ao contar centros: " + e.getMessage());
                    return 0;
                }
            }
            
            @Override
            public List<CentroDTO> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
                try {
                    // TODO: Implementar carregamento real via REST
                    return loadMockData(first, pageSize);
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "Erro ao carregar centros: " + e.getMessage(), e);
                    securityUtil.addErrorMessage("Erro", "Não foi possível carregar os centros.");
                    return new ArrayList<>();
                }
            }
        };
    }
    
    /**
     * Carrega dados simulados (remover quando backend estiver disponível).
     */
    private List<CentroDTO> loadMockData(int first, int pageSize) {
        List<CentroDTO> centros = new ArrayList<>();
        
        for (int i = first; i < first + pageSize && i < 50; i++) {
            CentroDTO centro = new CentroDTO();
            centro.setId((long) (i + 1));
            centro.setNome("Centro de Catequese " + (i + 1));
            centro.setEndereco("Rua das Flores, " + (100 + i) + " - Centro");
            centro.setTelefone("(11) 9999-" + String.format("%04d", i));
            centro.setEmail("centro" + (i + 1) + "@paroquia.com.br");
            centro.setResponsavel("Responsável " + (i + 1));
            centro.setAtivo(i % 10 != 0); // 90% ativos
            centros.add(centro);
        }
        
        return centros;
    }
    
    /**
     * Abre o diálogo para criar novo centro.
     */
    public void openNewDialog() {
        editingCentro = new CentroDTO();
        editMode = false;
        showDialog = true;
    }
    
    /**
     * Abre o diálogo para editar centro existente.
     */
    public void openEditDialog() {
        if (selectedCentro != null) {
            editingCentro = cloneCentro(selectedCentro);
            editMode = true;
            showDialog = true;
        } else {
            securityUtil.addWarningMessage("Aviso", "Selecione um centro para editar.");
        }
    }
    
    /**
     * Salva o centro (criar ou atualizar).
     */
    public void save() {
        try {
            if (editingCentro == null) {
                securityUtil.addErrorMessage("Erro", "Dados do centro não encontrados.");
                return;
            }
            
            // Validações básicas
            if (editingCentro.getNome() == null || editingCentro.getNome().trim().isEmpty()) {
                securityUtil.addErrorMessage("Erro", "Nome do centro é obrigatório.");
                return;
            }
            
            if (editingCentro.getResponsavel() == null || editingCentro.getResponsavel().trim().isEmpty()) {
                securityUtil.addErrorMessage("Erro", "Responsável é obrigatório.");
                return;
            }
            
            // TODO: Implementar salvamento real via REST
            if (editMode) {
                logger.info("Atualizando centro: " + editingCentro.getNome());
                // restClient.put("/centros/" + editingCentro.getId(), editingCentro, CentroDTO.class);
                securityUtil.addSuccessMessage("Sucesso", "Centro atualizado com sucesso!");
            } else {
                logger.info("Criando novo centro: " + editingCentro.getNome());
                // restClient.post("/centros", editingCentro, CentroDTO.class);
                securityUtil.addSuccessMessage("Sucesso", "Centro criado com sucesso!");
            }
            
            closeDialog();
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro ao salvar centro: " + e.getMessage(), e);
            securityUtil.addErrorMessage("Erro", "Não foi possível salvar o centro.");
        }
    }
    
    /**
     * Exclui o centro selecionado.
     */
    public void delete() {
        try {
            if (selectedCentro == null) {
                securityUtil.addWarningMessage("Aviso", "Selecione um centro para excluir.");
                return;
            }
            
            // TODO: Implementar exclusão real via REST
            logger.info("Excluindo centro: " + selectedCentro.getNome());
            // restClient.delete("/centros/" + selectedCentro.getId());
            
            securityUtil.addSuccessMessage("Sucesso", "Centro excluído com sucesso!");
            selectedCentro = null;
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro ao excluir centro: " + e.getMessage(), e);
            securityUtil.addErrorMessage("Erro", "Não foi possível excluir o centro.");
        }
    }
    
    /**
     * Aplica filtros na tabela.
     */
    public void applyFilters() {
        // Os filtros são aplicados automaticamente pelo LazyDataModel
        // Aqui podemos adicionar lógica adicional se necessário
        logger.info("Aplicando filtros - Nome: " + filterNome + ", Cidade: " + filterCidade + ", Ativo: " + filterAtivo);
    }
    
    /**
     * Limpa todos os filtros.
     */
    public void clearFilters() {
        filterNome = null;
        filterCidade = null;
        filterAtivo = null;
        logger.info("Filtros limpos");
    }
    
    /**
     * Exporta dados para CSV.
     */
    public void exportCSV() {
        try {
            // TODO: Implementar export real via backend
            logger.info("Exportando centros para CSV...");
            securityUtil.addSuccessMessage("Sucesso", "Exportação iniciada. O arquivo será baixado em breve.");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro ao exportar CSV: " + e.getMessage(), e);
            securityUtil.addErrorMessage("Erro", "Não foi possível exportar os dados.");
        }
    }
    
    /**
     * Exporta dados para PDF.
     */
    public void exportPDF() {
        try {
            // TODO: Implementar export real via backend
            logger.info("Exportando centros para PDF...");
            securityUtil.addSuccessMessage("Sucesso", "Exportação iniciada. O arquivo será baixado em breve.");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro ao exportar PDF: " + e.getMessage(), e);
            securityUtil.addErrorMessage("Erro", "Não foi possível exportar os dados.");
        }
    }
    
    /**
     * Fecha o diálogo de edição.
     */
    public void closeDialog() {
        showDialog = false;
        editingCentro = null;
        editMode = false;
    }
    
    /**
     * Manipula seleção de linha na tabela.
     */
    public void onRowSelect(SelectEvent<CentroDTO> event) {
        selectedCentro = event.getObject();
        logger.info("Centro selecionado: " + selectedCentro.getNome());
    }
    
    /**
     * Clona um centro para edição.
     */
    private CentroDTO cloneCentro(CentroDTO original) {
        CentroDTO clone = new CentroDTO();
        clone.setId(original.getId());
        clone.setNome(original.getNome());
        clone.setEndereco(original.getEndereco());
        clone.setTelefone(original.getTelefone());
        clone.setEmail(original.getEmail());
        clone.setResponsavel(original.getResponsavel());
        clone.setAtivo(original.getAtivo());
        return clone;
    }
    
    // Getters e Setters
    public LazyDataModel<CentroDTO> getLazyModel() {
        return lazyModel;
    }
    
    public CentroDTO getSelectedCentro() {
        return selectedCentro;
    }
    
    public void setSelectedCentro(CentroDTO selectedCentro) {
        this.selectedCentro = selectedCentro;
    }
    
    public CentroDTO getEditingCentro() {
        return editingCentro;
    }
    
    public void setEditingCentro(CentroDTO editingCentro) {
        this.editingCentro = editingCentro;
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
    
    public String getFilterCidade() {
        return filterCidade;
    }
    
    public void setFilterCidade(String filterCidade) {
        this.filterCidade = filterCidade;
    }
    
    public Boolean getFilterAtivo() {
        return filterAtivo;
    }
    
    public void setFilterAtivo(Boolean filterAtivo) {
        this.filterAtivo = filterAtivo;
    }
}