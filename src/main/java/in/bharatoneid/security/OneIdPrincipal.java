package in.bharatoneid.security;

import java.net.URI;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.userdetails.UserDetails;

public final class OneIdPrincipal implements UserDetails, CredentialsContainer, java.io.Serializable {
    private static final long serialVersionUID = 1L;
    public static final String IDENTITY_ISSUER = "urn:bharat-oneid:local";

    private final UUID personId;
    private final String oneIdNumber;
    private String passwordHash;
    private final String role;

    public OneIdPrincipal(UUID personId, String oneIdNumber, String passwordHash, String role) {
        this.personId = personId;
        this.oneIdNumber = oneIdNumber;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public UUID getPersonId() {
        return personId;
    }

    public URI getIssuer() {
        return URI.create(IDENTITY_ISSUER);
    }

    public String getSubject() {
        return oneIdNumber;
    }

    public String getOneIdNumber() {
        return oneIdNumber;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public void eraseCredentials() {
        passwordHash = null;
    }

    @Override
    public String getUsername() {
        return oneIdNumber;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}