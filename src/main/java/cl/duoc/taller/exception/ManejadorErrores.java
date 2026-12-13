package cl.duoc.taller.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.support.RequestContextUtils;

@ControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String archivoDemasiadoGrande(HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put("error", "El archivo supera el tamaño máximo permitido");
        String origen = request.getHeader("Referer");
        return "redirect:" + (origen != null && origen.startsWith(request.getScheme() + "://" + request.getServerName()) ? origen : "/ordenes");
    }
}
