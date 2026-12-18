package x.team.loco_crew_dispatcher.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import x.team.loco_crew_dispatcher.dto.PositionDto;
import x.team.loco_crew_dispatcher.repository.PositionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PositionService {

    private final PositionRepository positionRepository;


    public List<PositionDto> getPositionList() {
        return positionRepository.findAll().stream()
                .map(p -> new PositionDto(
                        p.getId(),
                        p.getTitle()
                ))
                .toList();
    }
}
