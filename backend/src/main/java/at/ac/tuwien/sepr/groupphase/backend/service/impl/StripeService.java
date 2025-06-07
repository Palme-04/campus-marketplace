package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.config.StripeConfig;
import at.ac.tuwien.sepr.groupphase.backend.exception.CustomStripeException;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.PaymentIntent;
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
}
