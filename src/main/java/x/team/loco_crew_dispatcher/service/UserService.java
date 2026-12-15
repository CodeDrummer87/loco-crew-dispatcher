package x.team.loco_crew_dispatcher.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import x.team.loco_crew_dispatcher.dto.UserDto;
import x.team.loco_crew_dispatcher.entity.User;
import x.team.loco_crew_dispatcher.exception.user.UserNotFoundException;
import x.team.loco_crew_dispatcher.repository.UserRepository;

import java.util.Optional;


@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public Page<UserDto> getUserPage (int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        return userRepository.getAllUsers(pageable);
    }

    @Transactional
    public UserDto getUser(String username) {
        return userRepository.findByAccountUsername(username)
                .map(this::toDto)
                .orElseThrow(() -> new UserNotFoundException(username));
    }


    //.:: При дублировании создать Bean или использовать MapStruct
    private UserDto toDto(User u) {
        return new UserDto(
                u.getId(),
                u.getFullName(),
                u.getPersonnelNumber(),
                u.getDateOfEmployment(),
                u.getPosition().getTitle());
    }
}
