const apiBaseUrl = document.querySelector('meta[name="api-base-url"]')?.content.trim().replace(/\/+$/, '') ?? '';
const apiUrl = (path) => `${apiBaseUrl}${path}`;

async function lerRespostaJson(response) {
    try {
        return await response.json();
    } catch {
        throw new Error('A API não retornou dados válidos. Confira a URL da API e se o backend está no ar.');
    }
}

const accessForm = document.querySelector('#staff-access-form');
const tokenInput = document.querySelector('#staff-token');
const dateForm = document.querySelector('#staff-date-form');
const dateInput = document.querySelector('#reservation-date');
const staffMessage = document.querySelector('#staff-message');
const reservationsSection = document.querySelector('#staff-reservations');
const countMessage = document.querySelector('#staff-count');
const emptyMessage = document.querySelector('#staff-empty');
const tableWrap = document.querySelector('#staff-table-wrap');
const tableBody = document.querySelector('#staff-table-body');

const hoje = new Date();
dateInput.value = new Date(hoje.getTime() - hoje.getTimezoneOffset() * 60_000).toISOString().slice(0, 10);

let tokenFuncionario = '';

accessForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    tokenFuncionario = tokenInput.value;
    await carregarReservas();
});

dateForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    await carregarReservas();
});

async function carregarReservas() {
    staffMessage.textContent = 'Carregando reservas…';
    staffMessage.className = 'staff-message';

    try {
        const response = await fetch(apiUrl(`/api/funcionarios/reservas?data=${encodeURIComponent(dateInput.value)}`), {
            headers: { 'X-Funcionario-Token': tokenFuncionario },
        });
        const resultado = await lerRespostaJson(response);
        if (!response.ok) {
            if (response.status === 401) {
                tokenFuncionario = '';
                tokenInput.value = '';
                reservationsSection.hidden = true;
            }
            throw new Error(resultado.detail || 'Não foi possível carregar as reservas.');
        }

        renderizarReservas(resultado);
        tokenInput.value = '';
        reservationsSection.hidden = false;
        staffMessage.textContent = '';
    } catch (error) {
        staffMessage.textContent = error.message || 'Não foi possível conectar à agenda.';
        staffMessage.classList.add('is-error');
    }
}

function renderizarReservas(reservas) {
    tableBody.replaceChildren();
    countMessage.textContent = reservas.length === 1 ? '1 reserva' : `${reservas.length} reservas`;
    emptyMessage.hidden = reservas.length > 0;
    tableWrap.hidden = reservas.length === 0;

    for (const reserva of reservas) {
        const linha = document.createElement('tr');
        const dados = [
            String(reserva.horario).slice(0, 5),
            reserva.nome,
            reserva.celular,
            reserva.email,
        ];
        for (const valor of dados) {
            const celula = document.createElement('td');
            celula.textContent = valor;
            linha.append(celula);
        }
        tableBody.append(linha);
    }
}