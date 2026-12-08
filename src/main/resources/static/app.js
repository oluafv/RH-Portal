// Capturando os elementos HTMl e criando o formatador de moeda
const empBody = document.getElementById('emp-body')
const empForm = document.getElementById('emp-form')
const deptSelect = document.getElementById('deptId')
const filterDept = document.getElementById('filter-dept')
const statsContainer = document.getElementById('stats-container');
const btnPrev = document.getElementById('btn-prev');
const btnNext = document.getElementById('btn-next');
const pageInfo = document.getElementById('page-info');

let searchTimer;
let currentPage = 0;
let currentSearch = '';

const brl = new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL'
});


// Função para retornar status code ou erro
async function fetchJson(url, options = {}) {

    const token = localStorage.getItem('jwt-token');
    const headers = { ...(options.headers || {}) };


    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    };

    const response = await fetch(url, { ...options, headers });

    if (response.status === 401) {
        localStorage.clear();
        showLogin();
        throw new Error('Sessão expirada. Faça login novamente. ')
    }

    if (response.status === 403) {
        if (url === '/api/auth/login') {
            throw new Error('Usuário ou senha inválidos.')
        }

        throw new Error('Acesso negado: apenas ADMIN pode realizar essa ação.')
    }


    if (!response.ok) {
        const errBody = await response.json().catch(() => null);
        throw new Error(errBody?.message || "Erro HTTP " + response.status);
    }

    // DELETE retorna 204 No Content (sem corpo JSON)
    if (response.status === 204) {
        return null;
    }

    return await response.json();
}

async function loadDepartments() {

    const departments = await fetchJson('/api/departments');

    const raiseDept = document.getElementById('raise-dept');

    deptSelect.innerHTML = '';
    raiseDept.innerHTML = '';
    filterDept.innerHTML = '<option value="">Todos</option>';

    departments.forEach(dept => {

        const opt = document.createElement('option');
        opt.value = dept.id;
        opt.textContent = dept.deptName;

        deptSelect.appendChild(opt);
        raiseDept.appendChild(opt.cloneNode(true));
        filterDept.appendChild(opt.cloneNode(true));
    });
}

filterDept.addEventListener('change', () => {
    currentPage = 0;
    loadEmployees(filterDept.value);
})

document.getElementById('btn-cancel').addEventListener('click', () => {
    empForm.reset();
    document.getElementById('emp-id').value = '';
})


// Funcao para mostrar as estatisticas do LEFT JOIN + NVL
async function loadStats() {
    const stats = await fetchJson('/api/departments/stats');
    statsContainer.innerHTML = '';

    stats.forEach(s => {
        const card = document.createElement('div');
        card.className = 'stat-card';

        const title = document.createElement('h3');
        title.textContent = `${s.deptName} (${s.location})`;

        const count = document.createElement('p');
        count.textContent = `Funcionários: ${s.employeeCount}`;

        const avg = document.createElement('p');
        avg.textContent = `Média: ${brl.format(s.avgSalary)}`;

        card.append(title, count, avg);
        statsContainer.appendChild(card);
    });
}

// Formulario de reajuste
document.getElementById('raise-form').addEventListener('submit', async (event) => {
    try {
        event.preventDefault();

        const deptId = document.getElementById('raise-dept').value;
        const percent = Number(document.getElementById('raise-percent').value);

        await fetchJson(`/api/departments/${deptId}/raise`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ percent })
        });

        event.target.reset();
        await loadStats();
        await loadEmployees(filterDept.value);
    } catch (err) {
        alert(err.message)
    }
})

// Função para carregar os funcionários, calcular .reduce() e montar a tabela com textContent
async function loadEmployees(deptId = '') {
    const params = new URLSearchParams({ page: currentPage, size: 5 });
    if (filterDept.value) params.append('deptId', filterDept.value);
    if (currentSearch) params.append('search', currentSearch);
    const pageData = await fetchJson(`/api/employees?${params.toString()}`);

    const employees = pageData.content;

    pageInfo.textContent = `Página ${pageData.number + 1} de ${pageData.totalPages || 1}`;
    btnPrev.disabled = pageData.first;
    btnNext.disabled = pageData.last;

    // Atualiza contadores do <header> usando .reduce()
    document.getElementById('total-employees').textContent = employees.length;
    const total = employees.reduce((acc, emp) => acc + emp.salary, 0);
    document.getElementById('total-payroll').textContent = brl.format(total);

    empBody.innerHTML = ''; // limpa linhas antigas antes de redesenhar

    employees.forEach(emp => {
        const tr = document.createElement('tr');

        const tdName = document.createElement('td');
        tdName.textContent = emp.fullName; // textContent evita XSS

        const tdActions = document.createElement('td');
        tdActions.innerHTML = `
        <button data-action = "edit" data-id = "${emp.id}">Editar</button>
        <button data-action = "delete" data-id = "${emp.id}">Excluir</button>
        `;

        const tdId = document.createElement('td');
        tdId.textContent = emp.id;

        const tdEmail = document.createElement('td');
        tdEmail.textContent = emp.email;

        const tdSalary = document.createElement('td');
        tdSalary.textContent = brl.format(emp.salary);

        const tdDepartment = document.createElement('td');
        tdDepartment.textContent = emp.deptName;

        tr.append(tdId, tdName, tdEmail, tdSalary, tdDepartment, tdActions);
        empBody.appendChild(tr);

    })
}

