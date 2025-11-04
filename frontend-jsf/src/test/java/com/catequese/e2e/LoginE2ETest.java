package com.catequese.e2e;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes E2E para funcionalidade de login.
 */
class LoginE2ETest extends BaseE2ETest {
    
    @Test
    void testLoginSuccessful() {
        // Navegar para página de login
        driver.get(baseUrl + "/pages/auth/login.xhtml");
        
        // Verificar se está na página de login
        assertTrue(driver.getTitle().contains("Login"));
        
        // Preencher credenciais válidas
        driver.findElement(By.id("username")).sendKeys("admin");
        driver.findElement(By.id("password")).sendKeys("admin123");
        
        // Clicar no botão de login
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        
        // Aguardar redirecionamento para dashboard
        wait.until(ExpectedConditions.urlContains("dashboard"));
        
        // Verificar se chegou ao dashboard
        assertTrue(driver.getCurrentUrl().contains("dashboard"));
        assertTrue(driver.getTitle().contains("Dashboard"));
    }
    
    @Test
    void testLoginInvalidCredentials() {
        // Navegar para página de login
        driver.get(baseUrl + "/pages/auth/login.xhtml");
        
        // Preencher credenciais inválidas
        driver.findElement(By.id("username")).sendKeys("invalid");
        driver.findElement(By.id("password")).sendKeys("invalid");
        
        // Clicar no botão de login
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        
        // Aguardar mensagem de erro
        waitForElement(By.cssSelector(".ui-messages-error"));
        
        // Verificar se permaneceu na página de login
        assertTrue(driver.getCurrentUrl().contains("login"));
        
        // Verificar se há mensagem de erro
        assertTrue(driver.findElement(By.cssSelector(".ui-messages-error")).isDisplayed());
    }
    
    @Test
    void testLoginEmptyFields() {
        // Navegar para página de login
        driver.get(baseUrl + "/pages/auth/login.xhtml");
        
        // Tentar fazer login sem preencher campos
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        
        // Aguardar mensagens de validação
        waitForElement(By.cssSelector(".ui-message-error"));
        
        // Verificar se há mensagens de campo obrigatório
        assertTrue(driver.findElement(By.cssSelector(".ui-message-error")).isDisplayed());
        
        // Verificar se permaneceu na página de login
        assertTrue(driver.getCurrentUrl().contains("login"));
    }
    
    @Test
    void testLogout() {
        // Fazer login primeiro
        performLogin();
        
        // Verificar se está no dashboard
        assertTrue(driver.getCurrentUrl().contains("dashboard"));
        
        // Clicar no menu do usuário
        driver.findElement(By.cssSelector(".layout-topbar-button")).click();
        
        // Clicar em sair
        driver.findElement(By.linkText("Sair")).click();
        
        // Aguardar redirecionamento para login
        wait.until(ExpectedConditions.urlContains("login"));
        
        // Verificar se voltou para página de login
        assertTrue(driver.getCurrentUrl().contains("login"));
    }
}