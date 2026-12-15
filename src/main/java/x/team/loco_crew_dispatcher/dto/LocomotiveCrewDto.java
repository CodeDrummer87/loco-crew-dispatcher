package x.team.loco_crew_dispatcher.dto;

public record LocomotiveCrewDto(
        Long id,
        String driverFullName,
        Boolean hasAssistant,
        String driverAssistantFullName,
        Boolean hasUnderstudy,
        String understudyFullName,
        String tractionKindTitle,
        String serviceTypeTitle,
        String notes
) {}

