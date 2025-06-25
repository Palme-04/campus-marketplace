describe('Chat Messages', () => {

    beforeEach(() => {
        cy.login('test2@example.com', 'P@ssw0rd');
        cy.contains('a', 'Marketplace').click();
        cy.contains('h2', 'Marketplace').should('be.visible')
    });

    it('should send a chat message', () => {

        cy.url().should('include', '/articles');

        cy.contains('.card', 'Diskrete Mathematik Mitschrift')
            .find('a')
            .click();

        cy.url().should('include', 'articles/-10');
        cy.contains('h3', 'Diskrete Mathematik Mitschrift').should('be.visible');

        cy.contains('button', 'Contact Seller').click();

        cy.url().should('include', '/chats');

        cy.contains('button', 'Send')

        cy.get('.ql-editor')
            .should('be.visible')
            .should('have.attr', 'contenteditable', 'true') // This is the new assertion
            .type("Hallo, was letzte preis?");

        cy.get('.ql-editor').type('{enter}');

        cy.contains('.message-bubble', "Hallo, was letzte preis?")
            .should('be.visible'); // Assert the message appeared

        cy.contains('.own-message',"Hallo, was letzte preis?")
            .should('be.visible');

        cy.get('.ql-editor').find('p').should('have.text', '');

    });


});