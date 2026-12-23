async function saveBrand() {
    Notiflix.Loading.dots("Wait...", {
        clickToClose: false,
        svgColor: '#118B50'
    });

    let brandName = document.getElementById("brandName");

    const saveBrandObj = {
        brandName: brandName.value
    }

    try {
        const response = await fetch("api/admin/add_brand", {
            method: "POST",
            headers: {
                "Content-Type": 'application/json'
            },
            body: JSON.stringify(saveBrandObj)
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
            Notiflix.Notify.failure("Brand Adding Process failed! Please try again", {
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