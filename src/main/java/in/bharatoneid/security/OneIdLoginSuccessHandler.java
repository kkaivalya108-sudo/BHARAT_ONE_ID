package in.bharatoneid.security;

import java.io.IOException;

import in.bharatoneid.audit.application.AuditLogService;
import in.bharatoneid.identity.application.IdentityAccountService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class OneIdLoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {
    private final IdentityAccountService accounts;
    private final AuditLogService auditLog;

    public OneIdLoginSuccessHandler(IdentityAccountService accounts, AuditLogService auditLog) {
        this.accounts = accounts;
        this.auditLog = auditLog;
        setDefaultTargetUrl("/");
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        OneIdPrincipal user = (OneIdPrincipal) authentication.getPrincipal();
        var person = accounts.findOrCreate(user.getIssuer().toString(), user.getSubject());
        auditLog.signInSucceeded(person.getId());
        super.onAuthenticationSuccess(request, response, authentication);
    }
}