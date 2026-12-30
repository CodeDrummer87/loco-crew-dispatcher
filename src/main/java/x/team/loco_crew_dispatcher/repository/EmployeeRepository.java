package x.team.loco_crew_dispatcher.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import x.team.loco_crew_dispatcher.entity.Employee;
import x.team.loco_crew_dispatcher.entity.Status;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    long count();

    Page<Employee> findAllByIsActiveTrue(Pageable pageable);

    long countByPositionId(Long positionId);

    long countByPositionIdAndStatus(Long positionId, Status status);
}