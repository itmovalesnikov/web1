document.getElementById('main_form').addEventListener('submit', async (event) => {
    event.preventDefault()
    try {
        const xValue = document.getElementById('select_x').value.trim()
        const yValue = document.getElementById('input_y').value.trim()
        const rValue = document.getElementById('input_r').value.trim()
        checkBounds(xValue, yValue, rValue);

        const formData = new URLSearchParams({ x: xValue, y: yValue, r: rValue })

        const response = await fetch('/fcgi-bin/app.fcgi/check', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: formData.toString()
        })

        if (!response.ok) {
            let serverError
            try {
                let json = await response.json()
                serverError = json.error
            } catch {
                serverError = response.statusText
            }
            throw new Error(`HTTP ${response.status}: ${serverError}`)
        }

        let json
        try {
            json = await response.json()
        } catch {
            throw new Error(`Server returned invalid JSON`)
        }

        addToTable(json)
    } catch (error) {
        showNotification(error.message, 'error')
        console.error('Error details:', error)
    }
})

function checkBounds(x, y, r) {
    if (x === null || x === undefined || x === "") {
        throw new Error("X is not a number");
    }
    if (y === null || y === undefined || y === "") {
        throw new Error("Y is not a number");
    }
    if (r === null || r === undefined || r === "") {
        throw new Error("R is not a number");
    }

    x = Number(x);
    y = Number(y);
    r = Number(r);

    if (!Number.isFinite(x)) {
        throw new Error("X is not a valid number");
    }
    if (!Number.isFinite(y)) {
        throw new Error("Y is not a valid number");
    }
    if (!Number.isFinite(r)) {
        throw new Error("R is not a valid number");
    }

    if (!Number.isInteger(x) || x < -4 || x > 4) {
        throw new Error("X out of range");
    }
    if (y < -3 || y > 5) {
        throw new Error("Y out of range");
    }
    if (r < 2 || r > 5) {
        throw new Error("R out of range");
    }
}


function formatDate(iso) {
    const date = new Date(iso);
    return date.toLocaleString();
}

function addToTable(data) {
    const tbody = document.getElementById('result').querySelector('tbody');

    const tr = document.createElement('tr');

    const tdResult = document.createElement('td');
    tdResult.textContent = data.result;
    tr.appendChild(tdResult);

    const tdDuration = document.createElement('td');
    tdDuration.textContent = data.duration;
    tr.appendChild(tdDuration);

    const tdNow = document.createElement('td');
    tdNow.textContent = formatDate(data.now);
    tr.appendChild(tdNow);

    tbody.insertBefore(tr, tbody.firstChild);
}

function showNotification(message, type = 'success') {
    const container = document.getElementById('notifications');
    const notif = document.createElement('div');

    notif.className = `notification ${type}`;
    notif.textContent = message;

    container.appendChild(notif);

    setTimeout(() => notif.classList.add('show'), 50);

    setTimeout(() => {
        notif.classList.remove('show');
        setTimeout(() => notif.remove(), 400);
    }, 5000);
}

async function updateServerTime() {
    try {
        const response = await fetch('/fcgi-bin/app.fcgi/time'); // адрес вашего сервера
        if (!response.ok) throw new Error(response.statusText);
        const json = await response.json();
        document.getElementById('server_time').textContent = formatDate(json.now);
    } catch (err) {
        console.error(err);
        document.getElementById('server_time').textContent = 'Error loading';
    }
}

setInterval(updateServerTime, 1000);
updateServerTime();

function sleep(ms) {
    return new Promise(resolve => setTimeout(resolve, ms));
}