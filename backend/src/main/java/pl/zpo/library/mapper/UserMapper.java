package pl.zpo.library.mapper;

import org.springframework.stereotype.Component;
import pl.zpo.library.dto.UserResponse;
import pl.zpo.library.model.Administrator;
import pl.zpo.library.model.Librarian;
import pl.zpo.library.model.Reader;
import pl.zpo.library.model.User;

@Component
public class UserMapper implements Mapper<User, UserResponse> {

    @Override
    public UserResponse toResponse(User user) {
        String cardNumber = user instanceof Reader reader ? reader.getCardNumber() : null;
        String employeeId = switch (user) {
            case Librarian librarian -> librarian.getEmployeeId();
            case Administrator admin -> admin.getEmployeeId();
            default -> null;
        };
        return new UserResponse(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(),
                user.getRole(), cardNumber, employeeId);
    }
}
