package com.catequese.e2e;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

/**
 * Classe base para testes E2E.
 */
public abstract class BaseE2ETest {
    
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected String baseUrl = "http://localhost:8081/catequese";
    
    @BeforeAll
    static void setupClass() {
        WebDriverManager.chromedriver().setup();
    }
    
    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless"); // Executar sem interface gráfica
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        
        // Configurar timeouts
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }
    
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
    
    /**
     * Realiza login com credenciais padrão.
     */
    protected void performLogin() {
        performLogin("admin", "admin123");
    }
    
    /**
     * Realiza login com credenciais específicas.
     */
    protected void performLogin(String username, String password) {
        driver.get(baseUrl + "/pages/auth/login.xhtml");
        
        driver.findElement(org.openqa.selenium.By.id("username")).sendKeys(username);
        driver.findElement(org.openqa.selenium.By.id("password")).sendKeys(password);
        driver.findElement(org.openqa.selenium.By.cssSelector("button[type='submit']")).click();
        
        // Aguardar redirecionamento para dashboard
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.urlContains("dashboard"));
    }
    
    /**
     * Aguarda elemento estar visível.
     */
    protected void waitForElement(org.openqa.selenium.By locator) {
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(locator));
    }
    
    /**
     * Aguarda elemento ser clicável.
     */
    protected void waitForClickable(org.openqa.selenium.By locator) {
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(locator));
    }
}