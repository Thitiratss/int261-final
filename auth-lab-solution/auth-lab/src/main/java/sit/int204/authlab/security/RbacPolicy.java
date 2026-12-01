package sit.int204.authlab.security;

import java.util.*;

/**
 * RBAC: User -> Role -> Permission.
 * The ONE place where roles are expanded into permissions (single source of truth).
 *
 * Permission matrix (from the slides):
 *   Permission              SALES_REP  FINANCE  ADMIN
 *   product:read               yes       yes     no
 *   customer:read              yes       yes     no
 *   order:read                 yes       no      no
 *   order:cancel               yes       no      no
 *   payment:read               no        yes     no
 *   customer:credit:update     no        yes     no
 *   user:manage                no        no      yes
 *   (GUEST = no permissions)
 */
public final class RbacPolicy {

    private RbacPolicy() { }

    // ===== B1 =====
    static final Map<String, Set<String>> ROLE_PERMISSIONS = Map.of(
            "SALES_REP", Set.of("product:read", "customer:read", "order:read", "order:cancel"),
            "FINANCE",   Set.of("product:read", "customer:read", "payment:read", "customer:credit:update"),
            "ADMIN",     Set.of("user:manage"),
            "GUEST",     Set.of()
    );

    /**
     * "SALES_REP,FINANCE" -> [ROLE_FINANCE, ROLE_SALES_REP, customer:credit:update, customer:read, ...]
     * = ROLE_ + each role, plus the UNION of every role's permissions. Unknown role -> no permissions.
     */
    public static List<String> authoritiesFor(String rolesCsv) {
        Set<String> result = new TreeSet<>();
        if (rolesCsv == null || rolesCsv.isBlank()) return new ArrayList<>(result);
        for (String raw : rolesCsv.split(",")) {
            String role = raw.trim().toUpperCase();
            if (role.isEmpty()) continue;
            result.add("ROLE_" + role);
            result.addAll(ROLE_PERMISSIONS.getOrDefault(role, Set.of()));
        }
        return new ArrayList<>(result);
    }
}
