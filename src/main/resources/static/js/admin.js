const profileModal = document.getElementById('profileModal');
const employeesModal = document.getElementById('employeesModal');
const workScheduleModal = document.getElementById('workScheduleModal');
const orderFileModal = document.getElementById('orderFileModal');

const editProfileBtn = document.getElementById('editProfileBtn');
const employeesBtn = document.getElementById('employeesBtn');
const workScheduleBtn = document.getElementById('workScheduleBtn');
const orderFileBtn = document.getElementById('orderFileBtn');

const clearProfileBtn = document.getElementById('clearProfileBtn');

const closeEmployeesListBtn = document.getElementById('closeEmployeesListBtn');

const closeButtons = document.querySelectorAll('.close');

let currentOpenModal = null;


const userTableBody = document.getElementById('usersTableBody')

let currentPage = 0;

document.addEventListener('DOMContentLoaded', async function () {

    const payload = requireRole('ROLE_ADMIN');
    if (!payload) return;

    startTokenWatcher();

    const currentMessage = document.getElementById('currentMessage');
    document.getElementById('logoutBtn').addEventListener('click', logout);

    function openModal(modal, activeButton) {
        if (currentOpenModal) {
            closeModal(currentOpenModal);
        }

        if (modal.style.display === 'block') return;

        modal.style.display = 'block';
        modal.style.position = 'relative';

        currentOpenModal = modal;

        setActiveButton(activeButton);
    }

    function closeModal(modal) {

        modal.style.display = 'none';

        if (currentOpenModal === modal) {
            currentOpenModal = null;
        }
    }

    function setActiveButton(activeButton) {
        removeActiveClassFromButtons();
        if (activeButton) {
            activeButton.classList.add('active');
        }
    }

    function removeActiveClassFromButtons() {
        const buttons = [editProfileBtn, employeesBtn, workScheduleBtn, orderFileBtn];
        for (let i = 0; i < buttons.length; i++) {
            // получаем текущую кнопку из массива
            let btn = buttons[i];

            // удаляем у кнопки класс active
            btn.classList.remove('active');
        }
    }

    editProfileBtn.onclick = function () {
        openModal(profileModal, editProfileBtn);
        fillWithValues(JSON.parse(sessionStorage.getItem('current-user')));
    };

    employeesBtn.onclick = async function () {
        openModal(employeesModal, employeesBtn);
        currentPage = 0;
        await renderUserTable(currentPage);
    };

    document.getElementById('prevPageBtn').addEventListener('click', async function () {
        if (currentPage > 0) {
            currentPage--;
            await renderUserTable(currentPage);
        }
    });

    document.getElementById('nextPageBtn').addEventListener('click', async function () {
        const data = await getAllUsers(currentPage + 1);
        if (currentPage < data.totalPages - 1) {
            currentPage++;
            await renderUserTable(currentPage);
        }
    });

    workScheduleBtn.onclick = function () {
        openModal(workScheduleModal, workScheduleBtn);
    };

    orderFileBtn.onclick = function () {
        openModal(orderFileModal, orderFileBtn);
    };

    function closeButton(button) {
        button.onclick = function handleClick() {
            // находим элемент с классом modal
            let modal = button.closest('.modal');

            // закрываем окно
            closeModal(modal);
        };
    }

    for (let i = 0; i < closeButtons.length; i++) {
        closeButton(closeButtons[i]);
    }

    clearProfileBtn.onclick = function () {
        let inputs = document.querySelectorAll('input');
        for (let input of inputs) {
            input.value = '';
        }
};

//region .:: E D I T   P R O F I L E :::

    const positionSelect = document.getElementById('position');
    const positionList = sessionStorage.getItem('position-list') ?
        JSON.parse(sessionStorage.getItem('position-list')) : await loadPositionList();
    await renderPositionList(positionList, positionSelect);

    const lastName = document.getElementById('lastName');
    const firstName = document.getElementById('firstName');
    const patronymic = document.getElementById('patronymic');
    const personnelNumber = document.getElementById('personnelNumber');
    const dateOfEmployment = document.getElementById('dateOfEmployment');

    lastName.onkeydown = function(e) {
        inputText(e, lastName, firstName);
    }
    firstName.onkeydown = function(e) {
        inputText(e, firstName, patronymic);
    }
    patronymic.onkeydown = function(e) {
        inputText(e, patronymic, personnelNumber);
    }
    personnelNumber.onkeydown = function(e) {
        inputDigits(e, personnelNumber, 8);
    }

    async function fillWithValues(userData) {
        const fullName = userData.fullName.split(' ');

        lastName.value = fullName[0];
        firstName.value = fullName[1];
        patronymic.value = fullName[2];
        personnelNumber.value = userData.personnelNumber;
        positionSelect.selectedIndex = Array.from(positionSelect.options).findIndex(
            o => o.textContent === userData.positionTitle
        );
        dateOfEmployment.value = userData.dateOfEmployment;
    }

    const updateProfileBtn = document.getElementById('updateProfileBtn');
    updateProfileBtn.onclick = async function(e) {
        e.preventDefault();
        const data = {
            fullName:  `${capitalize(lastName.value.trim())} ${capitalize(firstName.value.trim())} ${capitalize(patronymic.value.trim())}`,
            personnelNumber: personnelNumber.value,
            dateOfEmployment: dateOfEmployment.value,
            positionId: positionSelect.value
        }

        const fullName = data.fullName.trim().split(' ')
        for (const value of fullName) {
            if (value.trim() === '') {
                displayMessage(currentMessage, 'Введите ФИО полностью', false);
                return;
            }
        }
        if (data.personnelNumber.trim() === '') {
            displayMessage(currentMessage, 'Введите табельный номер', false);
            return;
        }

        const currentUser = JSON.parse(sessionStorage.getItem('current-user'));
        const incomingPosition = positionSelect.options[positionSelect.selectedIndex].text;
        if (isDifferent(currentUser, data, incomingPosition)) {
            const userId = currentUser.id;
            const updatedUser = await updateUser(userId, data, currentMessage);
            if (updatedUser)
                await fillWithValues(updatedUser);
        } else {
            displayMessage(currentMessage, 'Данные идентичны', false);
        }
    }

    function capitalize(str) {
        if (!str) return '';
        return str[0].toUpperCase() + str.slice(1);
    }

    function isDifferent(exs, inc, incPosition) {
        return [
            exs.fullName !== inc.fullName,
            exs.personnelNumber !== Number(inc.personnelNumber),
            exs.dateOfEmployment !== inc.dateOfEmployment,
            exs.positionTitle !== incPosition
        ].some(Boolean);
    }

    function inputText(e, element, nextElement) {
        if (e.key === ' ' && element.value.slice(-1) === ' ') {
            e.preventDefault();
        }
        if(!(/^(?:[А-Яа-яЁё\s'-]|Backspace|ArrowRight|ArrowLeft|Tab|Enter)$/).test(e.key)) {
            e.preventDefault();
            if (e.key === 'Enter' || e.key === 'Tab')
                nextElement.focus();
        }
    }

    function inputDigits(e, field, numberOfDigits) {
        const allowedKeys = ['Backspace', 'ArrowLeft', 'ArrowRight'];
        if (allowedKeys.includes(e.key)) {
            if (e.key.includes('Enter') || e.key.includes('Tab')) {
                positionSelect.focus();
            }
            return;
        }
        if(!/^\d$/.test(e.key) || field.value.length > numberOfDigits - 1) {
            e.preventDefault();
        }
    }

//endregion
});

async function getAllUsers(page = 0) {
    try {
        const size = 5;
        const response = await fetch(
            `http://localhost:8080/api/v1/users?page=${page}&size=${size}&sortBy=fullName`
        );

        if (!response.ok) {
            throw new Error(`HTTP Error! status: ${response.status}`);
        }

        const pageResult = await response.json();

        return {
            users: Array.isArray(pageResult.content) ? pageResult.content : [],
            totalPages: pageResult.totalPages || 1,
            currentPage: pageResult.number || 0
        };
    } catch (error) {
        console.error(`Ошибка: ` + error);
        return { users: [], totalPages: 1, currentPage: 0 };
    }
}

async function renderUserTable(page) {
    const data = await getAllUsers(page);
    const users = data.users;
    const totalPages = data.totalPages;
    const currentPageFromServer = data.currentPage;

    userTableBody.innerHTML = '';

    if (users.length === 0) {
        userTableBody.innerHTML = `
            <tr><td colspan="4" class="empty-message">Список пользователей пуст</td></tr>
        `;
    } else {
        // Создаём строки
        for (let i = 0; i < users.length; i++) {
            userTableBody.appendChild(createRow(users[i]));
        }
    }

    updatePagination(currentPageFromServer, totalPages);
}

function updatePagination(current, total) {
    const prevBtn = document.getElementById('prevPageBtn');
    const nextBtn = document.getElementById('nextPageBtn');
    const pageInfo = document.getElementById('pageInfo');

    pageInfo.innerText = `Страница ${current + 1}/${total}`;

    if (current === 0) {
        prevBtn.disabled = true;
    } else {
        prevBtn.disabled = false;
    }

    if (current >= total - 1) {
        nextBtn.disabled = true;
    } else {
        nextBtn.disabled = false;
    }
}

function calculateWorkExperience(dateOfEmployment) {

    const employmentDate = new Date(dateOfEmployment);
    const currentDate = new Date();

    let years = currentDate.getFullYear() - employmentDate.getFullYear();
    const months = currentDate.getMonth() - employmentDate.getMonth();

    if (months < 0 || (months === 0 && currentDate.getDate() < employmentDate.getDate())) {
        years--;
    }
    return years;
}

function createTd(value) {
    const td = document.createElement('td');
    td.innerText = value;
    return td;
}

function createRow(user) {
    const tr = document.createElement('tr');
    const experience = calculateWorkExperience(user.dateOfEmployment);

    tr.appendChild(createTd(user.fullName));
    tr.appendChild(createTd(user.personnelNumber));
    tr.appendChild(createTd(user.positionTitle || '—'));
    tr.appendChild(createTd(experience));
    return tr;
}

async function loadPositionList() {
    try {
        const result = await fetch('/api/v1/positions', {
            headers: {
                'Accept': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
        });

        if (!result.ok) {
            console.error('Ошибка загрузки списка должностей');
            throw new Error(`HTTP ${result.status}`);
        }

        const positionList = await result.json();
        sessionStorage.setItem('position-list', JSON.stringify(positionList));
        return positionList;
    } catch (err) {
        console.error('Нет соединения с сервером');
    }
}

async function renderPositionList(data, select) {
    select.replaceChildren();
    if (!data || data.length === 0) {
        const option = createDefaultOption('список пуст');
        select.appendChild(option);
        return;
    }

    data
        .slice()
        .forEach(p => {
            const opt = createOption(p.id, `${p.title}`);
            select.appendChild(opt);
        });
    select.selectedIndex = 0;
}

async function updateUser(id, data, currentMessage) {
    const token = localStorage.getItem('token');
    if (!token) {
        console.error('Нет токена');
        return;
    }
    try {
        const response = await fetch(`/api/v1/users/${id}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify(data)
        });

        if (response.ok) {
            const updatedUser = await response.json();
            if (updatedUser) {
                sessionStorage.setItem('current-user', JSON.stringify(updatedUser));
                document.getElementById('userName').innerText = updatedUser.fullName + ' (' + updatedUser.personnelNumber + ')';
                displayMessage(currentMessage, 'Данные обновлены', true);
                return updatedUser;
            }
        }

        const err = await  response.json().catch(() => ({}));
        displayMessage(currentMessage, err.error, false);
        return false;

    } catch (e) {
        console.error(e);
        displayMessage(currentMessage, 'Сетевая ошибка. Проверьте соединение', false);
    }
}
