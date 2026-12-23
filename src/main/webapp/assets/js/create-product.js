async function createProduct(pr) {
    Notiflix.Loading.dots("Wait...", {
        clickToClose: false,
        svgColor: '#118B50'
    });

    let productTitle = document.getElementById("productTitle");
    let brandSelect = document.getElementById("brandSelect1");
    let categorySelect = document.getElementById("categorySelect");
    let storageSelect = document.getElementById("storageSelect");
    let summernote = document.getElementById("summernote");

    const createProduct = {
        productTitle: productTitle.value,
        brandSelect: brandSelect.value,
        categorySelect: categorySelect.value,
        storageSelect: storageSelect.value,
        description: summernote.value
    }

    try {
        const response = await fetch("api/admin/create_product", {
            method: "POST",
            headers: {
                "Content-Type": "Application/json"
            },
            body: JSON.stringify(createProduct)
        });
        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                await uploadProductImages(data.productId);
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure('Product Registering Process failed! Please try again', {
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

async function uploadProductImages(productId) {
    let img1 = document.getElementById("productImage01");
    let img2 = document.getElementById("productImage02");
    let img3 = document.getElementById("productImage03");
    let img4 = document.getElementById("productImage04");

    const formData = new FormData();
    formData.append("images[]", img1.files[0]);
    formData.append("images[]", img2.files[0]);
    formData.append("images[]", img3.files[0]);
    formData.append("images[]", img4.files[0]);

    try {
        const response = await fetch(`api/admin/${productId}/upload_images`, {
            method: "PUT",
            body: formData
        });

        if (response.ok) {
            const data = await response.json();
            console.log(data);
            if (data.status) {
                Notiflix.Report.success(
                    'Suxnix',
                    data.message,
                    'Okay'
                );
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure("Product images uploading failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}