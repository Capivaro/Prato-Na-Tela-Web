document.addEventListener('DOMContentLoaded', () => {
    const path = window.location.pathname;
    if (path.endsWith('index.html') || path === '/' || path.endsWith('/')) {
        initIndex();
    } else if (path.endsWith('receita.html')) {
        initReceita();
    } else if (path.endsWith('ingrediente.html') || path.endsWith('ingrediente.html')) {
        initIngrediente();
    } else if (path.endsWith('gosto.html')) {
        initGosto();
    } else if (path.endsWith('tipo.html')) {
        initTipo();
    } else if (path.endsWith('editar.html')) {
        initEditar();
    }
});

async function initIndex() {
    await carregarCombosFiltro();
    await carregarReceitas();

    document.getElementById('btnFiltrar').addEventListener('click', aplicarFiltros);
    document.getElementById('btnLimparFiltros').addEventListener('click', limparFiltros);
    document.getElementById('btnAtualizarSaldo').addEventListener('click', atualizarSaldo);
    document.getElementById('btnAtualizarLista').addEventListener('click', carregarReceitas);
    document.getElementById('btnEditarExcluir').addEventListener('click', () => {
        window.location.href = 'editar.html';
    });
    document.querySelectorAll('[data-tela]').forEach(btn => {
        btn.addEventListener('click', () => {
            window.location.href = btn.dataset.tela + '.html';
        });
    });

    try {
        const config = await getConfig();
        document.getElementById('saldoInput').value = config.saldo ?? 0;
        atualizarMensagemSaldo(config.saldo, 0);
    } catch (e) { console.error(e); }
}

async function carregarCombosFiltro() {
    try {
        const [tipos, gostos] = await Promise.all([getTipos(), getGostos()]);
        const selTipo = document.getElementById('filtroTipo');
        const selGosto = document.getElementById('filtroGosto');

        selTipo.innerHTML = '<option value="">Todos</option>';
        selGosto.innerHTML = '<option value="">Todos</option>';

        tipos.forEach(t => selTipo.innerHTML += `<option value="${t.id}">${t.nome}</option>`);
        gostos.forEach(g => selGosto.innerHTML += `<option value="${g.id}">${g.nome}</option>`);
    } catch (e) { console.error('Erro ao carregar filtros:', e); }
}

async function carregarReceitas() {
    try {
        const receitas = await getReceitas();
        renderizarReceitas(receitas);
    } catch (e) { console.error('Erro ao carregar receitas:', e); }
}

function renderizarReceitas(receitas) {
    const container = document.getElementById('listaReceitas');
    container.innerHTML = '';

    if (!receitas.length) {
        container.innerHTML = '<p>Nenhuma receita disponível.</p>';
        atualizarTotal([]);
        return;
    }

    receitas.forEach(receita => {
        const card = document.createElement('div');
        card.className = 'receita-card' + (receita.selecionada ? ' selecionada' : '');

        const tipoNome  = receita.tipo  ? receita.tipo.nome  : 'N/A';
        const gostoNome = receita.gosto ? receita.gosto.nome : 'N/A';
        const estrelas  = receita.nota
            ? '★'.repeat(Math.floor(receita.nota)) + '☆'.repeat(5 - Math.floor(receita.nota))
            : 'N/A';

        const ingsHtml = (receita.ingredientes || []).length
            ? receita.ingredientes.map(ri =>
                `• ${ri.ingrediente ? ri.ingrediente.nome : '?'} - ${ri.quantidade}${ri.observacoes ? ' (' + ri.observacoes + ')' : ''}`
              ).join('<br>')
            : 'Nenhum ingrediente cadastrado';

        card.innerHTML = `
            <div class="checkbox">
                <label>
                    <input type="checkbox" data-id="${receita.id}" ${receita.selecionada ? 'checked' : ''}>
                    <strong>${receita.nome}</strong>
                </label>
            </div>
            <div class="info">
                <span>🏷️ Tipo: ${tipoNome}</span>
                <span>😋 Gosto: ${gostoNome}</span>
                <span>💰 Preço: R$ ${receita.precoMedio.toFixed(2)}</span>
                <span>⭐ Nota: ${estrelas}</span>
            </div>
            <div class="descricao">${receita.descricao || 'Sem descrição'}</div>
            <div class="ingredientes"><strong>Ingredientes:</strong><br>${ingsHtml}</div>
        `;

        card.querySelector('input[type="checkbox"]').addEventListener('change', async (e) => {
            try {
                await selecionarReceita(receita.id, e.target.checked);
                receita.selecionada = e.target.checked;
                card.classList.toggle('selecionada', e.target.checked);
                const todas = await getReceitas();
                atualizarTotal(todas);
            } catch (err) { alert('Erro ao selecionar: ' + err.message); }
        });

        container.appendChild(card);
    });

    atualizarTotal(receitas);
}

