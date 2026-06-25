package re.dgnl.hackthon_it212.src.refactoring.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiErrorResponse {

    private boolean success = false;
    private int status;
    private String error;
    private String errorCode;
    private String message;
    private Instant timestamp = Instant.now();
}
