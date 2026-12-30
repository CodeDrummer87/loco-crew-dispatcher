package x.team.loco_crew_dispatcher.dto;

import x.team.loco_crew_dispatcher.entity.CrewStatus;

public record LocomotiveCrewDto(
        Long id,
        String driverFullName,
        Integer driverPersonnelNumber,
        Integer driverColumnNumber,
        Boolean hasAssistant,
        String driverAssistantFullName,
        Integer driverAssistantPersonnelNumber,
        Integer driverAssistantColumnNumber,
        Boolean hasUnderstudy,
        String understudyFullName,
        Integer understudyPersonnelNumber,
        Integer understudyColumnNumber,
        String tractionKindTitle,
        String serviceTypeTitle,
        String crewStatusTitle,
        String notes
) {
    public LocomotiveCrewDto(Long id,
                             String driverFullName,
                             Integer driverPersonnelNumber,
                             Integer driverColumnNumber,
                             Boolean hasAssistant,
                             String driverAssistantFullName,
                             Integer driverAssistantPersonnelNumber,
                             Integer driverAssistantColumnNumber,
                             Boolean hasUnderstudy,
                             String understudyFullName,
                             Integer understudyPersonnelNumber,
                             Integer understudyColumnNumber,
                             String tractionKindTitle,
                             String serviceTypeTitle,
                             CrewStatus crewStatus,
                             String notes) {
        this(id, driverFullName, driverPersonnelNumber, driverColumnNumber,
                hasAssistant, driverAssistantFullName, driverAssistantPersonnelNumber,
                driverAssistantColumnNumber, hasUnderstudy, understudyFullName,
                understudyPersonnelNumber, understudyColumnNumber,
                tractionKindTitle, serviceTypeTitle,
                crewStatus.getTitle(),
                notes);
    }
}