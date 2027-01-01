package com.aya.jobtrackr.application;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@EnabledIfSystemProperty(named = "ui", matches = "true")
class ApplicationSeleniumTest {
    @LocalServerPort
    private int port;

    @Autowired
    private ApplicationRepository repository;

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void openDashboard() {
        ChromeOptions options = new ChromeOptions();
        if (System.getenv("CHROME_BIN") != null) {
            options.setBinary(System.getenv("CHROME_BIN"));
        }
        options.addArguments("--headless=new", "--window-size=1280,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(8));
        driver.get("http://127.0.0.1:" + port);
        wait.until(elementToBeClickable(By.id("addBtn")));
    }

    @AfterEach
    void cleanUp() {
        if (driver != null) {
            driver.quit();
        }
        repository.deleteAll();
    }

    @Test
    void createdApplicationIsVisibleAfterRefresh() {
        addApplication("CGI", "QA Engineer");

        driver.navigate().refresh();

        wait.until(textToBe(By.id("total"), "1"));
        assertEquals("CGI", text("#rows td:first-child"));
        assertEquals("QA Engineer", text("#rows td:nth-child(2)"));
    }

    @Test
    void changingStatusUpdatesTheInterviewCounter() {
        addApplication("CGI", "QA Engineer");

        driver.findElement(By.cssSelector("#rows .edit")).click();
        new Select(driver.findElement(By.id("status"))).selectByValue("INTERVIEW");
        driver.findElement(By.id("saveBtn")).click();

        wait.until(textToBe(By.id("interviews"), "1"));
        assertEquals("Entretien", text("#rows span"));
    }

    @Test
    void deletionRequiresConfirmation() {
        addApplication("CGI", "QA Engineer");
        By delete = By.cssSelector("#rows .delete");

        driver.findElement(delete).click();
        driver.findElement(By.cssSelector("#confirm .secondary")).click();
        assertEquals("1", text("#total"));

        driver.findElement(delete).click();
        driver.findElement(By.id("deleteBtn")).click();

        wait.until(textToBe(By.id("total"), "0"));
        assertTrue(driver.findElements(By.cssSelector("#rows tr")).isEmpty());
    }

    private void addApplication(String company, String role) {
        driver.findElement(By.id("addBtn")).click();
        driver.findElement(By.id("company")).sendKeys(company);
        driver.findElement(By.id("role")).sendKeys(role);
        driver.findElement(By.id("saveBtn")).click();
        wait.until(textToBe(By.id("total"), "1"));
    }

    private String text(String selector) {
        return driver.findElement(By.cssSelector(selector)).getText();
    }
}
