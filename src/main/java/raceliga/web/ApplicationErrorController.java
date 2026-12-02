package raceliga.web;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Map;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import raceliga.dto.ApiErrorResponse;

@Controller
public class ApplicationErrorController implements ErrorController {
    @RequestMapping("/error")
    public Object error(HttpServletRequest request) {
        Object original = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        String path = original instanceof String value ? value : "/error";
        Object value = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int status = value instanceof Integer number ? number : 500;
        HttpStatus resolved = HttpStatus.resolve(status);
        String reason = resolved == null ? "HTTP error" : resolved.getReasonPhrase();
        if (path.startsWith("/api/")) {
            return ResponseEntity.status(status).body(new ApiErrorResponse(Instant.now(), status,
                    reason, "REQUEST_ERROR", "Запрос не выполнен", path, Map.of()));
        }
        ModelAndView view = new ModelAndView("error/request-error");
        view.setStatus(resolved == null ? HttpStatus.INTERNAL_SERVER_ERROR : resolved);
        view.addObject("status", status);
        return view;
    }
}
