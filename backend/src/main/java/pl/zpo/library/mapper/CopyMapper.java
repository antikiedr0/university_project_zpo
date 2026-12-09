package pl.zpo.library.mapper;

import org.springframework.stereotype.Component;
import pl.zpo.library.model.Copy;
import pl.zpo.library.dto.CopyResponse;

@Component
public class CopyMapper implements Mapper<Copy, CopyResponse> {

    @Override
    public CopyResponse toResponse(Copy copy) {
        return new CopyResponse(copy.getId(), copy.getItem().getId(), copy.getInventoryNumber(),
                copy.getStatus(), copy.getShelfLocation(), copy.getAcquiredAt());
    }
}
