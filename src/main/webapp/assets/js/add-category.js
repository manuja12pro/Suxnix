async function addCategory() {
    Notiflix.Loading.dots("Wait...", {
        clickToClose: false,
        svgColor: '#118B50'
    });

    let categoryName = document.getElementById("categoryName");

    const addCategoryObj = {
        categoryName: categoryName.value,
    }

    try {
        const response = await fetch("api/admin/add_category", {
            method: "POST",
            headers: {
                "Content-Type": 'application/json'
            },
            body: JSON.stringify(addCategoryObj)
        });
        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                Notiflix.Report.success(
                    'Suxnix',
                    data.message
                );
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure("Category Adding Process failed! Please try again", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    } finally {
        Notiflix.Loading.remove(1000);
    }
}