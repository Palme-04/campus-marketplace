/**
 * Generic login command that takes email and password.
 *
 * @param {string} email The email of the user to log in.
 * @param {string} password The password for the user.
 */
Cypress.Commands.add('login', (email, password) => {
    cy.fixture('settings').then(settings => {
        cy.visit(settings.baseUrl);

        // Step 2: Click the 'Login' link to navigate to the login form
        cy.contains('a', 'Login').click();

        // Step 3: Use the specific IDs from your HTML to find the inputs
        cy.get('#inputUsername').type(email);
        cy.get('#password').type(password);

        // Step 4: Find the button by its text and click it
        cy.contains('button', 'Login').click();

        // Step 5: Assert that the login was successful by checking the URL
        // Adjust '/articles' if your app redirects to a different page after login
        cy.url().should('include', 'http://localhost:4200/#/')
        cy.contains('p', 'The student marketplace for TU Wien.').should('be.visible');
    });
});

Cypress.Commands.add('loginAdmin', () => {
    cy.fixture('settings').then(settings => {
        cy.visit(settings.baseUrl);
        cy.contains('a', 'Login').click();
        cy.get('input[name="username"]').type(settings.adminUser);
        cy.get('input[name="password"]').type(settings.adminPw);
        cy.contains('button', 'Login').click();
    })
})

Cypress.Commands.add('createMessage', (msg) => {
    cy.fixture('settings').then(settings => {
        cy.contains('a', 'Message');
        cy.contains('button', 'Add message').click();
        cy.get('input[name="title"]').type('title' +  msg);
        cy.get('textarea[name="summary"]').type('summary' +  msg);
        cy.get('textarea[name="text"]').type('text' +  msg);
        cy.get('button[id="add-msg"]').click();
        cy.get('button[id="close-modal-btn"]').click();

        cy.contains('title' +  msg).should('be.visible');
        cy.contains('summary' +  msg).should('be.visible');
    })
})
