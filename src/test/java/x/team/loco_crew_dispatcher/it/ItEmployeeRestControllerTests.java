package x.team.loco_crew_dispatcher.it;

import jakarta.persistence.EntityManager;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.testcontainers.junit.jupiter.Testcontainers;
import x.team.loco_crew_dispatcher.entity.Employee;
import x.team.loco_crew_dispatcher.entity.Position;
import x.team.loco_crew_dispatcher.entity.Status;
import x.team.loco_crew_dispatcher.repository.EmployeeRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@ActiveProfiles("test")
@Testcontainers
@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ItEmployeeRestControllerTests {

    private static final long DRIVER_POSITION_ID = 1L;
    private static final long DRIVER_ASSISTANT_POSITION_ID = 2L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    public void setUp() {
        jdbcTemplate.execute(
                "TRUNCATE TABLE locomotive_crews, employees RESTART IDENTITY CASCADE"
        );
    }

    @Test
    @DisplayName("Test get employee count functionality")
    public void givenSavedEmployees_whenGetCount_thenSuccessIsResponse() throws Exception {
        //given
        Position position = entityManager.find(Position.class, DRIVER_POSITION_ID);

        Employee first = new Employee();
        first.setFullName("Иванов Иван Иванович");
        first.setPersonnelNumber(1001);
        first.setPosition(position);
        first.setIsActive(true);
        first.setStatus(Status.WORKING);
        first.setColumnNumber(1);
        employeeRepository.save(first);

        Employee second = new Employee();
        second.setFullName("Петров Пётр Петрович");
        second.setPersonnelNumber(1002);
        second.setPosition(position);
        second.setIsActive(true);
        second.setStatus(Status.WORKING);
        second.setColumnNumber(1);
        employeeRepository.save(second);

        Employee third = new Employee();
        third.setFullName("Сидоров Сидор Сидорович");
        third.setPersonnelNumber(1003);
        third.setPosition(position);
        third.setIsActive(true);
        third.setStatus(Status.WORKING);
        third.setColumnNumber(1);
        employeeRepository.save(third);
        //when
        ResultActions result = mockMvc.perform(get("/api/v1/employees/count"));
        //then
        result
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().string(CoreMatchers.is("3")));
    }

    @Test
    @DisplayName("Test get empty employee count functionality")
    public void givenNoEmployees_whenGetCount_thenZeroIsResponse() throws Exception {
        //given
        //when
        ResultActions result = mockMvc.perform(get("/api/v1/employees/count"));
        //then
        result
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().string(CoreMatchers.is("0")));
    }

    @Test
    @DisplayName("Test get all employees with default pagination")
    public void givenSavedEmployees_whenFindAllWith_thenSuccessIsResponse() throws Exception {
        //given
        Position position = entityManager.find(Position.class, DRIVER_POSITION_ID);

        Employee first = new Employee();
        first.setFullName("Иванов Иван Иванович");
        first.setPersonnelNumber(1001);
        first.setPosition(position);
        first.setIsActive(true);
        first.setStatus(Status.WORKING);
        first.setColumnNumber(1);
        employeeRepository.save(first);

        Employee second = new Employee();
        second.setFullName("Петров Пётр Петрович");
        second.setPersonnelNumber(1002);
        second.setPosition(position);
        second.setIsActive(true);
        second.setStatus(Status.WORKING);
        second.setColumnNumber(1);
        employeeRepository.save(second);
        //when
        ResultActions result = mockMvc.perform(get("/api/v1/employees"));
        //then
        result
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.content.length()", CoreMatchers.is(2)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.totalElements", CoreMatchers.is(2)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.content[0].id", CoreMatchers.notNullValue()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.content[0].fullName", CoreMatchers.is("Иванов Иван Иванович")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.content[0].personnelNumber", CoreMatchers.notNullValue()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.content[0].positionTitle", CoreMatchers.is("Машинист")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.content[0].positionAbbreviate", CoreMatchers.is("ТЧМ")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.content[0].statusTitle", CoreMatchers.is("работает")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.content[0].columnNumber", CoreMatchers.is(1)));
    }

    @Test
    @DisplayName("Test get all employees with custom page and size")
    public void givenEmployees_whenFindAllWithPageParams_thenSuccessIsResponse() throws Exception {
        //given
        Position position = entityManager.find(Position.class, DRIVER_POSITION_ID);

        Employee alekseev = new Employee();
        alekseev.setFullName("Алексеев Алексей Алексеевич");
        alekseev.setPersonnelNumber(1001);
        alekseev.setPosition(position);
        alekseev.setIsActive(true);
        alekseev.setStatus(Status.WORKING);
        alekseev.setColumnNumber(1);
        employeeRepository.save(alekseev);

        Employee borisov = new Employee();
        borisov.setFullName("Борисов Борис Борисович");
        borisov.setPersonnelNumber(1002);
        borisov.setPosition(position);
        borisov.setIsActive(true);
        borisov.setStatus(Status.WORKING);
        borisov.setColumnNumber(1);
        employeeRepository.save(borisov);

        Employee vladimirov = new Employee();
        vladimirov.setFullName("Владимиров Владимир Владимирович");
        vladimirov.setPersonnelNumber(1003);
        vladimirov.setPosition(position);
        vladimirov.setIsActive(true);
        vladimirov.setStatus(Status.WORKING);
        vladimirov.setColumnNumber(1);
        employeeRepository.save(vladimirov);
        //when
        ResultActions result = mockMvc.perform(get("/api/v1/employees")
                .param("page", "1")
                .param("size", "2"));
        //then
        result
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.content.length()", CoreMatchers.is(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.totalElements", CoreMatchers.is(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.totalPages", CoreMatchers.is(2)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.content[0].fullName", CoreMatchers.is("Владимиров Владимир Владимирович")));
    }

    @Test
    @DisplayName("Test get all employees with incorrect size")
    public void givenIncorrectSize_whenFindAll_thenDefaultValueApplied() throws Exception {
        //given
        Position position = entityManager.find(Position.class, DRIVER_POSITION_ID);

        Employee ivanov = new Employee();
        ivanov.setFullName("Иванов Иван Иванович");
        ivanov.setPersonnelNumber(1001);
        ivanov.setPosition(position);
        ivanov.setIsActive(true);
        ivanov.setStatus(Status.WORKING);
        ivanov.setColumnNumber(1);
        employeeRepository.save(ivanov);
        //when
        ResultActions result = mockMvc.perform(get("/api/v1/employees")
                .param("size", "0"));
        //then
        result
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.size", CoreMatchers.is(8)));
    }

    @Test
    @DisplayName("Test inactive employees are not returned")
    public void givenInactiveEmployee_whenFindAll_thenOnlyActiveIsReturned() throws Exception {
        //given
        Position position = entityManager.find(Position.class, DRIVER_POSITION_ID);

        Employee active = new Employee();
        active.setFullName("Иванов Иван Иванович");
        active.setPersonnelNumber(1001);
        active.setPosition(position);
        active.setIsActive(true);
        active.setStatus(Status.WORKING);
        active.setColumnNumber(1);
        employeeRepository.save(active);

        Employee inactive = new Employee();
        inactive.setFullName("Уволенный Уволен Уволенович");
        inactive.setPersonnelNumber(1002);
        inactive.setPosition(position);
        inactive.setIsActive(false);
        inactive.setStatus(Status.WORKING);
        inactive.setColumnNumber(1);
        employeeRepository.save(inactive);
        //when
        ResultActions result = mockMvc.perform(get("/api/v1/employees"));
        //then
        result
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.content.length()", CoreMatchers.is(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.content[0].fullName", CoreMatchers.is("Иванов Иван Иванович")));

        assertThat(employeeRepository.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("Test get employee count by position functionality")
    public void givenEmployees_whenGetCountByPosition_thenSuccessIsResponse() throws Exception {
        //given
        Position driverPosition = entityManager.find(Position.class, DRIVER_POSITION_ID);
        Position driverAssistantPosition = entityManager.find(Position.class, DRIVER_ASSISTANT_POSITION_ID);

        Employee first = new Employee();
        first.setFullName("Иванов Иван Иванович");
        first.setPersonnelNumber(1001);
        first.setPosition(driverPosition);
        first.setIsActive(true);
        first.setStatus(Status.WORKING);
        first.setColumnNumber(1);
        employeeRepository.save(first);

        Employee second = new Employee();
        second.setFullName("Петров Пётр Петрович");
        second.setPersonnelNumber(1002);
        second.setPosition(driverPosition);
        second.setIsActive(true);
        second.setStatus(Status.WORKING);
        second.setColumnNumber(1);
        employeeRepository.save(second);

        Employee third = new Employee();
        third.setFullName("Сидоров Сидор Сидорович");
        third.setPersonnelNumber(1003);
        third.setPosition(driverAssistantPosition);
        third.setIsActive(true);
        third.setStatus(Status.WORKING);
        third.setColumnNumber(1);
        employeeRepository.save(third);
        //when
        ResultActions result = mockMvc.perform(get("/api/v1/employees/count/position/" + DRIVER_POSITION_ID));
        //then
        result
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().string(CoreMatchers.is("2")));
    }

    @Test
    @DisplayName("Test get employee count by position and status functionality")
    public void givenEmployees_whenGetCountByPositionAndStatus_thenSuccessIsResponse() throws Exception {
        //given
        Position position = entityManager.find(Position.class, DRIVER_POSITION_ID);

        Employee working = new Employee();
        working.setFullName("Иванов Иван Иванович");
        working.setPersonnelNumber(1001);
        working.setPosition(position);
        working.setIsActive(true);
        working.setStatus(Status.WORKING);
        working.setColumnNumber(1);
        employeeRepository.save(working);

        Employee sick = new Employee();
        sick.setFullName("Петров Пётр Петрович");
        sick.setPersonnelNumber(1002);
        sick.setPosition(position);
        sick.setIsActive(true);
        sick.setStatus(Status.SICK);
        sick.setColumnNumber(1);
        employeeRepository.save(sick);

        int workingStatusId = Status.WORKING.ordinal();
        //when
        ResultActions result = mockMvc.perform(get("/api/v1/employees/count/position/" + DRIVER_POSITION_ID
                + "/state/" + workingStatusId));
        //then
        result
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().string(CoreMatchers.is("1")));
    }
}