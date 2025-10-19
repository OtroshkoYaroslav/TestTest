package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import driver.DriverManager;

import java.util.List;

public class YouTubeVideoPage extends BasePage {
    private static final Logger logger = LoggerFactory.getLogger(YouTubeVideoPage.class);

    // Locators
    private static final By CHANNEL_AVATAR = By.cssSelector("ytd-video-owner-renderer #avatar");
    private static final By SUBSCRIBE_BUTTON = By.cssSelector("ytd-video-owner-renderer #subscribe-button");
    private static final By SUBSCRIBE_BUTTON_ALT = By.cssSelector("button[aria-label*='Subscribe']");
    private static final By SUBSCRIBE_BUTTON_ALT2 = By.cssSelector("ytd-subscribe-button-renderer button");
    private static final By SUBSCRIBE_BUTTON_ALT3 = By.cssSelector("button.yt-spec-button-shape-next");
    private static final By SUBSCRIBE_BUTTON_ALT4 = By.cssSelector("button[class*='yt-spec-button-shape-next']");
    private static final By SUBSCRIBE_BUTTON_ALT5 = By.cssSelector("ytd-subscribe-button-renderer button.yt-spec-button-shape-next");
    private static final By LOGIN_TEXT = By.xpath("//*[contains(text(), 'Увійти')]");
    private static final By VIDEO_PLAYER = By.cssSelector("video");
    private static final By VIDEO_PLAYER_ALT = By.cssSelector("ytd-player video");
    private static final By VIDEO_PLAYER_ALT2 = By.cssSelector("#movie_player video");
    private static final By RECOMMENDED_VIDEOS = By.cssSelector("ytd-compact-video-renderer");
    private static final By RECOMMENDED_VIDEOS_ALT = By.cssSelector("ytd-video-renderer");
    private static final By RECOMMENDED_VIDEOS_ALT2 = By.cssSelector("ytd-rich-item-renderer");
    private static final By RECOMMENDED_VIDEOS_ALT3 = By.cssSelector("ytd-lockup-view-model");
    private static final By RECOMMENDED_VIDEO_TITLE = By.cssSelector("h3 a");
    private static final By RECOMMENDED_VIDEO_LINK = By.cssSelector("a#video-title");
    private static final By RECOMMENDED_VIDEO_THUMBNAIL = By.cssSelector("ytd-thumbnail a");
    private static final By RECOMMENDED_VIDEO_THUMBNAIL_ALT = By.cssSelector("a#thumbnail");
    private static final By RECOMMENDED_VIDEO_CLICKABLE = By.cssSelector("a[href*='/watch']");
    private static final By RECOMMENDED_SHORTS_BADGE = By.cssSelector("yt-badge-shape[aria-label='Shorts']");
    private static final By RECOMMENDED_SHORTS_BADGE_ALT = By.cssSelector("yt-badge-shape.yt-badge-shape--thumbnail-default");
    
    // Більш специфічні селектори для кліку
    private static final By RECOMMENDED_VIDEO_MAIN_LINK = By.cssSelector("a[href*='/watch']");
    private static final By RECOMMENDED_VIDEO_TITLE_LINK = By.cssSelector("h3 a[href*='/watch']");
    private static final By RECOMMENDED_VIDEO_THUMBNAIL_LINK = By.cssSelector("ytd-thumbnail a[href*='/watch']");

    public YouTubeVideoPage assertVideoPlayerVisible() {
        logger.info("Asserting video player is visible");
        try {
            waitForElementToBeVisible(VIDEO_PLAYER);
        } catch (Exception e) {
            logger.warn("Primary video player not found, trying alternative selectors");
            try {
                waitForElementToBeVisible(VIDEO_PLAYER_ALT);
            } catch (Exception e2) {
                logger.warn("Alternative video player not found, trying second alternative");
                waitForElementToBeVisible(VIDEO_PLAYER_ALT2);
            }
        }
        return this;
    }

    public YouTubeVideoPage clickChannelAvatar() {
        logger.info("Clicking on channel avatar");
        waitForElementToBeVisible(VIDEO_PLAYER); // Wait for video to load
        clickElement(CHANNEL_AVATAR);
        return this;
    }

    public YouTubeVideoPage clickSubscribeButton() {
        logger.info("Clicking on subscribe button");
        try {
            clickElement(SUBSCRIBE_BUTTON);
        } catch (Exception e) {
            logger.warn("Primary subscribe button not found, trying alternative selectors");
            try {
                clickElement(SUBSCRIBE_BUTTON_ALT);
            } catch (Exception e2) {
                logger.warn("Alternative subscribe button not found, trying second alternative");
                try {
                    clickElement(SUBSCRIBE_BUTTON_ALT2);
                } catch (Exception e3) {
                    logger.warn("Second alternative not found, trying third alternative");
                    try {
                        clickElement(SUBSCRIBE_BUTTON_ALT3);
                    } catch (Exception e4) {
                        logger.warn("Third alternative not found, trying fourth alternative");
                        try {
                            clickElement(SUBSCRIBE_BUTTON_ALT4);
                        } catch (Exception e5) {
                            logger.warn("Fourth alternative not found, trying fifth alternative");
                            clickElement(SUBSCRIBE_BUTTON_ALT5);
                        }
                    }
                }
            }
        }
        return this;
    }

