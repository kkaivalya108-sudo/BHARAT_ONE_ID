package in.bharatoneid.security;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class OneIdUserDetailsService implements UserDetailsService {
    private final JdbcTemplate jdbc;

    public OneIdUserDetailsService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public UserDetails loadUserByUsername(String oneIdNumber) throws UsernameNotFoundException {
        if (oneIdNumber == null || !oneIdNumber.matches("(?i)BOI-[A-F0-9]{32}")) {
            throw new UsernameNotFoundException("Account not found");
        }
        try {
            return jdbc.queryForObject("""
                    SELECT person_id, oneid_number, password_hash, role
                    FROM oneid_user_credentials
                    WHERE oneid_number = ?
                    """, (result, row) -> new OneIdPrincipal(result.getObject("person_id", java.util.UUID.class),
                    result.getString("oneid_number"), result.getString("password_hash"), result.getString("role")),
                    oneIdNumber.toUpperCase());
        } catch (org.springframework.dao.EmptyResultDataAccessException missing) {
            throw new UsernameNotFoundException("Account not found");
        }
    }
}