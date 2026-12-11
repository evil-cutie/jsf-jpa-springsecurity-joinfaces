package com.pawfectbuddy.e2e;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import java.util.UUID;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ListingTest {
    private Playwright playwright;
    private Page page;

    @BeforeEach
    public void setUp() {
        playwright = Playwright.create();
        Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
        page = browser.newPage();
    }

    @Test
    public void createListingWithValidInput() {
        login("test_usr", "pass123");
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Create adoption")).click();
        assertThat(page).hasURL("http://localhost:8080/adoption.xhtml");
        String title = "adoption_" + UUID.randomUUID().toString().substring(0, 8);
        fillListingForm(title, "+123456789", "A friendly guinea pig looking for a home.", "guinea pig", "Haifa");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit")).click();
        assertThat(page).hasURL("http://localhost:8080/redirect.xhtml");
        Locator newListing = findListing(title);
        assertThat(newListing.locator(".product-description")).hasText("A friendly guinea pig looking for a home.");
        assertThat(newListing.locator(".product-grid-item-bottom").locator(".product-category")).hasText("Haifa");
        assertThat(newListing.locator(".product-grid-item-top").locator(".product-category")).hasText("guinea pig");
    }

    @Test
    public void cannotCreateListingWithoutTitle() {
        login("test_usr", "pass123");
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Create adoption")).click();
        fillListingForm("","+123456789", "Some text here", "parrot", "Haifa");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit")).click();
        Locator titleError = page.locator("[id$=':message']").getByText("Title is required", new Locator.GetByTextOptions().setExact(true));
        assertThat(titleError).isVisible();
        assertThat(page).hasURL("http://localhost:8080/adoption.xhtml");
    }

    @Test
    public void cannotCreateListingWithoutPhone() {
        login("test_usr", "pass123");
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Create adoption")).click();
        fillListingForm("test_title","", "Some text here", "parrot", "Haifa");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit")).click();
        Locator titleError = page.locator("[id$=':message']").getByText("Phone number is required", new Locator.GetByTextOptions().setExact(true));
        assertThat(titleError).isVisible();
        assertThat(page).hasURL("http://localhost:8080/adoption.xhtml");
    }

    @Test
    public void cannotCreateListingWithoutDescription() {
        login("test_usr", "pass123");
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Create adoption")).click();
        fillListingForm("test_title","+123456789", "", "parrot", "Haifa");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit")).click();
        Locator titleError = page.locator("[id$=':message']").getByText("Description is required", new Locator.GetByTextOptions().setExact(true));
        assertThat(titleError).isVisible();
        assertThat(page).hasURL("http://localhost:8080/adoption.xhtml");
    }

    private void fillListingForm(String title, String phone, String description, String animalType, String location) {
        page.getByLabel("Title", new Page.GetByLabelOptions().setExact(true)).fill(title);
        page.getByLabel("How can we contact you?", new Page.GetByLabelOptions().setExact(true)).fill(phone);
        page.getByLabel("Description", new Page.GetByLabelOptions().setExact(true)).fill(description);
        Locator animalOptions = page.locator("[id$=':animalType']").getByRole(AriaRole.COMBOBOX);
        animalOptions.click();
        page.locator("[id$=':animalType_panel']").getByText(animalType, new Locator.GetByTextOptions().setExact(true)).click();
        Locator locationOptions = page.locator("[id$=':location']").getByRole(AriaRole.COMBOBOX);
        locationOptions.click();
        page.locator("[id$=':location_panel']").getByText(location, new Locator.GetByTextOptions().setExact(true)).click();
        page.locator("input[type='file']").setInputFiles(Path.of("/Users/xen/Desktop/guinea-pig.jpg"));
    }

    private Locator listingOnCurrentPage(String title) {
        Locator cards = page.locator(".product-grid-item"); //locates all cards on page
        Locator titleText = page.getByText(title, new Page.GetByTextOptions().setExact(true)); //finds element containing the title
        return cards.filter(new Locator.FilterOptions().setHas(titleText));
    }

    private Locator findListing(String title) {
        page.navigate("http://localhost:8080/index.xhtml");
        Locator listing = listingOnCurrentPage(title);
        Locator nextPage = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Next Page").setExact(true));
        Locator currentPage = page.locator(".ui-paginator-page.ui-state-active");
        assertThat(currentPage).hasText("1");
        while (true) {
            if (listing.isVisible()) return listing;
            if (nextPage.getAttribute("class").contains("ui-state-disabled"))
                throw new AssertionError("Listing was not found: " + title);
            // confirm that next page number is correct
            int nextPageNumber = Integer.parseInt(currentPage.innerText().trim()) + 1;
            nextPage.click();
            assertThat(currentPage).hasText(String.valueOf(nextPageNumber));
        }
    }

    private void login(String username, String password) {
        page.navigate("http://localhost:8080/login.xhtml");
        page.getByLabel("Username", new Page.GetByLabelOptions().setExact(true)).fill(username);
        page.getByLabel("Password", new Page.GetByLabelOptions().setExact(true)).fill(password);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();
    }

    @AfterEach
    public void tearDown() {
        if (playwright != null) {
            playwright.close();
        }
    }
}
