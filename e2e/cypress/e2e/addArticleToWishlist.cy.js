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

        // Assert that we've successfully navigated. The URL should now be for a single article.
        // We also check if the title is now a prominent heading on the new page.
        cy.url().should('include', 'articles/-10');
        cy.contains('h3', 'Diskrete Mathematik Mitschrift').should('be.visible'); // A good check for being on the right page

        // -- Step 2: Add the article to the wishlist from the detail page --

        // Find the star icon button and click it.
        // It's best to use a data-cy attribute for this button, e.g., [data-cy="add-to-wishlist-btn"]
        // If not available, we can find it by its 'title' or 'aria-label'. Let's assume a data-cy attribute for robustness.
        cy.contains('button', 'Add to Wishlist').click();

        // The Assertion: After the click, the button's state should change.
        // We verify two things for a very strong assertion:
        // 1. The button's text now says 'Remove from Wishlist'.
        // 2. The icon inside the button now has the 'bi-star-fill' class.
        cy.contains('button', 'Remove from Wishlist')
            .should('be.visible')
            .find('i') // Find the <i> icon element within the button
            .should('have.class', 'bi-star-fill'); // Assert it has the "filled star" class


        // -- Step 3: Navigate to the wishlist and verify the article is there --

        // Find the 'Wishlist' link in the main header and click it.
        cy.contains('a', 'Wishlist').click();

        // Assert that we are on the wishlist page.
        cy.url().should('include', '/wishlist');

        // The final and most important assertion:
        // Verify that the article we added is now visible on the wishlist page.
        // We assume wishlist items are contained in an element with class '.wishlist-item'.
        cy.contains('.card', 'Diskrete Mathematik Mitschrift').should('be.visible');
    });

    it('should remove article from the wishlist after clicking remove from wishlist button', () => {

        cy.url().should('include', '/articles');

        cy.contains('.card', 'Diskrete Mathematik Mitschrift')
            .find('a')
            .click();

        // Assert that we've successfully navigated. The URL should now be for a single article.
        // We also check if the title is now a prominent heading on the new page.
        cy.url().should('include', 'articles/-10');
        cy.contains('h3', 'Diskrete Mathematik Mitschrift').should('be.visible'); // A good check for being on the right page

        // -- Step 2: Add the article to the wishlist from the detail page --

        // Find the star icon button and click it.
        // It's best to use a data-cy attribute for this button, e.g., [data-cy="add-to-wishlist-btn"]
        // If not available, we can find it by its 'title' or 'aria-label'. Let's assume a data-cy attribute for robustness.
        cy.contains('button', 'Remove from Wishlist').click();

        // The Assertion: After the click, the button's state should change.
        // We verify two things for a very strong assertion:
        // 1. The button's text now says 'Remove from Wishlist'.
        // 2. The icon inside the button now has the 'bi-star-fill' class.
        cy.contains('button', 'Add to Wishlist')
            .should('be.visible')
            .find('i') // Find the <i> icon element within the button
            .should('have.class', 'bi bi-star');


        // -- Step 3: Navigate to the wishlist and verify the article is there --

        // Find the 'Wishlist' link in the main header and click it.
        cy.contains('a', 'Wishlist').click();

        // Assert that we are on the wishlist page.
        cy.url().should('include', '/wishlist');

        // The final and most important assertion:
        // Verify that the article we added is now visible on the wishlist page.
        // We assume wishlist items are contained in an element with class '.wishlist-item'.
        cy.contains('.card', 'Diskrete Mathematik Mitschrift').should('not.exist');
    });

});