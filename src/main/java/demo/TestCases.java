package demo;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.bonigarcia.wdm.WebDriverManager;

public class TestCases {
    private static RemoteWebDriver driver;
    private WebDriverWait wait;

    public TestCases() throws MalformedURLException {
        System.out.println("Constructor: TestCases");
        WebDriverManager.chromedriver().timeout(120).setup();
        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();
        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);

        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability(ChromeOptions.CAPABILITY, options);
        driver = new RemoteWebDriver(new URL("http://localhost:8082/wd/hub"), capabilities);

        // Set browser to maximize and wait
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, 30);
    }

    public void endTest() {
        System.out.println("End Test: TestCases");
        if (driver != null) {
            driver.quit();
        }
    }

    public void testCase01() {
        System.out.println("Start Test case: testCase01 - Verify Xflix Homepage URL");
        String xflixUrl = "https://xflix-qa.vercel.app/";
        driver.get(xflixUrl);

        String currentUrl = driver.getCurrentUrl();
        System.out.println("Current URL: " + currentUrl);

        WebDriverWait wait = new WebDriverWait(driver, 5);
        wait.until(ExpectedConditions.urlContains("xflix"));

        // Verify that the URL contains "xflix" without using assert
        if (currentUrl.contains("xflix")) {
            System.out.println("Verification Passed: URL contains 'xflix'");
        } else {
            System.out.println("Verification Failed: URL does not contain 'xflix'") ;
           
        }

        System.out.println("End Test case: testCase01 - Verify Xflix Homepage URL");
    }

    public void testCase02() {
        System.out.println("Start Test case: testCase02 - Verify Search Functionality");
        driver.get("https://xflix-qa.vercel.app/");

        // Valid Keyword Search
        WebElement searchBar = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@placeholder='Search']")));
        searchBar.sendKeys("frameworks");
        searchBar.sendKeys(Keys.ENTER);

        // Wait for results to load (adjust wait time as needed)
        WebDriverWait wait = new WebDriverWait(driver, 10); // Adjust timeout as needed

        // Wait for product elements to load
        List<WebElement> productElements = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//div[@class='dashboard-grid']")));
        //Check for search results. We are checking if any element with the class video-card is present.
        if (productElements.size() > 0) {
            String productActualName;
            for (WebElement product : productElements) {
                productActualName = (product.findElement(By
                        .xpath(".//p[contains(@class, 'video-title')]")))
                                .getText();
                if (productActualName.contains("frameworks")) {
                    System.out.println("Verification Passed: Relevant results found for 'frameworks'");
                    
                }
                else
                {
                    System.out.println("Verification failed : The search results does not match with the search keyword");
                }
            }
            
        } else {
            System.out.println("Verification Failed: No relevant results found for 'frameworks'");
        }

        // Invalid Keyword Search
        searchBar = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@placeholder='Search']")));
        searchBar.clear();
        searchBar.sendKeys("selenium");
        searchBar.sendKeys(Keys.ENTER);

        // Wait for the "No Search is found" message to appear
        WebElement noResultsMessage = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@class, 'no-search-txt')]")));

        String actualMessage = noResultsMessage.getText();
        String expectedMessage = "No Search is found :( . Please try searching some other movies.";

        if (actualMessage.contains(expectedMessage)) {
            System.out.println("Verification Passed: Correct message displayed for invalid keyword");
        } else {
            System.out.println("Verification Failed: Incorrect message displayed for invalid keyword");
        }

        System.out.println("End Test case: testCase02 - Verify Search Functionality");
    }

    public void testCase03() {
        System.out.println("Start Test case: testCase03 - Verify Filters Functionality");
        driver.get("https://xflix-qa.vercel.app/");
        List<WebElement> titleElements = driver.findElements(By.xpath("//p[@class='video-title']"));
        List<String> titles = new ArrayList<>();
        for (WebElement titleElement : titleElements) {
            titles.add(titleElement.getText());
        }

        // Record initial movie titles
        List<String> initialTitles = titles;
        System.out.println("Initial Titles: " + initialTitles);
        WebDriverWait wait = new WebDriverWait(driver, 10);
        // Apply Sort by View Count filter
        WebElement sortDropdown = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("sortBySelect")));
        Select dropdown = new Select(sortDropdown);
        dropdown.selectByVisibleText("Sort By: View Count");

        // Wait for sorting to complete (adjust wait time as needed)
        wait.until(ExpectedConditions.presenceOfElementLocated(By.className("video-title")));
         titleElements = driver.findElements(By.xpath("//p[@class='video-title']"));
        titles = new ArrayList<>();
        for (WebElement titleElement : titleElements) {
            titles.add(titleElement.getText());
        }

        // Record sorted movie titles
        List<String> sortedTitles = titles;
        System.out.println("Sorted Titles: " + sortedTitles);

        // Verify that the order changed
        if (!initialTitles.equals(sortedTitles)) {
            System.out.println("Verification Passed: Sort filter changed the order of results");
        } else {
            System.out.println("Verification Failed: Sort filter did not change the order of results");
        }

        System.out.println("End Test case: testCase03 - Verify Filters Functionality");
    }


    public void testCase04() {
        System.out.println("Start Test case: testCase04 - Verify Upload Video Functionality");
        driver.get("https://xflix-qa.vercel.app/");
        WebDriverWait wait = new WebDriverWait(driver, 10);

        // Click Upload Button
        WebElement uploadButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(@class, 'header-btn') and contains(@class, 'btn-upload')]")));
        uploadButton.click();

        // Try to Submit without filling fields
        WebElement submitButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit' and @value='submit' and contains(@class, 'btn-modal-upload')]")));
        submitButton.click();

        // Verify Alert Message
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        
        String alertText = alert.getText();
        alert.accept();

        if (alertText.contains("should not be empty.")) {
            System.out.println("Verification Passed: Alert displayed for empty fields");
        } else {
            System.out.println("Verification Failed: Alert message incorrect or not displayed");
        }

        // Fill in required fields
        WebElement titleField = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@placeholder='Video Link' and @name='videoLink']")));
        titleField.sendKeys("'<iframe width='676' height='391' src='https://www.youtube.com/embed/KKROYBYfi9c' title='How To Make A Training Video (Low Cost &amp; Easy Workflow)'' frameborder='0' allow='accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share' referrerpolicy='strict-origin-when-cross-origin' allowfullscreen></iframe>");
        WebElement urlField = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@placeholder='Thumbnail Image Link' and @name='previewImage']")));
        urlField.sendKeys("'<iframe width='676' height='391' src='https://www.youtube.com/embed/KKROYBYfi9c' title='How To Make A Training Video (Low Cost &amp; Easy Workflow)'' frameborder='0' allow='accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share' referrerpolicy='strict-origin-when-cross-origin' allowfullscreen></iframe>");
        WebElement title = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@placeholder='Title' and @name='title']")));
        title.sendKeys("Test video");
        WebElement genreField = wait.until(ExpectedConditions.elementToBeClickable(By.id("genre-modal-dropdown")));
        Select genreSelect = new Select(genreField);
        genreSelect.selectByVisibleText("Comedy");
        WebElement ageGroup = wait.until(ExpectedConditions.elementToBeClickable(By.id("age-modal-dropdown")));
        Select ageGroupSelect = new Select(ageGroup);
        ageGroupSelect.selectByVisibleText("7+");
        WebElement releaseDateField = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@type='date' and @name='releaseDate']")));
        releaseDateField.sendKeys("27032025");
        submitButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit' and @value='submit' and contains(@class, 'btn-modal-upload')]")));
        // Submit again
        submitButton.click();
        alert = wait.until(ExpectedConditions.alertIsPresent());
        alertText = alert.getText();
        System.out.println(alertText);
        alert.accept();

        if (alertText.contains("Video Posted Successfully!")) {
            System.out.println("Verification Passed: Success Alert displayed for video uploaded successfully");
        } else {
            System.out.println("Verification Failed: Alert message incorrect or not displayed");
        }
    

        System.out.println("End Test case: testCase04 - Verify Upload Video Functionality");
    }

    public void testCase05() {
        System.out.println("Start Test case: testCase05 - Verify Like Counter Functionality");
        driver.get("https://xflix-qa.vercel.app/");

        // Click on a video and increase the like counter
        WebElement videoCard = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@id='60331f421f1d093ab5424475']")));
        String videoTitle = videoCard.findElement(By.xpath(".//p[@class='video-title']")).getText();
        videoCard.click();

        WebElement likeButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@class='btn btn-like']")));
        int initialLikes = Integer.valueOf(likeButton.getText().trim());

        likeButton.click();
       

        // Store the name of the video
        driver.switchTo().newWindow(WindowType.TAB);
        WebDriverWait wait = new WebDriverWait(driver, 10);
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));

        Set<String> windowsSet = driver.getWindowHandles();
        List<String> windowsList = new ArrayList<>(windowsSet);
        driver.switchTo().window(windowsList.get(1));
        driver.get("https://xflix-qa.vercel.app/");

        videoCard = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@id='60331f421f1d093ab5424475']")));
        videoTitle = videoCard.findElement(By.xpath(".//p[@class='video-title']")).getText();
        videoCard.click();

        likeButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@class='btn btn-like']")));
        int currentLikes = Integer.valueOf(likeButton.getText().trim());

        if(currentLikes==initialLikes+1){
            System.out.println("Verification Passed: Like counter increased as expected");
        } else {
            System.out.println("Verification Failed: Like counter did not increase correctly");
        }

        driver.close();
        driver.switchTo().window(windowsList.get(0));

    }

}
