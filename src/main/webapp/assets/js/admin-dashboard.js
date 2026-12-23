window.addEventListener("load", async () => {
    Notiflix.Loading.dots("Please Wait loading", {
        clickToClose: false,
        svgColor: '#118B50'
    });
    try {
        await loadProduct();
    } finally {
        Notiflix.Loading.remove(1000);
    }
});

async function loadProduct() {
    try {
        const tbody = document.getElementById("product-listing-tbody");
        tbody.innerHTML = "";
        const response = await fetch("api/data/admin_load_products");
        if (response.ok) {
            const data = await response.json();
            data.loadProducts.forEach((product) => {
                tbody.innerHTML += ` <tr>
                        <td>#PR${product.productId}</td>
                        <td>#ST${product.stockId}</td>
                        <td>${product.productTitle}</td>
                        <td>${product.CreateAt}</td>
                         <td>Rs.${
                    new Intl.NumberFormat("en-US", {
                        minimumFractionDigits: 2,
                    }).format(product.price)
                }</td>               
                    </tr>`;
            });
        } else {
            Notiflix.Notify.failure("Product data loading failed", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}