// eventListener dos botoes de paginacao

btnPrev.addEventListener('click', () => {
    if (currentPage > 0) {
        currentPage--;
        loadEmployees();
    }
});

btnNext.addEventListener('click', () => {
    currentPage++;
    loadEmployees();
})


// Envio do formulário POST / PUT
empForm.addEventListener('submit', async (event) => {
    try {
        event.preventDefault(); // impede a pagina de recarregar

        const id = document.getElementById('emp-id').value;
        const payload = {
            fullName: document.getElementById('fullName').value,
            email: document.getElementById('email').value,
            salary: Number(document.getElementById('salary').value),
            deptId: Number(deptSelect.value)
        };

        const url = id ? `/api/employees/${id}` : `/api/employees`;
        const method = id ? 'PUT' : 'POST';

        await fetchJson(url, {
            method: method,
            headers: { 'Content-Type': `application/json` },
            body: JSON.stringify(payload)
        });

        empForm.reset();
        document.getElementById('emp-id').value = '';
        await loadEmployees(filterDept.value)
        await loadStats();
    } catch (err) {
        alert(err.message)
    }


})

// Deload do formulario de pesquisa de funcionarios

document.getElementById("search-input").addEventListener('input', async (event) => {
    clearTimeout(searchTimer);
    const searchInput = document.getElementById('search-input');
    currentSearch = searchInput.value.trim();
    searchTimer = setTimeout(() => {
        currentPage = 0;
        loadEmployees();
    }, 300)
})


// Carregar o login-form e logout
document.getElementById('login-form').addEventListener('submit', async (event) => {
    event.preventDefault();

    const username = document.getElementById('user-input').value.trim();
    const password = document.getElementById('password-input').value;

    try {
        const data = await fetchJson('/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        localStorage.setItem('jwt-token', data.token);
        localStorage.setItem('jwt_user', data.username);
        localStorage.setItem('jwt_role', data.role);

        event.target.reset();
        showApp();
    } catch (err) {
        alert(err.message);
    }
});

document.getElementById('btn-logout').addEventListener('click', () => {
    localStorage.clear();
    showLogin();
})






// Delegação de eventos na tabela + Inicialização

empBody.addEventListener('click', async (event) => {
    try {
        const { action, id } = event.target.dataset;
        if (!action || !id) return; // clicou fora de um botao 

        if (action === 'delete') {
            await fetchJson(`/api/employees/${id}`, { method: 'DELETE' });
            await loadEmployees(filterDept.value);
            await loadStats();
        }

        if (action === 'edit') {
            const emp = await fetchJson(`/api/employees/${id}`);
            document.getElementById('emp-id').value = emp.id;
            document.getElementById('fullName').value = emp.fullName;
            document.getElementById('email').value = emp.email;
            document.getElementById('salary').value = emp.salary;
            document.getElementById('deptId').value = emp.deptId;
        }

    } catch (err) {
        alert(err.message)
    }
});

function showLogin() {
    document.getElementById('login-section').hidden = false;
    document.getElementById('app-content').hidden = true;
    document.getElementById('btn-logout').hidden = true;
    document.getElementById('user-badge').textContent = '';
}

function showApp() {
    document.getElementById('login-section').hidden = true;
    document.getElementById('app-content').hidden = false;
    document.getElementById('btn-logout').hidden = false;

    const user = localStorage.getItem('jwt_user');
    const role = localStorage.getItem('jwt_role');
    document.getElementById('user-badge').textContent = `${user} (${role})`;

    loadDepartments();
    loadStats();
    loadEmployees();
}

if (localStorage.getItem('jwt-token')) {
    showApp();
} else {
    showLogin();
}



