package com.catequese.bean;

import com.catequese.service.RestClientService;
import com.catequese.util.SecurityUtil;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Managed Bean para o Dashboard principal.
 */
@Named
@ViewScoped
public class DashboardBean implements Serializable {
    
    private static final Logger logger = Logger.getLogger(DashboardBean.class.getName());
    
    @Inject
    private RestClientService restClient;
    
    @Inject
    private SecurityUtil securityUtil;
    
    // Estatísticas do dashboard
    private Map<String, Object> statistics;
    private boolean loading = false;
    
    @PostConstruct
    public void init() {
        logger.info("Inicializando Dashboard...");
        loadStatistics();
    }
    
    /**
     * Carrega as estatísticas do dashboard.
     */
    public void loadStatistics() {
        loading = true;
        try {
            logger.info("Carregando estatísticas do dashboard...");
            
            // Simular dados enquanto o backend não está disponível
            statistics = new HashMap<>();
            statistics.put("totalCentros", 5);
            statistics.put("totalCatecumenos", 150);
            statistics.put("totalCatequistas", 25);
            statistics.put("totalTurmas", 12);
            statistics.put("matriculasAbertas", 8);
            statistics.put("proximosSacramentos", 15);
            
            // TODO: Substituir por chamadas reais ao backend quando disponível
            /*
            try {
                Map<String, Object> stats = restClient.get("/dashboard/statistics", Map.class);
                if (stats != null) {
                    statistics = stats;
                }
            } catch (Exception e) {
                logger.log(Level.WARNING, "Erro ao carregar estatísticas do backend: " + e.getMessage());
                // Manter dados simulados em caso de erro
            }
            */
            
            logger.info("Estatísticas carregadas com sucesso");
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro ao carregar estatísticas: " + e.getMessage(), e);
            securityUtil.addErrorMessage("Erro", "Não foi possível carregar as estatísticas do dashboard.");
        } finally {
            loading = false;
        }
    }
    
    /**
     * Navega para a página de centros.
     */
    public String navigateToCentros() {
        return "/pages/centro/list?faces-redirect=true";
    }
    
    /**
     * Navega para a página de catecúmenos.
     */
    public String navigateToCatecumenos() {
        return "/pages/catecumeno/list?faces-redirect=true";
    }
    
    /**
     * Navega para a página de catequistas.
     */
    public String navigateToCatequistas() {
        return "/pages/catequista/list?faces-redirect=true";
    }
    
    /**
     * Navega para a página de turmas.
     */
    public String navigateToTurmas() {
        return "/pages/turma/list?faces-redirect=true";
    }
    
    /**
     * Navega para a página de matrículas.
     */
    public String navigateToMatriculas() {
        return "/pages/matricula/list?faces-redirect=true";
    }
    
    /**
     * Navega para a página de sacramentos.
     */
    public String navigateToSacramentos() {
        return "/pages/sacramento/list?faces-redirect=true";
    }
    
    /**
     * Atualiza as estatísticas.
     */
    public void refreshStatistics() {
        loadStatistics();
        securityUtil.addSuccessMessage("Sucesso", "Estatísticas atualizadas com sucesso!");
    }
    
    // Getters
    public Map<String, Object> getStatistics() {
        return statistics;
    }
    
    public boolean isLoading() {
        return loading;
    }
    
    // Métodos de conveniência para acessar estatísticas específicas
    public Integer getTotalCentros() {
        return statistics != null ? (Integer) statistics.get("totalCentros") : 0;
    }
    
    public Integer getTotalCatecumenos() {
        return statistics != null ? (Integer) statistics.get("totalCatecumenos") : 0;
    }
    
    public Integer getTotalCatequistas() {
        return statistics != null ? (Integer) statistics.get("totalCatequistas") : 0;
    }
    
    public Integer getTotalTurmas() {
        return statistics != null ? (Integer) statistics.get("totalTurmas") : 0;
    }
    
    public Integer getMatriculasAbertas() {
        return statistics != null ? (Integer) statistics.get("matriculasAbertas") : 0;
    }
    
    public Integer getProximosSacramentos() {
        return statistics != null ? (Integer) statistics.get("proximosSacramentos") : 0;
    }
}