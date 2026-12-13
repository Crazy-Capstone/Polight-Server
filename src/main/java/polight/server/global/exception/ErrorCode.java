package polight.server.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 서비스에서 발생하는 모든 예외 상황을 한 곳에서 정의한다.
 *
 * <p>도메인별로 예외 클래스를 따로 두지 않고 {@link BaseException} 하나에 이 enum을 담아 구분한다. 응답의 code 필드로는 enum 이름을 그대로
 * 내보내므로, 클라이언트는 한국어 메시지를 파싱하지 않고 code로 분기할 수 있다.
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

  // 공통
  INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
  RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 경로나 리소스를 찾을 수 없습니다."),
  INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다."),

  // 인증 / 인가
  AUTHENTICATION_REQUIRED(HttpStatus.UNAUTHORIZED, "인증이 필요합니다."),
  ACCESS_DENIED(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
  KAKAO_TOKEN_REQUEST_FAILED(HttpStatus.UNAUTHORIZED, "카카오 토큰 발급에 실패했습니다."),
  KAKAO_USER_INFO_REQUEST_FAILED(HttpStatus.UNAUTHORIZED, "카카오 사용자 정보 조회에 실패했습니다."),
  KAKAO_USER_ID_NOT_FOUND(HttpStatus.UNAUTHORIZED, "카카오 사용자 식별자(providerId)가 없습니다."),
  APPLE_IDENTITY_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "Apple 인증 정보가 유효하지 않습니다."),
  APPLE_AUTHORIZATION_CODE_INVALID(HttpStatus.UNAUTHORIZED, "Apple 인증 코드가 유효하지 않거나 이미 사용되었습니다."),
  APPLE_TOKEN_EXCHANGE_FAILED(HttpStatus.BAD_GATEWAY, "Apple 인증 응답을 확인하지 못했습니다."),
  APPLE_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "Apple 인증 서버에 일시적으로 연결할 수 없습니다."),
  APPLE_CONFIGURATION_ERROR(HttpStatus.SERVICE_UNAVAILABLE, "Apple 인증 설정을 확인할 수 없습니다."),
  APPLE_TOKEN_REVOCATION_FAILED(HttpStatus.BAD_GATEWAY, "Apple 인증 연결을 해제하지 못했습니다."),
  INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "리프레시 토큰이 유효하지 않거나 만료되었습니다. 다시 로그인해 주세요."),

  // 사용자
  USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."),
  CONSENT_NOT_FOUND(HttpStatus.NOT_FOUND, "동의 내역이 없습니다. 최초 동의를 저장해 주세요."),
  CONSENT_ALREADY_EXISTS(HttpStatus.CONFLICT, "동의 내역이 이미 존재합니다. 수정 API를 사용해 주세요."),

  // 여행
  TRIP_NOT_FOUND(HttpStatus.NOT_FOUND, "여행을 찾을 수 없습니다."),
  INVALID_TRIP_PERIOD(HttpStatus.BAD_REQUEST, "여행 종료일은 시작일보다 빠를 수 없습니다."),

  // 보험 문서
  POLICY_DOCUMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "보험 문서를 찾을 수 없습니다."),
  EMPTY_POLICY_DOCUMENT_FILE(HttpStatus.BAD_REQUEST, "업로드할 파일은 비어 있을 수 없습니다."),
  POLICY_DOCUMENT_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE, "업로드할 수 있는 파일 크기를 초과했습니다."),
  POLICY_DOCUMENT_STORAGE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "파일을 저장하지 못했습니다."),
  POLICY_DOCUMENT_URL_GENERATION_FAILED(
      HttpStatus.INTERNAL_SERVER_ERROR, "파일 다운로드 URL을 생성하지 못했습니다."),

  // 분석
  ANALYSIS_RESULT_NOT_FOUND(HttpStatus.NOT_FOUND, "분석 결과를 찾을 수 없습니다."),
  AI_ANALYSIS_REQUEST_FAILED(HttpStatus.BAD_GATEWAY, "AI 서버에 분석을 요청하지 못했습니다."),
  ANALYSIS_RETRY_NOT_SUPPORTED(
      HttpStatus.CONFLICT, "이 문서는 분석을 다시 시작할 수 없습니다. 문서를 새로 올려 주세요."),

  // 챗봇
  CHAT_SESSION_NOT_FOUND(HttpStatus.NOT_FOUND, "대화 세션을 찾을 수 없습니다."),
  CHAT_TRIP_ALREADY_REGISTERED(HttpStatus.CONFLICT, "등록된 여행이 있습니다. 여행 목록을 갱신하고 기존 챗봇을 이용해 주세요."),
  AI_CHAT_REQUEST_FAILED(HttpStatus.BAD_GATEWAY, "AI 서버에서 답변을 받지 못했습니다."),

  /**
   * 약관 매칭을 물어보지 못했다. "맞는 약관이 없다"와 다르다 -- 그쪽은 오류가 아니라 정상 갈래라 이 코드를 쓰지 않는다.
   *
   * <p>사용자 요청에 직접 실려 나가지는 않는다. 증권 분석 콜백이 커밋된 뒤 배경에서 일어나는 일이라 호출부가 삼키고 로그만 남긴다.
   */
  AI_TERMS_MATCH_REQUEST_FAILED(HttpStatus.BAD_GATEWAY, "AI 서버에서 약관 매칭 결과를 받지 못했습니다.");

  private final HttpStatus status;
  private final String message;
}
