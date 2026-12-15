package x.team.loco_crew_dispatcher.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import x.team.loco_crew_dispatcher.dto.UserDto;
import x.team.loco_crew_dispatcher.dto.UserUpdateDto;
import x.team.loco_crew_dispatcher.entity.Position;
import x.team.loco_crew_dispatcher.entity.User;
import x.team.loco_crew_dispatcher.exception.position.PositionNotFoundException;
import x.team.loco_crew_dispatcher.exception.user.AccessDeniedException;
import x.team.loco_crew_dispatcher.exception.user.UserAlreadyExistException;
import x.team.loco_crew_dispatcher.exception.user.UserNotFoundException;
import x.team.loco_crew_dispatcher.repository.PositionRepository;
import x.team.loco_crew_dispatcher.repository.UserRepository;
import x.team.loco_crew_dispatcher.security.entity.Account;

import java.util.Objects;


@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PositionRepository positionRepository;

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

    @Transactional
    public UserDto updateUser (Long id, UserUpdateDto userUpdateDto, Account account) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));

        boolean isAdmin = account.getAuthorities().stream()
                .anyMatch(a -> Objects.equals(a.getAuthority(), "ROLE_ADMIN"));
        boolean isSelf = user.getAccount().getUsername().equals(account.getUsername());

        if (!isAdmin && !isSelf) {
            throw new AccessDeniedException(".:: Нет прав для изменения пользовательских данных");
        }

        if (!user.getPersonnelNumber().equals(userUpdateDto.personnelNumber()) &&
                userRepository.existsUserByPersonnelNumber(userUpdateDto.personnelNumber())) {
            throw new UserAlreadyExistException(".:: Табельный номер уже используется");
        }

        if (!Objects.equals(user.getFullName(), userUpdateDto.fullName())) {
            user.setFullName(userUpdateDto.fullName());
        }

        if (!Objects.equals(user.getPersonnelNumber(), userUpdateDto.personnelNumber())) {
            user.setPersonnelNumber(userUpdateDto.personnelNumber());
        }

        if (!Objects.equals(user.getDateOfEmployment(), userUpdateDto.dateOfEmployment())) {
            user.setDateOfEmployment(userUpdateDto.dateOfEmployment());
        }

        if (!Objects.equals(
                user.getPosition() != null ? user.getPosition().getId() : null,
                userUpdateDto.positionId())) {

            Position newPosition = positionRepository.findById(userUpdateDto.positionId())
                    .orElseThrow(() -> new PositionNotFoundException("Должность [" + userUpdateDto.positionId() + "] не найдена"));

            user.setPosition(newPosition);
        }
        User saved = userRepository.save(user);

        return toDto(saved);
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
