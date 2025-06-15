package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;

import java.util.List;

public interface AccountJdbcDao {

    ApplicationUser findByEmail(String email);

    ApplicationUserDetailDto findByUsername(String username);

    ApplicationUser findById(int id);

    ApplicationUserDetailDto getById(int id);

    ApplicationUserDetailDto getByEmail(String email);

    int create(ApplicationUserCreateDto user);

    ApplicationUser updateById(int id, ApplicationUserUpdateDto user);

    void removeImagePath(int userId);

    List<ApplicationUser> getAll();

    void deleteById(int id);

    void updateStripeCustomerIdByUserId(int id, String stripeCustomerId);

    String getStripeCustomerIdByUserId(int id);

    void updateStripeAccountIdByUserId(int id, String stripeAccountId);

    String getStripeAccountIdByUserId(int id);

    int resetPassword(int userId, String newPassword);

    void updateStatus(int userId, UserStatus status);

    int countActiveAdmins();

    void updateRole(int userId, String role);
}
