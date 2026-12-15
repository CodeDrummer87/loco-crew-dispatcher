// получаем ссылки на модальные окна по их Id на странице
const profileModal = document.getElementById('profileModal'); // окно редактирования профиля
const employeesModal = document.getElementById('employeesModal'); // список нарядчиков
const workScheduleModal = document.getElementById('workScheduleModal'); // график работы нарядчиков
const orderFileModal = document.getElementById('orderFileModal'); // таблица файла наряда

// получаем ссылки на кнопки в меню (слева), которые открывают соответствующие окна
const editProfileBtn = document.getElementById('editProfileBtn');
const employeesBtn = document.getElementById('employeesBtn');
const workScheduleBtn = document.getElementById('workScheduleBtn');
const orderFileBtn = document.getElementById('orderFileBtn');

// кнопка Очистить в окне редактирования профиля
const clearProfileBtn = document.getElementById('clearProfileBtn');

// кнопка Закрыть список в окне Сотрудники
const closeEmployeesListBtn = document.getElementById('closeEmployeesListBtn');

// получаем крестики для закрытия модальных окон
const closeButtons = document.querySelectorAll('.close');

// переменная для хранения ссылки на текущее открытое окно
// она нужна, чтобы при открытии нового окна автоматически закрывать предыдущее
let currentOpenModal = null;

// переменная для доступа к телу таблицы
const userTableBody = document.getElementById('usersTableBody')

// текущая страница (начинается с 0)
let currentPage = 0;

