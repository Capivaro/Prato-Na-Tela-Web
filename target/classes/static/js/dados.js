const API = '/api';

async function apiGet(url) {
    const res = await fetch(API + url);
    if (!res.ok) throw new Error(`GET ${url} falhou: ${res.status}`);
    const text = await res.text();
    return text ? JSON.parse(text) : null;
}

async function apiPost(url, body) {
    const res = await fetch(API + url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });
    if (!res.ok) {
        const msg = await res.text();
        throw new Error(msg || `POST ${url} falhou: ${res.status}`);
    }
    const text = await res.text();
    return text ? JSON.parse(text) : null;
}

async function apiPut(url, body) {
    const res = await fetch(API + url, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });
    if (!res.ok) {
        const msg = await res.text();
        throw new Error(msg || `PUT ${url} falhou: ${res.status}`);
    }
    const text = await res.text();
    return text ? JSON.parse(text) : null;
}

async function apiPatch(url, body) {
    const res = await fetch(API + url, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });
    if (!res.ok) {
        const msg = await res.text();
        throw new Error(msg || `PATCH ${url} falhou: ${res.status}`);
    }
    const text = await res.text();
    return text ? JSON.parse(text) : null;
}

async function apiDelete(url) {
    const res = await fetch(API + url, { method: 'DELETE' });
    if (!res.ok) {
        const msg = await res.text();
        throw new Error(msg || `DELETE ${url} falhou: ${res.status}`);
    }
    return true;
}

async function getReceitas()                   { return apiGet('/receitas'); }
async function getReceitaById(id)              { return apiGet(`/receitas/${id}`); }
async function filtrarReceitas(p)              {
    const q = new URLSearchParams(p).toString();
    return apiGet(`/receitas/filtrar?${q}`);
}
async function criarReceita(dados)             { return apiPost('/receitas', dados); }
async function atualizarReceita(id, dados)     { return apiPut(`/receitas/${id}`, dados); }
async function selecionarReceita(id, sel)      { return apiPatch(`/receitas/${id}/selecionar`, { selecionada: sel }); }
async function excluirReceita(id)              { return apiDelete(`/receitas/${id}`); }

async function getIngredientes()               { return apiGet('/ingredientes'); }
async function getIngredienteById(id)          { return apiGet(`/ingredientes/${id}`); }
async function criarIngrediente(dados)         { return apiPost('/ingredientes', dados); }
async function atualizarIngrediente(id, dados) { return apiPut(`/ingredientes/${id}`, dados); }
async function excluirIngrediente(id)          { return apiDelete(`/ingredientes/${id}`); }

async function getGostos()                    { return apiGet('/gostos'); }
async function getGostoById(id)               { return apiGet(`/gostos/${id}`); }
async function criarGosto(dados)              { return apiPost('/gostos', dados); }
async function atualizarGosto(id, dados)      { return apiPut(`/gostos/${id}`, dados); }
async function excluirGosto(id)               { return apiDelete(`/gostos/${id}`); }

async function getTipos()                     { return apiGet('/tipos'); }
async function getTipoById(id)                { return apiGet(`/tipos/${id}`); }
async function criarTipo(dados)               { return apiPost('/tipos', dados); }
async function atualizarTipo(id, dados)       { return apiPut(`/tipos/${id}`, dados); }
async function excluirTipo(id)                { return apiDelete(`/tipos/${id}`); }

async function getConfig()                    { return apiGet('/config'); }
async function salvarConfig(saldo)            { return apiPut('/config', { saldo }); }