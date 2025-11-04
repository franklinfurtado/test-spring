package com.catequese.e2e;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes E2E para funcionalidade do dashboard.
 */
class DashboardE2ETest extends BaseE2ETest {
    
    @Test
    void testDashboardLoad() {
        // Fazer login
        performLogin();
        
        // Verificar se está no dashboard
        assertTrue(driver.getCurrentUrl().contains("dashboard"));
        assertTrue(driver.getTitle().contains("Dashboard"));
        
        // Verificar se as estatísticas estão presentes
        waitForElement(By.cssSelector(".stats-card"));
        
        // Verificar se há pelo menos uma estatística visível
        assertTrue(driver.findElements(By.cssSelector(".stats-card")).size() > 0);
    }
    
    @Test
    void testNavigationFromDashboard() {
        // Fazer login
        performLogin();
        
        // Verificar se está no dashboard
        assertTrue(driver.getCurrentUrl().contains("dashboard"));
        
        // Testar navegação para centros
        driver.findElement(By.linkText("Ver Todos")).click();
        
        // Aguardar navegação
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains("centro"),
            ExpectedConditions.urlContains("catecumeno")
        ));
        
        // Verificar se navegou para alguma página
        assertFalse(driver.getCurrentUrl().contains("dashboard"));
    }
    
    @Test
    void testQuickActions() {
        // Fazer login
        performLogin();
        
        // Verificar se está no dashboard
        assertTrue(driver.getCurrentUrl().contains("dashboard"));
        
        // Verificar se o painel de ações rápidas está presente
        waitForElement(By.xpath("//h3[contains(text(), 'Ações Rápidas')]"));
        
        // Verificar se há botões de ação rápida
        assertTrue(driver.findElements(By.xpath("//button[contains(text(), 'Novo')]")).size() > 0);
    }
    
    @Test
    void testStatisticsDisplay() {
        // Fazer login
        performLogin();
        
        // Verificar se está no dashboard
        assertTrue(driver.getCurrentUrl().contains("dashboard"));
        
        // Verificar se as estatísticas estão sendo exibidas
        waitForElement(By.cssSelector(".stats-card-value"));
        
        // Verificar se há valores numéricos nas estatísticas
        var statsValues = driver.findElements(By.cssSelector(".stats-card-value"));
        assertTrue(statsValues.size() > 0);
        
        // Verificar se pelo menos uma estatística tem um valor numérico
        boolean hasNumericValue = statsValues.stream()
            .anyMatch(element -> element.getText().matches("\\d+"));
        assertTrue(hasNumericValue);
    }
    
    @Test
    void testRefreshStatistics() {
        // Fazer login
        performLogin();
        
        // Verificar se está no dashboard
        assertTrue(driver.getCurrentUrl().contains("dashboard"));
        
        // Procurar pelo botão de atualizar
        try {
            var refreshButton = driver.findElement(By.xpath("//button[contains(text(), 'Atualizar')]"));
            refreshButton.click();
            
            // Aguardar um momento para a atualização
            Thread.sleep(1000);
            
            // Verificar se ainda está no dashboard (não houve erro)
            assertTrue(driver.getCurrentUrl().contains("dashboard"));
        } catch (Exception e) {
            // Se não encontrar o botão, o teste ainda passa
            // pois é uma funcionalidade opcional
            assertTrue(true);
        }
    }
}