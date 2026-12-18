document.addEventListener('DOMContentLoaded', async function () {

    const userName = document.getElementById('userName');
    const user = sessionStorage.getItem('current-user') ?
        JSON.parse(sessionStorage.getItem('current-user')) : await getCurrentUser();
    userName.innerText = user.fullName + ' (' + user.personnelNumber + ')';
});

async function getCurrentUser() {
    try {
        const result = await fetch('/api/v1/users/current', {
            headers: {
                'Accept': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });

        if (!result.ok) {
            console.error('Ошибка загрузки ФИО текущего пользователя');
            throw new Error(`HTTP ${result.status}`);
        }

        const user = await result.json();
        sessionStorage.setItem('current-user', JSON.stringify(user));
        return user;
    } catch (err) {
        console.error('Нет соединения с сервером');
    }
}

function createDefaultOption(text) {
    const placeholder = document.createElement('option');
    placeholder.value = '';
    placeholder.disabled = true;
    placeholder.selected = true;
    placeholder.textContent = text;

    return placeholder;
}

function createOption(val, content) {
    const option = document.createElement('option');
    option.value = val;
    option.textContent = content;

    return option;
}

let timerId = null;
function displayMessage(element, message, success) {
    element.style.color = success ? 'yellowgreen' : 'indianred';
    element.innerText = message;

    if (timerId !== null) {
        clearTimeout(timerId);   // отменяем предыдущий
    }
    timerId = setTimeout(function() {
        timerId = null;
        element.innerText = '\u00A0';
    }, 3000);
}