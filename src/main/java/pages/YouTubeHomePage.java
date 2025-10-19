package pages;

import driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import java.util.List;

public class YouTubeHomePage extends BasePage {
    private static final Logger logger = LoggerFactory.getLogger(YouTubeHomePage.class);

    // Locators
    private static final By SEARCH_BOX = By.name("search_query");
    private static final By SEARCH_BUTTON = By.cssSelector("button[aria-label='Search']");
    private static final By SEARCH_BUTTON_ALT = By.cssSelector("button.ytSearchboxComponentSearchButton");
    private static final By SEARCH_BUTTON_ALT2 = By.cssSelector("ytd-searchbox button");
    private static final By SEARCH_RESULTS = By.cssSelector("div#contents ytd-video-renderer");
    private static final By VIDEO_TITLE = By.cssSelector("h3.title-and-badge a");
    private static final By VIDEO_THUMBNAIL = By.cssSelector("div#thumbnail");
    private static final By VIDEO_LINK = By.cssSelector("a#video-title");
    private static final By VIDEO_THUMBNAIL_ALT = By.cssSelector("ytd-thumbnail a");
    private static final By SHORTS_BADGE = By.cssSelector("yt-badge-shape[aria-label='Shorts']");
    private static final By SHORTS_BADGE_ALT = By.cssSelector("yt-badge-shape.yt-badge-shape--thumbnail-default");

    public YouTubeHomePage navigateToYouTube() { //мабуть навігацію треба перенести в base page
        logger.info("Navigating to YouTube home page");
        DriverManager.navigateTo("https://www.youtube.com/");
        waitForElementToBeVisible(SEARCH_BOX);
        return this;
    }

    public YouTubeHomePage assertPageTitleIs(String expectedTitle) {
        logger.info("Asserting page title is: {}", expectedTitle);
        String actualTitle = DriverManager.getTitle();
        Assert.assertEquals(actualTitle, expectedTitle, 
            "Expected page title '" + expectedTitle + "', but got: " + actualTitle);
        return this;
    }

    public YouTubeHomePage searchFor(String searchQuery) {
        logger.info("Performing search with query: {}", searchQuery);
        sendTextToElement(SEARCH_BOX, searchQuery);
        
        // Try different search button selectors
        try {
            clickElement(SEARCH_BUTTON);
        } catch (Exception e) {
            logger.warn("Primary search button not found, trying alternative selectors");
            try {
                clickElement(SEARCH_BUTTON_ALT);
            } catch (Exception e2) {
                logger.warn("Alternative search button not found, trying second alternative");
                clickElement(SEARCH_BUTTON_ALT2);
            }
        }
        
        waitForElementToBeVisible(SEARCH_RESULTS);
        return this;
    }

    public YouTubeHomePage assertSearchResultsDisplayed() {
        logger.info("Asserting search results are displayed");
        List<WebElement> results = DriverManager.getDriver().findElements(SEARCH_RESULTS);
        Assert.assertTrue(results.size() > 0, "No search results found");
        logger.info("Found {} search results", results.size());
        return this;
    }

    private boolean isVideoShorts(WebElement videoElement) {
        try {
            // Check for Shorts badge
            boolean hasShortsBadge = videoElement.findElement(SHORTS_BADGE).isDisplayed() || 
                                   videoElement.findElement(SHORTS_BADGE_ALT).isDisplayed();
            
            // Also check for Shorts-specific attributes or text
            String videoText = videoElement.getText().toLowerCase();
            boolean hasShortsText = videoText.contains("shorts") || videoText.contains("короткі");
            
            // Check for Shorts-specific CSS classes or attributes
            String elementClass = videoElement.getAttribute("class");
            boolean hasShortsClass = elementClass != null && elementClass.contains("shorts");
            
            boolean isShorts = hasShortsBadge || hasShortsText || hasShortsClass;
            
            if (isShorts) {
                logger.info("Detected Shorts video: badge={}, text={}, class={}", 
                    hasShortsBadge, hasShortsText, hasShortsClass);
            }
            
            return isShorts;
        } catch (Exception e) {
            logger.debug("Error checking if video is Shorts: {}", e.getMessage());
            return false;
        }
    }

    public YouTubeHomePage clickSecondSearchResult() {
        logger.info("Clicking on second search result");
        By secondVideoXPath = By.xpath("(//div[@id='contents']//ytd-video-renderer)[2]//a[@id='video-title']");
        clickElement(secondVideoXPath);
        return this;
    }

    public YouTubeHomePage clickFourthVideo() {
        logger.info("Clicking on fourth video from search results (skipping Shorts)");
        List<WebElement> results = DriverManager.getDriver().findElements(SEARCH_RESULTS);
        if (results.size() >= 4) {
            WebElement fourthVideo = results.get(3);
            
            // Check if fourth video is Shorts, if so find next non-Shorts video
            int videoIndex = 3;
            while (videoIndex < results.size() && isVideoShorts(fourthVideo)) {
                logger.info("Video {} is Shorts, trying next video", videoIndex + 1);
                videoIndex++;
                if (videoIndex < results.size()) {
                    fourthVideo = results.get(videoIndex);
                }
            }
            
            if (videoIndex >= results.size()) {
                throw new RuntimeException("No non-Shorts videos found in search results");
            }
            
            try {
                fourthVideo.findElement(VIDEO_THUMBNAIL).click();
            } catch (Exception e) {
                logger.warn("Video thumbnail not found, trying alternative selectors");
                try {
                    fourthVideo.findElement(VIDEO_THUMBNAIL_ALT).click();
                } catch (Exception e2) {
                    logger.warn("Alternative thumbnail not found, trying video link");
                    fourthVideo.findElement(VIDEO_LINK).click();
                }
            }
        } else {
            throw new RuntimeException("Not enough search results found for fourth video");
        }
        return this;
    }
}
