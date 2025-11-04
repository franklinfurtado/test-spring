package com.catequese.e2e;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes E2E para funcionalidade de gerenciamento de centros.
 */
class CentroE2ETest extends BaseE2ETest {
    
    @Test
    void testNavigateToCentrosList() {
        // Fazer login
        performLogin();
        
        // Navegar para lista de centros
        driver.findElement(By.linkText("Centros")).click();
        
        // Aguardar carregamento da página
        wait.until(ExpectedConditions.urlContains("centro/list"));
        
        // Verificar se está na página correta
        assertTrue(driver.getCurrentUrl().contains("centro/list"));
        assertTrue(driver.getTitle().contains("Centros"));
        
        // Verificar se a tabela está presente
        assertTrue(driver.findElement(By.id("centroTable")).isDisplayed());
    }
    
    @Test
    void testOpenNewCentroDialog() {
        // Fazer login e navegar para centros
        performLogin();
        driver.get(baseUrl + "/pages/centro/list.xhtml");
        
        // Aguardar carregamento da página
        waitForElement(By.id("centroTable"));
        
        // Clicar no botão "Novo Centro"
        driver.findElement(By.xpath("//button[contains(text(), 'Novo Centro')]")).click();
        
        // Aguardar abertura do diálogo
        waitForElement(By.id("centroDialog"));
        
        // Verificar se o diálogo está visível
        assertTrue(driver.findElement(By.id("centroDialog")).isDisplayed());
        
        // Verificar se o título do diálogo está correto
        assertTrue(driver.findElement(By.cssSelector("#centroDialog .ui-dialog-title")).getText().contains("Novo Centro"));
    }
    
    @Test
    void testCreateNewCentro() {
        // Fazer login e navegar para centros
        performLogin();
        driver.get(baseUrl + "/pages/centro/list.xhtml");
        
        // Aguardar carregamento e abrir diálogo
        waitForElement(By.id("centroTable"));
        driver.findElement(By.xpath("//button[contains(text(), 'Novo Centro')]")).click();
        waitForElement(By.id("centroDialog"));
        
        // Preencher formulário
        driver.findElement(By.id("nome")).sendKeys("Centro Teste E2E");
        driver.findElement(By.id("responsavel")).sendKeys("Responsável Teste");
        driver.findElement(By.id("endereco")).sendKeys("Rua Teste, 123");
        driver.findElement(By.id("telefone")).sendKeys("(11) 99999-9999");
        driver.findElement(By.id("email")).sendKeys("teste@teste.com");
        
        // Marcar como ativo
        driver.findElement(By.id("ativo")).click();
        
        // Salvar
        driver.findElement(By.xpath("//button[contains(text(), 'Salvar')]")).click();
        
        // Aguardar fechamento do diálogo e mensagem de sucesso
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("centroDialog")));
        waitForElement(By.cssSelector(".ui-messages-info"));
        
        // Verificar mensagem de sucesso
        assertTrue(driver.findElement(By.cssSelector(".ui-messages-info")).getText().contains("sucesso"));
    }
    
    @Test
    void testFilterCentros() {
        // Fazer login e navegar para centros
        performLogin();
        driver.get(baseUrl + "/pages/centro/list.xhtml");
        
        // Aguardar carregamento da página
        waitForElement(By.id("centroTable"));
        
        // Preencher filtro de nome
        driver.findElement(By.id("filterNome")).sendKeys("Centro 1");
        
        // Aplicar filtro
        driver.findElement(By.xpath("//button[contains(text(), 'Pesquisar')]")).click();
        
        // Aguardar atualização da tabela
        try {
            Thread.sleep(1000); // Aguardar processamento
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Verificar se o filtro foi aplicado (a tabela deve ter sido atualizada)
        assertTrue(driver.findElement(By.id("centroTable")).isDisplayed());
    }
    
    @Test
    void testExportFunctionality() {
        // Fazer login e navegar para centros
        performLogin();
        driver.get(baseUrl + "/pages/centro/list.xhtml");
        
        // Aguardar carregamento da página
        waitForElement(By.id("centroTable"));
        
        // Testar export CSV
        driver.findElement(By.xpath("//button[contains(text(), 'Exportar CSV')]")).click();
        
        // Aguardar mensagem de confirmação
        waitForElement(By.cssSelector(".ui-messages-info"));
        
        // Verificar mensagem de exportação
        assertTrue(driver.findElement(By.cssSelector(".ui-messages-info")).getText().contains("Exportação"));
        
        // Testar export PDF
        driver.findElement(By.xpath("//button[contains(text(), 'Exportar PDF')]")).click();
        
        // Aguardar nova mensagem
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Verificar se não houve erro
        assertFalse(driver.findElements(By.cssSelector(".ui-messages-error")).isEmpty() == false);
    }
}