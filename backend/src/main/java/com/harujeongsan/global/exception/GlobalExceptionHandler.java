package com.harujeongsan.global.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** 모든 컨트롤러에서 터진 예외를 여기서 { message } 응답으로 바꾼다 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 서비스가 일부러 던진 업무 예외 */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> business(BusinessException e) {
        return ResponseEntity.status(e.getStatus()).body(new ErrorResponse(e.getMessage()));
    }

    /** @Valid 검증 실패 — 첫 번째 메시지만 보여준다 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> invalid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().getFirst().getDefaultMessage();
        return ResponseEntity.badRequest().body(new ErrorResponse(message));
    }

    /** 형식이 틀린 입력 — ?fromYear=abc 같은 주소 값, 깨진 JSON 본문. 사용자 실수라 500 이 아니라 400 */
    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorResponse> badFormat(Exception e) {
        return ResponseEntity.badRequest().body(new ErrorResponse("입력 형식을 확인하세요"));
    }

    /**
     * UNIQUE 제약 위반 — 서비스에서 "이미 있나" 를 먼저 검사하지만,
     * 두 요청이 거의 동시에 오면 둘 다 검사를 통과할 수 있다. 마지막 방어선은 DB 제약이다.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> conflict(DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse("이미 처리됐거나 중복된 요청입니다"));
    }

    /** 예상 못 한 오류 — 자세한 내용은 로그에만, 화면엔 뭉뚱그려서 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> unknown(Exception e) {
        // 스프링 MVC 표준 예외(없는 주소 404, 안 되는 메서드 405, 빠진 파라미터 400 ...)는 상태 코드를 그대로.
        // ※ 스프링의 ErrorResponse 는 예외 클래스가 아니라 "인터페이스" 라 @ExceptionHandler 에 못 넣는다 → instanceof
        if (e instanceof org.springframework.web.ErrorResponse spring) {
            int status = spring.getStatusCode().value();
            return ResponseEntity.status(status).body(new ErrorResponse("요청을 처리할 수 없습니다 (" + status + ")"));
        }
        log.error("처리 못 한 예외", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("서버 오류가 발생했습니다"));
    }
}
