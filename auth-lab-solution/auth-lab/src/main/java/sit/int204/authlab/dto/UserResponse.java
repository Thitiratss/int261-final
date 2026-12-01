package sit.int204.authlab.dto;

import sit.int204.authlab.entity.User;

// No password field -> the hash never leaves the server
public record UserResponse(Long id, String username, String email, String roles) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getEmail(), u.getRoles());
    }
}
