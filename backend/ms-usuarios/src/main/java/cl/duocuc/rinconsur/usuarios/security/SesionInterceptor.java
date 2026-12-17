package cl.duocuc.rinconsur.usuarios.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Valida el token antes de llegar al controller y deja la Sesion disponible en el request. */
@Component
public class SesionInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;

    public SesionInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute("sesion", tokenService.validar(request.getHeader("Authorization")));
        return true;
    }
}
