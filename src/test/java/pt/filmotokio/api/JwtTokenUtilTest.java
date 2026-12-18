package pt.filmotokio.api;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;
import pt.filmotokio.api.security.JwtTokenUtil;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenUtilTest {

    private static final String SECRET =
            "dGVzdC1zZWNyZXQtZm9yLWZpbG1vdG9raW8tdW5pdC10ZXN0cy1vbmx5LW5vdC1mb3ItcHJvZHVjdGlvbi11c2UtMTIzNDU2Nzg5MA==";

    private JwtTokenUtil jwtTokenUtil;
    private final UserDetails ana = User.withUsername("ana").password("x").roles("USER").build();

    @BeforeEach
    void setUp() {
        jwtTokenUtil = new JwtTokenUtil();
        ReflectionTestUtils.setField(jwtTokenUtil, "secret", SECRET);
        ReflectionTestUtils.setField(jwtTokenUtil, "validity", 60_000L);
    }

    @Test
    void tokenCarriesTheUsername() {
        String token = jwtTokenUtil.generateToken(ana);

        assertThat(jwtTokenUtil.getUsernameFromToken(token)).isEqualTo("ana");
        assertThat(jwtTokenUtil.validateToken(token, ana)).isTrue();
    }

    @Test
    void tokenIsNotValidForAnotherUser() {
        String token = jwtTokenUtil.generateToken(ana);
        UserDetails rui = User.withUsername("rui").password("x").roles("USER").build();

        assertThat(jwtTokenUtil.validateToken(token, rui)).isFalse();
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        JwtTokenUtil otherIssuer = new JwtTokenUtil();
        ReflectionTestUtils.setField(otherIssuer, "secret", "b3RoZXItc2VjcmV0LWtleS11c2VkLWJ5LWFuLWF0dGFja2VyLWluLXRoaXMtdGVzdC1vbmx5LTk4NzY1NDMyMQ==");
        ReflectionTestUtils.setField(otherIssuer, "validity", 60_000L);
        String forged = otherIssuer.generateToken(ana);

        assertThatThrownBy(() -> jwtTokenUtil.getUsernameFromToken(forged))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void expiredTokenIsRejected() {
        ReflectionTestUtils.setField(jwtTokenUtil, "validity", -1_000L);
        String token = jwtTokenUtil.generateToken(ana);

        assertThatThrownBy(() -> jwtTokenUtil.getUsernameFromToken(token))
                .isInstanceOf(JwtException.class);
    }
}
