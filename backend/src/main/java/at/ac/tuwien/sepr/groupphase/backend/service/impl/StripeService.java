package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.config.StripeConfig;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StripeAccountCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StripeLinkResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.exception.ArticleUnavailibleException;
import at.ac.tuwien.sepr.groupphase.backend.exception.CustomStripeException;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.ArticleJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Account;
import com.stripe.model.AccountLink;
import com.stripe.model.Customer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.param.AccountCreateParams;
import com.stripe.param.AccountLinkCreateParams;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.Map;


@Service
public class StripeService {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private AccountJdbcDao accountJdbcDao;
    private ArticleJdbcDao articleJdbcDao;
    private PaymentJdbcDao paymentJdbcDao;

    public StripeService(AccountJdbcDao accountJdbcDao, ArticleJdbcDao articleJdbcDao, PaymentJdbcDao paymentJdbcDao) {
        this.accountJdbcDao = accountJdbcDao;
        this.articleJdbcDao = articleJdbcDao;
        this.paymentJdbcDao = paymentJdbcDao;
    }

    public PaymentIntent createPaymentIntent(Map<String, Object> params) {
        try {
            return PaymentIntent.create(params);
        } catch (StripeException e) {
            throw new CustomStripeException(e);
        }

    }

    @Async
    public void createStripeCustomer(int id, String email) {
        CustomerCreateParams params = CustomerCreateParams.builder()
                .setEmail(email)
                .build();
        try {
            Customer customer = Customer.create(params);
            accountJdbcDao.updateStripeCustomerIdByUserId(id, customer.getId());
        } catch (StripeException e) {
            throw new CustomStripeException(e);
        }

    }

    public String getStripeAccountIdById(int id) {
        return accountJdbcDao.getStripeAccountIdByUserId(id);
    }

    public StripeLinkResponseDto generateStripeSetupLink(int id, StripeAccountCreateDto dto) {
        try {
            if (accountJdbcDao.getStripeAccountIdByUserId(id) == null) {
                AccountCreateParams accountParams = AccountCreateParams.builder()
                    .setType(AccountCreateParams.Type.EXPRESS)
                    .setCountry(dto.countryCode())
                    .setBusinessType(AccountCreateParams.BusinessType.INDIVIDUAL)
                    .setBusinessProfile(
                        AccountCreateParams.BusinessProfile.builder()
                            .setProductDescription("Second-hand educational materials")
                            .setUrl("https://github.com/") // TODO: change this to the tu bazar url
                            .setMcc("5815") // Optional but helps reduce questions
                            .build()
                    )
                    .setCapabilities(
                        AccountCreateParams.Capabilities.builder()
                            .setCardPayments(
                                AccountCreateParams.Capabilities.CardPayments.builder()
                                    .setRequested(true)
                                    .build()
                            )
                            .setTransfers(
                                AccountCreateParams.Capabilities.Transfers.builder()
                                    .setRequested(true)
                                    .build()
                            )
                            .build()
                    )
                    .build();


                Account account = Account.create(accountParams);
                accountJdbcDao.updateStripeAccountIdByUserId(id, account.getId());
            }

            String accountId = accountJdbcDao.getStripeAccountIdByUserId(id);


            // 2. Generate an account setup link (onboarding URL)
            AccountLinkCreateParams linkParams = AccountLinkCreateParams.builder()
                .setAccount(accountId)
                .setRefreshUrl(dto.refreshUrl())
                .setReturnUrl(dto.returnUrl())
                .setType(AccountLinkCreateParams.Type.ACCOUNT_ONBOARDING)
                .build();

            AccountLink accountLink = AccountLink.create(linkParams);

            // 3. Return the setup link in a DTO
            return new StripeLinkResponseDto(accountLink.getUrl());

        } catch (StripeException e) {
            throw new CustomStripeException(e);
        }
    }

    public Map<String, String> generateStripeCheckoutSession(int buyerId, PaymentRequestDto paymentRequest) throws ArticleUnavailibleException {
        Article article = articleJdbcDao.getById(paymentRequest.productId());
        if (!article.status().equals(ArticleStatus.AVAILABLE)) {
            String message = "We are sorry. ";
            if (article.status().equals(ArticleStatus.RESERVED)) {
                message += "The article is already reserved for another person";
            }
            if (article.status().equals(ArticleStatus.SOLD)) {
                message += "The article has already been sold.";
            }
            throw new ArticleUnavailibleException(message);
        }
        // reserve article for the current user
        // implement logic so the reserved status is mapped to user ids
        // articleJdbcDao.updateStatusById(article.id(), ArticleStatus.RESERVED);

        String buyerStripeCustomerId = accountJdbcDao.getStripeCustomerIdByUserId(buyerId);
        String sellerStripeAccountId = accountJdbcDao.getStripeAccountIdByUserId(paymentRequest.sellerId());
        Article product = articleJdbcDao.getById(paymentRequest.productId());
        // price is now the price that is saved in the databease, maybe include oprion to update price from frontend
        // e.g different negotiated prices per chat

        SessionCreateParams params = SessionCreateParams.builder()
            .setMode(SessionCreateParams.Mode.PAYMENT)
            .setCustomer(buyerStripeCustomerId)
            .setSuccessUrl(paymentRequest.successUrl())
            .setCancelUrl(paymentRequest.failureUrl())
            .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
            .addLineItem(
                SessionCreateParams.LineItem.builder()
                    .setPriceData(
                        SessionCreateParams.LineItem.PriceData.builder()
                            .setCurrency("eur")
                            .setUnitAmount((long) (product.price() * 100)) // convert to cents and truncate remaining decimals
                            .setProductData(
                                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                    .setName(product.title())
                                    .build()
                            )
                            .build()
                    )
                    .setQuantity(1L)
                    .build()
            )
            .setPaymentIntentData(
                SessionCreateParams.PaymentIntentData.builder()
                    .setTransferData(
                        SessionCreateParams.PaymentIntentData.TransferData.builder()
                            .setDestination(sellerStripeAccountId) // Connect account ID
                            .build()
                    )
                    .putMetadata("articleId", String.valueOf(paymentRequest.productId()))
                    .putMetadata("userId", String.valueOf(buyerId))
                    .build()
            )
            .build();
        try {
            Session session = Session.create(params);
            return Map.of("sessionId", session.getId());
        } catch (StripeException e) {
            throw new CustomStripeException(e);
        }


    }

    public Boolean stripeAccountOnboardingComplete(int userId) {
        String accountId = accountJdbcDao.getStripeAccountIdByUserId(userId);
        if (accountId != null) {
            try {
                Account account = Account.retrieve(accountId);

                boolean chargesEnabled = account.getChargesEnabled();
                boolean detailsSubmitted = account.getDetailsSubmitted();
                List<String> currentlyDue = account.getRequirements().getCurrentlyDue();

                return chargesEnabled && detailsSubmitted && currentlyDue.isEmpty();
            } catch (StripeException e) {
                throw new CustomStripeException(e);
            }
        } else {
            return false;
        }
    }

    public void setArticleSoldByArticleIdForUser(PaymentCreateDto dto) {
        this.articleJdbcDao.updateStatusById(dto.articleId(), ArticleStatus.SOLD);
        int id = this.paymentJdbcDao.create(dto);
    }
}
