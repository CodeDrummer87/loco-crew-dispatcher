package x.team.loco_crew_dispatcher.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import x.team.loco_crew_dispatcher.dto.EmployeeDto;
import x.team.loco_crew_dispatcher.entity.Employee;
import x.team.loco_crew_dispatcher.entity.Position;
import x.team.loco_crew_dispatcher.entity.Status;

import x.team.loco_crew_dispatcher.repository.EmployeeRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTests {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeServiceUnderTest;

    @Test
    @DisplayName("Test get employee count functionality")
    void givenEmployeeCount_whenGetEmployeeCount_thenEmployeeCountIsReturned() {
        // given
        long expectedCount = 5L;
        BDDMockito.given(employeeRepository.count()).willReturn(expectedCount);

        //when
        long currentCount = employeeServiceUnderTest.getEmployeeCount();

        //then
        assertThat(currentCount).isEqualTo(expectedCount);
        verify(employeeRepository).count();
    }

    @Test
    @DisplayName("Test get employee count returns 0 when repository is empty")
    void givenNoEmployees_whenGetEmployeeCount_thenZeroIsReturned() {
        // given
        long expectedCount = 0L;
        BDDMockito.given(employeeRepository.count()).willReturn(expectedCount);

        // when
        long currentCount = employeeServiceUnderTest.getEmployeeCount();

        // then
        assertThat(currentCount).isEqualTo(expectedCount);
        verify(employeeRepository).count();
    }

    @Test
    @DisplayName("Test get employee page functionality")
    void givenEmployeePageWithParams_whenGetEmployeePage_thenEmployeePageIsReturned() {
        //given
        int page = 2;
        int size = 10;
        String sortBy = "lastName";

        Position position = new Position();
        position.setTitle("Машинист");
        position.setAbbreviate("ТЧМ");

        Employee employee = new Employee();
        employee.setId(1L);
        employee.setFullName("Иванов Иван Иванович");
        employee.setPersonnelNumber(11491);
        employee.setPosition(position);
        employee.setStatus(Status.WORKING);
        employee.setColumnNumber(1);

        Page<Employee> employeePage = new PageImpl<>(List.of(employee));

        BDDMockito.given(employeeRepository.findAllByIsActiveTrue(any(Pageable.class)))
                .willReturn(employeePage);

        //when
        Page<EmployeeDto> currentPage = employeeServiceUnderTest.getEmployeePage(page, size, sortBy);

        //then
        assertThat(currentPage.getContent()).hasSize(1);
        assertThat(currentPage.getContent().get(0))
                .extracting(EmployeeDto::fullName)
                .isEqualTo("Иванов Иван Иванович");
    }

    @Test
    @DisplayName("Test get employees by position functionality")
    void givenPositionId_whenGetEmployeesByPosition_thenEmployeeCountIsReturned() {
        // given
        long positionId = 1L;
        long expectedCount = 9L;

        BDDMockito.given(employeeRepository.countByPositionId(positionId))
                .willReturn(expectedCount);

        //when
        long currentCount = employeeServiceUnderTest.getEmployeesByPosition(positionId);

        //then
        assertThat(currentCount).isEqualTo(expectedCount);
        verify(employeeRepository).countByPositionId(positionId);
    }

    @Test
    @DisplayName("Test get employees by position returns 0 when no employees with this position")
    void givenPositionIdWithNoEmployees_whenGetEmployeesByPosition_thenZeroIsReturned() {
        // given
        long positionId = 100L;
        long expectedCount = 0L;

        BDDMockito.given(employeeRepository.countByPositionId(positionId))
                .willReturn(expectedCount);

        // when
        long currentCount = employeeServiceUnderTest.getEmployeesByPosition(positionId);

        // then
        assertThat(currentCount).isEqualTo(expectedCount);
        verify(employeeRepository).countByPositionId(positionId);
    }

    @Test
    @DisplayName("Test get employees by position and status functionality")
    void givenPositionIdAndStatus_whenGetEmployeesByPositionAndStatus_thenEmployeeCountIsReturned() {
        //given
        long positionId = 1L;
        Status status = Status.WORKING;
        long expectedCount = 2L;

        BDDMockito.given(employeeRepository.countByPositionIdAndStatus(positionId, status))
                .willReturn(expectedCount);

        //when
        long currentCount = employeeServiceUnderTest.getEmployeesByPositionAndStatus(positionId, status);

        //then
        assertThat(currentCount).isEqualTo(expectedCount);
        verify(employeeRepository).countByPositionIdAndStatus(positionId, status);
    }

    @Test
    @DisplayName("Test get employees by position and status returns 0 when no matches")
    void givenPositionAndStatusWithNoMatches_whenGetEmployeesByPositionAndStatus_thenZeroIsReturned() {
        // given
        long positionId = 1L;
        Status status = Status.SESSION;
        long expectedCount = 0L;

        BDDMockito.given(employeeRepository.countByPositionIdAndStatus(positionId, status))
                .willReturn(expectedCount);

        // when
        long currentCount = employeeServiceUnderTest.getEmployeesByPositionAndStatus(positionId, status);

        // then
        assertThat(currentCount).isEqualTo(expectedCount);
        verify(employeeRepository).countByPositionIdAndStatus(positionId, status);
    }
}
