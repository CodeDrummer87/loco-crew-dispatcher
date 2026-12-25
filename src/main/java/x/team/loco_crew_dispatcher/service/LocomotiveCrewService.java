package x.team.loco_crew_dispatcher.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import x.team.loco_crew_dispatcher.dto.LocomotiveCrewDto;
import x.team.loco_crew_dispatcher.entity.CrewStatus;
import x.team.loco_crew_dispatcher.repository.LocomotiveCrewRepository;

import java.util.List;

@Service
public class LocomotiveCrewService {

    private final LocomotiveCrewRepository locomotiveCrewRepository;

    public LocomotiveCrewService(LocomotiveCrewRepository locomotiveCrewRepository) {
        this.locomotiveCrewRepository = locomotiveCrewRepository;
    }

    public long getLocomotiveCrewCount() {
        return locomotiveCrewRepository.count();
    }

    public Page<LocomotiveCrewDto> getLocomotiveCrewPage(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        return locomotiveCrewRepository.getAllLocomotiveCrews(pageable);
    }

    public long getSingleDriverCount() {
        return locomotiveCrewRepository.getSinglePersonCrewCount();
    }

    public Long getCrewCountByStatus(CrewStatus status) {
        return locomotiveCrewRepository.countByCrewStatus(status);
    }
}

