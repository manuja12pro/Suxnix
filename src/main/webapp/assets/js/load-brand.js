window.addEventListener("load", async () => {
    await loadBrand1();
});

async function loadBrand1(){
    try {
        const response = await fetch("api/data/brands1");
        if (response.ok) {
            const data = await response.json();
            const brandSelect = document.getElementById("brandSelect1");
            data.brands.forEach((brands) => {
                const option = document.createElement("option");
                option.value = brands.id;
                option.innerHTML = brands.name;
                brandSelect.appendChild(option);
            });
        } else {
            Notiflix.Notify.failure("Brands loading failed!",{
               position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}