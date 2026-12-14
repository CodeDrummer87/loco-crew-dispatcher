document.addEventListener('DOMContentLoaded', async function () {

    const userName = document.getElementById('userName');
    userName.innerText = await getCurrentUserName();
});

async function getCurrentUserName() {
    try {
        const result = await fetch('http://localhost:8080/api/v1/users/current/fullname', {
            headers: {
                'Accept': 'text/plain',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });

        if (!result.ok) {
            console.error('Ошибка загрузки ФИО текущего пользователя');
            throw new Error(`HTTP ${result.status}`);
        }

        return await result.text();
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