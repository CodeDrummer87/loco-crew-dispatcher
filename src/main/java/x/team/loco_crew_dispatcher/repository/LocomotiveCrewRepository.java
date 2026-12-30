package x.team.loco_crew_dispatcher.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import x.team.loco_crew_dispatcher.dto.LocomotiveCrewDto;
import x.team.loco_crew_dispatcher.entity.CrewStatus;
import x.team.loco_crew_dispatcher.entity.LocomotiveCrew;

@Repository
public interface LocomotiveCrewRepository extends JpaRepository<LocomotiveCrew, Long> {

    long count();

    @Query(
            value = """
                    SELECT NEW x.team.loco_crew_dispatcher.dto.LocomotiveCrewDto(
                        lc.id,
                        lc.driver.fullName,
                        lc.driver.personnelNumber,
                        lc.driver.columnNumber,
                        lc.hasAssistant,
                        CASE WHEN lc.hasAssistant = true THEN lc.driverAssistant.fullName ELSE null END,
                        CASE WHEN lc.hasAssistant = true THEN lc.driverAssistant.personnelNumber ELSE null END,
                        CASE WHEN lc.hasAssistant = true THEN lc.driverAssistant.columnNumber ELSE null END,
                        lc.hasUnderstudy,
                        CASE WHEN lc.hasUnderstudy = true THEN lc.understudy.fullName ELSE null END,
                        CASE WHEN lc.hasUnderstudy = true THEN lc.understudy.personnelNumber ELSE null END,
                        CASE WHEN lc.hasUnderstudy = true THEN lc.understudy.columnNumber ELSE null END,
                        lc.tractionKind.title,
                        lc.serviceType.title,
                        lc.crewStatus,
                        lc.notes
                    )
                    FROM LocomotiveCrew lc
                    LEFT JOIN lc.driverAssistant
                    LEFT JOIN lc.understudy
                    """,
            countQuery = "SELECT COUNT(lc) FROM LocomotiveCrew lc"
    )
    Page<LocomotiveCrewDto> getAllLocomotiveCrews(Pageable pageable);

    @Query("""
                 SELECT COUNT(l)
                 FROM LocomotiveCrew l
                 WHERE l.hasAssistant = false AND l.hasUnderstudy = false
            """)
    Long getSinglePersonCrewCount();

    //Оказывается Spring сам понимает что нужно делать исходя из сигнатуры метода(коммент вместо @Query....)
    Long countByCrewStatus(CrewStatus crewStatus);
}