    public YouTubeVideoPage assertLoginTextDisplayed(String expectedText) {
        logger.info("Asserting login text is displayed: {}", expectedText);
        boolean isLoginTextDisplayed = isElementDisplayed(LOGIN_TEXT);
        Assert.assertTrue(isLoginTextDisplayed, "Login text '" + expectedText + "' is not displayed");
        
        String actualText = getElementText(LOGIN_TEXT);
        Assert.assertEquals(actualText, expectedText, 
            "Expected login text '" + expectedText + "', but got: " + actualText);
        return this;
    }

    private boolean isRecommendedVideoShorts(WebElement videoElement) {
        try {
            // Check for Shorts badge
            boolean hasShortsBadge = videoElement.findElement(RECOMMENDED_SHORTS_BADGE).isDisplayed() || 
                                   videoElement.findElement(RECOMMENDED_SHORTS_BADGE_ALT).isDisplayed();
            
            // Also check for Shorts-specific attributes or text
            String videoText = videoElement.getText().toLowerCase();
            boolean hasShortsText = videoText.contains("shorts") || videoText.contains("короткі");
            
            // Check for Shorts-specific CSS classes or attributes
            String elementClass = videoElement.getAttribute("class");
            boolean hasShortsClass = elementClass != null && elementClass.contains("shorts");
            
            boolean isShorts = hasShortsBadge || hasShortsText || hasShortsClass;
            
            if (isShorts) {
                logger.info("Detected recommended Shorts video: badge={}, text={}, class={}", 
                    hasShortsBadge, hasShortsText, hasShortsClass);
            }
            
            return isShorts;
        } catch (Exception e) {
            logger.debug("Error checking if recommended video is Shorts: {}", e.getMessage());
            return false;
        }
    }

    public YouTubeVideoPage clickFourthRecommendedVideo() {
        logger.info("Clicking on fourth recommended video from sidebar");
        List<WebElement> recommendedVideos = DriverManager.getDriver().findElements(RECOMMENDED_VIDEOS);
        
        // Try alternative selectors if no videos found
        if (recommendedVideos.size() < 4) {
            logger.warn("Not enough videos found with primary selector, trying alternatives");
            recommendedVideos = DriverManager.getDriver().findElements(RECOMMENDED_VIDEOS_ALT);
        }
        
        if (recommendedVideos.size() < 4) {
            logger.warn("Not enough videos found with first alternative, trying second alternative");
            recommendedVideos = DriverManager.getDriver().findElements(RECOMMENDED_VIDEOS_ALT2);
        }
        
        if (recommendedVideos.size() < 4) {
            logger.warn("Not enough videos found with second alternative, trying third alternative");
            recommendedVideos = DriverManager.getDriver().findElements(RECOMMENDED_VIDEOS_ALT3);
        }
        
        if (recommendedVideos.size() >= 4) {
            WebElement fourthVideo = recommendedVideos.get(3);
            
            // Check if fourth video is Shorts, if so find next non-Shorts video
            int videoIndex = 3;
            while (videoIndex < recommendedVideos.size() && isRecommendedVideoShorts(fourthVideo)) {
                logger.info("Recommended video {} is Shorts, trying next video", videoIndex + 1);
                videoIndex++;
                if (videoIndex < recommendedVideos.size()) {
                    fourthVideo = recommendedVideos.get(videoIndex);
                }
            }
            
            if (videoIndex >= recommendedVideos.size()) {
                throw new RuntimeException("No non-Shorts recommended videos found");
            }
            
            logger.info("Found {} recommended videos, selected video at index {} (skipped {} Shorts)", 
                recommendedVideos.size(), videoIndex, videoIndex - 3);
            
            try {
                // Try clicking on the main video link first
                fourthVideo.findElement(RECOMMENDED_VIDEO_MAIN_LINK).click();
                logger.info("Successfully clicked on main video link");
            } catch (Exception e) {
                logger.warn("Main video link not found, trying title link");
                try {
                    fourthVideo.findElement(RECOMMENDED_VIDEO_TITLE_LINK).click();
                } catch (Exception e2) {
                    logger.warn("Title link not found, trying thumbnail link");
                    try {
                        fourthVideo.findElement(RECOMMENDED_VIDEO_THUMBNAIL_LINK).click();
                    } catch (Exception e3) {
                        logger.warn("Thumbnail link not found, trying generic selectors");
                        try {
                            fourthVideo.findElement(RECOMMENDED_VIDEO_TITLE).click();
                        } catch (Exception e4) {
                            logger.warn("Generic title not found, trying alternative selectors");
                            try {
                                fourthVideo.findElement(RECOMMENDED_VIDEO_LINK).click();
                            } catch (Exception e5) {
                                logger.warn("Alternative link not found, trying thumbnail");
                                try {
                                    fourthVideo.findElement(RECOMMENDED_VIDEO_THUMBNAIL).click();
                                } catch (Exception e6) {
                                    logger.warn("Primary thumbnail not found, trying alternative thumbnail");
                                    fourthVideo.findElement(RECOMMENDED_VIDEO_THUMBNAIL_ALT).click();
                                }
                            }
                        }
                    }
                }
            }
        } else {
            throw new RuntimeException("Not enough recommended videos found. Found: " + recommendedVideos.size());
        }
        
        return this;
    }
}
