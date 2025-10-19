package tests;

import pages.YouTubeHomePage;
import pages.YouTubeVideoPage;
import utils.TestUtils;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

@Listeners(listeners.TestListener.class)
public class YouTubeAutomationTest extends BaseTest {

    @Test(groups = {"automated", "regression", "youtube"}, description = "YouTube search and subscribe automation flow")
    @Severity(SeverityLevel.CRITICAL)
    public void youtubeSearchAndSubscribeFlow() {
        String searchQuery = TestUtils.generateRandomSearchQuery();

        new YouTubeHomePage()
                .navigateToYouTube()
                .assertPageTitleIs("YouTube")
                .searchFor(searchQuery)
                .assertSearchResultsDisplayed()
                .clickSecondSearchResult();

        new YouTubeVideoPage()
                .assertVideoPlayerVisible();
    }
}
