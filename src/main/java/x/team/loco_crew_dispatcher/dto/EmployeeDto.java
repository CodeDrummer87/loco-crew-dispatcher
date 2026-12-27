package x.team.loco_crew_dispatcher.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import x.team.loco_crew_dispatcher.entity.Status;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDto {

    private Long id;
    private String fullName;
    private Integer personnelNumber;
    private String positionTitle;
    private String positionAbbreviate;
    private String statusTitle;
    private Integer columnNumber;

    public EmployeeDto(Long id, String fullName, Integer personnelNumber,
                       String positionTitle, String positionAbbreviate,
                       Status statusTitle, Integer columnNumber) {
        this.id = id;
        this.fullName = fullName;
        this.personnelNumber = personnelNumber;
        this.positionTitle = positionTitle;
        this.positionAbbreviate = positionAbbreviate;
        this.statusTitle = statusTitle.getTitle();
        this.columnNumber = columnNumber;
    }
}
