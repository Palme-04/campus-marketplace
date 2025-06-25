describe('Article User Stories', () => {

    beforeEach(() => {
        cy.login('test2@example.com', 'P@ssw0rd');
    });

    it('should create an article', () => {
        cy.contains('a', 'Sell').click();

        cy.url().should('include', '/articles/new');

        cy.get('#title').type('My Awesome Test Article');

        cy.get('.ql-editor').type('This is a detailed description of the article. It is in great condition and works perfectly.');

        cy.get('#price').type('24.99');

        cy.get('#category').select('Technical Mathematics');
        // Image Upload:
        cy.get('input[type="file"]#images').selectFile('cypress/fixtures/test-image.jpeg');

        // submit the form
        cy.contains('button', 'Create').click();

        cy.url().should('include', '/articles');
        cy.contains('My Awesome Test Article').should('be.visible');
    });

    it('should edit an existing article', () => {
        cy.contains('a', 'Marketplace').click();

        cy.url().should('include', '/articles');

        cy.contains('.card', 'My Awesome Test Article')
            .find('a')
            .click();

        cy.url().should('match', /\/articles\/(\d+)$/)
            .then((urlMatch) => {
                cy.log(`Successfully navigated to detail page for Article`);
                cy.contains('h3', 'My Awesome Test Article').should('be.visible');
                cy.contains('button', 'Edit Article').click();
            });

        cy.get('#title').should('have.value', 'My Awesome Test Article');

        cy.log(`Successfully navigated to edit page for Article`);


        cy.get('#title').type(' has been edited');

        cy.get('.ql-editor').type('This is a detailed description of the edited article. It is in great condition and works perfectly.');

        cy.get('#price').type('19.99');

        cy.contains('button', 'Update Article').click();

        cy.url().should('include', '/articles');
        cy.contains('My Awesome Test Article has been edited').should('be.visible');
    });


    it('should delete an existing article', () => {
        cy.contains('a', 'Marketplace').click();

        cy.url().should('include', '/articles');

        cy.contains('.card', 'My Awesome Test Article')
            .find('a')
            .click();

        cy.url().should('match', /\/articles\/(\d+)$/)
            .then((urlMatch) => {
                cy.log(`Successfully navigated to detail page for Article`);
                cy.contains('h3', 'My Awesome Test Article').should('be.visible');
            });

        cy.contains('button', 'Edit Article').click();

        cy.get('#title').should('have.value', 'My Awesome Test Article has been edited');

        cy.log(`Successfully navigated to edit page for Article`);

        cy.contains('button', 'Delete Article').click();

        cy.contains('h3', 'Delete Article').should('be.visible');

        cy.get('#confirmCheckbox').check();

        cy.contains('button', 'Confirm').click();

        cy.url().should('include', '/articles');
        cy.contains('My Awesome Test Article has been edited').should('not.exist');
    });

});