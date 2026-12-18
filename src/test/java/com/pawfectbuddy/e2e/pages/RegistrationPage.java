package com.pawfectbuddy.e2e.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RegistrationPage {
    private final Page page;

    public void fillRegistrationForm(String email, String username, String password, String repeatPassword) {
        page.getByLabel("Email", new Page.GetByLabelOptions().setExact(true)).fill(email);
        page.getByLabel("Username", new Page.GetByLabelOptions().setExact(true)).fill(username);
        page.getByLabel("Password", new Page.GetByLabelOptions().setExact(true)).fill(password);
        page.getByLabel("Repeat password", new Page.GetByLabelOptions().setExact(true)).fill(repeatPassword);
    }

    public void open() {
        page.navigate("http://localhost:8080/registration.xhtml");
    }

    public void submit() {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign up")).click();
    }

}
