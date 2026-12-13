package polight.server.global.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import polight.server.domain.user.repository.UserRepository;
import polight.server.global.security.JwtTokenProvider;
import polight.server.global.security.RestAccessDeniedHandler;
import polight.server.global.security.RestAuthenticationEntryPoint;
import polight.server.global.security.SecurityConfig;

@WebMvcTest(controllers = GlobalExceptionHandlerTest.TestController.class, properties = {
    "spring.config.import=",
    "internal.api-key=test-internal-key",
    "cors.allowed-origins=http://localhost",
    "logging.level.org.springframework.web.servlet.DispatcherServlet=INFO"
})
@Import({GlobalExceptionHandlerTest.TestController.class, SecurityConfig.class,
    RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
@ExtendWith(OutputCaptureExtension.class)
class GlobalExceptionHandlerTest {

  @Autowired private MockMvc mvc;
  @MockitoBean private JwtTokenProvider jwtTokenProvider;
  @MockitoBean private UserRepository userRepository;

  @ParameterizedTest
  @ValueSource(strings = {"/", "/favicon.ico", "/swagger-ui/missing.css", "/api/test/missing"})
  @DisplayName("Missing resources return a common 404 response without an error stack trace")
  void missingResourcesReturn404WithoutErrorLog(String path, CapturedOutput output) throws Exception {
    mvc.perform(get(path).with(authentication(authenticatedUser())))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"))
        .andExpect(jsonPath("$.message").value(ErrorCode.RESOURCE_NOT_FOUND.getMessage()))
        .andExpect(result -> assertThat(result.getResolvedException())
            .isInstanceOf(NoResourceFoundException.class));

    assertThat(output.getAll()).doesNotContain("ERROR", "NoResourceFoundException");
  }

  @Test
  @DisplayName("The public root returns 404 without requiring authentication")
  void publicRootReturns404(CapturedOutput output) throws Exception {
    mvc.perform(get("/"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));

    assertThat(output.getAll()).doesNotContain("ERROR", "NoResourceFoundException");
  }

  @Test
  @DisplayName("Missing protected paths still require authentication")
  void protectedPathsStillRequireAuthentication() throws Exception {
    mvc.perform(get("/api/test/missing"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));
  }

  @Test
  @DisplayName("Valid endpoints remain available after a missing resource request")
  void validEndpointsRemainAvailable() throws Exception {
    mvc.perform(get("/")).andExpect(status().isNotFound());
    mvc.perform(get("/api/test/success").with(authentication(authenticatedUser())))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("ok"));
  }

  @Test
  @DisplayName("Domain-specific not found errors retain their original error codes")
  void preservesBusinessNotFound(CapturedOutput output) throws Exception {
    mvc.perform(get("/api/test/business-not-found").with(authentication(authenticatedUser())))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("TRIP_NOT_FOUND"));

    assertThat(output.getAll()).doesNotContain("ERROR");
  }

  @Test
  @DisplayName("Unexpected failures still return 500 and log an error")
  void unexpectedFailuresStillReturn500(CapturedOutput output) throws Exception {
    mvc.perform(get("/api/test/failure").with(authentication(authenticatedUser())))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"));

    assertThat(output.getAll()).contains("ERROR", "IllegalStateException: test failure");
  }

  @Test
  @DisplayName("Missing controller mappings use the same quiet 404 response")
  void missingHandlersReturn404WithoutErrorLog(CapturedOutput output) throws Exception {
    mvc.perform(get("/api/test/no-handler").with(authentication(authenticatedUser())))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"))
        .andExpect(result -> assertThat(result.getResolvedException())
            .isInstanceOf(NoHandlerFoundException.class));

    assertThat(output.getAll()).doesNotContain("ERROR");
  }

  private UsernamePasswordAuthenticationToken authenticatedUser() {
    return new UsernamePasswordAuthenticationToken(UUID.randomUUID(), null, List.of());
  }

  @TestComponent
  @RestController
  static class TestController {

    @GetMapping("/api/test/success")
    Map<String, String> success() {
      return Map.of("status", "ok");
    }

    @GetMapping("/api/test/business-not-found")
    void businessNotFound() {
      throw new BaseException(ErrorCode.TRIP_NOT_FOUND);
    }

    @GetMapping("/api/test/no-handler")
    void noHandler() throws NoHandlerFoundException {
      throw new NoHandlerFoundException("GET", "/missing", HttpHeaders.EMPTY);
    }

    @GetMapping("/api/test/failure")
    void failure() {
      throw new IllegalStateException("test failure");
    }
  }
}