async function atualizarTotal(receitas) {
    const total = receitas.filter(r => r.selecionada).reduce((s, r) => s + r.precoMedio, 0);
    document.getElementById('totalSelecionado').innerText = `R$ ${total.toFixed(2)}`;
    try {
        const config = await getConfig();
        atualizarMensagemSaldo(config.saldo, total);
    } catch (e) { /* ignora */ }
}

function atualizarMensagemSaldo(saldo, total) {
    const div = document.getElementById('mensagemSaldo');
    if (!div) return;
    if (total > saldo) {
        div.innerText = `Saldo insuficiente! Disponível: R$ ${Number(saldo).toFixed(2)}`;
        div.style.color = 'red';
    } else {
        div.innerText = `Saldo suficiente. Restante: R$ ${(Number(saldo) - total).toFixed(2)}`;
        div.style.color = 'green';
    }
}

async function aplicarFiltros() {
    const params = {};
    const tipoId = document.getElementById('filtroTipo').value;
    const gostoId = document.getElementById('filtroGosto').value;
    const notaMin = document.getElementById('filtroNota').value;
    const precoMax = document.getElementById('filtroPreco').value;

    if (tipoId)  params.tipoId  = tipoId;
    if (gostoId) params.gostoId = gostoId;
    if (notaMin) params.notaMin = notaMin;
    if (precoMax) params.precoMax = precoMax;

    try {
        const receitas = await filtrarReceitas(params);
        renderizarReceitas(receitas);
    } catch (e) { alert('Erro ao filtrar: ' + e.message); }
}

async function limparFiltros() {
    document.getElementById('filtroTipo').value  = '';
    document.getElementById('filtroGosto').value = '';
    document.getElementById('filtroNota').value  = '';
    document.getElementById('filtroPreco').value = '';
    await carregarReceitas();
}

async function atualizarSaldo() {
    const novoSaldo = parseFloat(document.getElementById('saldoInput').value) || 0;
    try {
        await salvarConfig(novoSaldo);
        const receitas = await getReceitas();
        const total = receitas.filter(r => r.selecionada).reduce((s, r) => s + r.precoMedio, 0);
        atualizarMensagemSaldo(novoSaldo, total);
    } catch (e) { alert('Erro ao atualizar saldo: ' + e.message); }
}

