package x.team.loco_crew_dispatcher.rest;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import x.team.loco_crew_dispatcher.dto.LocomotiveCrewDto;
import x.team.loco_crew_dispatcher.entity.CrewStatus;
import x.team.loco_crew_dispatcher.service.LocomotiveCrewService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locomotive-crews")
public class LocomotiveCrewController {

    private final LocomotiveCrewService locomotiveCrewService;

    public LocomotiveCrewController(LocomotiveCrewService locomotiveCrewService) {
        this.locomotiveCrewService = locomotiveCrewService;
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getLocomotiveCrewCount() {
        return ResponseEntity.ok(locomotiveCrewService.getLocomotiveCrewCount());
    }

    @GetMapping
    public ResponseEntity<Page<LocomotiveCrewDto>> findAllLocomotiveCrews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(defaultValue = "id") String sortBy) {

        if (page < 0) page = 0;
        if (size < 1 || size > 50) size = 8;

        return ResponseEntity.ok(locomotiveCrewService.getLocomotiveCrewPage(page, size, sortBy));
    }

    @GetMapping("/count/single-driver")
    public ResponseEntity<Long> getSingleDriverCount() {
        return ResponseEntity.ok(locomotiveCrewService.getSingleDriverCount());
    }

    @GetMapping("/count/state/{id}")
    public ResponseEntity<Long> getCountByCrewStatus(@PathVariable("id") int id) {
        CrewStatus status = CrewStatus.values()[id];
        return ResponseEntity.ok(locomotiveCrewService.getCrewCountByStatus(status));
    }
}