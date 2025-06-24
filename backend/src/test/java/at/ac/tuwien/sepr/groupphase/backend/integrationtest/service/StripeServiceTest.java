package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.*;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.exception.ArticleUnavailibleException;
import at.ac.tuwien.sepr.groupphase.backend.exception.CustomStripeException;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.ArticleJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StripeService;
import com.stripe.exception.ApiException;
import com.stripe.model.Account;
import com.stripe.model.AccountLink;
import com.stripe.model.Customer;
import com.stripe.model.checkout.Session;
import com.stripe.param.AccountCreateParams;
import com.stripe.param.AccountLinkCreateParams;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class StripeServiceTest {
    private AccountJdbcDao accountJdbcDao;
    private ArticleJdbcDao articleJdbcDao;
    private PaymentJdbcDao paymentJdbcDao;
    private StripeService stripeService;

    @BeforeEach
    void setUp() {
        accountJdbcDao = mock(AccountJdbcDao.class);
        articleJdbcDao = mock(ArticleJdbcDao.class);
        paymentJdbcDao = mock(PaymentJdbcDao.class);
        stripeService = new StripeService(accountJdbcDao, articleJdbcDao, paymentJdbcDao);
    }

    @Test
    void stripeAccountOnboardingComplete_whenComplete_shouldReturnTrue() throws Exception {
        Account account = mock(Account.class);
        Account.Requirements requirements = mock(Account.Requirements.class);

        when(accountJdbcDao.getStripeAccountIdByUserId(1)).thenReturn("acct_test");
        when(account.getChargesEnabled()).thenReturn(true);
        when(account.getDetailsSubmitted()).thenReturn(true);
        when(account.getRequirements()).thenReturn(requirements);
        when(requirements.getCurrentlyDue()).thenReturn(List.of());

        try (MockedStatic<Account> accountStaticMock = mockStatic(Account.class)) {
            accountStaticMock.when(() -> Account.retrieve("acct_test")).thenReturn(account);
            boolean result = stripeService.stripeAccountOnboardingComplete(1);
            assertThat(result).isTrue();
        }
    }

    @Test
    void generateStripeCheckoutSession_whenArticleAvailable_shouldReturnSessionId() throws Exception {
        Article article = new Article(1, "Book", "Desc", 10.0, LocalDateTime.now() , ArticleStatus.AVAILABLE,ArticleCategory.LectureScriptCopies ,2 );
        PaymentRequestDto request = new PaymentRequestDto(1, 2, "http://failure", "http://success", 9.99);

        when(articleJdbcDao.getById(1)).thenReturn(article);
        when(accountJdbcDao.getStripeCustomerIdByUserId(1)).thenReturn("cus_test");
        when(accountJdbcDao.getStripeAccountIdByUserId(2)).thenReturn("acct_test");

        Session session = mock(Session.class);
        when(session.getId()).thenReturn("sess_test");

        mockStatic(Session.class).when(() -> Session.create(any(SessionCreateParams.class))).thenReturn(session);

        Map<String, String> result = stripeService.generateStripeCheckoutSession(1, request);

        assertThat(result.get("sessionId")).isEqualTo("sess_test");
        verify(articleJdbcDao).updateStatusById(1, ArticleStatus.RESERVED);
    }

    @Test
    void generateStripeCheckoutSession_whenArticleSold_shouldThrowException() {
        Article article = new Article(1, "Book", "Desc", 10.0, LocalDateTime.now(),ArticleStatus.SOLD, ArticleCategory.LectureScriptCopies ,2);
        PaymentRequestDto request = new PaymentRequestDto(1, 2, "http://fail", "http://success", 9.99);

        when(articleJdbcDao.getById(1)).thenReturn(article);

        assertThatThrownBy(() -> stripeService.generateStripeCheckoutSession(1, request))
            .isInstanceOf(ArticleUnavailibleException.class)
            .hasMessageContaining("The article has already been sold.");
    }

    @Test
    void setArticleSoldByArticleIdForUser_shouldUpdateStatusAndCreatePayment() {
        PaymentCreateDto dto = new PaymentCreateDto(1, 1, 1.0, "card", "completed", LocalDateTime.now());

        stripeService.setArticleSoldByArticleIdForUser(dto);

        verify(articleJdbcDao).updateStatusById(1, ArticleStatus.SOLD);
        verify(paymentJdbcDao).create(dto);
    }

    @Test
    void getStripeAccountIdById_shouldReturnId() {
        when(accountJdbcDao.getStripeAccountIdByUserId(1)).thenReturn("acct_123");

        String result = stripeService.getStripeAccountIdById(1);

        assertThat(result).isEqualTo("acct_123");
    }

    @Test
    void stripeAccountOnboardingComplete_whenIncomplete_shouldReturnFalse() throws Exception {
        Account account = mock(Account.class);
        Account.Requirements requirements = mock(Account.Requirements.class);

        when(accountJdbcDao.getStripeAccountIdByUserId(1)).thenReturn("acct_test");
        when(account.getChargesEnabled()).thenReturn(false);
        when(account.getDetailsSubmitted()).thenReturn(false);
        when(account.getRequirements()).thenReturn(requirements);
        when(requirements.getCurrentlyDue()).thenReturn(List.of("external_account"));

        try (MockedStatic<Account> accountStaticMock = mockStatic(Account.class)) {
            accountStaticMock.when(() -> Account.retrieve("acct_test")).thenReturn(account);

            boolean result = stripeService.stripeAccountOnboardingComplete(1);
            assertThat(result).isFalse();
        }
    }

    @Test
    void setArticleSoldByArticleIdForUser_whenPaymentCreationFails_shouldStillUpdateStatus() {
        PaymentCreateDto dto = new PaymentCreateDto(1, 1, 1.0, "card", "completed", LocalDateTime.now());

        doThrow(new RuntimeException("DB Error")).when(paymentJdbcDao).create(dto);

        assertThatThrownBy(() -> stripeService.setArticleSoldByArticleIdForUser(dto))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("DB Error");

        verify(articleJdbcDao).updateStatusById(1, ArticleStatus.SOLD);
        verify(paymentJdbcDao).create(dto);
    }

    @Test
    void getStripeAccountIdById_whenNotFound_shouldReturnNull() {
        when(accountJdbcDao.getStripeAccountIdByUserId(1)).thenReturn(null);

        String result = stripeService.getStripeAccountIdById(1);

        assertThat(result).isNull();
    }

    @Test
    void generateStripeCheckoutSession_whenCustomerOrAccountMissing_shouldThrowException() {
        Article article = new Article(1, "Book", "Desc", 10.0, LocalDateTime.now(), ArticleStatus.AVAILABLE, ArticleCategory.LectureScriptCopies, 2);
        PaymentRequestDto request = new PaymentRequestDto(1, 2, "http://fail", "http://success", 9.99);

        when(articleJdbcDao.getById(1)).thenReturn(article);
        when(accountJdbcDao.getStripeCustomerIdByUserId(1)).thenReturn(null);
        when(accountJdbcDao.getStripeAccountIdByUserId(2)).thenReturn(null);

        assertThatThrownBy(() -> stripeService.generateStripeCheckoutSession(1, request))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Stripe customer or account ID missing");
    }

    @Test
    void createStripeCustomer_whenValid_shouldCreateCustomerAndUpdateDatabase() throws Exception {
        String email = "test@example.com";
        int userId = 1;

        Customer customerMock = mock(Customer.class);
        when(customerMock.getId()).thenReturn("cus_123");

        try (MockedStatic<Customer> customerStaticMock = mockStatic(Customer.class)) {
            customerStaticMock
                .when(() -> Customer.create(any(CustomerCreateParams.class)))
                .thenReturn(customerMock);

            stripeService.createStripeCustomer(userId, email);

            verify(accountJdbcDao).updateStripeCustomerIdByUserId(userId, "cus_123");
        }
    }

    @Test
    void generateStripeSetupLink_whenNoAccountExists_shouldCreateAccountAndReturnLink() throws Exception {
        int userId = 1;
        StripeAccountCreateDto dto = new StripeAccountCreateDto("US", "http://refresh", "http://return");

        // No Stripe account ID found initially
        when(accountJdbcDao.getStripeAccountIdByUserId(userId)).thenReturn(null).thenReturn("acct_test");

        Account mockedAccount = mock(Account.class);
        when(mockedAccount.getId()).thenReturn("acct_test");

        AccountLink mockedAccountLink = mock(AccountLink.class);
        when(mockedAccountLink.getUrl()).thenReturn("https://setup-link");

        try (MockedStatic<Account> accountStaticMock = mockStatic(Account.class);
             MockedStatic<AccountLink> accountLinkStaticMock = mockStatic(AccountLink.class)) {

            accountStaticMock.when(() -> Account.create(any(AccountCreateParams.class))).thenReturn(mockedAccount);
            accountLinkStaticMock.when(() -> AccountLink.create(any(AccountLinkCreateParams.class))).thenReturn(mockedAccountLink);
            StripeLinkResponseDto response = stripeService.generateStripeSetupLink(userId, dto);

            assertThat(response.url()).isEqualTo("https://setup-link");
            verify(accountJdbcDao).updateStripeAccountIdByUserId(userId, "acct_test");
            verify(accountJdbcDao, times(2)).getStripeAccountIdByUserId(userId); // once before create, once after create
        }
    }
    @Test
    void generateStripeSetupLink_whenAccountExists_shouldNotCreateAccountButReturnLink() throws Exception {
        int userId = 1;
        StripeAccountCreateDto dto = new StripeAccountCreateDto("US", "http://refresh", "http://return");

        when(accountJdbcDao.getStripeAccountIdByUserId(userId)).thenReturn("acct_existing");

        AccountLink mockedAccountLink = mock(AccountLink.class);
        when(mockedAccountLink.getUrl()).thenReturn("https://existing-setup-link");

        try (MockedStatic<Account> accountStaticMock = mockStatic(Account.class);
             MockedStatic<AccountLink> accountLinkStaticMock = mockStatic(AccountLink.class)) {

            accountLinkStaticMock.when(() -> AccountLink.create(any(AccountLinkCreateParams.class))).thenReturn(mockedAccountLink);
            StripeLinkResponseDto response = stripeService.generateStripeSetupLink(userId, dto);

            assertThat(response.url()).isEqualTo("https://existing-setup-link");
            verify(accountJdbcDao, never()).updateStripeAccountIdByUserId(anyInt(), anyString());
            verify(accountJdbcDao, times(2)).getStripeAccountIdByUserId(userId);  // <-- change here
        }
    }

    @Test
    void generateStripeSetupLink_whenApiExceptionThrown_shouldThrowCustomStripeException() throws Exception {
        int userId = 1;
        StripeAccountCreateDto dto = new StripeAccountCreateDto("US", "http://refresh", "http://return");

        when(accountJdbcDao.getStripeAccountIdByUserId(userId)).thenReturn(null);

        try (MockedStatic<Account> accountStaticMock = mockStatic(Account.class)) {
            accountStaticMock.when(() -> Account.create(any(AccountCreateParams.class)))
                .thenThrow(new ApiException(
                    "API error occurred",
                    "req_456",
                    "api_error_code",
                    500,
                    null
                ));

            assertThatThrownBy(() -> stripeService.generateStripeSetupLink(userId, dto))
                .isInstanceOf(CustomStripeException.class)
                .hasMessageContaining("API error occurred");
        }
    }
}

