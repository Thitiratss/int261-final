package sit.int204.authlab.dto;

// NOTE: a client MAY send "roles" here. The server must IGNORE it (never trust client-declared roles).
public record RegisterRequest(String username, String password, String email, String roles) { }
