package x.team.loco_crew_dispatcher.dto;

import java.time.LocalDate;

public record UserDto(
        Long id,
        String fullName,
        Integer personnelNumber,
        LocalDate dateOfEmployment,
        String positionTitle
) {}
