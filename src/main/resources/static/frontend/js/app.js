(function () {
    // ====== helpers ======
    const YEAR_MIN = 1900;
    const YEAR_MAX = 3000;
    const DEST_MIN = 3;
    const SUBJECT_MIN = 10;

    function $(sel) {
        return document.querySelector(sel);
    }
    function clean(s) {
        return (s ?? "").trim();
    }

    function show(el) {
        if (el)
            el.style.display = "block";
    }
    function hide(el) {
        if (el)
            el.style.display = "none";
    }

    function setText(el, txt) {
        if (el)
            el.textContent = txt;
    }

    function validateYear(year) {
        if (!Number.isInteger(year))
            return "Ano deve ser um número inteiro.";
        if (year < YEAR_MIN || year > YEAR_MAX)
            return `Ano inválido. Use entre ${YEAR_MIN} e ${YEAR_MAX}.`;
        return null;
    }

    function validateMinLen(label, value, min) {
        const v = clean(value);
        if (!v)
            return `${label} é obrigatório.`;
        if (v.length < min)
            return `${label} deve ter no mínimo ${min} caracteres.`;
        return null;
    }


    async function fetchJson(url, options) {
        const resp = await fetch(url, options);
        if (!resp.ok) {
            // tenta pegar texto de erro do backend
            let msg = `Erro HTTP ${resp.status}`;

            try {
                const ct = resp.headers.get("content-type") || "";
                if (ct.includes("application/json")) {
                    const data = await resp.json();

                    // se veio do nosso handler
                    if (data?.errors?.length) {
                        msg = data.errors.map(e => `• ${e.message}`).join("\n");
                    } else if (data?.message) {
                        msg = data.message;
                    } else {
                        msg = JSON.stringify(data);
                    }
                } else {
                    const text = await resp.text();
                    if (text)
                        msg = text;
                }
            } catch (e) {
                // ignora parse falho e mantém msg default
            }

            throw new Error(msg);

        }
        // DELETE pode voltar vazio
        const ct = resp.headers.get("content-type") || "";
        if (ct.includes("application/json"))
            return await resp.json();
        return null;
    }

    // ====== API ======
    const api = {
        list: () => fetchJson("/api/oficios"),
        create: (payload) => fetchJson("/api/oficios", {
                method: "POST",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify(payload),
            }),
        update: (id, payload) => fetchJson(`/api/oficios/${id}`, {
                method: "PUT",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify(payload),
            }),
        del: (id) => fetchJson(`/api/oficios/${id}`, {method: "DELETE"}),
    };

    // =========================================================
    // ====================== GERAR.HTML =======================
    // =========================================================
    const yearInput = $("#yearInput");
    const destInput = $("#destInput");
    const subjectInput = $("#subjectInput");
    const btnConfirm = $("#btnConfirm");
    const alertBox = $("#alertBox");

    const modal = $("#modal");
    const modalOficio = $("#modalOficio");
    const modalClose = $("#modalClose");

    function openModal(text) {
        if (!modal)
            return;
        setText(modalOficio, `Ofício Nº ${text}`);
        modal.style.display = "flex";
    }

    function closeModal() {
        if (!modal)
            return;
        modal.style.display = "none";
    }

    if (modalClose)
        modalClose.addEventListener("click", closeModal);
    if (modal)
        modal.addEventListener("click", (e) => {
            if (e.target === modal)
                closeModal();
        });

    if (yearInput) {
        yearInput.value = new Date().getFullYear();
    }

    if (btnConfirm) {
        btnConfirm.addEventListener("click", async () => {
            hide(alertBox);

            const year = parseInt(clean(yearInput?.value), 10);
            const errYear = validateYear(year);
            if (errYear) {
                setText(alertBox, errYear);
                show(alertBox);
                return;
            }

            const destinatario = clean(destInput?.value);
            const assunto = clean(subjectInput?.value);

            const errDest = validateMinLen("Destinatário", destinatario, DEST_MIN);
            if (errDest) {
                setText(alertBox, errDest);
                show(alertBox);
                return;
            }

            const errSub = validateMinLen("Assunto", assunto, SUBJECT_MIN);
            if (errSub) {
                setText(alertBox, errSub);
                show(alertBox);
                return;
            }

            try {
                const created = await api.create({ano: year, assunto, destinatario});
                // backend devolve numero e id
                openModal(created.numero);

                // limpa campos (mantém ano)
                if (destInput)
                    destInput.value = "";
                if (subjectInput)
                    subjectInput.value = "";
            } catch (e) {
                setText(alertBox, e.message || "Erro ao gerar ofício.");
                show(alertBox);
            }
        });
    }

    // =========================================================
    // ==================== HISTORICO.HTML =====================
    // =========================================================
    const tbody = $("#historyBody");

    const editModal = $("#editModal");
    const editDest = $("#editDest");
    const editSubject = $("#editSubject");
    const editAlert = $("#editAlert");
    const btnEditSave = $("#btnEditSave");
    const btnEditCancel = $("#btnEditCancel");

    let editingId = null;

    function openEditModal(oficio) {
        editingId = oficio.id;
        if (editDest)
            editDest.value = oficio.destinatario ?? "";
        if (editSubject)
            editSubject.value = oficio.assunto ?? "";
        hide(editAlert);
        if (editModal)
            editModal.style.display = "flex";
    }

    function closeEditModal() {
        editingId = null;
        if (editModal)
            editModal.style.display = "none";
    }

    if (btnEditCancel)
        btnEditCancel.addEventListener("click", closeEditModal);
    if (editModal)
        editModal.addEventListener("click", (e) => {
            if (e.target === editModal)
                closeEditModal();
        });

    async function renderHistory() {
        if (!tbody)
            return;

        tbody.innerHTML = `<tr><td colspan="5">Carregando...</td></tr>`;

        try {
            const oficios = await api.list();

            // ordena por ano e sequência
            oficios.sort((a, b) => {
                if (a.ano !== b.ano)
                    return a.ano - b.ano;
                return a.sequencia - b.sequencia;
            });

            tbody.innerHTML = "";

            if (!oficios.length) {
                tbody.innerHTML = `<tr><td colspan="5">Sem registros ainda.</td></tr>`;
                return;
            }

            for (const o of oficios) {
                const tr = document.createElement("tr");
                tr.innerHTML = `
          <td>${escapeHtml(o.numero)}</td>
          <td>${escapeHtml(String(o.ano))}</td>
          <td>${escapeHtml(o.destinatario)}</td>
          <td>${escapeHtml(o.assunto)}</td>
          <td>
            <div class="actions">
              <button class="link-btn" data-action="edit" data-id="${o.id}">Editar</button>
              <button class="link-btn" data-action="del" data-id="${o.id}">Excluir</button>
            </div>
          </td>
        `;
                tbody.appendChild(tr);
            }
        } catch (e) {
            tbody.innerHTML = `<tr><td colspan="5">Erro ao carregar histórico: ${escapeHtml(e.message)}</td></tr>`;
        }
    }

    function escapeHtml(str) {
        return String(str ?? "")
                .replaceAll("&", "&amp;")
                .replaceAll("<", "&lt;")
                .replaceAll(">", "&gt;")
                .replaceAll('"', "&quot;")
                .replaceAll("'", "&#039;");
    }

    // clique editar/excluir
    if (tbody) {
        tbody.addEventListener("click", async (e) => {
            const btn = e.target.closest("button[data-action]");
            if (!btn)
                return;

            const action = btn.getAttribute("data-action");
            const id = btn.getAttribute("data-id");
            if (!id)
                return;

            if (action === "del") {
                const ok = confirm("Excluir este ofício?");
                if (!ok)
                    return;

                try {
                    await api.del(id);
                    await renderHistory();
                } catch (err) {
                    alert(err.message || "Erro ao excluir.");
                }
            }

            if (action === "edit") {
                try {
                    // pra editar sem endpoint GET individual: pega da lista atual no DOM é ruim,
                    // então fazemos uma nova lista e achamos o item
                    const list = await api.list();
                    const oficio = list.find(x => String(x.id) === String(id));
                    if (!oficio) {
                        alert("Ofício não encontrado.");
                        return;
                    }
                    openEditModal(oficio);
                } catch (err) {
                    alert(err.message || "Erro ao abrir edição.");
                }
            }
        });
    }

    if (btnEditSave) {
        btnEditSave.addEventListener("click", async () => {
            hide(editAlert);

            const destinatario = clean(editDest?.value);
            const assunto = clean(editSubject?.value);

            const errDest = validateMinLen("Destinatário", destinatario, DEST_MIN);
            if (errDest) {
                setText(editAlert, errDest);
                show(editAlert);
                return;
            }

            const errSub = validateMinLen("Assunto", assunto, SUBJECT_MIN);
            if (errSub) {
                setText(editAlert, errSub);
                show(editAlert);
                return;
            }


            try {
                await api.update(editingId, {assunto, destinatario});
                closeEditModal();
                await renderHistory();
            } catch (e) {
                setText(editAlert, e.message || "Erro ao salvar edição.");
                show(editAlert);
            }
        });
    }

    // render ao abrir historico.html
    renderHistory();

})();
