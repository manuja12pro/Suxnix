window.addEventListener("load", async () => {
    await loadCategory();
});

async function loadCategory() {
    try {
        const response = await fetch("api/data/categories");
        if (response.ok) {
            const data = await response.json();
            const categorySelect = document.getElementById("categorySelect");
            data.categories.forEach((categories) => {
                const option = document.createElement("option");
                option.value = categories;
                option.innerHTML = categories;
                categorySelect.appendChild(option);
            });
        } else {
            Notiflix.Notify.failure("Category loading failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}