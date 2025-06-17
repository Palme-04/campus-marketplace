package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


public record ApplicationUserDetailDto(
        int id,
        String username,
        String email,
        String role,
        UserStatus status,
        String imagePath,
        String zipCode,
        String city,
        String firstName,
        String lastName,
        String description
) {

    public ApplicationUserDetailDto() {
        this(0, null, null, null, null, null, null, null, null, null, null);
    }

    public int getId() {
        return id;
    }


    public String getEmail() {
        return email;
    }
}

