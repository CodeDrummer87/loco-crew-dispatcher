package x.team.loco_crew_dispatcher.dto;

public record EmployeeDto(

        Long id,
        String fullName,
        Integer personnelNumber,
        String positionTitle,
        String positionAbbreviate,
        String statusTitle,
        Integer columnNumber
) { }
