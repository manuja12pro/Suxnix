let params = new URLSearchParams(window.location.search);
const productId = params.get("productId");

window.addEventListener("load", async () => {
    try {
        Notiflix.Loading.dots("Wait...", {
            clickToClose: false,
            svgColor: '#118B50'
        });
        await loadSingleProduct();
    } finally {
        Notiflix.Loading.remove();
    }
});

async function loadSingleProduct() {
    try {
        const response = await fetch(`api/data/single_product?productId=${productId}`);
        if (response.ok) {
            const data = await response.json();
            const product = data.singleProduct;
            product.productImages.forEach((image, index) => {
                const imgTag = document.getElementById(`image${index + 1}`);
                const thumbImageTag = document.getElementById(`thumb-image${index + 1}`);
                imgTag.src = image;
                thumbImageTag.src = image;
            });

            document.getElementById("product-title").innerHTML = product.productTitle;
            document.getElementById("brand-name").innerHTML = product.brandName;
            document.getElementById("model-name").innerHTML = product.categoryName;
            document.getElementById("product-id").innerHTML = product.productId;
            document.getElementById("product-storage").innerHTML = product.storageName;
            document.getElementById("product-description").innerHTML = product.description;

            const stock = product.stockDTOList[0];

            document.getElementById("product-price").innerHTML =
                new Intl.NumberFormat("en-US", {
                    minimumFractionDigits: 2
                }).format(stock.price);

            document.getElementById("product-stock").innerHTML = stock.qty;
            document.getElementById("published-on").innerHTML = stock.createdAt;

            const addToCartBtn = document.getElementById("add-to-cart-main");

            addToCartBtn.onclick = (evt) => {
                evt.preventDefault();

                const qtyInput = document.getElementById("add-to-cart-qty");
                const qty = qtyInput ? qtyInput.value : 1;

                addToCart(stock.stockId, qty);
            };

        } else {
            Notiflix.Notify.failure("Single product data loading failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}