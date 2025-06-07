package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.config.StripeConfig;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StripeLinkResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.CustomStripeException;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Account;
import com.stripe.model.AccountLink;
import com.stripe.model.Customer;
import com.stripe.model.PaymentIntent;
import com.stripe.param.AccountCreateParams;
import com.stripe.param.AccountLinkCreateParams;
import com.stripe.param.CustomerCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.Map;

@Service
public class StripeService {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private AccountJdbcDao accountJdbcDao;

    public StripeService(AccountJdbcDao accountJdbcDao) {
        this.accountJdbcDao = accountJdbcDao;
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

    public StripeLinkResponseDto generateStripeSetupLink(int id, String selectedCountryCode, String baseUrl) {
        try {
            if (accountJdbcDao.getStripeAccountIdByUserId(id) == null) {
                AccountCreateParams accountParams = AccountCreateParams.builder()
                    .setType(AccountCreateParams.Type.EXPRESS)
                    .setCountry(selectedCountryCode)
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
                .setRefreshUrl(baseUrl + "/api/payments/refreshAccountOnboarding")  // required
                .setReturnUrl(baseUrl + "/articles/new")    // todo: Set this dynamically later to where the user started the onboarding process
                .setType(AccountLinkCreateParams.Type.ACCOUNT_ONBOARDING)
                .build();

            AccountLink accountLink = AccountLink.create(linkParams);

            // 3. Return the setup link in a DTO
            return new StripeLinkResponseDto(accountLink.getUrl());

        } catch (StripeException e) {
            throw new CustomStripeException(e);
        }
    }
}
