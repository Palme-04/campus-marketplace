describe('Article Creation', () => {

    beforeEach(() => {
        cy.login('admin@email.com', 'password');
        cy.contains('a', 'Marketplace').click();
        cy.contains('h2', 'Marketplace').should('be.visible')
    });

    it('should add article to the wishlist after clicking add to wishlist button', () => {

        cy.url().should('include', '/articles');

        cy.contains('.card', 'Diskrete Mathematik Mitschrift')
            .find('a')
            .click();

        cy.url().should('include', 'articles/-10');
        cy.contains('h3', 'Diskrete Mathematik Mitschrift').should('be.visible'); // A good check for being on the right page

        cy.contains('button', 'Add to Wishlist').click();

        cy.contains('button', 'Remove from Wishlist')
            .should('be.visible')
            .find('i') // Find the <i> icon element within the button
            .should('have.class', 'bi-star-fill'); // Assert it has the "filled star" class
        cy.contains('a', 'Wishlist').click();

        cy.url().should('include', '/wishlist');

        cy.contains('.card', 'Diskrete Mathematik Mitschrift').should('be.visible');
    });

    it('should remove article from the wishlist after clicking remove from wishlist button', () => {

        cy.url().should('include', '/articles');

        cy.contains('.card', 'Diskrete Mathematik Mitschrift')
            .find('a')
            .click();

        cy.url().should('include', 'articles/-10');
        cy.contains('h3', 'Diskrete Mathematik Mitschrift').should('be.visible'); // A good check for being on the right page

        cy.contains('button', 'Remove from Wishlist').click();

        cy.contains('button', 'Add to Wishlist')
            .should('be.visible')
            .find('i') // Find the <i> icon element within the button
            .should('have.class', 'bi bi-star');

        cy.contains('a', 'Wishlist').click();

        cy.url().should('include', '/wishlist');

        cy.contains('.card', 'Diskrete Mathematik Mitschrift').should('not.exist');
    });

});