async function initReceita() {
    const urlParams = new URLSearchParams(window.location.search);
    const id = urlParams.get('id');
    const modoEdicao = !!id;

    try {
        const [tipos, gostos, ingredientes] = await Promise.all([getTipos(), getGostos(), getIngredientes()]);

        const selTipo = document.getElementById('tipo');
        const selGosto = document.getElementById('gosto');
        const selIng = document.getElementById('ingredienteSelect');

        tipos.forEach(t => selTipo.innerHTML += `<option value="${t.id}">${t.nome}</option>`);
        gostos.forEach(g => selGosto.innerHTML += `<option value="${g.id}">${g.nome}</option>`);
        ingredientes.forEach(i => selIng.innerHTML += `<option value="${i.id}">${i.nome}</option>`);

        let receitaIngredientes = [];

        if (modoEdicao) {
            const receita = await getReceitaById(id);
            document.getElementById('tituloPagina').innerText = 'Editar Receita';
            document.getElementById('nome').value     = receita.nome;
            document.getElementById('descricao').value = receita.descricao || '';
            document.getElementById('preco').value    = receita.precoMedio;
            document.getElementById('nota').value     = receita.nota || '';
            selTipo.value  = receita.tipo  ? receita.tipo.id  : '';
            selGosto.value = receita.gosto ? receita.gosto.id : '';

            receitaIngredientes = (receita.ingredientes || []).map(ri => ({
                ingredienteId: ri.ingrediente.id,
                nome: ri.ingrediente.nome,
                quantidade: ri.quantidade,
                observacoes: ri.observacoes || ''
            }));
            renderizarListaIngredientes(receitaIngredientes, ingredientes);
        } else {
            document.getElementById('tituloPagina').innerText = 'Nova Receita';
        }

        document.getElementById('btnAddIngrediente').addEventListener('click', () => {
            const ingId = selIng.value;
            const quantidade = document.getElementById('quantidade').value.trim();
            if (!ingId) {
                alert('Selecione um ingrediente!');
                return;
            }
            if (!quantidade) {
                alert('Informe a quantidade!');
                return;
            }
            const ing = ingredientes.find(i => i.id == ingId);
            receitaIngredientes.push({ 
                ingredienteId: parseInt(ingId), 
                nome: ing ? ing.nome : '?', 
                quantidade, 
                observacoes: document.getElementById('observacoes').value.trim() 
            });
            renderizarListaIngredientes(receitaIngredientes, ingredientes);
            document.getElementById('quantidade').value = '';
            document.getElementById('observacoes').value = '';
        });

        document.getElementById('formReceita').addEventListener('submit', async (e) => {
            e.preventDefault();
            const payload = {
                nome:        document.getElementById('nome').value.trim(),
                tipoId:      parseInt(selTipo.value),
                gostoId:     parseInt(selGosto.value),
                descricao:   document.getElementById('descricao').value.trim(),
                precoMedio:  parseFloat(document.getElementById('preco').value),
                nota:        parseFloat(document.getElementById('nota').value) || null,
                ingredientes: receitaIngredientes.map(ri => ({
                    ingredienteId: ri.ingredienteId,
                    quantidade:    ri.quantidade,
                    observacoes:   ri.observacoes
                }))
            };
            try {
                if (modoEdicao) {
                    await atualizarReceita(id, payload);
                } else {
                    await criarReceita(payload);
                }
                window.location.href = 'index.html';
            } catch (err) { alert('Erro ao salvar: ' + err.message); }
        });

    } catch (e) { alert('Erro ao carregar dados: ' + e.message); }
}

function renderizarListaIngredientes(lista, todosIngredientes) {
    const ul = document.getElementById('listaIngredientes');
    ul.innerHTML = '';
    lista.forEach((ri, idx) => {
        const li = document.createElement('li');
        li.innerHTML = `
            ${ri.nome} - ${ri.quantidade} ${ri.observacoes ? '(' + ri.observacoes + ')' : ''}
            <button type="button" data-idx="${idx}">Remover</button>
        `;
        li.querySelector('button').addEventListener('click', () => {
            lista.splice(idx, 1);
            renderizarListaIngredientes(lista, todosIngredientes);
        });
        ul.appendChild(li);
    });
}

async function initIngrediente() {
    const urlParams = new URLSearchParams(window.location.search);
    const id = urlParams.get('id');
    const modoEdicao = !!id;

    try {
        const gostos = await getGostos();
        const selGosto = document.getElementById('gosto');
        gostos.forEach(g => selGosto.innerHTML += `<option value="${g.id}">${g.nome}</option>`);

        if (modoEdicao) {
            const ing = await getIngredienteById(id);
            document.getElementById('tituloPagina').innerText = 'Editar Ingrediente';
            document.getElementById('nome').value     = ing.nome;
            document.getElementById('desconto').value = ing.desconto ?? 0;
            document.getElementById('descricao').value = ing.descricao || '';
            document.getElementById('preco').value    = ing.precoMedio;
            document.getElementById('nota').value     = ing.nota || '';
            selGosto.value = ing.gosto ? ing.gosto.id : '';
        } else {
            document.getElementById('tituloPagina').innerText = 'Novo Ingrediente';
        }

        document.getElementById('formIngrediente').addEventListener('submit', async (e) => {
            e.preventDefault();
            if (!selGosto.value) {
                alert('Selecione um gosto!');
                return;
            }
            const payload = {
                nome:      document.getElementById('nome').value.trim(),
                gostoId:   parseInt(selGosto.value),
                desconto:  parseFloat(document.getElementById('desconto').value) || 0,
                descricao: document.getElementById('descricao').value.trim(),
                precoMedio: parseFloat(document.getElementById('preco').value),
                nota:      parseFloat(document.getElementById('nota').value) || null
            };
            try {
                if (modoEdicao) {
                    await atualizarIngrediente(id, payload);
                } else {
                    await criarIngrediente(payload);
                }
                window.location.href = 'index.html';
            } catch (err) { alert('Erro ao salvar: ' + err.message); }
        });

    } catch (e) { alert('Erro ao carregar dados: ' + e.message); }
}

