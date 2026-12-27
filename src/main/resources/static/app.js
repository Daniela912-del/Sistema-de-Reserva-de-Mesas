const menuToggle = document.querySelector('.menu-toggle');
const navigation = document.querySelector('#main-nav');
const dateInput = document.querySelector('#data');
const timeSelect = document.querySelector('#horario');
const reservationForm = document.querySelector('#reservation-form');
const formMessage = document.querySelector('#form-message');
const submitButton = document.querySelector('#submit-button');
const apiBaseUrl = document.querySelector('meta[name="api-base-url"]')?.content.trim().replace(/\/+$/, '') ?? '';
const apiUrl = (path) => `${apiBaseUrl}${path}`;

async function lerRespostaJson(response) {
    try {
        return await response.json();
    } catch {
        throw new Error('A API não retornou dados válidos. Confira a URL da API e se o backend está no ar.');
    }
}

const today = new Date();
const localToday = new Date(today.getTime() - today.getTimezoneOffset() * 60_000).toISOString().slice(0, 10);
dateInput.min = localToday;
document.querySelector('#year').textContent = String(today.getFullYear());

menuToggle.addEventListener('click', () => {
    const expanded = menuToggle.getAttribute('aria-expanded') === 'true';
    menuToggle.setAttribute('aria-expanded', String(!expanded));
    navigation.classList.toggle('is-open', !expanded);
});

navigation.querySelectorAll('a').forEach((link) => {
    link.addEventListener('click', () => {
        menuToggle.setAttribute('aria-expanded', 'false');
        navigation.classList.remove('is-open');
    });
});

dateInput.addEventListener('change', carregarHorarios);

async function carregarHorarios() {
    formMessage.textContent = '';
    formMessage.className = 'form-message';
    timeSelect.replaceChildren(new Option('Carregando horários…', ''));
    timeSelect.disabled = true;
    if (!dateInput.value) {
        timeSelect.replaceChildren(new Option('Escolha uma data primeiro', ''));
        return;
    }

    try {
        const response = await fetch(apiUrl(`/api/reservas/horarios?data=${encodeURIComponent(dateInput.value)}`));
        const horarios = await lerRespostaJson(response);
        if (!response.ok) {
            throw new Error(horarios.detail || 'Não foi possível consultar os horários.');
        }
        if (horarios.length === 0) {
            timeSelect.replaceChildren(new Option('Sem horários disponíveis nesta data', ''));
            return;
        }
        timeSelect.replaceChildren(new Option('Selecione um horário', ''));
        horarios.forEach((horario) => timeSelect.add(new Option(horario, horario)));
        timeSelect.disabled = false;
    } catch (error) {
        timeSelect.replaceChildren(new Option('Horários indisponíveis', ''));
        formMessage.textContent = error.message || 'Não foi possível carregar os horários. Tente novamente.';
        formMessage.classList.add('is-error');
    }
}

reservationForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (!reservationForm.reportValidity()) return;

    const dados = Object.fromEntries(new FormData(reservationForm).entries());
    submitButton.disabled = true;
    submitButton.innerHTML = 'Enviando pedido…';
    formMessage.textContent = '';
    formMessage.className = 'form-message';

    try {
        const response = await fetch(apiUrl('/api/reservas'), {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(dados),
        });
        const resultado = await lerRespostaJson(response);
        if (!response.ok) {
            throw new Error(resultado.detail || 'Não foi possível enviar seu pedido. Confira os dados e tente novamente.');
        }
        formMessage.textContent = `Reserva registrada para ${resultado.data} às ${resultado.horario.slice(0, 5)}. A equipe Bella Massa entrará em contato para confirmar os detalhes.`;
        formMessage.classList.add('is-success');
        reservationForm.reset();
        dateInput.min = localToday;
        timeSelect.replaceChildren(new Option('Escolha uma data primeiro', ''));
        timeSelect.disabled = true;
    } catch (error) {
        formMessage.textContent = error.message || 'Não foi possível enviar seu pedido. Tente novamente.';
        formMessage.classList.add('is-error');
    } finally {
        submitButton.disabled = false;
        submitButton.innerHTML = 'Reservar minha mesa <span aria-hidden="true">↗</span>';
    }
});