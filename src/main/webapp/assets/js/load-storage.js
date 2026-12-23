window.addEventListener("load", async () => {
    await loadStorage();
});

async function loadStorage() {
    try {
        const response = await fetch("api/data/storage");
        if (response.ok) {
            const data = await response.json();
            const storageSelect = document.getElementById("storageSelect");
            data.storages.forEach((storages) => {
                const option = document.createElement("option");
                option.value = storages.id;
                option.innerHTML = storages.value;
                storageSelect.appendChild(option);
            });
        } else {
            Notiflix.Notify.failure("Storage loading failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}