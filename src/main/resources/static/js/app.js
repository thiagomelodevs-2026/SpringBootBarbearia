document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector("[data-barber-form]");
    const table = document.querySelector("[data-barber-table]");

    if (!form || !table) {
        return;
    }

    const message = form.querySelector("[data-barber-message]");
    const cancelEditButton = form.querySelector("[data-barber-cancel-edit]");
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

    const setMessage = (text, isError) => {
        message.textContent = text;
        message.classList.toggle("text-danger", isError);
        message.classList.toggle("text-success", !isError);
    };

    const resetForm = () => {
        form.reset();
        form.elements.namedItem("id").value = "";
        form.elements.namedItem("senha").required = false;
        cancelEditButton.hidden = true;
    };

    const loadBarbers = async () => {
        const response = await fetch("/api/barbeiros");
        if (!response.ok) {
            throw new Error("Não foi possível carregar a equipe.");
        }
        const barbers = await response.json();
        table.replaceChildren();
        if (barbers.length === 0) {
            const row = table.insertRow();
            row.insertCell().colSpan = 3;
            row.cells[0].textContent = "Nenhum barbeiro cadastrado.";
            return;
        }

        barbers.forEach((barber) => {
            const row = table.insertRow();
            row.insertCell().textContent = barber.nome;
            row.insertCell().textContent = barber.foto || "—";
            const actions = row.insertCell();
            const editButton = document.createElement("button");
            editButton.type = "button";
            editButton.className = "btn btn-sm btn-primary me-2";
            editButton.textContent = "Editar";
            editButton.addEventListener("click", () => {
                form.elements.namedItem("id").value = barber.id;
                form.elements.namedItem("nome").value = barber.nome;
                form.elements.namedItem("foto").value = barber.foto || "";
                form.elements.namedItem("senha").value = "";
                form.elements.namedItem("senha").required = false;
                cancelEditButton.hidden = false;
                setMessage(`Editando ${barber.nome}.`, false);
            });
            actions.append(editButton);

            const deleteButton = document.createElement("button");
            deleteButton.type = "button";
            deleteButton.className = "btn btn-sm btn-danger";
            deleteButton.textContent = "Excluir";
            deleteButton.addEventListener("click", async () => {
                if (!window.confirm(`Excluir ${barber.nome} da equipe?`)) {
                    return;
                }
                try {
                    const result = await fetch(`/api/barbeiros/${barber.id}`, {
                        method: "DELETE",
                        headers: {[csrfHeader]: csrfToken}
                    });
                    if (!result.ok) {
                        throw new Error(result.status === 404
                            ? "Barbeiro não encontrado."
                            : "Não foi possível excluir o barbeiro.");
                    }
                    setMessage("Barbeiro excluído.", false);
                    await loadBarbers();
                } catch (error) {
                    setMessage(error.message, true);
                }
            });
            actions.append(deleteButton);
        });
    };

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const id = form.elements.namedItem("id").value;
        const payload = {
            nome: form.elements.namedItem("nome").value.trim(),
            foto: form.elements.namedItem("foto").value.trim() || null,
            senha: form.elements.namedItem("senha").value
        };
        const url = id ? `/api/barbeiros/${id}` : "/api/barbeiros";
        const method = id ? "PUT" : "POST";
        try {
            const response = await fetch(url, {
                method,
                headers: {
                    "Content-Type": "application/json",
                    [csrfHeader]: csrfToken
                },
                body: JSON.stringify(payload)
            });
            if (!response.ok) {
                throw new Error(response.status === 400
                    ? "Confira o nome e a senha inicial (mínimo 8 caracteres)."
                    : "Não foi possível salvar o barbeiro.");
            }
            setMessage(id ? "Barbeiro atualizado." : "Barbeiro cadastrado.", false);
            resetForm();
            await loadBarbers();
        } catch (error) {
            setMessage(error.message, true);
        }
    });

    cancelEditButton.addEventListener("click", resetForm);
    form.elements.namedItem("nome").addEventListener("input", () => {
        form.elements.namedItem("senha").required = !form.elements.namedItem("id").value;
    });

    loadBarbers().catch((error) => setMessage(error.message, true));
});