// cобытие, которое срабатывает, когда вcя HTML-страница загрузилась
document.addEventListener('DOMContentLoaded', async function () {

    const payload = requireRole('ROLE_ADMIN');
    if (!payload) return;

    startTokenWatcher();    // проверяет валидность токена каждые 30 сек

    document.getElementById('logoutBtn').addEventListener('click', logout);

    // функция для открытия модального окна
    function openModal(modal, activeButton) {
        // закрываем предыдущее открытое модальное окно, если оно есть
        if (currentOpenModal) {
            closeModal(currentOpenModal);
        }

        // если окно уже открыто, то ничего не делаем
        if (modal.style.display === 'block') return;

        // показываем окно
        modal.style.display = 'block';
        modal.style.position = 'relative';

        // запоминаем текущее открытое окно
        currentOpenModal = modal;

        // устанавливаем активную (нажатую) кнопку
        setActiveButton(activeButton);
    }

    // функция для закрытия модального окна
    function closeModal(modal) {

        // скрываем окно (делаем невидимым)
        modal.style.display = 'none';

        // если закрываем текущее открытое окно, то обнуляем ссылку на него
        if (currentOpenModal === modal) {
            currentOpenModal = null;
        }
    }

    // функция для установки активности на конкретную кнопку
    function setActiveButton(activeButton) {
        removeActiveClassFromButtons();
        if (activeButton) {
            activeButton.classList.add('active');
        }
    }

    // функция для снятия активности со всех кнопок
    function removeActiveClassFromButtons() {
        // создаем массив кнопок
        const buttons = [editProfileBtn, employeesBtn, workScheduleBtn, orderFileBtn];

        // проходим по всем кнопкам
        for (let i = 0; i < buttons.length; i++) {
            // получаем текущую кнопку из массива
            let btn = buttons[i];

            // удаляем у кнопки класс active
            btn.classList.remove('active');
        }
    }

    // обработчики событий на кнопки меню
    // кнопка Редактировать профиль открывает окно profileModal
    editProfileBtn.onclick = function () {
        openModal(profileModal, editProfileBtn);
        fillWithValues(JSON.parse(sessionStorage.getItem('current-user')));
    };

    // кнопка Сотрудники открывает окно employeesModal
    employeesBtn.onclick = async function () {
        openModal(employeesModal, employeesBtn);
        currentPage = 0; // всегда сбрасываем на первую страницу при открытии
        await renderUserTable(currentPage);
    };

        // // загружаем список нарядчиков в переменную users
        // let users = await getAllUsers();
        // // очищаем tbody таблицы от предыдущих строк
        // userTableBody.innerHTML = '';
        //
        // // создаём нужное количество строк
        // for (let i = 0; i < users.length; i++) {
        //     // добавляем к tbody созданную строку
        //     userTableBody.appendChild(createRow(users[i]))
        // }

    // Обработчики пагинации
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


    // кнопка График работы нарядчиков открывает окно workScheduleModal
    workScheduleBtn.onclick = function () {
        openModal(workScheduleModal, workScheduleBtn);
    };

    // кнопка Файл наряда открывает окно orderFileModal
    orderFileBtn.onclick = function () {
        openModal(orderFileModal, orderFileBtn);
    };

    // функция для назначения обработчика закрытия на кнопку (крестик)
    function closeButton(button) {
        button.onclick = function handleClick() {
            // находим элемент с классом modal
            let modal = button.closest('.modal');

            // закрываем окно
            closeModal(modal);
        };
    }

    // проходим по всем крестикам и для каждого вызываем closeButton
    // у нас есть несколько крестиков, и каждый должен закрыть свое конкретное окно
    // без цикла мы не сможем связать каждую кнопку с её окном
    for (let i = 0; i < closeButtons.length; i++) {
        closeButton(closeButtons[i]);
    }

    // обработчик для кнопки Очистить в окне редактирования профиля
    clearProfileBtn.onclick = function () {
        // находим все инпуты
        let inputs = document.querySelectorAll('input');

        // перебираем каждый инпут
        for (let input of inputs) {
            // делаем значение инпута пустой строкой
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
    updateProfileBtn.onclick = async function() {
        const data = {
            fullName: `${lastName.value} ${firstName.value} ${patronymic.value}`,
            personnelNumber: personnelNumber.value,
            dateOfEmployment: dateOfEmployment.value,
            positionId: positionSelect.value
        }

        //.:: Проверка на уникальность значений перед отправкой

        const userId = (JSON.parse(sessionStorage.getItem('current-user'))).id;
        await updateUser(userId, data);
    }

//endregion
});

// функция для получения списка нарядчиков
// Новая версия: возвращает объект { users, totalPages, currentPage }
async function getAllUsers(page = 0) {
    try {
        const size = 5; // количество записей на одной странице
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

    // Очищаем таблицу
    userTableBody.innerHTML = '';

    // Если пользователей нет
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

    // Обновляем пагинацию
    updatePagination(currentPageFromServer, totalPages);
}

function updatePagination(current, total) {
    const prevBtn = document.getElementById('prevPageBtn');
    const nextBtn = document.getElementById('nextPageBtn');
    const pageInfo = document.getElementById('pageInfo');

    // Обновляем текст "Страница X/Y"
    pageInfo.innerText = `Страница ${current + 1}/${total}`;

    // Кнопка "Назад" — неактивна на первой странице
    if (current === 0) {
        prevBtn.disabled = true;
    } else {
        prevBtn.disabled = false;
    }

    // Кнопка "Вперёд" — неактивна на последней странице
    if (current >= total - 1) {
        nextBtn.disabled = true;
    } else {
        nextBtn.disabled = false;
    }
}

// функция для расчета стажа в годах
function calculateWorkExperience(dateOfEmployment) {

    // получаем дату трудоустройства
    const employmentDate = new Date(dateOfEmployment);
    // получаем текущую дату
    const currentDate = new Date();

    // расчитываем разницу в годах
    let years = currentDate.getFullYear() - employmentDate.getFullYear();
    // и разницу в месяцах
    const months = currentDate.getMonth() - employmentDate.getMonth();

    // корректируем, если день трудоустройства ещё не наступил в этом году
    if (months < 0 || (months === 0 && currentDate.getDate() < employmentDate.getDate())) {
        years--;
    }
    return years;
}

// функция, создающая ячейку строки таблицы и вставляющая значение в эту ячейку
function createTd(value) {
    const td = document.createElement('td');
    td.innerText = value;
    return td;
}

// функция создания строки таблицы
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

async function updateUser(id, data) {
    const token = localStorage.getItem('token');

    const response = await fetch(`/api/v1/users/${id}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify(data)
        });

    if (!response.ok) {
        const err = await response.json();
        console.log(err.error);
    }

    return await response.json();
}
