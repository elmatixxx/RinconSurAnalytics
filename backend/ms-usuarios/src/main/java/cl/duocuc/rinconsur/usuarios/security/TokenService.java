package cl.duocuc.rinconsur.usuarios.security;

import cl.duocuc.rinconsur.usuarios.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;

/**
 * Token con formato "datos.firma". ms-usuarios lo emite en el login y ambos microservicios
 * lo validan con el mismo TOKEN_SECRET, así ms-accesos no necesita consultar a ms-usuarios.
 */
@Component
public class TokenService {

    private static final long DURACION_MS = Duration.ofHours(12).toMillis(); // un turno completo

    private final byte[] secreto;

    public TokenService(@Value("${app.token.secret}") String secreto) {
        if (secreto.length() < 16) {
            throw new IllegalStateException("TOKEN_SECRET debe tener al menos 16 caracteres");
        }
        this.secreto = secreto.getBytes(StandardCharsets.UTF_8);
    }

    public String emitir(Long usuarioId, Rol rol) {
        long expira = System.currentTimeMillis() + DURACION_MS;
        String datos = codificar((usuarioId + ":" + rol.getId() + ":" + expira).getBytes(StandardCharsets.UTF_8));
        return datos + "." + firmar(datos);
    }

    /** Recibe el valor del header Authorization ("Bearer xxx"). */
    public Sesion validar(String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            throw new UnauthorizedException("Debes iniciar sesión");
        }
        String[] partes = header.substring(7).split("\\.");
        if (partes.length != 2 || !firmaCorrecta(partes[0], partes[1])) {
            throw new UnauthorizedException("Sesión inválida");
        }
        String[] datos = new String(Base64.getUrlDecoder().decode(partes[0]), StandardCharsets.UTF_8).split(":");
        if (Long.parseLong(datos[2]) < System.currentTimeMillis()) {
            throw new UnauthorizedException("Tu sesión expiró, vuelve a iniciar sesión");
        }
        return new Sesion(Long.parseLong(datos[0]), Rol.desdeId(Integer.parseInt(datos[1])));
    }

    private boolean firmaCorrecta(String datos, String firma) {
        return MessageDigest.isEqual(
                firmar(datos).getBytes(StandardCharsets.UTF_8),
                firma.getBytes(StandardCharsets.UTF_8));
    }

    private String firmar(String datos) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secreto, "HmacSHA256"));
            return codificar(mac.doFinal(datos.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo firmar el token", e);
        }
    }

    private String codificar(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