async function initGosto() {
    const urlParams = new URLSearchParams(window.location.search);
    const id = urlParams.get('id');
    const modoEdicao = !!id;

    if (modoEdicao) {
        try {
            const gosto = await getGostoById(id);
            document.getElementById('tituloPagina').innerText = 'Editar Gosto';
            document.getElementById('nome').value           = gosto.nome;
            document.getElementById('especificacoes').value = gosto.especificacoes || '';
            document.getElementById('nota').value           = gosto.nota || '';
        } catch (e) { alert('Erro ao carregar gosto: ' + e.message); }
    }

    document.getElementById('formGosto').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            nome:           document.getElementById('nome').value.trim(),
            especificacoes: document.getElementById('especificacoes').value.trim(),
            nota:           parseFloat(document.getElementById('nota').value) || null
        };
        try {
            if (modoEdicao) {
                await atualizarGosto(id, payload);
            } else {
                await criarGosto(payload);
            }
            window.location.href = 'index.html';
        } catch (err) { alert('Erro ao salvar: ' + err.message); }
    });
}

async function initTipo() {
    const urlParams = new URLSearchParams(window.location.search);
    const id = urlParams.get('id');
    const modoEdicao = !!id;

    if (modoEdicao) {
        try {
            const tipo = await getTipoById(id);
            document.getElementById('tituloPagina').innerText = 'Editar Tipo';
            document.getElementById('nome').value     = tipo.nome;
            document.getElementById('descricao').value = tipo.descricao || '';
            document.getElementById('nota').value     = tipo.nota || '';
        } catch (e) { alert('Erro ao carregar tipo: ' + e.message); }
    }

    document.getElementById('formTipo').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            nome:     document.getElementById('nome').value.trim(),
            descricao: document.getElementById('descricao').value.trim(),
            nota:     parseFloat(document.getElementById('nota').value) || null
        };
        try {
            if (modoEdicao) {
                await atualizarTipo(id, payload);
            } else {
                await criarTipo(payload);
            }
            window.location.href = 'index.html';
        } catch (err) { alert('Erro ao salvar: ' + err.message); }
    });
}

async function initEditar() {
    const categoriaSelect = document.getElementById('categoria');
    const container = document.getElementById('listaItens');

    async function carregarItens() {
        const categoria = categoriaSelect.value;
        if (!categoria) return;
        container.innerHTML = '<p>Carregando...</p>';
        try {
            let itens = [];
            switch (categoria) {
                case 'receita':    itens = await getReceitas();    break;
                case 'ingrediente': itens = await getIngredientes(); break;
                case 'gosto':      itens = await getGostos();      break;
                case 'tipo':       itens = await getTipos();       break;
            }
            container.innerHTML = '';
            if (!itens.length) { container.innerHTML = '<p>Nenhum item encontrado.</p>'; return; }

            itens.forEach(item => {
                const div = document.createElement('div');
                div.className = 'item-editar';
                div.innerHTML = `
                    <span>${item.nome}</span>
                    <div>
                        <button class="editar" data-id="${item.id}">Editar</button>
                        <button class="excluir" data-id="${item.id}" style="background:#e74c3c">Excluir</button>
                    </div>
                `;
                div.querySelector('.editar').addEventListener('click', () => {
                    const pag = categoria === 'ingrediente' ? 'ingrediente' : categoria;
                    window.location.href = `${pag}.html?id=${item.id}`;
                });
                div.querySelector('.excluir').addEventListener('click', async () => {
                    if (!confirm(`Excluir "${item.nome}"?`)) return;
                    try {
                        switch (categoria) {
                            case 'receita':    await excluirReceita(item.id);    break;
                            case 'ingrediente': await excluirIngrediente(item.id); break;
                            case 'gosto':      await excluirGosto(item.id);      break;
                            case 'tipo':       await excluirTipo(item.id);       break;
                        }
                        await carregarItens();
                    } catch (err) { alert(err.message); }
                });
                container.appendChild(div);
            });
        } catch (e) { container.innerHTML = `<p style="color:red">Erro: ${e.message}</p>`; }
    }

    document.getElementById('btnAtualizarItens').addEventListener('click', carregarItens);
    categoriaSelect.addEventListener('change', carregarItens);
}