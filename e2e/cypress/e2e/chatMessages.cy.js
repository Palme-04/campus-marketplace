describe('Chat Messages', () => {

    beforeEach(() => {
        cy.login('admin@email.com', 'password');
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

        cy.url().should('include', '/chats/');

        cy.contains('button', 'Send Offer')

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

    it('should send a price offer', () => {

        cy.url().should('include', '/articles');

        cy.contains('.card', 'Diskrete Mathematik Mitschrift')
            .find('a')
            .click();

        cy.url().should('include', 'articles/-10');
        cy.contains('h3', 'Diskrete Mathematik Mitschrift').should('be.visible');

        cy.contains('button', 'Contact Seller').click();

        cy.url().should('include', '/chats/');

        cy.contains('button', 'Send Offer').should('be.visible');

        cy.get('input[name="offerAmount"]')
            .should('be.visible')
            .clear() // Clear any pre-filled value
            .type('10.00');

        cy.contains('button', 'Send Offer').click();


        cy.contains('.message-bubble', "Offered €10")
            .should('be.visible');

        cy.contains('.own-message',"Offered €10")
            .should('be.visible');
    });

});