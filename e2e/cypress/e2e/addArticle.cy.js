describe('Article Creation', () => {

    beforeEach(() => {
        cy.login('admin@email.com', 'password');
    });

    it('should navigate to the create article page after clicking the "Sell" link', () => {
        cy.contains('a', 'Sell').click();

        cy.url().should('include', '/articles/new');

        cy.get('#title').type('My Awesome Test Article');

        cy.get('.ql-editor').type('This is a detailed description of the article. It is in great condition and works perfectly.');

        cy.get('#price').type('24.99');

        // Image Upload:
        cy.get('input[type="file"]#images').selectFile('cypress/fixtures/test-image.jpeg');

        // submit the form
        cy.contains('button', 'Create').click();

        cy.url().should('include', '/articles');
        cy.contains('My Awesome Test Article').should('be.visible');
    });

});