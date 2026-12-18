package x.team.loco_crew_dispatcher.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UserDto(
        Long id,

        @NotBlank(message = "ФИО не может быть пустым")
        @Size(max = 100, message = "ФИО не может превышать 100 символов")
        String fullName,

        @NotNull(message = "Табельный номер не может быть пустым")
        @Positive(message = "Табельный номер должен быть положительным числом")
        Integer personnelNumber,

        @NotNull(message = "Дата трудоустройства не может быть пустой")
        @PastOrPresent(message = "Дата трудоустройства не может быть в будущем")
        LocalDate dateOfEmployment,

        @NotBlank(message = "Должность не может быть пустой")
        String positionTitle
) {}
