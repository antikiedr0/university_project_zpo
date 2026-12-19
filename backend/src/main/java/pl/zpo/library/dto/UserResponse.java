package pl.zpo.library.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import pl.zpo.library.model.Role;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        Role role,
        String cardNumber,
        String employeeId
) {
}
