package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record DeleteAccountRequestDto(String password) {
    public String getPassword() {
        return password;
    }
}

