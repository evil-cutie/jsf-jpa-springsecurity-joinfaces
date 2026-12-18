package com.pawfectbuddy.e2e;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import java.util.UUID;
import com.pawfectbuddy.e2e.pages.RegistrationPage;
import org.junit.jupiter.api.*;

public class RegistrationTest {
    private Playwright playwright;
    private Page page;
    private RegistrationPage registrationPage;

    @BeforeEach
    public void setUp() {
        playwright = Playwright.create();
        Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
        page = browser.newPage();
        registrationPage = new RegistrationPage(page);
    }

    @Test
    public void newUserCanRegisterWithValidDetails() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        registrationPage.open();
        registrationPage.fillRegistrationForm("test_" + id + "@example.test", "user_" + id, "12345", "12345");
        registrationPage.submit();
        assertThat(page).hasURL("http://localhost:8080/redirect.xhtml");
    }

    @Test
    public void newUserCanRegisterWithExistingEmail() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        String email = "test_" + id + "@example.test";
        registrationPage.open();
        registrationPage.fillRegistrationForm(email, "user_" + id, "12345", "12345");
        registrationPage.submit();
        assertThat(page).hasURL("http://localhost:8080/redirect.xhtml");
        registrationPage.open();
        registrationPage.fillRegistrationForm(email, "user2_" + id, "12345", "12345");
        registrationPage.submit();
        assertThat(page).hasURL("http://localhost:8080/redirect.xhtml");
    }


    @Test
    public void newUserCantRegisterWithMismatchedPasswords() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        registrationPage.open();
        registrationPage.fillRegistrationForm("test_" + id + "@example.test", "user_" + id, "125", "12345");
        registrationPage.submit();
        assertThat(page.getByRole(AriaRole.ALERT).getByText("Passwords don't match")).isVisible();
        assertThat(page).hasURL("http://localhost:8080/registration.xhtml");
    }

    @Test
    public void newUserCantRegisterWithInvalidEmail() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        registrationPage.open();
        registrationPage.fillRegistrationForm("test_" + id, "user_" + id, "12345", "12345");
        registrationPage.submit();
        assertThat(page.getByText("Invalid email format")).isVisible();
        assertThat(page).hasURL("http://localhost:8080/registration.xhtml");
    }

    @Test
    public void newUserCantRegisterWithInvalidUsername() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        registrationPage.open();
        registrationPage.fillRegistrationForm("test_" + id + "@example.test", "ab", "12345", "12345");
        registrationPage.submit();
        assertThat(page.getByText("Required username length is 3-50")).isVisible();
        assertThat(page).hasURL("http://localhost:8080/registration.xhtml");
    }

    @Test
    public void newUserCantRegisterWithoutPassword() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        registrationPage.open();
        registrationPage.fillRegistrationForm("test_" + id + "@example.test", "test_" + id, "", "");
        registrationPage.submit();
        Locator errors = page.locator("#message").getByText("Password is required", new Locator.GetByTextOptions().setExact(true));
        assertThat(errors).hasCount(2);
        assertThat(page).hasURL("http://localhost:8080/registration.xhtml");
    }

    @Test
    public void newUserCantRegisterWithoutUsername() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        registrationPage.open();
        registrationPage.fillRegistrationForm("test_" + id + "@example.test", "", "12345", "12345");
        registrationPage.submit();
        Locator usernameError = page.locator("#message").getByText("Username is required");
        assertThat(usernameError).isVisible();
        assertThat(page).hasURL("http://localhost:8080/registration.xhtml");
    }

    @Test
    public void newUserCantRegisterWithoutEmail() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        registrationPage.open();
        registrationPage.fillRegistrationForm("", "test_" + id, "12345", "12345");
        registrationPage.submit();
        Locator emailError = page.locator("#message").getByText("Email is required");
        assertThat(emailError).isVisible();
        assertThat(page).hasURL("http://localhost:8080/registration.xhtml");
    }

    @Test
    public void newUserCantRegisterWithExistingUsername() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        String username = "test_" + id;
        registrationPage.open();
        registrationPage.fillRegistrationForm("test_" + id + "@example.test", username, "12345", "12345");
        registrationPage.submit();
        assertThat(page).hasURL("http://localhost:8080/redirect.xhtml");
        registrationPage.open();
        registrationPage.fillRegistrationForm("test_" + id + "2@example.test", username, "12345", "12345");
        registrationPage.submit();
        Locator usernameError = page.locator("#message").getByText("Username already exists");
        assertThat(usernameError).isVisible();
        assertThat(page).hasURL("http://localhost:8080/registration.xhtml");
    }

    @AfterEach
    public void tearDown() {
        if (playwright != null) {
            playwright.close();
        }
    }
}
